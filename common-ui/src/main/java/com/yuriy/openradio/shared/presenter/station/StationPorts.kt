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

package com.yuriy.openradio.shared.presenter.station

import com.yuriy.openradio.shared.model.media.RadioStation

/**
 * The user's own stations, as the form reads them before an edit.
 */
interface LocalStations {

    /**
     * The station [mediaId] names, or [RadioStation.INVALID_INSTANCE] when there is none.
     */
    fun station(mediaId: String): RadioStation

    /** Whether [station] is one of the user's favorites. */
    fun isFavorite(station: RadioStation): Boolean
}

/**
 * Shows a text the way the app shows its other short messages.
 */
fun interface StationNotices {
    fun show(text: String)
}

/**
 * Answers whether reading the user's pictures still needs to be asked for.
 */
fun interface ImagePermission {

    /**
     * True while `READ_MEDIA_IMAGES` (Android 13+) or `READ_EXTERNAL_STORAGE` is not granted.
     */
    fun isRequired(): Boolean
}
