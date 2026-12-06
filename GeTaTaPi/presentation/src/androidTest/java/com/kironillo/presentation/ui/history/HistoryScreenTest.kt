package com.kironillo.presentation.ui.history

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kironillo.domain.model.SubmissionHistoryPage
import com.kironillo.presentation.R
import com.kironillo.presentation.history.HistoryViewModel
import com.kironillo.presentation.testutil.TestModule
import com.kironillo.presentation.testutil.pluralString
import com.kironillo.presentation.testutil.sampleCompletedTask
import com.kironillo.presentation.testutil.sampleHistoryItem
import com.kironillo.presentation.testutil.sampleStatistics
import com.kironillo.presentation.testutil.string
import com.kironillo.presentation.ui.theme.GeTaTaPiTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI-тесты экрана истории: загруженная статистика и история, ошибка загрузки.
 */
@RunWith(AndroidJUnit4::class)
class HistoryScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun showsStatisticsAndHistory() {
        val module = TestModule()
        val historyItem = sampleHistoryItem()
        module.photoRepository.pages =
            mutableListOf(SubmissionHistoryPage(items = listOf(historyItem), nextCursor = null))
        module.statisticsRepository.statistics =
            sampleStatistics(
                currentStreak = 3,
                bestStreak = 5,
                completedTasks = listOf(sampleCompletedTask()),
            )
        setContent(module.historyViewModel())

        compose.waitUntil(TIMEOUT) {
            compose
                .onAllNodesWithText(string(R.string.stats_completed_title))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        compose.onNodeWithText(string(R.string.history_result_passed)).assertExists()
        compose.onNodeWithText(string(R.string.stats_completed_count, 1)).assertExists()
        compose.onNodeWithText(pluralString(R.plurals.home_streak_days, 3)).assertExists()
    }

    @Test
    fun historyFailureShowsErrorAndRetry() {
        val module = TestModule()
        module.photoRepository.historyError = IllegalStateException("history failed")
        setContent(module.historyViewModel())

        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText("history failed").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(string(R.string.action_retry)).assertExists()
    }

    private fun setContent(viewModel: HistoryViewModel) {
        compose.setContent {
            GeTaTaPiTheme {
                HistoryScreen(
                    onBack = {},
                    viewModel = viewModel,
                )
            }
        }
    }

    private companion object {
        const val TIMEOUT = 5_000L
    }
}
