package com.rmztech.commerce.domain


class PlaceOrder(private val orders: OrderRepository) {
    suspend operator fun invoke(basket: Basket, products: List<Product>, address: String, pricing: Pricing): Receipt {
        val receipt = basket.order(products, address, pricing, System.currentTimeMillis())
        orders.commit(basket, receipt)
        return receipt
    }
}
