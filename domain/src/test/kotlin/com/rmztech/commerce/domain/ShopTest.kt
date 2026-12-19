package com.rmztech.commerce.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ShopTest {
    private val a = Product(1, "Lime", "fruit", 109, 3, "", "", 4.0, emptyList())
    private val b = a.copy(id = 2, title = "Lime soap", category = "care", cents = 299)
    private val catalog = listOf(a, b)

    @Test fun subtotalInCents() {
        val lines = Basket().change(a, 2).change(b, 1).lines(catalog)
        assertEquals(517L, lines.sumOf { it.subtotal })
    }
    @Test fun stockLimit() = assertEquals(3, Basket().change(a, 4).items[1])
    @Test fun removal() = assertEquals(Basket(), Basket().change(a, 1).change(a, -1))
    @Test fun lowerStockAfterRefresh() {
        assertEquals(1, Basket().change(a, 3).lines(listOf(a.copy(stock = 1))).single().quantity)
    }
    @Test fun filterByNameAndCategory() = assertEquals(listOf(b), catalog.filterBy(" LIME ", "care"))
}
