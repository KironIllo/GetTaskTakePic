package com.kironillo.data.remote.auth

import com.kironillo.data.local.datastore.AuthSessionDataStore
import com.kironillo.data.remote.dto.AuthRequestDto
import com.kironillo.data.remote.dto.AuthResponseDto
import com.kironillo.data.remote.dto.AuthUserDto
import com.kironillo.data.remote.dto.CurrentUserDto
import com.kironillo.data.remote.dto.RefreshTokenRequestDto
import com.kironillo.data.repository.httpException
import com.kironillo.domain.model.AuthRegistrationResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import java.io.IOException

/**
 * Тесты репозитория аутентификации: сохранение сессии, регистрация,
 * вход, выход и восстановление сессии при разных ответах сервера.
 */
class AuthRepositoryImplTest {

    private val authApi: AuthApi = mockk()
    private val sessionDataStore: AuthSessionDataStore = mockk(relaxed = true)
    private val repository = AuthRepositoryImpl(authApi, sessionDataStore)

    @Test
    fun `register saves session and returns user id`() = runBlocking {
        coEvery { authApi.register(any()) } returns response(access = "access", refresh = "refresh")

        val result = repository.register("user@example.com", "secret")

        assertEquals(AuthRegistrationResult.Authenticated("user-1"), result)
        coVerify(exactly = 1) {
            sessionDataStore.saveSession("access", "refresh", "user-1", 3600)
        }
    }

    @Test
    fun `register requires email confirmation without tokens`() = runBlocking {
        coEvery { authApi.register(any()) } returns response(access = null, refresh = null)

        val result = repository.register("user@example.com", "secret")

        assertEquals(AuthRegistrationResult.EmailConfirmationRequired, result)
        coVerify(exactly = 0) { sessionDataStore.saveSession(any(), any(), any(), any()) }
    }

    @Test
    fun `register fails without user id`() {
        coEvery { authApi.register(any()) } returns
            response(access = "access", refresh = "refresh").copy(user = null, id = null)

        assertThrows(IllegalStateException::class.java) {
            runBlocking { repository.register("user@example.com", "secret") }
        }
    }

    @Test
    fun `register fails with partial session`() {
        coEvery { authApi.register(any()) } returns response(access = "access", refresh = null)

        assertThrows(IllegalStateException::class.java) {
            runBlocking { repository.register("user@example.com", "secret") }
        }
    }

    @Test
    fun `login saves session and returns user id`() = runBlocking {
        coEvery { authApi.login(any(), any()) } returns response(access = "access", refresh = "refresh")

        val userId = repository.login("user@example.com", "secret")

        assertEquals("user-1", userId)
        coVerify(exactly = 1) {
            sessionDataStore.saveSession("access", "refresh", "user-1", 3600)
        }
    }

    @Test
    fun `login fails without user id`() {
        coEvery { authApi.login(any(), any()) } returns
            response(access = "access", refresh = "refresh").copy(user = null, id = null)

        assertThrows(IllegalStateException::class.java) {
            runBlocking { repository.login("user@example.com", "secret") }
        }
    }

    @Test
    fun `login fails with incomplete session`() {
        coEvery { authApi.login(any(), any()) } returns response(access = null, refresh = "refresh")

        assertThrows(IllegalStateException::class.java) {
            runBlocking { repository.login("user@example.com", "secret") }
        }
    }

    @Test
    fun `logout clears stored session`() = runBlocking {
        repository.logout()

        coVerify(exactly = 1) { sessionDataStore.clearSession() }
    }

    @Test
    fun `get user id returns stored value`() = runBlocking {
        coEvery { sessionDataStore.getUserId() } returns "user-1"

        assertEquals("user-1", repository.getUserId())
    }

    @Test
    fun `restore session returns null without stored user`() = runBlocking {
        coEvery { sessionDataStore.getUserId() } returns null

        assertNull(repository.restoreSession())
    }

    @Test
    fun `restore session clears blank or missing tokens`() = runBlocking {
        coEvery { sessionDataStore.getUserId() } returns "user-1"
        coEvery { sessionDataStore.getAccessToken() } returns " "
        coEvery { sessionDataStore.getRefreshToken() } returns "refresh"

        assertNull(repository.restoreSession())

        coVerify(exactly = 1) { sessionDataStore.clearSession() }
    }

    @Test
    fun `restore session refreshes expired token`() = runBlocking {
        coEvery { sessionDataStore.getUserId() } returns "user-1"
        coEvery { sessionDataStore.getRefreshToken() } returns "refresh"
        coEvery { sessionDataStore.getAccessToken() } returnsMany listOf("old", "new")
        coEvery { sessionDataStore.isTokenExpired() } returns true
        coEvery { authApi.refreshToken(any(), any()) } returns
            response(access = "new", refresh = "new-refresh").copy(user = null, id = null)
        coEvery { authApi.getCurrentUser("Bearer new") } returns
            CurrentUserDto("user-1", "user@example.com")

        assertEquals("user-1", repository.restoreSession())
    }

    @Test
    fun `restore session clears session when refresh fails`() = runBlocking {
        coEvery { sessionDataStore.getUserId() } returns "user-1"
        coEvery { sessionDataStore.getAccessToken() } returns "old"
        coEvery { sessionDataStore.getRefreshToken() } returns "refresh"
        coEvery { sessionDataStore.isTokenExpired() } returns true
        coEvery { authApi.refreshToken(any(), any()) } throws httpException(401)

        assertNull(repository.restoreSession())

        coVerify(exactly = 1) { sessionDataStore.clearSession() }
    }

    @Test
    fun `restore session keeps local user when offline`() = runBlocking {
        coEvery { sessionDataStore.getUserId() } returns "user-1"
        coEvery { sessionDataStore.getAccessToken() } returns "access"
        coEvery { sessionDataStore.getRefreshToken() } returns "refresh"
        coEvery { sessionDataStore.isTokenExpired() } returns false
        coEvery { authApi.getCurrentUser(any()) } throws IOException()

        assertEquals("user-1", repository.restoreSession())
    }

    @Test
    fun `restore session clears session when server rejects token`() = runBlocking {
        coEvery { sessionDataStore.getUserId() } returns "user-1"
        coEvery { sessionDataStore.getAccessToken() } returns "access"
        coEvery { sessionDataStore.getRefreshToken() } returns "refresh"
        coEvery { sessionDataStore.isTokenExpired() } returns false
        coEvery { authApi.getCurrentUser(any()) } throws httpException(401)

        assertNull(repository.restoreSession())

        coVerify(exactly = 1) { sessionDataStore.clearSession() }
    }

    @Test
    fun `restore session keeps local user on server error`() = runBlocking {
        coEvery { sessionDataStore.getUserId() } returns "user-1"
        coEvery { sessionDataStore.getAccessToken() } returns "access"
        coEvery { sessionDataStore.getRefreshToken() } returns "refresh"
        coEvery { sessionDataStore.isTokenExpired() } returns false
        coEvery { authApi.getCurrentUser(any()) } throws httpException(500)

        assertEquals("user-1", repository.restoreSession())
    }

    @Test
    fun `restore session rethrows unexpected http error`() {
        coEvery { sessionDataStore.getUserId() } returns "user-1"
        coEvery { sessionDataStore.getAccessToken() } returns "access"
        coEvery { sessionDataStore.getRefreshToken() } returns "refresh"
        coEvery { sessionDataStore.isTokenExpired() } returns false
        coEvery { authApi.getCurrentUser(any()) } throws httpException(400)

        assertThrows(HttpException::class.java) {
            runBlocking { repository.restoreSession() }
        }
    }

    @Test
    fun `refresh session returns false without refresh token`() = runBlocking {
        coEvery { sessionDataStore.getRefreshToken() } returns null

        assertTrue(!repository.refreshSession())
    }

    @Test
    fun `refresh session saves new tokens`() = runBlocking {
        coEvery { sessionDataStore.getRefreshToken() } returns "refresh"
        coEvery { authApi.refreshToken(any(), any()) } returns
            response(access = "new", refresh = "new-refresh").copy(user = null, id = null)
        coEvery { sessionDataStore.getUserId() } returns "user-1"

        val result = repository.refreshSession()

        assertTrue(result)
        coVerify(exactly = 1) {
            sessionDataStore.saveSession("new", "new-refresh", "user-1", 3600)
        }
    }

    @Test
    fun `refresh session returns false with incomplete response`() = runBlocking {
        coEvery { sessionDataStore.getRefreshToken() } returns "refresh"
        coEvery { authApi.refreshToken(any(), any()) } returns
            response(access = null, refresh = "new-refresh")

        assertTrue(!repository.refreshSession())
    }

    @Test
    fun `refresh session returns false on rejected token`() = runBlocking {
        coEvery { sessionDataStore.getRefreshToken() } returns "refresh"
        coEvery { authApi.refreshToken(any(), any()) } throws httpException(400)

        assertTrue(!repository.refreshSession())
    }

    @Test
    fun `refresh session rethrows server error`() {
        coEvery { sessionDataStore.getRefreshToken() } returns "refresh"
        coEvery { authApi.refreshToken(any(), any()) } throws httpException(500)

        assertThrows(HttpException::class.java) {
            runBlocking { repository.refreshSession() }
        }
    }

    private fun response(
        access: String?,
        refresh: String?,
    ): AuthResponseDto =
        AuthResponseDto(
            access_token = access,
            refresh_token = refresh,
            token_type = "bearer",
            expires_in = 3600,
            user = AuthUserDto("user-1", "user@example.com"),
            id = null,
            email = null,
        )
}
