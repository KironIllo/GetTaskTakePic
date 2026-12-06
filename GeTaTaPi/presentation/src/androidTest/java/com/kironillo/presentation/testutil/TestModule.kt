package com.kironillo.presentation.testutil

import com.kironillo.domain.hardware.GeoPoint
import com.kironillo.domain.hardware.LocationProvider
import com.kironillo.domain.model.Answer
import com.kironillo.domain.model.AuthRegistrationResult
import com.kironillo.domain.model.CompletedTask
import com.kironillo.domain.model.PermissionStatus
import com.kironillo.domain.model.PermissionType
import com.kironillo.domain.model.SubmissionHistoryItem
import com.kironillo.domain.model.SubmissionHistoryPage
import com.kironillo.domain.model.SubmissionResult
import com.kironillo.domain.model.Task
import com.kironillo.domain.model.TaskDifficulty
import com.kironillo.domain.model.Topic
import com.kironillo.domain.model.UserStatistics
import com.kironillo.domain.repository.AuthRepository
import com.kironillo.domain.repository.HardwarePermissionRepository
import com.kironillo.domain.repository.PhotoRepository
import com.kironillo.domain.repository.SettingsRepository
import com.kironillo.domain.repository.TaskRepository
import com.kironillo.domain.repository.UserStatisticsRepository
import com.kironillo.domain.usecase.GetSubmissionHistoryUseCase
import com.kironillo.domain.usecase.auth.LoginUseCase
import com.kironillo.domain.usecase.auth.LogoutUseCase
import com.kironillo.domain.usecase.auth.RegisterUseCase
import com.kironillo.domain.usecase.photo.GetCurrentLocationUseCase
import com.kironillo.domain.usecase.photo.GetSubmissionStatusUseCase
import com.kironillo.domain.usecase.photo.SubmitPhotoUseCase
import com.kironillo.domain.usecase.statistics.GetUserStatisticsUseCase
import com.kironillo.domain.usecase.task.CreateTaskUseCase
import com.kironillo.domain.usecase.task.GetTasksUseCase
import com.kironillo.domain.usecase.task.GetTopicsUseCase
import com.kironillo.presentation.history.HistoryViewModel
import com.kironillo.presentation.viewmodel.AuthViewModel
import com.kironillo.presentation.viewmodel.HomeViewModel
import com.kironillo.presentation.viewmodel.MapViewModel
import com.kironillo.presentation.viewmodel.PermissionsViewModel
import com.kironillo.presentation.viewmodel.ProfileViewModel
import com.kironillo.presentation.viewmodel.ReviewViewModel
import com.kironillo.presentation.viewmodel.SettingsViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Тестовый DI-модуль: собирает ViewModel-и экранов на подставных репозиториях.
 *
 * Позволяет проверять Compose-экраны без сети, базы данных и Hilt-компонента.
 * Состояние фейков настраивается прямо в тесте до создания ViewModel.
 */
internal class TestModule(
    val authRepository: FakeAuthRepository = FakeAuthRepository(),
    val taskRepository: FakeTaskRepository = FakeTaskRepository(),
    val photoRepository: FakePhotoRepository = FakePhotoRepository(),
    val statisticsRepository: FakeUserStatisticsRepository = FakeUserStatisticsRepository(),
    val settingsRepository: FakeSettingsRepository = FakeSettingsRepository(),
    val permissionRepository: FakeHardwarePermissionRepository = FakeHardwarePermissionRepository(),
    val locationProvider: FakeLocationProvider = FakeLocationProvider(),
) {
    /** ViewModel экрана входа и регистрации. */
    fun authViewModel(): AuthViewModel =
        AuthViewModel(
            loginUseCase = LoginUseCase(authRepository),
            registerUseCase = RegisterUseCase(authRepository),
            logoutUseCase = LogoutUseCase(authRepository),
            authRepository = authRepository,
        )

    /** ViewModel главного экрана. */
    fun homeViewModel(): HomeViewModel =
        HomeViewModel(
            getTasksUseCase = GetTasksUseCase(taskRepository),
            createTaskUseCase = CreateTaskUseCase(taskRepository),
            getTopicsUseCase = GetTopicsUseCase(taskRepository),
            getUserStatisticsUseCase = GetUserStatisticsUseCase(statisticsRepository),
            logoutUseCase = LogoutUseCase(authRepository),
        )

    /** ViewModel истории отправок. */
    fun historyViewModel(): HistoryViewModel =
        HistoryViewModel(
            getSubmissionHistory = GetSubmissionHistoryUseCase(photoRepository),
            getUserStatistics = GetUserStatisticsUseCase(statisticsRepository),
            photoRepository = photoRepository,
        )

    /** ViewModel карты. */
    fun mapViewModel(): MapViewModel =
        MapViewModel(
            getHistory = GetSubmissionHistoryUseCase(photoRepository),
            photoRepository = photoRepository,
        )

    /** ViewModel проверки фотографии. */
    fun reviewViewModel(): ReviewViewModel =
        ReviewViewModel(
            submitPhotoUseCase = SubmitPhotoUseCase(photoRepository),
            getSubmissionStatusUseCase = GetSubmissionStatusUseCase(photoRepository),
            getCurrentLocationUseCase = GetCurrentLocationUseCase(locationProvider, settingsRepository),
            getUserStatisticsUseCase = GetUserStatisticsUseCase(statisticsRepository),
        )

    /** ViewModel настроек. */
    fun settingsViewModel(): SettingsViewModel =
        SettingsViewModel(
            settingsRepository = settingsRepository,
            permissionRepository = permissionRepository,
            locationProvider = locationProvider,
        )

    /** ViewModel экрана разрешений. */
    fun permissionsViewModel(): PermissionsViewModel = PermissionsViewModel(repository = permissionRepository)

    /** ViewModel профиля. */
    fun profileViewModel(): ProfileViewModel =
        ProfileViewModel(
            logoutUseCase = LogoutUseCase(authRepository),
            authRepository = authRepository,
        )
}

/** Подставной репозиторий аутентификации с раздельными ошибками операций. */
internal class FakeAuthRepository(
    var restoreResult: String? = null,
    var userId: String? = "user-1",
    var loginResult: String = "user-1",
    var registerResult: AuthRegistrationResult = AuthRegistrationResult.Authenticated("user-1"),
    var restoreError: Exception? = null,
    var loginError: Exception? = null,
    var registerError: Exception? = null,
    var logoutError: Exception? = null,
) : AuthRepository {
    /** Число вызовов выхода из аккаунта. */
    var logoutCalls: Int = 0

    override suspend fun register(
        email: String,
        password: String,
    ): AuthRegistrationResult {
        registerError?.let { throw it }
        return registerResult
    }

    override suspend fun login(
        email: String,
        password: String,
    ): String {
        loginError?.let { throw it }
        return loginResult
    }

    override suspend fun logout() {
        logoutError?.let { throw it }
        logoutCalls++
    }

    override suspend fun getUserId(): String? {
        restoreError?.let { throw it }
        return userId
    }

    override suspend fun restoreSession(): String? {
        restoreError?.let { throw it }
        return restoreResult
    }
}

/** Подставной репозиторий заданий. */
internal class FakeTaskRepository(
    var tasks: MutableList<Task> = mutableListOf(),
    var topics: MutableList<Topic> = mutableListOf(),
    var createdTask: Task = sampleTask,
    var tasksError: Exception? = null,
    var topicsError: Exception? = null,
    var createError: Exception? = null,
) : TaskRepository {
    override suspend fun createTask(
        topic: String,
        difficulty: TaskDifficulty,
    ): Task {
        createError?.let { throw it }
        return createdTask
    }

    override suspend fun getTaskById(id: String): Task? = tasks.firstOrNull { it.id == id }

    override suspend fun getTasks(): List<Task> {
        tasksError?.let { throw it }
        return tasks
    }

    override suspend fun getTopics(): List<Topic> {
        topicsError?.let { throw it }
        return topics
    }
}

/** Подставной репозиторий фотографий. */
internal class FakePhotoRepository(
    var pages: MutableList<SubmissionHistoryPage> = mutableListOf(),
    var status: SubmissionResult = passedSubmission(),
    var statuses: MutableList<SubmissionResult> = mutableListOf(),
    var submittedId: String = "submission-1",
    var photoUrl: String = "file:///nonexistent/photo.jpg",
    var historyError: Exception? = null,
    var submitError: Exception? = null,
    var statusError: Exception? = null,
    var photoUrlError: Exception? = null,
) : PhotoRepository {
    override suspend fun checkPhoto(
        topic: String,
        photoPath: String,
    ): Answer = throw UnsupportedOperationException()

    override suspend fun savePhoto(
        photoPath: String,
        latitude: Double?,
        longitude: Double?,
    ) = Unit

    override suspend fun submitPhoto(
        taskId: String,
        photoPath: String,
        idempotencyKey: String,
        latitude: Double?,
        longitude: Double?,
    ): String {
        submitError?.let { throw it }
        return submittedId
    }

    override suspend fun getSubmissionStatus(submissionId: String): SubmissionResult {
        statusError?.let { throw it }
        return if (statuses.isNotEmpty()) statuses.removeAt(0) else status
    }

    override suspend fun getPhotoUrl(storagePath: String): String {
        photoUrlError?.let { throw it }
        return photoUrl
    }

    override suspend fun getSubmissionHistory(
        limit: Int,
        cursor: String?,
    ): SubmissionHistoryPage {
        historyError?.let { throw it }
        if (pages.isEmpty()) return SubmissionHistoryPage(emptyList(), null)
        return pages.removeAt(0)
    }
}

/** Подставной репозиторий статистики. */
internal class FakeUserStatisticsRepository(
    var statistics: UserStatistics = emptyStatistics(),
    var error: Exception? = null,
) : UserStatisticsRepository {
    override suspend fun getUserStatistics(): UserStatistics {
        error?.let { throw it }
        return statistics
    }
}

/** Подставной репозиторий настроек. */
internal class FakeSettingsRepository(
    initialTheme: String = "SYSTEM",
    var geolocationEnabled: Boolean = false,
    var notificationsEnabled: Boolean = true,
) : SettingsRepository {
    /** Поток выбранной темы. */
    val themeMode: MutableStateFlow<String> = MutableStateFlow(initialTheme)

    override suspend fun setGeolocationEnabled(enabled: Boolean) {
        geolocationEnabled = enabled
    }

    override suspend fun isGeolocationEnabled(): Boolean = geolocationEnabled

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        notificationsEnabled = enabled
    }

    override suspend fun areNotificationsEnabled(): Boolean = notificationsEnabled

    override fun observeThemeMode(): Flow<String> = themeMode

    override suspend fun setThemeMode(mode: String) {
        themeMode.value = mode
    }
}

/** Подставной репозиторий аппаратных разрешений. */
internal class FakeHardwarePermissionRepository(
    var status: PermissionStatus = PermissionStatus.GRANTED,
    var rationale: String = "Нужно для фотографий",
    var permanentlyDenied: Boolean = false,
) : HardwarePermissionRepository {
    override fun getPermissionStatus(type: PermissionType): PermissionStatus = status

    override fun getRationale(type: PermissionType): String = rationale

    override fun isPermanentlyDenied(type: PermissionType): Boolean = permanentlyDenied

    override suspend fun markAsRequested(type: PermissionType) = Unit

    override fun wasRequestedBefore(type: PermissionType): Boolean = false
}

/** Подставной источник геолокации. */
internal class FakeLocationProvider(
    var point: GeoPoint? = GeoPoint(55.75, 37.61),
    var systemLocationEnabled: Boolean = true,
    var error: Exception? = null,
) : LocationProvider {
    override suspend fun getCurrentLocation(): GeoPoint? {
        error?.let { throw it }
        return point
    }

    override fun isSystemLocationEnabled(): Boolean = systemLocationEnabled
}

/** Задание по умолчанию для UI-тестов. */
internal val sampleTask =
    Task(
        id = "task-1",
        topic = "Nature",
        difficulty = TaskDifficulty.EASY,
        targetObject = "A tree",
    )

/** Тема по умолчанию для UI-тестов. */
internal val sampleTopic = Topic(id = "topic-1", title = "Nature")

/** Успешный результат проверки по умолчанию. */
internal fun passedSubmission(
    id: String = "submission-1",
    feedback: String = "Nice shot",
    confidence: Double = 0.9,
): SubmissionResult =
    SubmissionResult(
        id = id,
        status = "completed",
        passed = true,
        feedback = feedback,
        confidence = confidence,
        checkedAt = "2026-01-01T10:00:00Z",
    )

/** Пустая статистика. */
internal fun emptyStatistics(): UserStatistics =
    UserStatistics(
        completedCount = 0,
        passedCount = 0,
        currentStreak = 0,
        bestStreak = 0,
        lastActivityDate = null,
        completedTasks = emptyList(),
    )

/** Статистика с выполненными заданиями. */
internal fun sampleStatistics(
    currentStreak: Int = 3,
    bestStreak: Int = 5,
    completedTasks: List<CompletedTask> = emptyList(),
): UserStatistics =
    UserStatistics(
        completedCount = completedTasks.size,
        passedCount = completedTasks.size,
        currentStreak = currentStreak,
        bestStreak = bestStreak,
        lastActivityDate = "2026-01-01",
        completedTasks = completedTasks,
    )

/** Запись истории по умолчанию. */
internal fun sampleHistoryItem(
    id: String = "submission-1",
    taskId: String = "task-1",
    passed: Boolean = true,
): SubmissionHistoryItem =
    SubmissionHistoryItem(
        id = id,
        taskId = taskId,
        storagePath = "photos/$id.jpg",
        status = "completed",
        passed = passed,
        feedback = "Good",
        confidence = 0.9,
        createdAt = "2026-01-01T10:00:00Z",
        checkedAt = "2026-01-01T10:01:00Z",
    )

/** Выполненное задание по умолчанию. */
internal fun sampleCompletedTask(
    id: String = "completed-1",
    topicTitle: String = "Nature",
    prompt: String = "A tree",
): CompletedTask =
    CompletedTask(
        id = id,
        topicTitle = topicTitle,
        difficulty = TaskDifficulty.EASY,
        prompt = prompt,
        completedAt = "2026-01-01T10:00:00Z",
    )
