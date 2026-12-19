package com.rmztech.commerce

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CatalogDao {
    @Query("SELECT * FROM products ORDER BY position")
    abstract fun observe(): Flow<List<ProductRow>>

    @Query("SELECT COUNT(*) FROM products")
    abstract suspend fun count(): Int

    @Query("DELETE FROM products")
    abstract suspend fun clear()

    @Insert
    abstract suspend fun insert(rows: List<ProductRow>)

    @Transaction
    open suspend fun replace(rows: List<ProductRow>) {
        clear()
        insert(rows)
    }

    @Query("""SELECT * FROM products WHERE instr(keywords, :text) > 0
        AND (:category IS NULL OR category = :category) AND (:available = 0 OR stock > 0)
        ORDER BY CASE WHEN :sort = 1 THEN cents END ASC,
        CASE WHEN :sort = 2 THEN cents END DESC,
        CASE WHEN :sort = 3 THEN rating END DESC, position
        LIMIT :size OFFSET :offset""")
    abstract suspend fun page(text: String, category: String?, available: Boolean, sort: Int,
        size: Int, offset: Int): List<ProductRow>

    @Query("""SELECT COUNT(*) FROM products WHERE instr(keywords, :text) > 0
        AND (:category IS NULL OR category = :category) AND (:available = 0 OR stock > 0)""")
    abstract suspend fun matches(text: String, category: String?, available: Boolean): Int
}
