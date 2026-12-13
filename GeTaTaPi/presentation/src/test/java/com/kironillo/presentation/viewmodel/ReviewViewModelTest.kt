package com.kironillo.presentation.viewmodel

import com.kironillo.domain.model.SubmissionResult
import com.kironillo.domain.model.UserStatistics
import com.kironillo.domain.result.DomainError
import com.kironillo.domain.result.DomainException
import com.kironillo.domain.usecase.photo.GetCurrentLocationUseCase
import com.kironillo.domain.usecase.photo.GetSubmissionStatusUseCase
import com.kironillo.domain.usecase.photo.SubmitPhotoUseCase
import com.kironillo.domain.usecase.statistics.GetUserStatisticsUseCase
import com.kironillo.presentation.testutil.FakeLocationProvider
import com.kironillo.presentation.testutil.FakePhotoRepository
import com.kironillo.presentation.testutil.FakeSettingsRepository
import com.kironillo.presentation.testutil.FakeUserStatisticsRepository
import com.kironillo.presentation.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Тесты проверки фотографии: отправка, опрос статуса, серия и ошибки.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ReviewViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `retry after network failure reuses idempotency key`() =
        runTest {
            val repository = FakePhotoRepository(submitError = java.io.IOException("Connection lost"))
            val viewModel = createViewModel(repository)
            val photo = "file:///photo.jpg"
            viewModel.submitPhoto("task-1", photo)
            advanceUntilIdle()
            assertTrue(viewModel.uiState.value is ReviewUiState.Error)

            repository.submitError = null
            viewModel.submitPhoto("task-1", photo)
            advanceUntilIdle()
            assertEquals(2, repository.submittedPhotos.size)
            assertEquals(repository.submittedPhotos[0], repository.submittedPhotos[1])
            assertTrue(viewModel.uiState.value is ReviewUiState.Success)
        }

    @Test
    fun `successful submission exposes result and streak`() =
        runTest {
            val photoRepository = FakePhotoRepository(status = completed())
            val statisticsRepository =
                FakeUserStatisticsRepository(statistics = statistics(currentStreak = 5))
            val viewModel = createViewModel(photoRepository, statisticsRepository = statisticsRepository)

            viewModel.submitPhoto("task-1", "file:///photo.jpg")
            advanceUntilIdle()

            assertEquals(
                ReviewUiState.Success(completed(), currentStreak = 5),
                viewModel.uiState.value,
            )
            val submitted = photoRepository.submittedPhotos.single()
            assertEquals("task-1", submitted.taskId)
            assertEquals(55.75, submitted.latitude)
            assertEquals(37.61, submitted.longitude)
        }

    @Test
    fun `failed check exposes feedback`() =
        runTest {
            val photoRepository =
                FakePhotoRepository(
                    status =
                        completed(passed = false, feedback = "Объект не найден")
                            .copy(status = "failed"),
                )
            val viewModel = createViewModel(photoRepository)

            viewModel.submitPhoto("task-1", "file:///photo.jpg")
            advanceUntilIdle()

            assertEquals(ReviewUiState.Error("Объект не найден"), viewModel.uiState.value)
        }

    @Test
    fun `processing state is replaced by result after polling`() =
        runTest {
            val photoRepository =
                FakePhotoRepository(
                    statuses =
                        mutableListOf(
                            completed().copy(
                                status = "processing",
                                passed = null,
                                feedback = null,
                                checkedAt = null,
                            ),
                            completed(),
                        ),
                )
            val viewModel = createViewModel(photoRepository)

            viewModel.submitPhoto("task-1", "file:///photo.jpg")
            runCurrent()

            assertEquals(ReviewUiState.Processing("submission-1"), viewModel.uiState.value)

            advanceTimeBy(3_000)
            runCurrent()

            assertEquals(
                ReviewUiState.Success(completed(), currentStreak = 0),
                viewModel.uiState.value,
            )
        }

    @Test
    fun `submission error is shown to user`() =
        runTest {
            val photoRepository = FakePhotoRepository(submitError = IllegalStateException("upload failed"))
            val viewModel = createViewModel(photoRepository)

            viewModel.submitPhoto("task-1", "file:///photo.jpg")
            advanceUntilIdle()

            assertEquals(ReviewUiState.Error("upload failed"), viewModel.uiState.value)
        }

    @Test
    fun `missing location does not block submission`() =
        runTest {
            val photoRepository = FakePhotoRepository(status = completed())
            val locationProvider = FakeLocationProvider(error = IllegalStateException("no gps"))
            val viewModel = createViewModel(photoRepository, locationProvider)

            viewModel.submitPhoto("task-1", "file:///photo.jpg")
            advanceUntilIdle()

            assertEquals(
                ReviewUiState.Success(completed(), currentStreak = 0),
                viewModel.uiState.value,
            )
            assertNull(photoRepository.submittedPhotos.single().latitude)
        }

    @Test
    fun `statistics error keeps success result`() =
        runTest {
            val photoRepository = FakePhotoRepository(status = completed())
            val statisticsRepository =
                FakeUserStatisticsRepository(error = DomainException(DomainError.Network))
            val viewModel = createViewModel(photoRepository, statisticsRepository = statisticsRepository)

            viewModel.submitPhoto("task-1", "file:///photo.jpg")
            advanceUntilIdle()

            assertEquals(ReviewUiState.Success(completed()), viewModel.uiState.value)
        }

    @Test
    fun `status polling error is shown to user`() =
        runTest {
            val photoRepository = FakePhotoRepository(statusError = IllegalStateException("status failed"))
            val viewModel = createViewModel(photoRepository)

            viewModel.submitPhoto("task-1", "file:///photo.jpg")
            advanceUntilIdle()

            assertEquals(ReviewUiState.Error("status failed"), viewModel.uiState.value)
        }

    @Test
    fun `second submit is ignored while processing`() =
        runTest {
            val photoRepository =
                FakePhotoRepository(
                    statuses =
                        mutableListOf(
                            completed().copy(status = "processing", passed = null),
                        ),
                )
            val viewModel = createViewModel(photoRepository)

            viewModel.submitPhoto("task-1", "file:///photo.jpg")
            runCurrent()
            viewModel.submitPhoto("task-1", "file:///photo.jpg")
            runCurrent()

            assertEquals(1, photoRepository.submittedPhotos.size)
        }

    private fun createViewModel(
        photoRepository: FakePhotoRepository,
        locationProvider: FakeLocationProvider = FakeLocationProvider(),
        statisticsRepository: FakeUserStatisticsRepository = FakeUserStatisticsRepository(),
        settingsRepository: FakeSettingsRepository = FakeSettingsRepository(geolocationEnabled = true),
    ): ReviewViewModel =
        ReviewViewModel(
            SubmitPhotoUseCase(photoRepository),
            GetSubmissionStatusUseCase(photoRepository),
            GetCurrentLocationUseCase(locationProvider, settingsRepository),
            GetUserStatisticsUseCase(statisticsRepository),
        )

    private fun completed(
        passed: Boolean = true,
        feedback: String? = "ok",
    ): SubmissionResult =
        SubmissionResult(
            id = "submission-1",
            status = "completed",
            passed = passed,
            feedback = feedback,
            confidence = 0.9,
            checkedAt = "2026-01-01T10:01:00Z",
            latitude = 55.75,
            longitude = 37.61,
        )

    private fun statistics(currentStreak: Int): UserStatistics =
        UserStatistics(
            completedCount = 1,
            passedCount = 1,
            currentStreak = currentStreak,
            bestStreak = currentStreak,
            lastActivityDate = "2026-01-01",
            completedTasks = emptyList(),
        )
}
