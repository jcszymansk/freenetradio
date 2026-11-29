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

package com.yuriy.openradio.shared.presenter.station

/**
 * A text field the station form shows directly, so its label and value sit on the form itself.
 */
enum class StationTextField { NAME, STREAM_URL, HOME_PAGE }

/**
 * A field whose value is chosen on a screen of its own, because the list of options is long.
 */
enum class StationChoiceField { COUNTRY, GENRE }

/**
 * What is wrong with the form: each problem is shown under the field it belongs to.
 */
enum class FormProblem { BLANK_NAME, BLANK_STREAM_URL, UNREADABLE_IMAGE }

/**
 * What the IMAGE field asks the platform to do: nothing, ask for the storage permission first, or
 * open the picker. The platform sets it back to [NONE] as it starts the request.
 */
enum class ImageRequest { NONE, PERMISSION, PICKER }

/**
 * The station form as the screen draws it. The default state is the empty add form, and an empty
 * image, country or genre means None and is stored as the empty string.
 *
 * @param saveFailure the failure text of the last save, shown under the form, or null when the
 * last save did not fail.
 */
data class StationFormState(
    val isEdit: Boolean = false,
    val name: String = "",
    val streamUrl: String = "",
    val homePage: String = "",
    val image: String = "",
    val country: String = "",
    val genre: String = "",
    val addToFavorites: Boolean = false,
    val problems: Set<FormProblem> = emptySet(),
    val saveFailure: String? = null,
    val isSaving: Boolean = false,
    val imageRequest: ImageRequest = ImageRequest.NONE,
)
