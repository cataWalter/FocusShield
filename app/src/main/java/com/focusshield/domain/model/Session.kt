package com.focusshield.domain.model

import java.util.Calendar

data class Session(
    val id: Long = 0,
    val name: String,
    val durationMinutes: Int,
    val strictMode: Boolean = false,
    val isActive: Boolean = false,
    val startTime: Long? = null,
    val scheduledTime: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val remainingTimeMs: Long?
        get() = if (isActive && startTime != null) {
            val elapsed = System.currentTimeMillis() - startTime
            val total = durationMinutes * 60 * 1000L
            (total - elapsed).coerceAtLeast(0)
        } else null

    val isExpired: Boolean
        get() = remainingTimeMs == 0L
    
    val isScheduled: Boolean
        get() = scheduledTime != null && !isActive
    
    val shouldStart: Boolean
        get() = scheduledTime != null && !isActive && 
               System.currentTimeMillis() >= scheduledTime
    
    val formattedDuration: String
        get() = if (durationMinutes >= 60) {
            val hours = durationMinutes / 60
            val mins = durationMinutes % 60
            if (mins > 0) "${hours}h ${mins}m" else "${hours}h"
        } else {
            "${durationMinutes}m"
        }
}

enum class RepeatInterval(
    val displayName: String,
    val calendarField: Int
) {
    DAILY("Daily", Calendar.DAY_OF_YEAR),
    WEEKDAYS("Weekdays", Calendar.DAY_OF_WEEK),
    WEEKENDS("Weekends", Calendar.DAY_OF_WEEK),
    CUSTOM("Custom", -1)
}

data class Schedule(
    val sessionId: Long,
    val hour: Int,
    val minute: Int,
    val repeatInterval: RepeatInterval = RepeatInterval.DAILY,
    val enabled: Boolean = true
) {
    fun nextTriggerTime(): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            
            // If time has passed today, move to next occurrence
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
            
            // Handle repeat intervals
            when (repeatInterval) {
                RepeatInterval.WEEKDAYS -> {
                    while (get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY ||
                           get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                        add(Calendar.DAY_OF_YEAR, 1)
                    }
                }
                RepeatInterval.WEEKENDS -> {
                    while (get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY &&
                           get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
                        add(Calendar.DAY_OF_YEAR, 1)
                    }
                }
                else -> { /* Daily or Custom - keep as is */ }
            }
        }
        return calendar.timeInMillis
    }
    
    val formattedTime: String
        get() = String.format("%02d:%02d", hour, minute)
}