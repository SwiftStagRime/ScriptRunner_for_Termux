package io.github.swiftstagrime.termuxrunner.domain.repository

import io.github.swiftstagrime.termuxrunner.ui.theme.AppTheme
import io.github.swiftstagrime.termuxrunner.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val hasCompletedOnboarding: Flow<Boolean>
    val selectedAccent: Flow<AppTheme>
    val selectedMode: Flow<ThemeMode>
    val selectedCustomThemeId: Flow<Int?>
    val editorLineWrappingEnabled: Flow<Boolean>

    suspend fun setMode(mode: ThemeMode)

    suspend fun setAccent(accent: AppTheme)

    suspend fun setOnboardingCompleted(completed: Boolean)

    suspend fun setEditorLineWrappingEnabled(enabled: Boolean)

    val isWebhookEnabled: Flow<Boolean>

    suspend fun setWebhookEnabled(enabled: Boolean)

    val showQuickSettingsBanner: Flow<Boolean>

    suspend fun setShowQuickSettingsBanner(enabled: Boolean)

    val dynamicShortcutsEnabled: Flow<Boolean>

    suspend fun setDynamicShortcutsEnabled(enabled: Boolean)

    fun getScriptIdForTile(tileIndex: Int): Flow<Int?>

    suspend fun setScriptIdForTile(
        tileIndex: Int,
        scriptId: Int?,
    )

    suspend fun setCustomThemeId(id: Int)

    val scriptSortOption: Flow<String>

    suspend fun setScriptSortOption(option: String)

    val automationSortOption: Flow<String>

    suspend fun setAutomationSortOption(option: String)
}
