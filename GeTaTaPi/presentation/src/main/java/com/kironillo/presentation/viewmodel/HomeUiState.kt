package com.kironillo.presentation.viewmodel

import com.kironillo.domain.model.Task

/**
 * Состояние главного экрана с заданиями.
 */
sealed interface HomeUiState {
    /** Задания загружаются. */
    data object Loading : HomeUiState

    /**
     * Задания успешно загружены.
     *
     * @property tasks Список заданий.
     */
    data class Content(
        val tasks: List<Task>,
    ) : HomeUiState

    /** Список заданий пуст. */
    data object Empty : HomeUiState

    /**
     * Ошибка загрузки заданий.
     *
     * @property message Текст ошибки для пользователя.
     */
    data class Error(
        val message: String,
    ) : HomeUiState
}
