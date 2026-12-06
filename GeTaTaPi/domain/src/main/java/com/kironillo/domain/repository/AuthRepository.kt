package com.kironillo.domain.repository

import com.kironillo.domain.model.AuthRegistrationResult

/**
 * Репозиторий аутентификации и управления пользовательской сессией.
 */
interface AuthRepository {

    /**
     * Регистрирует пользователя по email и паролю.
     *
     * @param email Email нового пользователя.
     * @param password Пароль нового пользователя.
     * @return Результат регистрации: активная сессия или требование подтвердить email.
     */
    suspend fun register(
        email: String,
        password: String,
    ): AuthRegistrationResult

    /**
     * Выполняет вход по email и паролю.
     *
     * @param email Email пользователя.
     * @param password Пароль пользователя.
     * @return Идентификатор аутентифицированного пользователя.
     */
    suspend fun login(
        email: String,
        password: String,
    ): String

    /**
     * Завершает текущую сессию и удаляет сохранённые токены.
     */
    suspend fun logout()

    /**
     * Возвращает идентификатор текущего пользователя из сохранённой сессии.
     *
     * @return Идентификатор пользователя или `null`, если сессии нет.
     */
    suspend fun getUserId(): String?

    /**
     * Пытается восстановить ранее сохранённую сессию.
     *
     * @return Идентификатор восстановленного пользователя или `null`, если сессия недействительна.
     */
    suspend fun restoreSession(): String?
}
