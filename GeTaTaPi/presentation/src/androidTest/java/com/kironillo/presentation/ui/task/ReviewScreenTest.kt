package com.kironillo.presentation.ui.task

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kironillo.domain.model.SubmissionResult
import com.kironillo.presentation.R
import com.kironillo.presentation.testutil.TestModule
import com.kironillo.presentation.testutil.createPhotoFile
import com.kironillo.presentation.testutil.passedSubmission
import com.kironillo.presentation.testutil.pluralString
import com.kironillo.presentation.testutil.sampleStatistics
import com.kironillo.presentation.testutil.string
import com.kironillo.presentation.ui.theme.GeTaTaPiTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI-тесты экрана проверки фотографии: успех, неудача и ошибка отправки.
 */
@RunWith(AndroidJUnit4::class)
class ReviewScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun passedReviewShowsSuccessFeedbackAndStreak() {
        val module = TestModule()
        module.photoRepository.status = passedSubmission(feedback = "Nice shot")
        module.statisticsRepository.statistics = sampleStatistics(currentStreak = 4)
        val viewModel = module.reviewViewModel()
        val photo = createPhotoFile()

        compose.setContent {
            GeTaTaPiTheme {
                ReviewScreen(
                    taskId = "task-1",
                    photoUri = photo,
                    onBack = {},
                    onGoHome = {},
                    viewModel = viewModel,
                )
            }
        }

        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText(string(R.string.review_success)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Nice shot").assertExists()
        compose.onNodeWithText(pluralString(R.plurals.home_streak_days, 4)).assertExists()
    }

    @Test
    fun failedReviewShowsFeedback() {
        val module = TestModule()
        module.photoRepository.status =
            SubmissionResult(
                id = "submission-1",
                status = "completed",
                passed = false,
                feedback = "Not a tree",
                confidence = 0.4,
                checkedAt = "2026-01-01T10:00:00Z",
            )
        val viewModel = module.reviewViewModel()
        val photo = createPhotoFile()

        compose.setContent {
            GeTaTaPiTheme {
                ReviewScreen(
                    taskId = "task-1",
                    photoUri = photo,
                    onBack = {},
                    onGoHome = {},
                    viewModel = viewModel,
                )
            }
        }

        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText(string(R.string.review_failed)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Not a tree").assertExists()
    }

    @Test
    fun submitErrorShowsRetryDialog() {
        val module = TestModule()
        module.photoRepository.submitError = IllegalStateException("upload failed")
        val viewModel = module.reviewViewModel()
        val photo = createPhotoFile()

        compose.setContent {
            GeTaTaPiTheme {
                ReviewScreen(
                    taskId = "task-1",
                    photoUri = photo,
                    onBack = {},
                    onGoHome = {},
                    viewModel = viewModel,
                )
            }
        }

        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText("upload failed").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(string(R.string.action_retry)).assertExists()
    }

    private companion object {
        const val TIMEOUT = 10_000L
    }
}
