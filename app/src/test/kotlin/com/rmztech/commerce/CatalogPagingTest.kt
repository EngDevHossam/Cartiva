package com.rmztech.commerce

import com.rmztech.commerce.common.*
import com.rmztech.commerce.testing.Fixtures
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.*
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class CatalogPagingTest {
    private fun checkApi(block: suspend (MockWebServer, RemoteCatalog) -> Unit) {
        MockWebServer().use { server ->
            server.start()
            val api = Retrofit.Builder().baseUrl(server.url("/"))
                .addConverterFactory(GsonConverterFactory.create()).build().create(ShopApi::class.java)
            runBlocking { block(server, RemoteCatalog(api)) }
        }
    }

    @Test fun requestsTheNextOffset() = checkApi { server, remote ->
        server.enqueue(MockResponse().setBody(Fixtures.page(32, 2, 0)))
        server.enqueue(MockResponse().setBody(Fixtures.page(33, 2, 1)))
        assertEquals(listOf(32, 33), remote.fetchAll().products.map { it.id })
        assertEquals("/products?limit=30&skip=0", server.takeRequest().path)
        assertEquals("/products?limit=30&skip=1", server.takeRequest().path)
    }

    @Test fun duplicatePageIsRejected() = checkApi { server, remote ->
        server.enqueue(MockResponse().setBody(Fixtures.page(32, 2, 0)))
        server.enqueue(MockResponse().setBody(Fixtures.page(32, 2, 1)))
        val error = runCatching { remote.fetchAll() }.exceptionOrNull()
        assertEquals(Failure.INVALID_RESPONSE, (error as SyncFailure).reason)
    }

    @Test fun throttlingIsDifferentFromServerFailure() = checkApi { server, remote ->
        server.enqueue(MockResponse().setResponseCode(429))
        val error = runCatching { remote.fetchAll() }.exceptionOrNull()
        assertEquals(Failure.RATE_LIMIT, (error as SyncFailure).reason)
    }
}
