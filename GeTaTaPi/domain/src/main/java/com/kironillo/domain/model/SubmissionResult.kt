package com.kironillo.domain.model

/**
 * Состояние отправленной фотографии после проверки.
 *
 * @property id Идентификатор отправки.
 * @property status Статус обработки на сервере.
 * @property passed Результат проверки или `null`, пока проверка не завершена.
 * @property feedback Комментарий проверяющей модели.
 * @property confidence Уверенность модели в результате проверки.
 * @property checkedAt Дата завершения проверки в ISO-формате или `null`.
 * @property latitude Широта точки съёмки или `null`, если геометка отключена.
 * @property longitude Долгота точки съёмки или `null`, если геометка отключена.
 */
data class SubmissionResult(
    val id: String,
    val status: String,
    val passed: Boolean?,
    val feedback: String?,
    val confidence: Double?,
    val checkedAt: String?,
    val latitude: Double? = null,
    val longitude: Double? = null,
)
