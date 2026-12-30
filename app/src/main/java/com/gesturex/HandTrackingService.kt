package com.gesturex

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleService
import java.util.concurrent.Executors

/** Camera foreground service started explicitly while GestureX is visible. */
class HandTrackingService : LifecycleService() {
    private val executor = Executors.newSingleThreadExecutor()
    private var analyzer: HandLandmarkerAnalyzer? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        if (intent?.action == ACTION_STOP) {
            stopCamera()
            stopSelf()
            return START_NOT_STICKY
        }
        if (intent?.action == ACTION_START) startCamera()
        return START_NOT_STICKY
    }

    private fun startCamera() {
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(
            NotificationChannel(CHANNEL, "GestureX tracking", NotificationManager.IMPORTANCE_LOW)
        )
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentTitle("GestureX finger tracking active")
            .setContentText("Stop tracking from GestureX.")
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA)
        } else {
            startForeground(ID, notification)
        }

        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            if (lifecycle.currentState == Lifecycle.State.DESTROYED) return@addListener

            val provider = future.get()
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            analyzer?.close()
            val newAnalyzer = HandLandmarkerAnalyzer(
                this,
                onResult = {},
                onPoint = { x, y, pinch ->
                    GestureAccessibilityService.updatePointer(1f - x, y, pinch)
                }
            )
            analyzer = newAnalyzer
            analysis.setAnalyzer(executor, newAnalyzer)

            try {
                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, analysis)
            } catch (_: Exception) {
                stopCamera()
                stopSelf()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun stopCamera() {
        runCatching { ProcessCameraProvider.getInstance(this).get().unbindAll() }
        analyzer?.close()
        analyzer = null
        GestureAccessibilityService.hidePointer()
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    override fun onDestroy() {
        stopCamera()
        executor.shutdown()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.gesturex.START_TRACKING"
        const val ACTION_STOP = "com.gesturex.STOP_TRACKING"
        private const val CHANNEL = "gesturex_tracking"
        private const val ID = 42
    }
}
