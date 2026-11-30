package com.nororoutine.batu.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import com.nororoutine.batu.MainActivity
import com.nororoutine.batu.R
import com.nororoutine.batu.data.PersistentFocusManager

/**
 * Keeps the active focus timer visible and alive while the app is in the background.
 * The actual elapsed time remains timestamp based in PersistentFocusManager, so the
 * notification and the UI always read the same source of truth.
 */
class FocusTimerNotificationService : Service() {

    companion object {
        const val ACTION_START = "com.nororoutine.batu.focus.START"
        const val ACTION_PAUSE = "com.nororoutine.batu.focus.PAUSE"
        const val ACTION_STOP = "com.nororoutine.batu.focus.STOP"
        const val EXTRA_ROUTINE_ID = "focus_routine_id"
        const val EXTRA_ROUTINE_NAME = "focus_routine_name"

        private const val CHANNEL_ID = "focus_timer_channel"
        private const val NOTIFICATION_ID = 4401
        private const val PREFS_NAME = "focus_notification_service_prefs"
        private const val KEY_ROUTINE_ID = "routine_id"
        private const val KEY_ROUTINE_NAME = "routine_name"

        fun start(context: Context, routineId: String, routineName: String) {
            val intent = Intent(context, FocusTimerNotificationService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_ROUTINE_ID, routineId)
                putExtra(EXTRA_ROUTINE_NAME, routineName)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun pause(context: Context) {
            context.startService(Intent(context, FocusTimerNotificationService::class.java).setAction(ACTION_PAUSE))
        }

        fun stop(context: Context) {
            context.startService(Intent(context, FocusTimerNotificationService::class.java).setAction(ACTION_STOP))
        }
    }

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val routineId = intent.getStringExtra(EXTRA_ROUTINE_ID)
                val routineName = intent.getStringExtra(EXTRA_ROUTINE_NAME).orEmpty()
                if (!routineId.isNullOrBlank()) {
                    getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
                        .putString(KEY_ROUTINE_ID, routineId)
                        .putString(KEY_ROUTINE_NAME, routineName)
                        .apply()
                    showRunningNotification(routineId, routineName)
                }
            }
            ACTION_PAUSE -> {
                val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                val routineId = prefs.getString(KEY_ROUTINE_ID, null)
                if (!routineId.isNullOrBlank()) {
                    PersistentFocusManager.pause(this, routineId)
                }
                stopNotificationAndService()
            }
            ACTION_STOP -> stopNotificationAndService()
            else -> {
                val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                val routineId = prefs.getString(KEY_ROUTINE_ID, null)
                val routineName = prefs.getString(KEY_ROUTINE_NAME, "Rutin").orEmpty()
                if (!routineId.isNullOrBlank() && PersistentFocusManager.isRunning(this, routineId)) {
                    showRunningNotification(routineId, routineName)
                } else {
                    stopNotificationAndService()
                }
            }
        }
        return START_STICKY
    }

    private fun showRunningNotification(routineId: String, routineName: String) {
        val elapsedSeconds = PersistentFocusManager.getElapsedSeconds(this, routineId)
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("EXTRA_NAVIGATE_TAB", 0)
        }
        val openPendingIntent = PendingIntent.getActivity(
            this,
            4402,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val pauseIntent = PendingIntent.getService(
            this,
            4403,
            Intent(this, FocusTimerNotificationService::class.java).setAction(ACTION_PAUSE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_routine)
            .setContentTitle("Odaklanma sürüyor")
            .setContentText("$routineName  •  ${PersistentFocusManager.formatHms(elapsedSeconds)}")
            .setContentIntent(openPendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setWhen(SystemClock.elapsedRealtime() - elapsedSeconds * 1000L)
            .setUsesChronometer(true)
            .addAction(0, "Durdur", pauseIntent)
            .build()

        startForeground(NOTIFICATION_ID, notification)
    }

    private fun stopNotificationAndService() {
        getSystemService(NotificationManager::class.java)?.cancel(NOTIFICATION_ID)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Odak sayacı",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Arka planda çalışan odak sayacını gösterir"
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
