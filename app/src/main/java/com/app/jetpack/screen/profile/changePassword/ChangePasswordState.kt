package com.app.jetpack.screen.profile.changePassword

sealed class ChangePasswordState{
    object Idle : ChangePasswordState()
    object Loading : ChangePasswordState()

    object Success : ChangePasswordState()

    object ErrorMessage : ChangePasswordState()

    data class Error(
        val errorMessage: String
    ) : ChangePasswordState()

    data class ValidationError(
        val currentPasswordError: String? = null,
        val newPasswordError: String? = null,
        val confirmPasswordError: String? = null
    ) : ChangePasswordState()
}