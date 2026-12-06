package com.kironillo.presentation.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.kironillo.presentation.R
import com.kironillo.presentation.ui.theme.GeTaTaPiDimens
import com.kironillo.presentation.ui.theme.GeTaTaPiTheme

/**
 * Основная кнопка действия с заливкой акцентным цветом.
 *
 * @param text Подпись кнопки.
 * @param onClick Обработчик нажатия.
 * @param modifier Модификатор кнопки.
 * @param enabled Доступность кнопки для нажатия.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(GeTaTaPiDimens.md),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Preview(showBackground = true)
@Composable
private fun PrimaryButtonPreview() {
    GeTaTaPiTheme {
        PrimaryButton(text = stringResource(R.string.preview_get_task), onClick = {}, modifier = Modifier.fillMaxWidth())
    }
}
