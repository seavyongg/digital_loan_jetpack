package com.app.jetpack.qrcode

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.LifecycleOwner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScanScreen(modifier : Modifier = Modifier,
                     lifecycleOwner : LifecycleOwner
                     ) {
    // State to hold the scanned barcode value, saved across recompositions
    var barcode by rememberSaveable {
        mutableStateOf<String?>("No Code Scanned")
    }
    // State to manage the camera permission
    val permissionState = rememberPermissionState(
        Manifest.permission.CAMERA // Permission being requested
    )
    // State to track whether to show the rationale dialog for the permission
    var onCancel by remember(permissionState.status.shouldShowRationale) {
        mutableStateOf(permissionState.status.shouldShowRationale)
    }
    // Check if a barcode has been scanned
    if(barcode != null){
        // Box to hold the UI elements and center them on the screen
        Box(
            modifier = modifier.fillMaxSize().background(Color.LightGray)
        ){
            // Column to arrange UI elements vertically and center them
            Column(
                modifier = Modifier.align(Alignment.Center).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Show rationale dialog if permission is denied and rationale can be shown
                if(onCancel){
                    ShowRationalDialog(
                        onDismiss = {onCancel = false},
                        onConfirm = { permissionState.launchPermissionRequest() },
                        body = permissionState.permission
                    )
                }
                // Determine the text to show based on the permission state
                val textToShow = if(permissionState.status.shouldShowRationale){
                    "The Camera permission is important for this app. Please allow the permission."
                }else if(!permissionState.status.isGranted){
                    "Camera permission required for this feature. Please allow from settings."
                }else{
                    barcode ?: "No Code Scanned"
                }

                //Display the determined text
                Text(textToShow)

    //show a button to scan QR or bar code
                if(permissionState.status.isGranted){
                    Button(
                        onClick = { barcode = null } // Reset barcode to null to show the scanner again
                    ) {
                        Text("Scan QR/Bar Code")
                    }
                }else{
                    // Show a button to request camera permission if not granted
                    Button(
                        onClick = { permissionState.launchPermissionRequest() }
                    ) {
                        Text("Request Permission")
                    }
                }
}
        }
    }
    else{
        // If no barcode has been scanned, show the QR/barcode scanner
        ScanCode(
            onQrCodeDetected = {
                barcode = it.toString() // Update the barcode state with the scanned value
            },
            lifecycleOwner = lifecycleOwner,
        )
    }
}