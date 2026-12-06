package com.kironillo.presentation.viewmodel

/**
 * Состояние экрана аутентификации.
 */
sealed interface AuthUiState {
    /** Проверяется сохранённая сессия при старте приложения. */
    data object CheckingSession : AuthUiState

    /** Пользователь не авторизован и готов к вводу данных. */
    data object Idle : AuthUiState

    /** Выполняется вход или регистрация. */
    data object Loading : AuthUiState

    /**
     * Пользователь успешно аутентифицирован.
     *
     * @property userId Идентификатор пользователя.
     */
    data class Success(
        val userId: String,
    ) : AuthUiState

    /** Регистрация выполнена, требуется подтверждение email. */
    data object EmailConfirmationRequired : AuthUiState

    /**
     * Ошибка аутентификации.
     *
     * @property message Текст ошибки для пользователя.
     */
    data class Error(
        val message: String,
    ) : AuthUiState
}
