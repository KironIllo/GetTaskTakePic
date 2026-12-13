package com.kironillo.data.repository

import android.content.Context
import android.net.Uri
import com.kironillo.data.local.datastore.AuthSessionDataStore
import com.kironillo.data.mapper.toDomain
import com.kironillo.data.remote.NetworkErrorHandler
import com.kironillo.data.remote.StorageApi
import com.kironillo.data.remote.SubmissionApi
import com.kironillo.data.remote.dto.CreateSubmissionRequestDto
import com.kironillo.domain.model.Answer
import com.kironillo.domain.model.SubmissionHistoryPage
import com.kironillo.domain.model.SubmissionResult
import com.kironillo.domain.repository.PhotoRepository
import com.kironillo.domain.result.DomainException
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Реализация репозитория фотографий поверх Supabase Storage и API отправок.
 *
 * @property context Контекст приложения для чтения файлов через ContentResolver.
 * @property authSessionDataStore Хранилище сессии, из которого берётся идентификатор пользователя.
 * @property storageApi API объектного хранилища фотографий.
 * @property submissionApi API отправок на проверку.
 * @property errorHandler Преобразователь сетевых ошибок в доменные.
 * @property supabaseUrl Базовый URL проекта Supabase.
 */
@Singleton
class PhotoRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val authSessionDataStore: AuthSessionDataStore,
    private val storageApi: StorageApi,
    private val submissionApi: SubmissionApi,
    private val errorHandler: NetworkErrorHandler,
    @param:Named("supabaseUrl") private val supabaseUrl: String,
) : PhotoRepository {
    private val uploadPhotos = UploadPhotoCache(context)
    private val pendingPhotos = java.util.concurrent.ConcurrentHashMap<String, java.io.File>()


    /**
     * Загружает фотографию в хранилище и создаёт отправку на проверку.
     *
     * @param taskId Идентификатор задания.
     * @param photoPath Локальный путь к фотографии.
     * @param idempotencyKey Ключ идемпотентности.
     * @param latitude Широта точки съёмки или `null`.
     * @param longitude Долгота точки съёмки или `null`.
     * @return Идентификатор созданной отправки.
     */
    override suspend fun submitPhoto(
        taskId: String,
        photoPath: String,
        idempotencyKey: String,
        latitude: Double?,
        longitude: Double?,
    ): String = mapNetworkErrors {
        submitPhotoInternal(taskId, photoPath, idempotencyKey, latitude, longitude)
    }

    private suspend fun submitPhotoInternal(
        taskId: String,
        photoPath: String,
        idempotencyKey: String,
        latitude: Double?,
        longitude: Double?,
    ): String {
        val userId = authSessionDataStore.getUserId()
            ?: throw IllegalStateException("Пользователь не авторизован")

        val jpeg = uploadPhotos.prepare(Uri.parse(photoPath))
        val storagePath = "$userId/$taskId/$idempotencyKey.jpg"
        val uploadResponse = storageApi.uploadPhoto(
            path = storagePath,
            contentType = "image/jpeg",
            body = jpeg.asRequestBody("image/jpeg".toMediaType()),
        )

        if (!uploadResponse.isSuccessful) {
            throw HttpException(uploadResponse)
        }

        val submission = submissionApi.createSubmission(
            idempotencyKey = idempotencyKey,
            request = CreateSubmissionRequestDto(
                taskId = taskId,
                storagePath = storagePath,
                latitude = latitude,
                longitude = longitude,
            ),
        )

        pendingPhotos[submission.id] = jpeg
        return submission.id
    }

    /**
     * Возвращает текущий статус проверки отправленной фотографии.
     *
     * @param submissionId Идентификатор отправки.
     * @return Результат проверки фотографии.
     */
    override suspend fun getSubmissionStatus(
        submissionId: String,
    ): SubmissionResult = mapNetworkErrors {
        val result = submissionApi.getSubmission(submissionId).toDomain()
        if (result.status.equals("completed", ignoreCase = true)) {
            pendingPhotos.remove(submissionId)?.let { uploadPhotos.discard(it) }
        } else if (result.status.equals("failed", ignoreCase = true)) {
            pendingPhotos.remove(submissionId)
        }
        result
    }

    /**
     * Формирует публичную ссылку на фотографию в хранилище.
     *
     * @param storagePath Путь к фотографии в хранилище.
     * @return Подписанный URL фотографии.
     */
    override suspend fun getPhotoUrl(storagePath: String): String = mapNetworkErrors {
        val response = storageApi.createSignedUrl(
            path = storagePath,
        )

        val signedPath = response.signedURL

        if (signedPath.startsWith("http")) {
            signedPath
        } else {
            supabaseUrl.trimEnd('/') +
                "/storage/v1" +
                (if (signedPath.startsWith("/")) signedPath else "/$signedPath")
        }
    }

    /**
     * Возвращает страницу истории отправленных фотографий.
     *
     * @param limit Максимальное число записей на странице.
     * @param cursor Курсор следующей страницы или `null`.
     * @return Страница истории отправок.
     */
    override suspend fun getSubmissionHistory(
        limit: Int,
        cursor: String?,
    ): SubmissionHistoryPage = mapNetworkErrors {
        val response = submissionApi.getSubmissions(
            limit = limit,
            cursor = cursor,
        )

        SubmissionHistoryPage(
            items = response.data.map { it.toDomain() },
            nextCursor = response.page.nextCursor,
        )
    }

    /**
     * Проверка фотографии через этот репозиторий не поддерживается.
     *
     * Проверка выполняется на сервере после отправки задания.
     *
     * @throws UnsupportedOperationException Всегда.
     */
    override suspend fun checkPhoto(
        topic: String,
        photoPath: String,
    ): Answer {
        throw UnsupportedOperationException(
            "Проверка фотографии выполняется через отправку задания",
        )
    }

    /**
     * Локальное сохранение фотографии через этот репозиторий не поддерживается.
     *
     * Для отправки фотографии используйте [submitPhoto].
     *
     * @throws UnsupportedOperationException Всегда.
     */
    override suspend fun savePhoto(
        photoPath: String,
        latitude: Double?,
        longitude: Double?,
    ) {
        throw UnsupportedOperationException(
            "Для отправки фотографии используйте submitPhoto",
        )
    }

    private suspend fun <T> mapNetworkErrors(block: suspend () -> T): T =
        try {
            block()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: DomainException) {
            throw exception
        } catch (exception: HttpException) {
            throw DomainException(errorHandler.mapError(exception))
        } catch (exception: IOException) {
            throw DomainException(errorHandler.mapError(exception))
        }
}
