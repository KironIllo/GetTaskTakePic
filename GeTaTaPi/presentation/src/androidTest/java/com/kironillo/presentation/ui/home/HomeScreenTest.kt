package com.kironillo.presentation.ui.home

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kironillo.domain.model.Task
import com.kironillo.domain.result.DomainError
import com.kironillo.domain.result.DomainException
import com.kironillo.presentation.R
import com.kironillo.presentation.testutil.TestModule
import com.kironillo.presentation.testutil.sampleStatistics
import com.kironillo.presentation.testutil.sampleTask
import com.kironillo.presentation.testutil.sampleTopic
import com.kironillo.presentation.testutil.string
import com.kironillo.presentation.ui.theme.GeTaTaPiTheme
import com.kironillo.presentation.util.toUserMessage
import com.kironillo.presentation.viewmodel.HomeViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI-тесты главного экрана: загруженные задания и ошибка загрузки.
 */
@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun showsTasksAndOpensSelectedTask() {
        val module = TestModule()
        module.taskRepository.tasks = mutableListOf(sampleTask)
        module.taskRepository.topics = mutableListOf(sampleTopic)
        module.statisticsRepository.statistics =
            sampleStatistics(currentStreak = 0, bestStreak = 0)
        val viewModel = module.homeViewModel()
        var selected: Task? = null
        setContent(viewModel) { selected = it }

        compose.waitUntil(TIMEOUT) {
            compose
                .onAllNodesWithText(string(R.string.home_my_tasks))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        compose
            .onNodeWithContentDescription(
                "${string(R.string.home_streak_zero)}. ${string(R.string.home_streak_hint)}",
            ).assertExists()
        compose.onNodeWithText(sampleTask.targetObject).performScrollTo().performClick()

        assertEquals(sampleTask, selected)
    }

    @Test
    fun taskLoadFailureShowsErrorAndRetry() {
        val module = TestModule()
        module.taskRepository.tasksError = DomainException(DomainError.Network)
        val viewModel = module.homeViewModel()
        setContent(viewModel)

        val errorText = DomainError.Network.toUserMessage()
        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText(errorText).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(string(R.string.action_retry)).assertExists()
    }

    private fun setContent(
        viewModel: HomeViewModel,
        onTaskSelected: (Task) -> Unit = {},
    ) {
        compose.setContent {
            GeTaTaPiTheme {
                HomeScreen(
                    onLogout = {},
                    onTaskSelected = onTaskSelected,
                    viewModel = viewModel,
                    onHistory = {},
                    onProfile = {},
                    onSettings = {},
                    onMap = {},
                )
            }
        }
    }

    private companion object {
        const val TIMEOUT = 5_000L
    }
}
