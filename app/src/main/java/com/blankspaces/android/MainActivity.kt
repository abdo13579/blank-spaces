package com.blankspaces.android

import android.content.Context
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.core.os.LocaleListCompat
import com.blankspaces.android.domain.model.WidgetType
import com.blankspaces.android.ui.editor.WidgetEditorScreen
import com.blankspaces.android.ui.home.HomeScreen
import com.blankspaces.android.ui.onboarding.OnboardingScreen
import com.blankspaces.android.ui.theme.BlankSpacesTheme
import kotlinx.coroutines.launch

private sealed interface RootRoute {
    data object Loading : RootRoute
    data object Onboarding : RootRoute
    data object Home : RootRoute
    data class Editor(val appWidgetId: Int, val type: WidgetType) : RootRoute
}

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ensure Arabic is applied immediately on the very first launch even if device language is English
        val localePrefs = getSharedPreferences("blank_spaces_locale", Context.MODE_PRIVATE)
        if (!localePrefs.getBoolean("locale_initialized", false)) {
            localePrefs.edit().putBoolean("locale_initialized", true).apply()
            if (AppCompatDelegate.getApplicationLocales().isEmpty) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ar"))
                return
            }
        }

        enableEdgeToEdge()

        val prefs = (application as BlankSpacesApp).container.preferencesRepository

        setContent {
            BlankSpacesTheme {
                val onboardingCompleted by prefs.onboardingCompleted.collectAsState(initial = null)
                val scope = rememberCoroutineScope()
                var editingTarget by remember { mutableStateOf<Pair<Int, WidgetType>?>(null) }

                val currentRoute: RootRoute = when {
                    onboardingCompleted == null -> RootRoute.Loading
                    onboardingCompleted == false -> RootRoute.Onboarding
                    editingTarget != null -> RootRoute.Editor(editingTarget!!.first, editingTarget!!.second)
                    else -> RootRoute.Home
                }

                AnimatedContent(
                    targetState = currentRoute,
                    transitionSpec = {
                        when {
                            targetState is RootRoute.Editor -> {
                                (slideInVertically(
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                ) { it / 6 } + fadeIn()) togetherWith fadeOut()
                            }
                            initialState is RootRoute.Editor -> {
                                (fadeIn() + scaleIn(initialScale = 0.96f)) togetherWith
                                    (slideOutVertically { it / 6 } + fadeOut())
                            }
                            else -> {
                                (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) + scaleIn(initialScale = 0.97f)) togetherWith
                                    fadeOut(spring(stiffness = Spring.StiffnessMedium))
                            }
                        }
                    },
                    label = "root_navigation"
                ) { route ->
                    when (route) {
                        RootRoute.Loading -> Unit
                        RootRoute.Onboarding -> {
                            OnboardingScreen(
                                onFinished = {
                                    scope.launch { prefs.setOnboardingCompleted(true) }
                                }
                            )
                        }
                        is RootRoute.Editor -> {
                            WidgetEditorScreen(
                                appWidgetId = route.appWidgetId,
                                initialType = route.type,
                                onDone = { editingTarget = null },
                                onBack = { editingTarget = null }
                            )
                        }
                        RootRoute.Home -> {
                            HomeScreen(
                                onEditWidget = { id, type -> editingTarget = id to type },
                                onReplayOnboarding = {
                                    scope.launch { prefs.setOnboardingCompleted(false) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
