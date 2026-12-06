package com.kironillo.presentation.viewmodel

import com.kironillo.domain.usecase.auth.LogoutUseCase
import com.kironillo.presentation.testutil.FakeAuthRepository
import com.kironillo.presentation.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Тесты профиля: загрузка идентификатора и выход из аккаунта.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `loads current user id`() =
        runTest {
            val repository = FakeAuthRepository(userId = "user-3")
            val viewModel = createViewModel(repository)

            advanceUntilIdle()

            assertEquals("user-3", viewModel.userId.value)
        }

    @Test
    fun `shows fallback when user id is absent`() =
        runTest {
            val viewModel = createViewModel(FakeAuthRepository(userId = null))

            advanceUntilIdle()

            assertEquals("Не удалось получить ID пользователя", viewModel.userId.value)
        }

    @Test
    fun `shows fallback when user id request fails`() =
        runTest {
            val viewModel = createViewModel(FakeAuthRepository(error = RuntimeException("boom")))

            advanceUntilIdle()

            assertEquals("Не удалось получить ID пользователя", viewModel.userId.value)
        }

    @Test
    fun `logout calls success callback`() =
        runTest {
            val repository = FakeAuthRepository(userId = "user-1")
            val viewModel = createViewModel(repository)
            advanceUntilIdle()
            var callbackCalled = false

            viewModel.logout { callbackCalled = true }
            advanceUntilIdle()

            assertTrue(callbackCalled)
            assertEquals(1, repository.logoutCalls)
            assertFalse(viewModel.isLoggingOut.value)
            assertNull(viewModel.logoutError.value)
        }

    @Test
    fun `logout exposes error and resets loading`() =
        runTest {
            val repository = FakeAuthRepository(userId = "user-1")
            val viewModel = createViewModel(repository)
            advanceUntilIdle()
            repository.error = RuntimeException("logout failed")
            var callbackCalled = false

            viewModel.logout { callbackCalled = true }
            advanceUntilIdle()

            assertFalse(callbackCalled)
            assertEquals("logout failed", viewModel.logoutError.value)
            assertFalse(viewModel.isLoggingOut.value)
        }

    private fun createViewModel(repository: FakeAuthRepository): ProfileViewModel = ProfileViewModel(LogoutUseCase(repository), repository)
}
