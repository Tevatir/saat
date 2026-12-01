package com.klasiksaat.widget

import android.graphics.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object ClockRenderer {

    private val romanNumerals = arrayOf(
        "XII", "I", "II", "III", "IV", "V",
        "VI", "VII", "VIII", "IX", "X", "XI"
    )

    fun renderClockBitmap(sizePx: Int, prefs: ClockPrefs): Bitmap {
        val safeSize = sizePx.coerceIn(200, 1024)
        val bitmap = Bitmap.createBitmap(safeSize, safeSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)

        val cx = safeSize / 2f
        val cy = safeSize / 2f
        val radius = min(cx, cy) * 0.90f

        // 1. Özelleştirilebilir şeffaf arka plan
        if (prefs.bgAlphaPercent > 0) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = prefs.bgTintColor
                alpha = ((prefs.bgAlphaPercent / 100f) * 255).toInt()
            }
            canvas.drawCircle(cx, cy, radius, bgPaint)
        }

        // 2. Dış çerçeve (Bezel)
        if (prefs.bezelWidthDp > 0f && prefs.bezelAlphaPercent > 0) {
            val bezelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = (safeSize / 240f) * prefs.bezelWidthDp
                color = prefs.markerColor
                alpha = ((prefs.bezelAlphaPercent / 100f) * 255).toInt()
            }
            canvas.drawCircle(cx, cy, radius, bezelPaint)
        }

        // 3. Saat ve dakika indeks çizgileri (12, 3, 6, 9 mavi)
        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = prefs.markerColor
            strokeCap = Paint.Cap.ROUND
            if (prefs.textShadow) {
                setShadowLayer(safeSize * 0.015f, 0f, safeSize * 0.006f, Color.argb(130, 0, 0, 0))
            }
        }

        for (i in 0 until 60) {
            val isHour = i % 5 == 0
            val isCardinal = i % 15 == 0
            val angle = Math.toRadians((i * 6 - 90).toDouble())
            val outerR = radius * 0.92f
            val innerR = when {
                isHour && prefs.dialStyle == DialStyle.SWISS -> radius * 0.78f
                isHour -> radius * 0.82f
                else -> radius * 0.88f
            }
            tickPaint.color = if (isCardinal) prefs.cardinalColor else prefs.markerColor
            tickPaint.strokeWidth = if (isHour) safeSize * 0.014f else safeSize * 0.005f
            tickPaint.alpha = if (isHour) 245 else 155

            val x1 = (cx + cos(angle) * innerR).toFloat()
            val y1 = (cy + sin(angle) * innerR).toFloat()
            val x2 = (cx + cos(angle) * outerR).toFloat()
            val y2 = (cy + sin(angle) * outerR).toFloat()
            canvas.drawLine(x1, y1, x2, y2, tickPaint)
        }

        // 4. Kadran rakamları (12, 3, 6, 9 mavi renkli)
        if (prefs.showNumbers) {
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textAlign = Paint.Align.CENTER
                textSize = if (prefs.dialStyle == DialStyle.ROMAN) radius * 0.14f else radius * 0.16f
                typeface = if (prefs.dialStyle == DialStyle.ROMAN) Typeface.SERIF else Typeface.SANS_SERIF
                if (prefs.textShadow) {
                    setShadowLayer(safeSize * 0.016f, 0f, safeSize * 0.006f, Color.argb(140, 0, 0, 0))
                }
            }
            val textR = radius * 0.66f
            for (h in 0 until 12) {
                val isCardinal = h % 3 == 0
                val label = when {
                    prefs.dialStyle == DialStyle.ROMAN -> romanNumerals[h]
                    prefs.dialStyle == DialStyle.BAUHAUS && !isCardinal -> continue
                    h == 0 -> "12"
                    else -> h.toString()
                }
                textPaint.color = if (isCardinal) prefs.cardinalColor else prefs.markerColor
                textPaint.isFakeBoldText = isCardinal
                val angle = Math.toRadians((h * 30 - 90).toDouble())
                val tx = (cx + cos(angle) * textR).toFloat()
                val ty = (cy + sin(angle) * textR - (textPaint.descent() + textPaint.ascent()) / 2f).toFloat()
                canvas.drawText(label, tx, ty, textPaint)
            }
        }

        // 5. Güncel zamanı hesapla ve orta alt kısma gün/ay (ör. 30/11) çiz
        val cal = Calendar.getInstance()
        if (prefs.showDate) {
            val dateStr = SimpleDateFormat("dd/MM", Locale.getDefault()).format(cal.time)
            val dateBoxW = radius * 0.36f
            val dateBoxH = radius * 0.15f
            val dateCy = cy + radius * 0.34f
            val dateRect = RectF(cx - dateBoxW / 2f, dateCy - dateBoxH / 2f, cx + dateBoxW / 2f, dateCy + dateBoxH / 2f)

            val dateBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = Color.argb(38, 15, 23, 42)
            }
            val dateBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = safeSize * 0.004f
                color = prefs.markerColor
                alpha = 90
            }
            val dateTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = prefs.markerColor
                textAlign = Paint.Align.CENTER
                textSize = radius * 0.095f
                typeface = Typeface.MONOSPACE
                isFakeBoldText = true
                if (prefs.textShadow) {
                    setShadowLayer(safeSize * 0.012f, 0f, safeSize * 0.004f, Color.argb(140, 0, 0, 0))
                }
            }
            canvas.drawRoundRect(dateRect, safeSize * 0.016f, safeSize * 0.016f, dateBgPaint)
            canvas.drawRoundRect(dateRect, safeSize * 0.016f, safeSize * 0.016f, dateBorderPaint)
            val dateTy = dateCy - (dateTextPaint.descent() + dateTextPaint.ascent()) / 2f
            canvas.drawText(dateStr, cx, dateTy, dateTextPaint)
        }
        val millis = cal.get(Calendar.MILLISECOND)
        val sec = cal.get(Calendar.SECOND) + if (prefs.smoothSweep) millis / 1000f else 0f
        val min = cal.get(Calendar.MINUTE) + sec / 60f
        val hour = (cal.get(Calendar.HOUR) % 12) + min / 60f

        val handPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = prefs.handColor
            strokeCap = Paint.Cap.ROUND
            if (prefs.textShadow) {
                setShadowLayer(safeSize * 0.018f, 0f, safeSize * 0.008f, Color.argb(145, 0, 0, 0))
            }
        }

        // Akrep (Saat ibresi)
        val hourAngle = Math.toRadians((hour * 30 - 90).toDouble())
        handPaint.strokeWidth = safeSize * 0.026f
        canvas.drawLine(
            (cx - cos(hourAngle) * radius * 0.12f).toFloat(),
            (cy - sin(hourAngle) * radius * 0.12f).toFloat(),
            (cx + cos(hourAngle) * radius * 0.54f).toFloat(),
            (cy + sin(hourAngle) * radius * 0.54f).toFloat(),
            handPaint
        )

        // Yelkovan (Dakika ibresi)
        val minAngle = Math.toRadians((min * 6 - 90).toDouble())
        handPaint.strokeWidth = safeSize * 0.018f
        canvas.drawLine(
            (cx - cos(minAngle) * radius * 0.14f).toFloat(),
            (cy - sin(minAngle) * radius * 0.14f).toFloat(),
            (cx + cos(minAngle) * radius * 0.78f).toFloat(),
            (cy + sin(minAngle) * radius * 0.78f).toFloat(),
            handPaint
        )

        // 6. Kırmızı Saniye İbresi (Denge kuyruklu klasik tasarım)
        val secAngle = Math.toRadians((sec * 6 - 90).toDouble())
        val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = prefs.secondHandColor
            strokeWidth = (safeSize / 240f) * prefs.secondHandWidthDp
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(
            (cx - cos(secAngle) * radius * 0.22f).toFloat(),
            (cy - sin(secAngle) * radius * 0.22f).toFloat(),
            (cx + cos(secAngle) * radius * 0.86f).toFloat(),
            (cy + sin(secAngle) * radius * 0.86f).toFloat(),
            secPaint
        )

        // Merkez pimi
        secPaint.style = Paint.Style.FILL
        canvas.drawCircle(cx, cy, safeSize * 0.024f, secPaint)

        return bitmap
    }
}
