package com.rmztech.commerce

import android.app.Application
import android.content.Context
import androidx.work.*
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import com.rmztech.commerce.domain.*
import java.io.IOException
import com.rmztech.commerce.common.*
import javax.inject.Singleton

@EntryPoint
@InstallIn(SingletonComponent::class)
interface SyncDependencies {
    fun refresh(): RefreshCatalog
}

class CatalogWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val deps = EntryPointAccessors.fromApplication(applicationContext, SyncDependencies::class.java)
        return try {
            deps.refresh().invoke()
            Result.success()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: SyncFailure) {
            if (e.reason != Failure.INVALID_RESPONSE && runAttemptCount < 3) Result.retry() else Result.failure()
        } catch (e: IOException) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        } catch (_: Exception) {
            Result.failure()
        }
    }
}
