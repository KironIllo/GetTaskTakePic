package com.kironillo.presentation.history

import com.kironillo.domain.model.CompletedTask
import com.kironillo.domain.model.SubmissionHistoryItem
import com.kironillo.domain.model.SubmissionHistoryPage
import com.kironillo.domain.model.TaskDifficulty
import com.kironillo.domain.model.UserStatistics
import com.kironillo.domain.result.DomainError
import com.kironillo.domain.result.DomainException
import com.kironillo.domain.usecase.GetSubmissionHistoryUseCase
import com.kironillo.domain.usecase.statistics.GetUserStatisticsUseCase
import com.kironillo.presentation.testutil.FakePhotoRepository
import com.kironillo.presentation.testutil.FakeUserStatisticsRepository
import com.kironillo.presentation.testutil.MainDispatcherRule
import com.kironillo.presentation.viewmodel.HistoryUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/**
 * Тесты экрана истории: первая страница, пагинация, статистика и ошибки.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `loads first page and statistics`() =
        runTest {
            val item = historyItem("1")
            val statistics = statistics(currentStreak = 4)
            val photoRepository =
                FakePhotoRepository(
                    pages = mutableListOf(SubmissionHistoryPage(listOf(item), "cursor-1")),
                )
            val statisticsRepository = FakeUserStatisticsRepository(statistics = statistics)

            val viewModel = createViewModel(photoRepository, statisticsRepository)
            advanceUntilIdle()

            assertEquals(
                HistoryUiState.Success(items = listOf(item), hasMore = true),
                viewModel.uiState.value,
            )
            assertEquals(statistics, viewModel.statistics.value)
            assertEquals(listOf(20 to null), photoRepository.historyRequests)
        }

    @Test
    fun `shows error when first page fails`() =
        runTest {
            val photoRepository = FakePhotoRepository(historyError = IllegalStateException("boom"))
            val viewModel = createViewModel(photoRepository, FakeUserStatisticsRepository())

            advanceUntilIdle()

            assertEquals(HistoryUiState.Error("boom"), viewModel.uiState.value)
        }

    @Test
    fun `appends next page without duplicates`() =
        runTest {
            val first = historyItem("1")
            val second = historyItem("2")
            val photoRepository =
                FakePhotoRepository(
                    pages =
                        mutableListOf(
                            SubmissionHistoryPage(listOf(first), "cursor-1"),
                            SubmissionHistoryPage(listOf(first, second), null),
                        ),
                )
            val viewModel = createViewModel(photoRepository, FakeUserStatisticsRepository())
            advanceUntilIdle()

            viewModel.loadNextPage()
            advanceUntilIdle()

            assertEquals(
                HistoryUiState.Success(items = listOf(first, second), hasMore = false),
                viewModel.uiState.value,
            )
            assertEquals(
                listOf(20 to null, 20 to "cursor-1"),
                photoRepository.historyRequests,
            )
        }

    @Test
    fun `keeps loaded items when next page fails`() =
        runTest {
            val item = historyItem("1")
            val photoRepository =
                FakePhotoRepository(
                    pages = mutableListOf(SubmissionHistoryPage(listOf(item), "cursor-1")),
                )
            val viewModel = createViewModel(photoRepository, FakeUserStatisticsRepository())
            advanceUntilIdle()
            photoRepository.historyError = IllegalStateException("next failed")

            viewModel.loadNextPage()
            advanceUntilIdle()

            assertEquals(
                HistoryUiState.Success(
                    items = listOf(item),
                    hasMore = true,
                    loadMoreError = "next failed",
                ),
                viewModel.uiState.value,
            )
        }

    @Test
    fun `maps statistics error to user message`() =
        runTest {
            val statisticsRepository =
                FakeUserStatisticsRepository(
                    error = DomainException(DomainError.Network),
                )
            val viewModel = createViewModel(FakePhotoRepository(), statisticsRepository)

            advanceUntilIdle()

            assertNull(viewModel.statistics.value)
            assertEquals(
                "Нет подключения к интернету. Проверьте сеть и попробуйте снова.",
                viewModel.statisticsError.value,
            )
        }

    @Test
    fun `returns photo url from repository`() =
        runTest {
            val photoRepository = FakePhotoRepository(photoUrl = "https://example.com/photo.jpg")
            val viewModel = createViewModel(photoRepository, FakeUserStatisticsRepository())

            assertEquals("https://example.com/photo.jpg", viewModel.getPhotoUrl("path"))
        }

    private fun createViewModel(
        photoRepository: FakePhotoRepository,
        statisticsRepository: FakeUserStatisticsRepository,
    ): HistoryViewModel =
        HistoryViewModel(
            GetSubmissionHistoryUseCase(photoRepository),
            GetUserStatisticsUseCase(statisticsRepository),
            photoRepository,
        )

    private fun historyItem(id: String): SubmissionHistoryItem =
        SubmissionHistoryItem(
            id = id,
            taskId = "task-$id",
            storagePath = "user/task/photo-$id.jpg",
            status = "completed",
            passed = true,
            feedback = "ok",
            confidence = 0.9,
            createdAt = "2026-01-01T10:00:00Z",
            checkedAt = "2026-01-01T10:01:00Z",
        )

    private fun statistics(currentStreak: Int): UserStatistics =
        UserStatistics(
            completedCount = 1,
            passedCount = 1,
            currentStreak = currentStreak,
            bestStreak = currentStreak,
            lastActivityDate = "2026-01-01",
            completedTasks =
                listOf(
                    CompletedTask(
                        id = "task-1",
                        topicTitle = "Природа",
                        difficulty = TaskDifficulty.EASY,
                        prompt = "Найдите дерево",
                        completedAt = "2026-01-01T10:01:00Z",
                    ),
                ),
        )
}
