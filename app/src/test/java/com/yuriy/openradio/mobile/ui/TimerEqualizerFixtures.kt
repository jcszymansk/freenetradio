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

import com.yuriy.openradio.shared.presenter.eq.EqualizerBand
import com.yuriy.openradio.shared.presenter.eq.EqualizerScreenState

/**
 * Fixed states and texts for the sleep timer and equaliser screenshots; every value is one a
 * user can reach.
 */
internal object TimerEqualizerFixtures {

    /** The ten presets and five bands of a typical platform equaliser, with Jazz selected. */
    val equalizer: EqualizerScreenState.Available = EqualizerScreenState.Available(
        presets = listOf(
            "Normal",
            "Classical",
            "Dance",
            "Flat",
            "Folk",
            "Heavy Metal",
            "Hip Hop",
            "Jazz",
            "Pop",
            "Rock",
        ),
        current = 7,
        bands = listOf(
            EqualizerBand(60_000, 400),
            EqualizerBand(230_000, 200),
            EqualizerBand(910_000, -200),
            EqualizerBand(3_600_000, 0),
            EqualizerBand(14_000_000, 500),
        ),
    )

    /**
     * The sleep timer's date in British English, as the platform formats it: a short weekday, the
     * day, a comma and a short month.
     */
    const val DATE: String = "Thu, 12 Nov"

    /** 15:00 on the 24-hour clock. */
    const val TIME_24: String = "15:00"

    /** 15:00 on the 12-hour clock, with the narrow no-break space the platform puts before `PM`. */
    const val TIME_12: String = "3:00\u202FPM"
}
