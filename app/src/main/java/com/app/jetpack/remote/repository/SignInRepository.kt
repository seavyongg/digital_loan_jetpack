package com.app.jetpack.remote.repository

import android.content.Context
import com.app.jetpack.model.SignInModel
import com.app.jetpack.model.SignInModelResponse
import com.app.jetpack.remote.ApiNetwork
import com.app.jetpack.remote.SafeApiRequest
import javax.inject.Inject

class SignInRepository @Inject constructor (
    val api: ApiNetwork,
): SafeApiRequest() {
    suspend fun userSignIn(
        email: String,
        password: String
    ): SignInModelResponse {
        return apiRequest {
            api.SignIn(
                SignInModel(
                    email, password
                )
            )
        }
    }
}