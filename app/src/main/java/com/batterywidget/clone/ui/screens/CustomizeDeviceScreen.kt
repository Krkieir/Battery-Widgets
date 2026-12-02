package com.batterywidget.clone.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.batterywidget.clone.model.DeviceConstants
import com.batterywidget.clone.model.MyBluetoothDevice

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizeDeviceScreen(
    device: MyBluetoothDevice,
    onUpdateDevice: (MyBluetoothDevice) -> Unit,
    onBack: () -> Unit
) {
    var nameInput by remember(device.address) { mutableStateOf(device.customName.ifBlank { device.name }) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customize Device") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = nameInput,
                onValueChange = {
                    nameInput = it
                    onUpdateDevice(device.copy(customName = it))
                },
                label = { Text("Device Display Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pin to Top", style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = device.isPinned,
                    onCheckedChange = { onUpdateDevice(device.copy(isPinned = it)) }
                )
            }

            Text("Select Icon", style = MaterialTheme.typography.titleMedium)
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(DeviceConstants.DEVICE_ICONS) { (iconName, resId) ->
                    val selected = device.iconResName == iconName
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                onUpdateDevice(device.copy(iconResName = iconName))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(resId),
                            contentDescription = iconName,
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}
