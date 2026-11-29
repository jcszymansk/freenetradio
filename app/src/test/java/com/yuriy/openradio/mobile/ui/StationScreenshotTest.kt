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
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.jcszymansk.console.design.ConsoleTheme
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.yuriy.openradio.mobile.view.main.MainScreen
import com.yuriy.openradio.mobile.view.station.RemoveStationConfirmation
import com.yuriy.openradio.mobile.view.station.StationChoiceScreen
import com.yuriy.openradio.mobile.view.station.StationFormScreen
import com.yuriy.openradio.shared.presenter.station.StationChoiceField
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The station form, its COUNTRY choice screen and the remove confirmation, in dark and light.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class StationScreenshotTest(private val mTheme: String, private val mDark: Boolean) {

    @get:Rule
    val composeRule = createComposeRule()

    /** The empty add form. */
    @Test fun formAdd() = form("form_add")

    /** The edit form, filled, with the favourites switch on. */
    @Test fun formEdit() = form("form_edit")

    /** The add form with the blank name and stream URL problems under their fields. */
    @Test fun formRequired() = form("form_required")

    /** The form with the last save's failure under it. */
    @Test fun formFailure() = form("form_failure")

    /** The form mid-save, with the accent progress line under the top bar. */
    @Test fun formSaving() = form("form_saving", PROGRESS_FRAME_MILLIS)

    /** The COUNTRY choice screen with no country chosen, so None is selected. */
    @Test
    fun countryChoiceWithNoneSelected() {
        render {
            StationChoiceScreen(
                StationChoiceField.COUNTRY,
                StationFixtures.countries,
                "",
                StationFixtures.noActions,
            )
        }
        save("choice_country_none")
    }

    /**
     * The dialog is a window of its own, drawn only once the clock runs again; nothing in this
     * state animates for ever.
     */
    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun removeConfirmation() {
        render {
            Box {
                MainScreen(
                    MainScreenFixtures.states.getValue("mine_loaded"),
                    MainScreenFixtures.noActions,
                )
                RemoveStationConfirmation(StationFixtures.removal, {}, {})
            }
        }
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        captureScreenRoboImage("src/test/screenshots/station_remove_confirmation_$mTheme.png")
    }

    /**
     * The clock is held so the indeterminate progress line is drawn at one fixed frame and the
     * capture does not wait for an animation that never ends.
     */
    private fun render(content: @Composable () -> Unit) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            ConsoleTheme(darkTheme = mDark) {
                Box { content() }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
    }

    /**
     * Captures the form state [name] after [settleMillis] of the held clock; zero captures the
     * first frame.
     */
    private fun form(name: String, settleMillis: Long = 0L) {
        render {
            StationFormScreen(
                StationFixtures.states.getValue(name),
                StationFixtures.noActions,
            )
        }
        composeRule.mainClock.advanceTimeBy(settleMillis)
        save(name)
    }

    /** Captures the root to `src/test/screenshots/station_<name>_<theme>.png`. */
    private fun save(name: String) {
        composeRule.onRoot().captureRoboImage("src/test/screenshots/station_${name}_$mTheme.png")
    }

    companion object {

        /**
         * At the first frame the indeterminate progress line has not yet drawn its bar and shows
         * only the track; half a second in, the accent bar is on screen.
         */
        private const val PROGRESS_FRAME_MILLIS = 500L

        /** Draws every test against the dark theme and the light one. */
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun themes(): List<Array<Any>> = listOf(arrayOf("dark", true), arrayOf("light", false))
    }
}
