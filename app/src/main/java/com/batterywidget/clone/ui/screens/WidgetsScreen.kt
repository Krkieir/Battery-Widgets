package com.batterywidget.clone.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.batterywidget.clone.model.MyBluetoothDevice
import com.batterywidget.clone.model.WidgetConfiguration
import com.batterywidget.clone.ui.components.WidgetLivePreview

@Composable
fun WidgetsScreen(
    widgets: List<WidgetConfiguration>,
    devices: List<MyBluetoothDevice>,
    onAddWidget: () -> Unit,
    onEditStyle: (WidgetConfiguration) -> Unit,
    onEditColor: (WidgetConfiguration) -> Unit,
    onDeleteWidget: (WidgetConfiguration) -> Unit,
    onRefresh: () -> Unit
) {
    val deviceMap = devices.associateBy { it.address }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Widgets", style = MaterialTheme.typography.headlineSmall)
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                    }
                }
                FilledTonalButton(onClick = onAddWidget) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add widget")
                }
            }
        }

        items(widgets, key = { it.widgetId }) { config ->
            val selectedDevices = config.selectedDevices.mapNotNull { deviceMap[it] }
                .ifEmpty { devices }

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (config.widgetId == 0) "Default Widget" else "Widget #${config.widgetId}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Style ${config.style}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { onDeleteWidget(config) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete Widget",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    WidgetLivePreview(config = config, devices = selectedDevices)
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onEditStyle(config) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Style")
                        }
                        Button(
                            onClick = { onEditColor(config) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Customize")
                        }
                    }
                }
            }
        }
    }
}
