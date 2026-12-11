package io.github.swiftstagrime.termuxrunner.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.swiftstagrime.termuxrunner.domain.repository.UserPreferencesRepository
import io.github.swiftstagrime.termuxrunner.ui.theme.AppTheme
import io.github.swiftstagrime.termuxrunner.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Manages general app settings and UI preferences using Jetpack DataStore.
 */

class UserPreferencesRepositoryImpl
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : UserPreferencesRepository {
        private object Keys {
            val THEME_ACCENT = stringPreferencesKey("theme_accent")
            val THEME_MODE = stringPreferencesKey("theme_mode")
            val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
            val SELECTED_CUSTOM_THEME_ID = intPreferencesKey("selected_custom_theme_id")
            val EDITOR_LINE_WRAPPING_ENABLED = booleanPreferencesKey("editor_line_wrapping_enabled")
            val WEBHOOK_ENABLED = booleanPreferencesKey("webhook_enabled")
            val SHOW_QS_BANNER = booleanPreferencesKey("show_qs_banner")
            val DYNAMIC_SHORTCUTS_ENABLED = booleanPreferencesKey("dynamic_shortcuts_enabled")
            val SCRIPT_SORT_OPTION = stringPreferencesKey("script_sort_option")
            val AUTOMATION_SORT_OPTION = stringPreferencesKey("automation_sort_option")
        }

        override val selectedAccent: Flow<AppTheme> =
            context.dataStore.data
                .map { prefs ->
                    val name = prefs[Keys.THEME_ACCENT] ?: AppTheme.GREEN.name
                    try {
                        AppTheme.valueOf(name)
                    } catch (_: Exception) {
                        AppTheme.GREEN
                    }
                }

        override val selectedMode: Flow<ThemeMode> =
            context.dataStore.data
                .map { prefs ->
                    val name = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
                    try {
                        ThemeMode.valueOf(name)
                    } catch (_: Exception) {
                        ThemeMode.SYSTEM
                    }
                }

        override val selectedCustomThemeId: Flow<Int?> =
            context.dataStore.data.map { it[Keys.SELECTED_CUSTOM_THEME_ID] }

        override suspend fun setAccent(accent: AppTheme) {
            context.dataStore.edit { it[Keys.THEME_ACCENT] = accent.name }
        }

        override suspend fun setMode(mode: ThemeMode) {
            context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
        }

        override val hasCompletedOnboarding: Flow<Boolean> =
            context.dataStore.data
                .map { preferences -> preferences[Keys.ONBOARDING_COMPLETED] ?: false }

        override suspend fun setOnboardingCompleted(completed: Boolean) {
            context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
        }

        private fun getTileKey(index: Int) = intPreferencesKey("qs_tile_${index}_script_id")

        override fun getScriptIdForTile(tileIndex: Int): Flow<Int?> =
            context.dataStore.data
                .map { preferences -> preferences[getTileKey(tileIndex)] }

        override suspend fun setScriptIdForTile(
            tileIndex: Int,
            scriptId: Int?,
        ) {
            context.dataStore.edit { preferences ->
                val key = getTileKey(tileIndex)
                if (scriptId == null) {
                    preferences.remove(key)
                } else {
                    preferences[key] = scriptId
                }
            }
        }

        override suspend fun setCustomThemeId(id: Int) {
            context.dataStore.edit { it[Keys.SELECTED_CUSTOM_THEME_ID] = id }
        }

        override val editorLineWrappingEnabled: Flow<Boolean> =
            context.dataStore.data
                .map { preferences -> preferences[Keys.EDITOR_LINE_WRAPPING_ENABLED] ?: false }

        override suspend fun setEditorLineWrappingEnabled(enabled: Boolean) {
            context.dataStore.edit { it[Keys.EDITOR_LINE_WRAPPING_ENABLED] = enabled }
        }

        override val isWebhookEnabled: Flow<Boolean> =
            context.dataStore.data
                .map { preferences -> preferences[Keys.WEBHOOK_ENABLED] ?: false }

        override suspend fun setWebhookEnabled(enabled: Boolean) {
            context.dataStore.edit { it[Keys.WEBHOOK_ENABLED] = enabled }
        }

        override val showQuickSettingsBanner: Flow<Boolean> =
            context.dataStore.data
                .map { preferences -> preferences[Keys.SHOW_QS_BANNER] ?: true }

        override suspend fun setShowQuickSettingsBanner(enabled: Boolean) {
            context.dataStore.edit { it[Keys.SHOW_QS_BANNER] = enabled }
        }

        override val dynamicShortcutsEnabled: Flow<Boolean> =
            context.dataStore.data
                .map { preferences -> preferences[Keys.DYNAMIC_SHORTCUTS_ENABLED] ?: false }

        override suspend fun setDynamicShortcutsEnabled(enabled: Boolean) {
            context.dataStore.edit { it[Keys.DYNAMIC_SHORTCUTS_ENABLED] = enabled }
        }

        override val scriptSortOption: Flow<String> =
            context.dataStore.data
                .map { preferences -> preferences[Keys.SCRIPT_SORT_OPTION] ?: "" }

        override suspend fun setScriptSortOption(option: String) {
            context.dataStore.edit { it[Keys.SCRIPT_SORT_OPTION] = option }
        }

        override val automationSortOption: Flow<String> =
            context.dataStore.data
                .map { preferences -> preferences[Keys.AUTOMATION_SORT_OPTION] ?: "" }

        override suspend fun setAutomationSortOption(option: String) {
            context.dataStore.edit { it[Keys.AUTOMATION_SORT_OPTION] = option }
        }
    }

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")
