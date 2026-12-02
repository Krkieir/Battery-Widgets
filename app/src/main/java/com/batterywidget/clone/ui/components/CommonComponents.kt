package com.batterywidget.clone.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp

val PRESET_COLORS = listOf(
    0xFF1E1E2E.toInt(), 0xFF121212.toInt(), 0xFFFFFFFF.toInt(), 0xFFF3EDF7.toInt(),
    0xFF6750A4.toInt(), 0xFFD0BCFF.toInt(), 0xFF0061A4.toInt(), 0xFF9ECAFF.toInt(),
    0xFF006E1C.toInt(), 0xFF78DC77.toInt(), 0xFFB3261E.toInt(), 0xFFF2B8B5.toInt(),
    0xFF984061.toInt(), 0xFFFFB1C8.toInt(), 0xFF7D5700.toInt(), 0xFFFFDF9E.toInt(),
    0xFF006A6A.toInt(), 0xFF6FF7F6.toInt(), 0xFF3F51B5.toInt(), 0xFFFF9800.toInt()
)

@Composable
fun ColorPickerDialog(
    title: String,
    selectedColor: Int,
    onColorSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val initialHsv = remember(selectedColor) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(selectedColor, it) }
    }
    var hue by remember(selectedColor) { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember(selectedColor) { mutableFloatStateOf(initialHsv[1]) }
    var value by remember(selectedColor) { mutableFloatStateOf(initialHsv[2]) }
    val currentColor = Color.hsv(hue, sat, value)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(currentColor)
                            .border(1.dp, Color.Gray, RoundedCornerShape(10.dp))
                    )
                    Text(
                        text = String.format("#%06X", 0xFFFFFF and currentColor.toArgb()),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Text("Hue: ${hue.toInt()}°", style = MaterialTheme.typography.labelSmall)
                Slider(value = hue, onValueChange = { hue = it }, valueRange = 0f..360f)

                Text("Saturation: ${(sat * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                Slider(value = sat, onValueChange = { sat = it }, valueRange = 0f..1f)

                Text("Brightness: ${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                Slider(value = value, onValueChange = { value = it }, valueRange = 0f..1f)

                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(110.dp)
                ) {
                    items(PRESET_COLORS) { colorInt ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(colorInt))
                                .border(1.dp, Color.Gray.copy(alpha = 0.5f), CircleShape)
                                .clickable {
                                    val hsv = FloatArray(3)
                                    android.graphics.Color.colorToHSV(colorInt, hsv)
                                    hue = hsv[0]
                                    sat = hsv[1]
                                    value = hsv[2]
                                }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onColorSelected(currentColor.toArgb())
                onDismiss()
            }) {
                Text("Apply")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
