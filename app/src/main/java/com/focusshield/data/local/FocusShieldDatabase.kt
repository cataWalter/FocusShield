package com.focusshield.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.focusshield.data.local.dao.BlockedAppDao
import com.focusshield.data.local.dao.CheatAttemptDao
import com.focusshield.data.local.dao.SessionDao
import com.focusshield.data.local.dao.UsageLogDao
import com.focusshield.data.local.entity.BlockedAppEntity
import com.focusshield.data.local.entity.CheatAttemptEntity
import com.focusshield.data.local.entity.SessionEntity
import com.focusshield.data.local.entity.UsageLogEntity

@Database(
    entities = [
        SessionEntity::class,
        BlockedAppEntity::class,
        UsageLogEntity::class,
        CheatAttemptEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FocusShieldDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
    abstract fun blockedAppDao(): BlockedAppDao
    abstract fun usageLogDao(): UsageLogDao
    abstract fun cheatAttemptDao(): CheatAttemptDao
}
