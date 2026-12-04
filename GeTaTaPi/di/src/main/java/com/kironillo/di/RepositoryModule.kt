package com.kironillo.di

import com.kironillo.data.remote.auth.AuthRepositoryImpl
import com.kironillo.data.repository.SettingsRepositoryImpl
import com.kironillo.data.repository.TaskRepositoryImpl
import com.kironillo.data.repository.UserStatisticsRepositoryImpl
import com.kironillo.domain.repository.AuthRepository
import com.kironillo.domain.repository.SettingsRepository
import com.kironillo.domain.repository.TaskRepository
import com.kironillo.domain.repository.UserStatisticsRepository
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
    abstract fun bindTaskRepository(
        implementation: TaskRepositoryImpl,
    ): TaskRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        implementation: SettingsRepositoryImpl,
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        implementation: AuthRepositoryImpl,
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserStatisticsRepository(
        implementation: UserStatisticsRepositoryImpl,
    ): UserStatisticsRepository
}
