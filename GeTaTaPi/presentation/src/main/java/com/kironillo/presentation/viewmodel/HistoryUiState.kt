package com.kironillo.presentation.viewmodel

import com.kironillo.domain.model.SubmissionHistoryItem

/**
 * Состояние экрана истории отправлений.
 */
sealed interface HistoryUiState {
    /** Первая страница истории загружается. */
    data object Loading : HistoryUiState

    /**
     * История загружена.
     *
     * @property items Записи текущей загруженной части истории.
     * @property hasMore Признак наличия следующей страницы.
     * @property isLoadingMore Признак загрузки дополнительных записей.
     * @property loadMoreError Ошибка загрузки следующей страницы или `null`.
     */
    data class Success(
        val items: List<SubmissionHistoryItem>,
        val hasMore: Boolean,
        val isLoadingMore: Boolean = false,
        val loadMoreError: String? = null,
    ) : HistoryUiState

    /**
     * Ошибка загрузки истории.
     *
     * @property message Текст ошибки для пользователя.
     */
    data class Error(
        val message: String,
    ) : HistoryUiState
}
