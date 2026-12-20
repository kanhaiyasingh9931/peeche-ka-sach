package com.cozybitsksr.peechekasach.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FlashlightOff
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.cozybitsksr.peechekasach.data.OcrWrapper
import com.cozybitsksr.peechekasach.data.OpenFoodFactsClient
import com.cozybitsksr.peechekasach.domain.NutritionParser
import com.cozybitsksr.peechekasach.domain.ParsedLabel
import com.cozybitsksr.peechekasach.ui.theme.BrandForest
import kotlinx.coroutines.launch
import java.nio.ByteBuffer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    isBarcodeMode: Boolean,
    lang: String,
    onBack: () -> Unit,
    onParsedReady: (ParsedLabel) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasCamPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var torchOn by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var camera by remember { mutableStateOf<Camera?>(null) }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCamPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCamPermission) {
            permLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busy = true
            statusMsg = if (lang == "hi") "लेबल पढ़ा जा रहा है..." else "Reading label offline..."
            val text = OcrWrapper.recognizeLabelText(context, uri)
            val parsed = NutritionParser.parse(text)
            busy = false
            onParsedReady(parsed)
        }
    }

    fun handleBitmap(bmp: Bitmap) {
        scope.launch {
            busy = true
            if (isBarcodeMode) {
                statusMsg = if (lang == "hi") "बारकोड स्कैन हो रहा है..." else "Scanning barcode..."
                val code = OcrWrapper.scanBarcode(bmp)
                if (code != null) {
                    statusMsg = if (lang == "hi") "बारकोड मिला ($code), डेटा देख रहे हैं..." else "Barcode $code found, checking Open Food Facts..."
                    val offHit = OpenFoodFactsClient.lookupBarcode(code)
                    if (offHit != null) {
                        busy = false
                        onParsedReady(offHit)
                        return@launch
                    }
                    statusMsg = if (lang == "hi") "डेटाबेस में नहीं मिला — अब लेबल की फोटो लें" else "Not in Open Food Facts — reading label text instead"
                }
            } else {
                statusMsg = if (lang == "hi") "ऑफलाइन OCR से लेबल पढ़ा जा रहा है..." else "Reading label offline..."
            }
            val text = OcrWrapper.recognizeLabelText(bmp)
            val parsed = NutritionParser.parse(text)
            busy = false
            onParsedReady(parsed)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isBarcodeMode) {
                            if (lang == "hi") "बारकोड स्कैन" else "Scan Barcode"
                        } else {
                            if (lang == "hi") "पैकेट के पीछे की फोटो लें" else "Scan Packet Label"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            torchOn = !torchOn
                            camera?.cameraControl?.enableTorch(torchOn)
                        }
                    ) {
                        Icon(
                            imageVector = if (torchOn) Icons.Outlined.FlashlightOn else Icons.Outlined.FlashlightOff,
                            contentDescription = "Torch",
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                if (hasCamPermission) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            val previewView = PreviewView(ctx)
                            val future = ProcessCameraProvider.getInstance(ctx)
                            future.addListener({
                                val provider = future.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                val cap = ImageCapture.Builder()
                                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                    .build()
                                imageCapture = cap
                                provider.unbindAll()
                                camera = provider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    cap,
                                )
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        },
                    )
                    // Guide frame
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.86f)
                            .height(260.dp)
                            .border(
                                BorderStroke(2.dp, Color.White.copy(alpha = 0.85f)),
                                RoundedCornerShape(16.dp),
                            ),
                    )
                    Text(
                        text = if (lang == "hi") {
                            "पीछे वाला न्यूट्रिशन और सामग्री वाला हिस्सा फ्रेम में रखें"
                        } else {
                            "Place the back nutrition & ingredients inside the frame"
                        },
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 18.dp, start = 16.dp, end = 16.dp)
                            .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                } else {
                    Text(
                        text = if (lang == "hi") {
                            "कैमरा अनुमति दें या नीचे गैलरी / मैन्युअल चुनें"
                        } else {
                            "Grant camera permission or pick from gallery / manual entry below"
                        },
                        color = Color.White,
                        modifier = Modifier.padding(24.dp),
                    )
                }

                if (busy) {
                    Column(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(color = Color.White)
                        Text(
                            text = statusMsg ?: "",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    enabled = hasCamPermission && !busy && imageCapture != null,
                    onClick = {
                        val cap = imageCapture ?: return@Button
                        busy = true
                        cap.takePicture(
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageCapturedCallback() {
                                override fun onCaptureSuccess(image: ImageProxy) {
                                    val bmp = imageProxyToBitmap(image)
                                    image.close()
                                    if (bmp != null) {
                                        handleBitmap(bmp)
                                    } else {
                                        busy = false
                                        onParsedReady(NutritionParser.parse(""))
                                    }
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    busy = false
                                    statusMsg = exception.message
                                }
                            },
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandForest),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Icon(Icons.Outlined.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (lang == "hi") "फोटो खींचें और पढ़ें" else "Capture & Read")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        enabled = !busy,
                        onClick = {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == "hi") "गैलरी" else "Gallery")
                    }

                    OutlinedButton(
                        enabled = !busy,
                        onClick = { onParsedReady(NutritionParser.parse("")) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == "hi") "खुद भरें" else "Manual")
                    }
                }
            }
        }
    }
}

private fun imageProxyToBitmap(image: ImageProxy): Bitmap? {
    val buffer: ByteBuffer = image.planes.firstOrNull()?.buffer ?: return null
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
    val rotation = image.imageInfo.rotationDegrees
    if (rotation == 0) return raw
    val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
    return Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
}
