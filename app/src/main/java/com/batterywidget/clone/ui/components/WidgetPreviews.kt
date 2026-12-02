package com.batterywidget.clone.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.batterywidget.clone.model.MyBluetoothDevice
import com.batterywidget.clone.model.WidgetConfiguration
import com.batterywidget.clone.widget.WidgetRenderer

@Composable
fun WidgetLivePreview(
    config: WidgetConfiguration,
    devices: List<MyBluetoothDevice>,
    modifier: Modifier = Modifier,
    widthPx: Int = 640,
    heightPx: Int = 340
) {
    val context = LocalContext.current
    val bitmap = remember(config, devices, widthPx, heightPx) {
        WidgetRenderer.renderWidgetBitmap(
            context = context,
            config = config,
            devices = devices,
            widthPx = widthPx,
            heightPx = heightPx
        ).asImageBitmap()
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = "Widget Preview",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        )
    }
}
