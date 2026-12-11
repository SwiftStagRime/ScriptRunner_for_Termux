package io.github.swiftstagrime.termuxrunner.domain.repository

import androidx.core.content.pm.ShortcutInfoCompat
import io.github.swiftstagrime.termuxrunner.domain.model.Script

interface ShortcutRepository {
    fun isPinningSupported(): Boolean

    suspend fun createShortcutInfo(
        script: Script,
        useThemedIcon: Boolean,
    ): ShortcutInfoCompat?

    /** Publishes scripts as dynamic shortcuts and removes shortcuts whose scripts are gone. */
    suspend fun syncDynamicShortcuts(scripts: List<Script>)

    fun clearDynamicShortcuts()
}
