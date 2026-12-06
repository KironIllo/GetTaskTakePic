package com.kironillo.data.repository

import com.kironillo.data.local.datastore.SettingsDataStore
import com.kironillo.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Реализация репозитория настроек поверх [SettingsDataStore].
 *
 * @property settingsDataStore Хранилище пользовательских настроек.
 */
@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
) : SettingsRepository {
    /**
     * Включает или выключает геолокацию для фотографий.
     *
     * @param enabled Новое значение настройки.
     */
    override suspend fun setGeolocationEnabled(enabled: Boolean) = settingsDataStore.setGeolocationEnabled(enabled)

    /**
     * Возвращает состояние настройки геолокации.
     *
     * @return `true`, если геолокация включена.
     */
    override suspend fun isGeolocationEnabled(): Boolean = settingsDataStore.getGeolocationEnabled()

    /**
     * Включает или выключает уведомления.
     *
     * @param enabled Новое значение настройки.
     */
    override suspend fun setNotificationsEnabled(enabled: Boolean) = settingsDataStore.setNotificationsEnabled(enabled)

    /**
     * Возвращает состояние настройки уведомлений.
     *
     * @return `true`, если уведомления включены.
     */
    override suspend fun areNotificationsEnabled(): Boolean = settingsDataStore.getNotificationsEnabled()

    /**
     * Наблюдает за режимом темы оформления.
     *
     * @return Поток с идентификатором режима темы.
     */
    override fun observeThemeMode(): Flow<String> = settingsDataStore.themeMode

    /**
     * Устанавливает режим темы оформления.
     *
     * @param mode Идентификатор режима темы.
     */
    override suspend fun setThemeMode(mode: String) = settingsDataStore.setThemeMode(mode)
}
