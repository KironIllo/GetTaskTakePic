package com.kironillo.presentation.viewmodel

import com.kironillo.domain.model.AuthRegistrationResult
import com.kironillo.domain.usecase.auth.LoginUseCase
import com.kironillo.domain.usecase.auth.LogoutUseCase
import com.kironillo.domain.usecase.auth.RegisterUseCase
import com.kironillo.presentation.testutil.FakeAuthRepository
import com.kironillo.presentation.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

/**
 * Тесты состояний экрана аутентификации: восстановление сессии, вход,
 * регистрация, выход и обработка ошибок.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `restores existing session on start`() =
        runTest {
            val repository = FakeAuthRepository(restoreResult = "user-7")
            val viewModel = createViewModel(repository)

            advanceUntilIdle()

            assertEquals(AuthUiState.Success("user-7"), viewModel.uiState.value)
        }

    @Test
    fun `shows idle when session is absent`() =
        runTest {
            val viewModel = createViewModel(FakeAuthRepository(restoreResult = null))

            advanceUntilIdle()

            assertEquals(AuthUiState.Idle, viewModel.uiState.value)
        }

    @Test
    fun `shows error when session restore fails`() =
        runTest {
            val repository = FakeAuthRepository(error = RuntimeException("offline"))
            val viewModel = createViewModel(repository)

            advanceUntilIdle()

            assertEquals(AuthUiState.Error("offline"), viewModel.uiState.value)
        }

    @Test
    fun `login trims email and returns success`() =
        runTest {
            val repository = FakeAuthRepository(loginResult = "user-1")
            val viewModel = createViewModel(repository)
            advanceUntilIdle()

            viewModel.login("  user@example.com  ", "secret")
            advanceUntilIdle()

            assertEquals(AuthUiState.Success("user-1"), viewModel.uiState.value)
            assertEquals(listOf("user@example.com" to "secret"), repository.loginCalls)
        }

    @Test
    fun `login maps unauthorized http error`() =
        runTest {
            val httpError = HttpException(Response.error<Any>(401, "".toResponseBody(null)))
            val repository = FakeAuthRepository(error = httpError)
            val viewModel = createViewModel(repository)
            advanceUntilIdle()

            viewModel.login("user@example.com", "wrong")
            advanceUntilIdle()

            assertEquals(AuthUiState.Error("Неверный email или пароль."), viewModel.uiState.value)
        }

    @Test
    fun `register returns authenticated user`() =
        runTest {
            val repository =
                FakeAuthRepository(
                    registerResult = AuthRegistrationResult.Authenticated("user-2"),
                )
            val viewModel = createViewModel(repository)
            advanceUntilIdle()

            viewModel.register(" new@example.com ", "secret")
            advanceUntilIdle()

            assertEquals(AuthUiState.Success("user-2"), viewModel.uiState.value)
            assertEquals(listOf("new@example.com" to "secret"), repository.registerCalls)
        }

    @Test
    fun `register requires email confirmation`() =
        runTest {
            val repository =
                FakeAuthRepository(
                    registerResult = AuthRegistrationResult.EmailConfirmationRequired,
                )
            val viewModel = createViewModel(repository)
            advanceUntilIdle()

            viewModel.register("new@example.com", "secret")
            advanceUntilIdle()

            assertEquals(AuthUiState.EmailConfirmationRequired, viewModel.uiState.value)
        }

    @Test
    fun `register falls back to generic message`() =
        runTest {
            val repository = FakeAuthRepository(error = RuntimeException())
            val viewModel = createViewModel(repository)
            advanceUntilIdle()

            viewModel.register("new@example.com", "secret")
            advanceUntilIdle()

            assertEquals(AuthUiState.Error("Ошибка регистрации"), viewModel.uiState.value)
        }

    @Test
    fun `logout clears state`() =
        runTest {
            val repository = FakeAuthRepository(restoreResult = "user-1")
            val viewModel = createViewModel(repository)
            advanceUntilIdle()

            viewModel.logout()
            advanceUntilIdle()

            assertEquals(AuthUiState.Idle, viewModel.uiState.value)
            assertEquals(1, repository.logoutCalls)
        }

    @Test
    fun `reset state returns idle`() =
        runTest {
            val viewModel = createViewModel(FakeAuthRepository(restoreResult = "user-1"))
            advanceUntilIdle()

            viewModel.resetState()

            assertEquals(AuthUiState.Idle, viewModel.uiState.value)
        }

    private fun createViewModel(repository: FakeAuthRepository): AuthViewModel =
        AuthViewModel(
            LoginUseCase(repository),
            RegisterUseCase(repository),
            LogoutUseCase(repository),
            repository,
        )
}
