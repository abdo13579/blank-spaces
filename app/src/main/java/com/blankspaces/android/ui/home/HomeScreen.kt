package com.blankspaces.android.ui.home

import android.app.WallpaperManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.provider.Settings
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.blankspaces.android.BlankSpacesApp
import com.blankspaces.android.R
import com.blankspaces.android.domain.model.MinimalWallpaper
import com.blankspaces.android.domain.model.StyleCatalog
import com.blankspaces.android.domain.model.WidgetStyle
import com.blankspaces.android.domain.model.WidgetType
import com.blankspaces.android.ui.components.StyleEditorSection
import com.blankspaces.android.ui.components.WidgetLivePreviewCard
import com.blankspaces.android.widget.BlankSpacerWidgetProvider
import com.blankspaces.android.widget.ClockDateBatteryWidgetProvider
import com.blankspaces.android.widget.IntentionWidgetProvider
import com.blankspaces.android.widget.ScreenTimeWidgetProvider
import com.blankspaces.android.widget.TextLauncherWidgetProvider
import com.blankspaces.android.widget.WidgetUpdater
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class ActiveWidgetItem(
    val appWidgetId: Int,
    val type: WidgetType
)

private data class WidgetCatalogEntry(
    val type: WidgetType,
    val titleRes: Int,
    val descRes: Int,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onEditWidget: (Int, WidgetType) -> Unit,
    onReplayOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val container = remember { (context.applicationContext as BlankSpacesApp).container }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    var activeWidgets by remember { mutableStateOf<List<ActiveWidgetItem>>(emptyList()) }
    var hasUsagePerm by remember { mutableStateOf(container.screenTimeRepository.hasUsageStatsPermission()) }

    fun reloadSystemState() {
        hasUsagePerm = container.screenTimeRepository.hasUsageStatsPermission()
        val manager = AppWidgetManager.getInstance(context)
        val found = buildList {
            manager.getAppWidgetIds(ComponentName(context, TextLauncherWidgetProvider::class.java))
                .forEach { add(ActiveWidgetItem(it, WidgetType.TEXT_LAUNCHER)) }
            manager.getAppWidgetIds(ComponentName(context, BlankSpacerWidgetProvider::class.java))
                .forEach { add(ActiveWidgetItem(it, WidgetType.BLANK_SPACER)) }
            manager.getAppWidgetIds(ComponentName(context, ClockDateBatteryWidgetProvider::class.java))
                .forEach { add(ActiveWidgetItem(it, WidgetType.CLOCK_DATE_BATTERY)) }
            manager.getAppWidgetIds(ComponentName(context, ScreenTimeWidgetProvider::class.java))
                .forEach { add(ActiveWidgetItem(it, WidgetType.SCREEN_TIME)) }
            manager.getAppWidgetIds(ComponentName(context, IntentionWidgetProvider::class.java))
                .forEach { add(ActiveWidgetItem(it, WidgetType.INTENTION)) }
        }
        activeWidgets = found
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                reloadSystemState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Widgets, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_widgets)) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_theme)) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.Wallpaper, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_wallpapers)) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_settings)) }
                )
            }
        }
    ) { innerPadding ->
        val bottomPadding = innerPadding.calculateBottomPadding()

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                (slideInHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) { it / 8 * direction } + fadeIn(spring(stiffness = Spring.StiffnessMediumLow))) togetherWith
                    (slideOutHorizontally(
                        animationSpec = spring(stiffness = Spring.StiffnessMedium)
                    ) { -it / 8 * direction } + fadeOut(spring(stiffness = Spring.StiffnessMedium)))
            },
            label = "home_tabs"
        ) { tab ->
            when (tab) {
                0 -> WidgetsHubTab(
                    bottomPadding = bottomPadding,
                    activeWidgets = activeWidgets,
                    onPinWidget = { type ->
                        val ok = WidgetUpdater.requestPinWidget(context, type)
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                context.getString(if (ok) R.string.pin_requested else R.string.pin_not_supported)
                            )
                        }
                    },
                    onEditWidget = onEditWidget
                )
                1 -> GlobalThemeTab(
                    bottomPadding = bottomPadding,
                    onSyncedMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                )
                2 -> WallpapersTab(
                    bottomPadding = bottomPadding,
                    onWallpaperSet = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                )
                3 -> SettingsTab(
                    bottomPadding = bottomPadding,
                    hasUsagePermission = hasUsagePerm,
                    onReplayOnboarding = onReplayOnboarding,
                    onMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BlurredCollapsingScreen(
    title: String,
    bottomPadding: Dp,
    content: @Composable (topContentPadding: Dp, bottomContentPadding: Dp, hazeState: HazeState, scrollModifier: Modifier) -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val hazeState = rememberHazeState()
    val collapsed = scrollBehavior.state.collapsedFraction.coerceIn(0f, 1f)
    val surfaceBg = MaterialTheme.colorScheme.background
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val expandedBarHeight = 112.dp
    val topContentPadding = statusBarTop + expandedBarHeight + 12.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
    ) {
        // Content scrolls underneath the top bar so real-time frosted blur shows through
        content(
            topContentPadding,
            bottomPadding + 20.dp,
            hazeState,
            Modifier.hazeSource(state = hazeState)
        )

        val blurModifier = if (collapsed > 0.02f) {
            Modifier.hazeEffect(state = hazeState) {
                style = HazeStyle(
                    backgroundColor = surfaceBg,
                    tint = HazeTint(surfaceBg.copy(alpha = 0.68f * collapsed)),
                    blurRadius = (20f * collapsed).dp,
                    noiseFactor = 0f
                )
                progressive = HazeProgressive.verticalGradient(
                    startIntensity = 1f,
                    endIntensity = 0f
                )
            }
        } else {
            Modifier
        }

        MediumTopAppBar(
            title = {
                Text(
                    text = title,
                    maxLines = 1
                )
            },
            expandedHeight = expandedBarHeight,
            scrollBehavior = scrollBehavior,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent,
                titleContentColor = MaterialTheme.colorScheme.onBackground
            ),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .then(blurModifier)
        )
    }
}

@Composable
private fun WidgetsHubTab(
    bottomPadding: Dp,
    activeWidgets: List<ActiveWidgetItem>,
    onPinWidget: (WidgetType) -> Unit,
    onEditWidget: (Int, WidgetType) -> Unit
) {
    val catalog = remember {
        listOf(
            WidgetCatalogEntry(
                WidgetType.TEXT_LAUNCHER,
                R.string.widget_text_launcher_name,
                R.string.widget_text_launcher_desc,
                Icons.Rounded.ViewAgenda
            ),
            WidgetCatalogEntry(
                WidgetType.BLANK_SPACER,
                R.string.widget_blank_spacer_name,
                R.string.widget_blank_spacer_desc,
                Icons.Rounded.CropFree
            ),
            WidgetCatalogEntry(
                WidgetType.CLOCK_DATE_BATTERY,
                R.string.widget_clock_name,
                R.string.widget_clock_desc,
                Icons.Rounded.Schedule
            ),
            WidgetCatalogEntry(
                WidgetType.SCREEN_TIME,
                R.string.widget_screen_time_name,
                R.string.widget_screen_time_desc,
                Icons.Rounded.HourglassTop
            ),
            WidgetCatalogEntry(
                WidgetType.INTENTION,
                R.string.widget_intention_name,
                R.string.widget_intention_desc,
                Icons.Rounded.FormatQuote
            )
        )
    }

    BlurredCollapsingScreen(
        title = stringResource(R.string.app_name),
        bottomPadding = bottomPadding
    ) { topPad, bottomPad, _, hazeMod ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(hazeMod),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = topPad, bottom = bottomPad),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            items(catalog) { entry ->
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = entry.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = stringResource(entry.titleRes),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = stringResource(entry.descRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = { onPinWidget(entry.type) },
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text(stringResource(R.string.add_to_home), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.active_widgets_title),
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (activeWidgets.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.no_active_widgets),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(activeWidgets, key = { it.appWidgetId }) { widget ->
                    val titleRes = when (widget.type) {
                        WidgetType.TEXT_LAUNCHER -> R.string.widget_text_launcher_name
                        WidgetType.BLANK_SPACER -> R.string.widget_blank_spacer_name
                        WidgetType.CLOCK_DATE_BATTERY -> R.string.widget_clock_name
                        WidgetType.SCREEN_TIME -> R.string.widget_screen_time_name
                        WidgetType.INTENTION -> R.string.widget_intention_name
                    }
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.animateItem()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(stringResource(titleRes), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "#${widget.appWidgetId}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (widget.type != WidgetType.BLANK_SPACER) {
                                FilledTonalButton(
                                    onClick = { onEditWidget(widget.appWidgetId, widget.type) },
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(4.dp))
                                    Text(stringResource(R.string.edit_widget))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlobalThemeTab(
    bottomPadding: Dp,
    onSyncedMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val container = remember { (context.applicationContext as BlankSpacesApp).container }
    val savedGlobalStyle by container.preferencesRepository.globalStyle.collectAsState(initial = WidgetStyle())
    var draftStyle by remember(savedGlobalStyle) { mutableStateOf(savedGlobalStyle) }
    val scope = rememberCoroutineScope()
    val isArabic = LocalConfiguration.current.locales[0].language == "ar"

    BlurredCollapsingScreen(
        title = stringResource(R.string.theme_title),
        bottomPadding = bottomPadding
    ) { topPad, bottomPad, _, hazeMod ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(hazeMod),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = topPad, bottom = bottomPad),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.theme_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                WidgetLivePreviewCard(
                    style = draftStyle,
                    previewLines = if (isArabic) {
                        listOf("الهاتف", "الرسائل", "الملاحظات", "الكاميرا")
                    } else {
                        listOf("Phone", "Messages", "Notes", "Camera")
                    }
                )
            }

            item {
                StyleEditorSection(
                    style = draftStyle,
                    onStyleChange = { updated ->
                        draftStyle = updated
                        scope.launch {
                            container.preferencesRepository.updateGlobalStyle(updated)
                            WidgetUpdater.updateAllWidgets(context)
                        }
                    }
                )
            }

            item {
                Button(
                    onClick = {
                        scope.launch {
                            container.preferencesRepository.updateGlobalStyle(draftStyle)
                            container.widgetDao.applyStyleToAllWidgets(
                                backgroundColor = draftStyle.backgroundColor,
                                backgroundAlpha = draftStyle.backgroundAlpha,
                                textColor = draftStyle.textColor,
                                textSizeSp = draftStyle.textSizeSp,
                                alignment = draftStyle.alignment.name,
                                font = draftStyle.font.name,
                                itemSpacingDp = draftStyle.itemSpacingDp,
                                cornerStyle = draftStyle.cornerStyle.name
                            )
                            WidgetUpdater.updateAllWidgets(context)
                            onSyncedMessage(context.getString(R.string.applied_to_all))
                        }
                    },
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(stringResource(R.string.apply_to_all), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun WallpapersTab(
    bottomPadding: Dp,
    onWallpaperSet: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isArabic = LocalConfiguration.current.locales[0].language == "ar"
    var chosenWallpaper by remember { mutableStateOf<MinimalWallpaper?>(null) }

    BlurredCollapsingScreen(
        title = stringResource(R.string.wallpapers_title),
        bottomPadding = bottomPadding
    ) { topPad, bottomPad, _, hazeMod ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = topPad, bottom = bottomPad),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .then(hazeMod)
        ) {
            items(StyleCatalog.wallpapers, key = { it.id }) { wp ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.75f)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color(wp.colorInt))
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            RoundedCornerShape(26.dp)
                        )
                        .clickable { chosenWallpaper = wp }
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Text(
                        text = if (isArabic) wp.nameAr else wp.nameEn,
                        color = if (wp.isDark) Color(0xFFF5F5F0) else Color(0xFF1A1A1A),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
    }

    chosenWallpaper?.let { wp ->
        AlertDialog(
            onDismissRequest = { chosenWallpaper = null },
            title = { Text(stringResource(R.string.set_wallpaper_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(
                        onClick = {
                            scope.launch {
                                applySolidWallpaper(context, wp.colorInt, WallpaperManager.FLAG_SYSTEM)
                                chosenWallpaper = null
                                onWallpaperSet(context.getString(R.string.wallpaper_set_success))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) { Text(stringResource(R.string.wallpaper_home)) }

                    FilledTonalButton(
                        onClick = {
                            scope.launch {
                                applySolidWallpaper(context, wp.colorInt, WallpaperManager.FLAG_LOCK)
                                chosenWallpaper = null
                                onWallpaperSet(context.getString(R.string.wallpaper_set_success))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) { Text(stringResource(R.string.wallpaper_lock)) }

                    Button(
                        onClick = {
                            scope.launch {
                                applySolidWallpaper(
                                    context,
                                    wp.colorInt,
                                    WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                                )
                                chosenWallpaper = null
                                onWallpaperSet(context.getString(R.string.wallpaper_set_success))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) { Text(stringResource(R.string.wallpaper_both)) }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { chosenWallpaper = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

private suspend fun applySolidWallpaper(context: android.content.Context, colorInt: Int, flags: Int) {
    withContext(Dispatchers.IO) {
        val wm = WallpaperManager.getInstance(context)
        val bitmap = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).drawColor(colorInt)
        wm.setBitmap(bitmap, null, true, flags)
        bitmap.recycle()
    }
}

@Composable
private fun SettingsTab(
    bottomPadding: Dp,
    hasUsagePermission: Boolean,
    onReplayOnboarding: () -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isArabicSelected = LocalConfiguration.current.locales[0].language == "ar"

    BlurredCollapsingScreen(
        title = stringResource(R.string.settings_title),
        bottomPadding = bottomPadding
    ) { topPad, bottomPad, _, hazeMod ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(hazeMod),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = topPad, bottom = bottomPad),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Language Switcher
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Language, contentDescription = null)
                            Text(stringResource(R.string.language_title), style = MaterialTheme.typography.titleMedium)
                        }
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = isArabicSelected,
                                onClick = {
                                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ar"))
                                },
                                shape = SegmentedButtonDefaults.itemShape(0, 2)
                            ) { Text(stringResource(R.string.language_arabic)) }

                            SegmentedButton(
                                selected = !isArabicSelected,
                                onClick = {
                                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
                                },
                                shape = SegmentedButtonDefaults.itemShape(1, 2)
                            ) { Text(stringResource(R.string.language_english)) }
                        }
                    }
                }
            }

            // Usage Stats Permission Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.clickable {
                        context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(Icons.Rounded.HourglassTop, contentDescription = null)
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.usage_permission_title), style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = stringResource(
                                    if (hasUsagePermission) R.string.usage_permission_granted
                                    else R.string.usage_permission_missing
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (hasUsagePermission) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Actions
            item {
                FilledTonalButton(
                    onClick = {
                        scope.launch {
                            WidgetUpdater.updateAllWidgets(context)
                            onMessage(context.getString(R.string.widgets_refreshed))
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text(stringResource(R.string.refresh_all_widgets))
                }
            }

            item {
                FilledTonalButton(
                    onClick = onReplayOnboarding,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(stringResource(R.string.replay_onboarding))
                }
            }
        }
    }
}
