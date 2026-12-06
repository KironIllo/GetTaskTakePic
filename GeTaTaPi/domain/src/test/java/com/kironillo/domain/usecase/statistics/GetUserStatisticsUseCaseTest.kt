package com.kironillo.domain.usecase.statistics

import com.kironillo.domain.model.UserStatistics
import com.kironillo.domain.repository.UserStatisticsRepository
import com.kironillo.domain.result.DomainError
import com.kironillo.domain.result.DomainException
import com.kironillo.domain.result.DomainResult
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Тесты сценария статистики: успех, доменная и неизвестная ошибки.
 */
class GetUserStatisticsUseCaseTest {
    private val repository: UserStatisticsRepository = mockk()

    @Test
    fun `returns statistics on success`() =
        runTest {
            val statistics =
                UserStatistics(
                    completedCount = 2,
                    passedCount = 1,
                    currentStreak = 1,
                    bestStreak = 3,
                    lastActivityDate = "2026-01-01",
                    completedTasks = emptyList(),
                )
            coEvery { repository.getUserStatistics() } returns statistics
            val useCase = GetUserStatisticsUseCase(repository)

            val result = useCase()

            assertEquals(DomainResult.Success(statistics), result)
        }

    @Test
    fun `maps domain exception to typed error`() =
        runTest {
            coEvery { repository.getUserStatistics() } throws
                DomainException(DomainError.Unauthorized)
            val useCase = GetUserStatisticsUseCase(repository)

            val result = useCase()

            assertEquals(DomainResult.Error(DomainError.Unauthorized), result)
        }

    @Test
    fun `maps unexpected exception to unknown error`() =
        runTest {
            coEvery { repository.getUserStatistics() } throws IllegalStateException("boom")
            val useCase = GetUserStatisticsUseCase(repository)

            val result = useCase()

            assertEquals(DomainResult.Error(DomainError.Unknown), result)
        }
}
