package com.kironillo.domain.usecase.auth

import com.kironillo.domain.repository.AuthRepository

/**
 * Сценарий выхода пользователя из аккаунта.
 *
 * @property repository Репозиторий аутентификации.
 */
class LogoutUseCase(
    private val repository: AuthRepository,
) {
    /**
     * Завершает текущую сессию пользователя.
     */
    suspend operator fun invoke() {
        repository.logout()
    }
}
