package com.app.jetpack.notification.fcm

import android.graphics.drawable.Icon
import androidx.activity.ComponentDialog
import androidx.activity.R
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState

@Composable
@OptIn(ExperimentalPermissionsApi::class)
fun RequestNotificationPermission(
    modifier : Modifier = Modifier,
    openDialog : MutableState<Boolean>,
    permissionState : PermissionState
) {
    if(openDialog.value){
        AlertDialog(
            onDismissRequest = {
                openDialog.value = false
                permissionState.launchPermissionRequest()
            },
            title = {
                Text("Notification Permission")
            },
            text = {
                Text("This app requires notification permission to send you notifications.")
            },
            confirmButton = {
                Text(
                    text = "Allow",
                    modifier = Modifier
                        .padding(8.dp)
                        .clickable {
                            openDialog.value = false
                            permissionState.launchPermissionRequest()
                        }
                )
            },
        )
    }
}