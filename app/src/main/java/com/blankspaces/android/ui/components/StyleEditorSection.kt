package com.blankspaces.android.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blankspaces.android.R
import com.blankspaces.android.domain.model.CornerStyle
import com.blankspaces.android.domain.model.StyleCatalog
import com.blankspaces.android.domain.model.TextAlignOption
import com.blankspaces.android.domain.model.WidgetFont
import com.blankspaces.android.domain.model.WidgetStyle
import com.blankspaces.android.ui.theme.toComposeFontFamily
import com.blankspaces.android.ui.theme.toComposeFontWeight
import java.util.Locale

@Composable
fun WidgetLivePreviewCard(
    style: WidgetStyle,
    previewLines: List<String>,
    modifier: Modifier = Modifier
) {
    val cornerRadius = when (style.cornerStyle) {
        CornerStyle.SHARP -> 4.dp
        CornerStyle.ROUNDED -> 20.dp
        CornerStyle.SOFT -> 30.dp
    }
    val horizontalAlign = when (style.alignment) {
        TextAlignOption.START -> Alignment.Start
        TextAlignOption.CENTER -> Alignment.CenterHorizontally
        TextAlignOption.END -> Alignment.End
    }
    val textAlign = when (style.alignment) {
        TextAlignOption.START -> TextAlign.Start
        TextAlignOption.CENTER -> TextAlign.Center
        TextAlignOption.END -> TextAlign.End
    }

    val previewBackdrop = if (isLightColor(style.textColor) && style.backgroundAlpha < 100) {
        Brush.linearGradient(listOf(Color(0xFF101216), Color(0xFF1F232C)))
    } else if (!isLightColor(style.textColor) && style.backgroundAlpha < 100) {
        Brush.linearGradient(listOf(Color(0xFFE7E4DC), Color(0xFFF5F3EE)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF202227), Color(0xFF2C2F36)))
    }

    val widgetBg = Color(style.backgroundColor).copy(alpha = style.backgroundAlpha / 255f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(previewBackdrop)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(cornerRadius))
                .background(widgetBg)
                .border(
                    width = if (style.backgroundAlpha == 0) 1.dp else 0.dp,
                    color = Color(style.textColor).copy(alpha = 0.16f),
                    shape = RoundedCornerShape(cornerRadius)
                )
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = horizontalAlign,
            verticalArrangement = Arrangement.spacedBy((style.itemSpacingDp / 2).coerceAtLeast(4).dp)
        ) {
            previewLines.forEach { line ->
                Text(
                    text = line,
                    color = Color(style.textColor),
                    fontSize = style.textSizeSp.sp,
                    fontFamily = style.font.toComposeFontFamily(),
                    fontWeight = style.font.toComposeFontWeight(),
                    textAlign = textAlign
                )
            }
        }
    }
}

@Composable
fun StyleEditorSection(
    style: WidgetStyle,
    onStyleChange: (WidgetStyle) -> Unit,
    showSpacingSlider: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isArabic = LocalConfiguration.current.locales[0].language == "ar"
    var textHexInput by remember { mutableStateOf("") }
    var bgHexInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Curated Presets
        SectionLabel(stringResource(R.string.presets_title))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(StyleCatalog.themePresets) { preset ->
                val bgSwatch = if (preset.style.backgroundAlpha == 0) {
                    if (isLightColor(preset.style.textColor)) Color(0xFF1A1B1E) else Color(0xFFEBE8E0)
                } else {
                    Color(preset.style.backgroundColor)
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = bgSwatch,
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { onStyleChange(preset.style) }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isArabic) preset.nameAr else preset.nameEn,
                            color = Color(preset.style.textColor),
                            fontFamily = preset.style.font.toComposeFontFamily(),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // 2. Font Selector (10 Arabic & Latin fonts!)
        SectionLabel(stringResource(R.string.font_title))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(WidgetFont.entries) { font ->
                val selected = style.font == font
                val cardScale by animateFloatAsState(
                    targetValue = if (selected) 1.04f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "font_scale"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    label = "font_border"
                )
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        }
                    ),
                    modifier = Modifier
                        .scale(cardScale)
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable { onStyleChange(style.copy(font = font)) }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isArabic) font.sampleText else "Blank Spaces",
                            fontFamily = font.toComposeFontFamily(),
                            fontWeight = font.toComposeFontWeight(),
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isArabic) font.displayNameAr else font.displayNameEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 3. Text Colors (18 swatches + Custom Hex)
        SectionLabel(stringResource(R.string.text_color_title))
        ColorSwatchRow(
            colors = StyleCatalog.textColors.map { it.second },
            selectedColor = style.textColor,
            onSelect = { onStyleChange(style.copy(textColor = it)) }
        )
        HexColorInputRow(
            value = textHexInput,
            onValueChange = { textHexInput = it },
            onApply = { parsed ->
                onStyleChange(style.copy(textColor = parsed))
                textHexInput = ""
            }
        )

        // 4. Background Colors (14 swatches + Custom Hex)
        SectionLabel(stringResource(R.string.bg_color_title))
        ColorSwatchRow(
            colors = StyleCatalog.backgroundColors.map { it.second },
            selectedColor = style.backgroundColor,
            onSelect = {
                val newAlpha = if (style.backgroundAlpha == 0) 210 else style.backgroundAlpha
                onStyleChange(style.copy(backgroundColor = it, backgroundAlpha = newAlpha))
            }
        )
        HexColorInputRow(
            value = bgHexInput,
            onValueChange = { bgHexInput = it },
            onApply = { parsed ->
                val newAlpha = if (style.backgroundAlpha == 0) 220 else style.backgroundAlpha
                onStyleChange(style.copy(backgroundColor = parsed, backgroundAlpha = newAlpha))
                bgHexInput = ""
            }
        )

        // 5. Background Opacity Slider (0% = Pure Transparent)
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SectionLabel(stringResource(R.string.bg_opacity_title))
                Text(
                    text = "${(style.backgroundAlpha * 100) / 255}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = style.backgroundAlpha.toFloat(),
                onValueChange = { onStyleChange(style.copy(backgroundAlpha = it.toInt())) },
                valueRange = 0f..255f
            )
        }

        // 6. Font Size Slider
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SectionLabel(stringResource(R.string.text_size_title))
                Text(
                    text = "${style.textSizeSp.toInt()} sp",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = style.textSizeSp,
                onValueChange = { onStyleChange(style.copy(textSizeSp = it)) },
                valueRange = 14f..32f
            )
        }

        // 7. Alignment
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel(stringResource(R.string.alignment_title))
            val alignOptions = listOf(
                TextAlignOption.START to stringResource(R.string.align_start),
                TextAlignOption.CENTER to stringResource(R.string.align_center),
                TextAlignOption.END to stringResource(R.string.align_end)
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                alignOptions.forEachIndexed { index, (option, label) ->
                    SegmentedButton(
                        selected = style.alignment == option,
                        onClick = { onStyleChange(style.copy(alignment = option)) },
                        shape = SegmentedButtonDefaults.itemShape(index, alignOptions.size)
                    ) {
                        Text(label)
                    }
                }
            }
        }

        // 8. Corner Style
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel(stringResource(R.string.corners_title))
            val cornerOptions = listOf(
                CornerStyle.SHARP to stringResource(R.string.corner_sharp),
                CornerStyle.ROUNDED to stringResource(R.string.corner_rounded),
                CornerStyle.SOFT to stringResource(R.string.corner_soft)
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                cornerOptions.forEachIndexed { index, (option, label) ->
                    SegmentedButton(
                        selected = style.cornerStyle == option,
                        onClick = { onStyleChange(style.copy(cornerStyle = option)) },
                        shape = SegmentedButtonDefaults.itemShape(index, cornerOptions.size)
                    ) {
                        Text(label)
                    }
                }
            }
        }

        // 9. Optional Item Spacing
        if (showSpacingSlider) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SectionLabel(if (isArabic) "التباعد بين التطبيقات" else "Item Spacing")
                    Text(
                        text = "${style.itemSpacingDp} dp",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = style.itemSpacingDp.toFloat(),
                    onValueChange = { onStyleChange(style.copy(itemSpacingDp = it.toInt())) },
                    valueRange = 4f..24f
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun ColorSwatchRow(
    colors: List<Int>,
    selectedColor: Int,
    onSelect: (Int) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        items(colors) { colorInt ->
            val selected = (colorInt and 0xFFFFFF) == (selectedColor and 0xFFFFFF)
            val swatchScale by animateFloatAsState(
                targetValue = if (selected) 1.14f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "swatch_scale"
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .scale(swatchScale)
                    .clip(CircleShape)
                    .background(Color(colorInt))
                    .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        shape = CircleShape
                    )
                    .clickable { onSelect(colorInt) },
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = if (isLightColor(colorInt)) Color.Black else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HexColorInputRow(
    value: String,
    onValueChange: (String) -> Unit,
    onApply: (Int) -> Unit
) {
    val parsedColor = remember(value) { parseHexColor(value) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = { if (it.length <= 7) onValueChange(it) },
            placeholder = { Text(stringResource(R.string.custom_hex_hint), style = MaterialTheme.typography.bodySmall) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f)
        )
        FilledTonalButton(
            onClick = { parsedColor?.let(onApply) },
            enabled = parsedColor != null,
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(stringResource(R.string.apply))
        }
    }
}

fun parseHexColor(input: String): Int? {
    val cleaned = input.trim().removePrefix("#")
    if (cleaned.length != 6) return null
    return runCatching {
        (0xFF000000 or cleaned.toLong(16)).toInt()
    }.getOrNull()
}

fun isLightColor(colorInt: Int): Boolean {
    val r = android.graphics.Color.red(colorInt)
    val g = android.graphics.Color.green(colorInt)
    val b = android.graphics.Color.blue(colorInt)
    val luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
    return luminance > 0.55
}
