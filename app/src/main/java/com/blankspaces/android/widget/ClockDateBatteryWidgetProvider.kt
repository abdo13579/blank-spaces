package com.blankspaces.android.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.util.TypedValue
import android.view.Gravity
import android.widget.RemoteViews
import com.blankspaces.android.BlankSpacesApp
import com.blankspaces.android.R
import com.blankspaces.android.WidgetConfigActivity
import com.blankspaces.android.data.local.WidgetConfigEntity
import com.blankspaces.android.domain.WidgetStyleResolver
import com.blankspaces.android.domain.model.WidgetType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ClockDateBatteryWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ClockDateBatteryWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                onUpdate(context, manager, ids)
            }
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                for (widgetId in appWidgetIds) {
                    updateWidget(context, appWidgetManager, widgetId)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = (context.applicationContext as BlankSpacesApp).container.widgetDao
                for (id in appWidgetIds) {
                    dao.deleteWidgetCompletely(id)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        suspend fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val container = (context.applicationContext as BlankSpacesApp).container
            var config = container.widgetDao.getConfig(appWidgetId)
            if (config == null) {
                config = WidgetConfigEntity(
                    appWidgetId = appWidgetId,
                    widgetType = WidgetType.CLOCK_DATE_BATTERY.name,
                    title = context.getString(R.string.widget_clock_name)
                )
                container.widgetDao.upsertConfig(config)
            }
            val globalStyle = container.preferencesRepository.getGlobalStyleSnapshot()
            val style = WidgetStyleResolver.resolve(config, globalStyle)

            val views = RemoteViews(context.packageName, R.layout.widget_clock_date_battery)
            WidgetStyleHelper.applyBackground(views, style)

            val gravity = WidgetStyleHelper.horizontalGravityFor(style.alignment) or Gravity.CENTER_VERTICAL
            views.setInt(R.id.widget_content, "setGravity", gravity)
            views.removeAllViews(R.id.widget_content)

            // 1. TextClock with chosen font
            val clockView = RemoteViews(context.packageName, WidgetStyleHelper.clockLayoutFor(style.font))
            val timeFormat = if (config.use24HourFormat) "HH:mm" else "h:mm"
            clockView.setCharSequence(R.id.widget_dynamic_clock, "setFormat12Hour", timeFormat)
            clockView.setCharSequence(R.id.widget_dynamic_clock, "setFormat24Hour", timeFormat)
            clockView.setTextColor(R.id.widget_dynamic_clock, style.textColor)
            clockView.setTextViewTextSize(
                R.id.widget_dynamic_clock,
                TypedValue.COMPLEX_UNIT_SP,
                (style.textSizeSp * 1.85f).coerceIn(26f, 56f)
            )
            views.addView(R.id.widget_content, clockView)

            // 2. Date & Battery subtitle
            val parts = mutableListOf<String>()
            if (config.showDate) {
                val dateFmt = SimpleDateFormat("EEEE، d MMMM", Locale.getDefault())
                parts.add(dateFmt.format(Date()))
            }
            if (config.showBattery) {
                val pct = readBatteryPercent(context)
                if (pct >= 0) parts.add("$pct%")
            }
            if (parts.isNotEmpty()) {
                val subView = RemoteViews(context.packageName, WidgetStyleHelper.textLayoutFor(style.font))
                subView.setTextViewText(R.id.widget_dynamic_text, parts.joinToString("  •  "))
                subView.setTextColor(R.id.widget_dynamic_text, WidgetStyleHelper.withAlpha(style.textColor, 0.75f))
                subView.setTextViewTextSize(
                    R.id.widget_dynamic_text,
                    TypedValue.COMPLEX_UNIT_SP,
                    (style.textSizeSp * 0.72f).coerceIn(12f, 22f)
                )
                views.addView(R.id.widget_content, subView)
            }

            // Tap to edit clock widget
            val configIntent = Intent(context, WidgetConfigActivity::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                appWidgetId + 20_000,
                configIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pi)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun readBatteryPercent(context: Context): Int {
            val status = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                ?: return -1
            val level = status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = status.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            return if (level >= 0 && scale > 0) (level * 100) / scale else -1
        }
    }
}
