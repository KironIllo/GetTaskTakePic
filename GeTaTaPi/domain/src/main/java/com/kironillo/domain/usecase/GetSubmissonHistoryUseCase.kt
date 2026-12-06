package com.kironillo.domain.usecase

import com.kironillo.domain.model.SubmissionHistoryPage
import com.kironillo.domain.repository.PhotoRepository
import javax.inject.Inject

/**
 * Сценарий загрузки истории отправленных фотографий.
 *
 * @property photoRepository Репозиторий фотографий.
 */
class GetSubmissionHistoryUseCase @Inject constructor(
    private val photoRepository: PhotoRepository,
) {
    /**
     * Возвращает страницу истории отправок.
     *
     * @param limit Максимальное число записей на странице.
     * @param cursor Курсор следующей страницы или `null` для начала списка.
     * @return Страница истории с курсором продолжения.
     */
    suspend operator fun invoke(
        limit: Int = 20,
        cursor: String? = null,
    ): SubmissionHistoryPage {
        return photoRepository.getSubmissionHistory(limit, cursor)
    }
}
