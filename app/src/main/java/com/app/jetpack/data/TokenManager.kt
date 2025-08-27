package com.app.jetpack.data

interface TokenManager {
    val authToken : String?
    fun saveToken(token : String)
    fun removeToken()
}