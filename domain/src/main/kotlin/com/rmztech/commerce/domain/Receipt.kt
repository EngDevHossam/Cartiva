package com.rmztech.commerce.domain

data class Receipt(val number: Long, val lines: List<Line>, val address: String, val pricing: Pricing)

fun Basket.order(catalog: List<Product>, address: String, pricing: Pricing, number: Long): Receipt {
    val lines = lines(catalog)
    require(address.isNotBlank() && lines.isNotEmpty())
    require(items == lines.associate { it.product.id to it.quantity })
    require(pricing.subtotal == lines.sumOf { it.subtotal })
    return Receipt(number, lines, address.trim(), pricing)
}
