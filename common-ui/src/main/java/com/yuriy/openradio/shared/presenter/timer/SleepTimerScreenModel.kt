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

import androidx.annotation.MainThread
import com.yuriy.openradio.shared.model.timer.SleepTimerModel
import com.yuriy.openradio.shared.presenter.screen.Destination
import com.yuriy.openradio.shared.presenter.screen.ScreenStack
import com.yuriy.openradio.shared.presenter.settings.Notice
import com.yuriy.openradio.shared.presenter.settings.SettingsNotices
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The platform picker shown over the sleep timer screen. */
enum class TimerPicker { NONE, DATE, TIME }

/**
 * The sleep timer screen as it shows it: whether the switch is on, the time being edited in epoch
 * milliseconds, and the picker shown over the screen.
 */
data class SleepTimerState(val enabled: Boolean, val time: Long, val picker: TimerPicker)

/**
 * The sleep timer screen of Settings.
 *
 * The switch is stored as soon as it is turned, and turning it off also cancels a running timer.
 * The date and time are edited in [SleepTimerModel]'s calendar and armed only when the screen
 * leaves the [ScreenStack]: back, the bar's arrow, or the clear that closing the app does. An
 * activity recreation pops nothing, so rotating arms nothing.
 *
 * A refused time is reported once, as [Notice.FAILURE]. The open picker is part of the state, so
 * a recreated activity shows it again.
 *
 * Main thread only.
 */
@MainThread
class SleepTimerScreenModel(
    private val mTimer: SleepTimerModel,
    private val mScreens: ScreenStack,
    private val mNotices: SettingsNotices,
) : ScreenStack.LeaveListener {

    private val mState = MutableStateFlow(SleepTimerState(false, 0L, TimerPicker.NONE))

    /** The sleep timer screen as the screen shows it. */
    val state: StateFlow<SleepTimerState> = mState.asStateFlow()

    init {
        mScreens.addLeaveListener(this)
    }

    /**
     * Shows the screen with the switch as stored, and starts the date and time edit from the timer
     * model's calendar: the stored time when the timer is on, now when it is off.
     */
    @MainThread
    fun open() {
        val enabled = mTimer.isEnabled()
        mTimer.updateTime(enabled)
        mState.value = SleepTimerState(enabled, mTimer.getTimestamp(), TimerPicker.NONE)
        mScreens.push(Destination.SleepTimer)
    }

    /** Turns the timer [on] or off, storing the switch at once and leaving the time as edited. */
    @MainThread
    fun setEnabled(on: Boolean) {
        mTimer.setEnabled(on)
        mState.value = mState.value.copy(enabled = on)
    }

    /** Shows the date picker over the screen. */
    @MainThread
    fun openDatePicker() {
        mState.value = mState.value.copy(picker = TimerPicker.DATE)
    }

    /** Shows the time picker over the screen. */
    @MainThread
    fun openTimePicker() {
        mState.value = mState.value.copy(picker = TimerPicker.TIME)
    }

    /** Closes the picker without changing the time. */
    @MainThread
    fun pickerClosed() {
        mState.value = mState.value.copy(picker = TimerPicker.NONE)
    }

    /**
     * Sets the day the timer stops at. [month] counts from 0, as [java.util.Calendar] does.
     */
    @MainThread
    fun setDate(year: Int, month: Int, day: Int) {
        mTimer.setDate(year, month, day)
        mState.value = mState.value.copy(time = mTimer.getTimestamp(), picker = TimerPicker.NONE)
    }

    /** Sets the time the timer stops at, with [hourOfDay] on the 24-hour clock. */
    @MainThread
    fun setTime(hourOfDay: Int, minute: Int) {
        mTimer.setTime(hourOfDay, minute)
        mState.value = mState.value.copy(time = mTimer.getTimestamp(), picker = TimerPicker.NONE)
    }

    /**
     * Arms or disarms the timer with the shown switch and time when the sleep timer screen leaves.
     * A refused time is reported as a failure.
     */
    override fun onLeave(destination: Destination) {
        if (destination != Destination.SleepTimer) {
            return
        }
        // The timer stores itself off when it fires, and only then closes the app, which pops
        // this screen: a switch still showing on is out of date, and arming its just-passed time
        // would be refused as a failure nobody caused.
        val enabled = mState.value.enabled && mTimer.isEnabled()
        mState.value = mState.value.copy(enabled = enabled, picker = TimerPicker.NONE)
        if (!mTimer.updateTimer(mTimer.getTimestamp(), enabled)) {
            mNotices.show(Notice.FAILURE)
        }
    }
}
