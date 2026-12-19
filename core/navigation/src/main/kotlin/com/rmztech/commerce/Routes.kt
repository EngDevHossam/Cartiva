package com.rmztech.commerce

object Routes {
    const val PRODUCT = "product/{id}"
    const val PRODUCT_LINK = "commerce://product/{id}"
    const val ORDER = "order/{id}"
    const val TRACKING = "tracking/{id}"
    val tabs = listOf("home", "search", "saved", "bag", "profile")
    fun product(id: Int) = "product/$id"
}
