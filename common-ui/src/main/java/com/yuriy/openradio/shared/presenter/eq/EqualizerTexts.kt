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

package com.yuriy.openradio.shared.presenter.eq

import kotlin.math.abs

private const val MILLI_HZ_PER_HZ = 1000
private const val MILLI_BEL_PER_TENTH_DB = 10
private const val TENTHS_PER_DB = 10

/**
 * The key the BANDS table shows for a band: its centre frequency in whole hertz, as the old
 * equalizer dialog showed it.
 *
 * The input is milli-hertz, the unit the platform's equalizer reports. Whole hertz are cut down
 * rather than rounded, so a band never claims a frequency it does not have.
 */
fun bandFrequencyText(frequencyMilliHz: Int): String =
    "${frequencyMilliHz / MILLI_HZ_PER_HZ} Hz"

/**
 * The value the BANDS table shows for a band: its level in dB with one decimal.
 *
 * Levels are milli-bel, so a tenth of a dB is [MILLI_BEL_PER_TENTH_DB] mB. The magnitude is
 * widened to [Int] first, so [Short.MIN_VALUE] cannot overflow, and halves are rounded away from
 * zero as REQ-011 asks. A level that rounds to zero is shown as `0.0 dB` without a sign; every
 * other level carries `+` or `-`.
 *
 * The decimal separator is always `.`, never the locale's, because the text is data in a mono
 * table rather than prose.
 */
fun bandLevelText(levelMilliBel: Short): String {
    val magnitudeMilliBel = abs(levelMilliBel.toInt())
    val tenths = (magnitudeMilliBel + MILLI_BEL_PER_TENTH_DB / 2) / MILLI_BEL_PER_TENTH_DB
    if (tenths == 0) {
        return "0.0 dB"
    }
    val sign = if (levelMilliBel > 0) "+" else "-"
    return "$sign${tenths / TENTHS_PER_DB}.${tenths % TENTHS_PER_DB} dB"
}
