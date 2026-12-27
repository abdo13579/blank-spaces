package com.blankspaces.android.widget

import android.content.Context
import android.content.Intent
import android.appwidget.AppWidgetManager
import android.util.TypedValue
import android.view.Gravity
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.blankspaces.android.BlankSpacesApp
import com.blankspaces.android.R
import com.blankspaces.android.data.local.LauncherAppItemEntity
import com.blankspaces.android.domain.WidgetStyleResolver
import com.blankspaces.android.domain.model.WidgetStyle
import kotlinx.coroutines.runBlocking

class TextLauncherRemoteViewsService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        return TextLauncherViewsFactory(applicationContext, appWidgetId)
    }
}

private class TextLauncherViewsFactory(
    private val context: Context,
    private val appWidgetId: Int
) : RemoteViewsService.RemoteViewsFactory {

    private var items: List<LauncherAppItemEntity> = emptyList()
    private var resolvedStyle: WidgetStyle = WidgetStyle()

    override fun onCreate() = Unit

    override fun onDataSetChanged() {
        val container = (context.applicationContext as BlankSpacesApp).container
        runBlocking {
            val config = container.widgetDao.getConfig(appWidgetId)
            val globalStyle = container.preferencesRepository.getGlobalStyleSnapshot()
            resolvedStyle = WidgetStyleResolver.resolve(config, globalStyle)
            items = container.widgetDao.getAppsForWidget(appWidgetId)
        }
    }

    override fun onDestroy() {
        items = emptyList()
    }

    override fun getCount(): Int = items.size

    override fun getViewAt(position: Int): RemoteViews {
        val item = items.getOrNull(position) ?: return RemoteViews(
            context.packageName,
            WidgetStyleHelper.appItemLayoutFor(resolvedStyle.font)
        )

        val views = RemoteViews(
            context.packageName,
            WidgetStyleHelper.appItemLayoutFor(resolvedStyle.font)
        )
        views.setTextViewText(R.id.item_label, item.customLabel)
        views.setTextColor(R.id.item_label, resolvedStyle.textColor)
        views.setTextViewTextSize(R.id.item_label, TypedValue.COMPLEX_UNIT_SP, resolvedStyle.textSizeSp)

        val gravity = WidgetStyleHelper.horizontalGravityFor(resolvedStyle.alignment) or Gravity.CENTER_VERTICAL
        views.setInt(R.id.item_container, "setGravity", gravity)

        val paddingPx = (resolvedStyle.itemSpacingDp * context.resources.displayMetrics.density).toInt()
        views.setViewPadding(R.id.item_container, 4, paddingPx / 2, 4, paddingPx / 2)

        val fillInIntent = Intent().apply {
            putExtra(LaunchAppActivity.EXTRA_PACKAGE_NAME, item.packageName)
        }
        views.setOnClickFillInIntent(R.id.item_container, fillInIntent)
        views.setOnClickFillInIntent(R.id.item_label, fillInIntent)

        return views
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 10
    override fun getItemId(position: Int): Long = items.getOrNull(position)?.id ?: position.toLong()
    override fun hasStableIds(): Boolean = true
}
