package de.tfc.kassenapp.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.tfc.kassenapp.model.CartItem
import de.tfc.kassenapp.model.CatalogItem
import de.tfc.kassenapp.model.DiningOption
import de.tfc.kassenapp.model.ThemeMode
import de.tfc.kassenapp.model.Transaction
import de.tfc.kassenapp.model.TransactionItem
import de.tfc.kassenapp.printer.BluetoothEscPosPrinter
import de.tfc.kassenapp.printer.EscPosReceiptFormatter
import de.tfc.kassenapp.printer.PrintJob
import de.tfc.kassenapp.printer.PrintResult
import de.tfc.kassenapp.printer.PrinterDevice
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

class KassenViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("kassenapp_prefs", Context.MODE_PRIVATE)
    private val bluetoothPrinter = BluetoothEscPosPrinter(application)

    val catalogItems = mutableStateListOf<CatalogItem>()
    val cartItems = mutableStateListOf<CartItem>()
    val transactions = mutableStateListOf<Transaction>()

    var themeMode by mutableStateOf(ThemeMode.SYSTEM)
        private set

    var uiScale by mutableFloatStateOf(1.0f)
        private set

    var articleSquareScale by mutableFloatStateOf(1.0f)
        private set

    var cartSizeScale by mutableFloatStateOf(1.0f)
        private set

    var showVatOverlayEnabled by mutableStateOf(true)
        private set

    var selectedDiningOption by mutableStateOf<DiningOption?>(null)
        private set

    var isVatOverlayVisible by mutableStateOf(false)
        private set

    var pendingItemToAdd by mutableStateOf<CatalogItem?>(null)
        private set

    var printerEnabled by mutableStateOf(false)
        private set

    var selectedPrinterName by mutableStateOf<String?>(null)
        private set

    var selectedPrinterAddress by mutableStateOf<String?>(null)
        private set

    var receiptHeaderLine1 by mutableStateOf(EscPosReceiptFormatter.DEFAULT_HEADER_LINE_1)
        private set

    var receiptHeaderLine2 by mutableStateOf(EscPosReceiptFormatter.DEFAULT_HEADER_LINE_2)
        private set

    var orderNumber by mutableIntStateOf(1)
        private set

    var isPrinting by mutableStateOf(false)
        private set

    var lastFailedPrintJob by mutableStateOf<PrintJob?>(null)
        private set

    var lastPrintJob by mutableStateOf<PrintJob?>(null)
        private set

    var printerErrorMessage by mutableStateOf<String?>(null)
        private set

    val totalPrice: Double
        get() = cartItems.sumOf { it.totalPrice }

    val totalRevenue: Double
        get() = transactions.sumOf { it.totalAmount }

    init {
        loadSettings()
        loadCatalog()
        loadTransactions()
    }

    private fun loadSettings() {
        val themeStr = prefs.getString("theme_mode", ThemeMode.SYSTEM.name)
        themeMode = try {
            ThemeMode.valueOf(themeStr ?: ThemeMode.SYSTEM.name)
        } catch (e: Exception) {
            ThemeMode.SYSTEM
        }
        uiScale = prefs.getFloat("ui_scale", 1.0f)
        articleSquareScale = prefs.getFloat("article_square_scale", 1.0f)
        cartSizeScale = prefs.getFloat("cart_size_scale", 1.0f)
        showVatOverlayEnabled = prefs.getBoolean("vat_overlay_enabled", true)
        printerEnabled = prefs.getBoolean("printer_enabled", false)
        selectedPrinterName = prefs.getString("printer_name", null)
        selectedPrinterAddress = prefs.getString("printer_address", null)
        receiptHeaderLine1 = prefs.getString("receipt_header_line_1", EscPosReceiptFormatter.DEFAULT_HEADER_LINE_1) ?: EscPosReceiptFormatter.DEFAULT_HEADER_LINE_1
        receiptHeaderLine2 = prefs.getString("receipt_header_line_2", EscPosReceiptFormatter.DEFAULT_HEADER_LINE_2) ?: EscPosReceiptFormatter.DEFAULT_HEADER_LINE_2
        orderNumber = prefs.getInt("next_order_number", 1).coerceAtLeast(1)
    }

    fun updateThemeMode(mode: ThemeMode) {
        themeMode = mode
        prefs.edit { putString("theme_mode", mode.name) }
    }

    fun updateUiScale(scale: Float) {
        val rounded = ((scale * 10f).roundToInt() / 10f).coerceIn(1.0f, 2.0f)
        uiScale = rounded
        prefs.edit { putFloat("ui_scale", rounded) }
    }

    fun updateArticleSquareScale(scale: Float) {
        val rounded = ((scale * 10f).roundToInt() / 10f).coerceIn(1.0f, 2.0f)
        articleSquareScale = rounded
        prefs.edit { putFloat("article_square_scale", rounded) }
    }

    fun updateCartSizeScale(scale: Float) {
        val rounded = ((scale * 10f).roundToInt() / 10f).coerceIn(1.0f, 2.0f)
        cartSizeScale = rounded
        prefs.edit { putFloat("cart_size_scale", rounded) }
    }

    fun toggleVatOverlayEnabled(enabled: Boolean) {
        showVatOverlayEnabled = enabled
        prefs.edit { putBoolean("vat_overlay_enabled", enabled) }
        if (!enabled) {
            isVatOverlayVisible = false
            pendingItemToAdd = null
            selectedDiningOption = null
        }
    }

    fun updateReceiptHeaderLine1(text: String) {
        receiptHeaderLine1 = text
        prefs.edit { putString("receipt_header_line_1", text) }
    }

    fun updateReceiptHeaderLine2(text: String) {
        receiptHeaderLine2 = text
        prefs.edit { putString("receipt_header_line_2", text) }
    }

    fun togglePrinterEnabled(enabled: Boolean) {
        printerEnabled = enabled
        prefs.edit { putBoolean("printer_enabled", enabled) }
        if (!enabled) {
            printerErrorMessage = null
        }
    }

    fun selectPrinter(device: PrinterDevice) {
        selectedPrinterName = device.name
        selectedPrinterAddress = device.address
        prefs.edit {
            putString("printer_name", device.name)
            putString("printer_address", device.address)
        }
    }

    fun clearSelectedPrinter() {
        selectedPrinterName = null
        selectedPrinterAddress = null
        prefs.edit {
            remove("printer_name")
            remove("printer_address")
        }
        bluetoothPrinter.disconnect()
    }

    fun resetOrderNumber() {
        orderNumber = 1
        prefs.edit { putInt("next_order_number", 1) }
    }

    fun clearPrinterError() {
        printerErrorMessage = null
    }

    fun retryLastPrint() {
        val job = lastFailedPrintJob ?: return
        val address = selectedPrinterAddress
        if (address.isNullOrBlank()) {
            printerErrorMessage = "Kein Bluetooth-Drucker ausgewählt."
            return
        }
        sendPrintJob(address, job)
    }

    fun printLastReceipt() {
        val address = selectedPrinterAddress
        if (address.isNullOrBlank()) {
            printerErrorMessage = "Kein Bluetooth-Drucker ausgewählt."
            return
        }
        val job = lastPrintJob ?: transactions.firstOrNull()?.let { tx ->
            PrintJob(
                orderNumber = tx.orderNumber,
                items = tx.items,
                timestamp = tx.timestamp
            )
        }
        if (job == null) {
            printerErrorMessage = "Kein letzter Bon vorhanden."
            return
        }
        sendPrintJob(address, job)
    }

    fun isBluetoothSupported(): Boolean = bluetoothPrinter.isBluetoothSupported()

    fun isBluetoothEnabled(): Boolean = bluetoothPrinter.isBluetoothEnabled()

    fun hasBluetoothConnectPermission(): Boolean = bluetoothPrinter.hasConnectPermission()

    fun hasBluetoothScanPermission(): Boolean = bluetoothPrinter.hasScanPermission()

    fun getPairedPrinters(): List<PrinterDevice> = bluetoothPrinter.getPairedPrinters()

    fun startPrinterDiscovery(): Boolean = bluetoothPrinter.startDiscovery()

    fun cancelPrinterDiscovery() = bluetoothPrinter.cancelDiscovery()

    private fun sendPrintJob(address: String, job: PrintJob) {
        viewModelScope.launch {
            isPrinting = true
            try {
                val bytes = EscPosReceiptFormatter.buildReceiptBytes(
                    orderNumber = job.orderNumber,
                    items = job.items,
                    timestamp = job.timestamp,
                    headerLine1 = receiptHeaderLine1,
                    headerLine2 = receiptHeaderLine2
                )
                when (val result = bluetoothPrinter.printReceipt(address, bytes)) {
                    is PrintResult.Success -> {
                        if (lastFailedPrintJob == job) {
                            lastFailedPrintJob = null
                        }
                    }
                    is PrintResult.Error -> {
                        lastFailedPrintJob = job
                        printerErrorMessage = "Bon ${EscPosReceiptFormatter.formatOrderNumber(job.orderNumber)}: ${result.message}"
                    }
                }
            } finally {
                isPrinting = false
            }
        }
    }

    fun selectDiningOption(option: DiningOption) {
        selectedDiningOption = option
        isVatOverlayVisible = false
        pendingItemToAdd?.let { item ->
            performAddToCart(item)
            pendingItemToAdd = null
        }
    }

    fun openVatOverlay() {
        isVatOverlayVisible = true
    }

    fun closeVatOverlay() {
        isVatOverlayVisible = false
        pendingItemToAdd = null
    }

    private fun loadCatalog() {
        val savedJson = prefs.getString("catalog_items", null)
        if (!savedJson.isNullOrEmpty()) {
            try {
                val jsonArray = JSONArray(savedJson)
                val loaded = mutableListOf<CatalogItem>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    loaded.add(
                        CatalogItem(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            price = obj.getDouble("price")
                        )
                    )
                }
                catalogItems.clear()
                catalogItems.addAll(loaded)
                return
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        catalogItems.clear()
    }

    private fun saveCatalog() {
        try {
            val jsonArray = JSONArray()
            for (item in catalogItems) {
                val obj = JSONObject()
                obj.put("id", item.id)
                obj.put("name", item.name)
                obj.put("price", item.price)
                jsonArray.put(obj)
            }
            prefs.edit { putString("catalog_items", jsonArray.toString()) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadTransactions() {
        val savedJson = prefs.getString("transactions_db", null)
        if (!savedJson.isNullOrEmpty()) {
            try {
                val jsonArray = JSONArray(savedJson)
                val loaded = mutableListOf<Transaction>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val id = obj.getString("id")
                    val timestamp = obj.getLong("timestamp")
                    val totalAmount = obj.getDouble("totalAmount")

                    val diningOptStr = if (obj.has("diningOption")) obj.getString("diningOption") else DiningOption.IN_HOUSE.name
                    val diningOpt = try {
                        DiningOption.valueOf(diningOptStr)
                    } catch (e: Exception) {
                        DiningOption.IN_HOUSE
                    }

                    val orderNumberVal = if (obj.has("orderNumber")) obj.getInt("orderNumber") else 1

                    val itemsArr = obj.getJSONArray("items")
                    val txItems = mutableListOf<TransactionItem>()
                    for (j in 0 until itemsArr.length()) {
                        val itemObj = itemsArr.getJSONObject(j)
                        txItems.add(
                            TransactionItem(
                                name = itemObj.getString("name"),
                                price = itemObj.getDouble("price"),
                                quantity = itemObj.getInt("quantity")
                            )
                        )
                    }

                    loaded.add(
                        Transaction(
                            id = id,
                            timestamp = timestamp,
                            items = txItems,
                            totalAmount = totalAmount,
                            diningOption = diningOpt,
                            orderNumber = orderNumberVal
                        )
                    )
                }
                transactions.clear()
                transactions.addAll(loaded.sortedByDescending { it.timestamp })
                return
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        transactions.clear()
    }

    private fun saveTransactions() {
        try {
            val jsonArray = JSONArray()
            for (tx in transactions) {
                val obj = JSONObject()
                obj.put("id", tx.id)
                obj.put("timestamp", tx.timestamp)
                obj.put("totalAmount", tx.totalAmount)
                obj.put("diningOption", tx.diningOption.name)
                obj.put("orderNumber", tx.orderNumber)

                val itemsArr = JSONArray()
                for (txItem in tx.items) {
                    val itemObj = JSONObject()
                    itemObj.put("name", txItem.name)
                    itemObj.put("price", txItem.price)
                    itemObj.put("quantity", txItem.quantity)
                    itemsArr.put(itemObj)
                }
                obj.put("items", itemsArr)

                jsonArray.put(obj)
            }
            prefs.edit { putString("transactions_db", jsonArray.toString()) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun checkoutNextCustomer(): Boolean {
        if (cartItems.isEmpty()) return false

        val txItems = cartItems.map {
            TransactionItem(
                name = it.item.name,
                price = it.item.price,
                quantity = it.quantity
            )
        }

        val diningOpt = if (showVatOverlayEnabled) {
            selectedDiningOption ?: DiningOption.IN_HOUSE
        } else {
            DiningOption.NO_VAT
        }

        val now = System.currentTimeMillis()
        val currentOrderNumber = orderNumber
        orderNumber = currentOrderNumber + 1
        prefs.edit { putInt("next_order_number", orderNumber) }

        val newTransaction = Transaction(
            timestamp = now,
            items = txItems,
            totalAmount = totalPrice,
            diningOption = diningOpt,
            orderNumber = currentOrderNumber
        )

        transactions.add(0, newTransaction)
        saveTransactions()
        cartItems.clear()

        val job = PrintJob(
            orderNumber = currentOrderNumber,
            items = txItems,
            timestamp = now
        )
        lastPrintJob = job

        if (printerEnabled) {
            val address = selectedPrinterAddress
            if (!address.isNullOrBlank()) {
                sendPrintJob(address, job)
            } else {
                lastFailedPrintJob = job
                printerErrorMessage = "Bondrucker aktiv, aber kein Drucker ausgewählt."
            }
        }
        return true
    }

    fun clearArticleDatabase() {
        catalogItems.clear()
        cartItems.clear()
        saveCatalog()
    }

    fun clearStatisticsDatabase() {
        transactions.clear()
        saveTransactions()
    }

    fun deleteDayFromStatistics(dateString: String) {
        val dateFormat = java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.GERMAN)
        transactions.removeAll { tx ->
            dateFormat.format(java.util.Date(tx.timestamp)) == dateString
        }
        saveTransactions()
    }

    fun updateDayArticlesInStatistics(
        dateString: String,
        inHouseArticles: List<de.tfc.kassenapp.ui.DailyArticleSummary>,
        takeawayArticles: List<de.tfc.kassenapp.ui.DailyArticleSummary>,
        noVatArticles: List<de.tfc.kassenapp.ui.DailyArticleSummary>
    ) {
        val dateFormat = java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.GERMAN)

        val oldDayTransactions = transactions.filter { tx ->
            dateFormat.format(java.util.Date(tx.timestamp)) == dateString
        }
        if (oldDayTransactions.isEmpty()) return

        val sampleTimestamp = oldDayTransactions.first().timestamp

        transactions.removeAll { tx ->
            dateFormat.format(java.util.Date(tx.timestamp)) == dateString
        }

        fun addCategoryTransaction(
            articles: List<de.tfc.kassenapp.ui.DailyArticleSummary>,
            timestampOffset: Long,
            option: DiningOption
        ) {
            val txItems = articles.map {
                val unitPrice = if (it.totalQuantity > 0) it.totalRevenue / it.totalQuantity else 0.0
                TransactionItem(
                    name = it.articleName,
                    price = unitPrice,
                    quantity = it.totalQuantity
                )
            }.filter { it.quantity > 0 }

            if (txItems.isNotEmpty()) {
                transactions.add(
                    0,
                    Transaction(
                        timestamp = sampleTimestamp + timestampOffset,
                        items = txItems,
                        totalAmount = txItems.sumOf { it.price * it.quantity },
                        diningOption = option
                    )
                )
            }
        }

        addCategoryTransaction(inHouseArticles, 0L, DiningOption.IN_HOUSE)
        addCategoryTransaction(takeawayArticles, 1000L, DiningOption.TAKEAWAY)
        addCategoryTransaction(noVatArticles, 2000L, DiningOption.NO_VAT)

        transactions.sortByDescending { it.timestamp }
        saveTransactions()
    }

    fun addToCart(item: CatalogItem) {
        if (showVatOverlayEnabled && selectedDiningOption == null) {
            pendingItemToAdd = item
            isVatOverlayVisible = true
        } else {
            performAddToCart(item)
        }
    }

    private fun performAddToCart(item: CatalogItem) {
        val index = cartItems.indexOfFirst { it.item.id == item.id }
        if (index != -1) {
            val existing = cartItems[index]
            cartItems[index] = existing.copy(quantity = existing.quantity + 1)
        } else {
            cartItems.add(CartItem(item = item, quantity = 1))
        }
    }

    fun removeFromCart(cartItem: CartItem) {
        val index = cartItems.indexOfFirst { it.item.id == cartItem.item.id }
        if (index != -1) {
            val existing = cartItems[index]
            if (existing.quantity > 1) {
                cartItems[index] = existing.copy(quantity = existing.quantity - 1)
            } else {
                cartItems.removeAt(index)
            }
        }
    }

    fun removeEntireLineFromCart(cartItem: CartItem) {
        cartItems.removeAll { it.item.id == cartItem.item.id }
    }

    fun clearCart() {
        cartItems.clear()
    }

    fun addCatalogItem(name: String, price: Double) {
        catalogItems.add(CatalogItem(name = name, price = price))
        saveCatalog()
    }

    fun updateCatalogItem(id: String, newName: String, newPrice: Double) {
        val index = catalogItems.indexOfFirst { it.id == id }
        if (index != -1) {
            val updated = catalogItems[index].copy(name = newName, price = newPrice)
            catalogItems[index] = updated
            saveCatalog()

            val cartIndex = cartItems.indexOfFirst { it.item.id == id }
            if (cartIndex != -1) {
                cartItems[cartIndex] = cartItems[cartIndex].copy(item = updated)
            }
        }
    }

    fun deleteCatalogItem(item: CatalogItem) {
        catalogItems.removeAll { it.id == item.id }
        cartItems.removeAll { it.item.id == item.id }
        saveCatalog()
    }

    override fun onCleared() {
        super.onCleared()
        bluetoothPrinter.cancelDiscovery()
        bluetoothPrinter.disconnect()
    }
}
