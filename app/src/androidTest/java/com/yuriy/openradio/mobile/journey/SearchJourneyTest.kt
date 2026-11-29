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
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yuriy.openradio.mobile.view.activity.MainActivity
import com.yuriy.openradio.mobile.view.main.MainScreenTags
import com.yuriy.openradio.shared.model.media.MediaId
import com.yuriy.openradio.shared.model.media.RadioStation
import com.yuriy.openradio.shared.model.storage.AppPreferencesManager
import com.yuriy.openradio.shared.model.storage.StartPlayback
import com.yuriy.openradio.shared.service.LocalAudioFixture
import com.yuriy.openradio.shared.service.LocalStationsFixture
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The top bar's search field, driven as a user drives it, with the device offline.
 *
 * The cases assert where the screen went, not what the offline search found: submitting a query
 * pushes the search node onto the selected tab whether or not the provider can answer it. One
 * case plays a station of the user's own from the application's cache, as [NowPlayingJourneyTest]
 * does, to open Now playing over the field.
 */
@UnstableApi
@RunWith(AndroidJUnit4::class)
class SearchJourneyTest {

    @get:Rule
    val mStack = BrowseStacksRule()

    @get:Rule
    val mCompose = createEmptyComposeRule()

    private lateinit var mContext: Context
    private lateinit var mProfile: JourneyProfile
    private lateinit var mAudio: LocalAudioFixture
    private lateinit var mStations: LocalStationsFixture
    private lateinit var mPlayback: JourneyPlayback
    private lateinit var mStation: RadioStation
    private var mWasStartPlayback = StartPlayback.IF_PLAYING
    private var mWasPlayingAtExit = false

    @Before
    fun setUp() {
        mContext = InstrumentationRegistry.getInstrumentation().targetContext
        mAudio = LocalAudioFixture(mContext)
        mProfile = JourneyProfile(mContext)
        mProfile.start()
        mWasStartPlayback = AppPreferencesManager.startPlayback(mContext)
        mWasPlayingAtExit = AppPreferencesManager.wasPlayingAtExit(mContext)
        mProfile.browser.stop()
        mStations = LocalStationsFixture(mProfile.storages, mProfile.browser)
        mStation = mStations.seed(mAudio.wav(WAV_NAME)).first()
        mPlayback = JourneyPlayback(mContext)
        mPlayback.connect()
    }

    @After
    fun tearDown() {
        mPlayback.release()
        mStations.parkThePlayer()
        mProfile.finish()
        mAudio.delete()
        AppPreferencesManager.startPlayback(mContext, mWasStartPlayback)
        AppPreferencesManager.wasPlayingAtExit(mContext, mWasPlayingAtExit)
    }

    @Test
    fun theSearchKeySearchesTheSelectedTabAndClosesTheField() {
        launch { _, navigation, view ->
            view.openSearch()
            view.typeSearch(QUERY)
            view.submitSearch()

            view.awaitSearchClosed()
            view.awaitTopBarTitle(QUERY)
            val snapshot = navigation.snapshot()
            assertEquals(
                MediaId.MEDIA_ID_SEARCH_FROM_APP,
                snapshot.stacks.getValue(snapshot.selectedTab).last()
            )
        }
    }

    @Test
    fun theSearchKeyOnAnEmptyFieldDoesNothing() {
        launch { _, navigation, view ->
            val found = navigation.snapshot()
            view.openSearch()
            view.submitSearch()

            assertEquals("An empty search moved the tabs", found, navigation.snapshot())
            assertTrue("An empty search closed the field", view.isShown(MainScreenTags.SEARCH_FIELD))
            assertEquals("An empty search changed the field", "", view.searchText())
        }
    }

    @Test
    fun systemBackAndTheArrowCloseTheFieldAndAReopenedFieldIsEmpty() {
        launch { _, navigation, view ->
            val found = navigation.snapshot()
            view.openSearch()
            view.typeSearch(QUERY)
            Espresso.closeSoftKeyboard()
            Espresso.pressBack()

            view.awaitSearchClosed()
            assertEquals("System back moved the tabs", found, navigation.snapshot())

            view.openSearch()
            assertEquals("The reopened field holds text", "", view.searchText())
            view.typeSearch(QUERY)
            view.tap(MainScreenTags.SEARCH_CLOSE)

            view.awaitSearchClosed()
            assertEquals("The arrow moved the tabs", found, navigation.snapshot())

            view.openSearch()
            assertEquals("The reopened field holds text", "", view.searchText())
        }
    }

    /**
     * Back closes the player screen before the field, so the text is still there when the field
     * comes back. The keyboard stays down after the player closes: the field asks for focus again
     * and the text is read through semantics, not the keyboard.
     */
    @Test
    fun theTextOutlivesNowPlayingOpenedOverTheField() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val view = MainScreenView(mCompose)
            val navigation = JourneyNavigation(scenario, view)
            val miniPlayer = MiniPlayerView(mCompose)
            val nowPlaying = NowPlayingView(mCompose)
            selectTheStationFromMine(scenario, mCompose, mProfile, mPlayback, mStation)
            mProfile.browser.awaitPlaying()
            miniPlayer.awaitName(mStation.name)
            try {
                view.openSearch()
                view.typeSearch(QUERY)
                Espresso.closeSoftKeyboard()
                miniPlayer.tapName()
                nowPlaying.awaitShown()

                Espresso.pressBack()

                nowPlaying.awaitGone()
                view.awaitSearchOpen()
                view.awaitSearchText(QUERY)
            } finally {
                navigation.returnToRoots()
            }
        }
    }

    @Test
    fun theOpenFieldAndItsTextOutliveARecreation() {
        launch { scenario, _, view ->
            view.openSearch()
            view.typeSearch(QUERY)

            scenario.recreate()

            view.awaitSearchOpen()
            view.awaitSearchText(QUERY)
        }
    }

    /**
     * Launches the main screen and runs [case], leaving every tab at its root with the field
     * closed.
     */
    private fun launch(case: (ActivityScenario<MainActivity>, JourneyNavigation, MainScreenView) -> Unit) {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val view = MainScreenView(mCompose)
            val navigation = JourneyNavigation(scenario, view)
            view.awaitTabs(mProfile.cleanInstallTabs())
            try {
                case(scenario, navigation, view)
            } finally {
                navigation.returnToRoots()
            }
        }
    }

    private companion object {

        const val QUERY = "fixture"

        const val WAV_NAME = "journey-search.wav"
    }
}
