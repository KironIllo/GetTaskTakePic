package com.kironillo.data.repository

import com.kironillo.data.remote.NetworkErrorHandler
import com.kironillo.data.remote.StatisticsApi
import com.kironillo.data.remote.connectivity.NetworkConnectivity
import com.kironillo.data.remote.dto.CompletedTaskDto
import com.kironillo.data.remote.dto.UserStatisticsDto
import com.kironillo.domain.model.TaskDifficulty
import com.kironillo.domain.result.DomainError
import com.kironillo.domain.result.DomainException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/**
 * Тесты репозитория статистики: успешный ответ и преобразование сетевых ошибок.
 */
class UserStatisticsRepositoryImplTest {

    @Test
    fun `returns mapped statistics`() = runBlocking {
        val api =
            FakeStatisticsApi(
                response =
                    UserStatisticsDto(
                        completedCount = 1,
                        passedCount = 1,
                        currentStreak = 2,
                        bestStreak = 2,
                        lastActivityDate = "2026-01-01",
                        completedTasks =
                            listOf(
                                CompletedTaskDto(
                                    id = "task-1",
                                    topicTitle = "Природа",
                                    difficulty = "easy",
                                    prompt = "Найдите дерево",
                                    completedAt = null,
                                ),
                            ),
                    ),
            )

        val result = createRepository(api).getUserStatistics()

        assertEquals(1, result.completedCount)
        assertEquals(2, result.currentStreak)
        assertEquals(TaskDifficulty.EASY, result.completedTasks.first().difficulty)
    }

    @Test
    fun `maps http error to domain error`() {
        val api = FakeStatisticsApi(error = httpException(409))

        val exception =
            assertThrows(DomainException::class.java) {
                runBlocking { createRepository(api).getUserStatistics() }
            }

        assertEquals(DomainError.Conflict, exception.domainError)
    }

    @Test
    fun `maps offline io error to network error`() {
        val api = FakeStatisticsApi(error = IOException())
        val connectivity = FakeNetworkConnectivity(connected = false)

        val exception =
            assertThrows(DomainException::class.java) {
                runBlocking { createRepository(api, connectivity).getUserStatistics() }
            }

        assertEquals(DomainError.Network, exception.domainError)
    }

    @Test
    fun `rethrows domain exception`() {
        val api = FakeStatisticsApi(error = DomainException(DomainError.Unauthorized))

        val exception =
            assertThrows(DomainException::class.java) {
                runBlocking { createRepository(api).getUserStatistics() }
            }

        assertEquals(DomainError.Unauthorized, exception.domainError)
    }

    @Test
    fun `rethrows cancellation`() {
        val api = FakeStatisticsApi(error = CancellationException("cancelled"))

        assertThrows(CancellationException::class.java) {
            runBlocking { createRepository(api).getUserStatistics() }
        }
    }

    private fun createRepository(
        api: StatisticsApi,
        connectivity: NetworkConnectivity = FakeNetworkConnectivity(),
    ): UserStatisticsRepositoryImpl =
        UserStatisticsRepositoryImpl(api, NetworkErrorHandler(connectivity))

    private class FakeStatisticsApi(
        private val response: UserStatisticsDto = UserStatisticsDto(),
        private val error: Throwable? = null,
    ) : StatisticsApi {
        override suspend fun getStatistics(): UserStatisticsDto {
            error?.let { throw it }
            return response
        }
    }

    private class FakeNetworkConnectivity(
        private val connected: Boolean = true,
    ) : NetworkConnectivity {
        override fun isConnected(): Boolean = connected
    }
}

/**
 * Создаёт HTTP-исключение с указанным кодом для тестов преобразования ошибок.
 *
 * @param code Код ответа сервера.
 * @return Исключение Retrofit с пустым телом.
 */
internal fun httpException(code: Int): HttpException =
    HttpException(Response.error<Any>(code, "".toResponseBody(null)))
