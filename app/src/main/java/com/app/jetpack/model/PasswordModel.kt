package com.app.jetpack.model

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialName

data class PasswordModel(
    @SerializedName("current_password")
    var currentPassword: String? = null,
    @SerializedName("password")
    var newPassword: String? = null,
)
