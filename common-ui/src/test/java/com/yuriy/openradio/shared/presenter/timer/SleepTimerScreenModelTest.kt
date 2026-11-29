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

import com.yuriy.openradio.shared.presenter.screen.Destination
import com.yuriy.openradio.shared.presenter.screen.ScreenStack
import com.yuriy.openradio.shared.presenter.settings.Notice
import com.yuriy.openradio.shared.presenter.settings.RecordingNotices
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar

class SleepTimerScreenModelTest {

    private val mTimer = FakeSleepTimerModel()
    private val mScreens = ScreenStack()
    private val mNotices = RecordingNotices()
    private val mModel = SleepTimerScreenModel(mTimer, mScreens, mNotices)

    @Test
    fun openingWithTheTimerOffEditsFromNow() {
        mModel.open()

        assertEquals(listOf("updateTime(false)"), mTimer.calls)
        assertEquals(SleepTimerState(false, NOW, TimerPicker.NONE), mModel.state.value)
        assertEquals(Destination.SleepTimer, mScreens.top.value)
    }

    @Test
    fun openingWithTheTimerOnEditsTheStoredTime() {
        mTimer.enabled = true

        mModel.open()

        assertEquals(listOf("updateTime(true)"), mTimer.calls)
        assertEquals(SleepTimerState(true, STORED, TimerPicker.NONE), mModel.state.value)
    }

    @Test
    fun theSwitchIsStoredAtOnceAndTheTimeStays() {
        mModel.open()
        mModel.setEnabled(true)

        assertEquals(SleepTimerState(true, NOW, TimerPicker.NONE), mModel.state.value)

        mModel.setEnabled(false)

        assertEquals(
            listOf("updateTime(false)", "setEnabled(true)", "setEnabled(false)"),
            mTimer.calls,
        )
        assertEquals(SleepTimerState(false, NOW, TimerPicker.NONE), mModel.state.value)
    }

    @Test
    fun settingADateGoesToTheModelShowsTheNewTimeAndClosesThePicker() {
        mModel.open()
        mModel.setEnabled(true)
        mModel.openDatePicker()

        assertEquals(TimerPicker.DATE, mModel.state.value.picker)

        mModel.setDate(2026, Calendar.NOVEMBER, 14)

        assertEquals("setDate(2026, 10, 14)", mTimer.calls.last())
        assertEquals(SleepTimerState(true, NOV_14_15_00, TimerPicker.NONE), mModel.state.value)
    }

    @Test
    fun settingATimeGoesToTheModelShowsTheNewTimeAndClosesThePicker() {
        mModel.open()
        mModel.setEnabled(true)
        mModel.openTimePicker()

        assertEquals(TimerPicker.TIME, mModel.state.value.picker)

        mModel.setTime(7, 30)

        assertEquals("setTime(7, 30)", mTimer.calls.last())
        assertEquals(SleepTimerState(true, NOV_12_07_30, TimerPicker.NONE), mModel.state.value)
    }

    @Test
    fun cancellingAPickerOnlyClosesIt() {
        mModel.open()
        mModel.setEnabled(true)
        mModel.openTimePicker()
        mModel.pickerClosed()

        assertEquals(listOf("updateTime(false)", "setEnabled(true)"), mTimer.calls)
        assertEquals(SleepTimerState(true, NOW, TimerPicker.NONE), mModel.state.value)
    }

    @Test
    fun thePickerStaysInTheStateUntilItIsSetCancelledOrLeft() {
        mModel.open()
        mModel.setEnabled(true)
        mModel.openDatePicker()

        mModel.setEnabled(true)

        assertEquals(TimerPicker.DATE, mModel.state.value.picker)

        mScreens.pop()

        assertEquals(TimerPicker.NONE, mModel.state.value.picker)
    }

    @Test
    fun leavingArmsTheShownTimeWithTheShownSwitch() {
        mModel.open()
        mModel.setEnabled(true)
        mModel.setTime(16, 0)
        mScreens.pop()

        assertEquals("updateTimer($NOV_12_16_00, true)", mTimer.calls.last())
        assertEquals(emptyList<Notice>(), mNotices.shown)
        assertNull(mScreens.top.value)
    }

    @Test
    fun leavingWithTheSwitchOffDisarmsAndReportsNothing() {
        mTimer.enabled = true
        mModel.open()
        mModel.setEnabled(false)
        mScreens.pop()

        assertEquals("updateTimer($STORED, false)", mTimer.calls.last())
        assertEquals(emptyList<Notice>(), mNotices.shown)
    }

    @Test
    fun aRefusedTimeIsReportedOncePerLeave() {
        mModel.open()
        mModel.setEnabled(true)
        mTimer.accepts = false

        mScreens.pop()

        assertEquals("updateTimer($NOW, true)", mTimer.calls.last())
        assertEquals(listOf(Notice.FAILURE), mNotices.shown)
    }

    @Test
    fun otherScreensLeavingDoNothingToTheTimer() {
        mScreens.push(Destination.Settings)
        mScreens.push(Destination.About)
        mScreens.pop()
        mScreens.pop()

        assertEquals(emptyList<String>(), mTimer.calls)
        assertEquals(emptyList<Notice>(), mNotices.shown)
    }

    @Test
    fun aScreenAboveTheSleepTimerLeavingDoesNotArmIt() {
        mModel.open()
        mModel.setEnabled(true)
        mScreens.push(Destination.Equalizer)

        mScreens.pop()

        assertEquals(listOf("updateTime(false)", "setEnabled(true)"), mTimer.calls)
        assertEquals(Destination.SleepTimer, mScreens.top.value)
    }

    @Test
    fun theTimerFiringWithTheScreenOpenClosesItQuietlyAndLeavesTheTimerOff() {
        mTimer.enabled = true
        mModel.open()
        mTimer.accepts = false

        mTimer.fire()
        mScreens.clear()

        assertEquals("updateTimer($STORED, false)", mTimer.calls.last())
        assertEquals(emptyList<Notice>(), mNotices.shown)
        assertEquals(false, mTimer.enabled)
        assertEquals(false, mModel.state.value.enabled)
    }

    @Test
    fun theNotificationsCloseActionArmsTheShownTimeAsBackWould() {
        mTimer.enabled = true
        mModel.open()

        mScreens.clear()

        assertEquals("updateTimer($STORED, true)", mTimer.calls.last())
        assertEquals(emptyList<Notice>(), mNotices.shown)
    }

    @Test
    fun reopeningReadsTheModelAgain() {
        mModel.open()
        mModel.setEnabled(true)
        mModel.openTimePicker()
        mScreens.pop()
        mTimer.enabled = false

        mModel.open()

        assertEquals(SleepTimerState(false, NOW, TimerPicker.NONE), mModel.state.value)
    }
}
