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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.jcszymansk.console.design.FieldLabel
import com.github.jcszymansk.console.design.PickerField
import com.github.jcszymansk.console.design.SettingSwitchRow
import com.yuriy.openradio.mobile.R

private const val SCREEN_PADDING = 16

private const val FIELD_GAP = 8

/**
 * The Sleep timer screen (REQ-003): the switch and, only while the switch is on, the date and
 * time the app stops at, side by side under their labels as in `msgsched-edit`. The texts arrive
 * already formatted, so a screenshot shows fixed text whatever the clock and the locale.
 */
@Composable
internal fun SleepTimerScreen(enabled: Boolean, date: String, time: String, actions: SettingsActions) {
    val title = stringResource(R.string.sleep_timer_title)
    SettingsFrame(SettingsTags.SLEEP_TIMER_SCREEN) {
        SubScreenBar(title, actions::onBack)
        SettingSwitchRow(
            title,
            enabled,
            actions::onSleepTimer,
            Modifier.testTag(SettingsTags.SLEEP_TIMER_SWITCH),
        )
        if (enabled) {
            Row(
                Modifier.padding(SCREEN_PADDING.dp),
                horizontalArrangement = Arrangement.spacedBy(FIELD_GAP.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    FieldLabel(stringResource(R.string.sleep_timer_date))
                    PickerField(
                        date,
                        Icons.Outlined.CalendarToday,
                        actions::onOpenDatePicker,
                        Modifier
                            .fillMaxWidth()
                            .testTag(SettingsTags.SLEEP_TIMER_DATE),
                    )
                }
                Column(Modifier.weight(1f)) {
                    FieldLabel(stringResource(R.string.sleep_timer_time))
                    PickerField(
                        time,
                        Icons.Outlined.Schedule,
                        actions::onOpenTimePicker,
                        Modifier
                            .fillMaxWidth()
                            .testTag(SettingsTags.SLEEP_TIMER_TIME),
                    )
                }
            }
        }
    }
}
