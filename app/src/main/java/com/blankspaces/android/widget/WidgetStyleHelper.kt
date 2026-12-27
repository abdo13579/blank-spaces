package com.blankspaces.android.widget

import android.graphics.Color
import android.view.Gravity
import android.widget.RemoteViews
import androidx.annotation.DrawableRes
import androidx.annotation.LayoutRes
import com.blankspaces.android.R
import com.blankspaces.android.domain.model.CornerStyle
import com.blankspaces.android.domain.model.TextAlignOption
import com.blankspaces.android.domain.model.WidgetFont
import com.blankspaces.android.domain.model.WidgetStyle

object WidgetStyleHelper {

    @LayoutRes
    fun appItemLayoutFor(font: WidgetFont): Int = when (font) {
        WidgetFont.CAIRO -> R.layout.widget_item_app_cairo
        WidgetFont.TAJAWAL -> R.layout.widget_item_app_tajawal
        WidgetFont.IBM_PLEX -> R.layout.widget_item_app_ibm_plex
        WidgetFont.AMIRI -> R.layout.widget_item_app_amiri
        WidgetFont.READEX -> R.layout.widget_item_app_readex
        WidgetFont.SYSTEM_DEFAULT -> R.layout.widget_item_app_sys_default
        WidgetFont.SYSTEM_LIGHT -> R.layout.widget_item_app_sys_light
        WidgetFont.SYSTEM_BOLD -> R.layout.widget_item_app_sys_bold
        WidgetFont.SYSTEM_SERIF -> R.layout.widget_item_app_sys_serif
        WidgetFont.SYSTEM_MONOSPACE -> R.layout.widget_item_app_sys_mono
    }

    @LayoutRes
    fun textLayoutFor(font: WidgetFont): Int = when (font) {
        WidgetFont.CAIRO -> R.layout.widget_text_cairo
        WidgetFont.TAJAWAL -> R.layout.widget_text_tajawal
        WidgetFont.IBM_PLEX -> R.layout.widget_text_ibm_plex
        WidgetFont.AMIRI -> R.layout.widget_text_amiri
        WidgetFont.READEX -> R.layout.widget_text_readex
        WidgetFont.SYSTEM_DEFAULT -> R.layout.widget_text_sys_default
        WidgetFont.SYSTEM_LIGHT -> R.layout.widget_text_sys_light
        WidgetFont.SYSTEM_BOLD -> R.layout.widget_text_sys_bold
        WidgetFont.SYSTEM_SERIF -> R.layout.widget_text_sys_serif
        WidgetFont.SYSTEM_MONOSPACE -> R.layout.widget_text_sys_mono
    }

    @LayoutRes
    fun clockLayoutFor(font: WidgetFont): Int = when (font) {
        WidgetFont.CAIRO -> R.layout.widget_clock_cairo
        WidgetFont.TAJAWAL -> R.layout.widget_clock_tajawal
        WidgetFont.IBM_PLEX -> R.layout.widget_clock_ibm_plex
        WidgetFont.AMIRI -> R.layout.widget_clock_amiri
        WidgetFont.READEX -> R.layout.widget_clock_readex
        WidgetFont.SYSTEM_DEFAULT -> R.layout.widget_clock_sys_default
        WidgetFont.SYSTEM_LIGHT -> R.layout.widget_clock_sys_light
        WidgetFont.SYSTEM_BOLD -> R.layout.widget_clock_sys_bold
        WidgetFont.SYSTEM_SERIF -> R.layout.widget_clock_sys_serif
        WidgetFont.SYSTEM_MONOSPACE -> R.layout.widget_clock_sys_mono
    }

    @DrawableRes
    fun backgroundDrawableFor(cornerStyle: CornerStyle): Int = when (cornerStyle) {
        CornerStyle.SHARP -> R.drawable.widget_bg_sharp
        CornerStyle.ROUNDED -> R.drawable.widget_bg_rounded
        CornerStyle.SOFT -> R.drawable.widget_bg_soft
    }

    fun horizontalGravityFor(align: TextAlignOption): Int = when (align) {
        TextAlignOption.START -> Gravity.START
        TextAlignOption.CENTER -> Gravity.CENTER_HORIZONTAL
        TextAlignOption.END -> Gravity.END
    }

    fun applyBackground(views: RemoteViews, style: WidgetStyle) {
        val rgbOnly = Color.rgb(
            Color.red(style.backgroundColor),
            Color.green(style.backgroundColor),
            Color.blue(style.backgroundColor)
        )
        views.setImageViewResource(R.id.widget_bg, backgroundDrawableFor(style.cornerStyle))
        views.setInt(R.id.widget_bg, "setColorFilter", rgbOnly)
        views.setInt(R.id.widget_bg, "setImageAlpha", style.backgroundAlpha.coerceIn(0, 255))
    }

    fun withAlpha(color: Int, alphaFraction: Float): Int {
        val alpha = (alphaFraction.coerceIn(0f, 1f) * 255).toInt()
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }
}
