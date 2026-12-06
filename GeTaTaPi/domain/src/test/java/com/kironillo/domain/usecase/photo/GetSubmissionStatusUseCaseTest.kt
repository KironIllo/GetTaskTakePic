package com.kironillo.domain.usecase.photo

import com.kironillo.domain.model.SubmissionResult
import com.kironillo.domain.repository.PhotoRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Тесты сценария получения статуса проверки отправки.
 */
class GetSubmissionStatusUseCaseTest {
    private val repository: PhotoRepository = mockk()

    @Test
    fun `returns submission status`() =
        runTest {
            val expected =
                SubmissionResult(
                    id = "submission-1",
                    status = "completed",
                    passed = true,
                    feedback = "Найдено дерево",
                    confidence = 0.95,
                    checkedAt = "2026-01-01T10:05:00Z",
                    latitude = 55.75,
                    longitude = 37.61,
                )
            coEvery { repository.getSubmissionStatus("submission-1") } returns expected
            val useCase = GetSubmissionStatusUseCase(repository)

            val result = useCase("submission-1")

            assertEquals(expected, result)
            coVerify(exactly = 1) { repository.getSubmissionStatus("submission-1") }
        }

    @Test
    fun `propagates repository exception`() =
        runTest {
            coEvery { repository.getSubmissionStatus(any()) } throws
                IllegalStateException("not found")
            val useCase = GetSubmissionStatusUseCase(repository)

            val error = runCatching { useCase("missing") }.exceptionOrNull()

            assertNotNull(error)
            assertEquals("not found", error?.message)
        }
}
