package com.blankspaces.android

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.blankspaces.android.data.local.WidgetDatabase
import com.blankspaces.android.data.preferences.GlobalPreferencesRepository
import com.blankspaces.android.data.repository.InstalledAppsRepository
import com.blankspaces.android.data.repository.ScreenTimeRepository

class AppContainer(context: Context) {
    val database: WidgetDatabase = WidgetDatabase.getInstance(context)
    val widgetDao = database.widgetDao()
    val preferencesRepository = GlobalPreferencesRepository(context)
    val installedAppsRepository = InstalledAppsRepository(context)
    val screenTimeRepository = ScreenTimeRepository(context)
}

class BlankSpacesApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
