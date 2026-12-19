package com.rmztech.commerce.domain

data class Line(val product: Product, val quantity: Int) {
    val subtotal get() = product.cents * quantity
}
