package com.kironillo.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.kironillo.data.local.entity.TaskEntity

/**
 * Локальная база данных приложения на Room.
 *
 * Хранит кэш заданий и поддерживает миграции схемы.
 */
@Database(
    entities = [TaskEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Возвращает DAO для работы с заданиями.
     *
     * @return DAO заданий.
     */
    abstract fun taskDao(): TaskDao

    companion object {
        /**
         * Миграция со схемы 1 на схему 2: добавляет время кэширования задания.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN cachedAt INTEGER NOT NULL DEFAULT 0",
                )
            }
        }
    }
}
