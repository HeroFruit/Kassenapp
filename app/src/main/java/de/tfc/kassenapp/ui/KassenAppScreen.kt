package de.tfc.kassenapp.ui

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.BluetoothSearching
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import de.tfc.kassenapp.model.CartItem
import de.tfc.kassenapp.model.CatalogItem
import de.tfc.kassenapp.model.DiningOption
import de.tfc.kassenapp.model.ThemeMode
import de.tfc.kassenapp.model.Transaction
import de.tfc.kassenapp.printer.BluetoothEscPosPrinter
import de.tfc.kassenapp.printer.EscPosReceiptFormatter
import de.tfc.kassenapp.printer.PrinterDevice
import de.tfc.kassenapp.viewmodel.KassenViewModel
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val RedButtonColor = Color(0xFFD32F2F)
private val RedButtonTextColor = Color.White

enum class ExportFormat {
    PDF, EXCEL_CSV, NATIVE_JSON
}

data class DailyArticleSummary(
    val articleName: String,
    val totalQuantity: Int,
    val totalRevenue: Double
)

data class DailySalesSummary(
    val dateString: String,
    val dayTimestamp: Long,
    val articles: List<DailyArticleSummary>,
    val inHouseArticles: List<DailyArticleSummary>,
    val takeawayArticles: List<DailyArticleSummary>,
    val noVatArticles: List<DailyArticleSummary>,
    val dayTotalRevenue: Double,
    val dayTotalQuantity: Int,
    val vatBreakdown: VatBreakdown
)

data class VatBreakdown(
    val inHouseGross: Double,
    val inHouseNet: Double,
    val inHouseVat: Double,
    val takeawayGross: Double,
    val takeawayNet: Double,
    val takeawayVat: Double,
    val totalGross: Double,
    val totalNet: Double,
    val totalVat: Double
)

fun calculateVatBreakdown(transactions: List<Transaction>): VatBreakdown {
    val inHouseTxs = transactions.filter { it.diningOption == DiningOption.IN_HOUSE }
    val takeawayTxs = transactions.filter { it.diningOption == DiningOption.TAKEAWAY }

    val inHouseGross = inHouseTxs.sumOf { it.totalAmount }
    val takeawayGross = takeawayTxs.sumOf { it.totalAmount }

    val inHouseNet = inHouseGross / 1.19
    val inHouseVat = inHouseGross - inHouseNet

    val takeawayNet = takeawayGross / 1.07
    val takeawayVat = takeawayGross - takeawayNet

    val totalGross = inHouseGross + takeawayGross
    val totalNet = inHouseNet + takeawayNet
    val totalVat = inHouseVat + takeawayVat

    return VatBreakdown(
        inHouseGross = inHouseGross,
        inHouseNet = inHouseNet,
        inHouseVat = inHouseVat,
        takeawayGross = takeawayGross,
        takeawayNet = takeawayNet,
        takeawayVat = takeawayVat,
        totalGross = totalGross,
        totalNet = totalNet,
        totalVat = totalVat
    )
}

fun formatPrice(price: Double): String {
    return String.format(Locale.GERMAN, "%.2f €", price)
}

fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.GERMAN)
    return sdf.format(Date(timestamp))
}

fun getDailySalesSummaries(transactions: List<Transaction>): List<DailySalesSummary> {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.GERMAN)

    val groupedByDay = transactions.groupBy { tx ->
        dateFormat.format(Date(tx.timestamp))
    }

    return groupedByDay.map { (dateStr, dayTxList) ->
        fun extractArticles(txList: List<Transaction>): List<DailyArticleSummary> {
            val map = mutableMapOf<String, Pair<Int, Double>>()
            for (tx in txList) {
                for (item in tx.items) {
                    val current = map.getOrDefault(item.name, Pair(0, 0.0))
                    val newQty = current.first + item.quantity
                    val newRev = current.second + (item.price * item.quantity)
                    map[item.name] = Pair(newQty, newRev)
                }
            }
            return map.map { (name, pair) ->
                DailyArticleSummary(
                    articleName = name,
                    totalQuantity = pair.first,
                    totalRevenue = pair.second
                )
            }.sortedByDescending { it.totalQuantity }
        }

        val allArticles = extractArticles(dayTxList)

        val inHouseTxList = dayTxList.filter { it.diningOption == DiningOption.IN_HOUSE }
        val inHouseArticles = extractArticles(inHouseTxList)

        val takeawayTxList = dayTxList.filter { it.diningOption == DiningOption.TAKEAWAY }
        val takeawayArticles = extractArticles(takeawayTxList)

        val noVatTxList = dayTxList.filter { it.diningOption == DiningOption.NO_VAT }
        val noVatArticles = extractArticles(noVatTxList)

        val dayTotalRev = dayTxList.sumOf { it.totalAmount }
        val dayTotalQty = allArticles.sumOf { it.totalQuantity }
        val maxTimestamp = dayTxList.maxOfOrNull { it.timestamp } ?: 0L
        val dayVatBreakdown = calculateVatBreakdown(dayTxList)

        DailySalesSummary(
            dateString = dateStr,
            dayTimestamp = maxTimestamp,
            articles = allArticles,
            inHouseArticles = inHouseArticles,
            takeawayArticles = takeawayArticles,
            noVatArticles = noVatArticles,
            dayTotalRevenue = dayTotalRev,
            dayTotalQuantity = dayTotalQty,
            vatBreakdown = dayVatBreakdown
        )
    }.sortedByDescending { it.dayTimestamp }
}

fun exportStatisticsToDownloads(
    context: Context,
    format: ExportFormat,
    dailySummaries: List<DailySalesSummary>,
    totalRevenue: Double,
    transactions: List<Transaction>
): String? {
    val timeStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.GERMAN).format(Date())
    val vatBreakdown = calculateVatBreakdown(transactions)

    return when (format) {
        ExportFormat.PDF -> {
            val fileName = "kassenapp_statistik_$timeStr.pdf"
            val pdfBytes = generatePdfData(dailySummaries, totalRevenue, vatBreakdown)
            saveToDownloads(context, fileName, "application/pdf", pdfBytes)
        }
        ExportFormat.EXCEL_CSV -> {
            val fileName = "kassenapp_statistik_$timeStr.csv"
            val csvBytes = generateCsvData(dailySummaries, totalRevenue, vatBreakdown)
            saveToDownloads(context, fileName, "text/csv", csvBytes)
        }
        ExportFormat.NATIVE_JSON -> {
            val fileName = "kassenapp_statistik_$timeStr.json"
            val jsonBytes = generateJsonData(dailySummaries, totalRevenue, vatBreakdown)
            saveToDownloads(context, fileName, "application/json", jsonBytes)
        }
    }
}

fun generatePdfData(
    dailySummaries: List<DailySalesSummary>,
    totalRevenue: Double,
    vatBreakdown: VatBreakdown
): ByteArray {
    val pdfDocument = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
    var page = pdfDocument.startPage(pageInfo)
    var canvas = page.canvas
    val paint = Paint()

    paint.textSize = 20f
    paint.isFakeBoldText = true
    paint.color = android.graphics.Color.BLACK
    canvas.drawText("Kassenapp - Verkaufsstatistik", 40f, 50f, paint)

    paint.textSize = 11f
    paint.isFakeBoldText = false
    val dateStr = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.GERMAN).format(Date())
    canvas.drawText("Erstellt am: $dateStr", 40f, 70f, paint)

    paint.textSize = 13f
    paint.isFakeBoldText = true
    canvas.drawText("Gesamteinnahmen (Brutto): ${formatPrice(totalRevenue)}", 40f, 95f, paint)

    var y = 120f
    if (vatBreakdown.totalGross > 0.0) {
        paint.textSize = 10f
        paint.isFakeBoldText = false
        canvas.drawText("  • Im Haus (19% USt.): Brutto ${formatPrice(vatBreakdown.inHouseGross)} | Netto: ${formatPrice(vatBreakdown.inHouseNet)} | USt: ${formatPrice(vatBreakdown.inHouseVat)}", 40f, 115f, paint)
        canvas.drawText("  • Zum Mitnehmen (7% USt.): Brutto ${formatPrice(vatBreakdown.takeawayGross)} | Netto: ${formatPrice(vatBreakdown.takeawayNet)} | USt: ${formatPrice(vatBreakdown.takeawayVat)}", 40f, 130f, paint)
        canvas.drawText("  • Summe Netto: ${formatPrice(vatBreakdown.totalNet)} | Summe USt: ${formatPrice(vatBreakdown.totalVat)}", 40f, 145f, paint)
        y = 175f
    }

    paint.textSize = 11f

    fun ensurePageSpace(requiredHeight: Float = 20f) {
        if (y + requiredHeight > 800f) {
            pdfDocument.finishPage(page)
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
            y = 50f
        }
    }

    fun drawPdfArticleSection(
        header: String,
        articles: List<DailyArticleSummary>,
        showPrice: Boolean = true
    ) {
        if (articles.isEmpty()) return
        ensurePageSpace(35f)
        paint.isFakeBoldText = true
        paint.textSize = 10.5f
        canvas.drawText("   $header", 45f, y, paint)
        y += 15f
        paint.isFakeBoldText = false
        paint.textSize = 10f
        for (art in articles) {
            ensurePageSpace(18f)
            val lineText = if (showPrice) {
                "      • ${art.totalQuantity}x ${art.articleName} — ${formatPrice(art.totalRevenue)}"
            } else {
                "      • ${art.totalQuantity}x ${art.articleName}"
            }
            canvas.drawText(lineText, 50f, y, paint)
            y += 15f
        }
    }

    for (day in dailySummaries) {
        ensurePageSpace(40f)

        paint.isFakeBoldText = true
        paint.textSize = 12f
        canvas.drawText(
            "Datum: ${day.dateString}  (Tagesumsatz: ${formatPrice(day.dayTotalRevenue)} | Artikel gesamt: ${day.dayTotalQuantity})",
            40f,
            y,
            paint
        )
        y += 18f

        drawPdfArticleSection("[Im Haus - 19% USt.]", day.inHouseArticles)
        drawPdfArticleSection("[Zum Mitnehmen - 7% USt.]", day.takeawayArticles)
        drawPdfArticleSection("[Ohne Umsatzsteuer - 0%]", day.noVatArticles)
        drawPdfArticleSection("[Verkaufte Artikel an diesem Tag]", day.articles, showPrice = false)

        val dayVat = day.vatBreakdown
        if (dayVat.inHouseGross > 0.0 || dayVat.takeawayGross > 0.0) {
            ensurePageSpace(55f)
            paint.isFakeBoldText = true
            paint.textSize = 10f
            canvas.drawText("   Steuern an diesem Tag:", 45f, y, paint)
            y += 14f
            paint.isFakeBoldText = false
            if (dayVat.inHouseGross > 0.0) {
                ensurePageSpace(16f)
                canvas.drawText(
                    "      • 19% USt.: ${formatPrice(dayVat.inHouseGross)} (Netto: ${formatPrice(dayVat.inHouseNet)} | USt: ${formatPrice(dayVat.inHouseVat)})",
                    50f,
                    y,
                    paint
                )
                y += 14f
            }
            if (dayVat.takeawayGross > 0.0) {
                ensurePageSpace(16f)
                canvas.drawText(
                    "      • 7% USt.: ${formatPrice(dayVat.takeawayGross)} (Netto: ${formatPrice(dayVat.takeawayNet)} | USt: ${formatPrice(dayVat.takeawayVat)})",
                    50f,
                    y,
                    paint
                )
                y += 14f
            }
            ensurePageSpace(16f)
            paint.isFakeBoldText = true
            canvas.drawText(
                "      • Summe Tag: Netto: ${formatPrice(dayVat.totalNet)} | USt: ${formatPrice(dayVat.totalVat)}",
                50f,
                y,
                paint
            )
            paint.isFakeBoldText = false
            y += 14f
        }

        y += 10f
    }

    pdfDocument.finishPage(page)
    val outputStream = ByteArrayOutputStream()
    pdfDocument.writeTo(outputStream)
    pdfDocument.close()
    return outputStream.toByteArray()
}

fun generateCsvData(
    dailySummaries: List<DailySalesSummary>,
    totalRevenue: Double,
    vatBreakdown: VatBreakdown
): ByteArray {
    val sb = StringBuilder()
    sb.append("\uFEFF")
    sb.append("Datum;Verzehrart;Artikel;Verkaufte Menge;Artikel-Umsatz;Tages-Gesamtmenge;Tages-Gesamtumsaetze\n")

    for (day in dailySummaries) {
        val dateStr = day.dateString
        val dayQty = day.dayTotalQuantity
        val dayRev = formatPrice(day.dayTotalRevenue)

        fun appendCsvArticles(
            taxLabel: String,
            articles: List<DailyArticleSummary>,
            showPrice: Boolean = true
        ) {
            for (art in articles) {
                val artName = art.articleName.replace(";", ",")
                val qty = art.totalQuantity
                val artRev = if (showPrice) formatPrice(art.totalRevenue) else ""
                sb.append("$dateStr;$taxLabel;$artName;$qty;$artRev;$dayQty;$dayRev\n")
            }
        }

        appendCsvArticles("Im Haus (19%)", day.inHouseArticles)
        appendCsvArticles("Zum Mitnehmen (7%)", day.takeawayArticles)
        appendCsvArticles("Ohne Umsatzsteuer (0%)", day.noVatArticles)
        appendCsvArticles("Verkaufte Artikel an diesem Tag (Gesamt)", day.articles, showPrice = false)

        val dayVat = day.vatBreakdown
        if (dayVat.inHouseGross > 0.0 || dayVat.takeawayGross > 0.0) {
            if (dayVat.inHouseGross > 0.0) {
                sb.append("$dateStr;Steuern Tag (19% USt.);;Brutto: ${formatPrice(dayVat.inHouseGross)};Netto: ${formatPrice(dayVat.inHouseNet)};USt: ${formatPrice(dayVat.inHouseVat)};\n")
            }
            if (dayVat.takeawayGross > 0.0) {
                sb.append("$dateStr;Steuern Tag (7% USt.);;Brutto: ${formatPrice(dayVat.takeawayGross)};Netto: ${formatPrice(dayVat.takeawayNet)};USt: ${formatPrice(dayVat.takeawayVat)};\n")
            }
            sb.append("$dateStr;Steuern Tag Summe;;Brutto: ${formatPrice(dayVat.totalGross)};Netto: ${formatPrice(dayVat.totalNet)};USt: ${formatPrice(dayVat.totalVat)};\n")
        }
    }

    sb.append("\nSteuerliche Aufschlüsselung;\n")
    if (vatBreakdown.totalGross > 0.0) {
        sb.append("Im Haus (19% USt.);Brutto: ${formatPrice(vatBreakdown.inHouseGross)};Netto: ${formatPrice(vatBreakdown.inHouseNet)};USt: ${formatPrice(vatBreakdown.inHouseVat)}\n")
        sb.append("Zum Mitnehmen (7% USt.);Brutto: ${formatPrice(vatBreakdown.takeawayGross)};Netto: ${formatPrice(vatBreakdown.takeawayNet)};USt: ${formatPrice(vatBreakdown.takeawayVat)}\n")
        sb.append("Steuerpflichtig Summe;Brutto: ${formatPrice(vatBreakdown.totalGross)};Netto: ${formatPrice(vatBreakdown.totalNet)};USt: ${formatPrice(vatBreakdown.totalVat)}\n")
    }
    sb.append("Gesamteinnahmen (inkl. 0%);Brutto: ${formatPrice(totalRevenue)};;\n")

    return sb.toString().toByteArray(Charsets.UTF_8)
}

fun generateJsonData(
    dailySummaries: List<DailySalesSummary>,
    totalRevenue: Double,
    vatBreakdown: VatBreakdown
): ByteArray {
    fun vatToJsonObject(vat: VatBreakdown): JSONObject {
        val vatObj = JSONObject()
        vatObj.put("inHouseGross", vat.inHouseGross)
        vatObj.put("inHouseNet", vat.inHouseNet)
        vatObj.put("inHouseVat", vat.inHouseVat)
        vatObj.put("takeawayGross", vat.takeawayGross)
        vatObj.put("takeawayNet", vat.takeawayNet)
        vatObj.put("takeawayVat", vat.takeawayVat)
        vatObj.put("totalGross", vat.totalGross)
        vatObj.put("totalNet", vat.totalNet)
        vatObj.put("totalVat", vat.totalVat)
        return vatObj
    }

    val root = JSONObject()
    root.put("appName", "Kassenapp")
    root.put("exportTimestamp", System.currentTimeMillis())
    root.put("totalRevenue", totalRevenue)
    root.put("vatBreakdown", vatToJsonObject(vatBreakdown))

    fun articlesToJsonArray(articles: List<DailyArticleSummary>): JSONArray {
        val arr = JSONArray()
        for (art in articles) {
            val artObj = JSONObject()
            artObj.put("articleName", art.articleName)
            artObj.put("totalQuantity", art.totalQuantity)
            artObj.put("totalRevenue", art.totalRevenue)
            arr.put(artObj)
        }
        return arr
    }

    val daysArr = JSONArray()
    for (day in dailySummaries) {
        val dayObj = JSONObject()
        dayObj.put("date", day.dateString)
        dayObj.put("dayTotalRevenue", day.dayTotalRevenue)
        dayObj.put("dayTotalQuantity", day.dayTotalQuantity)
        dayObj.put("vatBreakdown", vatToJsonObject(day.vatBreakdown))
        dayObj.put("articles", articlesToJsonArray(day.articles))
        dayObj.put("inHouseArticles", articlesToJsonArray(day.inHouseArticles))
        dayObj.put("takeawayArticles", articlesToJsonArray(day.takeawayArticles))
        dayObj.put("noVatArticles", articlesToJsonArray(day.noVatArticles))
        daysArr.put(dayObj)
    }
    root.put("dailySummaries", daysArr)

    return root.toString(2).toByteArray(Charsets.UTF_8)
}

fun saveToDownloads(context: Context, fileName: String, mimeType: String, bytes: ByteArray): String? {
    val resolver = context.contentResolver
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
        if (uri != null) {
            resolver.openOutputStream(uri)?.use { outputStream ->
                outputStream.write(bytes)
            }
            return "Downloads/$fileName"
        }
    }

    val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
    if (!downloadsDir.exists()) downloadsDir.mkdirs()
    val file = File(downloadsDir, fileName)
    file.writeBytes(bytes)
    return file.absolutePath
}

@Composable
fun KassenAppScreen(
    viewModel: KassenViewModel,
    modifier: Modifier = Modifier
) {
    var showAddItemDialog by rememberSaveable { mutableStateOf(false) }
    var itemToEditId by rememberSaveable { mutableStateOf<String?>(null) }
    var itemForContextMenuId by rememberSaveable { mutableStateOf<String?>(null) }
    var itemToDeleteConfirmId by rememberSaveable { mutableStateOf<String?>(null) }

    var showSideMenu by rememberSaveable { mutableStateOf(false) }
    var showStatisticsDialog by rememberSaveable { mutableStateOf(false) }
    var showClearArticlesConfirm by rememberSaveable { mutableStateOf(false) }
    var showClearStatisticsConfirm by rememberSaveable { mutableStateOf(false) }
    var showChangeCalculatorDialog by rememberSaveable { mutableStateOf(false) }
    var showPrinterSelectionDialog by rememberSaveable { mutableStateOf(false) }
    var showReceiptHeaderDialog by rememberSaveable { mutableStateOf(false) }
    var showResetOrderNumberConfirm by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val bluetoothConnectPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            showPrinterSelectionDialog = true
        } else {
            Toast.makeText(
                context,
                "Bluetooth-Berechtigung wird benötigt, um einen Drucker auszuwählen.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    LaunchedEffect(viewModel.printerErrorMessage) {
        val message = viewModel.printerErrorMessage ?: return@LaunchedEffect
        val canRetry = viewModel.lastFailedPrintJob != null
        val result = snackbarHostState.showSnackbar(
            message = message,
            actionLabel = if (canRetry) "Nochmal" else null,
            duration = SnackbarDuration.Long
        )
        viewModel.clearPrinterError()
        if (result == SnackbarResult.ActionPerformed && canRetry) {
            viewModel.retryLastPrint()
        }
    }

    val itemToEdit = viewModel.catalogItems.find { it.id == itemToEditId }
    val itemForContextMenu = viewModel.catalogItems.find { it.id == itemForContextMenuId }
    val itemToDeleteConfirm = viewModel.catalogItems.find { it.id == itemToDeleteConfirmId }

    val configuration = LocalConfiguration.current
    val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        if (isPortrait) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    CatalogGridSection(
                        items = viewModel.catalogItems,
                        articleSquareScale = viewModel.articleSquareScale,
                        isVatOverlayVisible = viewModel.isVatOverlayVisible,
                        onSelectDiningOption = { option -> viewModel.selectDiningOption(option) },
                        onDismissVatOverlay = { viewModel.closeVatOverlay() },
                        onItemClick = { item -> viewModel.addToCart(item) },
                        onItemLongClick = { item -> itemForContextMenuId = item.id },
                        onAddNewItemClick = { showAddItemDialog = true },
                        onOpenSideMenu = { showSideMenu = true }
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Surface(
                    modifier = Modifier
                        .weight(1f * viewModel.cartSizeScale)
                        .fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ) {
                    CartSection(
                        cartItems = viewModel.cartItems,
                        totalPrice = viewModel.totalPrice,
                        selectedDiningOption = viewModel.selectedDiningOption,
                        showVatOverlayEnabled = viewModel.showVatOverlayEnabled,
                        onOpenVatOverlay = { viewModel.openVatOverlay() },
                        onRemoveOne = { cartItem -> viewModel.removeFromCart(cartItem) },
                        onRemoveEntireLine = { cartItem -> viewModel.removeEntireLineFromCart(cartItem) },
                        onCheckoutNextCustomer = { viewModel.checkoutNextCustomer() },
                        onOpenChangeCalculator = { showChangeCalculatorDialog = true }
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Box(
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxHeight()
                        .padding(8.dp)
                ) {
                    CatalogGridSection(
                        items = viewModel.catalogItems,
                        articleSquareScale = viewModel.articleSquareScale,
                        isVatOverlayVisible = viewModel.isVatOverlayVisible,
                        onSelectDiningOption = { option -> viewModel.selectDiningOption(option) },
                        onDismissVatOverlay = { viewModel.closeVatOverlay() },
                        onItemClick = { item -> viewModel.addToCart(item) },
                        onItemLongClick = { item -> itemForContextMenuId = item.id },
                        onAddNewItemClick = { showAddItemDialog = true },
                        onOpenSideMenu = { showSideMenu = true }
                    )
                }

                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Surface(
                    modifier = Modifier
                        .weight(1f * viewModel.cartSizeScale)
                        .fillMaxHeight(),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ) {
                    CartSection(
                        cartItems = viewModel.cartItems,
                        totalPrice = viewModel.totalPrice,
                        selectedDiningOption = viewModel.selectedDiningOption,
                        showVatOverlayEnabled = viewModel.showVatOverlayEnabled,
                        onOpenVatOverlay = { viewModel.openVatOverlay() },
                        onRemoveOne = { cartItem -> viewModel.removeFromCart(cartItem) },
                        onRemoveEntireLine = { cartItem -> viewModel.removeEntireLineFromCart(cartItem) },
                        onCheckoutNextCustomer = { viewModel.checkoutNextCustomer() },
                        onOpenChangeCalculator = { showChangeCalculatorDialog = true }
                    )
                }
            }
        }
    }

    // Rückgeldrechner Dialog
    if (showChangeCalculatorDialog && viewModel.cartItems.isNotEmpty()) {
        ChangeCalculatorDialog(
            totalPrice = viewModel.totalPrice,
            onCheckoutNextCustomer = {
                viewModel.checkoutNextCustomer()
                showChangeCalculatorDialog = false
            },
            onDismiss = { showChangeCalculatorDialog = false }
        )
    }

    // Seitenmenü Fenster
    if (showSideMenu) {
        SideMenuSheet(
            themeMode = viewModel.themeMode,
            uiScale = viewModel.uiScale,
            articleSquareScale = viewModel.articleSquareScale,
            cartSizeScale = viewModel.cartSizeScale,
            showVatOverlayEnabled = viewModel.showVatOverlayEnabled,
            onToggleVatOverlayEnabled = { viewModel.toggleVatOverlayEnabled(it) },
            printerEnabled = viewModel.printerEnabled,
            selectedPrinterName = viewModel.selectedPrinterName,
            selectedPrinterAddress = viewModel.selectedPrinterAddress,
            onEditReceiptHeaderClick = { showReceiptHeaderDialog = true },
            orderNumber = viewModel.orderNumber,
            onTogglePrinterEnabled = { enabled ->
                viewModel.togglePrinterEnabled(enabled)
                if (enabled && !viewModel.hasBluetoothConnectPermission()) {
                    val perms = BluetoothEscPosPrinter.requiredConnectPermissions()
                    if (perms.isNotEmpty()) {
                        bluetoothConnectPermissionLauncher.launch(perms)
                    }
                }
            },
            onSelectPrinterClick = {
                if (!viewModel.isBluetoothSupported()) {
                    Toast.makeText(
                        context,
                        "Dieses Gerät unterstützt kein Bluetooth.",
                        Toast.LENGTH_SHORT
                    ).show()
                } else if (!viewModel.hasBluetoothConnectPermission()) {
                    val perms = BluetoothEscPosPrinter.requiredConnectPermissions()
                    if (perms.isNotEmpty()) {
                        bluetoothConnectPermissionLauncher.launch(perms)
                    } else {
                        showPrinterSelectionDialog = true
                    }
                } else {
                    showPrinterSelectionDialog = true
                }
            },
            onPrintLastReceipt = { viewModel.printLastReceipt() },
            onResetOrderNumberClick = { showResetOrderNumberConfirm = true },
            onThemeModeChange = { viewModel.updateThemeMode(it) },
            onUiScaleChange = { viewModel.updateUiScale(it) },
            onArticleSquareScaleChange = { viewModel.updateArticleSquareScale(it) },
            onCartSizeScaleChange = { viewModel.updateCartSizeScale(it) },
            onOpenStatistics = { showStatisticsDialog = true },
            onClearArticlesClick = { showClearArticlesConfirm = true },
            onClearStatisticsClick = { showClearStatisticsConfirm = true },
            onDismiss = { showSideMenu = false }
        )
    }

    // Bluetooth-Drucker Auswahl-Dialog
    if (showPrinterSelectionDialog) {
        PrinterSelectionDialog(
            viewModel = viewModel,
            selectedPrinterAddress = viewModel.selectedPrinterAddress,
            onSelectPrinter = { device ->
                viewModel.selectPrinter(device)
                showPrinterSelectionDialog = false
                Toast.makeText(
                    context,
                    "Drucker gespeichert: ${device.name}",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onClearPrinter = {
                viewModel.clearSelectedPrinter()
                showPrinterSelectionDialog = false
            },
            onDismiss = { showPrinterSelectionDialog = false }
        )
    }

    if (showReceiptHeaderDialog) {
        ReceiptHeaderDialog(
            initialHeaderLine1 = viewModel.receiptHeaderLine1,
            initialHeaderLine2 = viewModel.receiptHeaderLine2,
            onDismiss = { showReceiptHeaderDialog = false },
            onConfirm = { line1, line2 ->
                viewModel.updateReceiptHeaderLine1(line1)
                viewModel.updateReceiptHeaderLine2(line2)
                showReceiptHeaderDialog = false
            }
        )
    }

    // Bestätigung: Bestellnummer zurücksetzen
    if (showResetOrderNumberConfirm) {
        AlertDialog(
            onDismissRequest = { showResetOrderNumberConfirm = false },
            title = { Text("Bestellnummer zurücksetzen") },
            text = {
                Text("Möchten Sie die fortlaufende Bestellnummer wieder auf ${EscPosReceiptFormatter.formatOrderNumber(1)} zurücksetzen?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetOrderNumber()
                        showResetOrderNumberConfirm = false
                        Toast.makeText(
                            context,
                            "Bestellnummer auf ${EscPosReceiptFormatter.formatOrderNumber(1)} zurückgesetzt.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                ) {
                    Text("Zurücksetzen", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showResetOrderNumberConfirm = false }) {
                    Text("Abbrechen")
                }
            }
        )
    }

    // Vollbild Statistik Fenster
    if (showStatisticsDialog) {
        StatisticsDialog(
            transactions = viewModel.transactions,
            totalRevenue = viewModel.totalRevenue,
            catalogItems = viewModel.catalogItems,
            onDeleteDay = { dateStr -> viewModel.deleteDayFromStatistics(dateStr) },
            onUpdateDayArticles = { dateStr, inHouseArticles, takeawayArticles, noVatArticles ->
                viewModel.updateDayArticlesInStatistics(dateStr, inHouseArticles, takeawayArticles, noVatArticles)
            },
            onDismiss = { showStatisticsDialog = false }
        )
    }

    // Bestätigung: Artikel-Datenbank leeren
    if (showClearArticlesConfirm) {
        AlertDialog(
            onDismissRequest = { showClearArticlesConfirm = false },
            title = { Text("Artikel-Datenbank leeren") },
            text = { Text("Möchten Sie wirklich alle Artikel aus der Datenbank löschen? Dies kann nicht rückgängig gemacht werden.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearArticleDatabase()
                        showClearArticlesConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RedButtonColor,
                        contentColor = RedButtonTextColor
                    )
                ) {
                    Text("Artikel leeren", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showClearArticlesConfirm = false }) {
                    Text("Abbrechen")
                }
            }
        )
    }

    // Bestätigung: Statistik-Datenbank leeren
    if (showClearStatisticsConfirm) {
        AlertDialog(
            onDismissRequest = { showClearStatisticsConfirm = false },
            title = { Text("Statistik-Datenbank leeren") },
            text = { Text("Möchten Sie wirklich die gesamte Statistik und alle Verkaufsdaten löschen? Dies kann nicht rückgängig gemacht werden.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearStatisticsDatabase()
                        showClearStatisticsConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RedButtonColor,
                        contentColor = RedButtonTextColor
                    )
                ) {
                    Text("Statistik leeren", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showClearStatisticsConfirm = false }) {
                    Text("Abbrechen")
                }
            }
        )
    }

    // Dialog: Neuen Artikel hinzufügen
    if (showAddItemDialog) {
        AddEditItemDialog(
            title = "Neuen Artikel hinzufügen",
            initialName = "",
            initialPrice = "",
            onDismiss = { showAddItemDialog = false },
            onConfirm = { name, price ->
                viewModel.addCatalogItem(name, price)
                showAddItemDialog = false
            }
        )
    }

    // Dialog: Artikel bearbeiten
    itemToEdit?.let { targetItem ->
        AddEditItemDialog(
            title = "Artikel bearbeiten",
            initialName = targetItem.name,
            initialPrice = String.format(Locale.GERMAN, "%.2f", targetItem.price),
            onDismiss = { itemToEditId = null },
            onConfirm = { name, price ->
                viewModel.updateCatalogItem(targetItem.id, name, price)
                itemToEditId = null
            }
        )
    }

    // Menü aufrufen bei langem Drücken auf ein Artikelquadrat
    itemForContextMenu?.let { targetItem ->
        AlertDialog(
            onDismissRequest = { itemForContextMenuId = null },
            title = { Text(text = targetItem.name, fontWeight = FontWeight.Bold) },
            text = { Text("Preis: ${formatPrice(targetItem.price)}\nWas möchten Sie mit diesem Artikel tun?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        itemToEditId = targetItem.id
                        itemForContextMenuId = null
                    }
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Bearbeiten")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        itemToDeleteConfirmId = targetItem.id
                        itemForContextMenuId = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = RedButtonColor)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Löschen")
                }
            }
        )
    }

    // Bestätigung zum Einzel-Löschen
    itemToDeleteConfirm?.let { targetItem ->
        AlertDialog(
            onDismissRequest = { itemToDeleteConfirmId = null },
            title = { Text("Artikel löschen") },
            text = { Text("Möchten Sie \"${targetItem.name}\" wirklich aus der Preisliste löschen?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCatalogItem(targetItem)
                        itemToDeleteConfirmId = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RedButtonColor,
                        contentColor = RedButtonTextColor
                    )
                ) {
                    Text("Löschen", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { itemToDeleteConfirmId = null }) {
                    Text("Abbrechen")
                }
            }
        )
    }
}

@Composable
fun CatalogGridSection(
    items: List<CatalogItem>,
    articleSquareScale: Float,
    isVatOverlayVisible: Boolean,
    onSelectDiningOption: (DiningOption) -> Unit,
    onDismissVatOverlay: () -> Unit,
    onItemClick: (CatalogItem) -> Unit,
    onItemLongClick: (CatalogItem) -> Unit,
    onAddNewItemClick: () -> Unit,
    onOpenSideMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Artikel",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = onOpenSideMenu,
                        modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menü öffnen",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            val minCardSize = 100.dp * articleSquareScale

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = minCardSize),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { it.id }) { item ->
                    ItemSquareCard(
                        item = item,
                        scale = articleSquareScale,
                        onClick = { onItemClick(item) },
                        onLongClick = { onItemLongClick(item) }
                    )
                }
                item(key = "add_new_item_square") {
                    AddItemSquareCard(
                        scale = articleSquareScale,
                        onClick = onAddNewItemClick
                    )
                }
            }
        }

        // Steuern-Overlay STRIKT NUR über dem Artikel-Grid
        if (isVatOverlayVisible) {
            Surface(
                color = Color.Black.copy(alpha = 0.7f),
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismissVatOverlay
                    )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .padding(16.dp)
                            .clickable(enabled = false) {}
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Verzehrart wählen",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Bitte wählen Sie die Steuerklasse für diese Bestellung:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Button(
                                onClick = { onSelectDiningOption(DiningOption.IN_HOUSE) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = "Im Haus (19% USt.)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = { onSelectDiningOption(DiningOption.TAKEAWAY) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = "Zum Mitnehmen (7% USt.)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            TextButton(onClick = onDismissVatOverlay) {
                                Text("Abbrechen")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AutoResizedText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = 2,
    minFontSize: TextUnit = 9.sp
) {
    var resizedTextStyle by remember(text, style) { mutableStateOf(style) }
    var shouldDraw by remember(text, style) { mutableStateOf(false) }

    Text(
        text = text,
        modifier = modifier.drawWithContent {
            if (shouldDraw) {
                drawContent()
            }
        },
        color = color,
        fontWeight = fontWeight,
        textAlign = textAlign,
        maxLines = maxLines,
        softWrap = true,
        overflow = TextOverflow.Ellipsis,
        style = resizedTextStyle,
        onTextLayout = { result ->
            if (result.hasVisualOverflow && resizedTextStyle.fontSize > minFontSize) {
                resizedTextStyle = resizedTextStyle.copy(
                    fontSize = (resizedTextStyle.fontSize.value * 0.9f).sp
                )
            } else {
                shouldDraw = true
            }
        }
    )
}

@Composable
fun ItemSquareCard(
    item: CatalogItem,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    scale: Float = 1.0f
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape((12 * scale).dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding((8 * scale).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            val baseFontSize = when {
                item.name.length > 15 -> (11 * scale).sp
                item.name.length > 10 -> (13 * scale).sp
                item.name.length > 7 -> (14.5 * scale).sp
                else -> (16 * scale).sp
            }

            AutoResizedText(
                text = item.name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = baseFontSize,
                    lineBreak = LineBreak.Heading,
                    hyphens = Hyphens.Auto
                ),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                minFontSize = (9 * scale).sp,
                modifier = Modifier.padding(top = (4 * scale).dp)
            )

            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                shape = RoundedCornerShape((8 * scale).dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = formatPrice(item.price),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = (14 * scale).sp
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(
                        vertical = (4 * scale).dp,
                        horizontal = (2 * scale).dp
                    )
                )
            }
        }
    }
}

@Composable
fun AddItemSquareCard(
    scale: Float = 1.0f,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        onClick = onClick,
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape((12 * scale).dp),
        modifier = modifier.aspectRatio(1f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding((8 * scale).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Artikel hinzufügen",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size((36 * scale).dp)
            )
            Spacer(modifier = Modifier.height((4 * scale).dp))
            Text(
                text = "+ Artikel",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = (14 * scale).sp
                ),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CartSection(
    cartItems: List<CartItem>,
    totalPrice: Double,
    selectedDiningOption: DiningOption?,
    showVatOverlayEnabled: Boolean,
    onOpenVatOverlay: () -> Unit,
    onRemoveOne: (CartItem) -> Unit,
    onRemoveEntireLine: (CartItem) -> Unit,
    onCheckoutNextCustomer: () -> Unit,
    onOpenChangeCalculator: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Warenkorb",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = onCheckoutNextCustomer,
                enabled = cartItems.isNotEmpty(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Nächster Kunde", fontWeight = FontWeight.Bold)
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        // USt.-Badges im Warenkorb
        val effectiveDiningOption = if (showVatOverlayEnabled) selectedDiningOption else DiningOption.NO_VAT
        Surface(
            color = when (effectiveDiningOption) {
                DiningOption.IN_HOUSE -> MaterialTheme.colorScheme.primaryContainer
                DiningOption.TAKEAWAY -> MaterialTheme.colorScheme.secondaryContainer
                DiningOption.NO_VAT, null -> MaterialTheme.colorScheme.surfaceVariant
            },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (showVatOverlayEnabled) {
                            selectedDiningOption?.formattedLabel ?: "Verzehrart wählen"
                        } else {
                            DiningOption.NO_VAT.formattedLabel
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (showVatOverlayEnabled) {
                    OutlinedButton(
                        onClick = onOpenVatOverlay,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("Ändern",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Warenkorb ist leer\nKlicke auf einen Artikel",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(cartItems, key = { it.item.id }) { cartItem ->
                    CartItemRow(
                        cartItem = cartItem,
                        onRemoveOne = { onRemoveOne(cartItem) },
                        onRemoveEntireLine = { onRemoveEntireLine(cartItem) }
                    )
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        Card(
            onClick = {
                if (cartItems.isNotEmpty()) {
                    onOpenChangeCalculator()
                }
            },
            enabled = cartItems.isNotEmpty(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Gesamtpreis",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                    )
                    if (cartItems.isNotEmpty()) {
                        Text(
                            text = "Rückgeldrechner",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text(
                    text = formatPrice(totalPrice),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
fun CartItemRow(
    cartItem: CartItem,
    onRemoveOne: () -> Unit,
    onRemoveEntireLine: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp)
            ) {
                Text(
                    text = "${cartItem.quantity}x ${cartItem.item.name}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatPrice(cartItem.item.price)} / Stk.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = formatPrice(cartItem.totalPrice),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilledTonalIconButton(
                    onClick = onRemoveOne,
                    modifier = Modifier
                        .width(42.dp)
                        .height(36.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Ein Stück entfernen",
                        modifier = Modifier.size(20.dp)
                    )
                }

                FilledTonalIconButton(
                    onClick = onRemoveEntireLine,
                    modifier = Modifier
                        .width(42.dp)
                        .height(36.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Zeile entfernen",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SideMenuSubMenuCard(
    title: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Einklappen" else "Ausklappen",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    content()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SideMenuSheet(
    themeMode: ThemeMode,
    uiScale: Float,
    articleSquareScale: Float,
    cartSizeScale: Float,
    showVatOverlayEnabled: Boolean,
    onToggleVatOverlayEnabled: (Boolean) -> Unit,
    printerEnabled: Boolean,
    selectedPrinterName: String?,
    selectedPrinterAddress: String?,
    onEditReceiptHeaderClick: () -> Unit,
    orderNumber: Int,
    onTogglePrinterEnabled: (Boolean) -> Unit,
    onSelectPrinterClick: () -> Unit,
    onPrintLastReceipt: () -> Unit,
    onResetOrderNumberClick: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onUiScaleChange: (Float) -> Unit,
    onArticleSquareScaleChange: (Float) -> Unit,
    onCartSizeScaleChange: (Float) -> Unit,
    onOpenStatistics: () -> Unit,
    onClearArticlesClick: () -> Unit,
    onClearStatisticsClick: () -> Unit,
    onDismiss: () -> Unit
) {
    var layoutDesignExpanded by rememberSaveable { mutableStateOf(false) }
    var ustExpanded by rememberSaveable { mutableStateOf(false) }
    var printerExpanded by rememberSaveable { mutableStateOf(false) }
    var databaseExpanded by rememberSaveable { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.CenterEnd
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.85f)
                    .widthIn(max = 400.dp)
                    .clickable(enabled = false) {}
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Settings,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Menü",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            IconButton(onClick = onDismiss,
                                    modifier = Modifier.size(56.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Schließen",
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        HorizontalDivider()
                    }

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 1. "Statistik anzeigen"
                        item {
                            Button(
                                onClick = {
                                    onDismiss()
                                    onOpenStatistics()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.BarChart, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Statistik anzeigen", fontWeight = FontWeight.Bold)
                            }
                        }

                        // 2. Layout/Design
                        item {
                            SideMenuSubMenuCard(
                                title = "Layout/Design",
                                icon = Icons.Default.Palette,
                                expanded = layoutDesignExpanded,
                                onToggleExpand = { layoutDesignExpanded = !layoutDesignExpanded }
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "Erscheinungsbild",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FilterChip(
                                            selected = themeMode == ThemeMode.SYSTEM,
                                            onClick = { onThemeModeChange(ThemeMode.SYSTEM) },
                                            label = { Text("System") },
                                            modifier = Modifier.weight(1f)
                                        )
                                        FilterChip(
                                            selected = themeMode == ThemeMode.LIGHT,
                                            onClick = { onThemeModeChange(ThemeMode.LIGHT) },
                                            label = { Text("Hell") },
                                            modifier = Modifier.weight(1f)
                                        )
                                        FilterChip(
                                            selected = themeMode == ThemeMode.DARK,
                                            onClick = { onThemeModeChange(ThemeMode.DARK) },
                                            label = { Text("Dunkel") },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "UI-Skalierung",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = String.format(Locale.GERMAN, "%.1fx", uiScale),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Slider(
                                        value = uiScale,
                                        onValueChange = onUiScaleChange,
                                        valueRange = 1.0f..2.0f,
                                        steps = 9,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Artikelquadrat-Skalierung",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = String.format(Locale.GERMAN, "%.1fx", articleSquareScale),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Slider(
                                        value = articleSquareScale,
                                        onValueChange = onArticleSquareScaleChange,
                                        valueRange = 1.0f..2.0f,
                                        steps = 9,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Warenkorbgröße",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = String.format(Locale.GERMAN, "%.1fx", cartSizeScale),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Slider(
                                        value = cartSizeScale,
                                        onValueChange = onCartSizeScaleChange,
                                        valueRange = 1.0f..2.0f,
                                        steps = 9,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        // 3. USt.
                        item {
                            SideMenuSubMenuCard(
                                title = "USt.",
                                icon = Icons.Default.Percent,
                                expanded = ustExpanded,
                                onToggleExpand = { ustExpanded = !ustExpanded }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 8.dp)
                                    ) {
                                        Text(
                                            text = "USt.-Einschalten",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Ein: Overlay (19% / 7%)\nAus: Ohne USt. (0%)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = showVatOverlayEnabled,
                                        onCheckedChange = onToggleVatOverlayEnabled
                                    )
                                }
                            }
                        }

                        // 4. Bondrucker
                        item {
                            SideMenuSubMenuCard(
                                title = "Bondrucker",
                                icon = Icons.Default.Print,
                                expanded = printerExpanded,
                                onToggleExpand = { printerExpanded = !printerExpanded }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 8.dp)
                                    ) {
                                        Text(
                                            text = "Drucker aktivieren",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (!selectedPrinterAddress.isNullOrBlank()) {
                                                "${selectedPrinterName ?: "Drucker"} ($selectedPrinterAddress)"
                                            } else {
                                                "Kein Drucker ausgewählt"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Switch(
                                        checked = printerEnabled,
                                        onCheckedChange = onTogglePrinterEnabled
                                    )
                                }

                                OutlinedButton(
                                    onClick = onSelectPrinterClick,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bluetooth,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Bluetooth-Drucker auswählen",
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                OutlinedButton(
                                    onClick = onPrintLastReceipt,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Print,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Letzten Bon nochmals drucken",
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                OutlinedButton(
                                    onClick = onEditReceiptHeaderClick,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Bon-Kopfzeilen bearbeiten",
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Nächste Bestellnummer",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = EscPosReceiptFormatter.formatOrderNumber(orderNumber),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    TextButton(onClick = onResetOrderNumberClick) {
                                        Icon(
                                            imageVector = Icons.Default.RestartAlt,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Zurücksetzen")
                                    }
                                }
                            }
                        }
                    }

                    // 5. Datenbank (Ganz unten!)
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(modifier = Modifier.padding(bottom = 4.dp))

                        SideMenuSubMenuCard(
                            title = "Datenbank",
                            icon = Icons.Default.Storage,
                            expanded = databaseExpanded,
                            onToggleExpand = { databaseExpanded = !databaseExpanded }
                        ) {
                            Button(
                                onClick = {
                                    onDismiss()
                                    onClearArticlesClick()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RedButtonColor,
                                    contentColor = RedButtonTextColor
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                            ) {
                                Icon(Icons.Default.DeleteForever, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Artikel leeren", fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    onDismiss()
                                    onClearStatisticsClick()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RedButtonColor,
                                    contentColor = RedButtonTextColor
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                            ) {
                                Icon(Icons.Default.DeleteSweep, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Statistik leeren", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsDialog(
    transactions: List<Transaction>,
    totalRevenue: Double,
    catalogItems: List<CatalogItem>,
    onDeleteDay: (dateString: String) -> Unit,
    onUpdateDayArticles: (dateString: String, inHouseArticles: List<DailyArticleSummary>, takeawayArticles: List<DailyArticleSummary>, noVatArticles: List<DailyArticleSummary>) -> Unit,
    onDismiss: () -> Unit
) {
    val dailySummaries = getDailySalesSummaries(transactions)
    val vatBreakdown = calculateVatBreakdown(transactions)

    var showExportDialog by rememberSaveable { mutableStateOf(false) }
    var dayForContextMenuDate by rememberSaveable { mutableStateOf<String?>(null) }
    var dayToEditDate by rememberSaveable { mutableStateOf<String?>(null) }
    var dayToDeleteConfirmDate by rememberSaveable { mutableStateOf<String?>(null) }

    val dayForContextMenu = dailySummaries.find { it.dateString == dayForContextMenuDate }
    val dayToEdit = dailySummaries.find { it.dateString == dayToEditDate }
    val dayToDeleteConfirm = dailySummaries.find { it.dateString == dayToDeleteConfirmDate }

    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.BarChart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text("Statistik", fontWeight = FontWeight.Bold)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Zurück",
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    },
                    actions = {
                        Button(
                            onClick = { showExportDialog = true },
                            modifier = Modifier.padding(end = 12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export", fontWeight = FontWeight.Bold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                )
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Gesamteinnahmen (Brutto)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                            Text(
                                text = formatPrice(totalRevenue),
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${dailySummaries.size} Tage\naufgezeichnet",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Steuerliche Aufschlüsselung Karte (nur anzeigen, wenn versteuerte Verkäufe existieren)
                if (vatBreakdown.totalGross > 0.0) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Steuerliche Aufschlüsselung",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            HorizontalDivider()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("19% USt.:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${formatPrice(vatBreakdown.inHouseGross)} (Netto: ${formatPrice(vatBreakdown.inHouseNet)} | USt: ${formatPrice(vatBreakdown.inHouseVat)})",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("7% USt.:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${formatPrice(vatBreakdown.takeawayGross)} (Netto: ${formatPrice(vatBreakdown.takeawayNet)} | USt: ${formatPrice(vatBreakdown.takeawayVat)})",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            HorizontalDivider()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Gesamt:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "Netto: ${formatPrice(vatBreakdown.totalNet)} | USt: ${formatPrice(vatBreakdown.totalVat)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                HorizontalDivider()

                if (dailySummaries.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Noch keine Verkäufe in der Datenbank vorhanden",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(dailySummaries, key = { it.dateString }) { dailySales ->
                            DailySalesCard(
                                dailySales = dailySales,
                                onLongClick = { dayForContextMenuDate = dailySales.dateString }
                            )
                        }
                    }
                }
            }
        }
    }

    // Kontextmenü-Popup für einen einzelnen Tag
    dayForContextMenu?.let { day ->
        AlertDialog(
            onDismissRequest = { dayForContextMenuDate = null },
            title = { Text("Tag: ${day.dateString}", fontWeight = FontWeight.Bold) },
            text = {
                Text("Tagesumsatz: ${formatPrice(day.dayTotalRevenue)}\n\nWas möchten Sie mit den Daten dieses Tages tun?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        dayToEditDate = day.dateString
                        dayForContextMenuDate = null
                    }
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Bearbeiten")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        dayToDeleteConfirmDate = day.dateString
                        dayForContextMenuDate = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = RedButtonColor)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tag löschen")
                }
            }
        )
    }

    // Bestätigung für Tag-Löschen
    dayToDeleteConfirm?.let { day ->
        AlertDialog(
            onDismissRequest = { dayToDeleteConfirmDate = null },
            title = { Text("Tag aus Statistik löschen") },
            text = { Text("Möchten Sie alle Verkäufe vom ${day.dateString} (Tagesumsatz: ${formatPrice(day.dayTotalRevenue)}) wirklich aus der Statistik löschen?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDay(day.dateString)
                        dayToDeleteConfirmDate = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RedButtonColor,
                        contentColor = RedButtonTextColor
                    )
                ) {
                    Text("Tag löschen", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { dayToDeleteConfirmDate = null }) {
                    Text("Abbrechen")
                }
            }
        )
    }

    // Tag bearbeiten Dialog
    dayToEdit?.let { day ->
        EditDailySalesDialog(
            dailySales = day,
            catalogItems = catalogItems,
            onDismiss = { dayToEditDate = null },
            onConfirm = { inHouseArticles, takeawayArticles, noVatArticles ->
                onUpdateDayArticles(day.dateString, inHouseArticles, takeawayArticles, noVatArticles)
                dayToEditDate = null
            }
        )
    }

    if (showExportDialog) {
        ExportDialog(
            onDismiss = { showExportDialog = false },
            onExportSelected = { format ->
                showExportDialog = false
                val savedPath = exportStatisticsToDownloads(context, format, dailySummaries, totalRevenue, transactions)
                if (savedPath != null) {
                    Toast.makeText(
                        context,
                        "Export erfolgreich im Download-Ordner gespeichert:\n$savedPath",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Toast.makeText(
                        context,
                        "Fehler beim Exportieren der Datei.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }
}

@Composable
fun EditDailySalesDialog(
    dailySales: DailySalesSummary,
    catalogItems: List<CatalogItem>,
    onDismiss: () -> Unit,
    onConfirm: (inHouseArticles: List<DailyArticleSummary>, takeawayArticles: List<DailyArticleSummary>, noVatArticles: List<DailyArticleSummary>) -> Unit
) {
    val initialTab = when {
        dailySales.inHouseArticles.isNotEmpty() -> DiningOption.IN_HOUSE.name
        dailySales.takeawayArticles.isNotEmpty() -> DiningOption.TAKEAWAY.name
        dailySales.noVatArticles.isNotEmpty() -> DiningOption.NO_VAT.name
        else -> DiningOption.IN_HOUSE.name
    }
    var selectedTab by rememberSaveable { mutableStateOf(initialTab) }
    var editedInHouseArticles by remember {
        mutableStateOf(dailySales.inHouseArticles.map { it.copy() })
    }
    var editedTakeawayArticles by remember {
        mutableStateOf(dailySales.takeawayArticles.map { it.copy() })
    }
    var editedNoVatArticles by remember {
        mutableStateOf(dailySales.noVatArticles.map { it.copy() })
    }
    var showAddCatalogItemDialog by rememberSaveable { mutableStateOf(false) }

    val selectedOption = try {
        DiningOption.valueOf(selectedTab)
    } catch (_: Exception) {
        DiningOption.IN_HOUSE
    }

    val activeArticles = when (selectedOption) {
        DiningOption.IN_HOUSE -> editedInHouseArticles
        DiningOption.TAKEAWAY -> editedTakeawayArticles
        DiningOption.NO_VAT -> editedNoVatArticles
    }

    fun updateActiveArticles(updatedList: List<DailyArticleSummary>) {
        when (selectedOption) {
            DiningOption.IN_HOUSE -> editedInHouseArticles = updatedList
            DiningOption.TAKEAWAY -> editedTakeawayArticles = updatedList
            DiningOption.NO_VAT -> editedNoVatArticles = updatedList
        }
    }

    val selectedOptionDisplay = when (selectedOption) {
        DiningOption.IN_HOUSE -> "Im Haus (19%)"
        DiningOption.TAKEAWAY -> "Mitnehmen (7%)"
        DiningOption.NO_VAT -> "Ohne USt. (0%)"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Verkäufe am ${dailySales.dateString} bearbeiten", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // FilterChips zum Wechseln der Steuerklasse / Verzehrart
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedOption == DiningOption.IN_HOUSE,
                        onClick = { selectedTab = DiningOption.IN_HOUSE.name },
                        label = { Text("19%", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedOption == DiningOption.TAKEAWAY,
                        onClick = { selectedTab = DiningOption.TAKEAWAY.name },
                        label = { Text("7%", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedOption == DiningOption.NO_VAT,
                        onClick = { selectedTab = DiningOption.NO_VAT.name },
                        label = { Text("0%", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider()

                if (activeArticles.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Keine Artikel '$selectedOptionDisplay' für diesen Tag.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(activeArticles, key = { it.articleName }) { article ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = article.articleName,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = "${formatPrice(article.totalRevenue)} gesamt",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                val unitPrice = if (article.totalQuantity > 0) article.totalRevenue / article.totalQuantity else 0.0
                                                val newQty = article.totalQuantity - 1
                                                val updatedList = if (newQty <= 0) {
                                                    activeArticles.filter { it.articleName != article.articleName }
                                                } else {
                                                    activeArticles.map {
                                                        if (it.articleName == article.articleName) {
                                                            it.copy(totalQuantity = newQty, totalRevenue = unitPrice * newQty)
                                                        } else it
                                                    }
                                                }
                                                updateActiveArticles(updatedList)
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Remove,
                                                contentDescription = "Ein Stück verringern",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        Text(
                                            text = "${article.totalQuantity}x",
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )

                                        IconButton(
                                            onClick = {
                                                val unitPrice = if (article.totalQuantity > 0) article.totalRevenue / article.totalQuantity else 0.0
                                                val newQty = article.totalQuantity + 1
                                                val updatedList = activeArticles.map {
                                                    if (it.articleName == article.articleName) {
                                                        it.copy(totalQuantity = newQty, totalRevenue = unitPrice * newQty)
                                                    } else it
                                                }
                                                updateActiveArticles(updatedList)
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "Ein Stück hinzufügen",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                updateActiveArticles(activeArticles.filter { it.articleName != article.articleName })
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Artikel entfernen",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()

                Button(
                    onClick = { showAddCatalogItemDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "+ Artikel für '$selectedOptionDisplay'",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(editedInHouseArticles, editedTakeawayArticles, editedNoVatArticles)
                }
            ) {
                Text("Speichern")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Abbrechen")
            }
        }
    )

    if (showAddCatalogItemDialog) {
        AlertDialog(
            onDismissRequest = { showAddCatalogItemDialog = false },
            title = {
                Text(
                    text = "Artikel für '$selectedOptionDisplay' wählen",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                if (catalogItems.isEmpty()) {
                    Text("Keine Artikel in der Artikel-Datenbank vorhanden. Bitte legen Sie zuerst Artikel an.")
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                    ) {
                        items(catalogItems, key = { it.id }) { catItem ->
                            OutlinedCard(
                                onClick = {
                                    val existing = activeArticles.find { it.articleName == catItem.name }
                                    val newList = if (existing != null) {
                                        val unitPrice = catItem.price
                                        val newQty = existing.totalQuantity + 1
                                        activeArticles.map {
                                            if (it.articleName == catItem.name) {
                                                it.copy(totalQuantity = newQty, totalRevenue = unitPrice * newQty)
                                            } else it
                                        }
                                    } else {
                                        activeArticles + DailyArticleSummary(
                                            articleName = catItem.name,
                                            totalQuantity = 1,
                                            totalRevenue = catItem.price
                                        )
                                    }

                                    updateActiveArticles(newList)
                                    showAddCatalogItemDialog = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = catItem.name,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = formatPrice(catItem.price),
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                OutlinedButton(onClick = { showAddCatalogItemDialog = false }) {
                    Text("Abbrechen")
                }
            }
        )
    }
}

@Composable
fun DailySalesCard(
    dailySales: DailySalesSummary,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                onClick = {},
                onLongClick = onLongClick
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = dailySales.dateString,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${dailySales.dayTotalQuantity} Artikel verkaufte Menge",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = formatPrice(dailySales.dayTotalRevenue),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider()

            val articleGroups = listOf(
                Triple("Im Haus (19% USt.):", dailySales.inHouseArticles, MaterialTheme.colorScheme.primary),
                Triple("Zum Mitnehmen (7% USt.):", dailySales.takeawayArticles, MaterialTheme.colorScheme.primary),
                Triple("Ohne Umsatzsteuer (0%):", dailySales.noVatArticles, MaterialTheme.colorScheme.primary)
            ).filter { it.second.isNotEmpty() }

            articleGroups.forEachIndexed { index, (header, articles, accentColor) ->
                if (index > 0) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                }
                Text(
                    text = header,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(start = 6.dp)
                ) {
                    articles.forEach { article ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${article.totalQuantity}x ${article.articleName}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formatPrice(article.totalRevenue),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                        }
                    }
                }
            }

            // Tagesweise steuerliche Aufschlüsselung (nur anzeigen, wenn versteuerte Verkäufe existieren)
            val vat = dailySales.vatBreakdown
            if (vat.inHouseGross > 0.0 || vat.takeawayGross > 0.0) {
                HorizontalDivider()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Steuern an diesem Tag:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (vat.inHouseGross > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("• 19% USt.:", style = MaterialTheme.typography.labelSmall)
                            Text(
                                "${formatPrice(vat.inHouseGross)} (Netto: ${formatPrice(vat.inHouseNet)} | USt: ${formatPrice(vat.inHouseVat)})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    if (vat.takeawayGross > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("• 7% USt.:", style = MaterialTheme.typography.labelSmall)
                            Text(
                                "${formatPrice(vat.takeawayGross)} (Netto: ${formatPrice(vat.takeawayNet)} | USt: ${formatPrice(vat.takeawayVat)})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("• Summe Tag:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Netto: ${formatPrice(vat.totalNet)} | USt: ${formatPrice(vat.totalVat)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditItemDialog(
    title: String,
    initialName: String,
    initialPrice: String,
    onDismiss: () -> Unit,
    onConfirm: (String, Double) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var priceText by remember { mutableStateOf(initialPrice) }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Artikelname") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = priceText,
                    onValueChange = {
                        priceText = it
                        isError = false
                    },
                    label = { Text("Preis in € (z. B. 2,50)") },
                    singleLine = true,
                    isError = isError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isError) {
                    Text(
                        text = "Bitte geben Sie einen gültigen Preis ein.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedPrice = priceText.replace(",", ".").toDoubleOrNull()
                    if (name.isNotBlank() && parsedPrice != null && parsedPrice >= 0) {
                        onConfirm(name.trim(), parsedPrice)
                    } else {
                        isError = true
                    }
                }
            ) {
                Text("Speichern")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Abbrechen")
            }
        }
    )
}

@Composable
fun ExportDialog(
    onDismiss: () -> Unit,
    onExportSelected: (ExportFormat) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Statistik exportieren", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("In welchem Format möchten Sie die Verkaufsdaten im Download-Ordner speichern?")

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                OutlinedCard(
                    onClick = { onExportSelected(ExportFormat.PDF) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📄 PDF-Dokument (.pdf)", fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedCard(
                    onClick = { onExportSelected(ExportFormat.EXCEL_CSV) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📊 Excel / CSV-Tabelle (.csv)", fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedCard(
                    onClick = { onExportSelected(ExportFormat.NATIVE_JSON) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("💾 JSON-Datenbank (.json)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Abbrechen")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangeCalculatorDialog(
    totalPrice: Double,
    onCheckoutNextCustomer: () -> Unit,
    onDismiss: () -> Unit
) {
    var givenAmount by rememberSaveable { mutableDoubleStateOf(0.0) }
    var selectedCounts by rememberSaveable {
        mutableStateOf(mapOf<Double, Int>())
    }

    val change = givenAmount - totalPrice
    val isEnough = givenAmount >= totalPrice - 0.001

    val configuration = LocalConfiguration.current
    val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT

    val denominationList = listOf(
        50.00 to "50 €",
        20.00 to "20 €",
        10.00 to "10 €",
        5.00 to "5 €",
        2.00 to "2 €",
        1.00 to "1 €",
        0.50 to "0,50 €",
        0.20 to "0,20 €",
        0.10 to "0,10 €"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.Payments,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text("Rückgeldrechner", fontWeight = FontWeight.Bold)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, modifier = Modifier.size(36.dp), contentDescription = "Zurück")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                )
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            if (isPortrait) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Gesamtpreis",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        text = formatPrice(totalPrice),
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Gegeben",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        text = formatPrice(givenAmount),
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    givenAmount = totalPrice
                                    selectedCounts = emptyMap()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Passt genau", textAlign = TextAlign.Center)
                            }
                            OutlinedButton(
                                onClick = {
                                    givenAmount = 0.0
                                    selectedCounts = emptyMap()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Gegeben zurücksetzen", textAlign = TextAlign.Center)
                            }
                        }

                        Text(
                            text = "Geldscheine & Münzen antippen:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(denominationList) { (value, label) ->
                                val count = selectedCounts[value] ?: 0
                                Card(
                                    onClick = {
                                        givenAmount += value
                                        selectedCounts = selectedCounts + (value to (count + 1))
                                    },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (value >= 5.0) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiaryContainer
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.aspectRatio(1.2f)
                                ) {
                                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                        val cardHeight = maxHeight.value
                                        val dynamicFontSize = (cardHeight * 0.32f).sp
                                        val dynamicBadgeFontSize = (cardHeight * 0.18f).sp

                                        Text(
                                            text = label,
                                            fontSize = dynamicFontSize,
                                            fontWeight = FontWeight.ExtraBold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            modifier = Modifier.align(Alignment.Center)
                                        )

                                        if (count > 0) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primary,
                                                shape = RoundedCornerShape(topStart = 8.dp, bottomEnd = 12.dp),
                                                modifier = Modifier.align(Alignment.BottomEnd)
                                            ) {
                                                Text(
                                                    text = "${count}x",
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    fontSize = dynamicBadgeFontSize,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isEnough) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.errorContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isEnough) "Rückgeld:" else "Noch zu zahlen:",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isEnough) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = formatPrice(if (isEnough) change else (totalPrice - givenAmount)),
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isEnough) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onCheckoutNextCustomer()
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Nächster Kunde",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Geldscheine & Münzen antippen:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(denominationList) { (value, label) ->
                                val count = selectedCounts[value] ?: 0
                                Card(
                                    onClick = {
                                        givenAmount += value
                                        selectedCounts = selectedCounts + (value to (count + 1))
                                    },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (value >= 5.0) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiaryContainer
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.aspectRatio(1.2f)
                                ) {
                                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                        val cardHeight = maxHeight.value
                                        val dynamicFontSize = (cardHeight * 0.32f).sp
                                        val dynamicBadgeFontSize = (cardHeight * 0.18f).sp

                                        Text(
                                            text = label,
                                            fontSize = dynamicFontSize,
                                            fontWeight = FontWeight.ExtraBold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            modifier = Modifier.align(Alignment.Center)
                                        )

                                        if (count > 0) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primary,
                                                shape = RoundedCornerShape(topStart = 8.dp, bottomEnd = 10.dp),
                                                modifier = Modifier.align(Alignment.BottomEnd)
                                            ) {
                                                Text(
                                                    text = "${count}x",
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    fontSize = dynamicBadgeFontSize,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Gesamtpreis",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                        )
                                        Text(
                                            text = formatPrice(totalPrice),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Gegeben",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                        )
                                        Text(
                                            text = formatPrice(givenAmount),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        givenAmount = totalPrice
                                        selectedCounts = emptyMap()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Passt genau", textAlign = TextAlign.Center)
                                }
                                OutlinedButton(
                                    onClick = {
                                        givenAmount = 0.0
                                        selectedCounts = emptyMap()
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Zurücksetzen", textAlign = TextAlign.Center)
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isEnough) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.errorContainer
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isEnough) "Rückgeld:" else "Noch zu zahlen:",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isEnough) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Text(
                                        text = formatPrice(if (isEnough) change else (totalPrice - givenAmount)),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isEnough) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    onCheckoutNextCustomer()
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PersonAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Nächster Kunde",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun PrinterSelectionDialog(
    viewModel: KassenViewModel,
    selectedPrinterAddress: String?,
    onSelectPrinter: (PrinterDevice) -> Unit,
    onClearPrinter: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val pairedPrinters = remember { mutableStateListOf<PrinterDevice>() }
    val discoveredPrinters = remember { mutableStateListOf<PrinterDevice>() }
    var isScanning by remember { mutableStateOf(false) }

    val bluetoothEnabled = viewModel.isBluetoothEnabled()

    fun refreshPaired() {
        pairedPrinters.clear()
        pairedPrinters.addAll(viewModel.getPairedPrinters())
    }

    LaunchedEffect(Unit) {
        refreshPaired()
    }

    val scanPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.all { it }) {
            discoveredPrinters.clear()
            isScanning = viewModel.startPrinterDiscovery()
            if (!isScanning) {
                Toast.makeText(
                    context,
                    "Bluetooth-Suche konnte nicht gestartet werden.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            Toast.makeText(
                context,
                "Berechtigung für die Bluetooth-Suche wurde verweigert.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                when (intent?.action) {
                    BluetoothDevice.ACTION_FOUND -> {
                        val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                        } else {
                            @Suppress("DEPRECATION")
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        } ?: return
                        if (!viewModel.hasBluetoothConnectPermission()) return
                        val address = device.address ?: return
                        val name = try {
                            device.name?.takeIf { it.isNotBlank() } ?: "Unbekanntes Gerät"
                        } catch (_: SecurityException) {
                            "Unbekanntes Gerät"
                        }
                        val alreadyListed = pairedPrinters.any { it.address == address } ||
                            discoveredPrinters.any { it.address == address }
                        if (!alreadyListed) {
                            discoveredPrinters.add(PrinterDevice(name = name, address = address))
                        }
                    }
                    BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                        isScanning = false
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)

        onDispose {
            viewModel.cancelPrinterDiscovery()
            try {
                context.unregisterReceiver(receiver)
            } catch (_: IllegalArgumentException) {
                // Bereits abgemeldet
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bluetooth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text("Bluetooth-Drucker wählen", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!bluetoothEnabled) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Bluetooth ist derzeit ausgeschaltet. Bitte in den Android-Einstellungen aktivieren.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Gekoppelte Geräte",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { refreshPaired() }) {
                        Text("Aktualisieren")
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                ) {
                    if (pairedPrinters.isEmpty()) {
                        item {
                            Text(
                                text = "Keine gekoppelten Bluetooth-Geräte gefunden. Bitte Drucker zunächst in den Android-Bluetooth-Einstellungen koppeln oder unten suchen.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    } else {
                        items(pairedPrinters, key = { "paired_${it.address}" }) { device ->
                            PrinterDeviceRow(
                                device = device,
                                isSelected = device.address == selectedPrinterAddress,
                                onClick = { onSelectPrinter(device) }
                            )
                        }
                    }

                    if (discoveredPrinters.isNotEmpty()) {
                        item {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                            Text(
                                text = "Gefundene Geräte",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        items(discoveredPrinters, key = { "found_${it.address}" }) { device ->
                            PrinterDeviceRow(
                                device = device,
                                isSelected = device.address == selectedPrinterAddress,
                                onClick = { onSelectPrinter(device) }
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        if (isScanning) {
                            viewModel.cancelPrinterDiscovery()
                            isScanning = false
                        } else if (!viewModel.hasBluetoothScanPermission()) {
                            scanPermissionLauncher.launch(BluetoothEscPosPrinter.requiredScanPermissions())
                        } else {
                            discoveredPrinters.clear()
                            isScanning = viewModel.startPrinterDiscovery()
                            if (!isScanning && !viewModel.isBluetoothEnabled()) {
                                Toast.makeText(
                                    context,
                                    "Bitte zuerst Bluetooth einschalten.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Suche stoppen")
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.BluetoothSearching,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Nach Geräten suchen")
                    }
                }
            }
        },
        confirmButton = {
            if (!selectedPrinterAddress.isNullOrBlank()) {
                TextButton(
                    onClick = onClearPrinter,
                    colors = ButtonDefaults.textButtonColors(contentColor = RedButtonColor)
                ) {
                    Text("Auswahl entfernen")
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Schließen")
            }
        }
    )
}

@Composable
private fun PrinterDeviceRow(
    device: PrinterDevice,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = device.address,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Ausgewählt",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ReceiptHeaderDialog(
    initialHeaderLine1: String,
    initialHeaderLine2: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var line1 by remember { mutableStateOf(initialHeaderLine1) }
    var line2 by remember { mutableStateOf(initialHeaderLine2) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Bon-Kopfzeilen bearbeiten", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Geben Sie die Kopfzeilen an, die oben auf jedem ausgedruckten Bon erscheinen.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = line1,
                    onValueChange = { line1 = it },
                    label = { Text("Kopfzeile 1") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = line2,
                    onValueChange = { line2 = it },
                    label = { Text("Kopfzeile 2") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(line1, line2)
                }
            ) {
                Text("Speichern", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Abbrechen")
            }
        }
    )
}
