package com.app.jetpack.model

import android.net.Uri
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialName

data class ProfileUpdateModel(
    @SerializedName("first_name")
    var firstname : String? = "",
    @SerializedName("last_name")
    var lastname : String? = "",
    @SerializedName("dob")
    var dob: String? = null,
    @SerializedName("gender")
    var gender : String? = null,
    @SerializedName("address")
    var address: String? = null,
    var image: Uri? = null,
    @SerializedName("email")
    var email: String? = null,
    @SerializedName("phone")
    var phone: String? = null
)