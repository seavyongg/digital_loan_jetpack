package com.app.jetpack.screen.signIn

sealed class SignInState {
    object Idle : SignInState()
    object Loading : SignInState()

    data class Success(
        val token : String
    ) : SignInState()


    data class Error(val message: String) : SignInState()
    data class ValidationError(val emailError: String? = null , val passwordError: String? = null) : SignInState()


}