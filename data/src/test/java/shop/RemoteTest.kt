package shop.data

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.*
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

internal fun mockApi(server: MockWebServer) =
    Retrofit.Builder()
        .baseUrl(server.url("/"))
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(Api::class.java)

class RemoteTest {
    @Test
    fun parsesCentsAndRoute() {
        MockWebServer().use { server ->
            server.enqueue(
                MockResponse()
                    .setBody(
                        """[{"id":7,"title":"Hat","cents":1999,"category":"wear","description":"Cap","thumbnail":"url"}]"""
                    )
            )
            val product = runBlocking { mockApi(server).products(8).single() }
            assertEquals(1999L, product.cents)
            assertEquals("/products?offset=8&limit=8", server.takeRequest().path)
        }
    }

    @Test(expected = HttpException::class)
    fun propagatesNetworkErrors() {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setResponseCode(503))
            runBlocking { mockApi(server).products(0) }
        }
    }
}
