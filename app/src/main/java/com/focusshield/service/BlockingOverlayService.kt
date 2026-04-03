package com.focusshield.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.focusshield.R
import com.focusshield.databinding.OverlayBlockingBinding
import com.focusshield.domain.repository.SessionRepository
import com.focusshield.domain.repository.StatsRepository
import com.focusshield.ui.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BlockingOverlayService : Service() {

    companion object {
        const val CHANNEL_ID = "overlay_service_channel"
        const val NOTIFICATION_ID = 1002
        const val ACTION_SHOW_OVERLAY = "com.focusshield.ACTION_SHOW_OVERLAY"
        const val ACTION_HIDE_OVERLAY = "com.focusshield.ACTION_HIDE_OVERLAY"
        const val EXTRA_PACKAGE_NAME = "package_name"
        const val EXTRA_APP_NAME = "app_name"
        const val EXTRA_SESSION_ID = "session_id"

        fun show(context: Context, packageName: String, appName: String, sessionId: Long) {
            val intent = Intent(context, BlockingOverlayService::class.java).apply {
                action = ACTION_SHOW_OVERLAY
                putExtra(EXTRA_PACKAGE_NAME, packageName)
                putExtra(EXTRA_APP_NAME, appName)
                putExtra(EXTRA_SESSION_ID, sessionId)
            }
            context.startForegroundService(intent)
        }

        fun hide(context: Context) {
            val intent = Intent(context, BlockingOverlayService::class.java).apply {
                action = ACTION_HIDE_OVERLAY
            }
            context.startService(intent)
        }
    }

    @Inject
    lateinit var sessionRepository: SessionRepository

    @Inject
    lateinit var statsRepository: StatsRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var countDownTimer: CountDownTimer? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_SHOW_OVERLAY -> {
                val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: return START_NOT_STICKY
                val appName = intent.getStringExtra(EXTRA_APP_NAME) ?: packageName
                val sessionId = intent.getLongExtra(EXTRA_SESSION_ID, -1)

                if (sessionId != -1L) {
                    serviceScope.launch {
                        statsRepository.recordCheatAttempt(packageName, sessionId)
                    }
                }

                startForeground(NOTIFICATION_ID, createNotification(appName))
                showOverlay(appName, sessionId)
            }
            ACTION_HIDE_OVERLAY -> {
                hideOverlay()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        hideOverlay()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun showOverlay(appName: String, sessionId: Long) {
        hideOverlay()

        val layoutParams = WindowManager.LayoutParams().apply {
            type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY
            }
            format = PixelFormat.TRANSLUCENT
            flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            width = WindowManager.LayoutParams.MATCH_PARENT
            height = WindowManager.LayoutParams.MATCH_PARENT
            gravity = Gravity.CENTER
        }

        val binding = OverlayBlockingBinding.inflate(LayoutInflater.from(this))
        binding.appNameText.text = appName
        binding.blockedMessage.text = getString(R.string.blocked_message)

        serviceScope.launch {
            val session = sessionRepository.getActiveSession().first()
            session?.let {
                val remainingMs = it.remainingTimeMs
                if (remainingMs != null && remainingMs > 0) {
                    startCountdown(remainingMs, binding)
                } else {
                    binding.remainingTimeText.text = ""
                }
            }
        }

        binding.goBackButton.setOnClickListener {
            hideOverlay()
        }

        try {
            windowManager?.addView(binding.root, layoutParams)
            overlayView = binding.root
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startCountdown(remainingMs: Long, binding: OverlayBlockingBinding) {
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(remainingMs, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = millisUntilFinished / 1000 / 60
                val seconds = (millisUntilFinished / 1000) % 60
                binding.remainingTimeText.text = getString(
                    R.string.blocked_remaining,
                    String.format("%02d:%02d", minutes, seconds)
                )
            }

            override fun onFinish() {
                binding.remainingTimeText.text = ""
            }
        }.start()
    }

    private fun hideOverlay() {
        countDownTimer?.cancel()
        overlayView?.let {
            try {
                windowManager?.removeView(it)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        overlayView = null
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Overlay Service",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "FocusShield blocking overlay"
            setShowBadge(false)
        }
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }

    private fun createNotification(appName: String): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.blocked_title))
            .setContentText("$appName is blocked")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }
}
