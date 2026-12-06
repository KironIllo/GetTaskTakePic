package com.kironillo.presentation.ui.profile

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kironillo.presentation.R
import com.kironillo.presentation.testutil.TestModule
import com.kironillo.presentation.testutil.string
import com.kironillo.presentation.ui.theme.GeTaTaPiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI-тесты экрана профиля: успешная загрузка, выход и ошибка выхода.
 */
@RunWith(AndroidJUnit4::class)
class ProfileScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun showsUserIdAndOpensSettings() {
        val module = TestModule()
        module.authRepository.userId = "user-42"
        val viewModel = module.profileViewModel()
        var settingsOpened = false

        compose.setContent {
            GeTaTaPiTheme {
                ProfileScreen(
                    onBack = {},
                    onSettings = { settingsOpened = true },
                    onLoggedOut = {},
                    viewModel = viewModel,
                )
            }
        }

        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText("user-42").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(string(R.string.action_settings)).performClick()
        assertTrue(settingsOpened)
    }

    @Test
    fun logoutInvokesCallback() {
        val module = TestModule()
        val viewModel = module.profileViewModel()
        var loggedOut = false

        compose.setContent {
            GeTaTaPiTheme {
                ProfileScreen(
                    onBack = {},
                    onSettings = {},
                    onLoggedOut = { loggedOut = true },
                    viewModel = viewModel,
                )
            }
        }

        compose.onNodeWithText(string(R.string.profile_logout)).performClick()
        compose.waitUntil(TIMEOUT) { loggedOut }
        assertEquals(1, module.authRepository.logoutCalls)
    }

    @Test
    fun logoutErrorIsShown() {
        val module = TestModule()
        module.authRepository.logoutError = IllegalStateException("logout failed")
        val viewModel = module.profileViewModel()

        compose.setContent {
            GeTaTaPiTheme {
                ProfileScreen(
                    onBack = {},
                    onSettings = {},
                    onLoggedOut = {},
                    viewModel = viewModel,
                )
            }
        }

        compose.onNodeWithText(string(R.string.profile_logout)).performClick()
        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText("logout failed").fetchSemanticsNodes().isNotEmpty()
        }
    }

    private companion object {
        const val TIMEOUT = 5_000L
    }
}
