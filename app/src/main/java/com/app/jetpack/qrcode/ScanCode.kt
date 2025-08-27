package com.app.jetpack.qrcode

import android.graphics.Rect
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toComposeRect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode

@Composable
fun ScanCode(
    onQrCodeDetected: (String) -> Unit ,  // Callback to handle detected QR/barcode
    modifier : Modifier = Modifier ,
    lifecycleOwner : LifecycleOwner = LocalLifecycleOwner.current
) {
    // State to hold the detected barcode value
    var barcode by remember { mutableStateOf<String?>(null) }
    // Get the current context and lifecycle owner for camera operations
   val context = LocalContext.current
    // State to hold the bounding rectangle of the detected barcode
    var boundingRect by remember { mutableStateOf<Rect?>(null) }
    // Initialize the camera controller with the current context
    val cameraController = remember {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
        }
    }
    // AndroidView to integrate the camera preview and barcode scanning
    AndroidView(
        modifier = modifier.fillMaxSize(), //Make the view take up the entire screen
        factory = {
            ctx ->
            PreviewView(ctx).apply {
                // Configure barcode scanner options for various formats
                val options = BarcodeScannerOptions.Builder()
                    .setBarcodeFormats(
                        Barcode.FORMAT_QR_CODE,
                        Barcode.FORMAT_CODABAR,
                        Barcode.FORMAT_CODE_93,
                        Barcode.FORMAT_CODE_39,
                        Barcode.FORMAT_CODE_128,
                        Barcode.FORMAT_EAN_8,
                        Barcode.FORMAT_EAN_13,
                        Barcode.FORMAT_AZTEC
                    ).build()
                //Initialize the barcode scanner client with the configured options
                val barcodeScanner = BarcodeScanning.getClient(options)
                cameraController.setImageAnalysisAnalyzer(
                    ContextCompat.getMainExecutor(ctx), // Use the main executor
                    MlKitAnalyzer(
                        listOf(barcodeScanner), // Pass the barcode scanner
                        ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED, // Use view-referenced coordinates
                        ContextCompat.getMainExecutor(ctx) // Use the main executor
                    ){
                        result  ->
                        // Process the barcode scanning results
                        val barcodeResults = result?.getValue(barcodeScanner)
                        if (!barcodeResults.isNullOrEmpty()) {
                            val value = barcodeResults.first().rawValue
                            if (value != null && value != barcode) {
                                barcode = value
                                boundingRect = barcodeResults.first().boundingBox
                                Log.d("ScanCode", "QR Code detected: $barcode")
                            }
                        }
                    }
                )
                // Bind the camera controller to the lifecycle owner
                cameraController.bindToLifecycle(lifecycleOwner)
                // Set the camera controller for the PreviewView
                this.controller = cameraController
            }
        }
    )
    // If a QR/barcode has been detected, trigger the callback
    LaunchedEffect(barcode) {
        barcode?.let { onQrCodeDetected(it) }
    }
    // Draw a rectangle around the detected barcode
        DrawRectangle(rect = boundingRect)

}
@Composable
fun DrawRectangle(rect: Rect?){
    // Convert the Android Rect to a Compose Rect
    val composeRect = rect?.toComposeRect()

    // Draw the rectangle on a Canvas if the rect is not null
    composeRect?.let {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                color = androidx.compose.ui.graphics.Color.Green ,
                topLeft = Offset(it.left , it.top) ,
                size = Size(it.width , it.height) ,
                style = Stroke(width = 5f)
            )
        }
    }
}