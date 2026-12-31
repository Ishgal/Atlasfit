package com.atlasfit.app.data.sleep

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import com.atlasfit.app.data.local.entity.PhoneUsageNightEntity
import java.time.Instant
import java.time.ZoneId

object NightUsageDetector {
    fun detect(context: Context, profileId: Long): List<PhoneUsageNightEntity> {
        val manager = context.getSystemService(UsageStatsManager::class.java)
        val now = System.currentTimeMillis()
        val events = manager.queryEvents(now - 15 * 60 * 1000, now)
        val usage = mutableListOf<PhoneUsageNightEntity>()
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType != UsageEvents.Event.ACTIVITY_RESUMED &&
                event.eventType != UsageEvents.Event.SCREEN_INTERACTIVE
            ) {
                continue
            }
            val hour = Instant.ofEpochMilli(event.timeStamp)
                .atZone(ZoneId.systemDefault())
                .hour
            if (hour >= 23 || hour <= 5) {
                usage += PhoneUsageNightEntity(
                    profileId = profileId,
                    occurredAtEpochMillis = event.timeStamp,
                    hourOfDay = hour,
                    reason = null,
                )
            }
        }
        return usage
    }
}
