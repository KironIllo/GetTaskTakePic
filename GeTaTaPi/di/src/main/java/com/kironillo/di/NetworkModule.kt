package com.kironillo.di

import com.kironillo.data.remote.NetworkErrorHandler
import com.kironillo.data.remote.RetrofitClient
import com.kironillo.data.remote.StatisticsApi
import com.kironillo.data.remote.StorageApi
import com.kironillo.data.remote.SubmissionApi
import com.kironillo.data.remote.TaskApi
import com.kironillo.data.remote.TopicApi
import com.kironillo.data.remote.auth.AuthApi
import com.kironillo.data.remote.auth.AuthInterceptor
import com.kironillo.data.remote.auth.DataStoreTokenProvider
import com.kironillo.data.remote.auth.SupabaseAuthenticator
import com.kironillo.data.remote.auth.SupabaseKeyInterceptor
import com.kironillo.data.remote.auth.TokenProvider
import com.kironillo.data.remote.connectivity.AndroidNetworkConnectivity
import com.kironillo.data.remote.connectivity.NetworkConnectivity
import com.kironillo.data.repository.PhotoRepositoryImpl
import com.kironillo.domain.repository.PhotoRepository
import com.kironillo.domain.usecase.photo.GetSubmissionStatusUseCase
import com.kironillo.domain.usecase.photo.SubmitPhotoUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton

/**
 * Hilt-модуль сетевого слоя: Retrofit-клиенты, API и обработка ошибок.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * Предоставляет провайдер токена доступа.
     *
     * @param implementation Реализация провайдера на DataStore.
     * @return Провайдер токена.
     */
    @Provides
    @Singleton
    fun provideTokenProvider(
        implementation: DataStoreTokenProvider,
    ): TokenProvider = implementation

    /**
     * Создаёт основной Retrofit-клиент API приложения.
     *
     * @param tokenProvider Источник токена доступа.
     * @param authenticator Обработчик обновления токена.
     * @return Retrofit-клиент основного API.
     */
    @Provides
    @Singleton
    fun provideRetrofit(
        tokenProvider: TokenProvider,
        authenticator: Authenticator
    ): Retrofit = RetrofitClient.create(
        baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/') + "/functions/v1/api-v1/",
        tokenProvider = tokenProvider,
        isDebug = BuildConfig.DEBUG,
        authenticator = authenticator
    )

    /**
     * Создаёт сценарий отправки фотографии.
     *
     * @param photoRepository Репозиторий фотографий.
     * @return Сценарий отправки фотографии.
     */
    @Provides
    @Singleton
    fun provideSubmitPhotoUseCase(
        photoRepository: PhotoRepository,
    ): SubmitPhotoUseCase = SubmitPhotoUseCase(photoRepository)

    /**
     * Создаёт сценарий получения статуса отправки.
     *
     * @param photoRepository Репозиторий фотографий.
     * @return Сценарий получения статуса.
     */
    @Provides
    @Singleton
    fun provideGetSubmissionStatusUseCase(
        photoRepository: PhotoRepository,
    ): GetSubmissionStatusUseCase =
        GetSubmissionStatusUseCase(photoRepository)

    /**
     * Создаёт API заданий.
     *
     * @param retrofit Основной Retrofit-клиент.
     * @return API заданий.
     */
    @Provides
    @Singleton
    fun provideTaskApi(retrofit: Retrofit): TaskApi =
        retrofit.create(TaskApi::class.java)

    /**
     * Создаёт API тем.
     *
     * @param retrofit Основной Retrofit-клиент.
     * @return API тем.
     */
    @Provides
    @Singleton
    fun provideTopicApi(retrofit: Retrofit): TopicApi =
        retrofit.create(TopicApi::class.java)

    /**
     * Создаёт API отправок фотографий.
     *
     * @param retrofit Основной Retrofit-клиент.
     * @return API отправок.
     */
    @Provides
    @Singleton
    fun provideSubmissionApi(retrofit: Retrofit): SubmissionApi =
        retrofit.create(SubmissionApi::class.java)

    /**
     * Создаёт API статистики.
     *
     * @param retrofit Основной Retrofit-клиент.
     * @return API статистики.
     */
    @Provides
    @Singleton
    fun provideStatisticsApi(retrofit: Retrofit): StatisticsApi =
        retrofit.create(StatisticsApi::class.java)

    /**
     * Предоставляет репозиторий фотографий.
     *
     * @param implementation Реализация репозитория фотографий.
     * @return Доменный репозиторий фотографий.
     */
    @Provides
    @Singleton
    fun providePhotoRepository(
        implementation: PhotoRepositoryImpl,
    ): PhotoRepository = implementation

    /**
     * Предоставляет базовый URL Supabase.
     *
     * @return URL проекта Supabase.
     */
    @Provides
    @Singleton
    @Named("supabaseUrl")
    fun provideSupabaseUrl(): String = BuildConfig.SUPABASE_URL

    /**
     * Создаёт Retrofit-клиент для Supabase Storage.
     *
     * @param tokenProvider Источник токена доступа.
     * @param authenticator Обработчик обновления токена.
     * @param loggingInterceptor Перехватчик логирования запросов.
     * @return Retrofit-клиент Storage API.
     */
    @Provides
    @Singleton
    @Named("storageRetrofit")
    fun provideStorageRetrofit(
        tokenProvider: TokenProvider,
        authenticator: Authenticator,
        loggingInterceptor: HttpLoggingInterceptor
    ): Retrofit {
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenProvider))
            .addInterceptor(
                SupabaseKeyInterceptor(BuildConfig.SUPABASE_ANON_KEY),
            )
            .addInterceptor(loggingInterceptor)
            .authenticator(authenticator)
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.SUPABASE_URL.trimEnd('/') + "/storage/v1/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Создаёт API объектного хранилища.
     *
     * @param retrofit Retrofit-клиент Storage API.
     * @return API хранилища.
     */
    @Provides
    @Singleton
    fun provideStorageApi(
        @Named("storageRetrofit") retrofit: Retrofit,
    ): StorageApi = retrofit.create(StorageApi::class.java)

    /**
     * Предоставляет проверку сетевого подключения.
     *
     * @param implementation Реализация на ConnectivityManager.
     * @return Проверка подключения.
     */
    @Provides
    @Singleton
    fun provideNetworkConnectivity(
        implementation: AndroidNetworkConnectivity,
    ): NetworkConnectivity = implementation

    /**
     * Создаёт обработчик сетевых ошибок.
     *
     * @param connectivity Проверка подключения.
     * @return Обработчик сетевых ошибок.
     */
    @Provides
    @Singleton
    fun provideNetworkErrorHandler(
        connectivity: NetworkConnectivity,
    ): NetworkErrorHandler = NetworkErrorHandler(connectivity)

    /**
     * Создаёт перехватчик логирования для Storage API.
     *
     * @return HTTP-перехватчик с уровнем BODY.
     */
    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
        // Скрываем чувствительные данные (токены) из логов
        redactHeader("Authorization")
        redactHeader("Cookie")
    }

    /**
     * Создаёт Retrofit-клиент Supabase Auth.
     *
     * @return Retrofit-клиент Auth API.
     */
    @Provides
    @Singleton
    @Named("authRetrofit")
    fun provideAuthRetrofit(): Retrofit {
        val client = OkHttpClient.Builder()
            .addInterceptor(
                SupabaseKeyInterceptor(BuildConfig.SUPABASE_ANON_KEY),
            )
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(
                BuildConfig.SUPABASE_URL.trimEnd('/') + "/auth/v1/",
            )
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Создаёт API аутентификации.
     *
     * @param retrofit Retrofit-клиент Auth API.
     * @return API аутентификации.
     */
    @Provides
    @Singleton
    fun provideAuthApi(
        @Named("authRetrofit") retrofit: Retrofit,
    ): AuthApi = retrofit.create(AuthApi::class.java)

    /**
     * Предоставляет OkHttp Authenticator для обновления токенов.
     *
     * @param implementation Реализация Supabase-аутентификатора.
     * @return OkHttp Authenticator.
     */
    @Provides
    @Singleton
    fun provideSupabaseAuthenticator(
        implementation: SupabaseAuthenticator,
    ): Authenticator = implementation
}
