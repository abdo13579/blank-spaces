package com.blankspaces.android.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface WidgetDao {
    @Query("SELECT * FROM widget_configs ORDER BY appWidgetId ASC")
    fun observeAllConfigs(): Flow<List<WidgetConfigEntity>>

    @Query("SELECT * FROM widget_configs ORDER BY appWidgetId ASC")
    suspend fun getAllConfigs(): List<WidgetConfigEntity>

    @Query("SELECT * FROM widget_configs WHERE appWidgetId = :appWidgetId LIMIT 1")
    suspend fun getConfig(appWidgetId: Int): WidgetConfigEntity?

    @Query("SELECT * FROM widget_configs WHERE appWidgetId = :appWidgetId LIMIT 1")
    fun observeConfig(appWidgetId: Int): Flow<WidgetConfigEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: WidgetConfigEntity)

    @Query("DELETE FROM widget_configs WHERE appWidgetId = :appWidgetId")
    suspend fun deleteConfig(appWidgetId: Int)

    @Query("SELECT * FROM launcher_app_items WHERE appWidgetId = :appWidgetId ORDER BY position ASC")
    fun observeAppsForWidget(appWidgetId: Int): Flow<List<LauncherAppItemEntity>>

    @Query("SELECT * FROM launcher_app_items WHERE appWidgetId = :appWidgetId ORDER BY position ASC")
    suspend fun getAppsForWidget(appWidgetId: Int): List<LauncherAppItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(items: List<LauncherAppItemEntity>)

    @Query("DELETE FROM launcher_app_items WHERE appWidgetId = :appWidgetId")
    suspend fun deleteAppsForWidget(appWidgetId: Int)

    @Transaction
    suspend fun replaceAppsForWidget(appWidgetId: Int, items: List<LauncherAppItemEntity>) {
        deleteAppsForWidget(appWidgetId)
        insertApps(items.mapIndexed { index, item -> item.copy(appWidgetId = appWidgetId, position = index) })
    }

    @Transaction
    suspend fun deleteWidgetCompletely(appWidgetId: Int) {
        deleteAppsForWidget(appWidgetId)
        deleteConfig(appWidgetId)
    }

    @Query(
        """
        UPDATE widget_configs SET
            useGlobalStyle = 1,
            backgroundColor = :backgroundColor,
            backgroundAlpha = :backgroundAlpha,
            textColor = :textColor,
            textSizeSp = :textSizeSp,
            alignment = :alignment,
            font = :font,
            itemSpacingDp = :itemSpacingDp,
            cornerStyle = :cornerStyle
        """
    )
    suspend fun applyStyleToAllWidgets(
        backgroundColor: Int,
        backgroundAlpha: Int,
        textColor: Int,
        textSizeSp: Float,
        alignment: String,
        font: String,
        itemSpacingDp: Int,
        cornerStyle: String
    )
}
