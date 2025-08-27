package com.app.jetpack.screen.signIn

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignInScreen(
    onSignInSuccess: () -> Unit
){
    val signInVM: SignInViewModel = hiltViewModel()
    val uiState by signInVM.signInState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val emailError = (uiState as? SignInState.ValidationError)?.emailError
    val passwordErrorState = (uiState as? SignInState.ValidationError)?.passwordError
    LaunchedEffect(key1 = uiState) {
        when(val state = uiState) {
                is SignInState.Success -> {
                    // Handle success state, e.g., navigate to the next screen
                    Log.e("TAG", "SignInScreen: ${state.token}" )
                    Toast.makeText(context, "Sign In Success", Toast.LENGTH_SHORT).show()
                    onSignInSuccess()
                }
                is SignInState.Error -> {
                    Log.e("TAG", "SignInScreen: Not Success" )
                    // Handle error state, e.g., show a snack bar or dialog
                    Toast.makeText(context, (state).message, Toast.LENGTH_SHORT).show()
                }
                SignInState.Loading -> {
                    // Show loading indicator if needed
                }

                SignInState.Idle -> {
                }else -> {}
            }
        }
    Surface {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Sign In", fontWeight = FontWeight.Bold ) },
                    windowInsets = WindowInsets()
                )
            },
            content = {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(it)
                    ,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(text = "Please Login your account", fontSize = 16.sp, color = Color.Black)
                    Spacer(modifier = Modifier.padding(8.dp))
                    Text(text = "Email", fontSize = 16.sp, color = Color.Black)
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                                newValue ->
                            email = newValue
                            signInVM.onEmailChanged(newValue)
                        },
                        isError = emailError != null,
                        supportingText = {
                            emailError?.let { Text(it, color = Color.Red) }
                        },
                        label = {Text("Enter your email")},
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.padding(8.dp))
                    Text(text = "Password", fontSize = 16.sp, color = Color.Black)
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                                newValue ->
                            password = newValue
                            signInVM.onPasswordChanged(newValue)
                        },
                        isError = passwordErrorState != null,
                        supportingText = {
                            passwordErrorState?.let { Text(it, color = Color.Red) }
                        },
                        label = {Text("Enter your password")},
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    )
                    Spacer(modifier = Modifier.padding(8.dp))
                    FilledTonalButton(
                        onClick = {signInVM.signIn(email, password)
                            Log.e("TAG", "SignInScreen: $email, $password")
                        },
                        modifier = Modifier
                            .padding(8.dp)
                            .align(Alignment.CenterHorizontally)

                    ) {
                        Text("Sign In")
                    }
                    TextButton(
                        onClick = {
                        },
                        modifier = Modifier
                            .padding(8.dp)
                            .align(Alignment.CenterHorizontally)
                    ) {
                        Text(text = "Or Sign Up!", color = Color.Blue, fontSize = 16.sp)
                    }
                }
            }
        )
    }
}
