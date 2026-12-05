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

package com.yuriy.openradio.mobile.journey

import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.media3.common.util.UnstableApi
import androidx.test.core.app.ActivityScenario
import com.yuriy.openradio.mobile.view.activity.MainActivity
import com.yuriy.openradio.shared.model.media.MediaId
import com.yuriy.openradio.shared.model.media.RadioStation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull

/**
 * Selects [station] on its own rendered row on MINE, and puts the tabs back.
 *
 * The item handed over is the one the service lists under MINE and the parent is MINE's node, so
 * neither argument of the selection is invented here. [JourneyPlayback] makes the call a tap on
 * the row makes; [OfflinePlaybackJourneyTest.theStationRowStartsTheStationWithoutANetwork] taps
 * the row itself.
 */
@UnstableApi
internal fun selectTheStationFromMine(
    scenario: ActivityScenario<MainActivity>,
    compose: ComposeTestRule,
    profile: JourneyProfile,
    playback: JourneyPlayback,
    station: RadioStation,
) {
    val view = MainScreenView(compose)
    val navigation = JourneyNavigation(scenario, view)
    try {
        awaitTheStationOnMine(view, profile, station)
        val item = profile.browser.children(MediaId.MEDIA_ID_LOCAL_RADIO_STATIONS_LIST)
            .firstOrNull { it.mediaId == station.id }
        assertNotNull(
            "The station's row is on MINE but the service does not list it. " + view.describe(),
            item
        )
        playback.select(item!!, MediaId.MEDIA_ID_LOCAL_RADIO_STATIONS_LIST)
    } finally {
        navigation.returnToRoots()
    }
}

/**
 * Selects MINE and waits for it to list the seeded station, under its own name.
 */
@UnstableApi
internal fun awaitTheStationOnMine(view: MainScreenView, profile: JourneyProfile, station: RadioStation) {
    view.awaitTabs(profile.cleanInstallTabs())
    assertEquals(
        "MINE does not show the seeded station",
        listOf(BrowseRow(station.id, station.name)),
        profile.awaitSeededMine(view, station)
    )
}
