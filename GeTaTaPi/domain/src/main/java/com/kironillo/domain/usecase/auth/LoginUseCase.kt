package com.kironillo.domain.usecase.auth

import com.kironillo.domain.repository.AuthRepository

/**
 * Сценарий входа пользователя по email и паролю.
 *
 * @property repository Репозиторий аутентификации.
 */
class LoginUseCase(
    private val repository: AuthRepository,
) {
    /**
     * Выполняет вход и возвращает идентификатор пользователя.
     *
     * @param email Email пользователя.
     * @param password Пароль пользователя.
     * @return Идентификатор аутентифицированного пользователя.
     */
    suspend operator fun invoke(
        email: String,
        password: String,
    ): String {
        return repository.login(email, password)
    }
}
