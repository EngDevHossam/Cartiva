package shop.data

import androidx.room.Room
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import shop.domain.*

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE)
class LiveApiTest {
    @Test
    fun roundTripWithCompanionBackend() {
        assumeTrue(System.getenv("CARTIVA_INTEGRATION") == "1")
        val db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), ShopDb::class.java)
            .allowMainThreadQueries().build()
        try {
            val api = Retrofit.Builder().baseUrl("http://127.0.0.1:8090/")
                .addConverterFactory(GsonConverterFactory.create()).build().create(Api::class.java)
            val store = Repository(db.records(),api) { emptyList() }
            runBlocking {
                store.refresh()
                val products = store.catalog.first()
                assertEquals(23,products.size)
                val name = "test_" + UUID.randomUUID().toString().take(8)
                val password = UUID.randomUUID().toString()
                store.register(name,password)
                val basket = store.load(name).change(products.first(),2).toggle(products.last().id)
                store.save(name,basket)
                store.logout()
                store.login(name,password)
                assertEquals(basket,store.load(name))
                val result = store.submit(name,basket,Order("client",basket.lines,"Demo",0))
                assertTrue(result.lines.isEmpty())
                assertEquals(basket.lines,result.orders.single().lines)
                assertNotEquals("client",result.orders.single().reference)
                store.logout()
            }
        } finally { db.close() }
    }
}
