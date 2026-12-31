package com.atlasfit.app.data.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.atlasfit.app.R

class MedicationAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val medicationId = intent.getLongExtra("medicationId", 0)
        val name = intent.getStringExtra("name") ?: "Medicina"
        val timeMinutes = intent.getIntExtra("timeMinutes", 0)
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            "medication_reminders",
            "Recordatorios de medicinas",
            NotificationManager.IMPORTANCE_HIGH,
        )
        manager.createNotificationChannel(channel)
        val notification = NotificationCompat.Builder(context, "medication_reminders")
            .setSmallIcon(R.drawable.ic_nav_health)
            .setContentTitle("Hora de tu medicina")
            .setContentText("Toma $name según lo indicado por tu médico.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        manager.notify((medicationId * 1000 + timeMinutes).toInt(), notification)
        MedicationAlarmScheduler.scheduleNext(context, medicationId, name, timeMinutes)
    }
}
