package com.app.jetpack.remote.interceptor

import android.Manifest
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.annotation.RequiresPermission
import com.app.jetpack.MainActivity
import com.app.jetpack.application.MyApplication
import okhttp3.Interceptor
import okhttp3.Response

class NetworkConnectionInterceptor(private val context : Context) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        if(!isConnected()){
            throw NotImplementedError("No Internet Connection")
        } else {
            return chain.proceed(chain.request())
        }
    }
    private fun isConnected(): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}