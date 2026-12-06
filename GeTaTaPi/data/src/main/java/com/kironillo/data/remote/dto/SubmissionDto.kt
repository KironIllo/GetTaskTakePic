package com.kironillo.data.remote.dto

/**
 * Запрос отправки фотографии на проверку.
 *
 * @property taskId Идентификатор задания.
 * @property storagePath Путь к фотографии в облачном хранилище.
 * @property latitude Широта точки съёмки или `null`.
 * @property longitude Долгота точки съёмки или `null`.
 */
data class CreateSubmissionRequestDto(
    val taskId: String,
    val storagePath: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

/**
 * Ответ сервера после создания отправки.
 *
 * @property id Идентификатор отправки.
 * @property taskId Идентификатор задания.
 * @property status Текущий статус проверки.
 * @property createdAt Дата создания отправки.
 * @property statusUrl URL для опроса статуса проверки.
 */
data class SubmissionResponseDto(
    val id: String,
    val taskId: String,
    val status: String,
    val createdAt: String,
    val statusUrl: String,
)

/**
 * Ответ с постраничной историей отправок.
 *
 * @property data Записи истории на текущей странице.
 * @property page Метаданные пагинации.
 */
data class SubmissionHistoryResponseDto(
    val data: List<SubmissionHistoryItemDto>,
    val page: SubmissionHistoryPageDto,
)

/**
 * Запись истории отправок в ответе сервера.
 *
 * @property id Идентификатор отправки.
 * @property taskId Идентификатор задания.
 * @property storagePath Путь к фотографии в хранилище.
 * @property status Статус проверки.
 * @property passed Результат проверки или `null`, пока проверка не завершена.
 * @property feedback Комментарий проверяющей модели.
 * @property confidence Уверенность модели в результате.
 * @property createdAt Дата создания отправки.
 * @property checkedAt Дата завершения проверки или `null`.
 * @property latitude Широта точки съёмки или `null`.
 * @property longitude Долгота точки съёмки или `null`.
 */
data class SubmissionHistoryItemDto(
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
 * Метаданные страницы истории отправок.
 *
 * @property limit Максимальный размер страницы.
 * @property nextCursor Курсор следующей страницы или `null`.
 */
data class SubmissionHistoryPageDto(
    val limit: Int,
    val nextCursor: String?,
)

/**
 * Полный статус отправленной фотографии.
 *
 * @property id Идентификатор отправки.
 * @property taskId Идентификатор задания.
 * @property storagePath Путь к фотографии в хранилище.
 * @property status Статус проверки.
 * @property passed Результат проверки или `null`, пока проверка не завершена.
 * @property feedback Комментарий проверяющей модели.
 * @property confidence Уверенность модели в результате.
 * @property createdAt Дата создания отправки.
 * @property checkedAt Дата завершения проверки или `null`.
 * @property latitude Широта точки съёмки или `null`.
 * @property longitude Долгота точки съёмки или `null`.
 */
data class SubmissionStatusDto(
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
