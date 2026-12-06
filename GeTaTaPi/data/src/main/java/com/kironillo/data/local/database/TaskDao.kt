package com.kironillo.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.kironillo.data.local.entity.TaskEntity

/**
 * DAO для кэша заданий в локальной базе данных.
 */
@Dao
interface TaskDao {

    /**
     * Вставляет или заменяет одно задание.
     *
     * @param task Задание для сохранения.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    /**
     * Вставляет или заменяет список заданий.
     *
     * @param tasks Задания для сохранения.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    /**
     * Полностью заменяет кэш заданий в одной транзакции.
     *
     * @param tasks Новый список заданий.
     */
    @Transaction
    suspend fun replaceTasks(tasks: List<TaskEntity>) {
        clearTasks()
        if (tasks.isNotEmpty()) insertTasks(tasks)
    }

    /**
     * Находит задание по идентификатору.
     *
     * @param id Идентификатор задания.
     * @return Задание или `null`, если его нет в кэше.
     */
    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: String): TaskEntity?

    /**
     * Возвращает все задания, отсортированные по времени кэширования.
     *
     * @return Список заданий из кэша.
     */
    @Query("SELECT * FROM tasks ORDER BY cachedAt DESC")
    suspend fun getAllTasks(): List<TaskEntity>

    /**
     * Удаляет задание по идентификатору.
     *
     * @param id Идентификатор задания.
     */
    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: String)

    /**
     * Очищает кэш заданий.
     */
    @Query("DELETE FROM tasks")
    suspend fun clearTasks()
}
