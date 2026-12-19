package com.rmztech.commerce

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.room.withTransaction
import com.google.gson.Gson
import com.rmztech.commerce.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class RoomCatalog(private val context: Context, private val db: ShopDatabase,
    private val api: ShopApi) : CatalogRepository {
    private val remote = RemoteCatalog(api)
    private val dao = db.catalog()
    internal val writes = Mutex()
    override val products = dao.observe().map { rows -> rows.map { it.toDomain() } }
        .distinctUntilChanged().flowOn(Dispatchers.Default)

    private suspend fun replace(page: Page) {
        val products = page.products.map { it.toDomain() }
        require(products.isNotEmpty() && products.all { it.id > 0 && it.stock >= 0 && it.cents >= 0 })
        require(products.distinctBy { it.id }.size == products.size)
        dao.replace((collection + products).mapIndexed { index, p -> p.toRow(index) })
    }

    override suspend fun seed() = withContext(Dispatchers.IO) {
        writes.withLock {
            if (dao.count() == 0) {
                val sample = context.assets.open("sample.json").bufferedReader().use {
                    Gson().fromJson(it, Page::class.java)
                }
                replace(sample)
            }
        }
    }

    override suspend fun refresh() = withContext(Dispatchers.IO) {
        val page = remote.fetchAll()
        writes.withLock { replace(page) }
    }

    override suspend fun search(filter: Search, offset: Int, size: Int): Slice = db.withTransaction {
        val q = filter.text.lowercase()
        val rows = dao.page(q, filter.category, filter.available, filter.sort, size, offset)
        Slice(rows.map { it.toDomain() }, dao.matches(q, filter.category, filter.available))
    }
}
