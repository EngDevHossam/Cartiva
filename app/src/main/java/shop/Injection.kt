package shop.cartiva

import android.app.Application
import android.content.Context
import android.os.StrictMode
import androidx.work.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import shop.data.createStore
import shop.domain.Store

@Module
@InstallIn(SingletonComponent::class)
object StoreModule {
    @Provides
    @Singleton
    fun provideStore(@ApplicationContext context: Context): Store =
        createStore(context, BuildConfig.API_URL)
}

@HiltAndroidApp
class Cartiva : Application() {
    @Inject lateinit var store: Store

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG)
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder()
                    .detectNetwork()
                    .detectDiskWrites()
                    .penaltyLog()
                    .build()
            )
        val sync =
            PeriodicWorkRequestBuilder<CatalogWorker>(6, TimeUnit.HOURS)
                .setConstraints(
                    Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
                )
                .build()
        WorkManager.getInstance(this)
            .enqueueUniquePeriodicWork("catalog", ExistingPeriodicWorkPolicy.KEEP, sync)
    }
}

class CatalogWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result =
        try {
            (applicationContext as Cartiva).store.refresh()
            Result.success()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
}
