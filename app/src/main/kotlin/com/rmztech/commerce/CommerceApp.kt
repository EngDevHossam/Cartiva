package com.rmztech.commerce

import android.app.Application
import android.content.Context
import androidx.work.*
import dagger.hilt.EntryPoint
import dagger.hilt.android.HiltAndroidApp
import com.rmztech.commerce.domain.*
import com.rmztech.commerce.common.*
import java.util.concurrent.TimeUnit

@HiltAndroidApp
class CommerceApp : Application(), Configuration.Provider {
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().build()

    override fun onCreate() {
        super.onCreate()
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true).build()
        val sync = PeriodicWorkRequestBuilder<CatalogWorker>(12, TimeUnit.HOURS)
            .setConstraints(constraints).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "commerce-catalog", ExistingPeriodicWorkPolicy.KEEP, sync)
    }
}

