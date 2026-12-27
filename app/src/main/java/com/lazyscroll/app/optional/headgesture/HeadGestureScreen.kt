package com.lazyscroll.app.optional.headgesture

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.ui.components.ScreenTopBar
import com.lazyscroll.app.ui.components.SectionCard
import com.lazyscroll.app.ui.components.SettingsToggleRow
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens
import java.util.concurrent.Executors
import kotlin.math.roundToInt

/**
 * Isolated experimental screen for on-device Head Gesture Control (CameraX + ML Kit).
 *
 * Because Android restricts silent/background camera access across third-party apps
 * (especially on Android 14+), this feature runs strictly as an explicit, user-started
 * foreground session with a visible camera indicator and in-app calibration demo.
 */
@Composable
fun HeadGestureScreen(
    settings: LazyScrollSettings,
    onSensitivityChange: (Float) -> Unit,
    onCooldownChange: (Long) -> Unit,
    onReverseChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var sessionRunning by remember { mutableStateOf(false) }
    var headAngleDeg by remember { mutableFloatStateOf(0f) }
    var isNeutral by remember { mutableStateOf(true) }
    var faceDetected by remember { mutableStateOf(false) }
    var demoCardIndex by remember { mutableIntStateOf(1) }
    var lastTriggerLabel by remember { mutableStateOf("Waiting for head tilt") }
    var activeCameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    val latestSensitivity by rememberUpdatedState(settings.headGestureSensitivity)
    val latestCooldown by rememberUpdatedState(settings.headGestureCooldownMs)
    val latestReverse by rememberUpdatedState(settings.headGestureReverse)

    val analyzer = remember {
        HeadGestureAnalyzer(
            sensitivityProvider = { latestSensitivity },
            cooldownMsProvider = { latestCooldown },
            onStateUpdate = { angle, neutral, detected ->
                headAngleDeg = angle
                isNeutral = neutral
                faceDetected = detected
            },
            onTiltTriggered = { tiltRight ->
                val goNext = if (latestReverse) !tiltRight else tiltRight
                if (goNext) {
                    demoCardIndex = (demoCardIndex % 10) + 1
                    lastTriggerLabel = if (tiltRight) "Tilt Right → Next (#$demoCardIndex)" else "Tilt Left → Next (#$demoCardIndex)"
                } else {
                    demoCardIndex = if (demoCardIndex <= 1) 10 else demoCardIndex - 1
                    lastTriggerLabel = if (tiltRight) "Tilt Right → Prev (#$demoCardIndex)" else "Tilt Left → Prev (#$demoCardIndex)"
                }
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) sessionRunning = true
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                sessionRunning = false
                runCatching { activeCameraProvider?.unbindAll() }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sessionRunning = false
            runCatching { activeCameraProvider?.unbindAll() }
            analyzer.close()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ScreenTopBar(
            title = "Head Gesture Control",
            subtitle = "Experimental · In-app on-device demo",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Battery & platform limitation notice
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.warning.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.BatteryAlert, contentDescription = null, tint = colors.warning)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Experimental preview: Continuous front-camera ML increases battery use. Because Android restricts background camera use across other apps, this demo runs strictly while this screen is open. Frames are never saved or uploaded.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                }
            }

            // Camera preview / demo card
            SectionCard {
                if (sessionRunning && hasCameraPermission) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
                        DisposableEffect(cameraExecutor) {
                            onDispose {
                                runCatching { activeCameraProvider?.unbindAll() }
                                cameraExecutor.shutdownNow()
                            }
                        }
                        AndroidView(
                            factory = { ctx ->
                                val previewView = PreviewView(ctx)
                                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                cameraProviderFuture.addListener({
                                    if (!sessionRunning) return@addListener
                                    val cameraProvider = cameraProviderFuture.get()
                                    activeCameraProvider = cameraProvider
                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = previewView.surfaceProvider
                                    }
                                    val imageAnalysis = ImageAnalysis.Builder()
                                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                        .build()
                                        .also { it.setAnalyzer(cameraExecutor, analyzer) }

                                    runCatching {
                                        cameraProvider.unbindAll()
                                        cameraProvider.bindToLifecycle(
                                            lifecycleOwner,
                                            CameraSelector.DEFAULT_FRONT_CAMERA,
                                            preview,
                                            imageAnalysis
                                        )
                                    }
                                }, ContextCompat.getMainExecutor(ctx))
                                previewView
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Visible camera active indicator badge
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp),
                            shape = RoundedCornerShape(999.dp),
                            color = colors.background.copy(alpha = 0.8f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(colors.success)
                                )
                                Text(
                                    text = "Camera active (local only)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textPrimary
                                )
                            }
                        }

                        // Demo card counter overlay
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(10.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = colors.background.copy(alpha = 0.82f)
                        ) {
                            Text(
                                text = "Card $demoCardIndex/10 · ${if (faceDetected) "${headAngleDeg.roundToInt()}°" else "No face"} · ${if (isNeutral) "Neutral" else "Tilted"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.secondaryAccent,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = lastTriggerLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.accent,
                        fontWeight = FontWeight.Medium
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.VideocamOff,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Camera session stopped",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (sessionRunning) {
                                sessionRunning = false
                            } else if (hasCameraPermission) {
                                sessionRunning = true
                            } else {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (sessionRunning) colors.error else colors.accent,
                            contentColor = colors.background
                        )
                    ) {
                        Icon(
                            imageVector = if (sessionRunning) Icons.Rounded.VideocamOff else Icons.Rounded.Videocam,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (sessionRunning) "Stop" else "Start Demo")
                    }
                    OutlinedButton(
                        onClick = { analyzer.calibrateNeutral() },
                        enabled = sessionRunning,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.CenterFocusStrong, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Calibrate")
                    }
                }
            }

            SectionCard {
                Text("Sensitivity: ${(settings.headGestureSensitivity * 100).roundToInt()}%", color = colors.textPrimary)
                Slider(
                    value = settings.headGestureSensitivity,
                    onValueChange = onSensitivityChange,
                    valueRange = 0.2f..1.0f,
                    colors = SliderDefaults.colors(thumbColor = colors.accent, activeTrackColor = colors.accent)
                )
                Text("Cooldown: ${settings.headGestureCooldownMs} ms", color = colors.textPrimary)
                Slider(
                    value = settings.headGestureCooldownMs.toFloat(),
                    onValueChange = { onCooldownChange(it.roundToInt().toLong()) },
                    valueRange = 400f..2500f,
                    colors = SliderDefaults.colors(thumbColor = colors.accent, activeTrackColor = colors.accent)
                )
                SettingsToggleRow(
                    title = "Reverse tilt direction",
                    subtitle = if (settings.headGestureReverse) "Tilt left → Next · Tilt right → Previous" else "Tilt right → Next · Tilt left → Previous",
                    checked = settings.headGestureReverse,
                    onCheckedChange = onReverseChange
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
