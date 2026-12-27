package shop.data

import retrofit2.http.*
import shop.domain.*

internal data class Tokens(val username: String, val access: String, val refresh: String)

internal data class Status(val paid: Boolean, val amount: Long)

internal interface Api {
    @GET("products")
    suspend fun products(
        @Query("offset") offset: Int,
        @Query("limit") limit: Int = 8,
    ): List<Product>

    @POST("auth/{action}")
    suspend fun auth(@Path("action") action: String, @Body form: Map<String, String>): Tokens

    @POST("auth/logout") suspend fun logout(@Body form: Map<String, String>)

    @GET("basket") suspend fun basket(@Header("Authorization") token: String): Basket

    @PUT("basket")
    suspend fun save(@Header("Authorization") token: String, @Body basket: Basket): Basket

    @POST("orders/demo") suspend fun demo(@Header("Authorization") token: String): Basket

    @POST("checkout") suspend fun checkout(@Header("Authorization") token: String): Session

    @GET("status/{id}")
    suspend fun status(@Header("Authorization") token: String, @Path("id") id: String): Status
}
