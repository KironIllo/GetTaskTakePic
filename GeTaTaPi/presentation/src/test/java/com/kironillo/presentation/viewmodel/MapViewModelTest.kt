package com.kironillo.presentation.viewmodel

import com.kironillo.domain.model.SubmissionHistoryItem
import com.kironillo.domain.model.SubmissionHistoryPage
import com.kironillo.domain.usecase.GetSubmissionHistoryUseCase
import com.kironillo.presentation.testutil.FakePhotoRepository
import com.kironillo.presentation.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Тесты загрузки фотографий для карты: все страницы, фильтрация координат и ошибки.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MapViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `loads all pages and keeps only valid coordinates`() =
        runTest {
            val valid = historyItem("1", 55.75, 37.61)
            val withoutCoordinates = historyItem("2", null, null)
            val invalidLatitude = historyItem("3", 120.0, 37.61)
            val invalidLongitude = historyItem("4", 55.75, 200.0)
            val photoRepository =
                FakePhotoRepository(
                    pages =
                        mutableListOf(
                            SubmissionHistoryPage(
                                listOf(valid, withoutCoordinates, invalidLatitude),
                                "cursor-1",
                            ),
                            SubmissionHistoryPage(listOf(invalidLongitude), null),
                        ),
                )
            val viewModel = createViewModel(photoRepository)

            advanceUntilIdle()

            assertEquals(MapUiState.Ready(listOf(valid)), viewModel.uiState.value)
            assertEquals(
                listOf(100 to null, 100 to "cursor-1"),
                photoRepository.historyRequests,
            )
        }

    @Test
    fun `returns empty ready state without geotagged photos`() =
        runTest {
            val photoRepository =
                FakePhotoRepository(
                    pages = mutableListOf(SubmissionHistoryPage(emptyList(), null)),
                )
            val viewModel = createViewModel(photoRepository)

            advanceUntilIdle()

            assertEquals(MapUiState.Ready(emptyList()), viewModel.uiState.value)
        }

    @Test
    fun `shows error when history fails`() =
        runTest {
            val photoRepository = FakePhotoRepository(historyError = IllegalStateException("boom"))
            val viewModel = createViewModel(photoRepository)

            advanceUntilIdle()

            assertEquals(MapUiState.Error, viewModel.uiState.value)
        }

    @Test
    fun `retries loading after error`() =
        runTest {
            val photoRepository = FakePhotoRepository(historyError = IllegalStateException("boom"))
            val viewModel = createViewModel(photoRepository)
            advanceUntilIdle()
            photoRepository.historyError = null
            photoRepository.pages =
                mutableListOf(SubmissionHistoryPage(listOf(historyItem("1", 55.75, 37.61)), null))

            viewModel.loadPhotos()
            advanceUntilIdle()

            assertEquals(
                MapUiState.Ready(listOf(historyItem("1", 55.75, 37.61))),
                viewModel.uiState.value,
            )
        }

    @Test
    fun `returns photo url from repository`() =
        runTest {
            val photoRepository = FakePhotoRepository(photoUrl = "https://example.com/photo.jpg")
            val viewModel = createViewModel(photoRepository)

            assertEquals("https://example.com/photo.jpg", viewModel.getPhotoUrl("path"))
        }

    private fun createViewModel(photoRepository: FakePhotoRepository): MapViewModel =
        MapViewModel(
            GetSubmissionHistoryUseCase(photoRepository),
            photoRepository,
        )

    private fun historyItem(
        id: String,
        latitude: Double?,
        longitude: Double?,
    ): SubmissionHistoryItem =
        SubmissionHistoryItem(
            id = id,
            taskId = "task-$id",
            storagePath = "user/task/photo-$id.jpg",
            status = "completed",
            passed = true,
            feedback = null,
            confidence = null,
            createdAt = "2026-01-01T10:00:00Z",
            checkedAt = null,
            latitude = latitude,
            longitude = longitude,
        )
}
