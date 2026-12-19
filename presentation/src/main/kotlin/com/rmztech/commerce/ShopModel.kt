package com.rmztech.commerce

import androidx.lifecycle.ViewModel
import com.rmztech.commerce.common.*
import androidx.lifecycle.viewModelScope
import androidx.paging.*
import com.rmztech.commerce.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class Catalog(val products: List<Product> = collection, val failure: Failure? = null, val busy: Boolean = true)
data class ShopState(val catalog: Catalog, val basket: Basket, val favorites: Set<String>) {
    val lines = basket.lines(catalog.products)
    val count = lines.sumOf { it.quantity }
    val total = lines.sumOf { it.subtotal }
    val missing = basket.items.keys - lines.map { it.product.id }.toSet()
    val adjusted = lines.filter { basket.items[it.product.id] != it.quantity }
    val ready = lines.isNotEmpty() && missing.isEmpty() && adjusted.isEmpty()
}

private class ProductSource(private val search: FindProducts, private val filter: Search) :
    PagingSource<Int, Product>() {
    override fun getRefreshKey(state: PagingState<Int, Product>): Int = 0

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        return try {
            val offset = params.key ?: 0
            val page = search(filter, offset, params.loadSize)
            val next = offset + page.products.size
            LoadResult.Page(page.products, null, next.takeIf { it < page.total && next > offset },
                itemsBefore = offset, itemsAfter = (page.total - next).coerceAtLeast(0))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}

open class ShopModel(
    observe: ObserveShop,
    private val refreshCatalog: RefreshCatalog,
    private val find: FindProducts,
    private val update: UpdateBasket,
    private val toggle: ToggleFavorite,
    private val place: PlaceOrder
) : ViewModel() {
    private val snapshots = observe.snapshots.shareIn(viewModelScope, SharingStarted.Eagerly, replay = 1)
    private val status = MutableStateFlow(Catalog())
    val state = combine(snapshots, status) { snapshot, info ->
        val prefs = snapshot.preferences
        ShopState(info.copy(products = snapshot.products.ifEmpty { collection }), prefs.basket, prefs.saved)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ShopState(Catalog(), Basket(), emptySet()))
    val orders = snapshots.map { it.preferences.orders }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val lastOrder = snapshots.map { it.preferences.receipt }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun pages(filter: Search) = Pager(PagingConfig(pageSize = 20, initialLoadSize = 30,
        enablePlaceholders = true, prefetchDistance = 6)) { ProductSource(find, filter) }.flow

    private var request: Job? = null
    init { refresh() }
    fun refresh() {
        if (request?.isActive == true) return
        request = viewModelScope.launch {
            status.value = Catalog()
            try {
                refreshCatalog()
                status.value = Catalog(busy = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status.value = Catalog(failure = (e as? SyncFailure)?.reason ?: Failure.STORAGE, busy = false)
            }
        }
    }

    fun change(product: Product, delta: Int) = viewModelScope.launch { update.change(product, delta) }
    fun favorite(id: String) = viewModelScope.launch { toggle(id) }
    fun clearUnavailable(ids: Set<Int>) = viewModelScope.launch { update.remove(ids) }

    private var ordering = false
    fun checkout(expected: ShopState, address: String, price: Pricing, done: (Boolean) -> Unit) {
        if (ordering) return
        ordering = true
        viewModelScope.launch {
            val success = try {
                val receipt = place(expected.basket, expected.catalog.products, address, price)
                lastOrder.first { it == receipt }
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            } finally {
                ordering = false
            }
            done(success)
        }
    }
}
