package com.kironillo.presentation.ui.map

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kironillo.presentation.R
import com.kironillo.presentation.testutil.TestModule
import com.kironillo.presentation.testutil.string
import com.kironillo.presentation.ui.theme.GeTaTaPiTheme
import com.kironillo.presentation.viewmodel.MapViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI-тесты экрана карты: пустое состояние и ошибка загрузки.
 */
@RunWith(AndroidJUnit4::class)
class MapScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun emptyMapShowsPlaceholder() {
        val viewModel = TestModule().mapViewModel()
        setContent(viewModel)

        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText(string(R.string.map_empty)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun loadFailureShowsErrorAndRetry() {
        val module = TestModule()
        module.photoRepository.historyError = IllegalStateException("history failed")
        setContent(module.mapViewModel())

        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText(string(R.string.map_load_error)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(string(R.string.action_retry)).assertExists()
    }

    private fun setContent(viewModel: MapViewModel) {
        compose.setContent {
            GeTaTaPiTheme {
                MapScreen(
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
