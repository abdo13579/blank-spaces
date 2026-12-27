package com.blankspaces.android.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.blankspaces.android.domain.model.CornerStyle
import com.blankspaces.android.domain.model.TextAlignOption
import com.blankspaces.android.domain.model.WidgetFont
import com.blankspaces.android.domain.model.WidgetStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "blank_spaces_prefs")

class GlobalPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val BG_COLOR = intPreferencesKey("global_bg_color")
        val BG_ALPHA = intPreferencesKey("global_bg_alpha")
        val TEXT_COLOR = intPreferencesKey("global_text_color")
        val TEXT_SIZE = floatPreferencesKey("global_text_size")
        val ALIGNMENT = stringPreferencesKey("global_alignment")
        val FONT = stringPreferencesKey("global_font")
        val ITEM_SPACING = intPreferencesKey("global_item_spacing")
        val CORNER_STYLE = stringPreferencesKey("global_corner_style")
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_COMPLETED] ?: false
    }

    val globalStyle: Flow<WidgetStyle> = context.dataStore.data.map { prefs ->
        prefs.toWidgetStyle()
    }

    suspend fun getGlobalStyleSnapshot(): WidgetStyle {
        return context.dataStore.data.first().toWidgetStyle()
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun updateGlobalStyle(style: WidgetStyle) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BG_COLOR] = style.backgroundColor
            prefs[Keys.BG_ALPHA] = style.backgroundAlpha
            prefs[Keys.TEXT_COLOR] = style.textColor
            prefs[Keys.TEXT_SIZE] = style.textSizeSp
            prefs[Keys.ALIGNMENT] = style.alignment.name
            prefs[Keys.FONT] = style.font.name
            prefs[Keys.ITEM_SPACING] = style.itemSpacingDp
            prefs[Keys.CORNER_STYLE] = style.cornerStyle.name
        }
    }

    private fun Preferences.toWidgetStyle(): WidgetStyle {
        val defaults = WidgetStyle()
        return WidgetStyle(
            backgroundColor = this[Keys.BG_COLOR] ?: defaults.backgroundColor,
            backgroundAlpha = this[Keys.BG_ALPHA] ?: defaults.backgroundAlpha,
            textColor = this[Keys.TEXT_COLOR] ?: defaults.textColor,
            textSizeSp = this[Keys.TEXT_SIZE] ?: defaults.textSizeSp,
            alignment = runCatching {
                TextAlignOption.valueOf(this[Keys.ALIGNMENT] ?: defaults.alignment.name)
            }.getOrDefault(defaults.alignment),
            font = runCatching {
                WidgetFont.valueOf(this[Keys.FONT] ?: defaults.font.name)
            }.getOrDefault(defaults.font),
            itemSpacingDp = this[Keys.ITEM_SPACING] ?: defaults.itemSpacingDp,
            cornerStyle = runCatching {
                CornerStyle.valueOf(this[Keys.CORNER_STYLE] ?: defaults.cornerStyle.name)
            }.getOrDefault(defaults.cornerStyle)
        )
    }
}
