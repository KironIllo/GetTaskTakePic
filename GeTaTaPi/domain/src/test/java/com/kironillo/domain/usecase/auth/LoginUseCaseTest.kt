package com.kironillo.domain.usecase.auth

import com.kironillo.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Тесты сценария входа: успешный ответ и проброс ошибки репозитория.
 */
class LoginUseCaseTest {
    private val repository: AuthRepository = mockk()

    @Test
    fun `returns user id from repository`() =
        runTest {
            coEvery { repository.login("user@example.com", "secret") } returns "user-1"
            val useCase = LoginUseCase(repository)

            val userId = useCase("user@example.com", "secret")

            assertEquals("user-1", userId)
            coVerify(exactly = 1) { repository.login("user@example.com", "secret") }
        }

    @Test
    fun `propagates repository exception`() =
        runTest {
            coEvery { repository.login(any(), any()) } throws IllegalStateException("boom")
            val useCase = LoginUseCase(repository)

            val error = runCatching { useCase("user@example.com", "secret") }.exceptionOrNull()

            assertNotNull(error)
            assertEquals("boom", error?.message)
        }
}
