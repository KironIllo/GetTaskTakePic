package com.kironillo.presentation.viewmodel

import com.kironillo.presentation.testutil.FakeSettingsRepository
import com.kironillo.presentation.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Тесты ViewModel темы: начальное значение, обновление и отбрасывание неизвестного режима.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ThemeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `exposes stored theme`() =
        runTest {
            val repository = FakeSettingsRepository(initialTheme = "DARK")
            val viewModel = ThemeViewModel(repository)
            backgroundScope.launch { viewModel.themeMode.collect { } }

            advanceUntilIdle()

            assertEquals("DARK", viewModel.themeMode.value)
        }

    @Test
    fun `updates supported theme`() =
        runTest {
            val repository = FakeSettingsRepository(initialTheme = "SYSTEM")
            val viewModel = ThemeViewModel(repository)
            backgroundScope.launch { viewModel.themeMode.collect { } }
            advanceUntilIdle()

            viewModel.setThemeMode("LIGHT")
            advanceUntilIdle()

            assertEquals("LIGHT", repository.themeMode.value)
            assertEquals("LIGHT", viewModel.themeMode.value)
        }

    @Test
    fun `ignores unsupported theme`() =
        runTest {
            val repository = FakeSettingsRepository(initialTheme = "SYSTEM")
            val viewModel = ThemeViewModel(repository)
            backgroundScope.launch { viewModel.themeMode.collect { } }
            advanceUntilIdle()

            viewModel.setThemeMode("SEPIA")
            advanceUntilIdle()

            assertEquals("SYSTEM", repository.themeMode.value)
        }
}
