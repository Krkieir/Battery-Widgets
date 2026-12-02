package com.batterywidget.clone.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.batterywidget.clone.model.MyBluetoothDevice

@Composable
fun NotificationScreen(
    devices: List<MyBluetoothDevice>,
    onStartService: () -> Unit,
    onUpdateDevice: (MyBluetoothDevice) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Background Monitor", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Keep widget & low battery alerts updated",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Button(onClick = onStartService) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Start")
                    }
                }
            }
        }

        items(devices.filter { it.deviceType <= 1 }, key = { it.address }) { dev ->
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(dev.displayName, style = MaterialTheme.typography.titleSmall)
                        Switch(
                            checked = dev.lowBatteryNotify,
                            onCheckedChange = { onUpdateDevice(dev.copy(lowBatteryNotify = it)) }
                        )
                    }
                    if (dev.lowBatteryNotify) {
                        Text(
                            "Alert threshold: ${dev.lowBatteryThreshold}%",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Slider(
                            value = dev.lowBatteryThreshold.toFloat(),
                            onValueChange = {
                                onUpdateDevice(dev.copy(lowBatteryThreshold = it.toInt()))
                            },
                            valueRange = 5f..40f,
                            steps = 6
                        )
                    }
                }
            }
        }
    }
}
