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

package com.yuriy.openradio.mobile.view.station

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.yuriy.openradio.mobile.R
import com.yuriy.openradio.mobile.view.settings.ChoiceRow
import com.yuriy.openradio.mobile.view.settings.ChoiceScreen
import com.yuriy.openradio.shared.presenter.station.StationChoiceField
import com.yuriy.openradio.shared.presenter.station.StationFormState

/**
 * The rows a station form's choice screen offers: None first, then one row per option in list
 * order. A non-empty value the list does not hold selects no row.
 */
internal fun stationChoiceRows(options: List<String>, value: String, noneLabel: String): List<ChoiceRow> =
    listOf(ChoiceRow(StationTags.NONE_KEY, noneLabel, detail = null, selected = value.isEmpty())) +
        options.map { option ->
            ChoiceRow(option, option, detail = null, selected = option == value)
        }

/**
 * The value a row at [index] stands for: the first row is None, so it is the empty string.
 */
internal fun stationChoiceValue(options: List<String>, index: Int): String =
    if (index == 0) "" else options[index - 1]

/**
 * A station form's COUNTRY or GENRE choice screen, built on the settings choice screen so both
 * share its rows, hairlines and back arrow.
 */
@Composable
internal fun StationChoiceScreen(
    field: StationChoiceField,
    options: List<String>,
    value: String,
    actions: StationFormActions,
) {
    ChoiceScreen(
        title = stringResource(field.titleRes()),
        rows = stationChoiceRows(options, value, stringResource(R.string.station_form_none)),
        onChoose = { index -> actions.onChooseStationValue(field, stationChoiceValue(options, index)) },
        onBack = actions::onStationChoiceBack,
        screenTag = StationTags.CHOICE_SCREEN,
    )
}

/** The choice screen's title is the name of the field it edits. */
private fun StationChoiceField.titleRes(): Int = when (this) {
    StationChoiceField.COUNTRY -> R.string.station_form_country
    StationChoiceField.GENRE -> R.string.station_form_genre
}

/**
 * The value of the field in the form, "" for None.
 */
internal fun StationFormState.choiceValue(field: StationChoiceField): String = when (field) {
    StationChoiceField.COUNTRY -> country
    StationChoiceField.GENRE -> genre
}
