package com.kironillo.domain.usecase.photo

import com.kironillo.domain.repository.PhotoRepository
import com.kironillo.domain.result.DomainError
import com.kironillo.domain.result.DomainException
import com.kironillo.domain.result.DomainResult

/**
 * Сценарий локального сохранения фотографии с геометкой.
 *
 * @property photoRepository Репозиторий фотографий.
 */
class SavePhotoUseCase(
    private val photoRepository: PhotoRepository
) {
    /**
     * Сохраняет фотографию и преобразует исключения в доменный результат.
     *
     * @param photoPath Локальный путь к фотографии.
     * @param latitude Широта точки съёмки или `null`.
     * @param longtitude Долгота точки съёмки или `null`.
     * @return Успешный результат или типизированная доменная ошибка.
     */
    suspend operator fun invoke(
        photoPath: String,
        latitude: Double?,
        longtitude: Double?,
    ): DomainResult<Unit> {
        return try {
            photoRepository.savePhoto(photoPath, latitude, longtitude)
            DomainResult.Success(Unit)
        } catch (exception: DomainException) {
            DomainResult.Error(exception.domainError)
        } catch (_: Exception) {
            DomainResult.Error(DomainError.Unknown)
        }
    }
}
