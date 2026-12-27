package com.blankspaces.android

import com.blankspaces.android.data.local.WidgetConfigEntity
import com.blankspaces.android.domain.WidgetStyleResolver
import com.blankspaces.android.domain.model.WidgetFont
import com.blankspaces.android.domain.model.WidgetStyle
import com.blankspaces.android.ui.components.parseHexColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WidgetStyleResolverTest {

    @Test
    fun usesGlobalStyleWhenConfigIsNullOrUsesGlobal() {
        val global = WidgetStyle(
            textColor = 0xFFEAB308.toInt(),
            backgroundAlpha = 120,
            font = WidgetFont.AMIRI
        )
        assertEquals(global, WidgetStyleResolver.resolve(null, global))

        val entity = WidgetConfigEntity(
            appWidgetId = 1,
            useGlobalStyle = true,
            textColor = 0xFF000000.toInt(),
            font = WidgetFont.CAIRO.name
        )
        assertEquals(global, WidgetStyleResolver.resolve(entity, global))
    }

    @Test
    fun usesLocalStyleWhenIndependent() {
        val global = WidgetStyle(textColor = 0xFFFFFFFF.toInt(), font = WidgetFont.CAIRO)
        val entity = WidgetConfigEntity(
            appWidgetId = 2,
            useGlobalStyle = false,
            textColor = 0xFF34D399.toInt(),
            backgroundAlpha = 200,
            font = WidgetFont.IBM_PLEX.name
        )
        val resolved = WidgetStyleResolver.resolve(entity, global)
        assertEquals(0xFF34D399.toInt(), resolved.textColor)
        assertEquals(200, resolved.backgroundAlpha)
        assertEquals(WidgetFont.IBM_PLEX, resolved.font)
    }

    @Test
    fun parsesValidAndInvalidHexColors() {
        assertEquals(0xFFEAB308.toInt(), parseHexColor("#EAB308"))
        assertEquals(0xFF121212.toInt(), parseHexColor("121212"))
        assertNull(parseHexColor("#FFF"))
        assertNull(parseHexColor("ZZZZZZ"))
    }
}
