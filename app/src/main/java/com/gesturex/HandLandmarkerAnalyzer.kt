package com.gesturex

import android.content.Context
import android.graphics.Bitmap
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Runs MediaPipe locally on CameraX frames. Camera frames are not uploaded or saved.
 */
class HandLandmarkerAnalyzer(
    context: Context,
    private val onResult: (String) -> Unit
) : ImageAnalysis.Analyzer, AutoCloseable {

    private val isClosed = AtomicBoolean(false)
    private val landmarker: HandLandmarker

    init {
        val baseOptions = BaseOptions.builder()
            .setModelAssetPath("hand_landmarker.task")
            .build()
        val options = HandLandmarker.HandLandmarkerOptions.builder()
            .setBaseOptions(baseOptions)
            .setRunningMode(RunningMode.VIDEO)
            .setNumHands(1)
            .setMinHandDetectionConfidence(0.55f)
            .setMinHandPresenceConfidence(0.55f)
            .setMinTrackingConfidence(0.55f)
            .build()
        landmarker = HandLandmarker.createFromOptions(context, options)
    }

    override fun analyze(image: ImageProxy) {
        var bitmap: Bitmap? = null
        var mpImage: MPImage? = null
        try {
            if (isClosed.get()) return
            bitmap = image.toBitmap()
            mpImage = BitmapImageBuilder(bitmap!!).build()
            val result = landmarker.detectForVideo(
                mpImage!!,
                image.imageInfo.timestamp / 1_000_000
            )
            val label = result.landmarks().firstOrNull()
                ?.let(GestureClassifier::classify)
                ?: "No hand detected"
            onResult(label)
        } catch (_: Exception) {
            onResult("Detection unavailable")
        } finally {
            mpImage?.close()
            bitmap?.recycle()
            image.close()
        }
    }

    override fun close() {
        if (isClosed.compareAndSet(false, true)) {
            landmarker.close()
        }
    }
}
