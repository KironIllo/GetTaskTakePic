package com.kironillo.domain.usecase.photo

import com.kironillo.domain.model.SubmissionResult
import com.kironillo.domain.repository.PhotoRepository

/**
 * Сценарий получения статуса проверки отправленной фотографии.
 *
 * @property photoRepository Репозиторий фотографий.
 */
class GetSubmissionStatusUseCase(
    private val photoRepository: PhotoRepository,
) {
    /**
     * Запрашивает текущий статус отправки.
     *
     * @param submissionId Идентификатор отправки.
     * @return Результат проверки фотографии.
     */
    suspend operator fun invoke(
        submissionId: String,
    ): SubmissionResult {
        return photoRepository.getSubmissionStatus(submissionId)
    }
}
