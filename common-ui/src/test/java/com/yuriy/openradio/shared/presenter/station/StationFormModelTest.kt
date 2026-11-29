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

import android.content.ContextWrapper
import com.yuriy.openradio.shared.presenter.screen.Destination
import com.yuriy.openradio.shared.presenter.screen.ScreenStack
import com.yuriy.openradio.shared.presenter.settings.Notice
import com.yuriy.openradio.shared.presenter.settings.RecordingCommander
import com.yuriy.openradio.shared.presenter.settings.RecordingNotices
import com.yuriy.openradio.shared.service.OpenRadioService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The scope is [Dispatchers.Unconfined], so a browse tree update has been sent when the answer
 * that asked for it returns; the test answers saves through [FakeStationManager].
 */
class StationFormModelTest {

    private val mLocals = FakeLocalStations()
    private val mManager = FakeStationManager()
    private val mCommander = RecordingCommander()
    private val mScreens = ScreenStack()
    private val mNotices = RecordingNotices()
    private val mTexts = RecordingTexts()
    private val mPermission = FakeImagePermission()
    private val mScope = CoroutineScope(Dispatchers.Unconfined)
    private val mModel = StationFormModel(
        ContextWrapper(null),
        mManager,
        mLocals,
        mCommander,
        mScreens,
        mNotices,
        mTexts,
        mPermission,
        COUNTRIES,
        GENRES,
        mScope,
    )

    private val state: StationFormState
        get() = mModel.state.value

    @After
    fun tearDown() {
        mScope.cancel()
    }

    @Test
    fun addingStartsFromAnEmptyFormAndShowsIt() {
        mModel.openAdd()

        assertEquals(StationFormState(), state)
        assertEquals(Destination.StationForm(null), mScreens.top.value)
    }

    @Test
    fun editingFillsTheFormFromTheStores() {
        storeJazz()
        mLocals.favorites += "s1"

        mModel.openEdit("s1")

        assertEquals(
            StationFormState(
                isEdit = true,
                name = "Jazz FM",
                streamUrl = JAZZ_URL,
                homePage = JAZZ_HOME,
                image = JAZZ_IMAGE,
                country = "Poland",
                genre = "Jazz",
                addToFavorites = true,
            ),
            state,
        )
        assertEquals(Destination.StationForm("s1"), mScreens.top.value)
    }

    @Test
    fun aStationThatCannotBeLoadedOpensNothingAndFailsOnce() {
        mModel.openEdit("nope")

        assertEquals(listOf(Notice.FAILURE), mNotices.shown)
        assertNull(mScreens.top.value)
        assertTrue(mTexts.shown.isEmpty())
    }

    @Test
    fun openingAFormDropsWhatTheLastOneLeft() {
        storeJazz()
        mModel.openEdit("s1")
        mModel.edit(StationTextField.NAME, "")
        mModel.save()
        mModel.back()

        mModel.openAdd()

        assertEquals(StationFormState(), state)
    }

    @Test
    fun aStoredCountryOrGenreOutsideTheListsIsShownAndKept() {
        mLocals.stations["s1"] = localStation(
            "s1",
            "Retro",
            RETRO_URL,
            country = "Atlantis",
            genre = "Retro",
        )

        mModel.openEdit("s1")

        assertEquals("Atlantis", state.country)
        assertEquals("Retro", state.genre)

        mModel.save()

        val station = mManager.saves.single().station
        assertEquals("Atlantis", station.country)
        assertEquals("Retro", station.genre)
    }

    @Test
    fun theChoiceScreensListTheCountriesAndGenresTheModelWasGiven() {
        assertEquals(COUNTRIES, mModel.options(StationChoiceField.COUNTRY))
        assertEquals(GENRES, mModel.options(StationChoiceField.GENRE))
    }

    @Test
    fun choosingSetsTheFieldAndReturnsToTheForm() {
        mModel.openAdd()
        mModel.openChoice(StationChoiceField.COUNTRY)
        assertEquals(Destination.StationChoice(StationChoiceField.COUNTRY), mScreens.top.value)

        mModel.choose(StationChoiceField.COUNTRY, "Poland")

        assertEquals("Poland", state.country)
        assertEquals(Destination.StationForm(null), mScreens.top.value)
    }

    @Test
    fun backFromAChoiceChangesNothing() {
        mModel.openAdd()
        mModel.openChoice(StationChoiceField.GENRE)

        mModel.back()

        assertEquals(StationFormState(), state)
        assertEquals(Destination.StationForm(null), mScreens.top.value)
    }

    @Test
    fun noneIsStoredAsTheEmptyString() {
        storeJazz()
        mModel.openEdit("s1")

        mModel.choose(StationChoiceField.COUNTRY, "")
        mModel.choose(StationChoiceField.GENRE, "")
        mModel.save()

        val station = mManager.saves.single().station
        assertEquals("", station.country)
        assertEquals("", station.genre)
    }

    @Test
    fun aBlankNameAndStreamUrlAreReportedAndNothingIsSent() {
        mModel.openAdd()
        mModel.edit(StationTextField.STREAM_URL, "   ")

        mModel.save()

        assertEquals(setOf(FormProblem.BLANK_NAME, FormProblem.BLANK_STREAM_URL), state.problems)
        assertFalse(state.isSaving)
        assertTrue(mManager.saves.isEmpty())
    }

    @Test
    fun editingAFieldClearsOnlyItsOwnProblem() {
        mModel.openAdd()
        mModel.save()

        mModel.edit(StationTextField.NAME, "Jazz FM")

        assertEquals(setOf(FormProblem.BLANK_STREAM_URL), state.problems)
    }

    @Test
    fun saveChecksTheFieldsAgain() {
        mModel.openAdd()
        mModel.save()
        mModel.edit(StationTextField.NAME, "Jazz FM")
        mModel.edit(StationTextField.STREAM_URL, " ")
        assertTrue(state.problems.isEmpty())

        mModel.save()

        assertEquals(setOf(FormProblem.BLANK_STREAM_URL), state.problems)
    }

    @Test
    fun anAddSendsWhatTheFormHolds() {
        mModel.openAdd()
        typeJazz()
        mModel.imagePicked(JAZZ_IMAGE)
        mModel.choose(StationChoiceField.COUNTRY, "Poland")
        mModel.choose(StationChoiceField.GENRE, "Jazz")
        mModel.setAddToFavorites(true)

        mModel.save()

        val save = mManager.saves.single()
        assertNull("An add was sent as an edit", save.mediaId)
        val station = save.station
        assertEquals("Jazz FM", station.name)
        assertEquals(JAZZ_URL, station.url)
        assertEquals(JAZZ_IMAGE, station.imageLocalUrl)
        assertEquals(JAZZ_HOME, station.homePage)
        assertEquals("Jazz", station.genre)
        assertEquals("Poland", station.country)
        assertTrue(station.isAddToFav)
        assertTrue(state.isSaving)
    }

    @Test
    fun anEditIsSentUnderItsMediaIdWithNothingButTheBlankChecks() {
        storeJazz()
        mModel.openEdit("s1")
        mModel.edit(StationTextField.STREAM_URL, UNREACHABLE_URL)

        mModel.save()

        val save = mManager.saves.single()
        assertEquals("s1", save.mediaId)
        assertEquals(UNREACHABLE_URL, save.station.url)
        assertTrue(state.problems.isEmpty())
    }

    @Test
    fun saveDoesNothingWhileASaveRuns() {
        mModel.openAdd()
        typeJazz()
        mModel.save()

        mModel.save()

        assertEquals(1, mManager.saves.size)
    }

    @Test
    fun aSuccessClosesTheFormAndTheChoiceAboveItAndAnswersOnce() {
        mModel.openAdd()
        typeJazz()
        mModel.save()
        mModel.openChoice(StationChoiceField.COUNTRY)

        mManager.saves.single().onSuccess(ADDED)

        assertTrue(mScreens.snapshot().isEmpty())
        assertEquals(listOf(ADDED), mTexts.shown)
        assertEquals(listOf(OpenRadioService.CMD_UPDATE_TREE), mCommander.commands())
        assertFalse(state.isSaving)
    }

    @Test
    fun aFailureIsShownUnderTheFormWhichKeepsItsFields() {
        mModel.openAdd()
        typeJazz()
        mModel.save()

        mManager.saves.single().onFailure(STREAM_INVALID)

        assertEquals(STREAM_INVALID, state.saveFailure)
        assertFalse(state.isSaving)
        assertEquals("Jazz FM", state.name)
        assertEquals(Destination.StationForm(null), mScreens.top.value)
        assertTrue(mTexts.shown.isEmpty())
        assertTrue(mCommander.sent.isEmpty())
    }

    @Test
    fun theNextSaveClearsTheLastFailure() {
        mModel.openAdd()
        typeJazz()
        mModel.save()
        mManager.saves.single().onFailure(STREAM_INVALID)

        mModel.save()

        assertNull(state.saveFailure)
        assertTrue(state.isSaving)
    }

    @Test
    fun aSuccessAfterTheFormWasLeftStillAnswersOnceAndRefreshes() {
        mModel.openAdd()
        typeJazz()
        mModel.save()
        mModel.back()

        mManager.saves.single().onSuccess(ADDED)

        assertNull(mScreens.top.value)
        assertEquals(listOf(ADDED), mTexts.shown)
        assertEquals(listOf(OpenRadioService.CMD_UPDATE_TREE), mCommander.commands())
    }

    @Test
    fun aFailureAfterTheFormWasLeftIsAMessage() {
        mModel.openAdd()
        typeJazz()
        mModel.save()
        mScreens.clear()

        mManager.saves.single().onFailure(STREAM_INVALID)

        assertEquals(listOf(STREAM_INVALID), mTexts.shown)
        assertTrue(mCommander.sent.isEmpty())
    }

    @Test
    fun anAnswerForAnEarlierFormLeavesTheNewOneAlone() {
        mModel.openAdd()
        typeJazz()
        mModel.save()
        mModel.back()
        mModel.openAdd()
        mModel.edit(StationTextField.NAME, "Rock FM")

        mManager.saves.single().onSuccess(ADDED)

        assertEquals(listOf(ADDED), mTexts.shown)
        assertEquals(listOf(OpenRadioService.CMD_UPDATE_TREE), mCommander.commands())
        assertEquals("Rock FM", state.name)
        assertFalse(state.isSaving)
        assertEquals(Destination.StationForm(null), mScreens.top.value)
    }

    @Test
    fun aFailureForAnEarlierFormIsAMessageAndLeavesTheNewOneAlone() {
        mModel.openAdd()
        typeJazz()
        mModel.save()
        mModel.back()
        mModel.openAdd()

        mManager.saves.single().onFailure(STREAM_INVALID)

        assertEquals(listOf(STREAM_INVALID), mTexts.shown)
        assertNull(state.saveFailure)
    }

    @Test
    fun openingTheFormAsksForNoPermission() {
        mPermission.required = true

        mModel.openAdd()

        assertEquals(ImageRequest.NONE, state.imageRequest)
    }

    @Test
    fun imageOpensThePickerAtOnceWhenThePermissionIsHeld() {
        mModel.openAdd()

        mModel.pickImage()
        assertEquals(ImageRequest.PICKER, state.imageRequest)

        mModel.imageRequestStarted()
        assertEquals(ImageRequest.NONE, state.imageRequest)
    }

    @Test
    fun imageAsksForTheMissingPermissionThenOpensThePickerWhateverTheAnswer() {
        mPermission.required = true
        mModel.openAdd()

        mModel.pickImage()
        assertEquals(ImageRequest.PERMISSION, state.imageRequest)

        mModel.imageRequestStarted()
        mModel.onImagePermission()
        assertEquals(ImageRequest.PICKER, state.imageRequest)
    }

    @Test
    fun aPathThatCannotBeReadKeepsTheImageAndSaysSoUnderIt() {
        storeJazz()
        mModel.openEdit("s1")

        mModel.imagePicked("")
        assertEquals(JAZZ_IMAGE, state.image)
        assertEquals(setOf(FormProblem.UNREADABLE_IMAGE), state.problems)

        mModel.imagePicked(OTHER_IMAGE)
        assertEquals(OTHER_IMAGE, state.image)
        assertTrue(state.problems.isEmpty())
    }

    @Test
    fun theImageProblemOutlivesASaveThatFailsTheBlankChecks() {
        mModel.openAdd()
        mModel.imagePicked("")

        mModel.save()

        assertEquals(
            setOf(FormProblem.UNREADABLE_IMAGE, FormProblem.BLANK_NAME, FormProblem.BLANK_STREAM_URL),
            state.problems,
        )
    }

    private fun storeJazz() {
        mLocals.stations["s1"] = localStation(
            "s1",
            "Jazz FM",
            JAZZ_URL,
            JAZZ_HOME,
            JAZZ_IMAGE,
            "Poland",
            "Jazz",
        )
    }

    private fun typeJazz() {
        mModel.edit(StationTextField.NAME, "Jazz FM")
        mModel.edit(StationTextField.STREAM_URL, JAZZ_URL)
        mModel.edit(StationTextField.HOME_PAGE, JAZZ_HOME)
    }

    private companion object {

        private const val JAZZ_URL = "http://127.0.0.1:8000/jazz"
        private const val JAZZ_HOME = "http://127.0.0.1:8000/home"
        private const val JAZZ_IMAGE = "/storage/emulated/0/Pictures/jazz.png"
        private const val OTHER_IMAGE = "/storage/emulated/0/Pictures/other.png"
        private const val RETRO_URL = "http://127.0.0.1:8000/retro"
        private const val UNREACHABLE_URL = "http://127.0.0.1:9/gone"
        private const val ADDED = "Radio Station added successfully"
        private const val STREAM_INVALID = "Radio Station's stream is invalid"

        private val COUNTRIES = listOf("Austria", "Poland")
        private val GENRES = listOf("Jazz", "Pop")
    }
}
