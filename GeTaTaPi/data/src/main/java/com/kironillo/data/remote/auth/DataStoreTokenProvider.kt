package com.kironillo.data.remote.auth

import com.kironillo.data.local.datastore.AuthSessionDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Синхронный провайдер токена доступа для OkHttp Interceptor.
 *
 * @property sessionDataStore Хранилище сессии, из которого читается токен.
 */
class DataStoreTokenProvider @Inject constructor(
    private val sessionDataStore: AuthSessionDataStore,
) : TokenProvider {

    /**
     * Возвращает текущий токен доступа.
     *
     * @return Токен доступа или `null`, если он отсутствует.
     */
    override fun getAccessToken(): String? =
        runBlocking {
            withContext(Dispatchers.IO) {
                sessionDataStore.getAccessToken()
            }
        }
}
