package com.kironillo.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Корневой Hilt-модуль приложения.
 *
 * Служит точкой расширения для общих зависимостей уровня приложения.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule
