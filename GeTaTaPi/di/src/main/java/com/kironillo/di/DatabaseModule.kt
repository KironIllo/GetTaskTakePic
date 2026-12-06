package com.kironillo.di

import android.content.Context
import androidx.room.Room
import com.kironillo.data.local.database.AppDatabase
import com.kironillo.data.local.database.TaskDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt-модуль локальной базы данных Room.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Создаёт базу данных приложения с миграциями.
     *
     * @param context Контекст приложения.
     * @return База данных Room.
     */
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "getatapi_database",
        )
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()
    }

    /**
     * Предоставляет DAO заданий.
     *
     * @param database База данных приложения.
     * @return DAO заданий.
     */
    @Provides
    @Singleton
    fun provideTaskDao(
        database: AppDatabase,
    ): TaskDao = database.taskDao()
}
