package com.adit.nurquran.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import com.adit.nurquran.MainActivity
import com.adit.nurquran.R

class AdhanPlaybackService : Service() {
    private var player: ExoPlayer? = null
    private var mediaSession: MediaSession? = null
    private var prayerLabel: String = "Waktu sholat"

    override fun onCreate() {
        super.onCreate()
        createChannel()
        player = ExoPlayer.Builder(this).build()
        mediaSession = MediaSession.Builder(this, requireNotNull(player)).build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                player?.stop()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_MUTE -> {
                player?.volume = 0f
                startForegroundCompat(buildNotification("Azan dibisukan"))
                return START_NOT_STICKY
            }
            ACTION_PLAY -> {
                player?.volume = 1f
                player?.play()
                startForegroundCompat(buildNotification("Memutar audio"))
                return START_NOT_STICKY
            }
            ACTION_PLAY_URI -> {
                val mediaUri = intent?.getStringExtra(EXTRA_MEDIA_URI)
                prayerLabel = intent?.getStringExtra(EXTRA_MEDIA_TITLE) ?: "Murottal"
                if (!mediaUri.isNullOrBlank()) {
                    startForegroundCompat(buildNotification("Memutar $prayerLabel"))
                    player?.apply {
                        setMediaItem(MediaItem.fromUri(mediaUri))
                        prepare()
                        volume = 1f
                        playWhenReady = true
                    }
                }
                return START_NOT_STICKY
            }
            ACTION_ALARM -> {
                prayerLabel = intent?.getStringExtra(EXTRA_PRAYER_LABEL) ?: "Waktu sholat"
                startForegroundCompat(buildNotification("Waktu $prayerLabel telah tiba"))
                startAudioIfConfigured()
            }
        }
        return START_NOT_STICKY
    }

    private fun startAudioIfConfigured() {
        val saved = getSharedPreferences("nurquran_settings", MODE_PRIVATE).getString("adhan_uri", null)
        val rawId = resources.getIdentifier("adhan", "raw", packageName)
        val uri = when {
            !saved.isNullOrBlank() -> Uri.parse(saved)
            rawId != 0 -> Uri.parse("android.resource://$packageName/$rawId")
            else -> null
        }
        if (uri == null) {
            startForegroundCompat(buildNotification("Waktu $prayerLabel — tambahkan file audio azan"))
            return
        }
        player?.apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            volume = 1f
            playWhenReady = true
        }
    }

    private fun startForegroundCompat(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(message: String): Notification {
        val openIntent = PendingIntent.getActivity(
            this, 8001, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        fun actionPending(action: String, request: Int) = PendingIntent.getService(
            this, request, Intent(this, AdhanPlaybackService::class.java).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_islamic_star)
            .setContentTitle("NurQuran • $prayerLabel")
            .setContentText(message)
            .setContentIntent(openIntent)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(true)
            .addAction(0, "Putar Azan", actionPending(ACTION_PLAY, 8002))
            .addAction(0, "Mute", actionPending(ACTION_MUTE, 8003))
            .addAction(0, "Stop", actionPending(ACTION_STOP, 8004))
            .build()
    }

    private fun createChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Pengingat Azan", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Pengingat waktu sholat dan pemutaran azan"
                    setSound(null, null)
                }
            )
        }
    }

    override fun onDestroy() {
        mediaSession?.release()
        mediaSession = null
        player?.release()
        player = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_ALARM = "com.adit.nurquran.action.ALARM"
        const val ACTION_PLAY = "com.adit.nurquran.action.PLAY"
        const val ACTION_MUTE = "com.adit.nurquran.action.MUTE"
        const val ACTION_STOP = "com.adit.nurquran.action.STOP"
        const val ACTION_PLAY_URI = "com.adit.nurquran.action.PLAY_URI"
        const val EXTRA_MEDIA_URI = "extra_media_uri"
        const val EXTRA_MEDIA_TITLE = "extra_media_title"
        const val EXTRA_PRAYER_LABEL = "extra_prayer_label"
        private const val CHANNEL_ID = "nurquran_adhan"
        private const val NOTIFICATION_ID = 4201
    }
}
