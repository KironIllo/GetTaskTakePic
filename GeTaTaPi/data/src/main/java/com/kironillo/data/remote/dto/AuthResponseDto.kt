package com.kironillo.data.remote.dto

/**
 * Ответ Supabase Auth с токенами и данными пользователя.
 *
 * @property access_token Токен доступа или `null`, если нужна проверка email.
 * @property refresh_token Токен обновления или `null`, если сессия не выдана.
 * @property token_type Тип токена, обычно `bearer`.
 * @property expires_in Время жизни токена доступа в секундах.
 * @property user Данные пользователя из ответа.
 * @property id Идентификатор пользователя в альтернативном формате ответа.
 * @property email Email пользователя в альтернативном формате ответа.
 */
data class AuthResponseDto(
    val access_token: String?,
    val refresh_token: String?,
    val token_type: String?,
    val expires_in: Long?,
    val user: AuthUserDto?,
    val id: String?,
    val email: String?,
) {
    /**
     * Идентификатор пользователя, извлечённый из любого поддерживаемого формата ответа.
     */
    val resolvedUserId: String?
        get() = user?.id ?: id
}

/**
 * Данные пользователя из ответа аутентификации.
 *
 * @property id Идентификатор пользователя.
 * @property email Email пользователя.
 */
data class AuthUserDto(
    val id: String,
    val email: String?,
)
