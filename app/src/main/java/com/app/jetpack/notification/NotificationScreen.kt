package com.app.jetpack.notification

import android.Manifest
import android.arch.persistence.room.util.TableInfo
import android.os.Build
import android.os.Bundle
import android.os.PersistableBundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.app.jetpack.notification.fcm.RequestNotificationPermission
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.firebase.messaging.FirebaseMessaging

class NotificationScreen: ComponentActivity() {
    override fun onCreate(savedInstanceState : Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Scaffold(modifier = Modifier.fillMaxSize()) {
                innerPadding ->
                Greeting(
                    name = "Notification",
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
        retrieveToken()
    }

    private fun retrieveToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener {
            if(it.isSuccessful){
               val token = it.result
                Log.d("FCM" , "Token: $token")
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun Greeting( name : String, modifier : Modifier = Modifier) {
    val openDialog = remember { mutableStateOf(false) }
    val notificationPerissionState = rememberPermissionState(permission = Manifest.permission.POST_NOTIFICATIONS)
    if(openDialog.value){
        RequestNotificationPermission(
            openDialog = openDialog,
            permissionState = notificationPerissionState
        )
    }
    LaunchedEffect(key1 = Unit) {
        if(! notificationPerissionState.status.isGranted || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU){
            FirebaseMessaging.getInstance().subscribeToTopic("news")

        }else {
            openDialog.value = true
        }
    }
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Firebase Cloud Messaging")
    }
}
@Composable
fun NotificationScreenContent(
    onSubscribe : () -> Unit
){
    Box(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ){
        Button(onClick = onSubscribe) {
            Text(text = "Subscribe to Topic")
        }
    }
}