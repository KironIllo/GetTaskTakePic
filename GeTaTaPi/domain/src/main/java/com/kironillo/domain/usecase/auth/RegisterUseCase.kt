package com.kironillo.domain.usecase.auth

import com.kironillo.domain.model.AuthRegistrationResult
import com.kironillo.domain.repository.AuthRepository

/**
 * Сценарий регистрации нового пользователя.
 *
 * @property repository Репозиторий аутентификации.
 */
class RegisterUseCase(
    private val repository: AuthRepository,
) {
    /**
     * Регистрирует пользователя по email и паролю.
     *
     * @param email Email нового пользователя.
     * @param password Пароль нового пользователя.
     * @return Результат регистрации с активной сессией или требованием подтверждения email.
     */
    suspend operator fun invoke(
        email: String,
        password: String,
    ): AuthRegistrationResult {
        return repository.register(email, password)
    }
}
