package com.atlasfit.app.data.sleep

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.atlasfit.app.AtlasfitApplication

class NightUsageWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as AtlasfitApplication
        val usage = try {
            NightUsageDetector.detect(applicationContext, 1)
        } catch (_: SecurityException) {
            return Result.success()
        }
        usage.forEach { app.repository.addNightUsage(it) }
        return Result.success()
    }
}
