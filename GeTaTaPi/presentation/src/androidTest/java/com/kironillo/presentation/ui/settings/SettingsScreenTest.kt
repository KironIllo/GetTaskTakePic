package com.kironillo.presentation.ui.settings

import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.kironillo.domain.model.PermissionStatus
import com.kironillo.presentation.R
import com.kironillo.presentation.testutil.TestModule
import com.kironillo.presentation.testutil.string
import com.kironillo.presentation.ui.theme.GeTaTaPiTheme
import com.kironillo.presentation.viewmodel.SettingsViewModel
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI-тесты экрана настроек: загрузка, переключатель уведомлений и предупреждение
 * об отсутствии разрешения на геолокацию.
 */
@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun showsLoadedSettings() {
        setContent(TestModule().settingsViewModel())

        compose.waitUntil(TIMEOUT) {
            compose
                .onAllNodesWithText(string(R.string.settings_geolocation))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        compose.onNodeWithText(string(R.string.settings_notifications)).assertExists()
        compose.onNodeWithText(string(R.string.settings_theme_system)).assertExists()
        compose.onNodeWithText(string(R.string.settings_permissions)).assertExists()
    }

    @Test
    fun togglingNotificationsUpdatesRepository() {
        val module = TestModule()
        setContent(module.settingsViewModel())

        compose.waitUntil(TIMEOUT) {
            compose
                .onAllNodesWithText(string(R.string.settings_notifications))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        compose.onAllNodes(isToggleable())[1].performClick()
        compose.waitUntil(TIMEOUT) { !module.settingsRepository.notificationsEnabled }
        assertFalse(module.settingsRepository.notificationsEnabled)
    }

    @Test
    fun deniedLocationPermissionShowsWarning() {
        val module = TestModule()
        module.settingsRepository.geolocationEnabled = true
        module.permissionRepository.status = PermissionStatus.DENIED
        setContent(module.settingsViewModel())

        compose.waitUntil(TIMEOUT) {
            compose
                .onAllNodesWithText(string(R.string.settings_location_permission_needed))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    private fun setContent(viewModel: SettingsViewModel) {
        compose.setContent {
            GeTaTaPiTheme {
                SettingsScreen(
                    onBack = {},
                    onNavigateToPermissions = {},
                    viewModel = viewModel,
                )
            }
        }
    }

    private companion object {
        const val TIMEOUT = 5_000L
    }
}
