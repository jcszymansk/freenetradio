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

package com.yuriy.openradio.mobile.view.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.jcszymansk.console.design.Console
import com.github.jcszymansk.console.design.KeyValueRow
import com.github.jcszymansk.console.design.KeyValueTable
import com.github.jcszymansk.console.design.SectionHeader
import com.yuriy.openradio.mobile.R
import com.yuriy.openradio.shared.presenter.eq.EqualizerBand
import com.yuriy.openradio.shared.presenter.eq.EqualizerScreenState
import com.yuriy.openradio.shared.presenter.eq.bandFrequencyText
import com.yuriy.openradio.shared.presenter.eq.bandLevelText
import com.yuriy.openradio.shared.R as SharedR

private val CONTENT_PADDING = 16.dp

internal fun presetRows(state: EqualizerScreenState.Available): List<ChoiceRow> =
    state.presets.mapIndexed { index, name ->
        ChoiceRow(
            SettingsTags.presetKey(index),
            name,
            detail = null,
            selected = index == state.current,
        )
    }

/**
 * The Equalizer screen (REQ-011): the presets as a choice list with the selected one in accent,
 * then each band's level in a mono, display-only table. A tap chooses a preset and the screen
 * stays, so the table shows the result. Without an equaliser state it says only that the
 * equaliser is not available.
 */
@Composable
internal fun EqualizerScreen(state: EqualizerScreenState, actions: SettingsActions) {
    val title = stringResource(R.string.eq_label)
    when (state) {
        EqualizerScreenState.Unavailable -> SettingsFrame(SettingsTags.EQUALIZER_SCREEN) {
            SubScreenBar(title, actions::onBack)
            Text(
                stringResource(SharedR.string.eq_not_available),
                style = Console.type.body,
                color = Console.colors.textSecondary,
                modifier = Modifier
                    .padding(horizontal = CONTENT_PADDING)
                    .testTag(SettingsTags.EQUALIZER_NOT_AVAILABLE),
            )
        }

        is EqualizerScreenState.Available -> ChoiceScreen(
            title = title,
            rows = presetRows(state),
            onChoose = actions::onChoosePreset,
            onBack = actions::onBack,
            footer = { BandsTable(state.bands) },
            screenTag = SettingsTags.EQUALIZER_SCREEN,
        )
    }
}

@Composable
private fun BandsTable(bands: List<EqualizerBand>) {
    Column {
        SectionHeader(stringResource(R.string.eq_bands))
        KeyValueTable(
            bands.map { band ->
                KeyValueRow(bandFrequencyText(band.frequencyMilliHz), bandLevelText(band.levelMilliBel))
            },
            Modifier.padding(horizontal = CONTENT_PADDING).testTag(SettingsTags.EQUALIZER_BANDS),
        )
    }
}
