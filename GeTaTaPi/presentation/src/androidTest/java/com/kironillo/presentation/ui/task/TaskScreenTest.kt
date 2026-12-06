package com.kironillo.presentation.ui.task

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kironillo.presentation.R
import com.kironillo.presentation.testutil.sampleTask
import com.kironillo.presentation.testutil.string
import com.kironillo.presentation.ui.theme.GeTaTaPiTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI-тесты экрана задания: отображение условия и возврат назад.
 */
@RunWith(AndroidJUnit4::class)
class TaskScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun showsTaskDetailsAndGalleryAction() {
        var backPressed = false

        compose.setContent {
            GeTaTaPiTheme {
                TaskScreen(
                    task = sampleTask,
                    onBack = { backPressed = true },
                    onPhotoSelected = {},
                )
            }
        }

        compose.onNodeWithText(string(R.string.task_topic, sampleTask.topic)).assertExists()
        compose.onNodeWithText(string(R.string.task_text, sampleTask.targetObject)).assertExists()
        compose.onNodeWithText(string(R.string.task_pick_gallery)).assertExists()

        compose.onNodeWithContentDescription(string(R.string.cd_back)).performClick()
        assertTrue(backPressed)
    }
}
