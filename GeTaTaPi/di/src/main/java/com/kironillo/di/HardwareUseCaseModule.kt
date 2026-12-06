package com.kironillo.di

import com.kironillo.domain.hardware.LocationProvider
import com.kironillo.domain.repository.SettingsRepository
import com.kironillo.domain.usecase.photo.GetCurrentLocationUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt-модуль сценариев, связанных с геолокацией.
 */
@Module
@InstallIn(SingletonComponent::class)
class HardwareUseCaseModule {

    /**
     * Создаёт сценарий получения текущего местоположения.
     *
     * @param locationProvider Источник координат.
     * @param settingsRepository Репозиторий настроек.
     * @return Сценарий получения геометки.
     */
    @Provides
    @Singleton
    fun provideGetCurrentLocationUseCase(
        locationProvider: LocationProvider,
        settingsRepository: SettingsRepository,
    ) = GetCurrentLocationUseCase(locationProvider, settingsRepository)
}
