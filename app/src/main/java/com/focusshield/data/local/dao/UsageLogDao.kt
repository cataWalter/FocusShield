package com.focusshield.data.local.dao

import androidx.room.*
import com.focusshield.data.local.entity.UsageLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsageLogDao {
    @Query("SELECT * FROM usage_logs WHERE date >= :startDate ORDER BY date DESC")
    fun getUsageLogs(startDate: Long): Flow<List<UsageLogEntity>>

    @Query("SELECT * FROM usage_logs WHERE packageName = :packageName AND date >= :startDate")
    fun getUsageLogsForApp(packageName: String, startDate: Long): Flow<List<UsageLogEntity>>

    @Query("SELECT SUM(durationMs) FROM usage_logs WHERE date >= :startDate")
    fun getTotalUsage(startDate: Long): Flow<Long?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsageLog(log: UsageLogEntity): Long

    @Query("DELETE FROM usage_logs WHERE date < :beforeDate")
    suspend fun deleteOldLogs(beforeDate: Long)
}
