package com.rmztech.commerce

import androidx.room.Room
import com.rmztech.commerce.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = android.app.Application::class)
class RepositoryTest {
    @Test fun refreshSearchAndFailureFallback() {
        val context = RuntimeEnvironment.getApplication()
        val db = Room.inMemoryDatabaseBuilder(context, ShopDatabase::class.java).build()
        val server = MockWebServer()
        server.start()
        try {
            val api = Retrofit.Builder().baseUrl(server.url("/"))
                .addConverterFactory(GsonConverterFactory.create()).build().create(ShopApi::class.java)
            val repo = RoomCatalog(context, db, api)
            runBlocking(Dispatchers.IO) {
                repo.seed()
                val filter = Search("سماعات", null, 1, true)
                val first = repo.search(filter, 0, 2)
                val second = repo.search(filter, 2, 2)
                assertEquals(4, first.total)
                assertEquals(11900L, first.products.first().cents)
                assertEquals(4, (first.products + second.products).distinctBy { it.id }.size)
                server.enqueue(MockResponse().setBody("""{"products":[{"id":72,"title":"Watch","category":"Tech","price":10.05,"stock":3,"thumbnail":"","description":"Wristwatch","rating":4.5}]}"""))
                repo.refresh()
                assertEquals("/products?limit=30&skip=0", server.takeRequest().path)
                val snapshot = repo.products.first()
                assertEquals(1005L, snapshot.last().cents)
                server.enqueue(MockResponse().setBody(com.rmztech.commerce.testing.Fixtures.page(11, 2, 0)))
                server.enqueue(MockResponse().setResponseCode(503))
                assertTrue(runCatching { repo.refresh() }.isFailure)
                assertEquals(snapshot, repo.products.first())
                val orders = LocalOrders(context, repo)
                val bag = Basket().change(snapshot.last(), 1)
                orders.editBasket { bag }
                val receipt = bag.order(snapshot, "Test", Pricing(1005,false,""), 42)
                orders.commit(bag, receipt)
                assertTrue(runCatching { orders.commit(bag, receipt) }.isFailure)
                assertEquals(receipt, orders.preferences.first().receipt)
                assertEquals(Basket(), orders.preferences.first().basket)
                assertEquals(listOf(receipt), orders.preferences.first().orders)
                orders.editBasket { bag }
                val secondReceipt = bag.order(snapshot, "Test 2", Pricing(1005,false,""), 43)
                orders.commit(bag, secondReceipt)
                assertEquals(listOf(secondReceipt, receipt), orders.preferences.first().orders)
            }
        } finally {
            server.shutdown()
            db.close()
        }
    }
}
