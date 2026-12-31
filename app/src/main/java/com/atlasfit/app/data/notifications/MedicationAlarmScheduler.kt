package com.atlasfit.app.data.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object MedicationAlarmScheduler {
    fun schedule(
        context: Context,
        medicationId: Long,
        name: String,
        timeMinutes: Int,
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !alarmManager.canScheduleExactAlarms()
        ) {
            context.startActivity(
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            return
        }
        scheduleAt(context, alarmManager, medicationId, name, timeMinutes)
    }

    fun scheduleNext(
        context: Context,
        medicationId: Long,
        name: String,
        timeMinutes: Int,
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !alarmManager.canScheduleExactAlarms()
        ) {
            return
        }
        scheduleAt(context, alarmManager, medicationId, name, timeMinutes)
    }

    private fun scheduleAt(
        context: Context,
        alarmManager: AlarmManager,
        medicationId: Long,
        name: String,
        timeMinutes: Int,
    ) {
        val now = LocalDateTime.now()
        var trigger = LocalDate.now().atTime(LocalTime.ofSecondOfDay(timeMinutes * 60L))
        if (trigger <= now) trigger = trigger.plusDays(1)
        val intent = Intent(context, MedicationAlarmReceiver::class.java)
            .putExtra("medicationId", medicationId)
            .putExtra("name", name)
            .putExtra("timeMinutes", timeMinutes)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            (medicationId * 1000 + timeMinutes).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            trigger.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
            pendingIntent,
        )
    }
}
