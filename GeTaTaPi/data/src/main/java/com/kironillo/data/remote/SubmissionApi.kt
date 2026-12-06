package com.kironillo.data.remote

import com.kironillo.data.remote.dto.CreateSubmissionRequestDto
import com.kironillo.data.remote.dto.SubmissionHistoryResponseDto
import com.kironillo.data.remote.dto.SubmissionResponseDto
import com.kironillo.data.remote.dto.SubmissionStatusDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit-описание эндпоинтов отправки фотографий.
 */
interface SubmissionApi {

    /**
     * Создаёт отправку фотографии на проверку.
     *
     * @param idempotencyKey Ключ идемпотентности для защиты от повторной отправки.
     * @param request Данные отправки.
     * @return Созданная отправка со ссылкой на статус.
     */
    @POST("submissions")
    suspend fun createSubmission(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: CreateSubmissionRequestDto,
    ): SubmissionResponseDto

    /**
     * Возвращает статус отправленной фотографии.
     *
     * @param submissionId Идентификатор отправки.
     * @return Полный статус проверки.
     */
    @GET("submissions/{id}")
    suspend fun getSubmission(
        @Path("id") submissionId: String,
    ): SubmissionStatusDto

    /**
     * Возвращает страницу истории отправок.
     *
     * @param limit Максимальное число записей на странице.
     * @param cursor Курсор следующей страницы или `null`.
     * @return Страница истории отправок.
     */
    @GET("submissions")
    suspend fun getSubmissions(
        @Query("limit") limit: Int = 20,
        @Query("cursor") cursor: String? = null,
    ): SubmissionHistoryResponseDto
}
