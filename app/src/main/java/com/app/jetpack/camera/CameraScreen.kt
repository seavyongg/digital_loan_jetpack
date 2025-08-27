package com.app.jetpack.camera

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.view.PreviewView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.net.toFile
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.app.jetpack.qrcode.ScanCode
import com.app.jetpack.ui.theme.JetpackTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import kotlinx.coroutines.launch
import java.io.File

class CameraScreen: ComponentActivity() {
    override fun onCreate(savedInstanceState : Bundle?) {
        super.onCreate(savedInstanceState)
        setContent{
            Scaffold(
                modifier = Modifier.fillMaxSize()
            ) {
                innerPadding ->
                WithPermission(
                    modifier = Modifier.padding(innerPadding),
                    permission = Manifest.permission.CAMERA
                ) {
                    JetpackTheme {
                        MainScreen()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(){
    var scannedResult by remember { mutableStateOf("") }
    var showSheet by remember { mutableStateOf(false) }
    var showCamera by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState( skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    Box(modifier = Modifier.fillMaxSize()){
        Button(
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.Center) ,
            onClick = {
                showSheet = true
                coroutineScope.launch {
                    sheetState.show()
                }
            }
        ) {
            Text(text = "Select Image")
        }
    }

    if(showSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                coroutineScope.launch {
                    sheetState.hide()
                }.invokeOnCompletion{
                    if (!sheetState.isVisible) showSheet = false
                }
            },
            sheetState = sheetState,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Bottom

            ) {
                ListItem(
                    headlineContent = { Text("Pick Image from Gallery") } ,
                    modifier = Modifier.clickable {
                        coroutineScope.launch {
                            sheetState.hide()
                        }
                        showSheet = false
                        galleryLauncher.launch("image/*")
                    }
                )
                ListItem(
                    headlineContent = { Text("Open Camera") } ,
                    modifier = Modifier.clickable {
                        coroutineScope.launch {
                            sheetState.hide()
                        }
                        showSheet = false
                        showCamera = true
                    }
                )
            }
        }
    }
    if (showCamera) {
        CameraAppScreen(
            onQrCodeDetected = {result ->
                scannedResult = result
                showCamera = false
            } ,
            onClose = {
                showCamera = false
            }
        )
    }else{
        ResultScreen(barcode = scannedResult)
    }
}
@OptIn(ExperimentalMaterial3Api::class , ExperimentalPermissionsApi::class)
@Composable
fun CameraAppScreen(
    onQrCodeDetected : (String) -> Unit,
    onClose : () -> Unit,
) {
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var previousLensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var zoomLevel by remember { mutableFloatStateOf(0.0f) }
    val imageCaptureUseCase = remember { ImageCapture.Builder().build() }
    val localContext = LocalContext.current
    var flashEnabled by remember { mutableStateOf(false) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var qrCodeMode by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }
    var cameraInitialized by remember {
        mutableStateOf(false)
    }
    // Only allow lens switch in camera mode
    val onSwitchLens = {
        if (!qrCodeMode) {
            lensFacing = if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
                CameraSelector.LENS_FACING_BACK
            } else {
                CameraSelector.LENS_FACING_FRONT
            }
            previousLensFacing = lensFacing
        }
    }

    // Toggle QR code mode and handle lens state
    val onToggleQrMode = {
        if (!qrCodeMode) {
            previousLensFacing = lensFacing
            lensFacing = CameraSelector.LENS_FACING_BACK
        } else {
            lensFacing = previousLensFacing
        }
        qrCodeMode = !qrCodeMode
    }
    LaunchedEffect(qrCodeMode, cameraInitialized) {
        if(!cameraInitialized){
            val provider = ProcessCameraProvider.getInstance(localContext).get()
            provider.unbindAll()
            cameraInitialized = true
        }
    }
    // launch effect for qrcodemode change to unbind all use cases
    Scaffold(
        modifier = Modifier.fillMaxSize() ,
        topBar = {
            TopAppBar(
                title = { Text("Camera", color = Color.White) },
                modifier = Modifier.fillMaxWidth(),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                navigationIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack ,
                        contentDescription = "Back" ,
                        modifier = Modifier
                            .padding(8.dp)
                    )
                }
            )
        } ,
        bottomBar = {
            BottomAppBar(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(8.dp),
                containerColor = Color.Black,
                contentColor = Color.White,
                tonalElevation = 8.dp,
            ) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ){
                        Button(
                            modifier = Modifier.weight(1f) ,
                            colors = buttonColors(
                                containerColor = Color.Transparent
                            )
                            ,
                            onClick = {
                                onSwitchLens()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Cached,
                                contentDescription = ""
                            )
                        }
                        Button(
                            modifier = Modifier.weight(1f),
                            colors = buttonColors(
                                containerColor = Color.Transparent
                            ),
                            onClick = {
                                val outputFileOptions = ImageCapture.OutputFileOptions.Builder(
                                    File(
                                        localContext.cacheDir ,
                                        "image.jpg"
                                    )
                                ).build()
                                val callback = object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(outputFileResults : ImageCapture.OutputFileResults) {
                                        outputFileResults.savedUri?.shareAsImage(localContext)
                                        Log.d("CameraAppScreen" , "Image Saved: ${outputFileResults.savedUri}")
                                    }

                                    override fun onError(exception : ImageCaptureException) {
                                    }
                                }
                                imageCaptureUseCase.takePicture(
                                    outputFileOptions ,
                                    ContextCompat.getMainExecutor(localContext) ,
                                    callback
                                )
                            }) {
                            Icon(imageVector = Icons.Filled.CameraAlt, contentDescription = "" )
                        }
                        Button (
                            modifier = Modifier.weight(1f),
                            colors = buttonColors(
                                containerColor = Color.Transparent
                            ),
                            onClick = {
                                galleryLauncher.launch("image/*")
                            }) {
                            Icon(imageVector = Icons.Filled.Image, contentDescription = "" )
                        }
                    }
                }
        },
        content = {
            innerPadding ->
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                if (!qrCodeMode) {
                    CameraScreen(
                        lensFacing = lensFacing ,
                        zoomLevel = zoomLevel ,
                        imageCaptureUseCase = imageCaptureUseCase ,
                        flashMode = flashEnabled ,
                    )
                } else {
                    ScanCode(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        lifecycleOwner = lifecycleOwner ,
                        onQrCodeDetected = { value ->
                            onQrCodeDetected(value)
                        }
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(innerPadding)
                ) {

                    Button(
                        modifier = Modifier
                            .padding(8.dp) ,
                        onClick = {
                            onToggleQrMode()
                        } ,
                        shape = RoundedCornerShape(50.dp) ,
                        colors = buttonColors(
                            containerColor = Color.Transparent
                        )
                    ) {
                        if (qrCodeMode) {
                            Text(text = "Photo")
                        } else {
                            Text(text = "QR Code")
                        }
                    }
                    Button(
                        modifier = Modifier
                            .padding(8.dp) ,
                        onClick = {
                            flashEnabled = ! flashEnabled
                        } ,
                        shape = RoundedCornerShape(50.dp) ,
                        colors = buttonColors(
                            containerColor = Color.Transparent
                        )
                    ) {
                        if (flashEnabled) {
                            Icon(imageVector = Icons.Filled.FlashOn , contentDescription = "")
                        } else {
                            Icon(imageVector = Icons.Filled.FlashOff , contentDescription = "")
                        }
                    }
                }
            }
        }
    )
    LaunchedEffect(qrCodeMode) {
        val provider = ProcessCameraProvider.getInstance(localContext).get()
        provider.unbindAll()
        if (qrCodeMode) {
            Toast.makeText(localContext, "QR Code Mode", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(localContext, "Photo Mode", Toast.LENGTH_SHORT).show()
        }

    }
}

@Preview(showBackground = true)
@Composable
fun PhotoPicker(
    modifier : Modifier = Modifier
){
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        // Handle the selected image URI
    }
    Button(onClick = { galleryLauncher.launch("image/*") }) {
        Text(text = "Pick Photo")
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        content = {
            innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {

            }
        }
    )
}
@Composable
fun CameraScreen(
    modifier : Modifier = Modifier,
    lensFacing: Int,
    zoomLevel: Float,
    imageCaptureUseCase: ImageCapture,
    flashMode : Boolean
){
    val previewUseCase = remember { androidx.camera.core.Preview.Builder().build() }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null)}
    var cameraControl by remember { mutableStateOf<CameraControl?>(null) }

    val localContext = LocalContext.current

    fun rebindCameraProvider(
    ){
        cameraProvider?.let {
            cameraProvider ->
            val cameraSelector = CameraSelector.Builder()
                .requireLensFacing(lensFacing)
                .build()
            cameraProvider.unbindAll()
            val camera = cameraProvider.bindToLifecycle(
                localContext as LifecycleOwner,
                cameraSelector,
                previewUseCase,
                imageCaptureUseCase
            )
            cameraControl = camera.cameraControl
        }
    }
    LaunchedEffect(
        flashMode
    ) {
        imageCaptureUseCase.flashMode = if (flashMode) {
            ImageCapture.FLASH_MODE_ON
        } else {
            ImageCapture.FLASH_MODE_OFF
        }
    }
    LaunchedEffect(Unit) {
        cameraProvider = ProcessCameraProvider.awaitInstance(localContext)
        rebindCameraProvider()
    }
    LaunchedEffect(lensFacing) {
        rebindCameraProvider()
    }
    LaunchedEffect(zoomLevel) {
        cameraControl?.setLinearZoom(zoomLevel)
    }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            PreviewView(context).also {
                previewUseCase.surfaceProvider = it.surfaceProvider
                rebindCameraProvider()
            }
        }
    )
}
fun Uri.shareAsImage(context: Context){
    val contentUri = FileProvider.getUriForFile(context, context.applicationContext.packageName + ".provider", this.toFile() )
    val shareIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_STREAM, contentUri)
        type = "image/jpeg"
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(shareIntent, null))

}

@Composable
fun ResultScreen(
    barcode : String
){
    val uriHandler = LocalUriHandler.current
    val isUrl = Patterns.WEB_URL.matcher(barcode).matches()
    if(isUrl){
        ClickableText(
            text = AnnotatedString(barcode),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            onClick = {
                uriHandler.openUri(barcode)
            })
    }else{
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Text(text = barcode, modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp),
                color = Color.Blue,
                 textDecoration = TextDecoration.Underline
            )
        }
    }
}
