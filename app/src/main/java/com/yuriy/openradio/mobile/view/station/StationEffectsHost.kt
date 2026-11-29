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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.yuriy.openradio.shared.presenter.station.ImageRequest
import com.yuriy.openradio.shared.presenter.station.StationFormModel

/**
 * Hands [effects] the image request the form's state raises, whichever screen shows, as
 * `SettingsEffectsHost` does for the Bluetooth request. The platform clears the request as it
 * starts it, so a recomposition or a rotation does not start it twice.
 */
@Composable
internal fun StationEffectsHost(form: StationFormModel, effects: StationEffects) {
    val state by form.state.collectAsState()
    LaunchedEffect(state.imageRequest) {
        when (state.imageRequest) {
            ImageRequest.PERMISSION -> effects.onRequestImagePermission()
            ImageRequest.PICKER -> effects.onOpenImagePicker()
            ImageRequest.NONE -> Unit
        }
    }
}
