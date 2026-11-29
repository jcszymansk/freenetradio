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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Public
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.github.jcszymansk.console.design.ConsoleTextField
import com.github.jcszymansk.console.design.FieldLabel
import com.github.jcszymansk.console.design.PickerField
import com.github.jcszymansk.console.design.SettingSwitchRow
import com.yuriy.openradio.mobile.R
import com.yuriy.openradio.mobile.view.main.ProgressLine
import com.yuriy.openradio.mobile.view.settings.EditScreenBar
import com.yuriy.openradio.mobile.view.settings.FieldError
import com.yuriy.openradio.mobile.view.settings.MonoField
import com.yuriy.openradio.mobile.view.settings.SettingsFrame
import com.yuriy.openradio.shared.R as SharedR
import com.yuriy.openradio.shared.presenter.station.FormProblem
import com.yuriy.openradio.shared.presenter.station.StationChoiceField
import com.yuriy.openradio.shared.presenter.station.StationFormState
import com.yuriy.openradio.shared.presenter.station.StationTextField

private const val SCREEN_PADDING = 16

private const val FIELD_SPACING = 16

/**
 * The add or edit station form (REQ-007): ✕, the title and Save in the top bar, the name and the
 * two addresses as text fields, IMAGE, COUNTRY and GENRE as pickers, the favourites switch, and
 * each problem under the field it belongs to. The save failure shows under the form itself.
 */
@Composable
internal fun StationFormScreen(state: StationFormState, actions: StationFormActions) {
    val noneLabel = stringResource(R.string.station_form_none)
    val saveFailure = state.saveFailure
    SettingsFrame(StationTags.FORM_SCREEN) {
        EditScreenBar(
            stringResource(if (state.isEdit) R.string.station_form_edit else R.string.station_form_add),
            actions::onCloseStationForm,
            actions::onSaveStation,
        )
        if (state.isSaving) {
            ProgressLine(Modifier.testTag(StationTags.PROGRESS))
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                Modifier.padding(SCREEN_PADDING.dp),
                verticalArrangement = Arrangement.spacedBy(FIELD_SPACING.dp),
            ) {
                LabelledField(R.string.station_form_name, state.shown(FormProblem.BLANK_NAME)) {
                    ConsoleTextField(
                        state.name,
                        { text -> actions.onEditStationText(StationTextField.NAME, text) },
                        Modifier.testTag(StationTags.field(StationTextField.NAME)),
                    )
                }
                LabelledField(R.string.station_form_stream_url, state.shown(FormProblem.BLANK_STREAM_URL)) {
                    MonoField(
                        state.streamUrl,
                        { text -> actions.onEditStationText(StationTextField.STREAM_URL, text) },
                        KeyboardType.Uri,
                        Modifier.testTag(StationTags.field(StationTextField.STREAM_URL)),
                    )
                }
                LabelledField(R.string.station_form_home_page, shownProblem = null) {
                    MonoField(
                        state.homePage,
                        { text -> actions.onEditStationText(StationTextField.HOME_PAGE, text) },
                        KeyboardType.Uri,
                        Modifier.testTag(StationTags.field(StationTextField.HOME_PAGE)),
                    )
                }
                LabelledField(R.string.station_form_image, state.shown(FormProblem.UNREADABLE_IMAGE)) {
                    PickerField(
                        state.image.ifEmpty { noneLabel },
                        Icons.Outlined.Image,
                        actions::onPickImage,
                        Modifier.fillMaxWidth().testTag(StationTags.IMAGE),
                    )
                }
                LabelledField(R.string.station_form_country, shownProblem = null) {
                    PickerField(
                        state.country.ifEmpty { noneLabel },
                        Icons.Outlined.Public,
                        { actions.onOpenStationChoice(StationChoiceField.COUNTRY) },
                        Modifier.fillMaxWidth().testTag(StationTags.choice(StationChoiceField.COUNTRY)),
                    )
                }
                LabelledField(R.string.station_form_genre, shownProblem = null) {
                    PickerField(
                        state.genre.ifEmpty { noneLabel },
                        Icons.Outlined.Category,
                        { actions.onOpenStationChoice(StationChoiceField.GENRE) },
                        Modifier.fillMaxWidth().testTag(StationTags.choice(StationChoiceField.GENRE)),
                    )
                }
            }
            SettingSwitchRow(
                stringResource(R.string.station_form_add_to_favourites),
                state.addToFavorites,
                actions::onAddToFavorites,
                Modifier.testTag(StationTags.ADD_TO_FAVORITES),
            )
            if (saveFailure != null) {
                FieldError(
                    saveFailure,
                    Modifier
                        .padding(horizontal = SCREEN_PADDING.dp)
                        .testTag(StationTags.SAVE_FAILURE),
                )
            }
        }
    }
}

/**
 * A field with its label above it and, when [shownProblem] is not null, the problem's text below.
 */
@Composable
private fun LabelledField(label: Int, shownProblem: FormProblem?, field: @Composable () -> Unit) {
    Column {
        FieldLabel(stringResource(label))
        field()
        if (shownProblem != null) {
            FieldError(problemText(shownProblem), Modifier.testTag(StationTags.problem(shownProblem)))
        }
    }
}

/** [problem] when the state carries it, so a problem the form does not show is not drawn. */
private fun StationFormState.shown(problem: FormProblem): FormProblem? =
    problem.takeIf { it in problems }

/**
 * The line below a field whose value is wrong. An image the app cannot read uses build A's
 * `can_not_open_file` string, the one the old form showed for it.
 */
@Composable
private fun problemText(problem: FormProblem): String = when (problem) {
    FormProblem.BLANK_NAME -> stringResource(R.string.station_form_enter_name)
    FormProblem.BLANK_STREAM_URL -> stringResource(R.string.station_form_enter_stream_url)
    FormProblem.UNREADABLE_IMAGE -> stringResource(SharedR.string.can_not_open_file)
}
