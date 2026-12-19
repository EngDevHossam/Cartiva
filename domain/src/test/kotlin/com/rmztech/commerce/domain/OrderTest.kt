package com.rmztech.commerce.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class OrderTest {
    private val item = Product(-1, "Sage", "Tech", 12900, 2, "", "", 4.8, emptyList())
    private val bag = Basket().change(item, 1)
    private val price = Pricing(12900, false, "")
    @Test fun approvedExample() = assertEquals(16800L, Pricing(16800, false, "").total)
    @Test fun promoAndDelivery() = assertEquals(15920L, Pricing(16800, true, " save10 ").total)
    @Test fun roundHalfUp() = assertEquals(11L, Pricing(105, false, "SAVE10").discount)
    @Test fun invalidCode() = assertEquals(0L, Pricing(2000, false, "OTHER").discount)
    @Test fun snapshot() = assertEquals("Home", bag.order(listOf(item), " Home ", price, 1).address)
    @Test(expected = IllegalArgumentException::class)
    fun soldOut() { bag.order(listOf(item.copy(stock = 0)), "Home", price, 1) }
    @Test(expected = IllegalArgumentException::class)
    fun priceChanged() { bag.order(listOf(item.copy(cents = 13000)), "Home", price, 1) }
    @Test(expected = IllegalArgumentException::class)
    fun noAddress() { bag.order(listOf(item), "  ", price, 1) }
    @Test(expected = IllegalArgumentException::class)
    fun noDoubleCheckout() { Basket().order(listOf(item), "Home", price, 1) }
}
