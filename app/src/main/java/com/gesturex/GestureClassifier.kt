package com.gesturex

import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import kotlin.math.hypot

/** Pose classifier built from MediaPipe's 21 normalized hand landmarks. */
object GestureClassifier {
    fun classify(landmarks: List<NormalizedLandmark>): String {
        if (landmarks.size < 21) return "Hand detected"
        fun up(tip: Int, pip: Int) = landmarks[tip].y() < landmarks[pip].y()
        val indexUp = up(8, 6)
        val indexDown = landmarks[8].y() > landmarks[6].y()
        val middleUp = up(12, 10)
        val ringUp = up(16, 14)
        val littleUp = up(20, 18)
        val otherFingersCurled = !middleUp && !ringUp && !littleUp
        val wrist = landmarks[0]
        val thumbTip = landmarks[4]
        val indexMcp = landmarks[5]
        val palmScale = distance(wrist.x(), wrist.y(), landmarks[9].x(), landmarks[9].y()).coerceAtLeast(0.001f)
        val thumbSpread = distance(thumbTip.x(), thumbTip.y(), indexMcp.x(), indexMcp.y()) / palmScale
        val thumbExtended = thumbSpread > 0.62f
        val thumbUp = thumbExtended && thumbTip.y() < landmarks[3].y()
        val thumbDown = thumbExtended && thumbTip.y() > landmarks[3].y()
        return when {
            indexUp && middleUp && ringUp && littleUp -> "Open palm"
            indexUp && middleUp && !ringUp && !littleUp -> "Peace sign"
            indexUp && otherFingersCurled -> "Pointing up"
            indexDown && otherFingersCurled -> "Pointing down"
            !indexUp && otherFingersCurled && thumbUp -> "Thumbs up"
            !indexUp && otherFingersCurled && thumbDown -> "Thumbs down"
            !indexUp && !middleUp && !ringUp && !littleUp -> "Closed fist"
            else -> "Hand detected"
        }
    }
    private fun distance(x1: Float, y1: Float, x2: Float, y2: Float): Float =
        hypot(x1 - x2, y1 - y2)
}
