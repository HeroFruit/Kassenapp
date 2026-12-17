package de.tfc.kassenapp

import de.tfc.kassenapp.model.CartItem
import de.tfc.kassenapp.model.CatalogItem
import de.tfc.kassenapp.model.DiningOption
import de.tfc.kassenapp.model.Transaction
import de.tfc.kassenapp.model.TransactionItem
import de.tfc.kassenapp.ui.calculateVatBreakdown
import de.tfc.kassenapp.ui.formatPrice
import de.tfc.kassenapp.ui.formatTimestamp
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

        val breakdown = calculateVatBreakdown(listOf(inHouseTx, takeawayTx))

        assertEquals(11.90, breakdown.inHouseGross, 0.001)
        assertEquals(10.00, breakdown.inHouseNet, 0.001)
        assertEquals(1.90, breakdown.inHouseVat, 0.001)

        assertEquals(10.70, breakdown.takeawayGross, 0.001)
        assertEquals(10.00, breakdown.takeawayNet, 0.001)
        assertEquals(0.70, breakdown.takeawayVat, 0.001)

        assertEquals(22.60, breakdown.totalGross, 0.001)
        assertEquals(20.00, breakdown.totalNet, 0.001)
        assertEquals(2.60, breakdown.totalVat, 0.001)
    }
}
