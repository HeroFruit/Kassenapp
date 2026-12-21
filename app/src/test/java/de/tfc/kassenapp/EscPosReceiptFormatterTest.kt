package de.tfc.kassenapp

import de.tfc.kassenapp.model.TransactionItem
import de.tfc.kassenapp.printer.EscPosReceiptFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class EscPosReceiptFormatterTest {

    @Test
    fun testFormatOrderNumber() {
        assertEquals("# 001", EscPosReceiptFormatter.formatOrderNumber(1))
        assertEquals("# 042", EscPosReceiptFormatter.formatOrderNumber(42))
        assertEquals("# 999", EscPosReceiptFormatter.formatOrderNumber(999))
        assertEquals("# 1234", EscPosReceiptFormatter.formatOrderNumber(1234))
        assertEquals("# 001", EscPosReceiptFormatter.formatOrderNumber(0))
    }

    @Test
    fun testFormatDateTimeLine() {
        val tz = TimeZone.getTimeZone("Europe/Berlin")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 19, 11, 51, 23)
            set(Calendar.MILLISECOND, 0)
        }

        val line = EscPosReceiptFormatter.formatDateTimeLine(cal.timeInMillis, tz)
        assertEquals(EscPosReceiptFormatter.CHARS_PER_LINE, line.length)
        assertTrue(line.startsWith("Datum: 19.12.2026"))
        assertTrue(line.endsWith("11:51:23"))
    }

    @Test
    fun testFormatItemLinesShortName() {
        val lines = EscPosReceiptFormatter.formatItemLines(2, "Pommes frites")
        assertEquals(1, lines.size)
        assertEquals(EscPosReceiptFormatter.CHARS_PER_LINE, lines[0].length)
        assertTrue(lines[0].startsWith("2x"))
        assertTrue(lines[0].endsWith("Pommes frites"))
    }

    @Test
    fun testFormatItemLinesWithUmlautsFitsOneLine() {
        val lines = EscPosReceiptFormatter.formatItemLines(1, "Rote Wurst m. Brötchen")
        assertEquals(1, lines.size)
        assertEquals(EscPosReceiptFormatter.CHARS_PER_LINE, lines[0].length)
        assertTrue(lines[0].startsWith("1x"))
        assertTrue(lines[0].endsWith("Rote Wurst m. Brötchen"))
    }

    @Test
    fun testFormatItemLinesLongNameWrapsCleanly() {
        val longName = "Große Portion Käsespätzle mit Röstzwiebeln"
        val lines = EscPosReceiptFormatter.formatItemLines(3, longName)

        assertTrue(lines.size >= 2)
        assertTrue(lines[0].startsWith("3x"))
        lines.forEach { line ->
            assertEquals(EscPosReceiptFormatter.CHARS_PER_LINE, line.length)
        }
        // Fortsetzungszeilen lassen die linke Spalte leer
        lines.drop(1).forEach { continuation ->
            assertTrue(continuation.startsWith(" ".repeat(EscPosReceiptFormatter.LEFT_COL_MIN_WIDTH)))
        }
    }

    @Test
    fun testBuildReceiptTextLinesStructure() {
        val tz = TimeZone.getTimeZone("Europe/Berlin")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 19, 11, 51, 23)
            set(Calendar.MILLISECOND, 0)
        }
        val items = listOf(
            TransactionItem("Rote Wurst m. Brötchen", 3.50, 1),
            TransactionItem("Pommes frites", 2.50, 2),
            TransactionItem("Spezi 0,5l", 2.00, 1)
        )

        val lines = EscPosReceiptFormatter.buildReceiptTextLines(42, items, cal.timeInMillis, tz)
        assertTrue(lines.contains("JUGENDFEUERWEHR"))
        assertTrue(lines.contains("Abt. Zeutern"))
        assertTrue(lines.contains("BESTELLNUMMER"))
        assertTrue(lines.contains("# 042"))
        assertTrue(lines.any { it.startsWith("Anz.") && it.endsWith("Artikel") })
        assertTrue(lines.contains("--- Vielen Dank! ---"))
        lines.forEach { line ->
            assertTrue("Zeile zu lang (${line.length}): '$line'", line.length <= EscPosReceiptFormatter.CHARS_PER_LINE)
        }
    }

    @Test
    fun testBuildReceiptBytesContainsEscPosHeadersUmlautsAndFeed() {
        val items = listOf(
            TransactionItem("Käsebrötchen groß ÄÖÜß", 3.00, 2)
        )
        val bytes = EscPosReceiptFormatter.buildReceiptBytes(
            orderNumber = 7,
            items = items,
            timestamp = 1797677483000L,
            timeZone = TimeZone.getTimeZone("Europe/Berlin"),
            feedLines = 5
        )

        // Startet mit ESC @, FS ., ESC t 16 (WPC1252)
        assertEquals(0x1B.toByte(), bytes[0])
        assertEquals(0x40.toByte(), bytes[1])
        assertEquals(0x1C.toByte(), bytes[2])
        assertEquals(0x2E.toByte(), bytes[3])
        assertEquals(0x1B.toByte(), bytes[4])
        assertEquals(0x74.toByte(), bytes[5])
        assertEquals(0x10.toByte(), bytes[6])

        // Enthält Doppelgröße (GS ! 0x11)
        assertTrue(containsSequence(bytes, EscPosReceiptFormatter.CMD_SIZE_DOUBLE))

        // Deutsche Umlaute korrekt in Windows-1252 codiert
        val expectedUmlauts = byteArrayOf(
            0xE4.toByte(), // ä
            0xF6.toByte(), // ö
            0xFC.toByte(), // ü
            0xC4.toByte(), // Ä
            0xD6.toByte(), // Ö
            0xDC.toByte(), // Ü
            0xDF.toByte()  // ß
        )
        val encoded = EscPosReceiptFormatter.encodeText("äöüÄÖÜß")
        assertTrue(encoded.contentEquals(expectedUmlauts))

        // Endet mit 5 LF-Vorschubzeilen
        for (i in 1..5) {
            assertEquals(0x0A.toByte(), bytes[bytes.size - i])
        }
    }

    @Test
    fun testCustomHeaderLines() {
        val tz = TimeZone.getTimeZone("Europe/Berlin")
        val items = listOf(
            TransactionItem("Kaffee", 2.50, 1)
        )
        val lines = EscPosReceiptFormatter.buildReceiptTextLines(
            orderNumber = 1,
            items = items,
            timestamp = 1700000000000L,
            timeZone = tz,
            headerLine1 = "MEIN KASSENVEREIN",
            headerLine2 = "Sommerfest 2026"
        )
        assertTrue(lines.contains("MEIN KASSENVEREIN"))
        assertTrue(lines.contains("Sommerfest 2026"))
        org.junit.Assert.assertFalse(lines.contains(EscPosReceiptFormatter.DEFAULT_HEADER_LINE_1))
    }

    private fun containsSequence(data: ByteArray, seq: ByteArray): Boolean {
        if (seq.isEmpty() || data.size < seq.size) return false
        for (i in 0..data.size - seq.size) {
            var match = true
            for (j in seq.indices) {
                if (data[i + j] != seq[j]) {
                    match = false
                    break
                }
            }
            if (match) return true
        }
        return false
    }
}
