package com.app.jetpack.camera_qr_code

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.Modifier
import com.app.jetpack.qrcode.CameraScanScreen

class CameraAndQrcodeScreen: ComponentActivity() {
    override fun onCreate(savedInstanceState : Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CameraScanScreen(
                modifier = Modifier,
                lifecycleOwner = this
            )
        }
    }
}