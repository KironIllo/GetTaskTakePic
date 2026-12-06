package com.kironillo.presentation.viewmodel

import com.kironillo.domain.model.SubmissionResult

/**
 * Состояние экрана проверки фотографии.
 */
sealed interface ReviewUiState {
    /** Экран готов к отправке фотографии. */
    data object Idle : ReviewUiState

    /** Фотография отправляется на сервер. */
    data object Loading : ReviewUiState

    /**
     * Отправка создана и ожидает результата проверки.
     *
     * @property submissionId Идентификатор отправки.
     */
    data class Processing(
        val submissionId: String,
    ) : ReviewUiState

    /**
     * Проверка завершена.
     *
     * @property result Результат проверки фотографии.
     * @property currentStreak Текущая серия выполнений или `null`.
     */
    data class Success(
        val result: SubmissionResult,
        val currentStreak: Int? = null,
    ) : ReviewUiState

    /**
     * Ошибка отправки или проверки фотографии.
     *
     * @property message Текст ошибки для пользователя.
     */
    data class Error(
        val message: String,
    ) : ReviewUiState
}
