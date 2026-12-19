package com.rmztech.commerce.domain

data class Basket(val items: Map<Int, Int> = emptyMap()) {
    fun change(product: Product, delta: Int): Basket {
        val count = ((items[product.id] ?: 0).coerceAtMost(product.stock) + delta).coerceIn(0, product.stock)
        return Basket(if (count == 0) items - product.id else items + (product.id to count))
    }

    fun lines(catalog: List<Product>) = catalog.mapNotNull { product ->
        val count = minOf(product.stock, items[product.id] ?: 0)
        if (count > 0) Line(product, count) else null
    }
}

fun List<Product>.filterBy(query: String, category: String?) = filter {
    (category == null || it.category == category) && it.title.contains(query.trim(), true)
}
