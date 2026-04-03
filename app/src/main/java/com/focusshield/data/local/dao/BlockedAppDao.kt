package com.focusshield.data.local.dao

import androidx.room.*
import com.focusshield.data.local.entity.BlockedAppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedAppDao {
    @Query("SELECT * FROM blocked_apps WHERE sessionId = :sessionId")
    fun getBlockedAppsForSession(sessionId: Long): Flow<List<BlockedAppEntity>>

    @Query("SELECT * FROM blocked_apps WHERE sessionId = :sessionId")
    suspend fun getBlockedAppsForSessionSync(sessionId: Long): List<BlockedAppEntity>

    @Query("SELECT packageName FROM blocked_apps WHERE sessionId = :sessionId AND isBlocked = 1")
    fun getBlockedPackageNames(sessionId: Long): Flow<List<String>>

    @Query("SELECT packageName FROM blocked_apps WHERE sessionId = :sessionId AND isBlocked = 1")
    suspend fun getBlockedPackageNamesSync(sessionId: Long): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlockedApp(app: BlockedAppEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlockedApps(apps: List<BlockedAppEntity>)

    @Delete
    suspend fun deleteBlockedApp(app: BlockedAppEntity)

    @Query("DELETE FROM blocked_apps WHERE sessionId = :sessionId")
    suspend fun deleteAllForSession(sessionId: Long)
}
