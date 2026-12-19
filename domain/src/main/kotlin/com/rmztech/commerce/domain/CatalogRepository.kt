package com.rmztech.commerce.domain

import kotlinx.coroutines.flow.Flow

interface CatalogRepository {
    val products: Flow<List<Product>>
    suspend fun seed()
    suspend fun refresh()
    suspend fun search(filter: Search, offset: Int, size: Int): Slice
}
