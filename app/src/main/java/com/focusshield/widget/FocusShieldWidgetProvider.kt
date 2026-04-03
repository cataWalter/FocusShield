package com.focusshield.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.focusshield.R
import com.focusshield.domain.repository.SessionRepository
import com.focusshield.ui.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class FocusShieldWidgetProvider : AppWidgetProvider() {

    @Inject
    lateinit var sessionRepository: SessionRepository

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_focus)

        // Check if there's an active session
        CoroutineScope(Dispatchers.Main).launch {
            val activeSession = sessionRepository.getActiveSession().first()
            
            if (activeSession != null) {
                val remainingMin = (activeSession.remainingTimeMs ?: 0) / 1000 / 60
                val statusText = "Active: ${activeSession.name} (${remainingMin}m remaining)"
                views.setTextViewText(R.id.widget_status, statusText)
                views.setTextViewText(R.id.widget_button, "Stop")
            } else {
                views.setTextViewText(R.id.widget_status, "Ready to focus")
                views.setTextViewText(R.id.widget_button, "Start Focus")
            }
        }

        // Set up click intent to open app
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_button, pendingIntent)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    override fun onEnabled(context: Context) {
        // Widget first enabled
    }

    override fun onDisabled(context: Context) {
        // Widget disabled
    }
}