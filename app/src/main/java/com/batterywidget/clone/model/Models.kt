package com.batterywidget.clone.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.batterywidget.clone.R

@Entity(tableName = "widget_configurations")
data class WidgetConfiguration(
    @PrimaryKey val widgetId: Int,
    val style: Int = 0, // 0..18 (0..6 Style Zero, 7..13 Style One, 14..18 Style Two)
    val selectedDevices: List<String> = listOf("-1-1-1-1"),
    val showDeviceNames: Boolean = true,
    val showPercentage: Boolean = true,
    val showChargingIndicator: Boolean = true,
    val showAlertRed: Boolean = true,
    val fontIndex: Int = 0,
    val fontSize: Int = 14,
    val cornerRadius: Int = 24,
    val widgetPadding: Int = 12,
    val itemSpacing: Int = 8,
    val backgroundAlpha: Float = 1.0f,
    val isMaterialYou: Boolean = true,
    val isFollowTheme: Boolean = true,
    val backgroundColor: Int = 0xFF1E1E2E.toInt(),
    val textColor: Int = 0xFFFFFFFF.toInt(),
    val iconColor: Int = 0xFFFFFFFF.toInt(),
    val progressColor: Int = 0xFF6750A4.toInt(),
    val progressTrackColor: Int = 0x33FFFFFF,
    val backgroundColorDark: Int = 0xFF1E1E2E.toInt(),
    val textColorDark: Int = 0xFFFFFFFF.toInt(),
    val iconColorDark: Int = 0xFFFFFFFF.toInt(),
    val progressColorDark: Int = 0xFFD0BCFF.toInt()
)

@Entity(tableName = "bluetooth_devices")
data class MyBluetoothDevice(
    @PrimaryKey val address: String,
    val name: String,
    val customName: String = "",
    val iconResName: String = "ic_bluetooth_device",
    val batteryLevel: Int = -1,
    val isConnected: Boolean = false,
    val isCharging: Boolean = false,
    val isPinned: Boolean = false,
    val isHidden: Boolean = false,
    val lowBatteryNotify: Boolean = true,
    val lowBatteryThreshold: Int = 15,
    val customAppPackage: String = "",
    val lastUpdated: Long = System.currentTimeMillis(),
    val deviceType: Int = 0, // 0=Bluetooth, 1=Phone, 2=Storage, 3=Memory
    val sortOrder: Int = 0
) {
    val displayName: String
        get() = customName.ifBlank { name }
}

object DeviceConstants {
    const val PHONE_ID = "-1-1-1-1"
    const val STORAGE_ID = "-2-2-2-2"
    const val MEMORY_ID = "-3-3-3-3"
    const val PLACEHOLDER_ID = "0-0-0"

    val TEXT_SIZES = listOf(8, 10, 12, 14, 16, 20, 24, 30, 38, 44, 48)

    data class FontOption(val name: String, val resId: Int)

    val FONTS = listOf(
        FontOption("Default (Roboto)", 0),
        FontOption("Aclonica", R.font.aclonica),
        FontOption("Alata", R.font.alata),
        FontOption("Baloo", R.font.baloo),
        FontOption("Bonbon", R.font.bonbon),
        FontOption("Calligraffitti", R.font.calligraffitti),
        FontOption("Comfortaa", R.font.comfortaa_regular),
        FontOption("Comfortaa Medium", R.font.comfortaa_medium),
        FontOption("Hachi Maru Pop", R.font.hachi_maru_pop),
        FontOption("Inter", R.font.inter),
        FontOption("Inter Medium", R.font.inter_medium),
        FontOption("JetBrains Mono", R.font.jetbrainsmono_regular),
        FontOption("JetBrains Mono Medium", R.font.jetbrainsmono_medium),
        FontOption("Lemon", R.font.lemon),
        FontOption("Major Mono Display", R.font.major_mono_display),
        FontOption("Nothing LED", R.font.noth_led),
        FontOption("Nothing Main", R.font.noth_main),
        FontOption("Noto Sans", R.font.notosans_regular),
        FontOption("Noto Sans Medium", R.font.notosans_medium),
        FontOption("Orbitron", R.font.orbitron)
    )

    val DEVICE_ICONS: List<Pair<String, Int>> = listOf(
        "ic_widget_devices" to R.drawable.ic_widget_devices,
        "ic_widget_pad_devices" to R.drawable.ic_widget_pad_devices,
        "ic_widget_headset" to R.drawable.ic_widget_headset,
        "ic_widget_headset_left" to R.drawable.ic_widget_headset_left,
        "ic_widget_headset_right" to R.drawable.ic_widget_headset_right,
        "ic_widget_headset_xiao_xin" to R.drawable.ic_widget_headset_xiao_xin,
        "ic_widget_three_parties_headset" to R.drawable.ic_widget_three_parties_headset,
        "ic_widget_pen" to R.drawable.ic_widget_pen,
        "ic_widget_charge" to R.drawable.ic_widget_charge,
        "ic_phone" to R.drawable.ic_phone_0,
        "ic_storage" to R.drawable.ic_storage_0,
        "ic_memory" to R.drawable.ic_memory_0,
        "ic_bluetooth_device" to R.drawable.ic_baseline_bluetooth_searching_24,
        "ic_phone_0" to R.drawable.ic_phone_0, "ic_phone_1" to R.drawable.ic_phone_1,
        "ic_phone_2" to R.drawable.ic_phone_2, "ic_phone_3" to R.drawable.ic_phone_3,
        "ic_phone_4" to R.drawable.ic_phone_4, "ic_phone_5" to R.drawable.ic_phone_5,
        "ic_phone_6" to R.drawable.ic_phone_6, "ic_phone_7" to R.drawable.ic_phone_7,
        "ic_phone_8" to R.drawable.ic_phone_8, "ic_phone_9" to R.drawable.ic_phone_9,
        "ic_phone_10" to R.drawable.ic_phone_10, "ic_phone_11" to R.drawable.ic_phone_11,
        "ic_phone_12" to R.drawable.ic_phone_12, "ic_phone_13" to R.drawable.ic_phone_13,
        "ic_phone_14" to R.drawable.ic_phone_14, "ic_phone_15" to R.drawable.ic_phone_15,
        "ic_phone_16" to R.drawable.ic_phone_16, "ic_phone_17" to R.drawable.ic_phone_17,
        "ic_phone_18" to R.drawable.ic_phone_18, "ic_phone_19" to R.drawable.ic_phone_19,
        "ic_phone_20" to R.drawable.ic_phone_20, "ic_phone_21" to R.drawable.ic_phone_21,
        "ic_phone_22" to R.drawable.ic_phone_22, "ic_phone_23" to R.drawable.ic_phone_23,
        "ic_phone_24" to R.drawable.ic_phone_24, "ic_phone_25" to R.drawable.ic_phone_25,
        "ic_phone_26" to R.drawable.ic_phone_26, "ic_phone_27" to R.drawable.ic_phone_27,
        "ic_phone_28" to R.drawable.ic_phone_28, "ic_phone_29" to R.drawable.ic_phone_29,
        "ic_earbuds_0" to R.drawable.ic_earbuds_0, "ic_earbuds_1" to R.drawable.ic_earbuds_1,
        "ic_earbuds_2" to R.drawable.ic_earbuds_2, "ic_earbuds_3" to R.drawable.ic_earbuds_3,
        "ic_earbuds_4" to R.drawable.ic_earbuds_4, "ic_earbuds_5" to R.drawable.ic_earbuds_5,
        "ic_earbuds_6" to R.drawable.ic_earbuds_6, "ic_earbuds_7" to R.drawable.ic_earbuds_7,
        "ic_earbuds_8" to R.drawable.ic_earbuds_8, "ic_earbuds_9" to R.drawable.ic_earbuds_9,
        "ic_earbuds_10" to R.drawable.ic_earbuds_10, "ic_earbuds_11" to R.drawable.ic_earbuds_11,
        "ic_earbuds_12" to R.drawable.ic_earbuds_12, "ic_earbuds_13" to R.drawable.ic_earbuds_13,
        "ic_earbuds_14" to R.drawable.ic_earbuds_14, "ic_earbuds_15" to R.drawable.ic_earbuds_15,
        "ic_earbuds_16" to R.drawable.ic_earbuds_16, "ic_earbuds_17" to R.drawable.ic_earbuds_17,
        "ic_earbuds_18" to R.drawable.ic_earbuds_18, "ic_earbuds_19" to R.drawable.ic_earbuds_19,
        "ic_earbuds_20" to R.drawable.ic_earbuds_20, "ic_earbuds_21" to R.drawable.ic_earbuds_21,
        "ic_overhead_0" to R.drawable.ic_overhead_0, "ic_overhead_1" to R.drawable.ic_overhead_1,
        "ic_overhead_2" to R.drawable.ic_overhead_2, "ic_overhead_3" to R.drawable.ic_overhead_3,
        "ic_smartwatch_0" to R.drawable.ic_smartwatch_0, "ic_smartwatch_1" to R.drawable.ic_smartwatch_1,
        "ic_smartwatch_2" to R.drawable.ic_smartwatch_2, "ic_smartwatch_3" to R.drawable.ic_smartwatch_3,
        "ic_smartwatch_4" to R.drawable.ic_smartwatch_4, "ic_smartwatch_5" to R.drawable.ic_smartwatch_5,
        "ic_smartwatch_6" to R.drawable.ic_smartwatch_6, "ic_smartwatch_7" to R.drawable.ic_smartwatch_7,
        "ic_smartwatch_8" to R.drawable.ic_smartwatch_8, "ic_smartwatch_9" to R.drawable.ic_smartwatch_9,
        "ic_smartwatch_10" to R.drawable.ic_smartwatch_10, "ic_smartwatch_11" to R.drawable.ic_smartwatch_11,
        "ic_smartwatch_12" to R.drawable.ic_smartwatch_12, "ic_smartwatch_13" to R.drawable.ic_smartwatch_13,
        "ic_smartwatch_14" to R.drawable.ic_smartwatch_14,
        "ic_smartband_0" to R.drawable.ic_smartband_0, "ic_smartband_1" to R.drawable.ic_smartband_1,
        "ic_smartband_2" to R.drawable.ic_smartband_2, "ic_smartband_3" to R.drawable.ic_smartband_3,
        "ic_speaker_0" to R.drawable.ic_speaker_0, "ic_speaker_1" to R.drawable.ic_speaker_1,
        "ic_speaker_2" to R.drawable.ic_speaker_2, "ic_speaker_3" to R.drawable.ic_speaker_3,
        "ic_speaker_4" to R.drawable.ic_speaker_4, "ic_speaker_5" to R.drawable.ic_speaker_5,
        "ic_speaker_6" to R.drawable.ic_speaker_6, "ic_speaker_7" to R.drawable.ic_speaker_7,
        "ic_speaker_8" to R.drawable.ic_speaker_8, "ic_speaker_9" to R.drawable.ic_speaker_9,
        "ic_speaker_10" to R.drawable.ic_speaker_10, "ic_speaker_11" to R.drawable.ic_speaker_11,
        "ic_speaker_12" to R.drawable.ic_speaker_12, "ic_speaker_13" to R.drawable.ic_speaker_13,
        "ic_speaker_14" to R.drawable.ic_speaker_14, "ic_speaker_15" to R.drawable.ic_speaker_15,
        "ic_speaker_16" to R.drawable.ic_speaker_16, "ic_speaker_17" to R.drawable.ic_speaker_17,
        "ic_speaker_18" to R.drawable.ic_speaker_18, "ic_speaker_19" to R.drawable.ic_speaker_19,
        "ic_tablet_0" to R.drawable.ic_tablet_0, "ic_tablet_1" to R.drawable.ic_tablet_1,
        "ic_tablet_2" to R.drawable.ic_tablet_2, "ic_tablet_3" to R.drawable.ic_tablet_3,
        "ic_laptop_0" to R.drawable.ic_laptop_0, "ic_laptop_1" to R.drawable.ic_laptop_1,
        "ic_pc_0" to R.drawable.ic_pc_0, "ic_pc_1" to R.drawable.ic_pc_1,
        "ic_keyboard_0" to R.drawable.ic_keyboard_0, "ic_keyboard_1" to R.drawable.ic_keyboard_1,
        "ic_mouse_0" to R.drawable.ic_mouse_0, "ic_mouse_1" to R.drawable.ic_mouse_1,
        "ic_pen_0" to R.drawable.ic_pen_0, "ic_pen_1" to R.drawable.ic_pen_1,
        "ic_ring_0" to R.drawable.ic_ring_0, "ic_ring_1" to R.drawable.ic_ring_1,
        "ic_ring_2" to R.drawable.ic_ring_2,
        "ic_storage_1" to R.drawable.ic_storage_1, "ic_storage_2" to R.drawable.ic_storage_2,
        "ic_glasses_0" to R.drawable.ic_glasses_0, "ic_joystick_0" to R.drawable.ic_joystick_0,
        "ic_tv_0" to R.drawable.ic_tv_0, "ic_car_0" to R.drawable.ic_car_0,
        "ic_bike_0" to R.drawable.ic_bike_0
    )

    fun getIconRes(name: String): Int {
        return DEVICE_ICONS.firstOrNull { it.first == name }?.second
            ?: R.drawable.ic_baseline_bluetooth_searching_24
    }

    fun detectIconName(deviceName: String, address: String): String {
        return when (address) {
            PHONE_ID -> "ic_phone"
            STORAGE_ID -> "ic_storage"
            MEMORY_ID -> "ic_memory"
            else -> {
                val lower = deviceName.lowercase()
                when {
                    lower.contains("airpods pro") -> "ic_airpods_pro"
                    lower.contains("airpods max") -> "ic_airpods_max"
                    lower.contains("airpods") -> "ic_airpods"
                    lower.contains("buds") || lower.contains("ear") || lower.contains("pod") -> "ic_earbuds"
                    lower.contains("headphone") || lower.contains("wh-") || lower.contains("qc") || lower.contains("beats") -> "ic_headphones"
                    lower.contains("watch") || lower.contains("band") || lower.contains("fit") || lower.contains("mi ") -> "ic_watch"
                    lower.contains("speaker") || lower.contains("jbl") || lower.contains("bose") || lower.contains("boom") -> "ic_speaker"
                    lower.contains("car") || lower.contains("auto") || lower.contains("bmw") || lower.contains("audi") || lower.contains("toyota") -> "ic_car"
                    lower.contains("keyboard") -> "ic_keyboard"
                    lower.contains("mouse") -> "ic_mouse"
                    lower.contains("controller") || lower.contains("xbox") || lower.contains("dualsense") || lower.contains("gamepad") -> "ic_gamepad"
                    lower.contains("pencil") || lower.contains("stylus") || lower.contains("pen") -> "ic_stylus"
                    lower.contains("ring") -> "ic_ring"
                    lower.contains("tv") -> "ic_tv"
                    lower.contains("mac") || lower.contains("laptop") || lower.contains("pc") -> "ic_laptop"
                    else -> "ic_bluetooth_device"
                }
            }
        }
    }
}
