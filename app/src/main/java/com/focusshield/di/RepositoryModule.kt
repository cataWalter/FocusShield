package com.focusshield.di

import com.focusshield.data.repository.AppRepositoryImpl
import com.focusshield.data.repository.SessionRepositoryImpl
import com.focusshield.data.repository.StatsRepositoryImpl
import com.focusshield.domain.repository.AppRepository
import com.focusshield.domain.repository.SessionRepository
import com.focusshield.domain.repository.StatsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository

    @Binds
    @Singleton
    abstract fun bindAppRepository(impl: AppRepositoryImpl): AppRepository

    @Binds
    @Singleton
    abstract fun bindStatsRepository(impl: StatsRepositoryImpl): StatsRepository
}
