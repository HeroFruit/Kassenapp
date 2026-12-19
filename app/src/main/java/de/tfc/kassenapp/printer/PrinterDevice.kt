package de.tfc.kassenapp.printer

data class PrinterDevice(
    val name: String,
    val address: String
)

data class PrintJob(
    val orderNumber: Int,
    val items: List<de.tfc.kassenapp.model.TransactionItem>,
    val timestamp: Long
)

sealed class PrintResult {
    data object Success : PrintResult()
    data class Error(val message: String, val cause: Throwable? = null) : PrintResult()
}
