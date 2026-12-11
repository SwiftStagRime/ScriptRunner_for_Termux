package io.github.swiftstagrime.termuxrunner.di

import androidx.sqlite.db.SupportSQLiteOpenHelper
import io.github.swiftstagrime.termuxrunner.data.local.KeyManager
import kotlinx.coroutines.runBlocking
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import javax.inject.Inject

/**
 * Defers the SQLCipher setup (native lib, passphrase, key derivation) to the
 * first database access instead of database construction, keeping it off the
 * main thread during cold start.
 */
class KeyManagerFactory
    @Inject
    constructor(
        private val keyManager: KeyManager,
    ) : SupportSQLiteOpenHelper.Factory {
        override fun create(configuration: SupportSQLiteOpenHelper.Configuration): SupportSQLiteOpenHelper =
            LazyOpenHelper(configuration)

        private inner class LazyOpenHelper(
            private val configuration: SupportSQLiteOpenHelper.Configuration,
        ) : SupportSQLiteOpenHelper {
            private val lock = Any()

            private var delegate: SupportSQLiteOpenHelper? = null

            // Room toggles WAL during construction, before any open;
            // remember it and replay onto the real helper.
            private var walRequested: Boolean? = null

            private fun obtain(): SupportSQLiteOpenHelper =
                synchronized(lock) {
                    delegate?.let { return it }
                    System.loadLibrary("sqlcipher")
                    val passphrase = runBlocking { keyManager.getRoomPassphrase() }
                    val helper = SupportOpenHelperFactory(passphrase).create(configuration)
                    walRequested?.let { helper.setWriteAheadLoggingEnabled(it) }
                    delegate = helper
                    helper
                }

            override val databaseName: String? get() = obtain().databaseName

            override fun setWriteAheadLoggingEnabled(enabled: Boolean) {
                synchronized(lock) {
                    walRequested = enabled
                    delegate?.setWriteAheadLoggingEnabled(enabled)
                }
            }

            override val writableDatabase: androidx.sqlite.db.SupportSQLiteDatabase get() = obtain().writableDatabase

            override val readableDatabase: androidx.sqlite.db.SupportSQLiteDatabase get() = obtain().readableDatabase

            override fun close() {
                synchronized(lock) { delegate?.close() }
            }
        }
    }
