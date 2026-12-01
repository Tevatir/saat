package com.klasiksaat.widget

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.graphics.*
import android.os.Build
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class DialLockActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT

        setContentView(AnalogLockDialView(this))
    }

    inner class AnalogLockDialView(context: Context) : View(context) {
        private val prefs = ClockConfigStore.load(context)
        private val visitedNodes = mutableListOf<Int>()
        private var currentTouchX = -1f
        private var currentTouchY = -1f
        private var isDrawing = false

        private val patternPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#3B82F6")
            style = Paint.Style.STROKE
            strokeWidth = 14f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val size = (minOf(width, height) * 0.78f).toInt()
            val bmp = ClockRenderer.renderClockBitmap(size, prefs)
            val left = (width - size) / 2f
            val top = (height - size) / 2f
            canvas.drawBitmap(bmp, left, top, null)

            // Çizilen saat desenini (ör. 1 -> Merkez -> 5) ekranda göster
            if (prefs.unlockMethod == "clock_pattern" && visitedNodes.isNotEmpty()) {
                val path = Path()
                visitedNodes.forEachIndexed { index, node ->
                    val pt = getNodePoint(node, size)
                    if (index == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                }
                if (isDrawing && currentTouchX >= 0f) {
                    path.lineTo(currentTouchX, currentTouchY)
                }
                canvas.drawPath(path, patternPaint)
            }

            postInvalidateDelayed(if (prefs.smoothSweep) 50L else 1000L)
        }

        private fun getNodePoint(node: Int, dialSize: Int): PointF {
            val cx = width / 2f
            val cy = height / 2f
            if (node == 0) return PointF(cx, cy)
            val nodeR = dialSize * 0.31f
            val rad = Math.toRadians(((node % 12) * 30 - 90).toDouble())
            return PointF(
                (cx + cos(rad) * nodeR).toFloat(),
                (cy + sin(rad) * nodeR).toFloat()
            )
        }

        private fun hitTestNode(x: Float, y: Float, dialSize: Int): Int? {
            val cx = width / 2f
            val cy = height / 2f
            val hitRadius = dialSize * 0.085f
            if (hypot(x - cx, y - cy) <= hitRadius) return 0
            for (h in 1..12) {
                val pt = getNodePoint(h, dialSize)
                if (hypot(x - pt.x, y - pt.y) <= hitRadius) return h
            }
            return null
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            val dialSize = (minOf(width, height) * 0.78f).toInt()

            if (prefs.unlockMethod == "clock_pattern") {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        visitedNodes.clear()
                        isDrawing = true
                        currentTouchX = event.x
                        currentTouchY = event.y
                        hitTestNode(event.x, event.y, dialSize)?.let { visitedNodes.add(it) }
                        invalidate()
                    }
                    MotionEvent.ACTION_MOVE -> {
                        currentTouchX = event.x
                        currentTouchY = event.y
                        hitTestNode(event.x, event.y, dialSize)?.let { node ->
                            if (visitedNodes.lastOrNull() != node) visitedNodes.add(node)
                        }
                        invalidate()
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        isDrawing = false
                        val outer = visitedNodes.filter { it != 0 }
                        val targetMinNode = if (prefs.patternMinute == 0) 12 else prefs.patternMinute / 5
                        val matched = if (prefs.patternHour == targetMinNode) {
                            outer.firstOrNull() == prefs.patternHour &&
                                outer.lastOrNull() == targetMinNode &&
                                visitedNodes.contains(0)
                        } else {
                            outer.size >= 2 &&
                                outer.first() == prefs.patternHour &&
                                outer.last() == targetMinNode
                        }
                        if (matched) {
                            unlockDevice()
                        } else {
                            Toast.makeText(context, "Desen eşleşmedi", Toast.LENGTH_SHORT).show()
                        }
                        visitedNodes.clear()
                        invalidate()
                    }
                }
                return true
            }

            if (event.action == MotionEvent.ACTION_UP) {
                val cx = width / 2f
                val cy = height / 2f
                val dx = event.x - cx
                val dy = event.y - cy
                val radius = minOf(width, height) * 0.39f
                val dist = hypot(dx, dy)

                if (dist in (radius * 0.2f)..(radius * 1.05f)) {
                    var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 90.0
                    if (deg < 0) deg += 360.0
                    val tappedHour = ((deg / 30.0).toInt() % 12).let { if (it == 0) 12 else it }

                    if (isHourInSecretRange(tappedHour, prefs.secretStartHour, prefs.secretEndHour)) {
                        unlockDevice()
                    } else {
                        Toast.makeText(context, "Yanlış saat dilimi", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            return true
        }

        private fun isHourInSecretRange(hour: Int, start: Int, end: Int): Boolean {
            return if (start <= end) {
                hour in start..end
            } else {
                hour >= start || hour <= end
            }
        }

        private fun unlockDevice() {
            val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && km.isKeyguardLocked) {
                km.requestDismissKeyguard(this@DialLockActivity, object : KeyguardManager.KeyguardDismissCallback() {
                    override fun onDismissSucceeded() {
                        finish()
                    }
                })
            } else {
                finish()
            }
        }
    }
}
