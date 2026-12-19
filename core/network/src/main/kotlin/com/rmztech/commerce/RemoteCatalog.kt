package com.rmztech.commerce

import com.rmztech.commerce.common.Failure
import com.rmztech.commerce.common.SyncFailure
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.CancellationException
import retrofit2.HttpException

class RemoteCatalog(private val api: ShopApi) {
    suspend fun fetchAll(): Page {
        val items = mutableListOf<ProductDto>()
        val ids = hashSetOf<Int>()
        var total: Int? = null
        try {
            do {
                val page = api.catalog(limit = 30, skip = items.size)
                if (page.skip != null) require(page.skip == items.size)
                if (total == null) total = page.total ?: page.products.size
                if (page.total != null) require(total == page.total)
                require(requireNotNull(total) in 1..10000 && page.products.isNotEmpty())
                require(page.products.all { it.id > 0 && ids.add(it.id) })
                items += page.products
                require(items.size <= requireNotNull(total))
            } while (items.size < requireNotNull(total))
            return Page(items, total, 0)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val failure = when (e) {
                is HttpException -> if (e.code() == 429) Failure.RATE_LIMIT else Failure.SERVER
                is SocketTimeoutException -> Failure.TIMEOUT
                is IOException -> Failure.OFFLINE
                else -> Failure.INVALID_RESPONSE
            }
            throw SyncFailure(failure, e)
        }
    }
}
