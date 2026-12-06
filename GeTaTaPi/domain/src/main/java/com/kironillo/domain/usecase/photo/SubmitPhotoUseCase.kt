package com.kironillo.domain.usecase.photo

import com.kironillo.domain.repository.PhotoRepository

/**
 * Сценарий отправки фотографии на сервер для проверки.
 *
 * @property photoRepository Репозиторий фотографий.
 */
class SubmitPhotoUseCase(
    private val photoRepository: PhotoRepository,
) {
    /**
     * Отправляет фотографию и возвращает идентификатор отправки.
     *
     * @param taskId Идентификатор задания.
     * @param photoPath Локальный путь к фотографии.
     * @param idempotencyKey Ключ идемпотентности для защиты от повторной отправки.
     * @param latitude Широта точки съёмки или `null`.
     * @param longitude Долгота точки съёмки или `null`.
     * @return Идентификатор созданной отправки.
     */
    suspend operator fun invoke(
        taskId: String,
        photoPath: String,
        idempotencyKey: String,
        latitude: Double? = null,
        longitude: Double? = null,
    ): String {
        return photoRepository.submitPhoto(
            taskId = taskId,
            photoPath = photoPath,
            idempotencyKey = idempotencyKey,
            latitude = latitude,
            longitude = longitude,
        )
    }
}
