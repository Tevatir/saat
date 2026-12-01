package com.klasiksaat.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews

class ClockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        ClockTickService.startIfNeeded(context)
        for (appWidgetId in appWidgetIds) {
            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            updateWidgetInstance(context, appWidgetManager, appWidgetId, options)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        // Kullanıcı ekran üzerinde widget boyutunu değiştirdiğinde yüksek çözünürlüklü yeniden çizim
        updateWidgetInstance(context, appWidgetManager, appWidgetId, newOptions)
    }

    override fun onDisabled(context: Context) {
        context.stopService(Intent(context, ClockTickService::class.java))
    }

    companion object {
        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ClockWidgetProvider::class.java))
            for (id in ids) {
                updateWidgetInstance(context, manager, id, manager.getAppWidgetOptions(id))
            }
        }

        fun updateWidgetInstance(
            context: Context,
            manager: AppWidgetManager,
            appWidgetId: Int,
            options: Bundle
        ) {
            val minWidthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180)
            val minHeightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 180)
            val density = context.resources.displayMetrics.density
            val targetPx = (minOf(minWidthDp, minHeightDp) * density).toInt().coerceIn(280, 960)

            val prefs = ClockConfigStore.load(context)
            val bitmap = ClockRenderer.renderClockBitmap(targetPx, prefs)

            val views = RemoteViews(context.packageName, R.layout.widget_analog_clock)
            views.setImageViewBitmap(R.id.clock_dial_image, bitmap)

            // Widget'a dokunulduğunda saat dilimi kilit ekranını veya ayarları aç
            val clickIntent = if (prefs.unlockEnabled) {
                Intent(context, DialLockActivity::class.java)
            } else {
                Intent(context, WidgetConfigActivity::class.java)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                clickIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            manager.updateAppWidget(appWidgetId, views)
        }
    }
}
