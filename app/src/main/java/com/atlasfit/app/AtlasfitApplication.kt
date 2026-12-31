package com.atlasfit.app

import android.app.Application
import com.atlasfit.app.data.local.AtlasfitDatabase
import com.atlasfit.app.data.repository.AtlasfitRepository
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.atlasfit.app.data.sleep.NightUsageWorker
import java.util.concurrent.TimeUnit

class AtlasfitApplication : Application() {
    val database by lazy { AtlasfitDatabase.create(this) }
    val repository by lazy { AtlasfitRepository(database) }

    override fun onCreate() {
        super.onCreate()
        val request = PeriodicWorkRequestBuilder<NightUsageWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "night_usage_detection",
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }
}
