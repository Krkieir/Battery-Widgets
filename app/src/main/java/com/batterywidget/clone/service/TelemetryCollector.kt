package com.batterywidget.clone.service

import android.Manifest
import android.annotation.SuppressLint
import android.app.ActivityManager
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import androidx.core.content.ContextCompat
import com.batterywidget.clone.data.AppDatabase
import com.batterywidget.clone.model.DeviceConstants
import com.batterywidget.clone.model.MyBluetoothDevice

object TelemetryCollector {

    suspend fun collectAll(context: Context): List<MyBluetoothDevice> {
        val db = AppDatabase.getInstance(context)
        val existingMap = db.deviceDao().getAllIncludingHidden().associateBy { it.address }
        val result = mutableListOf<MyBluetoothDevice>()

        // 1. Phone Battery
        result.add(collectPhone(context, existingMap[DeviceConstants.PHONE_ID]))

        // 2. Storage
        result.add(collectStorage(context, existingMap[DeviceConstants.STORAGE_ID]))

        // 3. Memory (RAM)
        result.add(collectMemory(context, existingMap[DeviceConstants.MEMORY_ID]))

        // 4. Bluetooth Devices
        result.addAll(collectBluetooth(context, existingMap))

        db.deviceDao().upsertAll(result)
        return result.filter { !it.isHidden }
    }

    private fun collectPhone(context: Context, existing: MyBluetoothDevice?): MyBluetoothDevice {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        return (existing ?: MyBluetoothDevice(
            address = DeviceConstants.PHONE_ID,
            name = "My Phone",
            iconResName = "ic_phone",
            deviceType = 1,
            isPinned = true
        )).copy(
            batteryLevel = pct,
            isConnected = true,
            isCharging = isCharging,
            lastUpdated = System.currentTimeMillis()
        )
    }

    private fun collectStorage(context: Context, existing: MyBluetoothDevice?): MyBluetoothDevice {
        val stat = StatFs(Environment.getDataDirectory().path)
        val total = stat.blockCountLong * stat.blockSizeLong
        val free = stat.availableBlocksLong * stat.blockSizeLong
        val usedPct = if (total > 0) (((total - free) * 100) / total).toInt().coerceIn(0, 100) else 0

        return (existing ?: MyBluetoothDevice(
            address = DeviceConstants.STORAGE_ID,
            name = "Storage",
            iconResName = "ic_storage",
            deviceType = 2
        )).copy(
            batteryLevel = usedPct,
            isConnected = true,
            isCharging = false,
            lastUpdated = System.currentTimeMillis()
        )
    }

    private fun collectMemory(context: Context, existing: MyBluetoothDevice?): MyBluetoothDevice {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val total = memInfo.totalMem
        val avail = memInfo.availMem
        val usedPct = if (total > 0) (((total - avail) * 100) / total).toInt().coerceIn(0, 100) else 0

        return (existing ?: MyBluetoothDevice(
            address = DeviceConstants.MEMORY_ID,
            name = "Memory",
            iconResName = "ic_memory",
            deviceType = 3
        )).copy(
            batteryLevel = usedPct,
            isConnected = true,
            isCharging = false,
            lastUpdated = System.currentTimeMillis()
        )
    }

    @SuppressLint("MissingPermission")
    private fun collectBluetooth(
        context: Context,
        existingMap: Map<String, MyBluetoothDevice>
    ): List<MyBluetoothDevice> {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BLUETOOTH_CONNECT
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPerm) return emptyList()

        val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter: BluetoothAdapter = bm?.adapter ?: return emptyList()
        if (!adapter.isEnabled) return emptyList()

        val bonded = adapter.bondedDevices ?: return emptyList()
        return bonded.map { device ->
            val addr = device.address
            val name = device.name ?: addr
            val battery = getBluetoothBatteryLevel(device)
            val connected = isBluetoothConnected(device) || battery >= 0
            val existing = existingMap[addr]
            val detectedIcon = DeviceConstants.detectIconName(name, addr, device.bluetoothClass)
            val validIcon = existing?.iconResName?.takeIf { key ->
                key != "ic_bluetooth_device" && DeviceConstants.DEVICE_ICONS.any { it.first == key }
            } ?: detectedIcon

            (existing ?: MyBluetoothDevice(
                address = addr,
                name = name,
                iconResName = detectedIcon,
                deviceType = 0
            )).copy(
                name = name,
                iconResName = validIcon,
                batteryLevel = if (battery >= 0) battery else (existing?.batteryLevel ?: -1),
                isConnected = connected,
                lastUpdated = System.currentTimeMillis()
            )
        }
    }

    private fun getBluetoothBatteryLevel(device: BluetoothDevice): Int {
        return try {
            val method = device.javaClass.getMethod("getBatteryLevel")
            (method.invoke(device) as? Int) ?: -1
        } catch (_: Exception) {
            -1
        }
    }

    private fun isBluetoothConnected(device: BluetoothDevice): Boolean {
        return try {
            val method = device.javaClass.getMethod("isConnected")
            (method.invoke(device) as? Boolean) ?: false
        } catch (_: Exception) {
            false
        }
    }
}
