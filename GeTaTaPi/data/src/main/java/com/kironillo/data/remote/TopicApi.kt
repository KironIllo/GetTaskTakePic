package com.kironillo.data.remote

import com.kironillo.data.remote.dto.TopicListResponseDto
import retrofit2.http.GET

/**
 * Retrofit-описание эндпоинтов тем заданий.
 */
interface TopicApi {
    /**
     * Возвращает список доступных тем.
     *
     * @return Темы в ответе сервера.
     */
    @GET("topics")
    suspend fun getTopics(): TopicListResponseDto
}
