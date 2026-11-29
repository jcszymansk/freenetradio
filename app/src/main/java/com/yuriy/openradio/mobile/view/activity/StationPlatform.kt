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

package com.yuriy.openradio.mobile.view.activity

import androidx.appcompat.app.AppCompatActivity
import com.yuriy.openradio.mobile.view.station.StationFormActions
import com.yuriy.openradio.shared.presenter.station.StationChoiceField
import com.yuriy.openradio.shared.presenter.station.StationFormModel
import com.yuriy.openradio.shared.presenter.station.StationTextField

/**
 * What the station form needs from the Activity, built in `onCreate`, every action going straight
 * to [mForm].
 */
internal class StationPlatform(
    private val mActivity: AppCompatActivity,
    private val mForm: StationFormModel,
) : StationFormActions {

    override fun onCloseStationForm() = mForm.back()

    override fun onSaveStation() = mForm.save()

    override fun onEditStationText(field: StationTextField, text: String) = mForm.edit(field, text)

    override fun onAddToFavorites(on: Boolean) = mForm.setAddToFavorites(on)

    override fun onPickImage() = mForm.pickImage()

    override fun onOpenStationChoice(field: StationChoiceField) = mForm.openChoice(field)

    override fun onChooseStationValue(field: StationChoiceField, value: String) =
        mForm.choose(field, value)

    override fun onStationChoiceBack() = mForm.back()
}
