package com.blankspaces.android.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.widget.RemoteViews
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.blankspaces.android.BlankSpacesApp
import com.blankspaces.android.R
import com.blankspaces.android.data.local.WidgetConfigEntity
import com.blankspaces.android.domain.WidgetStyleResolver
import com.blankspaces.android.domain.model.WidgetType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class ScreenTimeWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ScreenTimeWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                onUpdate(context, manager, ids)
            }
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        schedulePeriodicUpdates(context)
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        schedulePeriodicUpdates(context)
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
        const val ACTION_REFRESH = "com.blankspaces.android.ACTION_REFRESH_SCREEN_TIME"
        private const val WORK_NAME = "blank_spaces_screen_time_refresh"

        fun schedulePeriodicUpdates(context: Context) {
            val request = PeriodicWorkRequestBuilder<ScreenTimeUpdateWorker>(15, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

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
                    widgetType = WidgetType.SCREEN_TIME.name,
                    title = context.getString(R.string.widget_screen_time_name)
                )
                container.widgetDao.upsertConfig(config)
            }
            val globalStyle = container.preferencesRepository.getGlobalStyleSnapshot()
            val style = WidgetStyleResolver.resolve(config, globalStyle)

            val views = RemoteViews(context.packageName, R.layout.widget_screen_time)
            WidgetStyleHelper.applyBackground(views, style)

            val gravity = WidgetStyleHelper.horizontalGravityFor(style.alignment) or Gravity.CENTER_VERTICAL
            views.setInt(R.id.widget_content, "setGravity", gravity)
            views.removeAllViews(R.id.widget_content)

            val hasPerm = container.screenTimeRepository.hasUsageStatsPermission()
            if (!hasPerm) {
                val promptView = RemoteViews(context.packageName, WidgetStyleHelper.textLayoutFor(style.font))
                promptView.setTextViewText(R.id.widget_dynamic_text, context.getString(R.string.widget_grant_usage_access))
                promptView.setTextColor(R.id.widget_dynamic_text, style.textColor)
                promptView.setTextViewTextSize(
                    R.id.widget_dynamic_text,
                    TypedValue.COMPLEX_UNIT_SP,
                    (style.textSizeSp * 0.85f).coerceIn(13f, 22f)
                )
                views.addView(R.id.widget_content, promptView)

                val permIntent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                val pi = PendingIntent.getActivity(
                    context,
                    appWidgetId + 30_000,
                    permIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_root, pi)
            } else {
                val labelView = RemoteViews(context.packageName, WidgetStyleHelper.textLayoutFor(style.font))
                labelView.setTextViewText(R.id.widget_dynamic_text, context.getString(R.string.widget_screen_time_label))
                labelView.setTextColor(R.id.widget_dynamic_text, WidgetStyleHelper.withAlpha(style.textColor, 0.7f))
                labelView.setTextViewTextSize(
                    R.id.widget_dynamic_text,
                    TypedValue.COMPLEX_UNIT_SP,
                    (style.textSizeSp * 0.65f).coerceIn(11f, 18f)
                )
                views.addView(R.id.widget_content, labelView)

                val timeStr = container.screenTimeRepository.getFormattedTodayScreenTime()
                val valueView = RemoteViews(context.packageName, WidgetStyleHelper.textLayoutFor(style.font))
                valueView.setTextViewText(R.id.widget_dynamic_text, timeStr)
                valueView.setTextColor(R.id.widget_dynamic_text, style.textColor)
                valueView.setTextViewTextSize(
                    R.id.widget_dynamic_text,
                    TypedValue.COMPLEX_UNIT_SP,
                    (style.textSizeSp * 1.25f).coerceIn(18f, 36f)
                )
                views.addView(R.id.widget_content, valueView)

                val refreshIntent = Intent(context, ScreenTimeWidgetProvider::class.java).apply {
                    action = ACTION_REFRESH
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    appWidgetId + 31_000,
                    refreshIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_root, pi)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

class ScreenTimeUpdateWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        WidgetUpdater.updateScreenTimeAndClockWidgets(applicationContext)
        return Result.success()
    }
}
