package com.kironillo.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Хранилище пользовательских настроек в DataStore.
 *
 * @property dataStore Preferences-хранилище настроек.
 */
@Singleton
class SettingsDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    private companion object {
        val GEOLOCATION_ENABLED = booleanPreferencesKey("geolocation_enabled")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    /** Поток состояния настройки геолокации. */
    val isGeolocationEnabled: Flow<Boolean> = dataStore.data.map { it[GEOLOCATION_ENABLED] ?: false }

    /** Поток состояния настройки уведомлений. */
    val areNotificationsEnabled: Flow<Boolean> = dataStore.data.map { it[NOTIFICATIONS_ENABLED] ?: true }

    /** Поток выбранного режима темы оформления. */
    val themeMode: Flow<String> = dataStore.data.map { it[THEME_MODE] ?: "SYSTEM" }

    /**
     * Сохраняет настройку геолокации.
     *
     * @param enabled Новое значение настройки.
     */
    suspend fun setGeolocationEnabled(enabled: Boolean) { dataStore.edit { it[GEOLOCATION_ENABLED] = enabled } }

    /**
     * Сохраняет настройку уведомлений.
     *
     * @param enabled Новое значение настройки.
     */
    suspend fun setNotificationsEnabled(enabled: Boolean) { dataStore.edit { it[NOTIFICATIONS_ENABLED] = enabled } }

    /**
     * Сохраняет выбранный режим темы.
     *
     * @param mode Идентификатор режима темы.
     */
    suspend fun setThemeMode(mode: String) { dataStore.edit { it[THEME_MODE] = mode } }

    /**
     * Возвращает текущее значение настройки геолокации.
     *
     * @return `true`, если геолокация включена.
     */
    suspend fun getGeolocationEnabled(): Boolean = isGeolocationEnabled.first()

    /**
     * Возвращает текущее значение настройки уведомлений.
     *
     * @return `true`, если уведомления включены.
     */
    suspend fun getNotificationsEnabled(): Boolean = areNotificationsEnabled.first()

    /**
     * Возвращает текущий режим темы.
     *
     * @return Идентификатор режима темы.
     */
    suspend fun getThemeMode(): String = themeMode.first()
}
