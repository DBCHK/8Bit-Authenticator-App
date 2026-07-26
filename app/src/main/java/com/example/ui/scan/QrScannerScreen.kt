package com.example.ui.scan

import android.Manifest
import android.content.Context
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.audio.RetroAudioEngine
import com.example.ui.components.PixelButton
import com.example.ui.theme.*
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.zxing.*
import com.google.zxing.common.HybridBinarizer
import java.nio.ByteBuffer

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun QrScannerScreen(
    onCodeScanned: (String) -> Unit,
    onManualEntry: () -> Unit,
    onBack: () -> Unit
) {
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("qr_scanner_screen")
            .background(Color.Black)
    ) {
        if (cameraPermissionState.status.isGranted) {
            CameraXPreview(onCodeScanned = { rawCode ->
                RetroAudioEngine.playScan()
                onCodeScanned(rawCode)
            })
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "CAMERA PERMISSION REQUIRED TO SCAN 2FA QR CODES",
                    color = RetroPink,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                PixelButton(onClick = { cameraPermissionState.launchPermissionRequest() }) {
                    Text("GRANT CAMERA PERMISSION", color = Color.Black)
                }
            }
        }

        // 8-Bit Laser Viewfinder Overlay
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val cyan = RetroCyan
            val pink = RetroPink

            Canvas(modifier = Modifier.fillMaxSize()) {
                val boxWidth = 260.dp.toPx()
                val boxHeight = 260.dp.toPx()
                val left = (size.width - boxWidth) / 2f
                val top = (size.height - boxHeight) / 2f

                // Outer Dimming
                drawRect(
                    color = Color.Black.copy(alpha = 0.65f),
                    size = size
                )

                // Laser Viewfinder Cutout
                drawRect(
                    color = Color.Transparent,
                    topLeft = Offset(left, top),
                    size = Size(boxWidth, boxHeight)
                )

                // 8-Bit Glowing Corners
                val stroke = 6.dp.toPx()
                val len = 30.dp.toPx()

                // Top Left
                drawLine(cyan, Offset(left, top), Offset(left + len, top), stroke)
                drawLine(cyan, Offset(left, top), Offset(left, top + len), stroke)

                // Top Right
                drawLine(cyan, Offset(left + boxWidth, top), Offset(left + boxWidth - len, top), stroke)
                drawLine(cyan, Offset(left + boxWidth, top), Offset(left + boxWidth, top + len), stroke)

                // Bottom Left
                drawLine(cyan, Offset(left, top + boxHeight), Offset(left + len, top + boxHeight), stroke)
                drawLine(cyan, Offset(left, top + boxHeight), Offset(left, top + boxHeight - len), stroke)

                // Bottom Right
                drawLine(cyan, Offset(left + boxWidth, top + boxHeight), Offset(left + boxWidth - len, top + boxHeight), stroke)
                drawLine(cyan, Offset(left + boxWidth, top + boxHeight), Offset(left + boxWidth, top + boxHeight - len), stroke)

                // Horizontal Laser Line
                drawLine(pink, Offset(left, top + boxHeight / 2), Offset(left + boxWidth, top + boxHeight / 2), 3f)
            }

            Text(
                text = "ALIGN 2FA QR CODE IN 8-BIT TARGET",
                color = RetroGold,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 160.dp)
                    .background(Color.Black.copy(alpha = 0.8f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        // Top Bar Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PixelButton(onClick = onBack, buttonColor = RetroSurfaceVariant) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = RetroCyan)
            }

            PixelButton(onClick = onManualEntry, buttonColor = RetroCyan) {
                Icon(Icons.Filled.Keyboard, contentDescription = "Manual", tint = Color.Black)
                Spacer(modifier = Modifier.width(6.dp))
                Text("ENTER CODE", color = Color.Black, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

@Composable
private fun CameraXPreview(onCodeScanned: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val previewView = remember { PreviewView(context) }
    var isScanned by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            val reader = MultiFormatReader().apply {
                setHints(mapOf(DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE)))
            }

            imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(context)) { imageProxy ->
                if (!isScanned) {
                    val buffer: ByteBuffer = imageProxy.planes[0].buffer
                    val data = ByteArray(buffer.remaining())
                    buffer.get(data)

                    val source = PlanarYUVLuminanceSource(
                        data, imageProxy.width, imageProxy.height,
                        0, 0, imageProxy.width, imageProxy.height, false
                    )
                    val binaryBitmap = BinaryBitmap(HybridBinarizer(source))

                    try {
                        val result = reader.decodeWithState(binaryBitmap)
                        val text = result.text
                        if (!text.isNull_or_blank() && !isScanned) {
                            isScanned = true
                            onCodeScanned(text)
                        }
                    } catch (_: Exception) {
                    } finally {
                        reader.reset()
                    }
                }
                imageProxy.close()
            }

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalysis
                )
            } catch (_: Exception) {}
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            try {
                val cameraProvider = cameraProviderFuture.get()
                cameraProvider.unbindAll()
            } catch (_: Exception) {}
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}

private fun String?.isNull_or_blank(): Boolean = this == null || this.isBlank()
