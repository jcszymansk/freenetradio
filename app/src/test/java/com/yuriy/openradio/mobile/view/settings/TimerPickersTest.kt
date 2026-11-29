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

import android.app.DatePickerDialog
import android.app.Dialog
import android.app.TimePickerDialog
import android.content.DialogInterface
import android.os.Looper
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import com.yuriy.openradio.shared.presenter.timer.TimerPicker
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowDialog
import org.robolectric.shadows.ShadowSettings
import java.util.Calendar
import java.util.TimeZone

/**
 * Checks the sleep timer's platform pickers: where each one opens, what setting or cancelling
 * reports, and that taking the composition away dismisses the dialog without reporting a cancel,
 * so a recreated activity can show the same picker again without leaking the old window.
 */
@RunWith(RobolectricTestRunner::class)
class TimerPickersTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val mZone = TimeZone.getDefault()
    private val mActions = RecordingTimerPickerActions()
    private val mPicker = mutableStateOf(TimerPicker.NONE)
    private val mShown = mutableStateOf(true)
    private lateinit var mShownTime: Calendar

    @Before
    fun setUp() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        mShownTime = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            add(Calendar.DAY_OF_MONTH, 3)
            set(Calendar.HOUR_OF_DAY, 7)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    @After
    fun tearDown() {
        TimeZone.setDefault(mZone)
    }

    @Test
    fun withoutAPickerNothingIsShown() {
        show(TimerPicker.NONE)

        assertEquals(null, ShadowDialog.getLatestDialog())
    }

    @Test
    fun theDatePickerOpensAtTheShownDate() {
        show(TimerPicker.DATE)

        val dialog = latest<DatePickerDialog>()
        assertTrue("the date picker is showing", dialog.isShowing)
        assertEquals(mShownTime.get(Calendar.YEAR), dialog.datePicker.year)
        assertEquals(mShownTime.get(Calendar.MONTH), dialog.datePicker.month)
        assertEquals(mShownTime.get(Calendar.DAY_OF_MONTH), dialog.datePicker.dayOfMonth)
    }

    @Test
    fun theDatePickerCannotGoBeforeNow() {
        val before = System.currentTimeMillis()
        show(TimerPicker.DATE)
        val after = System.currentTimeMillis()

        val minDate = latest<DatePickerDialog>().datePicker.minDate
        assertTrue("$minDate is at least ${before - 1000}", minDate >= before - 1000)
        assertTrue("$minDate is no later than $after", minDate <= after)
    }

    @Test
    fun settingADateReportsIt() {
        show(TimerPicker.DATE)

        latest<DatePickerDialog>().getButton(DialogInterface.BUTTON_POSITIVE).performClick()
        idle()

        assertEquals(
            listOf(
                "date(${mShownTime.get(Calendar.YEAR)}, ${mShownTime.get(Calendar.MONTH)}, " +
                    "${mShownTime.get(Calendar.DAY_OF_MONTH)})",
            ),
            mActions.calls,
        )
    }

    @Test
    fun theTimePickerOpensAtTheShownTimeOnTheTwentyFourHourClockWhenTheSystemUsesIt() {
        ShadowSettings.set24HourTimeFormat(true)

        show(TimerPicker.TIME)

        val shadow = shadowOf(latest<TimePickerDialog>())
        assertEquals(7, shadow.hourOfDay)
        assertEquals(30, shadow.minute)
        assertTrue("the picker follows the system's 24-hour clock", shadow.is24HourView)
    }

    @Test
    fun theTimePickerUsesTheTwelveHourClockWhenTheSystemDoes() {
        ShadowSettings.set24HourTimeFormat(false)

        show(TimerPicker.TIME)

        assertFalse(shadowOf(latest<TimePickerDialog>()).is24HourView)
    }

    @Test
    fun settingATimeReportsIt() {
        show(TimerPicker.TIME)

        latest<TimePickerDialog>().getButton(DialogInterface.BUTTON_POSITIVE).performClick()
        idle()

        assertEquals(listOf("time(7, 30)"), mActions.calls)
    }

    @Test
    fun cancellingReportsThePickerClosed() {
        show(TimerPicker.TIME)

        latest<TimePickerDialog>().cancel()
        idle()

        assertEquals(listOf("closed"), mActions.calls)
    }

    @Test
    fun takingTheCompositionAwayDismissesThePickerWithoutReportingACancel() {
        show(TimerPicker.DATE)
        val dialog = latest<DatePickerDialog>()

        mShown.value = false
        idle()

        assertFalse("the dismissed dialog is not showing", dialog.isShowing)
        assertEquals(emptyList<String>(), mActions.calls)
    }

    @Test
    fun anotherPickerReplacesTheFirstWithoutReportingACancel() {
        show(TimerPicker.DATE)
        val dateDialog = latest<DatePickerDialog>()

        mPicker.value = TimerPicker.TIME
        idle()

        assertFalse("the replaced dialog is not showing", dateDialog.isShowing)
        assertTrue("the time picker is showing", latest<TimePickerDialog>().isShowing)
        assertEquals(emptyList<String>(), mActions.calls)
    }

    /** Composes [TimerPickers] for [picker] and waits until its dialog, if any, is up. */
    private fun show(picker: TimerPicker) {
        mPicker.value = picker
        composeRule.setContent {
            if (mShown.value) {
                TimerPickers(mPicker.value, mShownTime.timeInMillis, mActions)
            }
        }
        idle()
    }

    /** Lets Compose recompose and the platform finish showing or dismissing the dialog. */
    private fun idle() {
        composeRule.waitForIdle()
        shadowOf(Looper.getMainLooper()).idle()
    }

    /** The dialog shown last, which a test expects to be of type [T]. */
    private inline fun <reified T : Dialog> latest(): T {
        val dialog = ShadowDialog.getLatestDialog()
        assertNotNull("a dialog is shown", dialog)
        assertTrue("the dialog is ${T::class.java.simpleName}", dialog is T)
        return dialog as T
    }

    /** Records the picker calls in the order the tests read them. */
    private class RecordingTimerPickerActions : TimerPickerActions {

        val calls = mutableListOf<String>()

        override fun onDateSet(year: Int, month: Int, day: Int) {
            calls.add("date($year, $month, $day)")
        }

        override fun onTimeSet(hourOfDay: Int, minute: Int) {
            calls.add("time($hourOfDay, $minute)")
        }

        override fun onPickerClosed() {
            calls.add("closed")
        }
    }
}
