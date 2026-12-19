package com.rmztech.commerce


import retrofit2.http.Body
import retrofit2.http.POST

data class DemoLoginRequest(val username: String = "emilys", val password: String = "emilyspass",
    val expiresInMins: Int = 30)
data class RefreshRequest(val refreshToken: String, val expiresInMins: Int = 30)
data class DemoLoginResponse(val accessToken: String, val refreshToken: String, val firstName: String)
data class RefreshResponse(val accessToken: String, val refreshToken: String)

interface AuthApi {
    @POST("auth/login") suspend fun login(@Body body: DemoLoginRequest): DemoLoginResponse
    @POST("auth/refresh") suspend fun refresh(@Body body: RefreshRequest): RefreshResponse
}
