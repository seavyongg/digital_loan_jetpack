package com.app.jetpack.screen.profile.profileInformationUpdate

sealed class ProfileInformationUpdateState {
    object Idle : ProfileInformationUpdateState()
    object Loading : ProfileInformationUpdateState()

    object Success : ProfileInformationUpdateState()

    data class Error(
        val errorMessage: String
    ) : ProfileInformationUpdateState()
    data class ValidationError(
        val firstnameError: String? = null,
        val lastnameError: String? = null,
        val emailError: String? = null,
        val phoneError: String? = null,
        val addressError: String? = null,
    ) : ProfileInformationUpdateState()
}