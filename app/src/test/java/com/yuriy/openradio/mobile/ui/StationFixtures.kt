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

import com.yuriy.openradio.mobile.view.station.StationFormActions
import com.yuriy.openradio.shared.presenter.station.FormProblem
import com.yuriy.openradio.shared.presenter.station.Removal
import com.yuriy.openradio.shared.presenter.station.StationChoiceField
import com.yuriy.openradio.shared.presenter.station.StationFormState
import com.yuriy.openradio.shared.presenter.station.StationTextField

/**
 * Fixed station form states for the screenshot tests. The `example.org` addresses are never
 * fetched; the screens only draw them.
 */
internal object StationFixtures {

    val countries: List<String> = listOf("Austria", "Belgium", "Germany", "Netherlands", "Poland")

    val filled: StationFormState = StationFormState(
        isEdit = true,
        name = "Radio Kampus",
        streamUrl = "https://stream.example.org/kampus.mp3",
        homePage = "https://example.org/kampus",
        image = "/storage/emulated/0/Pictures/kampus.png",
        country = "Poland",
        genre = "Jazz",
        addToFavorites = true,
    )

    val typed: StationFormState = filled.copy(isEdit = false, image = "", addToFavorites = false)

    val states: Map<String, StationFormState> = mapOf(
        "form_add" to StationFormState(),
        "form_edit" to filled,
        "form_required" to StationFormState(
            problems = setOf(FormProblem.BLANK_NAME, FormProblem.BLANK_STREAM_URL),
        ),
        "form_failure" to typed.copy(saveFailure = "Radio Station's stream is invalid"),
        "form_saving" to typed.copy(isSaving = true),
    )

    val removal: Removal = Removal("m1", "Radio Kampus")

    val noActions: StationFormActions = object : StationFormActions {
        override fun onCloseStationForm() = Unit
        override fun onSaveStation() = Unit
        override fun onEditStationText(field: StationTextField, text: String) = Unit
        override fun onAddToFavorites(on: Boolean) = Unit
        override fun onPickImage() = Unit
        override fun onOpenStationChoice(field: StationChoiceField) = Unit
        override fun onChooseStationValue(field: StationChoiceField, value: String) = Unit
        override fun onStationChoiceBack() = Unit
    }
}
