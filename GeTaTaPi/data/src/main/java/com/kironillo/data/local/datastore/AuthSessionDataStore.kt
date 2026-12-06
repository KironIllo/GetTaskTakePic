package com.kironillo.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Хранилище токенов и идентификатора пользователя в DataStore.
 *
 * @property dataStore Preferences-хранилище сессии.
 */
@Singleton
class AuthSessionDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    private companion object {
        val ACCESS_TOKEN = stringPreferencesKey("auth_access_token")
        val REFRESH_TOKEN = stringPreferencesKey("auth_refresh_token")
        val USER_ID = stringPreferencesKey("auth_user_id")
        val EXPIRES_AT = longPreferencesKey("auth_expires_at")
    }

    /**
     * Сохраняет данные сессии.
     *
     * @param accessToken Токен доступа.
     * @param refreshToken Токен обновления.
     * @param userId Идентификатор пользователя или `null`, чтобы удалить его.
     * @param expiresIn Время жизни токена в секундах или `null`, если срок неизвестен.
     */
    suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        userId: String?,
        expiresIn: Long?
    ) {
        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN] = accessToken
            preferences[REFRESH_TOKEN] = refreshToken
            if (userId != null) {
                preferences[USER_ID] = userId
            } else {
                preferences.remove(USER_ID)
            }
            if (expiresIn != null) {
                preferences[EXPIRES_AT] =
                    System.currentTimeMillis() + expiresIn * 1000
            }
        }
    }

    /**
     * Возвращает сохранённый токен доступа.
     *
     * @return Токен доступа или `null`, если он не сохранён.
     */
    suspend fun getAccessToken(): String? =
        dataStore.data.first()[ACCESS_TOKEN]

    /**
     * Возвращает сохранённый токен обновления.
     *
     * @return Токен обновления или `null`, если он не сохранён.
     */
    suspend fun getRefreshToken(): String? =
        dataStore.data.first()[REFRESH_TOKEN]

    /**
     * Возвращает идентификатор сохранённого пользователя.
     *
     * @return Идентификатор пользователя или `null`, если он не сохранён.
     */
    suspend fun getUserId(): String? =
        dataStore.data.first()[USER_ID]

    /**
     * Удаляет все данные сохранённой сессии.
     */
    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN)
            preferences.remove(REFRESH_TOKEN)
            preferences.remove(USER_ID)
            preferences.remove(EXPIRES_AT)
        }
    }

    /**
     * Проверяет, истёк ли токен доступа с учётом минутного запаса.
     *
     * @return `true`, если токен истёк или время его жизни неизвестно.
     */
    suspend fun isTokenExpired(): Boolean {
        val expiresAt = dataStore.data.first()[EXPIRES_AT] ?: return true

        return System.currentTimeMillis() >= expiresAt - 60_000
    }
}
