package com.kironillo.presentation.testutil

import com.kironillo.domain.hardware.GeoPoint
import com.kironillo.domain.hardware.LocationProvider
import com.kironillo.domain.model.Answer
import com.kironillo.domain.model.AuthRegistrationResult
import com.kironillo.domain.model.PermissionStatus
import com.kironillo.domain.model.PermissionType
import com.kironillo.domain.model.SubmissionHistoryPage
import com.kironillo.domain.model.SubmissionResult
import com.kironillo.domain.model.UserStatistics
import com.kironillo.domain.repository.AuthRepository
import com.kironillo.domain.repository.HardwarePermissionRepository
import com.kironillo.domain.repository.PhotoRepository
import com.kironillo.domain.repository.SettingsRepository
import com.kironillo.domain.repository.UserStatisticsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Подставной репозиторий аутентификации с настраиваемыми результатами и ошибкой.
 */
internal class FakeAuthRepository(
    var restoreResult: String? = null,
    var userId: String? = null,
    var loginResult: String = "user-1",
    var registerResult: AuthRegistrationResult = AuthRegistrationResult.Authenticated("user-1"),
    var error: Exception? = null,
) : AuthRepository {
    /** Число вызовов выхода из аккаунта. */
    var logoutCalls: Int = 0

    /** Пары email и пароля, переданные в сценарий регистрации. */
    val registerCalls: MutableList<Pair<String, String>> = mutableListOf()

    /** Пары email и пароля, переданные в сценарий входа. */
    val loginCalls: MutableList<Pair<String, String>> = mutableListOf()

    override suspend fun register(
        email: String,
        password: String,
    ): AuthRegistrationResult {
        error?.let { throw it }
        registerCalls += email to password
        return registerResult
    }

    override suspend fun login(
        email: String,
        password: String,
    ): String {
        error?.let { throw it }
        loginCalls += email to password
        return loginResult
    }

    override suspend fun logout() {
        error?.let { throw it }
        logoutCalls++
    }

    override suspend fun getUserId(): String? {
        error?.let { throw it }
        return userId
    }

    override suspend fun restoreSession(): String? {
        error?.let { throw it }
        return restoreResult
    }
}

/**
 * Параметры одной отправки, сохранённые подставным репозиторием фотографий.
 *
 * @property taskId Идентификатор задания.
 * @property photoPath Путь к фотографии.
 * @property idempotencyKey Ключ идемпотентности.
 * @property latitude Широта или `null`.
 * @property longitude Долгота или `null`.
 */
internal data class SubmittedPhoto(
    val taskId: String,
    val photoPath: String,
    val idempotencyKey: String,
    val latitude: Double?,
    val longitude: Double?,
)

/**
 * Подставной репозиторий фотографий с настраиваемыми страницами истории и ошибками.
 */
internal class FakePhotoRepository(
    var pages: MutableList<SubmissionHistoryPage> = mutableListOf(),
    var status: SubmissionResult =
        SubmissionResult(
            id = "submission-1",
            status = "completed",
            passed = true,
            feedback = "ok",
            confidence = 0.9,
            checkedAt = "2026-01-01T10:00:00Z",
        ),
    var statuses: MutableList<SubmissionResult> = mutableListOf(),
    var submittedId: String = "submission-1",
    var photoUrl: String = "https://example.com/photo.jpg",
    var historyError: Exception? = null,
    var submitError: Exception? = null,
    var statusError: Exception? = null,
    var photoUrlError: Exception? = null,
) : PhotoRepository {
    /** Запросы истории в виде пар «лимит — курсор». */
    val historyRequests: MutableList<Pair<Int, String?>> = mutableListOf()

    /** Все выполненные отправки. */
    val submittedPhotos: MutableList<SubmittedPhoto> = mutableListOf()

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
        submittedPhotos += SubmittedPhoto(taskId, photoPath, idempotencyKey, latitude, longitude)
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
        historyRequests += limit to cursor
        if (pages.isEmpty()) return SubmissionHistoryPage(emptyList(), null)
        return pages.removeAt(0)
    }
}

/**
 * Подставной репозиторий статистики пользователя.
 */
internal class FakeUserStatisticsRepository(
    var statistics: UserStatistics = emptyStatistics(),
    var error: Exception? = null,
) : UserStatisticsRepository {
    /** Число обращений к статистике. */
    var calls: Int = 0

    override suspend fun getUserStatistics(): UserStatistics {
        error?.let { throw it }
        calls++
        return statistics
    }
}

/**
 * Подставной репозиторий настроек на основе [MutableStateFlow].
 */
internal class FakeSettingsRepository(
    initialTheme: String = "SYSTEM",
    var geolocationEnabled: Boolean = false,
    var notificationsEnabled: Boolean = true,
    var error: Exception? = null,
) : SettingsRepository {
    /** Поток выбранной темы. */
    val themeMode: MutableStateFlow<String> = MutableStateFlow(initialTheme)

    override suspend fun setGeolocationEnabled(enabled: Boolean) {
        error?.let { throw it }
        geolocationEnabled = enabled
    }

    override suspend fun isGeolocationEnabled(): Boolean {
        error?.let { throw it }
        return geolocationEnabled
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        error?.let { throw it }
        notificationsEnabled = enabled
    }

    override suspend fun areNotificationsEnabled(): Boolean {
        error?.let { throw it }
        return notificationsEnabled
    }

    override fun observeThemeMode(): Flow<String> = themeMode

    override suspend fun setThemeMode(mode: String) {
        error?.let { throw it }
        themeMode.value = mode
    }
}

/**
 * Подставной репозиторий аппаратных разрешений.
 */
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

/**
 * Подставной источник геолокации.
 */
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

/**
 * Пустая статистика для тестов по умолчанию.
 */
internal fun emptyStatistics(): UserStatistics =
    UserStatistics(
        completedCount = 0,
        passedCount = 0,
        currentStreak = 0,
        bestStreak = 0,
        lastActivityDate = null,
        completedTasks = emptyList(),
    )
