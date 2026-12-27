package com.blankspaces.android.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blankspaces.android.R
import com.blankspaces.android.domain.model.WidgetFont

val CairoFontFamily = FontFamily(Font(R.font.cairo_regular, FontWeight.Normal))
val TajawalFontFamily = FontFamily(Font(R.font.tajawal_medium, FontWeight.Medium))
val IbmPlexFontFamily = FontFamily(
    Font(R.font.ibm_plex_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_arabic, FontWeight.Medium),
    Font(R.font.ibm_plex_arabic_bold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_arabic_bold, FontWeight.Bold)
)
val AmiriFontFamily = FontFamily(Font(R.font.amiri_regular, FontWeight.Normal))
val ReadexFontFamily = FontFamily(Font(R.font.readex_pro, FontWeight.Normal))

fun WidgetFont.toComposeFontFamily(): FontFamily = when (this) {
    WidgetFont.CAIRO -> CairoFontFamily
    WidgetFont.TAJAWAL -> TajawalFontFamily
    WidgetFont.IBM_PLEX -> IbmPlexFontFamily
    WidgetFont.AMIRI -> AmiriFontFamily
    WidgetFont.READEX -> ReadexFontFamily
    WidgetFont.SYSTEM_DEFAULT -> FontFamily.SansSerif
    WidgetFont.SYSTEM_LIGHT -> FontFamily.SansSerif
    WidgetFont.SYSTEM_BOLD -> FontFamily.SansSerif
    WidgetFont.SYSTEM_SERIF -> FontFamily.Serif
    WidgetFont.SYSTEM_MONOSPACE -> FontFamily.Monospace
}

fun WidgetFont.toComposeFontWeight(): FontWeight = when (this) {
    WidgetFont.SYSTEM_LIGHT -> FontWeight.Light
    WidgetFont.SYSTEM_BOLD -> FontWeight.Bold
    else -> FontWeight.Normal
}

private val DarkMinimalColors = darkColorScheme(
    primary = Color(0xFFEAE7DF),
    onPrimary = Color(0xFF141413),
    primaryContainer = Color(0xFF2B2A27),
    onPrimaryContainer = Color(0xFFF5F3EE),
    secondary = Color(0xFFC9C4B8),
    onSecondary = Color(0xFF1A1917),
    secondaryContainer = Color(0xFF252422),
    onSecondaryContainer = Color(0xFFE7E2D8),
    tertiary = Color(0xFFD8B878),
    onTertiary = Color(0xFF231B0A),
    background = Color(0xFF0E0E0F),
    onBackground = Color(0xFFF2F1ED),
    surface = Color(0xFF141416),
    onSurface = Color(0xFFF2F1ED),
    surfaceVariant = Color(0xFF202024),
    onSurfaceVariant = Color(0xFFB5B3AC),
    outline = Color(0xFF3A3A40)
)

private val LightMinimalColors = lightColorScheme(
    primary = Color(0xFF18181B),
    onPrimary = Color(0xFFFAFAFA),
    primaryContainer = Color(0xFFE7E5E0),
    onPrimaryContainer = Color(0xFF18181B),
    secondary = Color(0xFF4B4A46),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEFECE6),
    onSecondaryContainer = Color(0xFF1F1E1C),
    tertiary = Color(0xFF8C6B2A),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF7F6F2),
    onBackground = Color(0xFF151515),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF151515),
    surfaceVariant = Color(0xFFEDEBE5),
    onSurfaceVariant = Color(0xFF55534E),
    outline = Color(0xFFC9C6BE)
)

private val ExpressiveTypography = Typography(
    displaySmall = TextStyle(fontFamily = IbmPlexFontFamily, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontFamily = IbmPlexFontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 34.sp),
    headlineSmall = TextStyle(fontFamily = IbmPlexFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontFamily = IbmPlexFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = IbmPlexFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = IbmPlexFontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = IbmPlexFontFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = IbmPlexFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = IbmPlexFontFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = IbmPlexFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = IbmPlexFontFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp)
)

private val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BlankSpacesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkMinimalColors
        else -> LightMinimalColors
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        typography = ExpressiveTypography,
        shapes = ExpressiveShapes,
        motionScheme = MotionScheme.expressive(),
        content = content
    )
}
