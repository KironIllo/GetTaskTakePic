package com.kironillo.domain.usecase.task

import com.kironillo.domain.model.Topic
import com.kironillo.domain.repository.TaskRepository
import com.kironillo.domain.result.DomainError
import com.kironillo.domain.result.DomainException
import com.kironillo.domain.result.DomainResult
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Тесты сценария загрузки тем: успех, доменная и неизвестная ошибки.
 */
class GetTopicsUseCaseTest {
    private val repository: TaskRepository = mockk()

    @Test
    fun `returns topics on success`() =
        runTest {
            val topics = listOf(Topic("1", "Природа"), Topic("2", "Архитектура"))
            coEvery { repository.getTopics() } returns topics
            val useCase = GetTopicsUseCase(repository)

            val result = useCase()

            assertEquals(DomainResult.Success(topics), result)
        }

    @Test
    fun `maps domain exception to typed error`() =
        runTest {
            coEvery { repository.getTopics() } throws DomainException(DomainError.Network)
            val useCase = GetTopicsUseCase(repository)

            val result = useCase()

            assertEquals(DomainResult.Error(DomainError.Network), result)
        }

    @Test
    fun `maps unexpected exception to unknown error`() =
        runTest {
            coEvery { repository.getTopics() } throws IllegalStateException("boom")
            val useCase = GetTopicsUseCase(repository)

            val result = useCase()

            assertEquals(DomainResult.Error(DomainError.Unknown), result)
        }
}
