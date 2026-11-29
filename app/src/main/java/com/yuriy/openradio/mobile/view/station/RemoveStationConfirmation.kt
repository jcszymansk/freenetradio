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

package com.yuriy.openradio.mobile.view.station

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.github.jcszymansk.console.design.Console
import com.github.jcszymansk.console.design.ConsoleShapes
import com.yuriy.openradio.mobile.R
import com.yuriy.openradio.shared.presenter.station.Removal

/**
 * The one destructive confirmation (REQ-005; DESIGN.md: dialogs only confirm a destructive
 * action): the station's name, its removal in danger red, and Cancel. Back and a tap outside are
 * Cancel.
 */
@Composable
internal fun RemoveStationConfirmation(removal: Removal, onRemove: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        confirmButton = {
            TextButton(onRemove, Modifier.testTag(StationTags.REMOVE_CONFIRM)) {
                Text(
                    stringResource(R.string.station_menu_remove),
                    style = Console.type.button,
                    color = Console.colors.danger,
                )
            }
        },
        dismissButton = {
            TextButton(onCancel, Modifier.testTag(StationTags.REMOVE_CANCEL)) {
                Text(
                    stringResource(R.string.station_remove_cancel),
                    style = Console.type.button,
                    color = Console.colors.text,
                )
            }
        },
        text = {
            Text(
                stringResource(R.string.station_remove_question, removal.name),
                style = Console.type.body,
                color = Console.colors.text,
            )
        },
        modifier = Modifier.testTag(StationTags.REMOVE_DIALOG),
        shape = ConsoleShapes.large,
        containerColor = Console.colors.surface1,
    )
}
