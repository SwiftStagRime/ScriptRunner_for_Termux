package io.github.swiftstagrime.termuxrunner.domain.usecase

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.swiftstagrime.termuxrunner.R
import io.github.swiftstagrime.termuxrunner.domain.model.Script
import io.github.swiftstagrime.termuxrunner.domain.repository.ScriptRepository
import java.io.File
import java.util.UUID
import javax.inject.Inject

/** Creates an independent copy of a script under a new name. */
class DuplicateScriptUseCase
    @Inject
    constructor(
        private val scriptRepository: ScriptRepository,
        @ApplicationContext private val context: Context,
    ) {
        suspend operator fun invoke(script: Script): Script {
            val copy =
                script.copy(
                    id = 0,
                    name = "${script.name} ${context.getString(R.string.duplicate_name_suffix)}",
                    iconPath = copyIconFile(script.iconPath),
                    adbCode = null,
                )

            val newId = scriptRepository.insertScript(copy)
            return copy.copy(id = newId)
        }

        private fun copyIconFile(iconPath: String?): String? {
            if (iconPath == null) return null

            val source = File(iconPath)
            if (!source.exists()) return null

            return try {
                val directory =
                    File(context.filesDir, "script_icons").apply {
                        if (!exists()) mkdirs()
                    }
                val extension = source.extension.takeIf { it.isNotBlank() } ?: "webp"
                val target = File(directory, "icon_${UUID.randomUUID()}.$extension")
                source.copyTo(target, overwrite = true)
                target.absolutePath
            } catch (e: Exception) {
                Log.w("DuplicateScript", "Failed to copy icon: $iconPath", e)
                null
            }
        }
    }
