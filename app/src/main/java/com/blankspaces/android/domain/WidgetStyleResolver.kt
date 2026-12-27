package com.blankspaces.android.domain

import com.blankspaces.android.data.local.WidgetConfigEntity
import com.blankspaces.android.domain.model.WidgetStyle

object WidgetStyleResolver {
    fun resolve(config: WidgetConfigEntity?, globalStyle: WidgetStyle): WidgetStyle {
        if (config == null || config.useGlobalStyle) {
            return globalStyle
        }
        return config.toLocalStyle()
    }
}
