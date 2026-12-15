package com.batterywidget.clone.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.batterywidget.clone.model.DeviceConstants
import com.batterywidget.clone.model.MyBluetoothDevice

@Composable
fun DevicesScreen(
    devices: List<MyBluetoothDevice>,
    hiddenCount: Int,
    onDeviceClick: (MyBluetoothDevice) -> Unit,
    onDeleteDevice: (MyBluetoothDevice) -> Unit,
    onRestoreHidden: () -> Unit,
    onAutoAssignIcons: () -> Unit,
    onRefresh: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val hasBtPerm = androidx.core.content.ContextCompat.checkSelfPermission(
        context,
        android.Manifest.permission.BLUETOOTH_CONNECT
    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    val btLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onRefresh()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!hasBtPerm) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Allow Bluetooth to see headphones, stylus & watch battery",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = { btLauncher.launch(android.Manifest.permission.BLUETOOTH_CONNECT) }) {
                            Text("Allow")
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Connected & Paired Devices", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onAutoAssignIcons) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = "Auto-assign icons")
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                    }
                }
            }
        }

        items(devices, key = { it.address }) { dev ->
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onDeviceClick(dev) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(DeviceConstants.getIconRes(dev.iconResName)),
                        contentDescription = dev.displayName,
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(dev.displayName, style = MaterialTheme.typography.titleSmall)
                            if (dev.isPinned) {
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    Icons.Rounded.PushPin,
                                    contentDescription = "Pinned",
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        val statusText = when {
                            dev.deviceType == 2 -> "Used Storage"
                            dev.deviceType == 3 -> "Used RAM"
                            dev.isCharging -> "Charging"
                            dev.isConnected -> "Connected"
                            else -> "Disconnected"
                        }
                        Text(
                            statusText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = if (dev.batteryLevel >= 0) "${dev.batteryLevel}%" else "--%",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (dev.batteryLevel in 0..15 && dev.deviceType <= 1) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = { onDeleteDevice(dev) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete Device",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                }
            }
        }

        if (hiddenCount > 0) {
            item {
                OutlinedButton(
                    onClick = onRestoreHidden,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Restore deleted devices ($hiddenCount)")
                }
            }
        }
    }
}
