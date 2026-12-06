package com.kironillo.presentation.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.kironillo.presentation.R
import com.kironillo.presentation.ui.theme.GeTaTaPiTheme

/**
 * Заголовок секции экрана.
 *
 * @param text Текст заголовка.
 * @param modifier Модификатор заголовка.
 */
@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Preview(showBackground = true)
@Composable
private fun SectionTitlePreview() {
    GeTaTaPiTheme {
        SectionTitle(text = stringResource(R.string.preview_current_task))
    }
}
