package com.rmztech.commerce.domain

data class Pricing(val subtotal: Long, val express: Boolean, val code: String, val demoCard: Boolean = false) {
    val discount get() = if (code.trim().equals("SAVE10", true)) (subtotal + 5) / 10 else 0L
    val shipping get() = if (express && subtotal > 0) 800L else 0L
    val total get() = subtotal - discount + shipping
}
