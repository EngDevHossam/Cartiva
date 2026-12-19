package com.rmztech.commerce

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.work.*
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import com.rmztech.commerce.domain.*
import com.rmztech.commerce.common.*
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import retrofit2.Retrofit
import okhttp3.OkHttpClient
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object ShopModule {

    @Provides @Singleton fun authApi(): AuthApi = Retrofit.Builder().baseUrl("https://dummyjson.com/")
        .client(OkHttpClient.Builder().callTimeout(20, TimeUnit.SECONDS).build())
        .addConverterFactory(GsonConverterFactory.create()).build().create(AuthApi::class.java)
    @Provides @Singleton fun account(@ApplicationContext context: Context, api: AuthApi): AccountRepository =
        DemoAccountRepository(context, api, TokenVault())
    @Provides @Singleton fun settings(@ApplicationContext context: Context): SettingsRepository = PreferencesStore(context)

    @Provides @Singleton fun database(@ApplicationContext context: Context): ShopDatabase =
        Room.databaseBuilder(context, ShopDatabase::class.java, "commerce.db").build()

    @Provides @Singleton fun api(): ShopApi = Retrofit.Builder().baseUrl("https://dummyjson.com/")
        .client(OkHttpClient.Builder().callTimeout(20, TimeUnit.SECONDS).build())
        .addConverterFactory(GsonConverterFactory.create()).build().create(ShopApi::class.java)

    @Provides @Singleton fun roomCatalog(@ApplicationContext context: Context, db: ShopDatabase, api: ShopApi) =
        RoomCatalog(context, db, api)
    @Provides fun catalog(repo: RoomCatalog): CatalogRepository = repo
    @Provides @Singleton fun orders(@ApplicationContext context: Context, repo: RoomCatalog): OrderRepository =
        LocalOrders(context, repo)
    @Provides fun observe(catalog: CatalogRepository, orders: OrderRepository) = ObserveShop(catalog, orders)
    @Provides fun refresh(catalog: CatalogRepository) = RefreshCatalog(catalog)
    @Provides fun find(catalog: CatalogRepository) = FindProducts(catalog)
    @Provides fun update(orders: OrderRepository) = UpdateBasket(orders)
    @Provides fun toggle(orders: OrderRepository) = ToggleFavorite(orders)
    @Provides fun place(orders: OrderRepository) = PlaceOrder(orders)
}
