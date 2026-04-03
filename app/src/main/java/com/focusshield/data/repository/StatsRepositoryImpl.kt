package com.focusshield.data.repository

import android.content.Context
import android.content.pm.PackageManager
import com.focusshield.data.local.dao.CheatAttemptDao
import com.focusshield.data.local.entity.CheatAttemptEntity
import com.focusshield.domain.model.UsageStats
import com.focusshield.domain.repository.StatsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cheatAttemptDao: CheatAttemptDao
) : StatsRepository {

    override fun getUsageStats(startDate: Long): Flow<List<UsageStats>> {
        return cheatAttemptDao.getCheatAttempts(startDate).flowOn(Dispatchers.IO).combine(
            cheatAttemptDao.getCheatAttempts(startDate).flowOn(Dispatchers.IO)
        ) { attempts, _ ->
            attempts.groupBy { it.packageName }.map { (pkg, attemptsList) ->
                val appName = try {
                    context.packageManager.getApplicationLabel(
                        context.packageManager.getApplicationInfo(pkg, 0)
                    ).toString()
                } catch (e: Exception) {
                    pkg
                }
                UsageStats(
                    packageName = pkg,
                    appName = appName,
                    usageTimeMs = 0,
                    cheatAttempts = attemptsList.size
                )
            }
        }
    }

    override fun getTotalUsageTime(startDate: Long): Flow<Long> {
        return cheatAttemptDao.getCheatAttemptCount(startDate).flowOn(Dispatchers.IO).combine(
            cheatAttemptDao.getCheatAttemptCount(startDate).flowOn(Dispatchers.IO)
        ) { count, _ ->
            count * 60000L
        }
    }

    override fun getCheatAttempts(startDate: Long): Flow<Int> {
        return cheatAttemptDao.getCheatAttemptCount(startDate)
    }

    override suspend fun recordCheatAttempt(packageName: String, sessionId: Long) {
        withContext(Dispatchers.IO) {
            cheatAttemptDao.insertCheatAttempt(
                CheatAttemptEntity(
                    packageName = packageName,
                    sessionId = sessionId
                )
            )
        }
    }
}
