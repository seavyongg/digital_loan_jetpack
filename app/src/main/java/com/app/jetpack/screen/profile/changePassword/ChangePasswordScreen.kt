package com.app.jetpack.screen.profile.changePassword

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.app.jetpack.screen.profile.ProfileViewModel
import com.app.jetpack.utils.Btn
import com.app.jetpack.utils.Topbar


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordScreen(
    navController: NavController,
) {
    Scaffold(
        topBar = {
            Topbar(
                title = "Change Password",
                navigationIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier.padding(8.dp)
                            .clickable(onClick = {
                                navController.popBackStack()
                            })
                    )
                }
            )
        },
        content = { paddingValues ->
            ChangePassword(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxWidth()
                ,
                navController = navController,
            )
        }
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePassword(
    modifier: Modifier,
    navController : NavController
) {
    val viewModel : ProfileViewModel = hiltViewModel()
    val changePasswordState by viewModel.changePasswordState.collectAsStateWithLifecycle()
   val errorMessage = viewModel.errorMessage.collectAsStateWithLifecycle().value.toString()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val currentPasswordError = (changePasswordState as? ChangePasswordState.ValidationError)?.currentPasswordError
    val newPasswordError = (changePasswordState as? ChangePasswordState.ValidationError)?.newPasswordError
    val confirmPasswordError = (changePasswordState as? ChangePasswordState.ValidationError)?.confirmPasswordError
    LaunchedEffect(key1 = changePasswordState) {
        when(changePasswordState){
            is ChangePasswordState.Success -> {
                Log.d("ChangePasswordScreen" , "Error: ${currentPassword} ${newPassword}")
                Toast.makeText(context, "Password changed successfully", Toast.LENGTH_SHORT).show()
                navController.popBackStack()
            }
            is ChangePasswordState.Error -> {
                Log.d("ChangePasswordScreen" , "Error: ${currentPassword} ${newPassword}")
                Toast.makeText(context, errorMessage  , Toast.LENGTH_SHORT).show()
            }
            is ChangePasswordState.Loading -> {
                Toast.makeText(context, "Changing Password...", Toast.LENGTH_SHORT).show()
            }
            else -> {
                // Handle idle state or any other state if needed
            }
        }
    }
    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        Text("Reset your password", modifier = Modifier.padding(8.dp), fontSize = 16.sp)
        OutlinedTextField(
            value = currentPassword,
            onValueChange = {
                newValue ->
                currentPassword = newValue
                viewModel.onCurrentPasswordChanged(newValue)
            },
            isError = currentPasswordError != null,
            supportingText = {
                currentPasswordError?.let { Text(it) }
            },
            label = { Text("Current Password") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = newPassword,
                onValueChange = {
                    newValue ->
                    newPassword = newValue
                    viewModel.onNewPasswordChanged(newValue)
                },
                isError = newPasswordError != null,
                supportingText = {
                    newPasswordError?.let { Text(it) }
                }
                ,
                label = { Text("New Password") },
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
                    ,
                shape = RoundedCornerShape(8.dp)
            )
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    newValue ->
                    confirmPassword = newValue
                    viewModel.onConfirmPasswordChanged(newValue)
                },
                isError = confirmPasswordError != null,
                supportingText = {
                    confirmPasswordError?.let { Text(it) }
                }
                ,
                label = { Text("Confirm Password", fontSize = 14.sp) },
                modifier = Modifier
                    .weight(1f)
                    .padding(8.dp)
                ,
                shape = RoundedCornerShape(8.dp)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
            ,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Btn(
                text = "Back",
                buttonType = false,
                onClick = {
                    navController.popBackStack()
                },
                modifier = Modifier.weight(1f).padding(8.dp)
            )
            Btn(
                text = "Reset",
                buttonType = true,
                onClick = {
                    changePassword(currentPassword, newPassword, viewModel)
                },
                modifier = Modifier.weight(1f).padding(8.dp)
            )
        }
    }
    // Show loading indicator if the profile update is in progress
    if (loading) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ){
            CircularProgressIndicator()
        }
        Toast.makeText(context, "Loading...", Toast.LENGTH_SHORT).show()
    }
}
fun changePassword(
    currentPassword: String,
    newPassword: String,
    viewModel : ProfileViewModel
){

    viewModel.changePassword(currentPassword, newPassword)
    Log.d("ChangePasswordScreen", "Reset Password: $currentPassword, $newPassword")
}
