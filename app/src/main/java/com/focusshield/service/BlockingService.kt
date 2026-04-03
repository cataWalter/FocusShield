package com.focusshield.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.focusshield.R
import com.focusshield.ui.MainActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BlockingService : Service() {

    companion object {
        const val CHANNEL_ID = "blocking_service_channel"
        const val CHANNEL_ID_BLOCKED = "blocked_notification_channel"
        const val NOTIFICATION_ID = 1001
        const val NOTIFICATION_ID_BLOCKED = 1002
        const val ACTION_START = "com.focusshield.ACTION_START_BLOCKING"
        const val ACTION_STOP = "com.focusshield.ACTION_STOP_BLOCKING"
        const val EXTRA_SESSION_ID = "session_id"
        const val EXTRA_SESSION_NAME = "session_name"
        const val EXTRA_REMAINING_MINUTES = "remaining_minutes"

        fun start(context: Context, sessionId: Long, sessionName: String = "Focus Session", remainingMinutes: Int = 0) {
            val intent = Intent(context, BlockingService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_SESSION_ID, sessionId)
                putExtra(EXTRA_SESSION_NAME, sessionName)
                putExtra(EXTRA_REMAINING_MINUTES, remainingMinutes)
            }
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, BlockingService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private var currentSessionName = "Focus Session"
    private var remainingMinutes = 0

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val sessionId = intent.getLongExtra(EXTRA_SESSION_ID, -1)
                currentSessionName = intent.getStringExtra(EXTRA_SESSION_NAME) ?: "Focus Session"
                remainingMinutes = intent.getIntExtra(EXTRA_REMAINING_MINUTES, 0)
                
                if (sessionId != -1L) {
                    startForeground(NOTIFICATION_ID, createActiveSessionNotification())
                }
            }
            ACTION_STOP -> {
                val notificationManager = getSystemService(NotificationManager::class.java)
                notificationManager.cancel(NOTIFICATION_ID_BLOCKED)
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannels() {
        val notificationManager = getSystemService(NotificationManager::class.java)
        
        // Active session channel
        val activeChannel = NotificationChannel(
            CHANNEL_ID,
            "Active Focus Session",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows when a focus session is active"
            setShowBadge(false)
            setSound(null, null)
        }
        notificationManager.createNotificationChannel(activeChannel)
        
        // Blocked app notification channel
        val blockedChannel = NotificationChannel(
            CHANNEL_ID_BLOCKED,
            "Blocked Apps",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notification when an app is blocked"
            enableVibration(true)
        }
        notificationManager.createNotificationChannel(blockedChannel)
    }

    private fun createActiveSessionNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        
        val stopIntent = Intent(this, BlockingService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(currentSessionName)
            .setContentText("Focus mode active • ${remainingMinutes}m remaining")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .addAction(
                R.drawable.ic_launcher_foreground,
                "Stop",
                stopPendingIntent
            )
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }
    
    fun createBlockedNotification(appName: String): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID_BLOCKED)
            .setContentTitle("$appName blocked")
            .setContentText("Stay focused! $appName is blocked during your session.")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setOngoing(false)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()
    }
}