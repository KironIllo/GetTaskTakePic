package com.kironillo.di

import com.kironillo.domain.repository.AuthRepository
import com.kironillo.domain.usecase.auth.LoginUseCase
import com.kironillo.domain.usecase.auth.LogoutUseCase
import com.kironillo.domain.usecase.auth.RegisterUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Hilt-модуль сценариев аутентификации.
 */
@Module
@InstallIn(SingletonComponent::class)
object AuthUseCaseModule {

    /**
     * Создаёт сценарий входа.
     *
     * @param repository Репозиторий аутентификации.
     * @return Сценарий входа.
     */
    @Provides
    fun provideLoginUseCase(
        repository: AuthRepository,
    ) = LoginUseCase(repository)

    /**
     * Создаёт сценарий регистрации.
     *
     * @param repository Репозиторий аутентификации.
     * @return Сценарий регистрации.
     */
    @Provides
    fun provideRegisterUseCase(
        repository: AuthRepository,
    ) = RegisterUseCase(repository)

    /**
     * Создаёт сценарий выхода.
     *
     * @param repository Репозиторий аутентификации.
     * @return Сценарий выхода.
     */
    @Provides
    fun provideLogoutUseCase(
        repository: AuthRepository,
    ) = LogoutUseCase(repository)
}
