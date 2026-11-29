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

import com.yuriy.openradio.shared.presenter.station.FormProblem
import com.yuriy.openradio.shared.presenter.station.StationChoiceField
import com.yuriy.openradio.shared.presenter.station.StationTextField

/**
 * The Compose test tags of the station form, its choice screens and the remove confirmation,
 * shared by the screenshot tests and the journeys. The form's ✕ and Save are build A's
 * `SettingsTags.CLOSE` and `SettingsTags.SAVE`, and a choice screen's back arrow is
 * `SettingsTags.BACK`, because those are build A's bars.
 */
object StationTags {

    const val FORM_SCREEN = "station.form"
    const val PROGRESS = "station.form.progress"
    const val IMAGE = "station.form.image"
    const val ADD_TO_FAVORITES = "station.form.addToFavorites"
    const val SAVE_FAILURE = "station.form.saveFailure"
    const val CHOICE_SCREEN = "station.choice"

    /** No country or genre is called that. */
    const val NONE_KEY = "station.none"
    const val REMOVE_DIALOG = "station.remove"
    const val REMOVE_CONFIRM = "station.remove.confirm"
    const val REMOVE_CANCEL = "station.remove.cancel"

    /** The tag of the form's text field for [field]. */
    fun field(field: StationTextField): String = "station.form.field.${field.name}"

    /** The tag of the form's picker for [field]. */
    fun choice(field: StationChoiceField): String = "station.form.choice.${field.name}"

    /** The tag of the error line under the field [problem] belongs to. */
    fun problem(problem: FormProblem): String = "station.form.problem.${problem.name}"
}
