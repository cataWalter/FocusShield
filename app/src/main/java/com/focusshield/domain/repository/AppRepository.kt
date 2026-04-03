package com.focusshield.domain.repository

import com.focusshield.domain.model.AppInfo
import com.focusshield.domain.model.BlockedApp
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    fun getInstalledApps(): Flow<List<AppInfo>>
    fun getBlockedAppsForSession(sessionId: Long): Flow<List<BlockedApp>>
    suspend fun getBlockedPackageNames(sessionId: Long): List<String>
    suspend fun setBlockedApps(sessionId: Long, packageNames: List<String>)
    suspend fun removeBlockedApps(sessionId: Long)
}
