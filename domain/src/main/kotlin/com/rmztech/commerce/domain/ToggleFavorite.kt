package com.rmztech.commerce.domain


class ToggleFavorite(private val orders: OrderRepository) {
    suspend operator fun invoke(id: String) = orders.toggleFavorite(id)
}
