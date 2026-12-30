package com.gesturex

import android.content.Context
import android.graphics.Bitmap
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Runs MediaPipe locally on CameraX frames. No camera frames are uploaded or saved.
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
        try {
            if (isClosed.get()) return
            val bitmap: Bitmap = image.toBitmap()
            val mpImage = BitmapImageBuilder(bitmap).build()
            val result: HandLandmarkerResult =
                landmarker.detectForVideo(mpImage, image.imageInfo.timestamp / 1_000_000)
            val label = result.landmarks().firstOrNull()
                ?.let(GestureClassifier::classify)
                ?: "No hand detected"
            onResult(label)
            mpImage.close()
            if (bitmap != image.toBitmap()) {
                // CameraX owns the ImageProxy; the converted bitmap is temporary.
                bitmap.recycle()
            }
        } catch (_: Exception) {
            onResult("Detection unavailable")
        } finally {
            image.close()
        }
    }

    override fun close() {
        if (isClosed.compareAndSet(false, true)) {
            landmarker.close()
        }
    }
}
