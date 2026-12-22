package de.tfc.kassenapp

import de.tfc.kassenapp.model.CartItem
import de.tfc.kassenapp.model.CatalogItem
import de.tfc.kassenapp.model.DiningOption
import de.tfc.kassenapp.model.Transaction
import de.tfc.kassenapp.model.TransactionItem
import de.tfc.kassenapp.ui.formatPrice
import de.tfc.kassenapp.ui.formatTimestamp
import de.tfc.kassenapp.ui.getDailySalesSummaries
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class KassenAppTest {

    @Test
    fun testCartItemTotalPrice() {
        val item = CatalogItem(name = "Kaffee", price = 2.50)
        val cartItem = CartItem(item = item, quantity = 3)

        assertEquals(7.50, cartItem.totalPrice, 0.001)
    }

    @Test
    fun testPriceFormatting() {
        val formatted = formatPrice(2.50)
        assertEquals("2,50 €", formatted)
    }

    @Test
    fun testCartTotalSum() {
        val item1 = CatalogItem(name = "Kaffee", price = 2.50)
        val item2 = CatalogItem(name = "Kuchen", price = 3.00)

        val cart = listOf(
            CartItem(item = item1, quantity = 2), // 5.00
            CartItem(item = item2, quantity = 1)  // 3.00
        )

        val total = cart.sumOf { it.totalPrice }
        assertEquals(8.00, total, 0.001)
    }

    @Test
    fun testTransactionCreation() {
        val items = listOf(
            TransactionItem(name = "Wasser", price = 1.50, quantity = 2)
        )
        val tx = Transaction(items = items, totalAmount = 3.00, diningOption = DiningOption.NO_VAT)

        assertEquals(1, tx.items.size)
        assertEquals(3.00, tx.totalAmount, 0.001)
        assertNotNull(formatTimestamp(tx.timestamp))
    }

    @Test
    fun testTransactionOrderNumber() {
        val items = listOf(
            TransactionItem(name = "Kaffee", price = 2.50, quantity = 1)
        )
        val tx = Transaction(items = items, totalAmount = 2.50, orderNumber = 42)
        assertEquals(42, tx.orderNumber)
    }

    @Test
    fun testDailySalesSummaries() {
        val fixedTimestamp = 1700000000000L
        val tx1 = Transaction(
            timestamp = fixedTimestamp,
            items = listOf(TransactionItem(name = "Kaffee", price = 2.50, quantity = 1)),
            totalAmount = 2.50
        )
        val tx2 = Transaction(
            timestamp = fixedTimestamp + 1000L,
            items = listOf(TransactionItem(name = "Kuchen", price = 3.00, quantity = 1)),
            totalAmount = 3.00
        )
        val tx3 = Transaction(
            timestamp = fixedTimestamp + 2000L,
            items = listOf(TransactionItem(name = "Wasser", price = 2.50, quantity = 2)),
            totalAmount = 5.00
        )

        val summaries = getDailySalesSummaries(listOf(tx1, tx2, tx3))
        assertEquals(1, summaries.size)

        val day = summaries.first()
        assertEquals(10.50, day.dayTotalRevenue, 0.001)
        assertEquals(4, day.dayTotalQuantity)
        assertEquals(3, day.articles.size)

        val wasser = day.articles.find { it.articleName == "Wasser" }
        assertNotNull(wasser)
        assertEquals(2, wasser!!.totalQuantity)
        assertEquals(5.00, wasser.totalRevenue, 0.001)
    }
}
