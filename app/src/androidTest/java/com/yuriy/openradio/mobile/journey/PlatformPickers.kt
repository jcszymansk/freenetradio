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

package com.yuriy.openradio.mobile.journey

import android.view.View
import android.widget.DatePicker
import android.widget.TimePicker
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import org.hamcrest.Matcher

/**
 * The platform date and time pickers the sleep timer shows, driven with espresso-core alone: the
 * picker's value is set through its own API, then the dialog's positive or negative button is
 * clicked, as a user's tap would.
 */
internal object PlatformPickers {

    fun assertDatePickerShown() {
        onView(isAssignableFrom(DatePicker::class.java)).inRoot(isDialog()).check(matches(isDisplayed()))
    }

    fun assertTimePickerShown() {
        onView(isAssignableFrom(TimePicker::class.java)).inRoot(isDialog()).check(matches(isDisplayed()))
    }

    /** Sets the shown date picker to [year], [month] (from 0) and [day], and confirms it. */
    fun setDate(year: Int, month: Int, day: Int) {
        onView(isAssignableFrom(DatePicker::class.java)).inRoot(isDialog())
            .perform(onPicker<DatePicker>("set the date to $year-${month + 1}-$day") { it.updateDate(year, month, day) })
        confirm()
    }

    /** Sets the shown time picker to [hourOfDay]:[minute], and confirms it. */
    fun setTime(hourOfDay: Int, minute: Int) {
        onView(isAssignableFrom(TimePicker::class.java)).inRoot(isDialog())
            .perform(onPicker<TimePicker>("set the time to $hourOfDay:$minute") {
                it.hour = hourOfDay
                it.minute = minute
            })
        confirm()
    }

    /** Taps the shown picker's negative button. */
    fun cancel() {
        onView(withId(android.R.id.button2)).inRoot(isDialog()).perform(click())
    }

    private fun confirm() {
        onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click())
    }

    private inline fun <reified T : View> onPicker(description: String, crossinline change: (T) -> Unit): ViewAction =
        object : ViewAction {
            override fun getConstraints(): Matcher<View> = isAssignableFrom(T::class.java)

            override fun getDescription(): String = description

            override fun perform(uiController: UiController, view: View) {
                change(view as T)
                uiController.loopMainThreadUntilIdle()
            }
        }
}
