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

import android.content.Context
import androidx.annotation.MainThread
import com.yuriy.openradio.shared.model.ServiceCommander
import com.yuriy.openradio.shared.model.media.RadioStationManagerLayer
import com.yuriy.openradio.shared.model.media.RadioStationToAdd
import com.yuriy.openradio.shared.model.media.getStreamUrlFixed
import com.yuriy.openradio.shared.model.media.isInvalid
import com.yuriy.openradio.shared.model.updateBrowseTree
import com.yuriy.openradio.shared.presenter.screen.Destination
import com.yuriy.openradio.shared.presenter.screen.ScreenStack
import com.yuriy.openradio.shared.presenter.settings.Notice
import com.yuriy.openradio.shared.presenter.settings.SettingsNotices
import com.yuriy.openradio.shared.utils.AppLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The state holder of the station form and its choice screens (REQ-006 to REQ-011).
 *
 * The registry builds it once, so the form and a save's answer outlive an activity recreation. An
 * answer belongs to the form shown when it comes from that form's save and is then shown in the
 * form (failure) or closes it (success); every other answer is a message. A success always
 * refreshes the browse tree. Its public API holds no View, Activity or Compose type, and the
 * context only reaches [RadioStationManagerLayer].
 *
 * @param mContext the context handed to [RadioStationManagerLayer] on every save.
 * @param mManager adds the station or edits the local one the form shows.
 * @param mLocals the user's own stations, read before an edit.
 * @param mCommander sends the browse tree update a success asks for.
 * @param mScreens the screens the form and its choices are pushed onto.
 * @param mNotices the settings notices, shown when a station cannot be loaded.
 * @param mTexts the station save's answer when it is not shown in the form.
 * @param mImagePermission answers whether the image picker needs the storage permission first.
 * @param mCountries the COUNTRY options the choice screen offers.
 * @param mGenres the GENRE options the choice screen offers.
 * @param mScope runs the launched browse tree update; the main thread's scope in production.
 */
@MainThread
class StationFormModel(
    private val mContext: Context,
    private val mManager: RadioStationManagerLayer,
    private val mLocals: LocalStations,
    private val mCommander: ServiceCommander,
    private val mScreens: ScreenStack,
    private val mNotices: SettingsNotices,
    private val mTexts: StationNotices,
    private val mImagePermission: ImagePermission,
    private val mCountries: List<String>,
    private val mGenres: List<String>,
    private val mScope: CoroutineScope,
) {

    private val mState = MutableStateFlow(StationFormState())

    private var mForm = Destination.StationForm(null)
    private var mShown = false
    private var mSession = 0

    /** The form as the screen draws it. */
    val state: StateFlow<StationFormState> = mState.asStateFlow()

    init {
        mScreens.addLeaveListener { destination ->
            if (destination is Destination.StationForm) {
                mShown = false
            }
        }
    }

    /** Opens the empty add form. */
    fun openAdd() {
        open(Destination.StationForm(null), StationFormState())
    }

    /**
     * Opens the form over the local station [mediaId] names, filled from the store.
     *
     * A station that cannot be loaded opens nothing and shows a failure notice.
     */
    fun openEdit(mediaId: String) {
        val station = mLocals.station(mediaId)
        if (station.isInvalid()) {
            AppLogger.w("$TAG no local station $mediaId to edit")
            mNotices.show(Notice.FAILURE)
            return
        }
        val state = StationFormState(
            isEdit = true,
            name = station.name,
            streamUrl = station.getStreamUrlFixed(),
            homePage = station.homePage,
            image = station.imageUrl,
            country = station.country,
            genre = station.genre,
            addToFavorites = mLocals.isFavorite(station),
        )
        open(Destination.StationForm(mediaId), state)
    }

    /** The text field [field] now holds [text], and its blank problem is gone. */
    fun edit(field: StationTextField, text: String) {
        update { state ->
            when (field) {
                StationTextField.NAME -> state.copy(
                    name = text,
                    problems = state.problems - FormProblem.BLANK_NAME,
                )

                StationTextField.STREAM_URL -> state.copy(
                    streamUrl = text,
                    problems = state.problems - FormProblem.BLANK_STREAM_URL,
                )

                StationTextField.HOME_PAGE -> state.copy(homePage = text)
            }
        }
    }

    /** The favourites switch was moved to [on]. */
    fun setAddToFavorites(on: Boolean) {
        update { it.copy(addToFavorites = on) }
    }

    /** Shows the choice screen of [field] over the form. */
    fun openChoice(field: StationChoiceField) {
        mScreens.push(Destination.StationChoice(field))
    }

    /** The options the choice screen of [field] offers; None is not among them. */
    fun options(field: StationChoiceField): List<String> = when (field) {
        StationChoiceField.COUNTRY -> mCountries
        StationChoiceField.GENRE -> mGenres
    }

    /** Sets [field] to [value], the empty string for None, and returns to the form. */
    fun choose(field: StationChoiceField, value: String) {
        update { state ->
            when (field) {
                StationChoiceField.COUNTRY -> state.copy(country = value)
                StationChoiceField.GENRE -> state.copy(genre = value)
            }
        }
        mScreens.pop()
    }

    /** Returns from the choice screen or the form to the screen below. */
    fun back() {
        mScreens.pop()
    }

    /** Asks the platform for the image: the permission first when it is missing, else the picker. */
    fun pickImage() {
        val request = if (mImagePermission.isRequired()) {
            ImageRequest.PERMISSION
        } else {
            ImageRequest.PICKER
        }
        update { it.copy(imageRequest = request) }
    }

    /** The platform has started the raised image request. */
    fun imageRequestStarted() {
        update { it.copy(imageRequest = ImageRequest.NONE) }
    }

    /** The permission answer arrived: the picker opens whatever the answer was. */
    fun onImagePermission() {
        update { it.copy(imageRequest = ImageRequest.PICKER) }
    }

    /**
     * The picker returned [path]; an empty one keeps the image shown and reports that it cannot be
     * read.
     */
    fun imagePicked(path: String) {
        if (path.isEmpty()) {
            AppLogger.w("$TAG the picked image path is empty")
            update { it.copy(problems = it.problems + FormProblem.UNREADABLE_IMAGE) }
            return
        }
        update { it.copy(image = path, problems = it.problems - FormProblem.UNREADABLE_IMAGE) }
    }

    /**
     * Checks NAME and STREAM URL and sends the add or edit, unless a save already runs.
     */
    fun save() {
        val current = mState.value
        if (current.isSaving) {
            AppLogger.d("$TAG a save already runs")
            return
        }
        val kept = current.problems - BLANK_PROBLEMS
        val blank = buildSet {
            if (current.name.isBlank()) {
                add(FormProblem.BLANK_NAME)
            }
            if (current.streamUrl.isBlank()) {
                add(FormProblem.BLANK_STREAM_URL)
            }
        }
        if (blank.isNotEmpty()) {
            mState.value = current.copy(problems = kept + blank, saveFailure = null)
            return
        }
        mState.value = current.copy(problems = kept, saveFailure = null, isSaving = true)
        val station = RadioStationToAdd(
            current.name,
            current.streamUrl,
            current.image,
            current.homePage,
            current.genre,
            current.country,
            current.addToFavorites,
        )
        val session = mSession
        val onSuccess: (String) -> Unit = { text -> answer(session, succeeded = true, text) }
        val onFailure: (String) -> Unit = { text -> answer(session, succeeded = false, text) }
        val mediaId = mForm.mediaId
        if (mediaId == null) {
            mManager.addRadioStation(mContext, station, onSuccess, onFailure)
        } else {
            mManager.editRadioStation(mContext, mediaId, station, onSuccess, onFailure)
        }
    }

    private fun open(form: Destination.StationForm, state: StationFormState) {
        mSession++
        mForm = form
        mState.value = state
        mShown = true
        mScreens.push(form)
    }

    /**
     * Leaves the form and every choice screen above it, if it is still shown. The choice screens
     * pop first, and the leave listener ends the loop when the form itself leaves.
     */
    private fun close() {
        while (mShown && mScreens.pop()) {
            // Each pop either removes a choice screen or removes the form and ends the loop.
        }
    }

    /**
     * Applies a save's [text]: in the form that sent it, a success closes the form and a failure
     * shows under it; anywhere else the text is a message. A success always refreshes the browse
     * tree.
     */
    private fun answer(session: Int, succeeded: Boolean, text: String) {
        val inForm = session == mSession && mShown
        if (succeeded) {
            if (inForm) {
                update { it.copy(isSaving = false) }
                close()
            }
            announce(text)
            return
        }
        if (inForm) {
            update { it.copy(isSaving = false, saveFailure = text) }
        } else {
            mTexts.show(text)
        }
    }

    private fun announce(text: String) {
        mTexts.show(text)
        mScope.launch {
            mCommander.updateBrowseTree()
        }
    }

    private fun update(transform: (StationFormState) -> StationFormState) {
        mState.value = transform(mState.value)
    }

    private companion object {

        private const val TAG = "StationForm"

        private val BLANK_PROBLEMS = setOf(FormProblem.BLANK_NAME, FormProblem.BLANK_STREAM_URL)
    }
}
