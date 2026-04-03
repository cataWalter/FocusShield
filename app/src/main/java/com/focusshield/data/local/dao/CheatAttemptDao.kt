package com.focusshield.data.local.dao

import androidx.room.*
import com.focusshield.data.local.entity.CheatAttemptEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CheatAttemptDao {
    @Query("SELECT * FROM cheat_attempts WHERE timestamp >= :startDate ORDER BY timestamp DESC")
    fun getCheatAttempts(startDate: Long): Flow<List<CheatAttemptEntity>>

    @Query("SELECT COUNT(*) FROM cheat_attempts WHERE timestamp >= :startDate")
    fun getCheatAttemptCount(startDate: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM cheat_attempts WHERE sessionId = :sessionId")
    fun getCheatAttemptCountForSession(sessionId: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheatAttempt(attempt: CheatAttemptEntity): Long
}
