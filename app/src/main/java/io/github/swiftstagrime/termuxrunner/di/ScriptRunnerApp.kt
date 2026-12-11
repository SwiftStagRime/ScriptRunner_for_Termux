package io.github.swiftstagrime.termuxrunner.di

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.Lazy
import dagger.hilt.android.HiltAndroidApp
import io.github.swiftstagrime.termuxrunner.data.automation.AutomationScheduler
import io.github.swiftstagrime.termuxrunner.data.local.AppDatabase
import io.github.swiftstagrime.termuxrunner.data.local.KeyManager
import io.github.swiftstagrime.termuxrunner.data.shortcut.DynamicShortcutSyncer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class ScriptRunnerApp :
    Application(),
    Configuration.Provider {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    // Lazy: eager injection would build the DAO graph and the encrypted
    // database on the main thread during Application injection.
    @Inject
    lateinit var automationScheduler: Lazy<AutomationScheduler>

    @Inject
    lateinit var appDatabase: Lazy<AppDatabase>

    @Inject
    lateinit var keyManager: KeyManager

    @Inject
    lateinit var dynamicShortcutSyncer: Lazy<DynamicShortcutSyncer>

    private val startupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        keyManager.prefetch()
        startupScope.launch {
            // Warm the Room graph off the main thread.
            appDatabase.get()
            automationScheduler.get().ensureSweepEnqueued()
            automationScheduler.get().reconcileEventWatcher()
            dynamicShortcutSyncer.get().start()
        }
    }

    override val workManagerConfiguration: Configuration
        get() =
            Configuration
                .Builder()
                .setWorkerFactory(workerFactory)
                .build()
}
