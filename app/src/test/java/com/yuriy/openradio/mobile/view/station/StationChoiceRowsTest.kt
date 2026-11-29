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

import com.yuriy.openradio.mobile.view.settings.ChoiceRow
import com.yuriy.openradio.shared.presenter.station.StationChoiceField
import com.yuriy.openradio.shared.presenter.station.StationFormState
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The rows a station form's COUNTRY or GENRE choice screen offers, and what its indices mean.
 */
class StationChoiceRowsTest {

    /** None leads the list and is the only selected row while the field is empty. */
    @Test
    fun noneComesFirstAndIsSelectedWhileTheFieldIsEmpty() {
        assertEquals(
            listOf(
                ChoiceRow(StationTags.NONE_KEY, "None", detail = null, selected = true),
                ChoiceRow("Jazz", "Jazz", detail = null, selected = false),
                ChoiceRow("Pop", "Pop", detail = null, selected = false),
            ),
            stationChoiceRows(GENRES, "", "None"),
        )
    }

    /** The row holding the field's own value is the selected one. */
    @Test
    fun theFieldsValueIsSelected() {
        assertEquals(
            listOf(false, false, true),
            stationChoiceRows(GENRES, "Pop", "None").map { it.selected },
        )
    }

    /** A stored value the options no longer hold selects nothing, not None. */
    @Test
    fun aStoredValueTheListDoesNotHoldSelectsNoRow() {
        assertEquals(
            listOf(false, false, false),
            stationChoiceRows(GENRES, "Retro", "None").map { it.selected },
        )
    }

    /** Row 0 stands for None and row i > 0 for the option at i - 1. */
    @Test
    fun theFirstRowStandsForNoneAndTheOthersForTheirOption() {
        assertEquals("", stationChoiceValue(GENRES, 0))
        assertEquals("Jazz", stationChoiceValue(GENRES, 1))
        assertEquals("Pop", stationChoiceValue(GENRES, 2))
    }

    /** Each choice screen shows the value of its own field. */
    @Test
    fun aChoiceScreenShowsTheValueOfItsOwnField() {
        val state = StationFormState(country = "Poland", genre = "Jazz")

        assertEquals("Poland", state.choiceValue(StationChoiceField.COUNTRY))
        assertEquals("Jazz", state.choiceValue(StationChoiceField.GENRE))
    }

    private companion object {

        private val GENRES = listOf("Jazz", "Pop")
    }
}
