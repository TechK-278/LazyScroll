package com.lazyscroll.app.optional.headgesture

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions

/**
 * Isolated, on-device head tilt analyzer using CameraX + bundled ML Kit Face Detection.
 *
 * Privacy & safety guarantees:
 * - Processes frames purely in memory and immediately closes every ImageProxy.
 * - Never records, saves, caches, or uploads camera images.
 * - Uses neutral-position reset + cooldown to prevent accidental repeated triggers.
 * - Runs only inside an explicit user-started session with a visible camera indicator.
 */
class HeadGestureAnalyzer(
    private val sensitivityProvider: () -> Float,
    private val cooldownMsProvider: () -> Long,
    private val onStateUpdate: (angleDeg: Float, isNeutral: Boolean, faceDetected: Boolean) -> Unit,
    private val onTiltTriggered: (tiltRight: Boolean) -> Unit
) : ImageAnalysis.Analyzer {

    private val detector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
            .setMinFaceSize(0.25f)
            .build()
    )

    @Volatile
    private var isClosed: Boolean = false

    private var neutralOffsetDeg: Float = 0f
    private var lastAngleDeg: Float = 0f
    private var lastTriggerMs: Long = 0L
    private var waitingForNeutral: Boolean = false

    fun calibrateNeutral() {
        neutralOffsetDeg = lastAngleDeg
        waitingForNeutral = false
    }

    fun close() {
        isClosed = true
        neutralOffsetDeg = 0f
        lastAngleDeg = 0f
        waitingForNeutral = false
        runCatching { detector.close() }
    }

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (isClosed || mediaImage == null) {
            imageProxy.close()
            return
        }

        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        detector.process(image)
            .addOnSuccessListener { faces ->
                val face = faces.firstOrNull()
                if (face == null) {
                    onStateUpdate(0f, true, false)
                    return@addOnSuccessListener
                }

                // headEulerAngleZ measures sideways head tilt (roll)
                val rawAngle = face.headEulerAngleZ
                lastAngleDeg = rawAngle
                val relativeAngle = rawAngle - neutralOffsetDeg

                // Sensitivity 0.2..1.0 maps trigger threshold from 24° down to 10°
                val sensitivity = sensitivityProvider().coerceIn(0.2f, 1.0f)
                val triggerThresholdDeg = 24f - (sensitivity * 14f)
                val neutralThresholdDeg = triggerThresholdDeg * 0.45f

                val isNeutral = kotlin.math.abs(relativeAngle) <= neutralThresholdDeg
                if (isNeutral) {
                    waitingForNeutral = false
                }

                onStateUpdate(relativeAngle, isNeutral, true)

                val now = System.currentTimeMillis()
                val cooldown = cooldownMsProvider()
                if (!waitingForNeutral &&
                    kotlin.math.abs(relativeAngle) >= triggerThresholdDeg &&
                    (now - lastTriggerMs) >= cooldown
                ) {
                    waitingForNeutral = true
                    lastTriggerMs = now
                    // Front camera mirroring: tilt head right corresponds to negative Z angle
                    onTiltTriggered(relativeAngle < 0f)
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }
}
