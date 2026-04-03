package com.focusshield.domain.model

import android.graphics.drawable.Drawable

data class BlockedApp(
    val id: Long = 0,
    val sessionId: Long,
    val packageName: String,
    val appName: String,
    val icon: Drawable? = null,
    val isBlocked: Boolean = true
)
