package com.kironillo.presentation.ui.auth

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kironillo.presentation.R
import com.kironillo.presentation.testutil.TestModule
import com.kironillo.presentation.testutil.string
import com.kironillo.presentation.ui.theme.GeTaTaPiTheme
import com.kironillo.presentation.viewmodel.AuthViewModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI-тесты экрана входа: исходная форма, успешный вход, ошибка и валидация.
 */
@RunWith(AndroidJUnit4::class)
class AuthScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun showsLoginFormWithoutSession() {
        val viewModel = TestModule().authViewModel()
        setContent(viewModel)

        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText(string(R.string.auth_login)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onAllNodes(hasSetTextAction()).assertCountEquals(2)
    }

    @Test
    fun successfulLoginInvokesCallback() {
        val module = TestModule()
        val viewModel = module.authViewModel()
        var authenticated = false
        setContent(viewModel) { authenticated = true }

        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText(string(R.string.auth_login)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onAllNodes(hasSetTextAction())[0].performTextInput("user@example.com")
        compose.onAllNodes(hasSetTextAction())[1].performTextInput("secret1")
        compose.onNode(hasText(string(R.string.auth_sign_in)) and hasClickAction()).performClick()

        compose.waitUntil(TIMEOUT) { authenticated }
        assertTrue(authenticated)
    }

    @Test
    fun loginErrorIsShown() {
        val module = TestModule()
        module.authRepository.loginError = IllegalStateException("bad credentials")
        val viewModel = module.authViewModel()
        setContent(viewModel)

        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText(string(R.string.auth_login)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onAllNodes(hasSetTextAction())[0].performTextInput("user@example.com")
        compose.onAllNodes(hasSetTextAction())[1].performTextInput("secret1")
        compose.onNode(hasText(string(R.string.auth_sign_in)) and hasClickAction()).performClick()

        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText("bad credentials").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun emptyFormShowsValidationError() {
        val viewModel = TestModule().authViewModel()
        setContent(viewModel)

        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText(string(R.string.auth_login)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNode(hasText(string(R.string.auth_sign_in)) and hasClickAction()).performClick()

        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText("Введите email").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun registrationModeAddsConfirmationField() {
        val viewModel = TestModule().authViewModel()
        setContent(viewModel)

        compose.waitUntil(TIMEOUT) {
            compose.onAllNodesWithText(string(R.string.auth_login)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(string(R.string.auth_no_account)).performClick()

        compose.onAllNodes(hasSetTextAction()).assertCountEquals(3)
        compose.onNode(hasText(string(R.string.auth_sign_up)) and hasClickAction()).assertExists()
    }

    private fun setContent(
        viewModel: AuthViewModel,
        onAuthenticated: () -> Unit = {},
    ) {
        compose.setContent {
            GeTaTaPiTheme {
                AuthScreen(
                    onAuthenticated = onAuthenticated,
                    viewModel = viewModel,
                )
            }
        }
    }

    private companion object {
        const val TIMEOUT = 5_000L
    }
}
