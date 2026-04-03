package com.focusshield.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cheat_attempts")
data class CheatAttemptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val packageName: String,
    val sessionId: Long,
    val timestamp: Long = System.currentTimeMillis()
)
