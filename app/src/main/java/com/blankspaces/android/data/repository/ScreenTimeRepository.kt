package com.blankspaces.android.data.repository

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process
import java.util.Calendar
import java.util.Locale

data class UsageEventSample(
    val packageName: String,
    val eventType: Int,
    val timestamp: Long
)

object ScreenTimeCalculator {
    const val TYPE_RESUMED = 1
    const val TYPE_PAUSED = 2

    fun calculateTotalMillis(
        events: List<UsageEventSample>,
        nowMillis: Long,
        ignoredPackages: Set<String> = emptySet()
    ): Long {
        val activeStarts = mutableMapOf<String, Long>()
        var total = 0L

        for (event in events.sortedBy { it.timestamp }) {
            if (event.packageName in ignoredPackages) continue
            when (event.eventType) {
                TYPE_RESUMED -> {
                    if (!activeStarts.containsKey(event.packageName)) {
                        activeStarts[event.packageName] = event.timestamp
                    }
                }
                TYPE_PAUSED -> {
                    val start = activeStarts.remove(event.packageName)
                    if (start != null && event.timestamp > start) {
                        total += (event.timestamp - start)
                    }
                }
            }
        }

        // If an app is still in foreground, count up to nowMillis (capped reasonably)
        for ((_, start) in activeStarts) {
            if (nowMillis > start) {
                total += (nowMillis - start)
            }
        }
        return total
    }

    fun formatDuration(totalMillis: Long, isArabic: Boolean): String {
        val totalMinutes = (totalMillis / 60_000L).coerceAtLeast(0L)
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        return if (isArabic) {
            when {
                hours > 0 && minutes > 0 -> "${hours} س ${minutes} د"
                hours > 0 -> "${hours} س"
                else -> "${minutes} د"
            }
        } else {
            when {
                hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
                hours > 0 -> "${hours}h"
                else -> "${minutes}m"
            }
        }
    }
}

class ScreenTimeRepository(private val context: Context) {

    fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun getTodayScreenTimeMillis(): Long {
        if (!hasUsageStatsPermission()) return 0L
        val usageStatsManager =
            context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager ?: return 0L

        val now = System.currentTimeMillis()
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val usageEvents = usageStatsManager.queryEvents(startOfDay, now)
        val samples = mutableListOf<UsageEventSample>()
        val event = UsageEvents.Event()
        while (usageEvents.hasNextEvent()) {
            usageEvents.getNextEvent(event)
            val mappedType = when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> ScreenTimeCalculator.TYPE_RESUMED
                UsageEvents.Event.ACTIVITY_PAUSED,
                UsageEvents.Event.ACTIVITY_STOPPED -> ScreenTimeCalculator.TYPE_PAUSED
                else -> 0
            }
            if (mappedType != 0 && event.packageName != null) {
                samples.add(
                    UsageEventSample(
                        packageName = event.packageName,
                        eventType = mappedType,
                        timestamp = event.timeStamp
                    )
                )
            }
        }
        return ScreenTimeCalculator.calculateTotalMillis(samples, now)
    }

    fun getFormattedTodayScreenTime(locale: Locale = Locale.getDefault()): String {
        val isArabic = locale.language == "ar"
        return ScreenTimeCalculator.formatDuration(getTodayScreenTimeMillis(), isArabic)
    }
}
