package com.gesturex

import com.google.mediapipe.tasks.components.containers.NormalizedLandmark

/**
 * Small, explainable starter classifier.
 * Uses the four non-thumb fingers and normalized image coordinates.
 */
object GestureClassifier {
    fun classify(landmarks: List<NormalizedLandmark>): String {
        if (landmarks.size < 21) return "Hand detected"

        val fingerPairs = listOf(
            8 to 6,   // index tip / PIP
            12 to 10, // middle
            16 to 14, // ring
            20 to 18  // little
        )
        val extendedCount = fingerPairs.count { (tip, pip) ->
            landmarks[tip].y() < landmarks[pip].y()
        }

        return when (extendedCount) {
            4 -> "Open palm"
            0 -> "Closed fist"
            else -> "Hand detected"
        }
    }
}
