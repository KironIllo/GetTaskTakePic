package com.kironillo.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kironillo.domain.result.DomainResult
import com.kironillo.domain.usecase.photo.GetCurrentLocationUseCase
import com.kironillo.domain.usecase.photo.GetSubmissionStatusUseCase
import com.kironillo.domain.usecase.photo.SubmitPhotoUseCase
import com.kironillo.domain.usecase.statistics.GetUserStatisticsUseCase
import com.kironillo.presentation.util.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

/**
 * ViewModel экрана проверки фотографии.
 *
 * @property submitPhotoUseCase Сценарий отправки фотографии.
 * @property getSubmissionStatusUseCase Сценарий опроса статуса проверки.
 * @property getCurrentLocationUseCase Сценарий получения геометки.
 * @property getUserStatisticsUseCase Сценарий загрузки статистики после успеха.
 */
@HiltViewModel
class ReviewViewModel
    @Inject
    constructor(
        private val submitPhotoUseCase: SubmitPhotoUseCase,
        private val getSubmissionStatusUseCase: GetSubmissionStatusUseCase,
        private val getCurrentLocationUseCase: GetCurrentLocationUseCase,
        private val getUserStatisticsUseCase: GetUserStatisticsUseCase,
    ) : ViewModel() {
        private var pendingIdempotencyKey: String? = null
        private var pendingRequestIdentity: String? = null
        private val _uiState =
            MutableStateFlow<ReviewUiState>(ReviewUiState.Idle)

        /** Наблюдаемое состояние проверки фотографии. */
        val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

        private var pollingJob: Job? = null

        /**
         * Отправляет фотографию и запускает опрос результата проверки.
         *
         * Повторный вызов для той же пары задания и фото использует прежний
         * ключ идемпотентности.
         *
         * @param taskId Идентификатор задания.
         * @param photoPath Локальный путь к фотографии.
         */
        fun submitPhoto(
            taskId: String,
            photoPath: String,
        ) {
            if (_uiState.value !is ReviewUiState.Idle &&
                _uiState.value !is ReviewUiState.Error
            ) {
                return
            }

            val requestIdentity = "$taskId|$photoPath"

            if (pendingRequestIdentity != requestIdentity) {
                pendingRequestIdentity = requestIdentity
                pendingIdempotencyKey = UUID.randomUUID().toString()
            }

            val idempotencyKey =
                pendingIdempotencyKey
                    ?: UUID.randomUUID().toString().also {
                        pendingIdempotencyKey = it
                    }

            viewModelScope.launch {
                _uiState.value = ReviewUiState.Loading
                val geoPoint = runCatching { getCurrentLocationUseCase() }.getOrNull()
                try {
                    val submissionId =
                        submitPhotoUseCase(
                            taskId = taskId,
                            photoPath = photoPath,
                            idempotencyKey = idempotencyKey,
                            latitude = geoPoint?.latitude,
                            longitude = geoPoint?.longitude,
                        )
                    pollSubmissionStatus(submissionId)
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    _uiState.value =
                        ReviewUiState.Error(
                            exception.toUserMessage("Не удалось отправить фотографию"),
                        )
                }
            }
        }

        private fun pollSubmissionStatus(submissionId: String) {
            pollingJob?.cancel()

            pollingJob =
                viewModelScope.launch {
                    try {
                        while (true) {
                            val result = getSubmissionStatusUseCase(submissionId)

                            when (result.status.lowercase()) {
                                "completed" -> {
                                    val success = ReviewUiState.Success(result)
                                    _uiState.value = success
                                    if (result.passed == true) {
                                        when (val statistics = getUserStatisticsUseCase()) {
                                            is DomainResult.Success ->
                                                _uiState.value =
                                                    success.copy(
                                                        currentStreak = statistics.data.currentStreak,
                                                    )
                                            is DomainResult.Error -> Unit
                                        }
                                    }
                                    break
                                }

                                "failed" -> {
                                    pendingIdempotencyKey = null

                                    _uiState.value =
                                        ReviewUiState.Error(
                                            result.feedback ?: "Не удалось проверить фотографию",
                                        )
                                    break
                                }

                                else -> {
                                    _uiState.value =
                                        ReviewUiState.Processing(submissionId)
                                    delay(POLLING_INTERVAL)
                                }
                            }
                        }
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (exception: Exception) {
                        _uiState.value =
                            ReviewUiState.Error(
                                exception.toUserMessage("Не удалось получить результат проверки"),
                            )
                    }
                }
        }

        private companion object {
            const val POLLING_INTERVAL = 3_000L
        }
    }
