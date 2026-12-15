package com.batterywidget.clone

import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.batterywidget.clone.data.AppDatabase
import com.batterywidget.clone.model.DeviceConstants
import com.batterywidget.clone.model.MyBluetoothDevice
import com.batterywidget.clone.model.WidgetConfiguration
import com.batterywidget.clone.service.TelemetryCollector
import com.batterywidget.clone.service.UpdateWidgetService
import com.batterywidget.clone.widget.BatteryAppWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val widgetDao = db.widgetConfigDao()
    private val deviceDao = db.deviceDao()

    val widgets: StateFlow<List<WidgetConfiguration>> = widgetDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val devices: StateFlow<List<MyBluetoothDevice>> = deviceDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hiddenDevicesCount: StateFlow<Int> = deviceDao.observeHiddenCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _selectedWidgetId = MutableStateFlow(0)
    val selectedWidgetId: StateFlow<Int> = _selectedWidgetId.asStateFlow()

    init {
        refreshTelemetry()
        ensureDefaultWidgetConfig()
    }

    fun refreshTelemetry() {
        viewModelScope.launch(Dispatchers.IO) {
            TelemetryCollector.collectAll(getApplication())
            BatteryAppWidgetProvider.updateAllWidgets(getApplication())
        }
    }

    private fun ensureDefaultWidgetConfig() {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = widgetDao.getAll()
            if (existing.isEmpty()) {
                widgetDao.upsert(
                    WidgetConfiguration(
                        widgetId = 0,
                        style = 0,
                        selectedDevices = listOf(
                            DeviceConstants.PHONE_ID,
                            DeviceConstants.STORAGE_ID,
                            DeviceConstants.MEMORY_ID
                        )
                    )
                )
            }
        }
    }

    fun selectWidget(widgetId: Int) {
        _selectedWidgetId.value = widgetId
    }

    fun updateWidgetConfig(config: WidgetConfiguration) {
        viewModelScope.launch(Dispatchers.IO) {
            widgetDao.upsert(config)
            BatteryAppWidgetProvider.updateAllWidgets(getApplication())
        }
    }

    fun deleteWidget(widgetId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            widgetDao.deleteById(widgetId)
            BatteryAppWidgetProvider.updateAllWidgets(getApplication())
        }
    }

    fun updateDevice(device: MyBluetoothDevice) {
        viewModelScope.launch(Dispatchers.IO) {
            deviceDao.upsert(device)
            BatteryAppWidgetProvider.updateAllWidgets(getApplication())
        }
    }

    fun deleteDevice(device: MyBluetoothDevice) {
        viewModelScope.launch(Dispatchers.IO) {
            deviceDao.upsert(device.copy(isHidden = true))
            val allWidgets = widgetDao.getAll()
            allWidgets.forEach { cfg ->
                if (cfg.selectedDevices.contains(device.address)) {
                    val updated = cfg.selectedDevices.filter { it != device.address }
                    widgetDao.upsert(cfg.copy(selectedDevices = updated))
                }
            }
            BatteryAppWidgetProvider.updateAllWidgets(getApplication())
        }
    }

    fun restoreHiddenDevices() {
        viewModelScope.launch(Dispatchers.IO) {
            deviceDao.unhideAll()
            TelemetryCollector.collectAll(getApplication())
            BatteryAppWidgetProvider.updateAllWidgets(getApplication())
        }
    }

    fun autoAssignIcons() {
        viewModelScope.launch(Dispatchers.IO) {
            val all = deviceDao.getAll()
            val updated = all.map { dev ->
                dev.copy(iconResName = DeviceConstants.detectIconName(dev.displayName, dev.address))
            }
            deviceDao.upsertAll(updated)
            // Also let TelemetryCollector refine default Bluetooth icons using BluetoothClass
            val resetBt = updated.map { dev ->
                if (dev.deviceType == 0 && dev.iconResName == "ic_bluetooth_device") dev else dev
            }
            if (resetBt.isNotEmpty()) {
                TelemetryCollector.collectAll(getApplication())
            }
            BatteryAppWidgetProvider.updateAllWidgets(getApplication())
        }
    }

    fun startMonitorService() {
        val ctx = getApplication<Application>()
        ContextCompat.startForegroundService(ctx, Intent(ctx, UpdateWidgetService::class.java))
    }

    fun requestPinWidget() {
        val ctx = getApplication<Application>()
        val manager = AppWidgetManager.getInstance(ctx)
        if (manager.isRequestPinAppWidgetSupported) {
            val provider = ComponentName(ctx, BatteryAppWidgetProvider::class.java)
            manager.requestPinAppWidget(provider, null, null)
        }
    }
}
