package com.kironillo.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kironillo.presentation.R
import com.kironillo.presentation.ui.theme.GeTaTaPiTheme

/**
 * Единый вид сетевой ошибки: понятный текст и кнопка «Повторить».
 *
 * @param message Сообщение об ошибке для пользователя.
 * @param onRetry Обработчик повторной попытки.
 * @param modifier Модификатор контейнера.
 * @param retryLabel Необязательная подпись кнопки повтора.
 */
@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    retryLabel: String? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        SecondaryButton(
            text = retryLabel ?: stringResource(R.string.action_retry),
            onClick = onRetry,
        )
    }
}

/**
 * Компактная ошибка внутри экрана: текст и опциональная кнопка «Повторить».
 *
 * @param message Сообщение об ошибке.
 * @param modifier Модификатор контейнера.
 * @param onRetry Обработчик повтора или `null`, если повтор недоступен.
 * @param retryLabel Необязательная подпись кнопки повтора.
 */
@Composable
fun InlineError(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    retryLabel: String? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
        )
        if (onRetry != null) {
            TextButton(
                onClick = onRetry,
                modifier = Modifier.heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
            ) {
                Text(retryLabel ?: stringResource(R.string.action_retry))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorStatePreview() {
    GeTaTaPiTheme {
        ErrorState(
            message = stringResource(R.string.preview_error_message),
            onRetry = {},
        )
    }
}
