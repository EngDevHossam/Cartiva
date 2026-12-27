package shop.core

import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object Network {
    fun create(base: String): Retrofit {
        require(base.startsWith("https://") || base == "http://10.0.2.2:8090/")
        return Retrofit.Builder()
            .baseUrl(base)
            .client(
                OkHttpClient.Builder()
                    .connectTimeout(5, TimeUnit.SECONDS)
                    .readTimeout(22, TimeUnit.SECONDS)
                    .retryOnConnectionFailure(false)
                    .build()
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
