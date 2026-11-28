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

import com.yuriy.openradio.shared.model.eq.EqualizerLayer
import com.yuriy.openradio.shared.model.eq.EqualizerState

internal val PRESETS = listOf("Normal", "Classical", "Dance", "Flat", "Rock")

internal val FREQUENCIES = intArrayOf(60_000, 230_000, 910_000, 3_600_000, 14_000_000)

internal val STORED_LEVELS = shortArrayOf(300, 0, -150, 0, 600)

internal val LIVE_LEVELS = shortArrayOf(500, 300, -200, 400, 400)

internal fun equalizerState(current: Int, levels: ShortArray): EqualizerState =
    EqualizerState().apply {
        presets = PRESETS
        currentPreset = current.toShort()
        numOfBands = PRESETS.size.toShort()
        centerFrequencies = FREQUENCIES
        bandLevels = levels
        bandLevelRange = shortArrayOf(-1500, 1500)
    }

internal fun bands(levels: ShortArray): List<EqualizerBand> =
    FREQUENCIES.zip(levels.toList()) { frequency, level -> EqualizerBand(frequency, level) }

internal class FakeEqualizerLayer : EqualizerLayer {

    val calls: MutableList<String> = mutableListOf()

    val handedOut: MutableList<EqualizerState> = mutableListOf()

    var hasState = true

    var live = false

    var stored: EqualizerState = equalizerState(0, STORED_LEVELS)

    override fun init(audioSessionId: Int) {
        calls.add("init")
    }

    override fun deinit() {
        calls.add("deinit")
    }

    override fun isInit(): Boolean = hasState

    override fun saveState(state: EqualizerState) {
        calls.add("save(${state.currentPreset})")
        stored = copy(state)
    }

    override fun loadState(): EqualizerState {
        calls.add("load")
        val state = copy(stored)
        handedOut.add(state)
        return state
    }

    override fun applyState(state: EqualizerState, onSuccess: (state: EqualizerState) -> Unit) {
        calls.add("apply(${state.currentPreset})")
        if (!live) {
            return
        }
        val applied = equalizerState(state.currentPreset.toInt(), LIVE_LEVELS)
        stored = copy(applied)
        onSuccess(applied)
    }

    private fun copy(state: EqualizerState): EqualizerState = EqualizerState().apply {
        isEnabled = state.isEnabled
        numOfBands = state.numOfBands
        currentPreset = state.currentPreset
        bandLevelRange = state.bandLevelRange
        centerFrequencies = state.centerFrequencies
        bandLevels = state.bandLevels
        presets = state.presets
    }
}
