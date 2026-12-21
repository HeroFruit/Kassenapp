package de.tfc.kassenapp.printer

import de.tfc.kassenapp.model.TransactionItem
import java.io.ByteArrayOutputStream
import java.nio.charset.Charset
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * ESC/POS Byte-Builder und Zeilenformatter für 57-mm-Thermopapier (203 DPI, ca. 384 Dots).
 * Font A liefert 32 Zeichen pro Zeile (12 px × 32 = 384 px) und 16 Zeichen bei doppelter Breite.
 */
object EscPosReceiptFormatter {

    const val CHARS_PER_LINE = 32
    const val LEFT_COL_MIN_WIDTH = 6
    const val DEFAULT_FEED_LINES = 5

    const val DEFAULT_HEADER_LINE_1 = "JUGENDFEUERWEHR"
    const val DEFAULT_HEADER_LINE_2 = "Abt. Zeutern"
    const val HEADER_LINE_1 = DEFAULT_HEADER_LINE_1
    const val HEADER_LINE_2 = DEFAULT_HEADER_LINE_2
    const val ORDER_TITLE = "BESTELLNUMMER"
    const val FOOTER_TEXT = "--- Vielen Dank! ---"

    val SEPARATOR: String = "-".repeat(CHARS_PER_LINE)
    val WPC1252_CHARSET: Charset = Charset.forName("Windows-1252")

    // ESC/POS Steuerbefehle
    val CMD_INIT = byteArrayOf(0x1B, 0x40)               // ESC @ (Drucker zurücksetzen)
    val CMD_CANCEL_KANJI = byteArrayOf(0x1C, 0x2E)       // FS . (Chinesisch/Kanji-Modus aus für Codepage-Wahl)
    val CMD_CODEPAGE_WPC1252 = byteArrayOf(0x1B, 0x74, 0x10) // ESC t 16 (Windows-1252 für ä,ö,ü,Ä,Ö,Ü,ß)

    val CMD_ALIGN_LEFT = byteArrayOf(0x1B, 0x61, 0x00)   // ESC a 0
    val CMD_ALIGN_CENTER = byteArrayOf(0x1B, 0x61, 0x01) // ESC a 1

    val CMD_BOLD_ON = byteArrayOf(0x1B, 0x45, 0x01)      // ESC E 1
    val CMD_BOLD_OFF = byteArrayOf(0x1B, 0x45, 0x00)     // ESC E 0

    val CMD_SIZE_NORMAL = byteArrayOf(0x1D, 0x21, 0x00)  // GS ! 0x00 (1x1)
    val CMD_SIZE_DOUBLE = byteArrayOf(0x1D, 0x21, 0x11)  // GS ! 0x11 (2x2 Breite & Höhe)

    private const val LF: Byte = 0x0A

    fun formatOrderNumber(orderNumber: Int): String {
        val safeNumber = orderNumber.coerceAtLeast(1)
        return String.format(Locale.ROOT, "# %03d", safeNumber)
    }

    fun formatDateTimeLine(
        timestamp: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.GERMAN).apply {
            this.timeZone = timeZone
        }
        val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.GERMAN).apply {
            this.timeZone = timeZone
        }
        val date = Date(timestamp)
        val left = "Datum: ${dateFormat.format(date)}"
        val right = timeFormat.format(date)
        return formatLeftRight(left, right, CHARS_PER_LINE)
    }

    fun formatLeftRight(
        left: String,
        right: String,
        width: Int = CHARS_PER_LINE
    ): String {
        val cleanLeft = left.trim()
        val cleanRight = right.trim()
        val spaces = width - cleanLeft.length - cleanRight.length
        return if (spaces >= 1) {
            cleanLeft + " ".repeat(spaces) + cleanRight
        } else {
            val combined = "$cleanLeft $cleanRight"
            if (combined.length <= width) combined else combined.take(width)
        }
    }

    fun wrapText(text: String, maxWidth: Int): List<String> {
        val clean = text.trim().replace(Regex("\\s+"), " ")
        if (clean.isEmpty()) return listOf("")
        if (maxWidth <= 0) return listOf(clean)

        val result = mutableListOf<String>()
        var currentLine = StringBuilder()

        for (word in clean.split(" ")) {
            if (word.length > maxWidth) {
                if (currentLine.isNotEmpty()) {
                    result.add(currentLine.toString())
                    currentLine = StringBuilder()
                }
                var start = 0
                while (start < word.length) {
                    val end = (start + maxWidth).coerceAtMost(word.length)
                    result.add(word.substring(start, end))
                    start = end
                }
            } else if (currentLine.isEmpty()) {
                currentLine.append(word)
            } else if (currentLine.length + 1 + word.length <= maxWidth) {
                currentLine.append(' ').append(word)
            } else {
                result.add(currentLine.toString())
                currentLine = StringBuilder(word)
            }
        }

        if (currentLine.isNotEmpty()) {
            result.add(currentLine.toString())
        }

        return result
    }

    /**
     * Formatiert eine Artikelzeile: links Anzahl (z. B. "2x"), rechts Artikelname.
     * Lange Artikelnamen werden sauber umgebrochen, ohne die linke Spalte zu zerstören.
     */
    fun formatItemLines(
        quantity: Int,
        name: String,
        width: Int = CHARS_PER_LINE
    ): List<String> {
        val qtyText = "${quantity}x"
        val leftReserved = maxOf(LEFT_COL_MIN_WIDTH, qtyText.length + 2)
        val rightMaxWidth = (width - leftReserved).coerceAtLeast(1)
        val wrappedName = wrapText(name, rightMaxWidth)

        return wrappedName.mapIndexed { index, part ->
            if (index == 0) {
                val gap = (width - qtyText.length - part.length).coerceAtLeast(1)
                qtyText + " ".repeat(gap) + part
            } else {
                val leadingSpaces = (width - part.length).coerceAtLeast(0)
                " ".repeat(leadingSpaces) + part
            }
        }
    }

    fun buildReceiptTextLines(
        orderNumber: Int,
        items: List<TransactionItem>,
        timestamp: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
        headerLine1: String = DEFAULT_HEADER_LINE_1,
        headerLine2: String = DEFAULT_HEADER_LINE_2
    ): List<String> {
        val lines = mutableListOf<String>()
        if (headerLine1.isNotBlank()) lines.add(headerLine1)
        if (headerLine2.isNotBlank()) lines.add(headerLine2)
        lines.add(SEPARATOR)
        lines.add(formatDateTimeLine(timestamp, timeZone))
        lines.add(SEPARATOR)
        lines.add(ORDER_TITLE)
        lines.add(formatOrderNumber(orderNumber))
        lines.add(SEPARATOR)
        lines.add(formatLeftRight("Anz.", "Artikel", CHARS_PER_LINE))
        lines.add(SEPARATOR)
        for (item in items) {
            lines.addAll(formatItemLines(item.quantity, item.name, CHARS_PER_LINE))
        }
        lines.add("")
        lines.add(FOOTER_TEXT)
        return lines
    }

    fun encodeText(text: String): ByteArray {
        val sanitized = text
            .replace("€", "EUR")
            .replace("„", "\"")
            .replace("“", "\"")
            .replace("–", "-")
            .replace("—", "-")
        return sanitized.toByteArray(WPC1252_CHARSET)
    }

    fun buildReceiptBytes(
        orderNumber: Int,
        items: List<TransactionItem>,
        timestamp: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
        feedLines: Int = DEFAULT_FEED_LINES,
        headerLine1: String = DEFAULT_HEADER_LINE_1,
        headerLine2: String = DEFAULT_HEADER_LINE_2
    ): ByteArray {
        val out = ByteArrayOutputStream()

        fun writeLine(text: String) {
            out.write(encodeText(text))
            out.write(LF.toInt())
        }

        // Initialisierung & Zeichensatz (Windows-1252 für deutsche Umlaute)
        out.write(CMD_INIT)
        out.write(CMD_CANCEL_KANJI)
        out.write(CMD_CODEPAGE_WPC1252)

        // Kopfzeile (zentriert, fett, doppelte Größe - passt auf 16 Zeichen/Zeile)
        out.write(CMD_ALIGN_CENTER)
        out.write(CMD_BOLD_ON)
        out.write(CMD_SIZE_DOUBLE)
        if (headerLine1.isNotBlank()) writeLine(headerLine1)
        if (headerLine2.isNotBlank()) writeLine(headerLine2)

        // Trennlinie + Datum & Uhrzeit (sekundengenau)
        out.write(CMD_SIZE_NORMAL)
        out.write(CMD_BOLD_OFF)
        writeLine(SEPARATOR)
        out.write(CMD_ALIGN_LEFT)
        writeLine(formatDateTimeLine(timestamp, timeZone))
        out.write(CMD_ALIGN_CENTER)
        writeLine(SEPARATOR)

        // Große, fette Bestellnummer
        out.write(CMD_BOLD_ON)
        out.write(CMD_SIZE_DOUBLE)
        writeLine(ORDER_TITLE)
        writeLine(formatOrderNumber(orderNumber))

        // Artikelliste (links Anzahl, rechts Artikel)
        out.write(CMD_SIZE_NORMAL)
        out.write(CMD_BOLD_OFF)
        writeLine(SEPARATOR)
        out.write(CMD_ALIGN_LEFT)
        out.write(CMD_BOLD_ON)
        writeLine(formatLeftRight("Anz.", "Artikel", CHARS_PER_LINE))
        out.write(CMD_BOLD_OFF)
        writeLine(SEPARATOR)

        for (item in items) {
            for (line in formatItemLines(item.quantity, item.name, CHARS_PER_LINE)) {
                writeLine(line)
            }
        }

        // Abschluss & Papiervorschub
        out.write(LF.toInt())
        out.write(CMD_ALIGN_CENTER)
        writeLine(FOOTER_TEXT)
        out.write(CMD_ALIGN_LEFT)

        repeat(feedLines.coerceAtLeast(1)) {
            out.write(LF.toInt())
        }

        return out.toByteArray()
    }
}
