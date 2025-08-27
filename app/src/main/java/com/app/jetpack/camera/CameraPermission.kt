package com.app.jetpack.camera

import android.content.pm.PackageManager
import android.os.strictmode.ContentUriWithoutPermissionViolation
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import java.security.Permission

@Composable
fun PermissionCamera(
    modifier : Modifier = Modifier,
    permission : String,
    onPermissionGranted : () -> Unit,
){
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        granted ->
        if ( granted){
            onPermissionGranted()
        }
    }
    Box(
        modifier = modifier.fillMaxSize()
    ){
        Button(
            modifier = modifier.fillMaxSize(),
            onClick = { launcher.launch(permission) }
        ) {
            Text(" Grant camera permission ")
        }
    }

}

@Composable
fun WithPermission(
    modifier : Modifier = Modifier,
    permission : String,
    content : @Composable () -> Unit,
){
    val context = LocalContext.current
    var permissionGranted by remember {
        mutableStateOf(context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED)

    }
    if(!permissionGranted){
        PermissionCamera(
            modifier = modifier,
            permission = permission,
        ) {
            permissionGranted = true
        }
    }
    else{
        Surface(modifier = modifier) {
            content()
        }
    }
}