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

import android.content.Context
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.media3.common.util.UnstableApi
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yuriy.openradio.mobile.R
import com.yuriy.openradio.mobile.view.activity.MainActivity
import com.yuriy.openradio.mobile.view.main.MainScreenTags
import com.yuriy.openradio.mobile.view.settings.SettingsTags
import com.yuriy.openradio.mobile.view.station.StationTags
import com.yuriy.openradio.shared.model.media.RadioStation
import com.yuriy.openradio.shared.model.storage.makeStation
import com.yuriy.openradio.shared.presenter.main.RowAction
import com.yuriy.openradio.shared.presenter.main.Tab
import com.yuriy.openradio.shared.presenter.station.StationChoiceField
import com.yuriy.openradio.shared.presenter.station.StationTextField
import com.yuriy.openradio.shared.service.LoopbackHttpFixture
import com.yuriy.openradio.testing.UNREACHABLE_ORIGIN
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The station actions of build C a user meets beyond adding, editing and removing: the moves,
 * an add whose home page cannot be reached (fnr-fml), back from the form and its choice screens,
 * and rotations with the form or the remove confirmation open. Everything below the UI is the
 * real thing; the only stream is a [LoopbackHttpFixture] and the only other address is
 * [UNREACHABLE_ORIGIN], so nothing leaves the device.
 */
@UnstableApi
@RunWith(AndroidJUnit4::class)
class StationActionsJourneyTest {

    @get:Rule
    val mStack = BrowseStacksRule()

    @get:Rule
    val mCompose = createEmptyComposeRule()

    private lateinit var mContext: Context

    private lateinit var mProfile: JourneyProfile

    private lateinit var mStreams: LoopbackHttpFixture

    @Before
    fun setUp() {
        mContext = InstrumentationRegistry.getInstrumentation().targetContext
        mProfile = JourneyProfile(mContext)
        mProfile.start()
        mStreams = LoopbackHttpFixture()
        mStreams.start()
    }

    @After
    fun tearDown() {
        mStreams.stop()
        mProfile.finish()
    }

    /**
     * A move swaps the station with its neighbour, and the opposite move puts both back: the
     * order MINE shows and the sort ids the store holds both return to where they started.
     */
    @Test
    fun movingDownThenUpOnMineRestoresTheOrderAndTheStoredSortIds() {
        val a = seed("Journey A", 0)
        val b = seed("Journey B", 1)
        val c = seed("Journey C", 2)
        mProfile.refreshTree()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val view = MainScreenView(mCompose)
            val navigation = JourneyNavigation(scenario, view)
            try {
                view.awaitTabs(mProfile.cleanInstallTabs())
                navigation.selectTab(Tab.MINE)
                view.awaitRows("A, B and C on MINE") { ids(it) == listOf(a.id, b.id, c.id) }

                view.chooseRowAction(b.id, RowAction.MOVE_DOWN)

                view.awaitRows("B below C") { ids(it) == listOf(a.id, c.id, b.id) }
                assertEquals("Move down did not swap B and C in the store", listOf(a.id to 0, c.id to 1, b.id to 2), storedOrder())

                view.chooseRowAction(b.id, RowAction.MOVE_UP)

                view.awaitRows("B back between A and C") { ids(it) == listOf(a.id, b.id, c.id) }
                assertEquals("Move up did not put B back in the store", listOf(a.id to 0, b.id to 1, c.id to 2), storedOrder())
            } finally {
                navigation.returnToRoots()
            }
        }
    }

    /**
     * fnr-fml: a station whose stream answers and whose home page cannot be reached is added.
     * Only a success closes the form, and a failure would have been shown under it first; the
     * text of that one success is `RadioStationManagerLayerImplTest`'s and `StationFormModelTest`'s,
     * because a toast cannot be read back from here.
     */
    @Test
    fun aStationWhoseHomePageCannotBeReachedIsAddedAndNotReportedAsFailed() {
        val url = mStreams.serve(STREAM_PATH, LoopbackHttpFixture.AUDIO_WAV, STREAM_BODY)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val view = MainScreenView(mCompose)
            val form = SettingsView(mCompose)
            val navigation = JourneyNavigation(scenario, view)
            try {
                awaitEmptyMine(view, navigation)
                view.tap(MainScreenTags.FAB_ADD)
                form.await(StationTags.FORM_SCREEN)
                form.type(StationTags.field(StationTextField.NAME), STATION_NAME)
                form.type(StationTags.field(StationTextField.STREAM_URL), url)
                form.type(StationTags.field(StationTextField.HOME_PAGE), HOME_PAGE)

                form.click(SettingsTags.SAVE)

                mCompose.waitUntil(ANSWER_TIMEOUT_MILLIS) {
                    !form.isShown(StationTags.FORM_SCREEN) || form.isShown(StationTags.SAVE_FAILURE)
                }
                assertFalse("The add was reported as a failure", form.isShown(StationTags.SAVE_FAILURE))
                assertFalse("The form stayed open after the add", form.isShown(StationTags.FORM_SCREEN))
                view.awaitRows("the added station on MINE") { rows -> rows.map { it.title } == listOf(STATION_NAME) }
            } finally {
                navigation.returnToRoots()
            }
        }

        val stored = mProfile.storages.freshLocals().getAll()
        assertEquals("The add did not store exactly one station", 1, stored.size)
        assertEquals("The stored station lost its home page", HOME_PAGE, stored.first().homePage)
        assertTrue("The stream was never probed", mStreams.requestedPaths().contains(STREAM_PATH))
    }

    /**
     * Back from a choice screen, by its arrow or by system back, returns to the form; choosing
     * returns to it with the choice made; ✕ and back from the form return to MINE and store
     * nothing.
     */
    @Test
    fun backFromTheFormAndFromAChoiceScreenReturnsWhereItCameFrom() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val view = MainScreenView(mCompose)
            val form = SettingsView(mCompose)
            val navigation = JourneyNavigation(scenario, view)
            try {
                awaitEmptyMine(view, navigation)
                view.tap(MainScreenTags.FAB_ADD)
                form.await(StationTags.FORM_SCREEN)

                form.open(StationTags.choice(StationChoiceField.COUNTRY), StationTags.CHOICE_SCREEN)
                form.back(StationTags.FORM_SCREEN)
                form.open(StationTags.choice(StationChoiceField.GENRE), StationTags.CHOICE_SCREEN)
                form.systemBack(StationTags.FORM_SCREEN)
                form.open(StationTags.choice(StationChoiceField.COUNTRY), StationTags.CHOICE_SCREEN)
                assertTrue("None is not chosen for a new station", form.isChosen(StationTags.NONE_KEY))
                form.choose(COUNTRY)
                form.await(StationTags.FORM_SCREEN)
                form.assertValue(StationTags.choice(StationChoiceField.COUNTRY), COUNTRY)

                form.systemBack(MainScreenTags.FAB_ADD)
                view.tap(MainScreenTags.FAB_ADD)
                form.await(StationTags.FORM_SCREEN)
                form.click(SettingsTags.CLOSE)
                form.await(MainScreenTags.FAB_ADD)
                assertFalse("✕ left the form open", form.isShown(StationTags.FORM_SCREEN))
            } finally {
                navigation.returnToRoots()
            }
        }

        assertTrue("Leaving the form stored a station", mProfile.storages.freshLocals().getAll().isEmpty())
    }

    /**
     * The form and the remove confirmation live in registry state holders, so a rotation finds
     * them as they were; cancelling the confirmation afterwards removes nothing.
     */
    @Test
    fun aRotationKeepsTheFormsFieldsAndTheRemoveConfirmation() {
        val station = seed(STATION_NAME, 0)
        mProfile.refreshTree()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val view = MainScreenView(mCompose)
            val form = SettingsView(mCompose)
            val navigation = JourneyNavigation(scenario, view)
            try {
                view.awaitTabs(mProfile.cleanInstallTabs())
                mProfile.awaitSeededMine(view, station)
                view.tap(MainScreenTags.FAB_ADD)
                form.await(StationTags.FORM_SCREEN)
                form.type(StationTags.field(StationTextField.NAME), TYPED_NAME)

                scenario.recreate()

                form.await(StationTags.FORM_SCREEN)
                assertEquals("A rotation lost the typed name", TYPED_NAME, form.text(StationTags.field(StationTextField.NAME)))
                form.click(SettingsTags.CLOSE)
                view.awaitRows("the seeded station on MINE again") { ids(it) == listOf(station.id) }

                view.chooseRowAction(station.id, RowAction.REMOVE)
                form.await(StationTags.REMOVE_DIALOG)

                scenario.recreate()

                form.await(StationTags.REMOVE_DIALOG)
                form.click(StationTags.REMOVE_CANCEL)
                form.awaitGone(StationTags.REMOVE_DIALOG)
            } finally {
                navigation.returnToRoots()
            }
        }

        assertEquals(
            "Cancelling the confirmation removed the station",
            listOf(station.id),
            mProfile.storages.freshLocals().getAll().map { it.id }
        )
    }

    /** Selects MINE and waits for it to say it holds nothing, with its FAB up. */
    private fun awaitEmptyMine(view: MainScreenView, navigation: JourneyNavigation) {
        view.awaitTabs(mProfile.cleanInstallTabs())
        navigation.selectTab(Tab.MINE)
        view.awaitEmptyLine(mContext.getString(R.string.main_empty_stations))
        assertTrue("An empty MINE offers no FAB. " + view.describe(), view.isShown(MainScreenTags.FAB_ADD))
    }

    /** Writes a station of the user's own named [name] with the sort id [sortId]. */
    private fun seed(name: String, sortId: Int): RadioStation {
        val locals = mProfile.storages.locals
        val station = makeStation(locals.getId(), name = name, sortId = sortId, isLocal = true)
        locals.add(station)
        return station
    }

    private fun ids(rows: List<BrowseRow>): List<String> = rows.map { it.mediaId }

    /** The stations as a store that has cached nothing reads them: media id and sort id, in order. */
    private fun storedOrder(): List<Pair<String, Int>> {
        return mProfile.storages.freshLocals().getAll().map { it.id to it.sortId }
    }

    private companion object {

        const val STATION_NAME = "Journey station actions"

        const val TYPED_NAME = "Typed before the rotation"

        const val COUNTRY = "Poland"

        const val STREAM_PATH = "/journey-station-actions-stream"

        const val STREAM_BODY = "journey"

        const val HOME_PAGE = "$UNREACHABLE_ORIGIN/home"

        /** Covers the validator's stream probe, its home page check and the answer. */
        const val ANSWER_TIMEOUT_MILLIS = 20_000L
    }
}
