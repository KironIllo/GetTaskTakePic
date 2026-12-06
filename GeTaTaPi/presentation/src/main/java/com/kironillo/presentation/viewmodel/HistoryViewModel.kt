package com.kironillo.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kironillo.domain.model.UserStatistics
import com.kironillo.domain.repository.PhotoRepository
import com.kironillo.domain.result.DomainResult
import com.kironillo.domain.usecase.GetSubmissionHistoryUseCase
import com.kironillo.domain.usecase.statistics.GetUserStatisticsUseCase
import com.kironillo.presentation.util.toUserMessage
import com.kironillo.presentation.viewmodel.HistoryUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel экрана истории отправленных фотографий.
 *
 * @property getSubmissionHistory Сценарий загрузки истории.
 * @property getUserStatistics Сценарий загрузки статистики.
 * @property photoRepository Репозиторий фотографий для получения URL снимков.
 */
@HiltViewModel
class HistoryViewModel
    @Inject
    constructor(
        private val getSubmissionHistory: GetSubmissionHistoryUseCase,
        private val getUserStatistics: GetUserStatisticsUseCase,
        private val photoRepository: PhotoRepository,
    ) : ViewModel() {
        private val _uiState =
            MutableStateFlow<HistoryUiState>(HistoryUiState.Loading)

        /** Наблюдаемое состояние истории отправок. */
        val uiState = _uiState.asStateFlow()

        private val _statistics = MutableStateFlow<UserStatistics?>(null)

        /** Статистика пользователя или `null`, пока она не загружена. */
        val statistics = _statistics.asStateFlow()

        private val _statisticsError = MutableStateFlow<String?>(null)

        /** Ошибка загрузки статистики или `null`. */
        val statisticsError = _statisticsError.asStateFlow()

        private var nextCursor: String? = null
        private var isRequestInProgress = false

        companion object {
            private const val PAGE_SIZE = 20
        }

        init {
            loadHistory()
            loadStatistics()
        }

        /**
         * Загружает статистику пользователя.
         */
        fun loadStatistics() {
            viewModelScope.launch {
                _statisticsError.value = null
                when (val result = getUserStatistics()) {
                    is DomainResult.Success -> _statistics.value = result.data
                    is DomainResult.Error ->
                        _statisticsError.value = result.error.toUserMessage()
                }
            }
        }

        /**
         * Загружает первую страницу истории отправок.
         */
        fun loadHistory() {
            if (isRequestInProgress) return

            viewModelScope.launch {
                isRequestInProgress = true
                _uiState.value = HistoryUiState.Loading
                nextCursor = null

                try {
                    val page =
                        photoRepository.getSubmissionHistory(
                            limit = PAGE_SIZE,
                            cursor = null,
                        )

                    nextCursor = page.nextCursor

                    _uiState.value =
                        HistoryUiState.Success(
                            items = page.items,
                            hasMore = nextCursor != null,
                        )
                } catch (e: Exception) {
                    _uiState.value =
                        HistoryUiState.Error(
                            e.toUserMessage("Не удалось загрузить историю"),
                        )
                } finally {
                    isRequestInProgress = false
                }
            }
        }

        /**
         * Догружает следующую страницу истории, если она есть.
         */
        fun loadNextPage() {
            val current =
                _uiState.value as? HistoryUiState.Success
                    ?: return

            if (isRequestInProgress || !current.hasMore) return

            val cursor = nextCursor ?: return

            viewModelScope.launch {
                isRequestInProgress = true

                _uiState.value =
                    current.copy(
                        isLoadingMore = true,
                        loadMoreError = null,
                    )

                try {
                    val page =
                        photoRepository.getSubmissionHistory(
                            limit = PAGE_SIZE,
                            cursor = cursor,
                        )

                    val latest =
                        _uiState.value as? HistoryUiState.Success
                            ?: return@launch

                    val existingIds = latest.items.map { it.id }.toSet()

                    val newItems =
                        page.items.filter {
                            it.id !in existingIds
                        }

                    nextCursor = page.nextCursor

                    _uiState.value =
                        latest.copy(
                            items = latest.items + newItems,
                            hasMore = nextCursor != null,
                            isLoadingMore = false,
                            loadMoreError = null,
                        )
                } catch (e: Exception) {
                    val latest = _uiState.value as? HistoryUiState.Success

                    if (latest != null) {
                        _uiState.value =
                            latest.copy(
                                isLoadingMore = false,
                                loadMoreError =
                                    e.toUserMessage("Не удалось загрузить следующие записи"),
                            )
                    }
                } finally {
                    isRequestInProgress = false
                }
            }
        }

        /**
         * Возвращает публичную ссылку на фотографию из истории.
         *
         * @param storagePath Путь к фотографии в хранилище.
         * @return URL фотографии.
         */
        suspend fun getPhotoUrl(storagePath: String): String = photoRepository.getPhotoUrl(storagePath)
    }
