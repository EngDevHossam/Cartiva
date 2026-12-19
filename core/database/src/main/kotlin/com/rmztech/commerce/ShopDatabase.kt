package com.rmztech.commerce

import androidx.room.*

@Database(entities = [ProductRow::class], version = 1, exportSchema = true)
abstract class ShopDatabase : RoomDatabase() {
    abstract fun catalog(): CatalogDao
}
