package shop.domain

import org.junit.Assert.*
import org.junit.Test

class BasketTest {
    private val p = Product(1, "Watch", "", "", "", 1299)

    @Test
    fun exactTotals() {
        assertEquals(3897L, Basket().change(p, 3).lines.total())
    }

    @Test
    fun zeroRemoves() {
        assertTrue(Basket().change(p, 1).change(p, -1).lines.isEmpty())
    }

    @Test
    fun capsQuantity() {
        assertEquals(99, Basket().change(p, 100).lines.single().count)
    }

    @Test
    fun savingIsReversible() {
        assertEquals(Basket(), Basket().toggle(1).toggle(1))
    }

    @Test(expected = IllegalArgumentException::class)
    fun emptyOrderIsRejected() {
        Basket().complete(Order("x", emptyList(), "demo", 0))
    }

    @Test
    fun receiptPreservesLines() {
        val basket = Basket().change(p, 2)
        val result = basket.complete(Order("a", basket.lines, "demo", 0))
        assertTrue(result.lines.isEmpty())
        assertEquals(basket.lines, result.orders.single().lines)
    }
}
