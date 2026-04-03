package com.focusshield.di

import android.content.Context
import androidx.room.Room
import com.focusshield.data.local.FocusShieldDatabase
import com.focusshield.data.local.dao.BlockedAppDao
import com.focusshield.data.local.dao.CheatAttemptDao
import com.focusshield.data.local.dao.SessionDao
import com.focusshield.data.local.dao.UsageLogDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FocusShieldDatabase {
        return Room.databaseBuilder(
            context,
            FocusShieldDatabase::class.java,
            "focusshield_db"
        ).build()
    }

    @Provides
    fun provideSessionDao(database: FocusShieldDatabase): SessionDao {
        return database.sessionDao()
    }

    @Provides
    fun provideBlockedAppDao(database: FocusShieldDatabase): BlockedAppDao {
        return database.blockedAppDao()
    }

    @Provides
    fun provideUsageLogDao(database: FocusShieldDatabase): UsageLogDao {
        return database.usageLogDao()
    }

    @Provides
    fun provideCheatAttemptDao(database: FocusShieldDatabase): CheatAttemptDao {
        return database.cheatAttemptDao()
    }
}
