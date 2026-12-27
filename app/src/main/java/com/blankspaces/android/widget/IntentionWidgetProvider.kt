package com.blankspaces.android.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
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

class IntentionWidgetProvider : AppWidgetProvider() {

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
                    widgetType = WidgetType.INTENTION.name,
                    title = context.getString(R.string.widget_intention_name),
                    intentionText = context.getString(R.string.widget_default_intention)
                )
                container.widgetDao.upsertConfig(config)
            }
            val globalStyle = container.preferencesRepository.getGlobalStyleSnapshot()
            val style = WidgetStyleResolver.resolve(config, globalStyle)

            val views = RemoteViews(context.packageName, R.layout.widget_intention)
            WidgetStyleHelper.applyBackground(views, style)

            val gravity = WidgetStyleHelper.horizontalGravityFor(style.alignment) or Gravity.CENTER_VERTICAL
            views.setInt(R.id.widget_content, "setGravity", gravity)
            views.removeAllViews(R.id.widget_content)

            val text = config.intentionText.ifBlank { context.getString(R.string.widget_default_intention) }
            val textView = RemoteViews(context.packageName, WidgetStyleHelper.textLayoutFor(style.font))
            textView.setTextViewText(R.id.widget_dynamic_text, text)
            textView.setTextColor(R.id.widget_dynamic_text, style.textColor)
            textView.setTextViewTextSize(
                R.id.widget_dynamic_text,
                TypedValue.COMPLEX_UNIT_SP,
                style.textSizeSp.coerceIn(14f, 34f)
            )
            views.addView(R.id.widget_content, textView)

            val configIntent = Intent(context, WidgetConfigActivity::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                appWidgetId + 40_000,
                configIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pi)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
