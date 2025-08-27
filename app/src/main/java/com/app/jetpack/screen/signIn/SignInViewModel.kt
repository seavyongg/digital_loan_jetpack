package com.app.jetpack.screen.signIn

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.jetpack.application.MySharePreferences
import com.app.jetpack.remote.repository.SignInRepository
import com.app.jetpack.remote.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel

class SignInViewModel @Inject constructor (
    private val repository: SignInRepository,
    val sharePreferences: MySharePreferences
): ViewModel() {
    private val _signInState = MutableStateFlow<SignInState>(SignInState.Idle)

    val signInState : StateFlow<SignInState> =_signInState
    var email : String = ""
    var password : String = ""

    fun onEmailChanged(newEmail: String) {
        email = newEmail
        valideteInput()
    }
    fun onPasswordChanged(newPassword: String) {
        password = newPassword
        valideteInput()
    }
    private fun valideteInput(){
        val emailError = if(email.isEmpty()) "Email is required"
        else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) "Invalid email format"
        else null

        val passwordError = if(password.isEmpty()) "Password is required"
        else if (password.length < 6) "Password must be at least 6 characters long"
        else null
        if(emailError != null || passwordError != null) {
            _signInState.value = SignInState.ValidationError(emailError, passwordError)
            Log.e("TAG", "valideteInput: ${_signInState.value}")
        }else{
            _signInState.value = SignInState.Idle
        }
    }
    fun  signIn( email: String, password: String){
        valideteInput()
        if (_signInState.value is SignInState.ValidationError) return
        viewModelScope.launch {
            _signInState.value = SignInState.Loading
            try {
                val response = repository.userSignIn(email, password)
                Log.d("TAG", "Sign in successful. Token: ${response.accessToken}")
                if (response.accessToken != null) {
                    _signInState.value = SignInState.Success(response.accessToken.toString())
                    sharePreferences.saveToken(response.accessToken.toString())
                    Log.d("TAG", "Sign in successful. Token: ${response.accessToken}")
                } else {
                    _signInState.value = SignInState.Error("Sign in failed")
                }
            } catch (e: Exception) {
                _signInState.value = SignInState.Error("Sign in failed.")
                Log.e("TAG", "Sign in failed: ${e.message}", e)
            }
        }
    }
    fun logout() {
        sharePreferences.clearToken()
    }
}