package com.rmztech.commerce

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.rmztech.commerce.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.withLock

private val Context.store by preferencesDataStore("shop")
private val cartKey = stringSetPreferencesKey("cart")
private val savedKey = stringSetPreferencesKey("favorites")
private val historyKey = stringPreferencesKey("orders")
private val receiptKey = stringPreferencesKey("lastOrder")

private fun Preferences.basket() = Basket(this[cartKey].orEmpty().associate {
    it.substringBefore(':').toInt() to it.substringAfter(':').toInt()
})

class LocalOrders(context: Context, private val catalog: RoomCatalog) : OrderRepository {
    private val store = context.store
    private val gson = Gson()
    private fun latest(prefs: Preferences) = prefs[receiptKey]?.let { runCatching { gson.fromJson(it, Receipt::class.java) }.getOrNull() }
    private fun history(prefs: Preferences): List<Receipt> = prefs[historyKey]?.let {
        runCatching { gson.fromJson(it, Array<Receipt>::class.java).toList() }.getOrNull()
    } ?: listOfNotNull(latest(prefs))
    override val preferences = store.data.map { prefs ->
        PreferencesSnapshot(prefs.basket(), prefs[savedKey].orEmpty(), latest(prefs), history(prefs))
    }.flowOn(Dispatchers.IO)

    override suspend fun editBasket(transform: (Basket) -> Basket) {
        store.edit { prefs ->
            prefs[cartKey] = transform(prefs.basket()).items.map { (id, count) -> "$id:$count" }.toSet()
        }
    }

    override suspend fun toggleFavorite(id: String) {
        store.edit {
            val ids = it[savedKey].orEmpty()
            it[savedKey] = if (id in ids) ids - id else ids + id
        }
    }

    override suspend fun commit(expected: Basket, receipt: Receipt) {
        catalog.writes.withLock {
            require(expected.lines(catalog.products.first()) == receipt.lines)
            store.edit { prefs ->
                require(prefs.basket() == expected)
                prefs[historyKey] = gson.toJson((listOf(receipt) + history(prefs)).distinctBy { it.number }.take(100))
                prefs[receiptKey] = gson.toJson(receipt)
                prefs.remove(cartKey)
            }
        }
    }
}
