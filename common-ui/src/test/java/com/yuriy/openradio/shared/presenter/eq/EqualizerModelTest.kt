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

package com.yuriy.openradio.shared.presenter.eq

import com.yuriy.openradio.shared.model.eq.EqualizerState
import com.yuriy.openradio.shared.presenter.screen.Destination
import com.yuriy.openradio.shared.presenter.screen.ScreenStack
import org.junit.Assert.assertEquals
import org.junit.Test

class EqualizerModelTest {

    private val mLayer = FakeEqualizerLayer()
    private val mScreens = ScreenStack()
    private val mModel = EqualizerModel(mLayer, mScreens)

    @Test
    fun withoutAStoredStateTheScreenSaysTheEqualizerIsNotAvailable() {
        mLayer.hasState = false

        mModel.open()

        assertEquals(EqualizerScreenState.Unavailable, mModel.state.value)
        assertEquals(Destination.Equalizer, mScreens.top.value)
        assertEquals(emptyList<String>(), mLayer.calls)
    }

    @Test
    fun aStoredStateShowsItsPresetsTheSelectedOneAndEveryBandInOrder() {
        mLayer.stored = equalizerState(2, STORED_LEVELS)

        mModel.open()

        assertEquals(
            EqualizerScreenState.Available(PRESETS, 2, bands(STORED_LEVELS)),
            mModel.state.value,
        )
        assertEquals(Destination.Equalizer, mScreens.top.value)
    }

    @Test
    fun openingSavesNothingAndAppliesNothing() {
        mLayer.live = true

        mModel.open()

        assertEquals(listOf("load"), mLayer.calls)
    }

    @Test
    fun laterChangesToTheLayersStateDoNotReachTheShownState() {
        mModel.open()

        val handed = mLayer.handedOut.last()
        handed.currentPreset = 4
        handed.bandLevels = shortArrayOf(1, 2, 3, 4, 5)
        handed.presets = listOf("Changed")

        assertEquals(
            EqualizerScreenState.Available(PRESETS, 0, bands(STORED_LEVELS)),
            mModel.state.value,
        )
    }

    @Test
    fun choosingAnotherPresetLoadsSetsSavesThenApplies() {
        mModel.open()
        mLayer.calls.clear()

        mModel.choose(3)

        assertEquals(listOf("load", "save(3)", "apply(3)"), mLayer.calls)
        assertEquals(3, mLayer.stored.currentPreset.toInt())
    }

    @Test
    fun aLiveEqualizerAnswersWithTheBandsOfTheAppliedPreset() {
        mLayer.live = true
        mModel.open()

        mModel.choose(3)

        assertEquals(
            EqualizerScreenState.Available(PRESETS, 3, bands(LIVE_LEVELS)),
            mModel.state.value,
        )
    }

    @Test
    fun withoutALiveEqualizerTheChoiceShowsAndTheBandsStayAsTheyWere() {
        mModel.open()

        mModel.choose(3)

        assertEquals(
            EqualizerScreenState.Available(PRESETS, 3, bands(STORED_LEVELS)),
            mModel.state.value,
        )
    }

    @Test
    fun choosingTheSelectedPresetDoesNothing() {
        mLayer.stored = equalizerState(3, STORED_LEVELS)
        mModel.open()
        mLayer.calls.clear()

        mModel.choose(3)

        assertEquals(emptyList<String>(), mLayer.calls)
        assertEquals(
            EqualizerScreenState.Available(PRESETS, 3, bands(STORED_LEVELS)),
            mModel.state.value,
        )
    }

    @Test
    fun anIndexOutsideThePresetsIsIgnored() {
        mModel.open()
        mLayer.calls.clear()

        mModel.choose(PRESETS.size)
        mModel.choose(-1)

        assertEquals(emptyList<String>(), mLayer.calls)
        assertEquals(
            EqualizerScreenState.Available(PRESETS, 0, bands(STORED_LEVELS)),
            mModel.state.value,
        )
    }

    @Test
    fun choosingWhileTheEqualizerIsNotAvailableDoesNothing() {
        mLayer.hasState = false
        mModel.open()
        mLayer.calls.clear()

        mModel.choose(1)

        assertEquals(emptyList<String>(), mLayer.calls)
        assertEquals(EqualizerScreenState.Unavailable, mModel.state.value)
    }

    @Test
    fun theScreenStaysOpenAfterAChoice() {
        mScreens.push(Destination.Settings)
        mModel.open()

        mModel.choose(1)

        assertEquals(
            listOf<Destination>(Destination.Settings, Destination.Equalizer),
            mScreens.snapshot(),
        )
    }

    @Test
    fun aStateWithoutPresetsOrBandsIsShownAsAvailableAndEmpty() {
        mLayer.stored = EqualizerState()

        mModel.open()

        assertEquals(EqualizerScreenState.Available(emptyList(), 0, emptyList()), mModel.state.value)
    }

    @Test
    fun reopeningReadsTheStoredStateAgain() {
        mModel.open()
        mScreens.pop()
        mLayer.stored = equalizerState(4, LIVE_LEVELS)

        mModel.open()

        assertEquals(
            EqualizerScreenState.Available(PRESETS, 4, bands(LIVE_LEVELS)),
            mModel.state.value,
        )
    }
}
