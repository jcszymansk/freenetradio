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

import android.content.ActivityNotFoundException
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.yuriy.openradio.mobile.view.station.StationEffects
import com.yuriy.openradio.mobile.view.station.StationFormActions
import com.yuriy.openradio.shared.permission.PermissionChecker
import com.yuriy.openradio.shared.presenter.station.StationChoiceField
import com.yuriy.openradio.shared.presenter.station.StationFormModel
import com.yuriy.openradio.shared.presenter.station.StationTextField
import com.yuriy.openradio.shared.utils.AppLogger
import com.yuriy.openradio.shared.utils.AppUtils
import com.yuriy.openradio.shared.utils.ImageFilePath

/**
 * What the station form needs from the Activity, built in `onCreate`, every action going straight
 * to [mForm] except the storage permission and the image picker, which go through activity result
 * launchers; a result that arrives after a recreation reaches the launchers of the new activity.
 */
internal class StationPlatform(
    private val mActivity: AppCompatActivity,
    private val mForm: StationFormModel,
) : StationFormActions, StationEffects {

    private val mImagePermissionLauncher: ActivityResultLauncher<String> =
        mActivity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            AppLogger.d("$TAG image permission granted: $granted")
            mForm.onImagePermission()
        }

    private val mImagePickerLauncher: ActivityResultLauncher<String> =
        mActivity.registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            AppLogger.d("$TAG image picked: $uri")
            if (uri != null) {
                mForm.imagePicked(ImageFilePath.getPath(mActivity, uri))
            }
        }

    override fun onCloseStationForm() = mForm.back()

    override fun onSaveStation() = mForm.save()

    override fun onEditStationText(field: StationTextField, text: String) = mForm.edit(field, text)

    override fun onAddToFavorites(on: Boolean) = mForm.setAddToFavorites(on)

    override fun onPickImage() = mForm.pickImage()

    override fun onOpenStationChoice(field: StationChoiceField) = mForm.openChoice(field)

    override fun onChooseStationValue(field: StationChoiceField, value: String) =
        mForm.choose(field, value)

    override fun onStationChoiceBack() = mForm.back()

    override fun onRequestImagePermission() {
        mForm.imageRequestStarted()
        mImagePermissionLauncher.launch(PermissionChecker.sStoragePermission)
    }

    override fun onOpenImagePicker() {
        mForm.imageRequestStarted()
        try {
            mImagePickerLauncher.launch(IMAGE_TYPE)
        } catch (exception: ActivityNotFoundException) {
            AppLogger.e("$TAG no activity for the image picker", exception)
            mForm.imagePicked(AppUtils.EMPTY_STRING)
        }
    }

    private companion object {

        const val TAG = "StationPlatform"
        const val IMAGE_TYPE = "image/*"
    }
}
