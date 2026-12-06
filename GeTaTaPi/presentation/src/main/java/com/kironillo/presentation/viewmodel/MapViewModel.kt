package com.kironillo.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kironillo.domain.model.SubmissionHistoryItem
import com.kironillo.domain.repository.PhotoRepository
import com.kironillo.domain.usecase.GetSubmissionHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Состояние загрузки фотографий с геометками. */
sealed interface MapUiState {
    /** История загружается. */
    data object Loading : MapUiState

    /** Загрузка истории завершилась ошибкой. */
    data object Error : MapUiState

    /** Отправки с корректной парой координат. */
    data class Ready(
        val photos: List<SubmissionHistoryItem>,
    ) : MapUiState
}

/** Загружает геометки из истории текущего пользователя. */
@HiltViewModel
class MapViewModel
    @Inject
    constructor(
        private val getHistory: GetSubmissionHistoryUseCase,
        private val photoRepository: PhotoRepository,
    ) : ViewModel() {
        private val state = MutableStateFlow<MapUiState>(MapUiState.Loading)
        private var request: Job? = null

        /** Состояние экрана карты. */
        val uiState = state.asStateFlow()

        init {
            loadPhotos()
        }

        /** Повторно загружает историю, включая все страницы. */
        fun loadPhotos() {
            if (request?.isActive == true) return
            request =
                viewModelScope.launch {
                    state.value = MapUiState.Loading
                    try {
                        val photos = linkedMapOf<String, SubmissionHistoryItem>()
                        val seenCursors = mutableSetOf<String>()
                        var cursor: String? = null
                        do {
                            val page = getHistory(limit = 100, cursor = cursor)
                            for (photo in page.items) {
                                val latitude = photo.latitude ?: continue
                                val longitude = photo.longitude ?: continue
                                if (latitude in -90.0..90.0 && longitude in -180.0..180.0) {
                                    photos[photo.id] = photo
                                }
                            }
                            cursor = page.nextCursor
                            check(cursor == null || seenCursors.add(cursor))
                        } while (cursor != null)
                        state.value = MapUiState.Ready(photos.values.toList())
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        state.value = MapUiState.Error
                    }
                }
        }

        /** Возвращает URL выбранного снимка из серверного хранилища. */
        suspend fun getPhotoUrl(storagePath: String): String = photoRepository.getPhotoUrl(storagePath)
    }
