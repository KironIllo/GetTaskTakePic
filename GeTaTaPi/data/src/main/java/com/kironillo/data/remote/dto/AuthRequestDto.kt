package com.kironillo.data.remote.dto

/**
 * Запрос регистрации или входа.
 *
 * @property email Email пользователя.
 * @property password Пароль пользователя.
 */
data class AuthRequestDto(
    val email: String,
    val password: String,
)

/**
 * Запрос обновления пары токенов.
 *
 * @property refresh_token Ранее выданный refresh-токен.
 */
data class RefreshTokenRequestDto(
    val refresh_token: String,
)
