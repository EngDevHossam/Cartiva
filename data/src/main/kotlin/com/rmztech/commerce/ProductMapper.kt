package com.rmztech.commerce

import com.google.gson.Gson
import com.rmztech.commerce.domain.*

private val json = Gson()

fun ProductDto.toDomain() = Product(id, title, category, price.movePointRight(2).longValueExact(),
    stock, thumbnail, description, rating, reviews.orEmpty().map { it.comment }, images?.filter { it.startsWith("https://") })

fun ProductRow.toDomain(): Product = json.fromJson(payload, Product::class.java)

fun Product.toRow(position: Int) = ProductRow(id, position, (title + " " + arabicTitle()).lowercase(),
    category, cents, rating, stock, json.toJson(this))
