package com.kironillo.data.remote

import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Запрос на создание подписанной ссылки на файл.
 *
 * @property expiresIn Время жизни ссылки в секундах.
 */
data class CreateSignedUrlRequest(
    val expiresIn: Int = 3600,
)

/**
 * Ответ с подписанной ссылкой на файл.
 *
 * @property signedURL Подписанный URL файла.
 */
data class SignedUrlResponse(
    val signedURL: String,
)

/**
 * Retrofit-описание работы с объектным хранилищем Supabase Storage.
 */
interface StorageApi {

    /**
     * Загружает фотографию в хранилище.
     *
     * @param path Путь файла в бакете.
     * @param contentType MIME-тип загружаемого файла.
     * @param body Тело файла.
     * @return Ответ хранилища с телом результата.
     */
    @Headers("x-upsert: true")
    @POST("object/submissions/{path}")
    suspend fun uploadPhoto(
        @Path(value = "path", encoded = true) path: String,
        @Header("Content-Type") contentType: String,
        @Body body: RequestBody,
    ): Response<ResponseBody>

    /**
     * Создаёт подписанную ссылку на файл в хранилище.
     *
     * @param path Путь файла в бакете.
     * @param request Параметры времени жизни ссылки.
     * @return Подписанная ссылка на файл.
     */
    @POST("object/sign/submissions/{path}")
    suspend fun createSignedUrl(
        @Path(value = "path", encoded = true) path: String,
        @Body request: CreateSignedUrlRequest = CreateSignedUrlRequest(),
    ): SignedUrlResponse
}
