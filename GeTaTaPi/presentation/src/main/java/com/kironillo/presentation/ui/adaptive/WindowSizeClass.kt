package com.kironillo.presentation.ui.adaptive

import android.app.Activity
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * Window size class of the hosting activity. It is null in previews and in
 * contexts where an Activity is not available, so callers fall back to Compact.
 */
val LocalWindowSizeClass = staticCompositionLocalOf<WindowSizeClass?> { null }

/**
 * Provides the current window size class to all screens. The host activity is
 * read from the composition, so this also works from the debug demo activity.
 */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun ProvideWindowSizeClass(content: @Composable () -> Unit) {
    val activity = LocalContext.current as? Activity
    val windowSizeClass = activity?.let { calculateWindowSizeClass(it) }
    CompositionLocalProvider(LocalWindowSizeClass provides windowSizeClass, content = content)
}

@Composable
fun currentWidthSizeClass(): WindowWidthSizeClass = LocalWindowSizeClass.current?.widthSizeClass ?: WindowWidthSizeClass.Compact

@Composable
fun isCompactWidth(): Boolean = currentWidthSizeClass() == WindowWidthSizeClass.Compact

@Composable
fun isExpandedWidth(): Boolean = currentWidthSizeClass() == WindowWidthSizeClass.Expanded

@Composable
fun isCompactHeight(): Boolean = LocalWindowSizeClass.current?.heightSizeClass == WindowHeightSizeClass.Compact

/**
 * Picks a column count for the current width class. Compact never gets fewer
 * than [compact] columns, so a phone keeps its original two-column grid.
 */
@Composable
fun adaptiveColumns(
    compact: Int,
    medium: Int,
    expanded: Int,
): Int =
    when (currentWidthSizeClass()) {
        WindowWidthSizeClass.Compact -> compact
        WindowWidthSizeClass.Medium -> medium
        else -> expanded
    }
