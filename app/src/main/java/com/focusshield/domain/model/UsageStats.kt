package com.focusshield.domain.model

data class UsageStats(
    val packageName: String,
    val appName: String,
    val usageTimeMs: Long,
    val cheatAttempts: Int = 0
)
