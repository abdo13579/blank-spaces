package com.blankspaces.android.domain.model

import android.graphics.Color

enum class WidgetType {
    TEXT_LAUNCHER,
    BLANK_SPACER,
    CLOCK_DATE_BATTERY,
    SCREEN_TIME,
    INTENTION
}

enum class TextAlignOption {
    START,
    CENTER,
    END
}

enum class CornerStyle {
    SHARP,
    ROUNDED,
    SOFT
}

enum class WidgetFont(
    val displayNameAr: String,
    val displayNameEn: String,
    val sampleText: String
) {
    CAIRO("كايرو (Cairo)", "Cairo", "مساحات فارغة"),
    TAJAWAL("تجوّل (Tajawal)", "Tajawal", "مساحات فارغة"),
    IBM_PLEX("آي بي إم (IBM Plex)", "IBM Plex Arabic", "مساحات فارغة"),
    AMIRI("أميري (Amiri)", "Amiri", "مساحات فارغة"),
    READEX("ريدكس (Readex Pro)", "Readex Pro", "مساحات فارغة"),
    SYSTEM_DEFAULT("خط النظام", "System Default", "مساحات فارغة"),
    SYSTEM_LIGHT("رفيع (Light)", "Light", "مساحات فارغة"),
    SYSTEM_BOLD("عريض (Bold)", "Bold", "مساحات فارغة"),
    SYSTEM_SERIF("كلاسيكي (Serif)", "Serif", "مساحات فارغة"),
    SYSTEM_MONOSPACE("تقني (Mono)", "Monospace", "مساحات فارغة")
}

data class WidgetStyle(
    val backgroundColor: Int = Color.BLACK,
    val backgroundAlpha: Int = 0, // 0..255 (0 = fully transparent)
    val textColor: Int = Color.WHITE,
    val textSizeSp: Float = 20f,
    val alignment: TextAlignOption = TextAlignOption.START,
    val font: WidgetFont = WidgetFont.CAIRO,
    val itemSpacingDp: Int = 10,
    val cornerStyle: CornerStyle = CornerStyle.ROUNDED
)

data class ThemePreset(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val style: WidgetStyle
)

data class MinimalWallpaper(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val colorInt: Int,
    val isDark: Boolean
)

object StyleCatalog {
    val textColors: List<Pair<String, Int>> = listOf(
        "أبيض نقي" to 0xFFFFFFFF.toInt(),
        "أبيض دافئ" to 0xFFF5F5F0.toInt(),
        "فضي ناعم" to 0xFFD1D5DB.toInt(),
        "رمادي هادئ" to 0xFF9CA3AF.toInt(),
        "أسود نقي" to 0xFF000000.toInt(),
        "فحمي" to 0xFF1F2937.toInt(),
        "ذهبي دافئ" to 0xFFEAB308.toInt(),
        "كهرماني" to 0xFFF59E0B.toInt(),
        "أخضر مريمي" to 0xFFA7F3D0.toInt(),
        "نعناعي" to 0xFF34D399.toInt(),
        "سماوي" to 0xFF7DD3FC.toInt(),
        "أزرق جليدي" to 0xFFBAE6FD.toInt(),
        "لافندر" to 0xFFD8B4FE.toInt(),
        "وردي ناعم" to 0xFFFBCFE8.toInt(),
        "مرجاني" to 0xFFFCA5A5.toInt(),
        "تيراكوتا" to 0xFFEA580C.toInt(),
        "رملي" to 0xFFE7D8C9.toInt(),
        "تركوازي" to 0xFF22D3EE.toInt()
    )

    val backgroundColors: List<Pair<String, Int>> = listOf(
        "أسود OLED" to 0xFF000000.toInt(),
        "فحمي عميق" to 0xFF121212.toInt(),
        "رمادي داكن" to 0xFF1E1E22.toInt(),
        "كحلي ليلي" to 0xFF0F172A.toInt(),
        "أخضر غابة" to 0xFF141E19.toInt(),
        "إسبريسو" to 0xFF1C1613.toInt(),
        "بنفسجي داكن" to 0xFF1A1625.toInt(),
        "أبيض نقي" to 0xFFFFFFFF.toInt(),
        "ورقي دافئ" to 0xFFF5F5F0.toInt(),
        "كريمي" to 0xFFFAF3E0.toInt(),
        "رمادي فاتح" to 0xFFE5E7EB.toInt(),
        "مريمي فاتح" to 0xFFECFDF5.toInt(),
        "سماوي هادئ" to 0xFFF0F9FF.toInt(),
        "رملي ناعم" to 0xFFF3ECE4.toInt()
    )

    val themePresets: List<ThemePreset> = listOf(
        ThemePreset(
            id = "transparent_dark",
            nameAr = "شفاف للخلفيات الداكنة",
            nameEn = "Transparent Dark",
            style = WidgetStyle(
                backgroundColor = 0xFF000000.toInt(),
                backgroundAlpha = 0,
                textColor = 0xFFFFFFFF.toInt(),
                textSizeSp = 21f,
                font = WidgetFont.CAIRO
            )
        ),
        ThemePreset(
            id = "transparent_light",
            nameAr = "شفاف للخلفيات الفاتحة",
            nameEn = "Transparent Light",
            style = WidgetStyle(
                backgroundColor = 0xFFFFFFFF.toInt(),
                backgroundAlpha = 0,
                textColor = 0xFF111111.toInt(),
                textSizeSp = 21f,
                font = WidgetFont.CAIRO
            )
        ),
        ThemePreset(
            id = "oled_black",
            nameAr = "أسود OLED نقي",
            nameEn = "Pure OLED",
            style = WidgetStyle(
                backgroundColor = 0xFF000000.toInt(),
                backgroundAlpha = 255,
                textColor = 0xFFF5F5F0.toInt(),
                textSizeSp = 20f,
                font = WidgetFont.IBM_PLEX
            )
        ),
        ThemePreset(
            id = "warm_paper",
            nameAr = "ورقي دافئ",
            nameEn = "Warm Paper",
            style = WidgetStyle(
                backgroundColor = 0xFFF5F5F0.toInt(),
                backgroundAlpha = 255,
                textColor = 0xFF1F2937.toInt(),
                textSizeSp = 20f,
                font = WidgetFont.AMIRI
            )
        ),
        ThemePreset(
            id = "charcoal_gold",
            nameAr = "فحمي وذهبي",
            nameEn = "Charcoal Gold",
            style = WidgetStyle(
                backgroundColor = 0xFF141414.toInt(),
                backgroundAlpha = 235,
                textColor = 0xFFEAB308.toInt(),
                textSizeSp = 20f,
                font = WidgetFont.TAJAWAL
            )
        ),
        ThemePreset(
            id = "midnight_navy",
            nameAr = "كحلي منتصف الليل",
            nameEn = "Midnight Navy",
            style = WidgetStyle(
                backgroundColor = 0xFF0F172A.toInt(),
                backgroundAlpha = 240,
                textColor = 0xFFBAE6FD.toInt(),
                textSizeSp = 20f,
                font = WidgetFont.READEX
            )
        ),
        ThemePreset(
            id = "muted_forest",
            nameAr = "غابة هادئة",
            nameEn = "Muted Forest",
            style = WidgetStyle(
                backgroundColor = 0xFF141E19.toInt(),
                backgroundAlpha = 240,
                textColor = 0xFFA7F3D0.toInt(),
                textSizeSp = 20f,
                font = WidgetFont.TAJAWAL
            )
        ),
        ThemePreset(
            id = "frosted_smoke",
            nameAr = "زجاجي معتم",
            nameEn = "Frosted Smoke",
            style = WidgetStyle(
                backgroundColor = 0xFF000000.toInt(),
                backgroundAlpha = 140,
                textColor = 0xFFFFFFFF.toInt(),
                textSizeSp = 20f,
                font = WidgetFont.CAIRO
            )
        )
    )

    val wallpapers: List<MinimalWallpaper> = listOf(
        MinimalWallpaper("oled_black", "أسود OLED نقي", "Pure OLED Black", 0xFF000000.toInt(), true),
        MinimalWallpaper("deep_charcoal", "فحمي هادئ", "Deep Charcoal", 0xFF121212.toInt(), true),
        MinimalWallpaper("warm_graphite", "جرافيت دافئ", "Warm Graphite", 0xFF1C1B1A.toInt(), true),
        MinimalWallpaper("midnight", "كحلي ليلي", "Midnight Navy", 0xFF0F172A.toInt(), true),
        MinimalWallpaper("forest", "أخضر غابة", "Deep Forest", 0xFF141E19.toInt(), true),
        MinimalWallpaper("espresso", "قهوة داكنة", "Dark Espresso", 0xFF1C1613.toInt(), true),
        MinimalWallpaper("warm_paper", "ورقي دافئ", "Warm Paper", 0xFFF5F5F0.toInt(), false),
        MinimalWallpaper("soft_sand", "رملي هادئ", "Soft Sand", 0xFFEBE4D8.toInt(), false),
        MinimalWallpaper("pure_white", "أبيض نقي", "Pure White", 0xFFFFFFFF.toInt(), false),
        MinimalWallpaper("mist_sage", "ضباب مريمي", "Mist Sage", 0xFFE6EFE9.toInt(), false)
    )
}
