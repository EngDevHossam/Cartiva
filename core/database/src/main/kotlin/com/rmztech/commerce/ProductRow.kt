package com.rmztech.commerce

import androidx.room.*

@Entity(tableName = "products")
data class ProductRow(
    @PrimaryKey val id: Int,
    val position: Int,
    val keywords: String,
    val category: String,
    val cents: Long,
    val rating: Double,
    val stock: Int,
    val payload: String
)
