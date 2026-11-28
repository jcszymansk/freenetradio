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

package com.yuriy.openradio.mobile.view.settings

import android.content.Context
import android.text.format.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The sleep timer's DATE and TIME texts. The time follows the system 12/24-hour setting and the
 * locale, as `console-design/DESIGN.md` asks, so it is never a fixed pattern. The date is a short
 * weekday, day and month in the locale's order and punctuation, for example `Thu, 12 Nov` in
 * British English. Both use the default time zone, as the sleep timer's calendar does. The
 * settings are read on every call, so a change shows the next time the screen draws.
 */
internal class TimerTexts(private val mContext: Context) {

    /**
     * Formats [timestamp] with the system's 12/24-hour setting and the locale, for example
     * `15:00` with the 24-hour clock or `3:00 PM` with the 12-hour clock.
     */
    fun time(timestamp: Long): String = DateFormat.getTimeFormat(mContext).format(Date(timestamp))

    /**
     * Formats [timestamp] as the day and month without the year, in the default locale's order
     * and punctuation.
     */
    fun date(timestamp: Long): String {
        val locale = Locale.getDefault()
        val pattern = DateFormat.getBestDateTimePattern(locale, DATE_SKELETON)
        return SimpleDateFormat(pattern, locale).format(Date(timestamp))
    }

    private companion object {
        const val DATE_SKELETON = "EEEdMMM"
    }
}
