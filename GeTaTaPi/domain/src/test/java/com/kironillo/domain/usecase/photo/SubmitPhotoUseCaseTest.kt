package com.kironillo.domain.usecase.photo

import com.kironillo.domain.repository.PhotoRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Тесты сценария отправки фотографии, включая необязательные координаты.
 */
class SubmitPhotoUseCaseTest {
    private val repository: PhotoRepository = mockk()

    @Test
    fun `submits without coordinates by default`() =
        runTest {
            coEvery {
                repository.submitPhoto("task-1", "file:///photo.jpg", "key-1", null, null)
            } returns "submission-1"
            val useCase = SubmitPhotoUseCase(repository)

            val submissionId = useCase("task-1", "file:///photo.jpg", "key-1")

            assertEquals("submission-1", submissionId)
            coVerify(exactly = 1) {
                repository.submitPhoto("task-1", "file:///photo.jpg", "key-1", null, null)
            }
        }

    @Test
    fun `forwards coordinates when present`() =
        runTest {
            coEvery {
                repository.submitPhoto("task-1", "file:///photo.jpg", "key-1", 55.75, 37.61)
            } returns "submission-2"
            val useCase = SubmitPhotoUseCase(repository)

            val submissionId =
                useCase(
                    taskId = "task-1",
                    photoPath = "file:///photo.jpg",
                    idempotencyKey = "key-1",
                    latitude = 55.75,
                    longitude = 37.61,
                )

            assertEquals("submission-2", submissionId)
        }

    @Test
    fun `propagates repository exception`() =
        runTest {
            coEvery { repository.submitPhoto(any(), any(), any(), any(), any()) } throws
                IllegalStateException("upload failed")
            val useCase = SubmitPhotoUseCase(repository)

            val error =
                runCatching {
                    useCase("task-1", "file:///photo.jpg", "key-1")
                }.exceptionOrNull()

            assertNotNull(error)
            assertEquals("upload failed", error?.message)
        }
}
