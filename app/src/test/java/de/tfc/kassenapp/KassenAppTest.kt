package de.tfc.kassenapp

import de.tfc.kassenapp.model.CartItem
import de.tfc.kassenapp.model.CatalogItem
import de.tfc.kassenapp.model.DiningOption
import de.tfc.kassenapp.model.Transaction
import de.tfc.kassenapp.model.TransactionItem
import de.tfc.kassenapp.ui.calculateVatBreakdown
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
        val tx = Transaction(items = items, totalAmount = 3.00, diningOption = DiningOption.IN_HOUSE)

        assertEquals(1, tx.items.size)
        assertEquals(3.00, tx.totalAmount, 0.001)
        assertEquals(DiningOption.IN_HOUSE, tx.diningOption)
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
    fun testVatBreakdownCalculations() {
        val inHouseTx = Transaction(
            items = listOf(TransactionItem(name = "Kaffee", price = 11.90, quantity = 1)),
            totalAmount = 11.90,
            diningOption = DiningOption.IN_HOUSE
        )

        val takeawayTx = Transaction(
            items = listOf(TransactionItem(name = "Kuchen", price = 10.70, quantity = 1)),
            totalAmount = 10.70,
            diningOption = DiningOption.TAKEAWAY
        )

        val noVatTx = Transaction(
            items = listOf(TransactionItem(name = "Spende", price = 5.00, quantity = 1)),
            totalAmount = 5.00,
            diningOption = DiningOption.NO_VAT
        )

        val breakdown = calculateVatBreakdown(listOf(inHouseTx, takeawayTx, noVatTx))

        assertEquals(11.90, breakdown.inHouseGross, 0.001)
        assertEquals(10.00, breakdown.inHouseNet, 0.001)
        assertEquals(1.90, breakdown.inHouseVat, 0.001)

        assertEquals(10.70, breakdown.takeawayGross, 0.001)
        assertEquals(10.00, breakdown.takeawayNet, 0.001)
        assertEquals(0.70, breakdown.takeawayVat, 0.001)

        // 0%-Transaktionen werden in den Steuern nicht mitgezählt
        assertEquals(22.60, breakdown.totalGross, 0.001)
        assertEquals(20.00, breakdown.totalNet, 0.001)
        assertEquals(2.60, breakdown.totalVat, 0.001)
    }

    @Test
    fun testDailySalesSummariesWithNoVat() {
        val fixedTimestamp = 1700000000000L
        val inHouseTx = Transaction(
            timestamp = fixedTimestamp,
            items = listOf(TransactionItem(name = "Kaffee", price = 11.90, quantity = 1)),
            totalAmount = 11.90,
            diningOption = DiningOption.IN_HOUSE
        )
        val takeawayTx = Transaction(
            timestamp = fixedTimestamp + 1000L,
            items = listOf(TransactionItem(name = "Kuchen", price = 10.70, quantity = 1)),
            totalAmount = 10.70,
            diningOption = DiningOption.TAKEAWAY
        )
        val noVatTx = Transaction(
            timestamp = fixedTimestamp + 2000L,
            items = listOf(TransactionItem(name = "Wasser", price = 2.50, quantity = 2)),
            totalAmount = 5.00,
            diningOption = DiningOption.NO_VAT
        )

        val summaries = getDailySalesSummaries(listOf(inHouseTx, takeawayTx, noVatTx))
        assertEquals(1, summaries.size)

        val day = summaries.first()
        assertEquals(27.60, day.dayTotalRevenue, 0.001)
        assertEquals(4, day.dayTotalQuantity)
        assertEquals(1, day.inHouseArticles.size)
        assertEquals(1, day.takeawayArticles.size)
        assertEquals(1, day.noVatArticles.size)
        assertEquals("Wasser", day.noVatArticles.first().articleName)
        assertEquals(5.00, day.noVatArticles.first().totalRevenue, 0.001)

        // Steuern enthalten nur 19% und 7%
        assertEquals(22.60, day.vatBreakdown.totalGross, 0.001)
        assertEquals(2.60, day.vatBreakdown.totalVat, 0.001)
    }

    @Test
    fun testDailySalesSummariesOnlyNoVat() {
        val noVatTx = Transaction(
            timestamp = 1700000000000L,
            items = listOf(TransactionItem(name = "Brezel", price = 4.00, quantity = 2)),
            totalAmount = 8.00,
            diningOption = DiningOption.NO_VAT
        )

        val summaries = getDailySalesSummaries(listOf(noVatTx))
        assertEquals(1, summaries.size)

        val day = summaries.first()
        assertEquals(8.00, day.dayTotalRevenue, 0.001)
        assertEquals(2, day.dayTotalQuantity)
        assertEquals(0, day.inHouseArticles.size)
        assertEquals(0, day.takeawayArticles.size)
        assertEquals(1, day.noVatArticles.size)
        assertEquals(0.0, day.vatBreakdown.totalGross, 0.001)
        assertEquals(0.0, day.vatBreakdown.totalVat, 0.001)
    }
}
