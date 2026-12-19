package com.rmztech.commerce

import retrofit2.http.GET
import retrofit2.http.Query

interface ShopApi {
    @GET("products")
    suspend fun catalog(@Query("limit") limit: Int, @Query("skip") skip: Int): Page
}
