package io.github.swiftstagrime.termuxrunner.data.shortcut

import io.github.swiftstagrime.termuxrunner.domain.repository.ScriptRepository
import io.github.swiftstagrime.termuxrunner.domain.repository.ShortcutRepository
import io.github.swiftstagrime.termuxrunner.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

/** Keeps dynamic shortcuts in step with the script library while the process runs. */
@Singleton
class DynamicShortcutSyncer
    @Inject
    constructor(
        private val scriptRepository: ScriptRepository,
        private val shortcutRepository: ShortcutRepository,
        private val userPreferencesRepository: UserPreferencesRepository,
    ) {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        private var started = false

        @OptIn(FlowPreview::class)
        fun start() {
            if (started) return
            started = true

            combine(
                userPreferencesRepository.dynamicShortcutsEnabled,
                scriptRepository
                    .getAllScripts()
                    .debounce(SYNC_DEBOUNCE_MS)
                    .distinctUntilChanged(),
            ) { enabled, scripts -> enabled to scripts }
                .distinctUntilChanged()
                .onEach { (enabled, scripts) ->
                    if (enabled) {
                        shortcutRepository.syncDynamicShortcuts(scripts)
                    } else {
                        shortcutRepository.clearDynamicShortcuts()
                    }
                }.launchIn(scope)
        }

        companion object {
            private const val SYNC_DEBOUNCE_MS = 1000L
        }
    }
