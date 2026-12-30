package com.gesturex

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.lifecycle.LifecycleService
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import java.util.concurrent.Executors

/**
 * User-started camera foreground service. It is started while the activity is visible,
 * and keeps tracking active while the user switches apps.
 */
class HandTrackingService : LifecycleService() {
    private val executor by lazy { Executors.newSingleThreadExecutor() }
    private var analyzer: HandLandmarkerAnalyzer? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        if (intent?.action == ACTION_STOP) {
            stopTracking()
            stopSelf()
            return START_NOT_STICKY
        }
        if (intent?.action == ACTION_START) startTracking()
        return START_NOT_STICKY
    }

    private fun startTracking() {
        val notification = createNotification()
        if (Build.VERSION.SDK_INT >=  Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            if (isDestroyed) return@addListener
            val provider = providerFuture.get()
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
            analyzer?.close()
            analyzer = HandLandmarkerAnalyzer(this, { label ->
                GestureAccessibilityService.setTrackingStatus(label)
            }, { x, y, pinch ->
                // Front camera preview is mirrored for the user; mirror X for screen mapping.
                GestureAccessibilityService.updatePointer(1f - x, y, pinch)
            })
            analysis.setAnalyzer(executor, analyzer!!)
            try {
                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, analysis)
            } catch (_: Exception) {
                GestureAccessibilityService.setTrackingStatus("Camera could not start")
                stopTracking()
                stopSelf()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun stopTracking() {
        runCatching { ProcessCameraProvider.getInstance(this).get().unbindAll() }
        analyzer?.close()
        analyzer = null
        GestureAccessibilityService.hidePointer()
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    private fun createNotification(): Notification {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(
            CHANNEL_ID, "GestureX live tracking", NotificationManager.IMPORTANCE_LOW
        ))
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentTitle("GestureX is tracking your hand")
            .setContentText("Tap Stop in GestureX to end camera tracking.")
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        stopTracking()
        executor.shutdown()
        super.onDestroy()
    }

    override fun onBind(intent: Intent): IBinder? = super.onBind(intent)

    companion object {
        const val ACTION_START = "com.gesturex.action.START_TRACKING"
        const val ACTION_STOP = "com.gesturex.action.STOP_TRACKING"
        private const val CHANNEL_ID = "gesturex_tracking"
        private const val NOTIFICATION_ID = 42
    }
}
