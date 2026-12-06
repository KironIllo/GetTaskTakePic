package com.kironillo.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kironillo.domain.model.Task
import com.kironillo.domain.model.TaskDifficulty
import com.kironillo.domain.model.Topic
import com.kironillo.domain.model.UserStatistics
import com.kironillo.domain.result.DomainResult
import com.kironillo.domain.usecase.auth.LogoutUseCase
import com.kironillo.domain.usecase.statistics.GetUserStatisticsUseCase
import com.kironillo.domain.usecase.task.CreateTaskUseCase
import com.kironillo.domain.usecase.task.GetTasksUseCase
import com.kironillo.domain.usecase.task.GetTopicsUseCase
import com.kironillo.presentation.util.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel главного экрана: задания, темы, статистика и выход из аккаунта.
 *
 * @property getTasksUseCase Сценарий загрузки заданий.
 * @property createTaskUseCase Сценарий создания задания.
 * @property getTopicsUseCase Сценарий загрузки тем.
 * @property getUserStatisticsUseCase Сценарий загрузки статистики.
 * @property logoutUseCase Сценарий выхода из аккаунта.
 */
@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val getTasksUseCase: GetTasksUseCase,
        private val createTaskUseCase: CreateTaskUseCase,
        private val getTopicsUseCase: GetTopicsUseCase,
        private val getUserStatisticsUseCase: GetUserStatisticsUseCase,
        private val logoutUseCase: LogoutUseCase,
    ) : ViewModel() {
        private var lastLoadAttemptAt = 0L
        private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)

        /** Наблюдаемое состояние списка заданий. */
        val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
        private val _topics = MutableStateFlow<List<Topic>>(emptyList())

        /** Доступные темы заданий. */
        val topics: StateFlow<List<Topic>> = _topics.asStateFlow()
        private val _selectedTopicId = MutableStateFlow<String?>(null)

        /** Идентификатор выбранной темы или `null`. */
        val selectedTopicId: StateFlow<String?> = _selectedTopicId.asStateFlow()
        private val _topicsError = MutableStateFlow<String?>(null)

        /** Ошибка загрузки тем или `null`. */
        val topicsError: StateFlow<String?> = _topicsError.asStateFlow()
        private val _selectedDifficulty = MutableStateFlow(TaskDifficulty.EASY)

        /** Выбранная сложность нового задания. */
        val selectedDifficulty: StateFlow<TaskDifficulty> = _selectedDifficulty.asStateFlow()
        private val _isCreatingTask = MutableStateFlow(false)

        /** Признак создания задания. */
        val isCreatingTask: StateFlow<Boolean> = _isCreatingTask.asStateFlow()
        private val _createTaskError = MutableStateFlow<String?>(null)

        /** Ошибка создания задания или `null`. */
        val createTaskError: StateFlow<String?> = _createTaskError.asStateFlow()
        private val _logoutError = MutableStateFlow<String?>(null)

        /** Ошибка выхода из аккаунта или `null`. */
        val logoutError: StateFlow<String?> = _logoutError.asStateFlow()
        private val _isLoggingOut = MutableStateFlow(false)

        /** Признак выполнения выхода из аккаунта. */
        val isLoggingOut: StateFlow<Boolean> = _isLoggingOut.asStateFlow()
        private val _statistics = MutableStateFlow<UserStatistics?>(null)

        /** Статистика пользователя или `null`, пока она не загружена. */
        val statistics: StateFlow<UserStatistics?> = _statistics.asStateFlow()

        init {
            loadTopics()
            loadTasks()
            loadStatistics()
        }

        /**
         * Загружает список доступных тем.
         */
        fun loadTopics() =
            viewModelScope.launch {
                _topicsError.value = null
                when (val result = getTopicsUseCase()) {
                    is DomainResult.Success -> {
                        _topics.value = result.data
                        if (_selectedTopicId.value == null) _selectedTopicId.value = result.data.firstOrNull()?.id
                    }
                    is DomainResult.Error -> _topicsError.value = result.error.toUserMessage()
                }
            }

        /**
         * Выбирает тему для нового задания.
         *
         * @param id Идентификатор темы.
         */
        fun selectTopic(id: String) {
            _selectedTopicId.value = id
            _createTaskError.value = null
        }

        /**
         * Выбирает сложность нового задания.
         *
         * @param value Новый уровень сложности.
         */
        fun selectDifficulty(value: TaskDifficulty) {
            _selectedDifficulty.value = value
        }

        /**
         * Создаёт задание по выбранной теме и сложности.
         *
         * @param onCreated Колбэк с созданным заданием.
         */
        fun createTask(onCreated: (Task) -> Unit) {
            val topicId =
                _selectedTopicId.value ?: run {
                    _createTaskError.value = "Выберите тему"
                    return
                }
            if (_isCreatingTask.value) return
            viewModelScope.launch {
                _isCreatingTask.value = true
                _createTaskError.value = null
                when (val result = createTaskUseCase(topicId, _selectedDifficulty.value)) {
                    is DomainResult.Success -> {
                        _isCreatingTask.value = false
                        onCreated(result.data)
                        loadTasks()
                    }
                    is DomainResult.Error -> {
                        _createTaskError.value = result.error.toUserMessage()
                        _isCreatingTask.value = false
                    }
                }
            }
        }

        /**
         * Загружает задания с индикатором загрузки.
         */
        fun loadTasks() = loadTasks(showLoading = true)

        /**
         * Загружает статистику пользователя.
         */
        fun loadStatistics() {
            viewModelScope.launch {
                when (val result = getUserStatisticsUseCase()) {
                    is DomainResult.Success -> _statistics.value = result.data
                    is DomainResult.Error -> Unit
                }
            }
        }

        /**
         * Обновляет задания и статистику с ограничением частоты запросов.
         */
        fun refreshTasks() {
            loadStatistics()
            val now = System.currentTimeMillis()
            if (now - lastLoadAttemptAt < REFRESH_INTERVAL_MS) return
            loadTasks(showLoading = _uiState.value !is HomeUiState.Content && _uiState.value != HomeUiState.Empty)
        }

        private fun loadTasks(showLoading: Boolean) {
            lastLoadAttemptAt = System.currentTimeMillis()
            viewModelScope.launch {
                if (showLoading) _uiState.value = HomeUiState.Loading
                when (val result = getTasksUseCase()) {
                    is DomainResult.Success ->
                        _uiState.value =
                            if (result.data.isEmpty()) HomeUiState.Empty else HomeUiState.Content(result.data)
                    is DomainResult.Error ->
                        if (showLoading ||
                            (_uiState.value !is HomeUiState.Content && _uiState.value != HomeUiState.Empty)
                        ) {
                            _uiState.value = HomeUiState.Error(result.error.toUserMessage())
                        }
                }
            }
        }

        /**
         * Выполняет выход из аккаунта.
         *
         * @param onSuccess Колбэк, вызываемый после успешного выхода.
         */
        fun logout(onSuccess: () -> Unit) {
            if (_isLoggingOut.value) return
            viewModelScope.launch {
                _isLoggingOut.value = true
                _logoutError.value = null
                try {
                    logoutUseCase()
                    onSuccess()
                } catch (
                    e: Exception,
                ) {
                    _logoutError.value = e.message ?: "Не удалось выйти из аккаунта"
                } finally {
                    _isLoggingOut.value = false
                }
            }
        }

        private companion object {
            const val REFRESH_INTERVAL_MS = 30_000L
        }
    }
