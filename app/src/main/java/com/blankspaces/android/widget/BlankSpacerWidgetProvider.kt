package com.blankspaces.android.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.blankspaces.android.BlankSpacesApp
import com.blankspaces.android.R
import com.blankspaces.android.data.local.WidgetConfigEntity
import com.blankspaces.android.domain.model.WidgetType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BlankSpacerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = (context.applicationContext as BlankSpacesApp).container.widgetDao
                for (widgetId in appWidgetIds) {
                    if (dao.getConfig(widgetId) == null) {
                        dao.upsertConfig(
                            WidgetConfigEntity(
                                appWidgetId = widgetId,
                                widgetType = WidgetType.BLANK_SPACER.name,
                                title = context.getString(R.string.widget_blank_spacer_name)
                            )
                        )
                    }
                    val views = RemoteViews(context.packageName, R.layout.widget_blank_spacer)
                    appWidgetManager.updateAppWidget(widgetId, views)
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
}
