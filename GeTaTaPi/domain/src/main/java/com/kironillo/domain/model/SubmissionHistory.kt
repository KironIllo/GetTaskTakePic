package com.kironillo.domain.model

/**
 * Одна запись истории отправленных фотографий.
 *
 * @property id Идентификатор отправки.
 * @property taskId Идентификатор задания, к которому относится фотография.
 * @property storagePath Путь к фотографии в облачном хранилище.
 * @property status Текущий статус обработки отправки.
 * @property passed Результат проверки или `null`, пока проверка не завершена.
 * @property feedback Комментарий проверяющей модели.
 * @property confidence Уверенность модели в результате проверки.
 * @property createdAt Дата создания отправки в ISO-формате.
 * @property checkedAt Дата завершения проверки в ISO-формате или `null`.
 * @property latitude Широта точки съёмки или `null`, если геометка отключена.
 * @property longitude Долгота точки съёмки или `null`, если геометка отключена.
 */
data class SubmissionHistoryItem(
    val id: String,
    val taskId: String,
    val storagePath: String,
    val status: String,
    val passed: Boolean?,
    val feedback: String?,
    val confidence: Double?,
    val createdAt: String,
    val checkedAt: String?,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

/**
 * Страница истории отправок с курсором для загрузки следующей части.
 *
 * @property items Отправки на текущей странице.
 * @property nextCursor Курсор следующей страницы или `null`, если данных больше нет.
 */
data class SubmissionHistoryPage(
    val items: List<SubmissionHistoryItem>,
    val nextCursor: String?,
)
