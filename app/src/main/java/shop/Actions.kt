package shop.cartiva

import androidx.paging.*
import shop.domain.Product

sealed interface Action {
    data class Navigate(val page: Page, val item: Product? = null) : Action

    data class Quantity(val item: Product, val delta: Int) : Action

    data class Bookmark(val item: Product) : Action

    data class Pay(val approved: Boolean) : Action

    data object Reload : Action
}

sealed interface Effect {
    data class Notice(val message: String) : Effect
}

class CatalogPage(private val products: List<Product>) : PagingSource<Int, Product>() {
    override fun getRefreshKey(state: PagingState<Int, Product>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        val from = params.key ?: 0
        val to = (from + params.loadSize).coerceAtMost(products.size)
        return LoadResult.Page(
            products.subList(from, to),
            null,
            if (to == products.size) null else to,
        )
    }
}
