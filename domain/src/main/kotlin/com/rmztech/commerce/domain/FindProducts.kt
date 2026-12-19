package com.rmztech.commerce.domain


class FindProducts(private val catalog: CatalogRepository) {
    suspend operator fun invoke(filter: Search, offset: Int, size: Int): Slice {
        require(offset >= 0 && size > 0)
        return catalog.search(filter.copy(text = filter.text.trim()), offset, size)
    }
}
