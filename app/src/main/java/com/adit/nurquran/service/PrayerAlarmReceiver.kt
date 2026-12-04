package com.adit.nurquran.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val label = intent.getStringExtra(EXTRA_PRAYER_LABEL) ?: "Waktu sholat"
        val serviceIntent = Intent(context, AdhanPlaybackService::class.java).apply {
            action = AdhanPlaybackService.ACTION_ALARM
            putExtra(AdhanPlaybackService.EXTRA_PRAYER_LABEL, label)
        }
        runCatching { ContextCompat.startForegroundService(context, serviceIntent) }
        // Schedule the next prayer immediately; exact delivery can still be affected by OEM policies.
        PrayerAlarmScheduler.scheduleNext(context)
    }

    companion object {
        const val EXTRA_PRAYER_ID = "prayer_id"
        const val EXTRA_PRAYER_LABEL = "prayer_label"
        const val EXTRA_TRIGGER_AT = "trigger_at"
    }
}
