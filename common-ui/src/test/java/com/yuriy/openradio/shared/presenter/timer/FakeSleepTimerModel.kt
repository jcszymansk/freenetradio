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

package com.yuriy.openradio.shared.presenter.timer

import com.yuriy.openradio.shared.model.timer.SleepTimerListener
import com.yuriy.openradio.shared.model.timer.SleepTimerModel
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

/** 2026-11-12T15:00:00Z: "now", where the fake's calendar starts. */
internal const val NOW = 1_794_495_600_000L

/** 2026-11-13T07:30:00Z: the stored sleep time, adopted when the timer is enabled. */
internal const val STORED = 1_794_555_000_000L

/** 2026-11-14T15:00:00Z: [NOW] with its date set to 14 November. */
internal const val NOV_14_15_00 = 1_794_668_400_000L

/** 2026-11-12T07:30:00Z: [NOW] with its time set to 07:30. */
internal const val NOV_12_07_30 = 1_794_468_600_000L

/** 2026-11-12T16:00:00Z: [NOW] with its time set to 16:00. */
internal const val NOV_12_16_00 = 1_794_499_200_000L

/**
 * A [SleepTimerModel] that records every call that changes it and keeps its time in a UTC
 * calendar, so a test can read back the time a client edited.
 */
internal class FakeSleepTimerModel : SleepTimerModel {

    /** The calls that changed this fake, in order, as text. */
    val calls = mutableListOf<String>()

    /** The stored flag, as [setEnabled] and [fire] leave it. */
    @JvmField
    var enabled = false

    /** Whether [updateTimer] accepts a time to arm; disarming is always accepted. */
    var accepts = true

    private val mCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = NOW
    }

    override fun init() {
        calls += "init"
    }

    override fun isEnabled(): Boolean = enabled

    override fun setEnabled(value: Boolean) {
        enabled = value
        calls += "setEnabled($value)"
    }

    override fun updateTime(enabled: Boolean) {
        mCalendar.timeInMillis = if (enabled) STORED else NOW
        calls += "updateTime($enabled)"
    }

    override fun updateTimer(time: Long, enabled: Boolean): Boolean {
        calls += "updateTimer($time, $enabled)"
        return !enabled || accepts
    }

    override fun setDate(year: Int, month: Int, day: Int) {
        mCalendar.set(Calendar.YEAR, year)
        mCalendar.set(Calendar.MONTH, month)
        mCalendar.set(Calendar.DAY_OF_MONTH, day)
        calls += "setDate($year, $month, $day)"
    }

    override fun setTime(hourOfDay: Int, minute: Int) {
        mCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
        mCalendar.set(Calendar.MINUTE, minute)
        mCalendar.set(Calendar.SECOND, 0)
        mCalendar.set(Calendar.MILLISECOND, 0)
        calls += "setTime($hourOfDay, $minute)"
    }

    override fun getTime(): Date = mCalendar.time

    override fun getTimestamp(): Long = mCalendar.timeInMillis

    override fun addSleepTimerListener(listener: SleepTimerListener) {
        calls += "addSleepTimerListener"
    }

    override fun removeSleepTimerListener(listener: SleepTimerListener) {
        calls += "removeSleepTimerListener"
    }

    /** Turns the stored flag off, as the real model does when the timer completes. */
    fun fire() {
        enabled = false
    }
}
