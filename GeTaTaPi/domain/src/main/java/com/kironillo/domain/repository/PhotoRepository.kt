package com.kironillo.domain.repository

import com.kironillo.domain.model.Answer
import com.kironillo.domain.model.SubmissionHistoryPage
import com.kironillo.domain.model.SubmissionResult

/**
 * Репозиторий фотографий: локальное сохранение, отправка и проверка снимков.
 */
interface PhotoRepository {
    /**
     * Проверяет фотографию на соответствие теме задания.
     *
     * @param topic Тема задания.
     * @param photoPath Локальный путь к фотографии.
     * @return Результат проверки с пояснением.
     */
    suspend fun checkPhoto(
        topic: String,
        photoPath: String,
    ): Answer

    /**
     * Сохраняет фотографию в локальное хранилище вместе с геометкой.
     *
     * @param photoPath Исходный путь к фотографии.
     * @param latitude Широта точки съёмки или `null`.
     * @param longitude Долгота точки съёмки или `null`.
     */
    suspend fun savePhoto(
        photoPath: String,
        latitude: Double?,
        longitude: Double?,
    )

    /**
     * Отправляет фотографию на сервер для проверки.
     *
     * @param taskId Идентификатор задания.
     * @param photoPath Локальный путь к фотографии.
     * @param idempotencyKey Ключ идемпотентности, защищающий от повторной отправки.
     * @param latitude Широта точки съёмки или `null`.
     * @param longitude Долгота точки съёмки или `null`.
     * @return Идентификатор созданной отправки.
     */
    suspend fun submitPhoto(
        taskId: String,
        photoPath: String,
        idempotencyKey: String,
        latitude: Double? = null,
        longitude: Double? = null,
    ): String

    /**
     * Возвращает текущий статус проверки отправленной фотографии.
     *
     * @param submissionId Идентификатор отправки.
     * @return Результат проверки.
     */
    suspend fun getSubmissionStatus(
        submissionId: String,
    ): SubmissionResult

    /**
     * Формирует публичную ссылку на фотографию в облачном хранилище.
     *
     * @param storagePath Путь к фотографии в хранилище.
     * @return Публичный URL фотографии.
     */
    suspend fun getPhotoUrl(storagePath: String): String

    /**
     * Возвращает страницу истории отправленных фотографий.
     *
     * @param limit Максимальное число записей на странице.
     * @param cursor Курсор следующей страницы или `null` для начала списка.
     * @return Страница истории отправок.
     */
    suspend fun getSubmissionHistory(
        limit: Int = 20,
        cursor: String? = null,
    ): SubmissionHistoryPage
}
