package com.rmztech.commerce.domain

import app.cash.turbine.test
import io.mockk.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class UseCasesTest {
    private val catalog = mockk<CatalogRepository>()
    private val orders = mockk<OrderRepository>()

    @Test fun seedBeforeRefresh() = runTest {
        coEvery { catalog.seed() } just Runs
        coEvery { catalog.refresh() } just Runs
        RefreshCatalog(catalog)()
        coVerifyOrder { catalog.seed(); catalog.refresh() }
    }

    @Test fun combineBasketAndCatalog() = runTest {
        val prefs = MutableStateFlow(PreferencesSnapshot(Basket(), emptySet(), null))
        every { catalog.products } returns MutableStateFlow(collection)
        every { orders.preferences } returns prefs
        ObserveShop(catalog, orders).snapshots.test {
            assertEquals(0, awaitItem().preferences.basket.items.size)
            prefs.value = prefs.value.copy(basket = Basket().change(collection.first(), 2))
            val result = awaitItem()
            assertEquals(25800L, result.preferences.basket.lines(result.products).single().subtotal)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun checkoutCommitsExactSnapshot() = runTest {
        coEvery { orders.commit(any(), any()) } just Runs
        val basket = Basket().change(collection.first(), 1)
        val receipt = PlaceOrder(orders)(basket, collection, " Home ", Pricing(12900, true, "SAVE10"))
        assertEquals(12410L, receipt.pricing.total)
        coVerify(exactly = 1) { orders.commit(basket, receipt) }
    }

    @Test fun invalidCheckoutNeverWrites() = runTest {
        val result = runCatching { PlaceOrder(orders)(Basket(), collection, "Home", Pricing(0,false,"")) }
        org.junit.Assert.assertTrue(result.isFailure)
        coVerify(exactly = 0) { orders.commit(any(), any()) }
    }
}
