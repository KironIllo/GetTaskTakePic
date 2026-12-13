package com.kironillo.presentation.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.random.Random

private data class ConfettiParticle(
    val x: Float,
    val drift: Float,
    val delay: Float,
    val size: Float,
    val rotation: Float,
    val color: Color,
)

/**
 * Лёгкая анимация конфетти на Canvas, показываемая после успешного задания.
 *
 * Не требует сторонней библиотеки анимаций и использует цвета текущей темы.
 *
 * @param modifier Модификатор области отрисовки.
 */
@Composable
fun CelebrationOverlay(modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    val particles =
        remember(colorScheme.primary, colorScheme.secondary, colorScheme.tertiary, colorScheme.error) {
            val palette =
                listOf(
                    colorScheme.primary,
                    colorScheme.secondary,
                    colorScheme.tertiary,
                    colorScheme.error,
                )
            val random = Random(seed = 42)
            List(34) { index ->
                ConfettiParticle(
                    x = random.nextFloat(),
                    drift = (random.nextFloat() - 0.5f) * 0.22f,
                    delay = random.nextFloat() * 0.55f,
                    size = 9f + random.nextFloat() * 11f,
                    rotation = random.nextFloat() * 360f,
                    color = palette[index % palette.size],
                )
            }
        }

    val animation = remember { Animatable(0f) }
    LaunchedEffect(animation) {
        animation.animateTo(1f, tween(durationMillis = 2400, easing = LinearEasing))
    }

    Canvas(modifier) {
        val progress = animation.value
        if (progress >= 1f) return@Canvas
        particles.forEach { particle ->
            if (progress < particle.delay) return@forEach

            val localProgress =
                ((progress - particle.delay) / (1f - particle.delay)).coerceIn(0f, 1f)
            val x = (particle.x + particle.drift * localProgress) * size.width
            val y = localProgress * size.height
            val alpha = (1f - ((localProgress - 0.75f) / 0.25f).coerceIn(0f, 1f)).coerceIn(0f, 1f)

            rotate(
                degrees = particle.rotation + localProgress * 540f,
                pivot = Offset(x, y),
            ) {
                drawRoundRect(
                    color = particle.color.copy(alpha = alpha),
                    topLeft = Offset(x, y),
                    size = Size(particle.size, particle.size * 0.55f),
                    cornerRadius = CornerRadius(2f, 2f),
                )
            }
        }
    }
}
