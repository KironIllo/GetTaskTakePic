package com.kironillo.domain.model

/**
 * Результат регистрации пользователя.
 */
sealed interface AuthRegistrationResult {
    /**
     * Пользователь зарегистрирован и сразу получил активную сессию.
     *
     * @property userId Идентификатор созданного пользователя.
     */
    data class Authenticated(
        val userId: String,
    ) : AuthRegistrationResult

    /**
     * Регистрация выполнена, но для входа нужно подтвердить email.
     */
    data object EmailConfirmationRequired : AuthRegistrationResult
}
