package com.atlasfit.app.data.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.atlasfit.app.AtlasfitApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as AtlasfitApplication
                val medications = app.database.medicationDao().getAllMedications()
                medications.forEach { medication ->
                    app.database.medicationDao().getSchedules(medication.id).forEach { schedule ->
                        if (schedule.enabled) {
                            MedicationAlarmScheduler.schedule(
                                context,
                                medication.id,
                                medication.name,
                                schedule.scheduledTimeMinutes,
                            )
                        }
                    }
                }
            } finally {
                pending.finish()
            }
        }
    }
}
