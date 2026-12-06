package com.kironillo.data.remote

import com.kironillo.data.remote.dto.CreateTaskRequestDto
import com.kironillo.data.remote.dto.TaskDto
import com.kironillo.data.remote.dto.TaskListResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Retrofit-описание эндпоинтов заданий.
 */
interface TaskApi {

    /**
     * Создаёт новое задание.
     *
     * @param request Тема и сложность задания.
     * @return Созданное задание.
     */
    @POST("tasks")
    suspend fun createTask(
        @Body request: CreateTaskRequestDto,
    ): TaskDto

    /**
     * Возвращает список доступных заданий.
     *
     * @return Задания в ответе сервера.
     */
    @GET("tasks")
    suspend fun getTasks(): TaskListResponseDto

    /**
     * Возвращает задание по идентификатору.
     *
     * @param id Идентификатор задания.
     * @return Задание в ответе сервера.
     */
    @GET("tasks/{id}")
    suspend fun getTask(
        @Path("id") id: String,
    ): TaskDto
}
