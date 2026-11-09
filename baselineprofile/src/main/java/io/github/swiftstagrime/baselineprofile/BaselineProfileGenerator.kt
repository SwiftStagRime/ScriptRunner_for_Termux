package io.github.swiftstagrime.baselineprofile

import android.view.KeyEvent
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generates the baseline profile by walking the journeys that matter on a
 * cold device: startup + onboarding + first Home render (startup profile),
 * then settings, automations, script creation and opening the created script
 * (full profile).
 *
 * ```
 * ./gradlew :app:generateBaselineProfile
 * ```
 *
 * Requires API 33+ or a rooted API 28+ device/emulator. The app sets
 * `testTagsAsResourceId`, so `testTag`s appear as bare resource-ids —
 * `By.res(tag)` matches them regardless of locale.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() {
        val targetPackage = InstrumentationRegistry.getArguments().getString("targetAppId")
            ?: "io.github.swiftstagrime.termuxrunner"

        rule.collect(
            packageName = targetPackage,
            includeInStartupProfile = true,
        ) {
            pressHome()
            startActivityAndWait()
            device.waitForIdle()

            handleOnboarding(device)

            repeat(3) {
                swipeUp(device)
                device.waitForIdle()
            }
        }

        rule.collect(
            packageName = targetPackage,
            includeInStartupProfile = false,
        ) {
            pressHome()
            startActivityAndWait()
            device.waitForIdle()

            handleOnboarding(device)

            navigateSettings(device)
            navigateAutomations(device)

            val scriptName = "Baseline_Test_Script"
            createScript(device, scriptName)
            openScript(device, scriptName)

            swipeUp(device)
            device.waitForIdle()
        }
    }

    private fun handleOnboarding(device: UiDevice) {
        val onHome = By.res("fab_add_script")
        val onboarding = By.res("onboarding_next_button")

        // The onboarding showcase pages embed a mock Home with the same
        // test tags — Home is only real once the Next button is gone.
        fun onRealHome() =
            device.findObject(onHome) != null && device.findObject(onboarding) == null

        val seen = device.wait(Until.findObject(onboarding), 8000)
        if (seen == null) {
            if (device.wait(Until.findObject(onHome), 10000) == null) {
                device.dumpWindowHierarchy(System.out)
                throw RuntimeException("No onboarding and no Home after launch")
            }
            return
        }

        var misses = 0
        for (i in 0..25) {
            if (onRealHome()) return
            val btn = device.wait(Until.findObject(onboarding), 2000)
            if (btn == null) {
                if (++misses >= 3) break
                continue
            }
            misses = 0
            try {
                btn.click()
            } catch (_: StaleObjectException) {
            }
            device.waitForIdle()
        }

        if (!onRealHome()) {
            device.dumpWindowHierarchy(System.out)
            throw RuntimeException("Onboarding did not complete — Home not reachable")
        }
    }

    private fun navigateSettings(device: UiDevice) {
        click(By.res("home_settings_btn"), device, 5000)
        device.waitForIdle()
        swipeUp(device)
        device.waitForIdle()
        swipeUp(device)
        device.waitForIdle()
        if (device.findObject(By.res("settings_back_btn")) == null) {
            swipeDown(device)
            device.waitForIdle()
            swipeDown(device)
            device.waitForIdle()
        }
        click(By.res("settings_back_btn"), device, 5000)
        device.waitForIdle()
    }

    private fun navigateAutomations(device: UiDevice) {
        click(By.res("home_automation_btn"), device, 5000)
        device.waitForIdle()
        swipeUp(device)
        device.waitForIdle()
        device.pressBack()
        device.waitForIdle()
    }

    private fun createScript(device: UiDevice, name: String) {
        click(By.res("fab_add_script"), device, 5000)
        device.waitForIdle()

        // NB: executeShellCommand does not strip shell quotes — never wrap
        // the text in '...', and escape spaces as %s.
        click(By.res("code_editor_input"), device, 5000)
        device.executeShellCommand("input text echo%shello")
        device.pressKeyCode(KeyEvent.KEYCODE_ENTER)
        device.executeShellCommand("input text ls%s-la")
        device.waitForIdle()

        click(By.res("editor_save_btn"), device, 5000)
        device.waitForIdle()

        // The config dialog is a separate window without testTagsAsResourceId;
        // the first EditText in it is the Script Name field.
        val nameField =
            device.wait(Until.findObject(By.res("config_name_input")), 3000)
                ?: device.wait(Until.findObject(By.clazz("android.widget.EditText")), 5000)
                ?: run {
                    device.dumpWindowHierarchy(System.out)
                    throw RuntimeException("Could not find the Script Name input field")
                }
        nameField.clickStaleSafe { device.findObject(By.clazz("android.widget.EditText")) }
        device.waitForIdle()
        device.executeShellCommand("input text $name")
        device.waitForIdle()

        if (device.findObjects(By.clazz("android.widget.EditText")).none { it.text == name }) {
            device.dumpWindowHierarchy(System.out)
            throw RuntimeException("Script name '$name' did not land in the input field")
        }
        hideKeyboardIfShown(device)

        click(By.res("config_save_btn"), device, 3000, "Save", "Сохранить")
        device.waitForIdle()
    }

    private fun openScript(device: UiDevice, name: String) {
        var card = device.wait(Until.findObject(By.text(name)), 4000)
        var scrolls = 0
        while (card == null && scrolls < 6) {
            swipeUp(device)
            device.waitForIdle()
            card = device.wait(Until.findObject(By.text(name)), 2000)
            scrolls++
        }
        if (card == null) {
            device.dumpWindowHierarchy(System.out)
            throw RuntimeException("Created script '$name' not visible on Home")
        }
        card.clickStaleSafe { device.findObject(By.text(name)) }
        device.waitForIdle()

        device.wait(Until.findObject(By.res("code_editor_input")), 5000)
        swipeUp(device)
        device.waitForIdle()
        swipeUp(device)
        device.waitForIdle()
        device.pressBack()
        device.waitForIdle()
    }

    private fun UiObject2.clickStaleSafe(refind: () -> UiObject2?) {
        try {
            click()
        } catch (_: StaleObjectException) {
            refind()?.click()
        }
    }

    private fun hideKeyboardIfShown(device: UiDevice) {
        // Back with no IME open would pop the screen/dialog instead.
        val shown = device.executeShellCommand("dumpsys input_method")
            .contains("mInputShown=true")
        if (shown) {
            device.pressBack()
            device.waitForIdle()
        }
    }

    private fun swipeUp(device: UiDevice) {
        device.swipe(
            device.displayWidth / 2, (device.displayHeight * 0.75).toInt(),
            device.displayWidth / 2, (device.displayHeight * 0.25).toInt(), 10,
        )
    }

    private fun swipeDown(device: UiDevice) {
        device.swipe(
            device.displayWidth / 2, (device.displayHeight * 0.25).toInt(),
            device.displayWidth / 2, (device.displayHeight * 0.75).toInt(), 10,
        )
    }

    // Dialog windows have no testTagsAsResourceId, so tags can be invisible
    // there — fall back to content descriptions; stale nodes are retried.
    private fun click(
        by: BySelector,
        device: UiDevice,
        timeoutMs: Long,
        vararg descFallbacks: String,
    ) {
        var wait = timeoutMs
        repeat(4) { attempt ->
            val obj =
                device.wait(Until.findObject(by), wait)
                    ?: descFallbacks.firstNotNullOfOrNull { d ->
                        device.wait(Until.findObject(By.desc(d)), 2000)
                    }
            if (obj == null) {
                if (attempt == 3) {
                    device.dumpWindowHierarchy(System.out)
                    throw RuntimeException("Could not find element $by (fallbacks: ${descFallbacks.toList()})")
                }
                wait = 2000
                return@repeat
            }
            try {
                obj.click()
                return
            } catch (_: StaleObjectException) {
                wait = 2000
            }
        }
    }
}
