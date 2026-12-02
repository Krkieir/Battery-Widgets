package com.batterywidget.clone.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AboutScreen(onOpenPermissions: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Icon(
            Icons.Rounded.BatteryChargingFull,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp)
        )
        Text("Battery Widget", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Version 1.63d (Build 256) • Material 3",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        HorizontalDivider()
        Text(
            "All 19 widget styles, custom fonts, Material You dynamic colors, Bluetooth battery telemetry, and low-battery alerts are enabled.",
            style = MaterialTheme.typography.bodyMedium
        )
        Button(onClick = onOpenPermissions, modifier = Modifier.fillMaxWidth()) {
            Text("Manage Permissions")
        }
    }
}
