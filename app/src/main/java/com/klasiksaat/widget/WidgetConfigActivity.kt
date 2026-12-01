package com.klasiksaat.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class WidgetConfigActivity : AppCompatActivity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        var prefs = ClockConfigStore.load(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 72, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Klasik Saat Widget Ayarları"
            textSize = 20f
        }
        val alphaLabel = TextView(this).apply {
            text = "Arka Plan Opaklığı: %${prefs.bgAlphaPercent}"
            setPadding(0, 32, 0, 8)
        }
        val alphaSeek = SeekBar(this).apply {
            max = 100
            progress = prefs.bgAlphaPercent
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    prefs = prefs.copy(bgAlphaPercent = p)
                    alphaLabel.text = "Arka Plan Opaklığı: %$p"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        val patternLabel = TextView(this).apply {
            text = "Gizli Kilit Deseni: ${prefs.patternHour}:${prefs.patternMinute.toString().padStart(2, '0')}"
            setPadding(0, 32, 0, 8)
        }
        val hourSeek = SeekBar(this).apply {
            max = 11
            progress = (prefs.patternHour - 1).coerceIn(0, 11)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    prefs = prefs.copy(patternHour = p + 1)
                    patternLabel.text = "Gizli Kilit Deseni: ${prefs.patternHour}:${prefs.patternMinute.toString().padStart(2, '0')}"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        val minSeek = SeekBar(this).apply {
            max = 11
            progress = (prefs.patternMinute / 5).coerceIn(0, 11)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    prefs = prefs.copy(patternMinute = p * 5)
                    patternLabel.text = "Gizli Kilit Deseni: ${prefs.patternHour}:${prefs.patternMinute.toString().padStart(2, '0')}"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        val sweepSwitch = Switch(this).apply {
            text = "Akıcı Kırmızı Saniye İbresi"
            isChecked = prefs.smoothSweep
            setOnCheckedChangeListener { _, checked -> prefs = prefs.copy(smoothSweep = checked) }
        }

        val saveBtn = Button(this).apply {
            text = "Widget'ı Kaydet ve Uygula"
            setOnClickListener {
                ClockConfigStore.save(this@WidgetConfigActivity, prefs)
                ClockWidgetProvider.updateAllWidgets(this@WidgetConfigActivity)
                val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                setResult(RESULT_OK, resultValue)
                finish()
            }
        }

        root.addView(title)
        root.addView(alphaLabel)
        root.addView(alphaSeek)
        root.addView(patternLabel)
        root.addView(hourSeek)
        root.addView(minSeek)
        root.addView(sweepSwitch)
        root.addView(saveBtn)
        setContentView(root)
    }
}
