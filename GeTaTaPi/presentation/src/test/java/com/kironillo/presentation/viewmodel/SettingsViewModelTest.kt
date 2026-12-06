package com.kironillo.presentation.viewmodel

import com.kironillo.domain.model.PermissionStatus
import com.kironillo.presentation.testutil.FakeHardwarePermissionRepository
import com.kironillo.presentation.testutil.FakeLocationProvider
import com.kironillo.presentation.testutil.FakeSettingsRepository
import com.kironillo.presentation.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Тесты настроек: начальное состояние, переключатели и доступность геолокации.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `loads saved settings`() =
        runTest {
            val repository =
                FakeSettingsRepository(
                    initialTheme = "DARK",
                    geolocationEnabled = true,
                    notificationsEnabled = false,
                )
            val viewModel = createViewModel(repository)

            advanceUntilIdle()

            assertEquals(
                SettingsUiState(
                    isLoading = false,
                    geolocationEnabled = true,
                    notificationsEnabled = false,
                    themeMode = "DARK",
                ),
                viewModel.uiState.value,
            )
        }

    @Test
    fun `updates geolocation toggle`() =
        runTest {
            val repository = FakeSettingsRepository(geolocationEnabled = false)
            val viewModel = createViewModel(repository)
            advanceUntilIdle()

            viewModel.setGeolocationEnabled(true)
            advanceUntilIdle()

            assertTrue(repository.geolocationEnabled)
            assertTrue(viewModel.uiState.value.geolocationEnabled)
        }

    @Test
    fun `updates notifications toggle`() =
        runTest {
            val repository = FakeSettingsRepository(notificationsEnabled = true)
            val viewModel = createViewModel(repository)
            advanceUntilIdle()

            viewModel.setNotificationsEnabled(false)
            advanceUntilIdle()

            assertFalse(repository.notificationsEnabled)
            assertFalse(viewModel.uiState.value.notificationsEnabled)
        }

    @Test
    fun `updates theme mode`() =
        runTest {
            val repository = FakeSettingsRepository()
            val viewModel = createViewModel(repository)
            advanceUntilIdle()

            viewModel.setThemeMode("LIGHT")
            advanceUntilIdle()

            assertEquals("LIGHT", repository.themeMode.value)
            assertEquals("LIGHT", viewModel.uiState.value.themeMode)
        }

    @Test
    fun `geolocation is available with permission and enabled gps`() {
        val viewModel =
            createViewModel(
                FakeSettingsRepository(),
                FakeHardwarePermissionRepository(status = PermissionStatus.GRANTED),
                FakeLocationProvider(systemLocationEnabled = true),
            )

        assertTrue(viewModel.canUseGeolocation())
        assertNull(viewModel.geolocationUnavailableReason())
    }

    @Test
    fun `geolocation is unavailable without permission`() {
        val viewModel =
            createViewModel(
                FakeSettingsRepository(),
                FakeHardwarePermissionRepository(status = PermissionStatus.DENIED),
                FakeLocationProvider(systemLocationEnabled = true),
            )

        assertFalse(viewModel.canUseGeolocation())
        assertEquals(GeolocationIssue.PERMISSION, viewModel.geolocationUnavailableReason())
    }

    @Test
    fun `geolocation is unavailable when system gps is off`() {
        val viewModel =
            createViewModel(
                FakeSettingsRepository(),
                FakeHardwarePermissionRepository(status = PermissionStatus.GRANTED),
                FakeLocationProvider(systemLocationEnabled = false),
            )

        assertFalse(viewModel.canUseGeolocation())
        assertEquals(GeolocationIssue.GPS, viewModel.geolocationUnavailableReason())
    }

    private fun createViewModel(
        settingsRepository: FakeSettingsRepository,
        permissionRepository: FakeHardwarePermissionRepository =
            FakeHardwarePermissionRepository(),
        locationProvider: FakeLocationProvider = FakeLocationProvider(),
    ): SettingsViewModel = SettingsViewModel(settingsRepository, permissionRepository, locationProvider)
}
