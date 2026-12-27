package com.blankspaces.android.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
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

class TextLauncherWidgetProvider : AppWidgetProvider() {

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
                    widgetType = WidgetType.TEXT_LAUNCHER.name,
                    title = context.getString(R.string.widget_text_launcher_name)
                )
                container.widgetDao.upsertConfig(config)
            }
            val globalStyle = container.preferencesRepository.getGlobalStyleSnapshot()
            val style = WidgetStyleResolver.resolve(config, globalStyle)

            val views = RemoteViews(context.packageName, R.layout.widget_text_launcher)
            WidgetStyleHelper.applyBackground(views, style)
            views.setTextColor(R.id.widget_empty_text, WidgetStyleHelper.withAlpha(style.textColor, 0.8f))

            val serviceIntent = Intent(context, TextLauncherRemoteViewsService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME))
            }
            views.setRemoteAdapter(R.id.widget_app_list, serviceIntent)
            views.setEmptyView(R.id.widget_app_list, R.id.widget_empty_view)

            // Template PendingIntent for launching apps directly when an item is tapped
            val launchIntent = Intent(context, LaunchAppActivity::class.java)
            val launchPendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )
            views.setPendingIntentTemplate(R.id.widget_app_list, launchPendingIntent)

            // Tapping any empty area in the widget (root, background, or empty view) opens the editor
            val configIntent = Intent(context, WidgetConfigActivity::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val configPendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId + 10_000,
                configIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, configPendingIntent)
            views.setOnClickPendingIntent(R.id.widget_bg, configPendingIntent)
            views.setOnClickPendingIntent(R.id.widget_empty_view, configPendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
            appWidgetManager.notifyAppWidgetViewDataChanged(appWidgetId, R.id.widget_app_list)
        }
    }
}
