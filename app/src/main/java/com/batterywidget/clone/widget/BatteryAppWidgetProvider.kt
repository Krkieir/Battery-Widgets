package com.batterywidget.clone.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.bluetooth.BluetoothAdapter
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.batterywidget.clone.MainActivity
import com.batterywidget.clone.R
import com.batterywidget.clone.data.AppDatabase
import com.batterywidget.clone.model.WidgetConfiguration
import com.batterywidget.clone.service.TelemetryCollector
import com.batterywidget.clone.service.UpdateWidgetService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BatteryAppWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_OPEN_BLUETOOTH = "com.batterywidget.clone.OPEN_BLUETOOTH_SETTINGS"
        const val ACTION_OPEN_BATTERY = "com.batterywidget.clone.OPEN_BATTERY_SETTINGS"
        const val ACTION_OPEN_MAIN = "com.batterywidget.clone.OPEN_MAIN_ACTIVITY"
        const val ACTION_START_SERVICE = "com.batterywidget.clone.START_SERVICE"

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, BatteryAppWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            CoroutineScope(Dispatchers.IO).launch {
                val db = AppDatabase.getInstance(context)
                val devices = TelemetryCollector.collectAll(context)
                val deviceMap = devices.associateBy { it.address }
                for (id in ids) {
                    val config = db.widgetConfigDao().getById(id) ?: WidgetConfiguration(widgetId = id).also {
                        db.widgetConfigDao().upsert(it)
                    }
                    val selected = config.selectedDevices.mapNotNull { deviceMap[it] }
                        .ifEmpty { devices }
                    val options = manager.getAppWidgetOptions(id)
                    val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180)
                    val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
                    val density = context.resources.displayMetrics.density
                    val bmp = WidgetRenderer.renderWidgetBitmap(
                        context,
                        config,
                        selected,
                        (minW * density).toInt(),
                        (minH * density).toInt()
                    )
                    val views = RemoteViews(context.packageName, R.layout.widget_canvas)
                    views.setImageViewBitmap(R.id.widget_image, bmp)

                    val clickIntent = Intent(context, BatteryAppWidgetProvider::class.java).apply {
                        action = ACTION_OPEN_MAIN
                    }
                    val pi = PendingIntent.getBroadcast(
                        context,
                        id,
                        clickIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    views.setOnClickPendingIntent(R.id.widget_image, pi)
                    manager.updateAppWidget(id, views)
                }
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        updateAllWidgets(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateAllWidgets(context)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        CoroutineScope(Dispatchers.IO).launch {
            val dao = AppDatabase.getInstance(context).widgetConfigDao()
            appWidgetIds.forEach { dao.deleteById(it) }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_OPEN_BLUETOOTH -> {
                val i = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(i)
            }
            ACTION_OPEN_BATTERY -> {
                val i = Intent(Intent.ACTION_POWER_USAGE_SUMMARY).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(i)
            }
            ACTION_OPEN_MAIN -> {
                val i = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(i)
            }
            ACTION_START_SERVICE -> {
                ContextCompat.startForegroundService(
                    context,
                    Intent(context, UpdateWidgetService::class.java)
                )
            }
            BluetoothAdapter.ACTION_STATE_CHANGED,
            Intent.ACTION_POWER_CONNECTED,
            Intent.ACTION_POWER_DISCONNECTED -> {
                updateAllWidgets(context)
            }
        }
    }
}
