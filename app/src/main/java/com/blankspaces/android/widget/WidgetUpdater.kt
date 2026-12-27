package com.blankspaces.android.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import com.blankspaces.android.domain.model.WidgetType

object WidgetUpdater {

    suspend fun updateWidget(context: Context, appWidgetId: Int, type: WidgetType) {
        val manager = AppWidgetManager.getInstance(context)
        when (type) {
            WidgetType.TEXT_LAUNCHER -> TextLauncherWidgetProvider.updateWidget(context, manager, appWidgetId)
            WidgetType.BLANK_SPACER -> {
                val views = android.widget.RemoteViews(context.packageName, com.blankspaces.android.R.layout.widget_blank_spacer)
                manager.updateAppWidget(appWidgetId, views)
            }
            WidgetType.CLOCK_DATE_BATTERY -> ClockDateBatteryWidgetProvider.updateWidget(context, manager, appWidgetId)
            WidgetType.SCREEN_TIME -> ScreenTimeWidgetProvider.updateWidget(context, manager, appWidgetId)
            WidgetType.INTENTION -> IntentionWidgetProvider.updateWidget(context, manager, appWidgetId)
        }
    }

    suspend fun updateAllWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        for (id in manager.getAppWidgetIds(ComponentName(context, TextLauncherWidgetProvider::class.java))) {
            TextLauncherWidgetProvider.updateWidget(context, manager, id)
        }
        for (id in manager.getAppWidgetIds(ComponentName(context, ClockDateBatteryWidgetProvider::class.java))) {
            ClockDateBatteryWidgetProvider.updateWidget(context, manager, id)
        }
        for (id in manager.getAppWidgetIds(ComponentName(context, ScreenTimeWidgetProvider::class.java))) {
            ScreenTimeWidgetProvider.updateWidget(context, manager, id)
        }
        for (id in manager.getAppWidgetIds(ComponentName(context, IntentionWidgetProvider::class.java))) {
            IntentionWidgetProvider.updateWidget(context, manager, id)
        }
    }

    suspend fun updateScreenTimeAndClockWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        for (id in manager.getAppWidgetIds(ComponentName(context, ClockDateBatteryWidgetProvider::class.java))) {
            ClockDateBatteryWidgetProvider.updateWidget(context, manager, id)
        }
        for (id in manager.getAppWidgetIds(ComponentName(context, ScreenTimeWidgetProvider::class.java))) {
            ScreenTimeWidgetProvider.updateWidget(context, manager, id)
        }
    }

    fun requestPinWidget(context: Context, type: WidgetType): Boolean {
        val manager = AppWidgetManager.getInstance(context)
        if (!manager.isRequestPinAppWidgetSupported) return false
        val providerClass = when (type) {
            WidgetType.TEXT_LAUNCHER -> TextLauncherWidgetProvider::class.java
            WidgetType.BLANK_SPACER -> BlankSpacerWidgetProvider::class.java
            WidgetType.CLOCK_DATE_BATTERY -> ClockDateBatteryWidgetProvider::class.java
            WidgetType.SCREEN_TIME -> ScreenTimeWidgetProvider::class.java
            WidgetType.INTENTION -> IntentionWidgetProvider::class.java
        }
        return manager.requestPinAppWidget(ComponentName(context, providerClass), null, null)
    }

    fun detectWidgetType(context: Context, appWidgetId: Int): WidgetType {
        val manager = AppWidgetManager.getInstance(context)
        val info = manager.getAppWidgetInfo(appWidgetId) ?: return WidgetType.TEXT_LAUNCHER
        return when (info.provider.className) {
            TextLauncherWidgetProvider::class.java.name -> WidgetType.TEXT_LAUNCHER
            BlankSpacerWidgetProvider::class.java.name -> WidgetType.BLANK_SPACER
            ClockDateBatteryWidgetProvider::class.java.name -> WidgetType.CLOCK_DATE_BATTERY
            ScreenTimeWidgetProvider::class.java.name -> WidgetType.SCREEN_TIME
            IntentionWidgetProvider::class.java.name -> WidgetType.INTENTION
            else -> WidgetType.TEXT_LAUNCHER
        }
    }
}
