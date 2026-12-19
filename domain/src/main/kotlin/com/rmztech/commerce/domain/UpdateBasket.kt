package com.rmztech.commerce.domain


class UpdateBasket(private val orders: OrderRepository) {
    suspend fun change(product: Product, delta: Int) = orders.editBasket { it.change(product, delta) }
    suspend fun remove(ids: Set<Int>) = orders.editBasket { Basket(it.items - ids) }
}
