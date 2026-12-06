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
 * Тесты сценария выхода из аккаунта.
 */
class LogoutUseCaseTest {
    private val repository: AuthRepository = mockk()

    @Test
    fun `clears session through repository`() =
        runTest {
            coEvery { repository.logout() } returns Unit
            val useCase = LogoutUseCase(repository)

            useCase()

            coVerify(exactly = 1) { repository.logout() }
        }

    @Test
    fun `propagates repository exception`() =
        runTest {
            coEvery { repository.logout() } throws IllegalStateException("failed")
            val useCase = LogoutUseCase(repository)

            val error = runCatching { useCase() }.exceptionOrNull()

            assertNotNull(error)
            assertEquals("failed", error?.message)
        }
}
