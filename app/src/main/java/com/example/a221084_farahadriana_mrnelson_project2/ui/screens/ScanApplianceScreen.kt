package com.example.a221084_farahadriana_mrnelson_project2.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.Executors

@Composable
fun ScanApplianceScreen(
    onBack: () -> Unit,
    onWattageDetected: (String, Int) -> Unit  // passes (detectedText, wattage) back to caller
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Permission state
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    // Launcher to request camera permission at runtime
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    // UI state
    var detectedText by remember { mutableStateOf("Point camera at appliance label...") }
    var detectedWattage by remember { mutableStateOf<Int?>(null) }
    var isScanning by remember { mutableStateOf(true) }  // stop scanning after we find a wattage

    // Request permission if not granted
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 4.dp, vertical = 8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground)
            }
            Text("Scan Appliance Label", style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(start = 8.dp))
        }

        if (!hasCameraPermission) {
            // Permission denied state
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)) {
                    Text("📷", style = MaterialTheme.typography.displayLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Camera permission is required to scan appliance labels.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                        Text("Grant Permission")
                    }
                }
            }
        } else {
            //Camera Preview
            Box(modifier = Modifier
                .fillMaxWidth()
                .weight(1f)) {

                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val cameraExecutor = Executors.newSingleThreadExecutor()

                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()

                            // Preview use case — shows what the camera sees
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }

                            // ImageAnalysis use case — processes frames for ML Kit
                            val imageAnalyzer = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                                .also { analysis ->
                                    analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                                        // Only scan if we haven't found a wattage yet
                                        if (isScanning) {
                                            processImage(
                                                imageProxy = imageProxy,
                                                onTextDetected = { text ->
                                                    detectedText = text
                                                    // Try to extract wattage number from text
                                                    val watt = extractWattage(text)
                                                    if (watt != null) {
                                                        detectedWattage = watt
                                                        isScanning = false  // stop scanning
                                                    }
                                                }
                                            )
                                        } else {
                                            imageProxy.close()
                                        }
                                    }
                                }

                            try {
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    imageAnalyzer
                                )
                            } catch (e: Exception) {
                                Log.e("ScanScreen", "Camera binding failed", e)
                            }
                        }, ContextCompat.getMainExecutor(ctx))

                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Scanning overlay — guides user where to point the camera
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.1f)),
                ) {
                    // Corner markers to indicate scan area
                    Text("Align label here", style = MaterialTheme.typography.labelSmall,
                        color = Color.White, modifier = Modifier.align(Alignment.Center),
                        textAlign = TextAlign.Center)
                }
            }

            // Result panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(20.dp)
            ) {
                if (detectedWattage != null) {
                    // Wattage found!
                    Text("✓ Wattage detected!", style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                        textAlign = TextAlign.Center, fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${detectedWattage}W", style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                // Reset — try scanning again
                                detectedWattage = null
                                isScanning = true
                                detectedText = "Point camera at appliance label..."
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Rescan") }
                        Button(
                            onClick = {
                                // Pass wattage back to navigation, go to Add Appliance
                                onWattageDetected(detectedText, detectedWattage!!)
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Use this wattage") }
                    }
                } else {
                    // Still scanning
                    Text("Scanning for wattage...", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    // Show raw detected text for debugging / demonstration
                    if (detectedText.isNotEmpty() && detectedText != "Point camera at appliance label...") {
                        Text("Detected: $detectedText",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            maxLines = 3)
                    }
                }
            }
        }
    }
}

// ML Kit text recognition
@androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
private fun processImage(
    imageProxy: ImageProxy,
    onTextDetected: (String) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage != null) {
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        // ML Kit Text Recognition
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                onTextDetected(visionText.text)
            }
            .addOnFailureListener {
                // Silently ignore frame failures — next frame will be processed
            }
            .addOnCompleteListener {
                imageProxy.close()  // must close proxy or camera freezes
            }
    } else {
        imageProxy.close()
    }
}

// Wattage extractor
// Looks for patterns like "1500W", "1500 W", "1.5kW" in the detected text
// Returns null if no wattage pattern is found
fun extractWattage(text: String): Int? {
    // Pattern 1: "1500W" or "1500 W" or "1500w"
    val wattPattern = Regex("""(\d{1,5})\s*[Ww](?![Hh])""")
    val wattMatch = wattPattern.find(text)
    if (wattMatch != null) {
        return wattMatch.groupValues[1].toIntOrNull()
    }

    // Pattern 2: "1.5kW" or "1.5 kW" or "1.5KW"
    val kwPattern = Regex("""(\d+\.?\d*)\s*[Kk][Ww]""")
    val kwMatch = kwPattern.find(text)
    if (kwMatch != null) {
        val kw = kwMatch.groupValues[1].toDoubleOrNull() ?: return null
        return (kw * 1000).toInt()
    }

    return null
}