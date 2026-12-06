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

/**
 * Hilt-модуль привязки реализаций репозиториев к доменным интерфейсам.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    /**
     * Связывает реализацию репозитория заданий.
     *
     * @param implementation Реализация репозитория заданий.
     * @return Доменный репозиторий заданий.
     */
    @Binds
    @Singleton
    abstract fun bindTaskRepository(
        implementation: TaskRepositoryImpl,
    ): TaskRepository

    /**
     * Связывает реализацию репозитория настроек.
     *
     * @param implementation Реализация репозитория настроек.
     * @return Доменный репозиторий настроек.
     */
    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        implementation: SettingsRepositoryImpl,
    ): SettingsRepository

    /**
     * Связывает реализацию репозитория аутентификации.
     *
     * @param implementation Реализация репозитория аутентификации.
     * @return Доменный репозиторий аутентификации.
     */
    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        implementation: AuthRepositoryImpl,
    ): AuthRepository

    /**
     * Связывает реализацию репозитория статистики пользователя.
     *
     * @param implementation Реализация репозитория статистики.
     * @return Доменный репозиторий статистики.
     */
    @Binds
    @Singleton
    abstract fun bindUserStatisticsRepository(
        implementation: UserStatisticsRepositoryImpl,
    ): UserStatisticsRepository
}
