package com.focusshield.data.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.focusshield.data.local.dao.BlockedAppDao
import com.focusshield.data.local.entity.BlockedAppEntity
import com.focusshield.domain.model.AppInfo
import com.focusshield.domain.model.BlockedApp
import com.focusshield.domain.repository.AppRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val blockedAppDao: BlockedAppDao
) : AppRepository {

    override fun getInstalledApps(): Flow<List<AppInfo>> = flow {
        val pm = context.packageManager
        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { appInfo ->
                (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) == 0 ||
                appInfo.packageName != context.packageName
            }
            .mapNotNull { appInfo ->
                try {
                    AppInfo(
                        packageName = appInfo.packageName,
                        appName = pm.getApplicationLabel(appInfo).toString(),
                        isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                    )
                } catch (e: Exception) {
                    null
                }
            }
            .sortedBy { it.appName.lowercase() }
        emit(apps)
    }.flowOn(Dispatchers.IO)

    override fun getBlockedAppsForSession(sessionId: Long): Flow<List<BlockedApp>> {
        return blockedAppDao.getBlockedAppsForSession(sessionId).map { entities ->
            entities.map { entity ->
                val icon = try {
                    context.packageManager.getApplicationIcon(entity.packageName)
                } catch (e: Exception) {
                    null
                }
                BlockedApp(
                    id = entity.id,
                    sessionId = entity.sessionId,
                    packageName = entity.packageName,
                    appName = entity.appName,
                    icon = icon,
                    isBlocked = entity.isBlocked
                )
            }
        }
    }

    override suspend fun getBlockedPackageNames(sessionId: Long): List<String> {
        return withContext(Dispatchers.IO) {
            blockedAppDao.getBlockedPackageNamesSync(sessionId)
        }
    }

    override suspend fun setBlockedApps(sessionId: Long, packageNames: List<String>) {
        withContext(Dispatchers.IO) {
            blockedAppDao.deleteAllForSession(sessionId)
            val entities = packageNames.map { pkgName ->
                val appName = try {
                    context.packageManager.getApplicationLabel(
                        context.packageManager.getApplicationInfo(pkgName, 0)
                    ).toString()
                } catch (e: Exception) {
                    pkgName
                }
                BlockedAppEntity(
                    sessionId = sessionId,
                    packageName = pkgName,
                    appName = appName,
                    isBlocked = true
                )
            }
            blockedAppDao.insertBlockedApps(entities)
        }
    }

    override suspend fun removeBlockedApps(sessionId: Long) {
        withContext(Dispatchers.IO) {
            blockedAppDao.deleteAllForSession(sessionId)
        }
    }
}
