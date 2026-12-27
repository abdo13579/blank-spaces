package com.blankspaces.android.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.blankspaces.android.BlankSpacesApp
import com.blankspaces.android.R
import com.blankspaces.android.data.local.LauncherAppItemEntity
import com.blankspaces.android.data.local.WidgetConfigEntity
import com.blankspaces.android.data.repository.InstalledApp
import com.blankspaces.android.domain.model.WidgetStyle
import com.blankspaces.android.domain.model.WidgetType
import com.blankspaces.android.ui.components.StyleEditorSection
import com.blankspaces.android.ui.components.WidgetLivePreviewCard
import com.blankspaces.android.widget.WidgetUpdater
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WidgetEditorScreen(
    appWidgetId: Int,
    initialType: WidgetType,
    onDone: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val container = remember { (context.applicationContext as BlankSpacesApp).container }
    val scope = rememberCoroutineScope()
    val globalStyle by container.preferencesRepository.globalStyle.collectAsState(initial = WidgetStyle())

    var loaded by remember { mutableStateOf(false) }
    var widgetType by remember { mutableStateOf(initialType) }
    var useGlobalStyle by remember { mutableStateOf(true) }
    var localStyle by remember { mutableStateOf(WidgetStyle()) }
    var selectedApps by remember { mutableStateOf<List<LauncherAppItemEntity>>(emptyList()) }
    var intentionText by remember { mutableStateOf("") }
    var showDate by remember { mutableStateOf(true) }
    var showBattery by remember { mutableStateOf(true) }
    var use24Hour by remember { mutableStateOf(false) }

    var allInstalledApps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var showAppPickerSheet by remember { mutableStateOf(false) }
    var renamingItem by remember { mutableStateOf<LauncherAppItemEntity?>(null) }

    LaunchedEffect(appWidgetId) {
        val existing = container.widgetDao.getConfig(appWidgetId)
        val gStyle = container.preferencesRepository.getGlobalStyleSnapshot()
        if (existing != null) {
            widgetType = existing.toWidgetType()
            useGlobalStyle = existing.useGlobalStyle
            localStyle = if (existing.useGlobalStyle) gStyle else existing.toLocalStyle()
            intentionText = existing.intentionText
            showDate = existing.showDate
            showBattery = existing.showBattery
            use24Hour = existing.use24HourFormat
        } else {
            localStyle = gStyle
            intentionText = context.getString(R.string.widget_default_intention)
        }
        if (widgetType == WidgetType.TEXT_LAUNCHER) {
            selectedApps = container.widgetDao.getAppsForWidget(appWidgetId)
            allInstalledApps = container.installedAppsRepository.getLaunchableApps()
        }
        loaded = true
    }

    val effectiveStyle = if (useGlobalStyle) globalStyle else localStyle
    val isArabic = LocalConfiguration.current.locales[0].language == "ar"

    val previewLines = remember(widgetType, selectedApps, intentionText, showDate, showBattery, use24Hour, isArabic) {
        when (widgetType) {
            WidgetType.TEXT_LAUNCHER -> {
                if (selectedApps.isEmpty()) {
                    if (isArabic) listOf("الهاتف", "الرسائل", "الملاحظات", "الخرائط")
                    else listOf("Phone", "Messages", "Notes", "Maps")
                } else {
                    selectedApps.take(5).map { it.customLabel }
                }
            }
            WidgetType.CLOCK_DATE_BATTERY -> {
                val time = if (use24Hour) "14:30" else "2:30"
                val sub = buildList {
                    if (showDate) add(if (isArabic) "الأحد، ٢٧ ديسمبر" else "Sunday, Dec 27")
                    if (showBattery) add("84%")
                }.joinToString("  •  ")
                if (sub.isNotEmpty()) listOf(time, sub) else listOf(time)
            }
            WidgetType.SCREEN_TIME -> {
                if (isArabic) listOf("وقت الشاشة اليوم", "1 س 42 د")
                else listOf("Screen Time Today", "1h 42m")
            }
            WidgetType.INTENTION -> {
                listOf(intentionText.ifBlank { context.getString(R.string.widget_default_intention) })
            }
            WidgetType.BLANK_SPACER -> listOf("")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.editor_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            scope.launch {
                                val styleToSave = if (useGlobalStyle) globalStyle else localStyle
                                val entity = WidgetConfigEntity(
                                    appWidgetId = appWidgetId,
                                    widgetType = widgetType.name,
                                    title = widgetTitleFor(context, widgetType),
                                    useGlobalStyle = useGlobalStyle,
                                    backgroundColor = styleToSave.backgroundColor,
                                    backgroundAlpha = styleToSave.backgroundAlpha,
                                    textColor = styleToSave.textColor,
                                    textSizeSp = styleToSave.textSizeSp,
                                    alignment = styleToSave.alignment.name,
                                    font = styleToSave.font.name,
                                    itemSpacingDp = styleToSave.itemSpacingDp,
                                    cornerStyle = styleToSave.cornerStyle.name,
                                    intentionText = intentionText,
                                    showBattery = showBattery,
                                    showDate = showDate,
                                    use24HourFormat = use24Hour
                                )
                                container.widgetDao.upsertConfig(entity)
                                if (widgetType == WidgetType.TEXT_LAUNCHER) {
                                    container.widgetDao.replaceAppsForWidget(appWidgetId, selectedApps)
                                }
                                WidgetUpdater.updateWidget(context, appWidgetId, widgetType)
                                onDone()
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(stringResource(R.string.save))
                    }
                }
            )
        }
    ) { innerPadding ->
        if (!loaded) {
            Box(Modifier.fillMaxSize().padding(innerPadding))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.live_preview),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                WidgetLivePreviewCard(style = effectiveStyle, previewLines = previewLines)
            }

            // Widget-specific content controls
            when (widgetType) {
                WidgetType.TEXT_LAUNCHER -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.selected_apps),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = stringResource(R.string.drag_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            FilledTonalButton(
                                onClick = { showAppPickerSheet = true },
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(4.dp))
                                Text(stringResource(R.string.add_apps))
                            }
                        }
                    }

                    items(selectedApps.size, key = { idx -> "${selectedApps[idx].packageName}_$idx" }) { index ->
                        val item = selectedApps[index]
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier.animateItem()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.customLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        if (index > 0) {
                                            selectedApps = selectedApps.toMutableList().apply {
                                                val moved = removeAt(index)
                                                add(index - 1, moved)
                                            }
                                        }
                                    },
                                    enabled = index > 0
                                ) {
                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(20.dp))
                                }
                                IconButton(
                                    onClick = {
                                        if (index < selectedApps.lastIndex) {
                                            selectedApps = selectedApps.toMutableList().apply {
                                                val moved = removeAt(index)
                                                add(index + 1, moved)
                                            }
                                        }
                                    },
                                    enabled = index < selectedApps.lastIndex
                                ) {
                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = null, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { renamingItem = item }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(20.dp))
                                }
                                IconButton(
                                    onClick = {
                                        selectedApps = selectedApps.filterNot { it.packageName == item.packageName }
                                    }
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                WidgetType.INTENTION -> {
                    item {
                        OutlinedTextField(
                            value = intentionText,
                            onValueChange = { intentionText = it },
                            label = { Text(stringResource(R.string.intention_label)) },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.suggested_intentions),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        val suggestions = if (isArabic) {
                            listOf(
                                "ركّز على ما يهم اليوم",
                                "أقل تشتت، أكثر إنجازاً",
                                "خذ نفساً عميقاً قبل التصفح",
                                "وقتك أثمن من التمرير اللانهائي"
                            )
                        } else {
                            listOf(
                                "Focus on what matters today",
                                "Less noise, more clarity",
                                "Pause before you scroll",
                                "Be present in this moment"
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            suggestions.forEach { s ->
                                AssistChip(
                                    onClick = { intentionText = s },
                                    label = { Text(s) }
                                )
                            }
                        }
                    }
                }

                WidgetType.CLOCK_DATE_BATTERY -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            )
                        ) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SwitchRow(stringResource(R.string.show_date), showDate) { showDate = it }
                                SwitchRow(stringResource(R.string.show_battery), showBattery) { showBattery = it }
                                SwitchRow(stringResource(R.string.use_24h), use24Hour) { use24Hour = it }
                            }
                        }
                    }
                }

                else -> Unit
            }

            // Style Switch & Per-Widget Style Controls
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.use_global_style),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Switch(
                            checked = useGlobalStyle,
                            onCheckedChange = {
                                useGlobalStyle = it
                                if (!it) localStyle = globalStyle
                            }
                        )
                    }
                }
            }

            item {
                AnimatedVisibility(
                    visible = !useGlobalStyle,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    StyleEditorSection(
                        style = localStyle,
                        onStyleChange = { localStyle = it },
                        showSpacingSlider = widgetType == WidgetType.TEXT_LAUNCHER
                    )
                }
            }

            item { Spacer(Modifier.height(32.dp)) }
        }
    }

    // App Picker Bottom Sheet
    if (showAppPickerSheet) {
        var query by remember { mutableStateOf("") }
        val selectedPkgs = remember(selectedApps) { selectedApps.map { it.packageName }.toSet() }
        val filtered = remember(allInstalledApps, query) {
            if (query.isBlank()) allInstalledApps
            else allInstalledApps.filter {
                it.label.contains(query, ignoreCase = true) ||
                    it.packageName.contains(query, ignoreCase = true)
            }
        }
        ModalBottomSheet(onDismissRequest = { showAppPickerSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.search_apps)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier.height(420.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filtered, key = { it.packageName }) { app ->
                        val checked = app.packageName in selectedPkgs
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedApps = if (checked) {
                                        selectedApps.filterNot { it.packageName == app.packageName }
                                    } else {
                                        selectedApps + LauncherAppItemEntity(
                                            appWidgetId = appWidgetId,
                                            packageName = app.packageName,
                                            customLabel = app.label,
                                            position = selectedApps.size
                                        )
                                    }
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Spacer(Modifier.size(12.dp))
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Rename App Dialog
    renamingItem?.let { item ->
        var newName by remember(item) { mutableStateOf(item.customLabel) }
        AlertDialog(
            onDismissRequest = { renamingItem = null },
            title = { Text(stringResource(R.string.rename_app)) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text(stringResource(R.string.app_display_name)) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = newName.trim()
                        if (trimmed.isNotEmpty()) {
                            selectedApps = selectedApps.map {
                                if (it.packageName == item.packageName) it.copy(customLabel = trimmed) else it
                            }
                        }
                        renamingItem = null
                    }
                ) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { renamingItem = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun SwitchRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun widgetTitleFor(context: android.content.Context, type: WidgetType): String = when (type) {
    WidgetType.TEXT_LAUNCHER -> context.getString(R.string.widget_text_launcher_name)
    WidgetType.BLANK_SPACER -> context.getString(R.string.widget_blank_spacer_name)
    WidgetType.CLOCK_DATE_BATTERY -> context.getString(R.string.widget_clock_name)
    WidgetType.SCREEN_TIME -> context.getString(R.string.widget_screen_time_name)
    WidgetType.INTENTION -> context.getString(R.string.widget_intention_name)
}
