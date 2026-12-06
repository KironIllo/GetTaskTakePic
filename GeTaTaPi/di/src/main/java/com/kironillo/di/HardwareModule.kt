package com.kironillo.di

import com.kironillo.data.hardware.HardwarePermissionRepositoryImpl
import com.kironillo.data.hardware.LocationProviderImpl
import com.kironillo.domain.hardware.LocationProvider
import com.kironillo.domain.repository.HardwarePermissionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt-модуль аппаратных зависимостей.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class HardwareModule {
    /**
     * Связывает реализацию репозитория разрешений с доменным интерфейсом.
     *
     * @param impl Реализация репозитория разрешений.
     * @return Доменный репозиторий разрешений.
     */
    @Binds
    @Singleton
    abstract fun bindHardwarePermissionRepository(
        impl: HardwarePermissionRepositoryImpl
    ): HardwarePermissionRepository

    /**
     * Связывает реализацию провайдера геолокации с доменным интерфейсом.
     *
     * @param impl Реализация провайдера геолокации.
     * @return Доменный провайдер геолокации.
     */
    @Binds
    @Singleton
    abstract fun bindLocationProvider(
        impl: LocationProviderImpl,
    ): LocationProvider
}
