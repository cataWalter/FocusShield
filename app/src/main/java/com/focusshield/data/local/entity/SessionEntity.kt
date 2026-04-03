package com.focusshield.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val durationMinutes: Int,
    val strictMode: Boolean = false,
    val isActive: Boolean = false,
    val startTime: Long? = null,
    val scheduledTime: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
