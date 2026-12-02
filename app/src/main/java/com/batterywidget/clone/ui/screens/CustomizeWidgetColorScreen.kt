package com.batterywidget.clone.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.batterywidget.clone.model.DeviceConstants
import com.batterywidget.clone.model.MyBluetoothDevice
import com.batterywidget.clone.model.WidgetConfiguration
import com.batterywidget.clone.ui.components.ColorPickerDialog
import com.batterywidget.clone.ui.components.WidgetLivePreview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizeWidgetColorScreen(
    config: WidgetConfiguration,
    devices: List<MyBluetoothDevice>,
    onUpdateConfig: (WidgetConfiguration) -> Unit,
    onBack: () -> Unit
) {
    var colorDialogTarget by remember { mutableStateOf<String?>(null) }
    var showFontDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customize Widget") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                WidgetLivePreview(config = config, devices = devices)
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Ready-Made Themes", style = MaterialTheme.typography.titleMedium)
                        val presets = listOf(
                            Triple("AMOLED Black", 0xFF000000.toInt(), 0xFFFFFFFF.toInt()) to 0xFF8E8E93.toInt(),
                            Triple("Dark Gray", 0xFF1C1C1E.toInt(), 0xFFF2F2F7.toInt()) to 0xFFAEAEB2.toInt(),
                            Triple("Slate Gray", 0xFF2C2C2E.toInt(), 0xFFFFFFFF.toInt()) to 0xFF636366.toInt(),
                            Triple("Light Minimal", 0xFFF2F2F7.toInt(), 0xFF1C1C1E.toInt()) to 0xFF48484A.toInt(),
                            Triple("Ocean Blue", 0xFF0D1B2A.toInt(), 0xFFE0E1DD.toInt()) to 0xFF415A77.toInt(),
                            Triple("Purple M3", 0xFF1E1B2E.toInt(), 0xFFE6E1E5.toInt()) to 0xFFD0BCFF.toInt()
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            presets.chunked(2).forEach { rowPresets ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowPresets.forEach { (triple, progColor) ->
                                        val (name, bg, txt) = triple
                                        OutlinedButton(
                                            onClick = {
                                                onUpdateConfig(
                                                    config.copy(
                                                        isMaterialYou = false,
                                                        isFollowTheme = false,
                                                        backgroundColor = bg,
                                                        textColor = txt,
                                                        iconColor = txt,
                                                        progressColor = progColor,
                                                        progressTrackColor = (progColor and 0x00FFFFFF) or 0x33000000
                                                    )
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(bg))
                                                    .border(1.dp, Color.Gray, CircleShape)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(name, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Devices in Widget (${config.selectedDevices.size} selected)", style = MaterialTheme.typography.titleMedium)
                        devices.forEach { dev ->
                            val isSelected = config.selectedDevices.contains(dev.address)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val current = config.selectedDevices.toMutableList()
                                        if (isSelected) {
                                            if (current.size > 1) current.remove(dev.address)
                                        } else {
                                            current.add(dev.address)
                                        }
                                        onUpdateConfig(config.copy(selectedDevices = current))
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${dev.displayName} (${if (dev.batteryLevel >= 0) "${dev.batteryLevel}%" else "--"})",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = if (isSelected) "✓ Added" else "+ Add",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Theme & Colors", style = MaterialTheme.typography.titleMedium)
                        SwitchRow("Material You (Dynamic)", config.isMaterialYou) {
                            onUpdateConfig(config.copy(isMaterialYou = it))
                        }
                        SwitchRow("Follow System Theme", config.isFollowTheme) {
                            onUpdateConfig(config.copy(isFollowTheme = it))
                        }
                        if (!config.isMaterialYou) {
                            ColorRow("Background Color", config.backgroundColor) { colorDialogTarget = "bg" }
                            ColorRow("Text Color", config.textColor) { colorDialogTarget = "text" }
                            ColorRow("Icon Color", config.iconColor) { colorDialogTarget = "icon" }
                            ColorRow("Progress Color", config.progressColor) { colorDialogTarget = "progress" }
                        }
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Display & Typography", style = MaterialTheme.typography.titleMedium)
                        SwitchRow("Show Device Names", config.showDeviceNames) {
                            onUpdateConfig(config.copy(showDeviceNames = it))
                        }
                        SwitchRow("Show Percentage", config.showPercentage) {
                            onUpdateConfig(config.copy(showPercentage = it))
                        }
                        SwitchRow("Show Charging Indicator", config.showChargingIndicator) {
                            onUpdateConfig(config.copy(showChargingIndicator = it))
                        }
                        SwitchRow("Red Alert <= 15%", config.showAlertRed) {
                            onUpdateConfig(config.copy(showAlertRed = it))
                        }

                        Text("Corner Radius: ${config.cornerRadius}dp", style = MaterialTheme.typography.bodyMedium)
                        Slider(
                            value = config.cornerRadius.toFloat(),
                            onValueChange = { onUpdateConfig(config.copy(cornerRadius = it.toInt())) },
                            valueRange = 0f..40f
                        )

                        Text("Outer Padding: ${config.widgetPadding}dp", style = MaterialTheme.typography.bodyMedium)
                        Slider(
                            value = config.widgetPadding.toFloat(),
                            onValueChange = { onUpdateConfig(config.copy(widgetPadding = it.toInt())) },
                            valueRange = 0f..32f
                        )

                        Text("Item Spacing: ${config.itemSpacing}dp", style = MaterialTheme.typography.bodyMedium)
                        Slider(
                            value = config.itemSpacing.toFloat(),
                            onValueChange = { onUpdateConfig(config.copy(itemSpacing = it.toInt())) },
                            valueRange = 0f..28f
                        )

                        Text("Background Opacity: ${(config.backgroundAlpha * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
                        Slider(
                            value = config.backgroundAlpha,
                            onValueChange = { onUpdateConfig(config.copy(backgroundAlpha = it)) },
                            valueRange = 0f..1f
                        )

                        Text("Font Size: ${config.fontSize}sp", style = MaterialTheme.typography.bodyMedium)
                        Slider(
                            value = config.fontSize.toFloat(),
                            onValueChange = { onUpdateConfig(config.copy(fontSize = it.toInt())) },
                            valueRange = 8f..32f
                        )

                        val fontName = DeviceConstants.FONTS.getOrNull(config.fontIndex)?.name ?: "Default"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showFontDialog = true }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Font: $fontName", style = MaterialTheme.typography.bodyMedium)
                            OutlinedButton(onClick = { showFontDialog = true }) {
                                Text("Choose")
                            }
                        }
                    }
                }
            }
        }
    }

    colorDialogTarget?.let { target ->
        val current = when (target) {
            "bg" -> config.backgroundColor
            "text" -> config.textColor
            "icon" -> config.iconColor
            else -> config.progressColor
        }
        ColorPickerDialog(
            title = "Select Color",
            selectedColor = current,
            onColorSelected = { chosen ->
                val updated = when (target) {
                    "bg" -> config.copy(backgroundColor = chosen)
                    "text" -> config.copy(textColor = chosen)
                    "icon" -> config.copy(iconColor = chosen)
                    else -> config.copy(progressColor = chosen)
                }
                onUpdateConfig(updated)
            },
            onDismiss = { colorDialogTarget = null }
        )
    }

    if (showFontDialog) {
        AlertDialog(
            onDismissRequest = { showFontDialog = false },
            title = { Text("Choose Font (${DeviceConstants.FONTS.size})") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 440.dp)) {
                    items(DeviceConstants.FONTS.size) { idx ->
                        val option = DeviceConstants.FONTS[idx]
                        val selected = idx == config.fontIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onUpdateConfig(config.copy(fontIndex = idx))
                                    showFontDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option.name,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            if (selected) {
                                Text("✓", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFontDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ColorRow(label: String, colorInt: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color(colorInt))
                .border(1.dp, Color.Gray, CircleShape)
        )
    }
}
