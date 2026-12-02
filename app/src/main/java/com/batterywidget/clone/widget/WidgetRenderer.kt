package com.batterywidget.clone.widget

import android.content.Context
import android.content.res.Configuration
import android.graphics.*
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.ColorUtils
import com.batterywidget.clone.R
import com.batterywidget.clone.model.DeviceConstants
import com.batterywidget.clone.model.MyBluetoothDevice
import com.batterywidget.clone.model.WidgetConfiguration
import kotlin.math.min

data class ResolvedWidgetColors(
    val background: Int,
    val text: Int,
    val icon: Int,
    val progress: Int,
    val track: Int
)

object WidgetRenderer {

    fun resolveColors(context: Context, config: WidgetConfiguration): ResolvedWidgetColors {
        val isDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

        val bg: Int
        val txt: Int
        val icn: Int
        val prog: Int
        val trk: Int

        if (config.isMaterialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            bg = ContextCompat.getColor(
                context,
                if (isDark) android.R.color.system_neutral1_800 else android.R.color.system_neutral1_100
            )
            txt = ContextCompat.getColor(
                context,
                if (isDark) android.R.color.system_neutral1_50 else android.R.color.system_neutral1_900
            )
            icn = ContextCompat.getColor(
                context,
                if (isDark) android.R.color.system_accent1_200 else android.R.color.system_accent1_700
            )
            prog = ContextCompat.getColor(
                context,
                if (isDark) android.R.color.system_accent1_300 else android.R.color.system_accent1_600
            )
            trk = ColorUtils.setAlphaComponent(
                ContextCompat.getColor(
                    context,
                    if (isDark) android.R.color.system_neutral2_600 else android.R.color.system_neutral2_200
                ),
                140
            )
        } else if (config.isFollowTheme) {
            bg = if (isDark) config.backgroundColorDark else config.backgroundColor
            txt = if (isDark) config.textColorDark else config.textColor
            icn = if (isDark) config.iconColorDark else config.iconColor
            prog = if (isDark) config.progressColorDark else config.progressColor
            trk = ColorUtils.setAlphaComponent(prog, 55)
        } else {
            bg = config.backgroundColor
            txt = config.textColor
            icn = config.iconColor
            prog = config.progressColor
            trk = config.progressTrackColor
        }

        val alphaBg = ColorUtils.setAlphaComponent(
            bg,
            (config.backgroundAlpha.coerceIn(0f, 1f) * 255).toInt()
        )
        return ResolvedWidgetColors(alphaBg, txt, icn, prog, trk)
    }

    fun getTypeface(context: Context, fontIndex: Int): Typeface {
        val option = DeviceConstants.FONTS.getOrNull(fontIndex)
        if (option != null && option.resId != 0) {
            try {
                ResourcesCompat.getFont(context, option.resId)?.let { return it }
            } catch (_: Exception) {
            }
        }
        return Typeface.DEFAULT_BOLD
    }

    fun renderWidgetBitmap(
        context: Context,
        config: WidgetConfiguration,
        devices: List<MyBluetoothDevice>,
        widthPx: Int,
        heightPx: Int
    ): Bitmap {
        val w = widthPx.coerceAtLeast(120)
        val h = heightPx.coerceAtLeast(120)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val colors = resolveColors(context, config)
        val tf = getTypeface(context, config.fontIndex)
        val density = context.resources.displayMetrics.density

        // Background rounded rect
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.background
            style = Paint.Style.FILL
        }
        val radiusPx = config.cornerRadius * density
        canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), radiusPx, radiusPx, bgPaint)

        val displayDevices = devices.ifEmpty {
            listOf(
                MyBluetoothDevice(
                    address = DeviceConstants.PHONE_ID,
                    name = "My Phone",
                    iconResName = "ic_phone",
                    batteryLevel = 100,
                    isConnected = true
                )
            )
        }

        val style = config.style.coerceIn(0, 18)
        when {
            style <= 6 -> renderStyleZeroGrid(context, canvas, w, h, config, colors, tf, displayDevices, style)
            style <= 13 -> renderStyleOneBars(context, canvas, w, h, config, colors, tf, displayDevices, style)
            else -> renderStyleTwoCircles(context, canvas, w, h, config, colors, tf, displayDevices, style)
        }

        return bitmap
    }

    private fun renderStyleZeroGrid(
        context: Context,
        canvas: Canvas,
        w: Int,
        h: Int,
        config: WidgetConfiguration,
        colors: ResolvedWidgetColors,
        tf: Typeface,
        devices: List<MyBluetoothDevice>,
        style: Int
    ) {
        val count = devices.size
        val cols = when {
            count <= 1 -> 1
            count <= 4 -> 2
            else -> 3
        }
        val rows = ((count + cols - 1) / cols).coerceAtLeast(1)
        val density = context.resources.displayMetrics.density
        val pad = (config.widgetPadding * density).coerceAtLeast(2f)
        val gap = (config.itemSpacing * density).coerceAtLeast(0f)
        val cellW = ((w - 2 * pad - gap * (cols - 1)) / cols).coerceAtLeast(20f)
        val cellH = ((h - 2 * pad - gap * (rows - 1)) / rows).coerceAtLeast(20f)

        devices.forEachIndexed { idx, dev ->
            val r = idx / cols
            val c = idx % cols
            val left = pad + c * (cellW + gap)
            val top = pad + r * (cellH + gap)
            val cx = left + cellW / 2f
            val cy = top + cellH / 2f

            val pct = dev.batteryLevel.coerceIn(0, 100)
            val isLow = config.showAlertRed && pct in 0..15 && dev.deviceType <= 1
            val activeColor = if (isLow) Color.parseColor("#FF453A") else colors.progress

            // Card subtle background for styles 2, 4, 6
            if (style % 2 == 0 && style > 0) {
                val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ColorUtils.setAlphaComponent(colors.text, 18)
                }
                canvas.drawRoundRect(
                    RectF(left, top, left + cellW, top + cellH),
                    cellW * 0.14f,
                    cellW * 0.14f,
                    cardPaint
                )
            }

            val ringRadius = min(cellW, cellH) * 0.30f
            val strokeW = ringRadius * 0.22f
            val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.track
                setStyle(Paint.Style.STROKE)
                strokeWidth = strokeW
            }
            val progPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = activeColor
                setStyle(Paint.Style.STROKE)
                strokeWidth = strokeW
                strokeCap = Paint.Cap.ROUND
            }
            val oval = RectF(cx - ringRadius, cy - ringRadius - cellH * 0.06f, cx + ringRadius, cy + ringRadius - cellH * 0.06f)
            canvas.drawArc(oval, 0f, 360f, false, trackPaint)
            canvas.drawArc(oval, -90f, 360f * (pct / 100f), false, progPaint)

            // Icon inside ring
            drawTintedIcon(
                context,
                canvas,
                DeviceConstants.getIconRes(dev.iconResName),
                cx,
                oval.centerY(),
                (ringRadius * 0.95f).toInt(),
                if (isLow) activeColor else colors.icon
            )

            // Percentage & Name
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isLow) activeColor else colors.text
                typeface = tf
                textAlign = Paint.Align.CENTER
                textSize = (config.fontSize * context.resources.displayMetrics.scaledDensity)
                    .coerceAtMost(cellH * 0.22f)
            }
            val labelY = oval.bottom + textPaint.textSize * 1.15f
            if (config.showPercentage) {
                val label = if (dev.isCharging && config.showChargingIndicator) "${pct}% ⚡" else "${pct}%"
                canvas.drawText(label, cx, labelY, textPaint)
            }
            if (config.showDeviceNames && cellH > 110) {
                val namePaint = Paint(textPaint).apply {
                    textSize = textPaint.textSize * 0.78f
                    alpha = 200
                }
                val name = dev.displayName.take(12)
                canvas.drawText(name, cx, labelY + namePaint.textSize * 1.15f, namePaint)
            }
        }
    }

    private fun renderStyleOneBars(
        context: Context,
        canvas: Canvas,
        w: Int,
        h: Int,
        config: WidgetConfiguration,
        colors: ResolvedWidgetColors,
        tf: Typeface,
        devices: List<MyBluetoothDevice>,
        style: Int
    ) {
        val count = devices.size.coerceAtLeast(1)
        val density = context.resources.displayMetrics.density
        val pad = (config.widgetPadding * density).coerceAtLeast(2f)
        val gap = (config.itemSpacing * density).coerceAtLeast(0f)
        val rowH = ((h - 2 * pad - gap * (count - 1)) / count).coerceAtLeast(16f)
        val barCorner = if (style >= 11) rowH * 0.45f else rowH * 0.22f

        devices.forEachIndexed { idx, dev ->
            val top = pad + idx * (rowH + gap)
            val pct = dev.batteryLevel.coerceIn(0, 100)
            val isLow = config.showAlertRed && pct in 0..15 && dev.deviceType <= 1
            val activeColor = if (isLow) Color.parseColor("#FF453A") else colors.progress

            val trackRect = RectF(pad, top, w - pad, top + rowH)
            val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.track }
            canvas.drawRoundRect(trackRect, barCorner, barCorner, trackPaint)

            val fillW = (w - 2 * pad) * (pct / 100f)
            if (fillW > 2f) {
                val fillRect = RectF(pad, top, pad + fillW, top + rowH)
                val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = activeColor }
                canvas.drawRoundRect(fillRect, barCorner, barCorner, fillPaint)
            }

            val iconSize = (rowH * 0.55f).toInt().coerceAtLeast(16)
            drawTintedIcon(
                context,
                canvas,
                DeviceConstants.getIconRes(dev.iconResName),
                pad + rowH * 0.5f,
                top + rowH / 2f,
                iconSize,
                colors.text
            )

            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.text
                typeface = tf
                textSize = (config.fontSize * context.resources.displayMetrics.scaledDensity)
                    .coerceAtMost(rowH * 0.42f)
            }
            val textY = top + rowH / 2f + textPaint.textSize * 0.35f
            if (config.showDeviceNames) {
                textPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(dev.displayName.take(14), pad + rowH * 0.95f, textY, textPaint)
            }
            if (config.showPercentage) {
                textPaint.textAlign = Paint.Align.RIGHT
                val pctStr = if (dev.isCharging && config.showChargingIndicator) "${pct}% ⚡" else "${pct}%"
                canvas.drawText(pctStr, w - pad * 1.4f, textY, textPaint)
            }
        }
    }

    private fun renderStyleTwoCircles(
        context: Context,
        canvas: Canvas,
        w: Int,
        h: Int,
        config: WidgetConfiguration,
        colors: ResolvedWidgetColors,
        tf: Typeface,
        devices: List<MyBluetoothDevice>,
        style: Int
    ) {
        val count = devices.size.coerceAtLeast(1)
        val density = context.resources.displayMetrics.density
        val pad = (config.widgetPadding * density).coerceAtLeast(2f)
        val gap = (config.itemSpacing * density).coerceAtLeast(0f)
        val slotW = ((w - 2 * pad - gap * (count - 1)) / count).coerceAtLeast(20f)
        val radius = min(slotW, h * 0.65f) * 0.38f

        devices.forEachIndexed { idx, dev ->
            val cx = pad + slotW * idx + slotW / 2f + gap * idx
            val cy = h * 0.44f
            val pct = dev.batteryLevel.coerceIn(0, 100)
            val isLow = config.showAlertRed && pct in 0..15 && dev.deviceType <= 1
            val activeColor = if (isLow) Color.parseColor("#FF453A") else colors.progress

            val strokeW = radius * 0.24f
            val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.track
                setStyle(Paint.Style.STROKE)
                strokeWidth = strokeW
            }
            val progPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = activeColor
                setStyle(Paint.Style.STROKE)
                strokeWidth = strokeW
                strokeCap = Paint.Cap.ROUND
            }
            val oval = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
            if (style >= 16) {
                // Gauge arc (270 degrees)
                canvas.drawArc(oval, 135f, 270f, false, trackPaint)
                canvas.drawArc(oval, 135f, 270f * (pct / 100f), false, progPaint)
            } else {
                canvas.drawArc(oval, 0f, 360f, false, trackPaint)
                canvas.drawArc(oval, -90f, 360f * (pct / 100f), false, progPaint)
            }

            drawTintedIcon(
                context,
                canvas,
                DeviceConstants.getIconRes(dev.iconResName),
                cx,
                cy,
                (radius * 0.9f).toInt(),
                colors.icon
            )

            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isLow) activeColor else colors.text
                typeface = tf
                textAlign = Paint.Align.CENTER
                textSize = (config.fontSize * context.resources.displayMetrics.scaledDensity)
                    .coerceAtMost(h * 0.16f)
            }
            if (config.showPercentage) {
                val pctStr = if (dev.isCharging && config.showChargingIndicator) "${pct}% ⚡" else "${pct}%"
                canvas.drawText(pctStr, cx, cy + radius + textPaint.textSize * 1.2f, textPaint)
            }
        }
    }

    private fun drawTintedIcon(
        context: Context,
        canvas: Canvas,
        resId: Int,
        cx: Float,
        cy: Float,
        sizePx: Int,
        tintColor: Int
    ) {
        val drawable = ContextCompat.getDrawable(context, resId)?.mutate() ?: return
        drawable.setTint(tintColor)
        val half = sizePx / 2
        drawable.setBounds(
            (cx - half).toInt(),
            (cy - half).toInt(),
            (cx + half).toInt(),
            (cy + half).toInt()
        )
        drawable.draw(canvas)
    }
}
