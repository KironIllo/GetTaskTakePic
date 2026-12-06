package com.kironillo.domain.usecase

import com.kironillo.domain.model.SubmissionHistoryItem
import com.kironillo.domain.model.SubmissionHistoryPage
import com.kironillo.domain.repository.PhotoRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Тесты сценария загрузки истории отправок и передачи параметров страницы.
 */
class GetSubmissionHistoryUseCaseTest {
    private val repository: PhotoRepository = mockk()

    @Test
    fun `uses default limit and cursor`() =
        runTest {
            val page = SubmissionHistoryPage(items = emptyList(), nextCursor = null)
            coEvery { repository.getSubmissionHistory(20, null) } returns page
            val useCase = GetSubmissionHistoryUseCase(repository)

            val result = useCase()

            assertEquals(page, result)
            coVerify(exactly = 1) { repository.getSubmissionHistory(20, null) }
        }

    @Test
    fun `forwards explicit paging parameters`() =
        runTest {
            val item =
                SubmissionHistoryItem(
                    id = "submission-1",
                    taskId = "task-1",
                    storagePath = "user/task/photo.jpg",
                    status = "completed",
                    passed = true,
                    feedback = "ok",
                    confidence = 0.9,
                    createdAt = "2026-01-01T10:00:00Z",
                    checkedAt = null,
                )
            val page = SubmissionHistoryPage(items = listOf(item), nextCursor = "cursor-2")
            coEvery { repository.getSubmissionHistory(5, "cursor-1") } returns page
            val useCase = GetSubmissionHistoryUseCase(repository)

            val result = useCase(limit = 5, cursor = "cursor-1")

            assertEquals(page, result)
        }

    @Test
    fun `propagates repository exception`() =
        runTest {
            coEvery { repository.getSubmissionHistory(any(), any()) } throws
                IllegalStateException("network")
            val useCase = GetSubmissionHistoryUseCase(repository)

            val error = runCatching { useCase() }.exceptionOrNull()

            assertNotNull(error)
            assertEquals("network", error?.message)
        }
}
