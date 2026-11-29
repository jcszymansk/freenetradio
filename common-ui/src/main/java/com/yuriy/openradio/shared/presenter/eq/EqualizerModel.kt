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

import androidx.annotation.MainThread
import com.yuriy.openradio.shared.model.eq.EqualizerLayer
import com.yuriy.openradio.shared.model.eq.EqualizerState
import com.yuriy.openradio.shared.presenter.screen.Destination
import com.yuriy.openradio.shared.presenter.screen.ScreenStack
import com.yuriy.openradio.shared.utils.AppLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** One band: its centre frequency and its level under the selected preset. */
data class EqualizerBand(val frequencyMilliHz: Int, val levelMilliBel: Short)

/** The Equalizer screen: either its presets and bands, or the reason there are none. */
sealed interface EqualizerScreenState {

    /** No equaliser state is stored, which happens when creating the platform equaliser failed. */
    data object Unavailable : EqualizerScreenState

    /** The preset names with [current] selected, and each band in band order. */
    data class Available(
        val presets: List<String>,
        val current: Int,
        val bands: List<EqualizerBand>,
    ) : EqualizerScreenState
}

/**
 * The Equalizer screen: the presets to choose from and the level of each band.
 *
 * [open] reads the stored state and shows it; it never saves or applies, unlike the old dialog
 * that re-applied on every open. [choose] shows the picked preset at once, then stores and
 * applies it. The screen stays open after a choice so the bands show the result.
 *
 * The published state holds only immutable values copied from the layer, so later changes to a
 * state the layer handed out cannot reach the screen.
 *
 * Main thread only: `applyState` drives the platform equaliser on the caller's thread, as the
 * dialog did.
 *
 * @param mLayer the equaliser the platform exposes to the app.
 * @param mScreens the stack that shows this screen, and keeps it open after a choice.
 */
@MainThread
class EqualizerModel(
    private val mLayer: EqualizerLayer,
    private val mScreens: ScreenStack,
) {

    private val mState = MutableStateFlow<EqualizerScreenState>(EqualizerScreenState.Unavailable)

    /** The Equalizer screen as the screen shows it. */
    val state: StateFlow<EqualizerScreenState> = mState.asStateFlow()

    /** Shows the stored state and puts the screen on the stack. */
    @MainThread
    fun open() {
        mState.value = if (mLayer.isInit()) {
            available(mLayer.loadState())
        } else {
            EqualizerScreenState.Unavailable
        }
        mScreens.push(Destination.Equalizer)
    }

    /** Shows the preset at [index], stores it and asks the platform to apply it. */
    @MainThread
    fun choose(index: Int) {
        val shown = mState.value
        if (shown !is EqualizerScreenState.Available) {
            AppLogger.w("$TAG choosing preset $index while the equalizer is not available")
            return
        }
        if (index == shown.current || index !in shown.presets.indices) {
            return
        }
        mState.value = shown.copy(current = index)
        val state = mLayer.loadState()
        state.currentPreset = index.toShort()
        mLayer.saveState(state)
        mLayer.applyState(state) { applied -> mState.value = available(applied) }
    }

    private fun available(state: EqualizerState): EqualizerScreenState.Available =
        EqualizerScreenState.Available(
            presets = state.presets.toList(),
            current = state.currentPreset.toInt(),
            bands = state.centerFrequencies.zip(state.bandLevels.toList()) { frequency, level ->
                EqualizerBand(frequency, level)
            },
        )

    private companion object {
        const val TAG = "EqualizerModel"
    }
}
