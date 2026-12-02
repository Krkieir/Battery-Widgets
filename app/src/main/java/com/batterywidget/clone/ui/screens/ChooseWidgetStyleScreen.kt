package com.batterywidget.clone.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.batterywidget.clone.model.MyBluetoothDevice
import com.batterywidget.clone.model.WidgetConfiguration
import com.batterywidget.clone.ui.components.WidgetLivePreview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChooseWidgetStyleScreen(
    config: WidgetConfiguration,
    devices: List<MyBluetoothDevice>,
    onStyleSelected: (Int) -> Unit,
    onBack: () -> Unit
) {
    val styles = (0..18).toList()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Choose Widget Style (19)") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(styles) { styleId ->
                val isSelected = config.style == styleId
                val familyName = when {
                    styleId <= 6 -> "Grid Rings"
                    styleId <= 13 -> "Progress Bars"
                    else -> "Circular Gauges"
                }
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isSelected) 2.dp else 0.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onStyleSelected(styleId) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "Style $styleId • $familyName",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        WidgetLivePreview(
                            config = config.copy(style = styleId),
                            devices = devices
                        )
                    }
                }
            }
        }
    }
}
