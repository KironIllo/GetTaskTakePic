package com.kironillo.domain.usecase.auth

import com.kironillo.domain.model.AuthRegistrationResult
import com.kironillo.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Тесты сценария регистрации: активная сессия, подтверждение email и ошибка.
 */
class RegisterUseCaseTest {
    private val repository: AuthRepository = mockk()

    @Test
    fun `returns authenticated result`() =
        runTest {
            coEvery { repository.register("new@example.com", "secret") } returns
                AuthRegistrationResult.Authenticated("user-2")
            val useCase = RegisterUseCase(repository)

            val result = useCase("new@example.com", "secret")

            assertEquals(AuthRegistrationResult.Authenticated("user-2"), result)
        }

    @Test
    fun `returns email confirmation requirement`() =
        runTest {
            coEvery { repository.register("new@example.com", "secret") } returns
                AuthRegistrationResult.EmailConfirmationRequired
            val useCase = RegisterUseCase(repository)

            val result = useCase("new@example.com", "secret")

            assertEquals(AuthRegistrationResult.EmailConfirmationRequired, result)
        }

    @Test
    fun `propagates repository exception`() =
        runTest {
            coEvery { repository.register(any(), any()) } throws IllegalStateException("offline")
            val useCase = RegisterUseCase(repository)

            val error = runCatching { useCase("new@example.com", "secret") }.exceptionOrNull()

            assertNotNull(error)
            assertEquals("offline", error?.message)
        }
}
