package com.rmztech.commerce

import java.math.BigDecimal

data class ReviewDto(val comment: String)
data class ProductDto(
    val id: Int, val title: String, val category: String, val price: BigDecimal,
    val stock: Int, val thumbnail: String, val description: String, val rating: Double,
    val reviews: List<ReviewDto>?, val images: List<String>? = null
)

data class Page(val products: List<ProductDto>, val total: Int? = null, val skip: Int? = null)
