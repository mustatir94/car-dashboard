package com.contoh.cardashboard

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import androidx.car.app.connection.CarConnection
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Observer

class CarConnectMonitorService : Service() {

    companion object {
        private const val CHANNEL_MONITOR = "aa_monitor_channel"
        private const val CHANNEL_LAUNCH = "aa_launch_channel"
        private const val NOTIF_MONITOR_ID = 1001
        private const val NOTIF_LAUNCH_ID = 1002

        var isConnected: Boolean = false
            private set

        var onConnectionChanged: ((Boolean) -> Unit)? = null
    }

    private lateinit var carConnection: CarConnection
    private var lastState: Int = -1

    private val connectionObserver = Observer<Int> { state ->
        val connectedNow = (state == CarConnection.CONNECTION_TYPE_PROJECTION)
        val wasConnected = (lastState == CarConnection.CONNECTION_TYPE_PROJECTION)
        lastState = state
        isConnected = connectedNow
        onConnectionChanged?.invoke(connectedNow)

        if (connectedNow && !wasConnected) {
            openDashboardActivity()
        }
    }

    override fun onCreate() {
        super.onCreate()
        createChannels()
        startAsForeground()

        carConnection = CarConnection(applicationContext)
        carConnection.type.observeForever(connectionObserver)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        carConnection.type.removeObserver(connectionObserver)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startAsForeground() {
        val notification = buildMonitorNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIF_MONITOR_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIF_MONITOR_ID, notification)
        }
    }

    private fun openDashboardActivity() {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
            )
            putExtra("from_android_auto", true)
        }

        if (Settings.canDrawOverlays(this)) {
            startActivity(launchIntent)
        } else {
            showLaunchNotification(launchIntent)
        }
    }

    private fun showLaunchNotification(launchIntent: Intent) {
        val pendingIntent = PendingIntent.getActivity(
            this,
            2,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(this, CHANNEL_LAUNCH)
            .setSmallIcon(android.R.drawable.ic_menu_directions)
            .setContentTitle("Android Auto Bersambung")
            .setContentText("Ketik untuk buka Car Dashboard")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_NAVIGATION)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setFullScreenIntent(pendingIntent, true)
            .build()

        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(NOTIF_LAUNCH_ID, notif)
    }

    private fun buildMonitorNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            1,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_MONITOR)
            .setSmallIcon(android.R.drawable.ic_menu_directions)
            .setContentTitle("Car Dashboard sedia")
            .setContentText("Memantau sambungan USB & Wireless Android Auto")
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_MONITOR,
                    "Android Auto Monitor",
                    NotificationManager.IMPORTANCE_LOW
                )
            )
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_LAUNCH,
                    "Auto-Launch Dashboard",
                    NotificationManager.IMPORTANCE_HIGH
                )
            )
        }
    }
}
