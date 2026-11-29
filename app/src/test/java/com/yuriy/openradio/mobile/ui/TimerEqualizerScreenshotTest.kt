/*
 * Copyright 2026 The "FreeNetRadio" Project.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.yuriy.openradio.mobile.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollToNode
import com.github.jcszymansk.console.design.ConsoleTheme
import com.github.takahirom.roborazzi.captureRoboImage
import com.yuriy.openradio.mobile.view.settings.EqualizerScreen
import com.yuriy.openradio.mobile.view.settings.SettingsTags
import com.yuriy.openradio.mobile.view.settings.SleepTimerScreen
import com.yuriy.openradio.shared.presenter.eq.EqualizerScreenState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The sleep timer and equaliser screens REQ-015 names, in dark and light. The owner reviews them
 * against DESIGN.md and, for the sleep timer, the `msgsched-edit-*` references.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class TimerEqualizerScreenshotTest(private val mTheme: String, private val mDark: Boolean) {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun equalizerAvailable() {
        render { EqualizerScreen(TimerEqualizerFixtures.equalizer, SettingsFixtures.noActions) }
        composeRule.onNodeWithTag(SettingsTags.CHOICE_LIST)
            .performScrollToNode(hasTestTag(SettingsTags.EQUALIZER_BANDS))
        composeRule.mainClock.advanceTimeByFrame()
        save("equalizer_available")
    }

    @Test
    fun equalizerNotAvailable() {
        render { EqualizerScreen(EqualizerScreenState.Unavailable, SettingsFixtures.noActions) }
        save("equalizer_not_available")
    }

    @Test
    fun sleepTimerOff() {
        render {
            SleepTimerScreen(
                enabled = false,
                date = TimerEqualizerFixtures.DATE,
                time = TimerEqualizerFixtures.TIME_24,
                actions = SettingsFixtures.noActions,
            )
        }
        save("sleep_timer_off")
    }

    @Test
    fun sleepTimerOnWithTheTwentyFourHourClock() {
        render {
            SleepTimerScreen(
                enabled = true,
                date = TimerEqualizerFixtures.DATE,
                time = TimerEqualizerFixtures.TIME_24,
                actions = SettingsFixtures.noActions,
            )
        }
        save("sleep_timer_24h")
    }

    @Test
    fun sleepTimerOnWithTheTwelveHourClock() {
        render {
            SleepTimerScreen(
                enabled = true,
                date = TimerEqualizerFixtures.DATE,
                time = TimerEqualizerFixtures.TIME_12,
                actions = SettingsFixtures.noActions,
            )
        }
        save("sleep_timer_12h")
    }

    /** Sets [content] on a held clock and advances one frame, so the capture is a fixed frame. */
    private fun render(content: @Composable () -> Unit) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            ConsoleTheme(darkTheme = mDark) {
                Box { content() }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
    }

    /** Captures the root as `settings_<name>_<theme>.png`. */
    private fun save(name: String) {
        composeRule.onRoot().captureRoboImage("src/test/screenshots/settings_${name}_$mTheme.png")
    }

    companion object {

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun themes(): List<Array<Any>> = listOf(arrayOf("dark", true), arrayOf("light", false))
    }
}
