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

import com.yuriy.openradio.shared.presenter.station.StationChoiceField
import com.yuriy.openradio.shared.presenter.station.StationTextField

/**
 * What the station form's and its choice screens' controls ask for; `StationPlatform` answers
 * them (a later task) and the screenshot tests answer with nothing.
 */
internal interface StationFormActions {

    /** The ✕ was pressed: leave the form without saving. */
    fun onCloseStationForm()

    /** Save was pressed: validate and save the form's values. */
    fun onSaveStation()

    /** The text field [field] now holds [text]. */
    fun onEditStationText(field: StationTextField, text: String)

    /** The favourites switch was moved to [on]. */
    fun onAddToFavorites(on: Boolean)

    /** The IMAGE picker was pressed: pick a picture for the station. */
    fun onPickImage()

    /** The [field] picker was pressed: open its choice screen. */
    fun onOpenStationChoice(field: StationChoiceField)

    /** [value] is the chosen option, or the empty string for None. */
    fun onChooseStationValue(field: StationChoiceField, value: String)

    /** The choice screen's back arrow was pressed: return to the form. */
    fun onStationChoiceBack()
}

/**
 * What the form's state asks the platform to do once, which only an Activity can do: the storage
 * permission request and the image picker, called when `StationFormState.imageRequest` is set.
 */
interface StationEffects {

    fun onRequestImagePermission()

    fun onOpenImagePicker()
}
