package com.blankspaces.android

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.blankspaces.android.ui.editor.WidgetEditorScreen
import com.blankspaces.android.ui.theme.BlankSpacesTheme
import com.blankspaces.android.widget.WidgetUpdater

class WidgetConfigActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        // Default to CANCELED if user backs out before saving
        val cancelResult = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        setResult(RESULT_CANCELED, cancelResult)

        val detectedType = WidgetUpdater.detectWidgetType(this, appWidgetId)

        setContent {
            BlankSpacesTheme {
                WidgetEditorScreen(
                    appWidgetId = appWidgetId,
                    initialType = detectedType,
                    onDone = {
                        val okResult = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                        setResult(RESULT_OK, okResult)
                        finish()
                    },
                    onBack = { finish() }
                )
            }
        }
    }
}
