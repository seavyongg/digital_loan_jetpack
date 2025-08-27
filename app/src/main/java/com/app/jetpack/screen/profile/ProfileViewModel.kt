package com.app.jetpack.screen.profile

import android.net.Uri
import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.jetpack.AuthorizedRoute
import com.app.jetpack.application.MySharePreferences
import com.app.jetpack.model.ProfileModel
import com.app.jetpack.model.ProfileUpdateModel
import com.app.jetpack.remote.repository.UserRepository
import com.app.jetpack.screen.profile.changePassword.ChangePasswordState
import com.app.jetpack.screen.profile.profileInformationUpdate.ProfileInformationUpdateState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: UserRepository
): ViewModel() {
    private val _changePasswordState = MutableStateFlow<ChangePasswordState>(ChangePasswordState.Idle)
    val changePasswordState = _changePasswordState

    private val _profile = MutableStateFlow<ProfileModel.user>(ProfileModel.user())
    val profile = _profile

    private val _newProfileState = MutableStateFlow<ProfileInformationUpdateState>(
        ProfileInformationUpdateState.Idle)
    val newProfileState: MutableStateFlow<ProfileInformationUpdateState> = _newProfileState
    private val _loading = MutableStateFlow(false)
    val loading = _loading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage

    var currentPassword =""
    var newPassword = ""
    var confirmPassword = ""

    fun onCurrentPasswordChanged(newValue: String) {
        currentPassword = newValue
        validateInput()
    }
    fun onNewPasswordChanged(newValue: String) {
        newPassword = newValue
        validateInput()
    }
    fun onConfirmPasswordChanged(newValue: String) {
        confirmPassword = newValue
        validateInput()
    }

    private fun validateInput(){
        val currentPasswordError = if (currentPassword.isEmpty()) "Current password is required"
        else if (currentPassword.length < 6) "Current password must be at least 6 characters long"
        else null

        val newPasswordError = if (newPassword.isEmpty()) "New password is required"
        else if (newPassword.length < 6) "New password must be at least 6 characters long"
        else null

        val confirmPasswordError = if (confirmPassword.isEmpty()) "Confirm password is required"
        else if (confirmPassword != newPassword) "Passwords do not match"
        else null

        //currentPassword cannot be the same as newPassword
        if (currentPassword == newPassword) {
            _changePasswordState.value = ChangePasswordState.ValidationError(
                currentPasswordError = "Current password cannot be the same as new password",
                newPasswordError = newPasswordError,
                confirmPasswordError = confirmPasswordError
            )
            Log.d("ProfileViewModel", "validateInput: ${_changePasswordState.value}")
            return
        }
        Log.d("ProfileViewModel", "validateInput: ${_changePasswordState.value}")
    }
    //change password function
    fun changePassword(currentPassword: String, newPassword: String) {
        validateInput()
        if (_changePasswordState.value is ChangePasswordState.ValidationError) return
        _loading.value = true
        viewModelScope.launch {
            try{
                val response = repository.changePassword(currentPassword, newPassword)
                response
                _loading.value = false
                _changePasswordState.value = ChangePasswordState.Success
                _errorMessage.value = null
            }catch (e : Exception) {
                _loading.value = false
                _errorMessage.value = e.message
                _changePasswordState.value = ChangePasswordState.Error(e.message ?: "An error occurred")
            }
        }
    }
    fun getUserProfile() {
        _loading.value = true
        viewModelScope.launch {
            try {
                val response = repository.getUserProfile()
                _profile.value = response.data
                _loading.value = false
                _errorMessage.value = null
            } catch (e: Exception) {
                _loading.value = false
                _errorMessage.value = e.message
            }
        }
    }
    var firstname =  ""
    var lastname =  ""
    var phone =  ""
    var address = ""
    fun onFirstnameChanged(newValue: String) {
        firstname = newValue
        validateInputUpdateProfile()
    }
    fun onLastnameChanged(newValue: String) {
        lastname = newValue
        validateInputUpdateProfile()
    }
    fun onPhoneChanged(newValue: String) {
        phone = newValue
        validateInputUpdateProfile()
    }
    fun onAddressChanged(newValue: String) {
        address = newValue
        validateInputUpdateProfile()
    }
//    private fun validateInputUpdateProfile() {
//        val firstnameError = if(firstname.isEmpty()) "First name is required"
//        else if(firstname.any { it.isDigit() }) "First name cannot contain numbers"
//        else null
//
//         val lastnameError = if(lastname.isEmpty()) "Lastname is required"
//         else if(lastname.any { it.isDigit() }) "Last name cannot contain numbers"
//         else null
//
//         val phoneError = if(phone.isEmpty()) "Phone number is required"
//         else if(!phone.all { it.isDigit() }) "Phone number can only contain digits"
//         else null
//
//        val addressError = if(address.isEmpty())"Address is required"
//        else null
//
//        if (firstnameError != null || lastnameError != null || phoneError != null || addressError != null) {
//            _newProfileState.value = ProfileInformationUpdateState.ValidationError(
//                firstnameError = firstnameError,
//                lastnameError = lastnameError,
//                phoneError = phoneError,
//                addressError = addressError
//            )
//            Log.d("ProfileViewModel", "validateInputUpdateProfile: ${_newProfileState.value}")
//        } else {
//            _newProfileState.value = ProfileInformationUpdateState.Idle
//        }
//    }
private fun validateInputUpdateProfile() {
    val firstnameError = when {
        firstname.isEmpty() -> "First name is required"
        firstname.any { !it.isLetter() } -> "First name can only contain letters"
        else -> null
    }

    val lastnameError = when {
        lastname.isEmpty() -> "Last name is required"
        lastname.any { !it.isLetter() } -> "Last name can only contain letters"
        else -> null
    }

    val phoneError = when {
        phone.isEmpty() -> "Phone number is required"
        !phone.all { it.isDigit() } -> "Phone number can only contain digits"
        phone.length !in 8..15 -> "Phone number must be 8-15 digits"
        else -> null
    }

    val addressError = if (address.isEmpty()) "Address is required" else null

    if (firstnameError != null || lastnameError != null || phoneError != null || addressError != null) {
        _newProfileState.value = ProfileInformationUpdateState.ValidationError(
            firstnameError = firstnameError,
            lastnameError = lastnameError,
            phoneError = phoneError,
            addressError = addressError
        )
        Log.d("ProfileViewModel", "validateInputUpdateProfile: ${_newProfileState.value}")
    } else {
        _newProfileState.value = ProfileInformationUpdateState.Idle
    }
}
    fun changeUserProfile( request : ProfileUpdateModel ){
        validateInputUpdateProfile()
        if (_newProfileState.value is ProfileInformationUpdateState.ValidationError) return
        _loading.value = true
        viewModelScope.launch {
            try{
                _newProfileState.value = ProfileInformationUpdateState.Loading
                val response = repository.updateProfile(request)
                response
                _loading.value = false
                _newProfileState.value = ProfileInformationUpdateState.Success
                Log.d("ProfileViewModel", "Response:$response")
            }catch (e: Exception) {
                _loading.value = false
                _errorMessage.value = e.message
                _newProfileState.value = ProfileInformationUpdateState.Error(e.message ?: "An error occurred")
                Log.d("ProfileViewModel", "Error: ${e.message}")
            }
            finally {
                _loading.value = false
                _newProfileState.value = ProfileInformationUpdateState.Success
                Log.d("ProfileViewModel", "Profile updated successfully")
            }
        }
    }
}