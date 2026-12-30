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
import kotlin.math.hypot

class HandLandmarkerAnalyzer(context: Context, private val onResult: (String) -> Unit,
    private val onPoint: (Float, Float, Float) -> Unit = { _, _, _ -> }) : ImageAnalysis.Analyzer, AutoCloseable {
    private val closed = AtomicBoolean(false)
    private val landmarker: HandLandmarker
    init {
        val options = HandLandmarker.HandLandmarkerOptions.builder()
            .setBaseOptions(BaseOptions.builder().setModelAssetPath("hand_landmarker.task").build())
            .setRunningMode(RunningMode.VIDEO).setNumHands(1)
            .setMinHandDetectionConfidence(0.55f).setMinHandPresenceConfidence(0.55f)
            .setMinTrackingConfidence(0.55f).build()
        landmarker = HandLandmarker.createFromOptions(context, options)
    }
    override fun analyze(image: ImageProxy) {
        var bitmap: Bitmap? = null
        var mp: MPImage? = null
        try {
            if (closed.get()) return
            bitmap = image.toBitmap()
            mp = BitmapImageBuilder(bitmap!!).build()
            val points = landmarker.detectForVideo(mp!!, image.imageInfo.timestamp / 1_000_000).landmarks().firstOrNull()
            if (points == null) onResult("No hand detected") else {
                onResult(GestureClassifier.classify(points))
                if (points.size >= 21) {
                    val i = points[8]; val t = points[4]; val w = points[0]; val p = points[9]
                    val scale = hypot(w.x()-p.x(), w.y()-p.y()).coerceAtLeast(0.001f)
                    val pinch = hypot(t.x()-i.x(), t.y()-i.y()) / scale
                    onPoint(i.x().coerceIn(0f,1f), i.y().coerceIn(0f,1f), pinch)
                }
            }
        } catch (_: Exception) { onResult("Detection unavailable") }
        finally { mp?.close(); bitmap?.recycle(); image.close() }
    }
    override fun close() { if (closed.compareAndSet(false,true)) landmarker.close() }
}
