package com.rmztech.commerce.domain

data class Product(
    val id: Int, val title: String, val category: String,
    val cents: Long, val stock: Int, val thumbnail: String,
    val description: String, val rating: Double, val reviews: List<String>,
    val images: List<String>? = null
)
