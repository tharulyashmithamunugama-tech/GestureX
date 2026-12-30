package com.gesturex

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GestureXApp() }
    }
}

@Composable
private fun GestureXApp() {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val hasCameraPermission = remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val detectedGesture = remember { mutableStateOf("Waiting for camera") }
    val actionStatus = remember { mutableStateOf("Gesture actions are paused") }
    val actionsEnabled = remember { mutableStateOf(false) }
    val showAccessibilityDisclosure = remember { mutableStateOf(false) }
    val gate = remember(context) {
        GestureActionGate(onAction = { gesture ->
            actionStatus.value = "$gesture → ${PhoneActionExecutor.execute(context, gesture)}"
        })
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission.value = granted
        detectedGesture.value = if (granted) "Starting hand detection…" else "Camera permission denied"
    }
    val launchableApps = remember {
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        context.packageManager.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            .filter { it.activityInfo.packageName != context.packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(context.packageManager).toString().lowercase() }
            .take(8)
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text("GestureX", style = MaterialTheme.typography.headlineLarge)
                Text("Front-camera phone controls", style = MaterialTheme.typography.bodyMedium)
                if (hasCameraPermission.value) {
                    CameraPreview(
                        onGestureDetected = {
                            detectedGesture.value = it
                            if (actionsEnabled.value) gate.accept(it) else gate.accept("No hand detected")
                        },
                        modifier = Modifier.fillMaxWidth().height(250.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(250.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant).padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Camera access is needed for hand tracking.")
                            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                                Text("Enable front camera")
                            }
                        }
                    }
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("DETECTED GESTURE", style = MaterialTheme.typography.labelMedium)
                        Text(detectedGesture.value, style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(actionStatus.value, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        actionsEnabled.value = !actionsEnabled.value
                        actionStatus.value = if (actionsEnabled.value) "Gesture actions enabled" else "Gesture actions paused"
                    }) {
                        Text(if (actionsEnabled.value) "Pause actions" else "Enable actions")
                    }
                    Button(onClick = { showAccessibilityDisclosure.value = true }) {
                        Text("Accessibility setup")
                    }
                }
                if (showAccessibilityDisclosure.value) {
                    AlertDialog(
                        onDismissRequest = { showAccessibilityDisclosure.value = false },
                        title = { Text("Why GestureX needs Accessibility") },
                        text = {
                            Text(
                                "GestureX uses Android Accessibility only to perform the screen actions you explicitly trigger with hand gestures, including taps, drag-like movements, scrolling, Home and Back. " +
                                    "It does not retrieve screen text or window content, change security settings, or act on its own. Some protected screens and apps may block gesture control. " +
                                    "Camera frames and hand landmarks are processed on this device and are not uploaded by GestureX. You can decline or disable this service at any time in Android Settings."
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                showAccessibilityDisclosure.value = false
                                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                            }) { Text("Continue to Android settings") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showAccessibilityDisclosure.value = false }) {
                                Text("Not now")
                            }
                        }
                    )
                }
                Text(
                    if (GestureAccessibilityService.isConnected()) "Accessibility connected: scrolling and navigation available"
                    else "Accessibility not enabled: media and volume still work",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        actionStatus.value = if (GestureAccessibilityService.goHome()) "Home requested" else "Enable Accessibility first"
                    }) { Text("Home") }
                    Button(onClick = {
                        actionStatus.value = if (GestureAccessibilityService.goBack()) "Back requested" else "Enable Accessibility first"
                    }) { Text("Back") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        if (!hasCameraPermission.value) permissionLauncher.launch(Manifest.permission.CAMERA)
                        else ContextCompat.startForegroundService(context, Intent(context, HandTrackingService::class.java).setAction(HandTrackingService.ACTION_START))
                    }) { Text("Start finger pointer") }
                    Button(onClick = { context.startService(Intent(context, HandTrackingService::class.java).setAction(HandTrackingService.ACTION_STOP)) }) { Text("Stop pointer") }
                }
                Text("Enable GestureX in Accessibility settings for the floating pointer and touch simulation. Pinch thumb + index to tap; pinch and move for drag-like control.", style = MaterialTheme.typography.bodySmall)
                Text("App shortcuts", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    launchableApps.forEach { info ->
                        Button(onClick = {
                            val launchIntent = context.packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)
                            if (launchIntent != null) context.startActivity(launchIntent)
                        }) {
                            Text(info.loadLabel(context.packageManager).toString().take(14))
                        }
                    }
                }
                Text(
                    "Camera preview runs while this screen is open. When you explicitly start finger tracking, the camera may continue in the background through a visible ongoing notification until you stop tracking. Frames stay on-device. Gesture actions start paused.",
                    style = MaterialTheme.typography.bodySmall
                )
                TextButton(onClick = {
                    uriHandler.openUri("https://tharulyashmithamunugama-tech.github.io/GestureX/privacy-policy.html")
                }) {
                    Text("Privacy policy")
                }
            }
        }
    }
}

@Composable
private fun CameraPreview(
    onGestureDetected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val analyzer = remember(context) {
        runCatching { HandLandmarkerAnalyzer(context, onGestureDetected) }.getOrNull()
    }
    DisposableEffect(analyzer, analysisExecutor) {
        onDispose {
            analyzer?.close()
            analysisExecutor.shutdown()
        }
    }
    AndroidView(
        modifier = modifier.clip(RoundedCornerShape(20.dp)),
        factory = { viewContext ->
            val previewView = PreviewView(viewContext).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            val cameraProviderFuture = ProcessCameraProvider.getInstance(viewContext)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                if (analyzer != null) imageAnalysis.setAnalyzer(analysisExecutor, analyzer)
                else onGestureDetected("Hand model could not be loaded")
                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_FRONT_CAMERA, preview, imageAnalysis)
                } catch (_: Exception) {
                    onGestureDetected("Camera unavailable")
                }
            }, ContextCompat.getMainExecutor(viewContext))
            previewView
        }
    )
}
