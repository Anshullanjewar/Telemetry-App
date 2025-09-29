package com.example.telemetrylab.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.session.PlaybackState.ACTION_STOP
import android.os.Build
import android.os.IBinder
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat.stopForeground
import androidx.core.content.ContextCompat.getSystemService
import com.example.telemetrylab.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class TelemetryService : Service(){
    private val serviceScope = CoroutineScope(Dispatchers.Default)

    private var computeJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val computeLoad = intent.getIntExtra(EXTRA_COMPUTE_LOAD, 2)
                startTelemetry(computeLoad)
            }
            ACTION_STOP -> stopTelemetry()
        }
        return START_NOT_STICKY
    }

    private fun startTelemetry(computeLoad: Int) {
        // Create notification channel
        createNotificationChannel()

        val notification = createNotification("Computing telemetry data...")
        startForeground(NOTIFICATION_ID, notification)

        // In a real app, you would start your computation here
        // For now, we'll just update the notification to show it's running
        computeJob = serviceScope.launch {
            // Simulate service doing work
            val updateNotification = serviceScope.launch {
                var counter = 0
                while (true) {
                    updateNotification("Computing... Frames: ${counter++}")
                    kotlinx.coroutines.delay(1000)
                }
            }
        }
    }

    private fun stopTelemetry() {
        computeJob?.cancel()
        stopForeground(true)
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Telemetry Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows when telemetry computation is running"
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(content: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Telemetry Lab")
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setOngoing(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    private fun updateNotification(content: String) {
        val notification = createNotification(content)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        const val ACTION_START = "ACTION_START_TELEMETRY"
        const val ACTION_STOP = "ACTION_STOP_TELEMETRY"
        const val EXTRA_COMPUTE_LOAD = "EXTRA_COMPUTE_LOAD"

        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "telemetry_service_channel"

        @RequiresApi(Build.VERSION_CODES.O)
        fun startService(context: Context, computeLoad: Int) {
            val intent = Intent(context, TelemetryService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_COMPUTE_LOAD, computeLoad)
            }
            context.startForegroundService(intent)
        }

        fun stopService(context: Context) {
            val intent = Intent(context, TelemetryService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}