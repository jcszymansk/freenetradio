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
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSettings
import java.util.Locale
import java.util.TimeZone

/**
 * Checks the sleep timer's DATE and TIME texts under a fixed locale and time zone, with the
 * 24-hour setting on and off. Recent ICU data puts U+202F before AM/PM, so texts are compared
 * after normalising.
 */
@RunWith(RobolectricTestRunner::class)
class TimerTextsTest {

    private val mLocale = Locale.getDefault()
    private val mZone = TimeZone.getDefault()
    private lateinit var mContext: Context

    @Before
    fun setUp() {
        mContext = RuntimeEnvironment.getApplication()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
    }

    @After
    fun tearDown() {
        TimeZone.setDefault(mZone)
        Locale.setDefault(mLocale)
    }

    @Test
    @Config(qualifiers = "en-rUS")
    fun withTheTwentyFourHourClockTheTimeReadsAsADayClock() {
        Locale.setDefault(Locale.US)
        ShadowSettings.set24HourTimeFormat(true)

        assertEquals("15:00", TimerTexts(mContext).time(THU_12_NOV_15_00))
    }

    @Test
    @Config(qualifiers = "en-rUS")
    fun withTheTwelveHourClockTheTimeHasAnAfternoonMarkAndNoLeadingZero() {
        Locale.setDefault(Locale.US)
        ShadowSettings.set24HourTimeFormat(false)
        val texts = TimerTexts(mContext)

        assertEquals("3:00 PM", normalised(texts.time(THU_12_NOV_15_00)))
        assertEquals("7:30 AM", normalised(texts.time(FRI_13_NOV_07_30)))
    }

    @Test
    @Config(qualifiers = "en-rGB")
    fun inBritishEnglishTheDateReadsAsInTheReference() {
        Locale.setDefault(Locale.UK)

        assertEquals("Thu, 12 Nov", normalised(TimerTexts(mContext).date(THU_12_NOV_15_00)))
    }

    @Test
    @Config(qualifiers = "en-rUS")
    fun inAmericanEnglishTheDateFollowsTheLocalesOrder() {
        Locale.setDefault(Locale.US)

        assertEquals("Thu, Nov 12", normalised(TimerTexts(mContext).date(THU_12_NOV_15_00)))
    }

    @Test
    @Config(qualifiers = "en-rGB")
    fun theTextsFollowTheDefaultTimeZone() {
        Locale.setDefault(Locale.UK)
        ShadowSettings.set24HourTimeFormat(true)
        TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Auckland"))
        val texts = TimerTexts(mContext)

        assertEquals("04:00", texts.time(THU_12_NOV_15_00))
        assertEquals("Fri, 13 Nov", normalised(texts.date(THU_12_NOV_15_00)))
    }

    private fun normalised(text: String): String = text
        .replace('\u202F', ' ')
        .replace('\u00A0', ' ')

    private companion object {
        /** 2026-11-12T15:00:00Z, a Thursday. */
        const val THU_12_NOV_15_00 = 1_794_495_600_000L

        /** 2026-11-13T07:30:00Z, a Friday. */
        const val FRI_13_NOV_07_30 = 1_794_555_000_000L
    }
}
