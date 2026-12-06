package com.kironillo.data.remote.connectivity

import android.annotation.SuppressLint
import android.content.Context
import android.content.Context.CONNECTIVITY_SERVICE
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Проверка подключения к интернету через системный [ConnectivityManager].
 *
 * @property context Контекст приложения.
 */
class AndroidNetworkConnectivity @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : NetworkConnectivity {

    /**
     * Проверяет, есть ли активное подключение с доступом в интернет.
     *
     * @return `true`, если сеть подключена и прошла проверку системы.
     */
    @SuppressLint("MissingPermission")
    override fun isConnected(): Boolean {
        val connectivityManager =
            context.getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager

        val network = connectivityManager.activeNetwork ?: return false
        val capabilities =
            connectivityManager.getNetworkCapabilities(network) ?: return false

        return capabilities.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET,
        ) && capabilities.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_VALIDATED,
        )
    }
}
