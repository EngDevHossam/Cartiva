package com.rmztech.commerce.domain

import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    val preferences: Flow<PreferencesSnapshot>
    suspend fun editBasket(transform: (Basket) -> Basket)
    suspend fun toggleFavorite(id: String)
    suspend fun commit(expected: Basket, receipt: Receipt)
}
