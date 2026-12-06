package com.kironillo.di

import com.kironillo.domain.repository.TaskRepository
import com.kironillo.domain.repository.UserStatisticsRepository
import com.kironillo.domain.usecase.statistics.GetUserStatisticsUseCase
import com.kironillo.domain.usecase.task.CreateTaskUseCase
import com.kironillo.domain.usecase.task.GetTasksUseCase
import com.kironillo.domain.usecase.task.GetTopicsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Hilt-модуль сценариев работы с заданиями и статистикой.
 */
@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    /**
     * Создаёт сценарий загрузки заданий.
     *
     * @param taskRepository Репозиторий заданий.
     * @return Сценарий загрузки заданий.
     */
    @Provides
    fun provideGetTasksUseCase(
        taskRepository: TaskRepository,
    ): GetTasksUseCase {
        return GetTasksUseCase(taskRepository)
    }

    /**
     * Создаёт сценарий загрузки тем.
     *
     * @param taskRepository Репозиторий заданий.
     * @return Сценарий загрузки тем.
     */
    @Provides
    fun provideGetTopicsUseCase(taskRepository: TaskRepository): GetTopicsUseCase =
        GetTopicsUseCase(taskRepository)

    /**
     * Создаёт сценарий создания задания.
     *
     * @param taskRepository Репозиторий заданий.
     * @return Сценарий создания задания.
     */
    @Provides
    fun provideCreateTaskUseCase(taskRepository: TaskRepository): CreateTaskUseCase =
        CreateTaskUseCase(taskRepository)

    /**
     * Создаёт сценарий загрузки статистики пользователя.
     *
     * @param repository Репозиторий статистики пользователя.
     * @return Сценарий загрузки статистики.
     */
    @Provides
    fun provideGetUserStatisticsUseCase(
        repository: UserStatisticsRepository,
    ): GetUserStatisticsUseCase = GetUserStatisticsUseCase(repository)
}
