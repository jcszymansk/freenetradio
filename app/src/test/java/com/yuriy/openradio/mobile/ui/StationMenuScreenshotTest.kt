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
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import com.github.jcszymansk.console.design.ConsoleTheme
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.yuriy.openradio.mobile.view.main.MainScreen
import com.yuriy.openradio.mobile.view.main.MainScreenTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The long-press menu of REQ-015, in dark and light: a local station in the middle of Mine (all
 * four entries) and a favourite in the middle of FAV (moves only). The menu is a popup window, so
 * the clock runs and the whole screen is captured, as for the overflow menu; neither state has a
 * progress line, so running to idle ends.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class StationMenuScreenshotTest(private val mTheme: String, private val mDark: Boolean) {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun localStationMenu() = capture("mine_menu", "m2", "local")

    @Test
    fun favoriteMenu() = capture("fav_menu", "f2", "favorite")

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(state: String, rowId: String, name: String) {
        composeRule.setContent {
            ConsoleTheme(darkTheme = mDark) {
                Box { MainScreen(MainScreenFixtures.states.getValue(state), MainScreenFixtures.noActions) }
            }
        }
        composeRule.onNodeWithTag(MainScreenTags.row(rowId)).performTouchInput { longClick() }
        composeRule.waitForIdle()
        captureScreenRoboImage("src/test/screenshots/station_menu_${name}_$mTheme.png")
    }

    companion object {

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun themes(): List<Array<Any>> = listOf(arrayOf("dark", true), arrayOf("light", false))
    }
}
