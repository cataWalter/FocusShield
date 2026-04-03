package com.focusshield.domain.repository

import com.focusshield.domain.model.UsageStats
import kotlinx.coroutines.flow.Flow

interface StatsRepository {
    fun getUsageStats(startDate: Long): Flow<List<UsageStats>>
    fun getTotalUsageTime(startDate: Long): Flow<Long>
    fun getCheatAttempts(startDate: Long): Flow<Int>
    suspend fun recordCheatAttempt(packageName: String, sessionId: Long)
}
