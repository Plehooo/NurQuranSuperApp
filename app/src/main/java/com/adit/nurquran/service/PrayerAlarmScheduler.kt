package com.adit.nurquran.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.adit.nurquran.data.local.PrayerLocationPrefs
import com.adit.nurquran.domain.usecase.PrayerCalculator

object PrayerAlarmScheduler {
    fun scheduleNext(context: Context): Boolean {
        val location = PrayerLocationPrefs.read(context) ?: return false
        val next = runCatching { PrayerCalculator.next(location.latitude, location.longitude) }.getOrNull() ?: return false
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) return false

        listOf("fajr", "dhuhr", "asr", "maghrib", "isha").forEach { prayerId ->
            val oldIntent = Intent(context, PrayerAlarmReceiver::class.java)
            val oldPending = PendingIntent.getBroadcast(
                context, 7100 + prayerId.hashCode(), oldIntent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            oldPending?.let(alarmManager::cancel)
        }
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_ID, next.id)
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_LABEL, next.label)
            putExtra(PrayerAlarmReceiver.EXTRA_TRIGGER_AT, next.timestamp)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            7100 + next.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timestamp, pending)
        return true
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        listOf("fajr", "dhuhr", "asr", "maghrib", "isha").forEach { prayerId ->
            val pending = PendingIntent.getBroadcast(
                context, 7100 + prayerId.hashCode(),
                Intent(context, PrayerAlarmReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            pending?.let {
                alarmManager.cancel(it)
                it.cancel()
            }
        }
    }
}
