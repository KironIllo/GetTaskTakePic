package com.kironillo.presentation.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Исходная цветовая палитра из дизайн-системы проекта.
 */
object GeTaTaPiPalette {
    /** Светлый оттенок основного синего цвета. */
    val Blue400 = Color(0xFF60A5FA)

    /** Основной синий цвет. */
    val Blue500 = Color(0xFF3B82F6)

    /** Самый светлый нейтральный оттенок. */
    val Neutral50 = Color(0xFFFAFAFA)

    /** Светлый нейтральный оттенок поверхностей. */
    val Neutral100 = Color(0xFFF3F4F6)

    /** Нейтральный цвет границ. */
    val Neutral200 = Color(0xFFE5E7EB)

    /** Средний нейтральный цвет второстепенного текста. */
    val Neutral500 = Color(0xFF4F5A6C)

    /** Тёмный нейтральный цвет текста. */
    val Neutral700 = Color(0xFF374151)

    /** Цвет тёмных поверхностей. */
    val Neutral800 = Color(0xFF1F2937)

    /** Самый тёмный нейтральный цвет фона. */
    val Neutral900 = Color(0xFF171717)

    /** Цвет успешного результата. */
    val Green500 = Color(0xFF22C55E)

    /** Цвет ошибки. */
    val Red500 = Color(0xFFEF4444)

    /** Цвет предупреждения. */
    val Amber500 = Color(0xFFF59E0B)
}

/**
 * Семантические цвета приложения, дополняющие Material Theme.
 *
 * @property primary Основной акцентный цвет.
 * @property onPrimary Цвет контента на основном акценте.
 * @property background Цвет фона экранов.
 * @property surface Цвет поверхностей и карточек.
 * @property onSurface Основной цвет текста на поверхности.
 * @property onSurfaceVariant Второстепенный цвет текста на поверхности.
 * @property outline Цвет границ и разделителей.
 * @property success Цвет успешного результата.
 * @property error Цвет ошибки.
 * @property warning Цвет предупреждения.
 */
data class GeTaTaPiColors(
    val primary: Color,
    val onPrimary: Color,
    val background: Color,
    val surface: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val success: Color,
    val error: Color,
    val warning: Color,
)

/** Семантические цвета светлой темы. */
val LightGeTaTaPiColors =
    GeTaTaPiColors(
        primary = GeTaTaPiPalette.Blue500,
        onPrimary = GeTaTaPiPalette.Neutral50,
        background = GeTaTaPiPalette.Neutral50,
        surface = GeTaTaPiPalette.Neutral100,
        onSurface = GeTaTaPiPalette.Neutral700,
        onSurfaceVariant = GeTaTaPiPalette.Neutral500,
        outline = GeTaTaPiPalette.Neutral200,
        success = GeTaTaPiPalette.Green500,
        error = GeTaTaPiPalette.Red500,
        warning = GeTaTaPiPalette.Amber500,
    )

/** Семантические цвета тёмной темы. */
val DarkGeTaTaPiColors =
    GeTaTaPiColors(
        primary = GeTaTaPiPalette.Blue400,
        onPrimary = GeTaTaPiPalette.Neutral900,
        background = GeTaTaPiPalette.Neutral900,
        surface = GeTaTaPiPalette.Neutral800,
        onSurface = GeTaTaPiPalette.Neutral50,
        onSurfaceVariant = GeTaTaPiPalette.Neutral200,
        outline = GeTaTaPiPalette.Neutral700,
        success = GeTaTaPiPalette.Green500,
        error = GeTaTaPiPalette.Red500,
        warning = GeTaTaPiPalette.Amber500,
    )
