package com.kironillo.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Репозиторий пользовательских настроек приложения.
 */
interface SettingsRepository {
    /**
     * Включает или выключает добавление геометки к фотографиям.
     *
     * @param enabled Новое значение настройки.
     */
    suspend fun setGeolocationEnabled(enabled: Boolean)

    /**
     * Возвращает, включена ли геолокация для фотографий.
     *
     * @return `true`, если геометка включена.
     */
    suspend fun isGeolocationEnabled(): Boolean

    /**
     * Включает или выключает уведомления.
     *
     * @param enabled Новое значение настройки.
     */
    suspend fun setNotificationsEnabled(enabled: Boolean)

    /**
     * Возвращает, включены ли уведомления.
     *
     * @return `true`, если уведомления включены.
     */
    suspend fun areNotificationsEnabled(): Boolean

    /**
     * Наблюдает за выбранным режимом темы оформления.
     *
     * @return Поток с идентификатором режима темы.
     */
    fun observeThemeMode(): Flow<String>

    /**
     * Устанавливает режим темы оформления.
     *
     * @param mode Идентификатор режима темы.
     */
    suspend fun setThemeMode(mode: String)
}
