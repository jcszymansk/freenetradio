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
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import com.yuriy.openradio.shared.presenter.timer.TimerPicker
import java.util.Calendar

/**
 * Shows the platform picker [picker] names, opened at [time], and reports what it sets or a cancel
 * to [actions]. When the composition goes (a rotation, a dark/light switch, leaving the screen, or
 * another picker) the cancel listener is removed before the dialog is dismissed, so the dismissal
 * is not reported and the window does not outlive the activity; the state holder still names the
 * picker, so a recreated activity shows it again.
 */
@Composable
internal fun TimerPickers(picker: TimerPicker, time: Long, actions: TimerPickerActions) {
    val context = LocalContext.current
    DisposableEffect(picker) {
        val dialog: Dialog? = when (picker) {
            TimerPicker.NONE -> null

            TimerPicker.DATE -> {
                val calendar = calendarAt(time)
                DatePickerDialog(
                    context,
                    { _, year, month, day -> actions.onDateSet(year, month, day) },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH),
                ).apply {
                    // The old picker fragment allowed a second of slack before now.
                    datePicker.minDate = System.currentTimeMillis() - MIN_DATE_SLACK_MS
                }
            }

            TimerPicker.TIME -> {
                val calendar = calendarAt(time)
                TimePickerDialog(
                    context,
                    { _, hourOfDay, minute -> actions.onTimeSet(hourOfDay, minute) },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    DateFormat.is24HourFormat(context),
                )
            }
        }
        if (dialog == null) {
            onDispose {}
        } else {
            dialog.setOnCancelListener { actions.onPickerClosed() }
            dialog.show()
            onDispose {
                dialog.setOnCancelListener(null)
                dialog.dismiss()
            }
        }
    }
}

/** A calendar in the default zone set to [time], as the pickers read their opening fields from. */
private fun calendarAt(time: Long): Calendar = Calendar.getInstance().apply { timeInMillis = time }

/** How long before now a date can still be picked, kept from the old picker fragment. */
private const val MIN_DATE_SLACK_MS = 1000L
