package com.batterywidget.clone.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.batterywidget.clone.MainActivity
import com.batterywidget.clone.R
import com.batterywidget.clone.widget.BatteryAppWidgetProvider
import kotlinx.coroutines.*

class UpdateWidgetService : Service() {

    companion object {
        const val CHANNEL_STATUS = "battery_widget_status"
        const val CHANNEL_LOW_BATTERY = "battery_widget_low_alert"
        const val NOTIF_ID_STATUS = 1001
        const val NOTIF_ID_LOW_BASE = 2000
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var refreshJob: Job? = null
    private val alertedDevices = mutableSetOf<String>()

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            scope.launch { refreshAll() }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createChannels()
        val notification = buildStatusNotification("Monitoring battery & Bluetooth devices")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIF_ID_STATUS,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE
            )
        } else {
            startForeground(NOTIF_ID_STATUS, notification)
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }
        registerReceiver(batteryReceiver, filter)

        refreshJob = scope.launch {
            while (isActive) {
                refreshAll()
                delay(60_000L)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        scope.launch { refreshAll() }
        return START_STICKY
    }

    private suspend fun refreshAll() {
        val devices = TelemetryCollector.collectAll(this)
        BatteryAppWidgetProvider.updateAllWidgets(this)

        val phone = devices.firstOrNull { it.deviceType == 1 }
        val connectedBt = devices.count { it.deviceType == 0 && it.isConnected }
        val summary = buildString {
            append("Phone: ${phone?.batteryLevel ?: "--"}%")
            if (phone?.isCharging == true) append(" ⚡")
            if (connectedBt > 0) append(" • $connectedBt Bluetooth connected")
        }

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID_STATUS, buildStatusNotification(summary))

        devices.forEachIndexed { index, dev ->
            if (dev.lowBatteryNotify && dev.isConnected && dev.batteryLevel in 0..dev.lowBatteryThreshold) {
                if (alertedDevices.add(dev.address)) {
                    val alert = NotificationCompat.Builder(this, CHANNEL_LOW_BATTERY)
                        .setSmallIcon(R.drawable.ic_baseline_devices_other_24)
                        .setContentTitle("${dev.displayName} Low Battery")
                        .setContentText("Battery level is at ${dev.batteryLevel}%")
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true)
                        .build()
                    nm.notify(NOTIF_ID_LOW_BASE + index, alert)
                }
            } else if (dev.batteryLevel > dev.lowBatteryThreshold + 5) {
                alertedDevices.remove(dev.address)
            }
        }
    }

    private fun buildStatusNotification(content: String): Notification {
        val pi = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_STATUS)
            .setSmallIcon(R.drawable.ic_baseline_devices_other_24)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(content)
            .setContentIntent(pi)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    private fun createChannels() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_STATUS,
                "Battery Monitor Service",
                NotificationManager.IMPORTANCE_LOW
            )
        )
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_LOW_BATTERY,
                "Low Battery Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )
        )
    }

    override fun onDestroy() {
        unregisterReceiver(batteryReceiver)
        refreshJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
