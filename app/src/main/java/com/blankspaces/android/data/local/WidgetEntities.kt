package com.blankspaces.android.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.blankspaces.android.domain.model.CornerStyle
import com.blankspaces.android.domain.model.TextAlignOption
import com.blankspaces.android.domain.model.WidgetFont
import com.blankspaces.android.domain.model.WidgetStyle
import com.blankspaces.android.domain.model.WidgetType

@Entity(tableName = "widget_configs")
data class WidgetConfigEntity(
    @PrimaryKey
    val appWidgetId: Int,
    val widgetType: String = WidgetType.TEXT_LAUNCHER.name,
    val title: String = "",
    val useGlobalStyle: Boolean = true,
    val backgroundColor: Int = 0xFF000000.toInt(),
    val backgroundAlpha: Int = 0,
    val textColor: Int = 0xFFFFFFFF.toInt(),
    val textSizeSp: Float = 20f,
    val alignment: String = TextAlignOption.START.name,
    val font: String = WidgetFont.CAIRO.name,
    val itemSpacingDp: Int = 10,
    val cornerStyle: String = CornerStyle.ROUNDED.name,
    val intentionText: String = "",
    val showBattery: Boolean = true,
    val showDate: Boolean = true,
    val use24HourFormat: Boolean = false
) {
    fun toWidgetType(): WidgetType =
        runCatching { WidgetType.valueOf(widgetType) }.getOrDefault(WidgetType.TEXT_LAUNCHER)

    fun toLocalStyle(): WidgetStyle = WidgetStyle(
        backgroundColor = backgroundColor,
        backgroundAlpha = backgroundAlpha,
        textColor = textColor,
        textSizeSp = textSizeSp,
        alignment = runCatching { TextAlignOption.valueOf(alignment) }.getOrDefault(TextAlignOption.START),
        font = runCatching { WidgetFont.valueOf(font) }.getOrDefault(WidgetFont.CAIRO),
        itemSpacingDp = itemSpacingDp,
        cornerStyle = runCatching { CornerStyle.valueOf(cornerStyle) }.getOrDefault(CornerStyle.ROUNDED)
    )
}

@Entity(tableName = "launcher_app_items")
data class LauncherAppItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val appWidgetId: Int,
    val packageName: String,
    val customLabel: String,
    val position: Int
)
