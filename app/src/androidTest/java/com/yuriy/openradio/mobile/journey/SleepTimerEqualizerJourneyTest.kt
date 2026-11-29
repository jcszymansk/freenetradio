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
import android.text.format.DateFormat
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.media3.common.util.UnstableApi
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yuriy.openradio.mobile.view.activity.MainActivity
import com.yuriy.openradio.mobile.view.main.MainScreenTags
import com.yuriy.openradio.mobile.view.main.NowPlayingTags
import com.yuriy.openradio.mobile.view.main.PlayerMenuItem
import com.yuriy.openradio.mobile.view.settings.SettingsTags
import com.yuriy.openradio.shared.dependencies.DependencyRegistryCommon
import com.yuriy.openradio.shared.dependencies.SleepTimerModelDependency
import com.yuriy.openradio.shared.model.eq.EqualizerState
import com.yuriy.openradio.shared.model.storage.AppPreferencesManager
import com.yuriy.openradio.shared.model.storage.EqualizerStorage
import com.yuriy.openradio.shared.model.timer.SleepTimerModel
import com.yuriy.openradio.shared.model.translation.EqualizerJsonStateSerializer
import com.yuriy.openradio.shared.presenter.screen.Destination
import com.yuriy.openradio.shared.presenter.timer.TimerPicker
import com.yuriy.openradio.shared.service.LocalAudioFixture
import com.yuriy.openradio.shared.service.LocalStationsFixture
import com.yuriy.openradio.testing.onMainThread
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.lang.ref.WeakReference
import java.util.Calendar
import java.util.Date

/**
 * The sleep timer and equaliser screens on an offline, cleared device: opening them from both
 * overflows, arming and disarming the timer by leaving, rotations, and the equaliser with and
 * without a stored state, which the test stores itself because the profile empties it.
 */
@UnstableApi
@RunWith(AndroidJUnit4::class)
class SleepTimerEqualizerJourneyTest {

    @get:Rule
    val mStack = BrowseStacksRule()

    @get:Rule
    val mCompose = createEmptyComposeRule()

    private lateinit var mContext: Context
    private lateinit var mProfile: JourneyProfile
    private lateinit var mTimer: SleepTimerModel
    private lateinit var mEqualizerStorage: EqualizerStorage
    private var mFoundEqualizerState = ""

    @Before
    fun setUp() {
        mContext = InstrumentationRegistry.getInstrumentation().targetContext
        mProfile = JourneyProfile(mContext)
        mProfile.start()
        mTimer = registrySleepTimer()
        mEqualizerStorage = EqualizerStorage(WeakReference(mContext))
        mFoundEqualizerState = mEqualizerStorage.loadEqualizerState()
    }

    /** Leaves no timer armed and the equaliser state as this test found it. */
    @After
    fun tearDown() {
        onMainThread { mTimer.setEnabled(false) }
        mEqualizerStorage.saveEqualizerState(mFoundEqualizerState)
        mProfile.finish()
    }

    @Test
    fun bothScreensOpenFromTheMainOverflowAndBackReturnsToTheMainScreen() {
        launch { _, settings ->
            settings.openSleepTimerFromOverflow()
            settings.systemBack(MainScreenTags.TABS)
            settings.openSleepTimerFromOverflow()
            settings.back(MainScreenTags.TABS)
            settings.openEqualizerFromOverflow()
            settings.systemBack(MainScreenTags.TABS)
            settings.openEqualizerFromOverflow()
            settings.back(MainScreenTags.TABS)

            assertEquals(emptyList<Destination>(), onMainThread { registrySettings().screens.snapshot() })
        }
    }

    @Test
    fun bothScreensOpenFromNowPlayingAndBackReturnsToNowPlaying() {
        val audio = LocalAudioFixture(mContext)
        val wasStartPlayback = AppPreferencesManager.startPlayback(mContext)
        val wasPlayingAtExit = AppPreferencesManager.wasPlayingAtExit(mContext)
        mProfile.browser.stop()
        val stations = LocalStationsFixture(mProfile.storages, mProfile.browser)
        val playback = JourneyPlayback(mContext)
        try {
            val station = stations.seed(audio.wav(WAV_NAME)).first()
            playback.connect()
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val miniPlayer = MiniPlayerView(mCompose)
                val nowPlaying = NowPlayingView(mCompose)
                val settings = SettingsView(mCompose)
                val navigation = JourneyNavigation(scenario, MainScreenView(mCompose))
                try {
                    selectTheStationFromMine(scenario, mCompose, mProfile, playback, station)
                    mProfile.browser.awaitPlaying()
                    miniPlayer.awaitName(station.name)
                    miniPlayer.tapName()
                    nowPlaying.awaitShown()

                    nowPlaying.choose(PlayerMenuItem.SLEEP_TIMER)
                    settings.await(SettingsTags.SLEEP_TIMER_SCREEN)
                    settings.systemBack(NowPlayingTags.SCREEN)

                    nowPlaying.choose(PlayerMenuItem.EQUALIZER)
                    settings.await(SettingsTags.EQUALIZER_SCREEN)
                    settings.back(NowPlayingTags.SCREEN)

                    nowPlaying.tapClose()
                    nowPlaying.awaitGone()
                } finally {
                    navigation.returnToRoots()
                }
            }
        } finally {
            playback.release()
            stations.parkThePlayer()
            audio.delete()
            AppPreferencesManager.startPlayback(mContext, wasStartPlayback)
            AppPreferencesManager.wasPlayingAtExit(mContext, wasPlayingAtExit)
        }
    }

    @Test
    fun switchingTheTimerOffAndLeavingStoresItAsOff() {
        onMainThread {
            mTimer.setEnabled(true)
            assertTrue(mTimer.updateTimer(System.currentTimeMillis() + HOUR_MILLIS, true))
        }
        launch { _, settings ->
            settings.openSleepTimerFromOverflow()
            assertTrue(settings.isOn(SettingsTags.SLEEP_TIMER_SWITCH))

            settings.click(SettingsTags.SLEEP_TIMER_SWITCH)
            assertFalse(settings.isOn(SettingsTags.SLEEP_TIMER_SWITCH))
            settings.systemBack(MainScreenTags.TABS)
        }

        assertFalse(mProfile.storages.sleepTimer.loadEnabled())
    }

    @Test
    fun pickingAFutureDateAndTimeAndLeavingArmsTheTimer() {
        val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 1) }
        val expected = (tomorrow.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        launch { _, settings ->
            settings.openSleepTimerFromOverflow()
            settings.click(SettingsTags.SLEEP_TIMER_SWITCH)
            settings.await(SettingsTags.SLEEP_TIMER_DATE)

            settings.click(SettingsTags.SLEEP_TIMER_DATE)
            PlatformPickers.setDate(
                tomorrow.get(Calendar.YEAR),
                tomorrow.get(Calendar.MONTH),
                tomorrow.get(Calendar.DAY_OF_MONTH),
            )
            settings.click(SettingsTags.SLEEP_TIMER_TIME)
            PlatformPickers.setTime(12, 0)
            settings.assertValue(SettingsTags.SLEEP_TIMER_TIME, DateFormat.getTimeFormat(mContext).format(Date(expected)))

            settings.systemBack(MainScreenTags.TABS)
        }

        assertTrue(mProfile.storages.sleepTimer.loadEnabled())
        assertEquals(expected, mProfile.storages.sleepTimer.loadDate().time)
    }

    @Test
    fun aRotationWithTheSleepTimerScreenUpArmsNothing() {
        launch { scenario, settings ->
            settings.openSleepTimerFromOverflow()
            settings.click(SettingsTags.SLEEP_TIMER_SWITCH)

            scenario.recreate()

            settings.await(SettingsTags.SLEEP_TIMER_SCREEN)
            assertTrue(settings.isOn(SettingsTags.SLEEP_TIMER_SWITCH))
            assertFalse("A rotation stored a sleep time", storedSleepTime())
            assertTrue("A rotation turned the stored timer off", mProfile.storages.sleepTimer.loadEnabled())

            settings.click(SettingsTags.SLEEP_TIMER_SWITCH)
            settings.systemBack(MainScreenTags.TABS)
        }
    }

    @Test
    fun aRotationWithAPickerOpenShowsThePickerAgain() {
        launch { scenario, settings ->
            settings.openSleepTimerFromOverflow()
            settings.click(SettingsTags.SLEEP_TIMER_SWITCH)
            settings.click(SettingsTags.SLEEP_TIMER_TIME)
            PlatformPickers.assertTimePickerShown()

            scenario.recreate()

            settings.await(SettingsTags.SLEEP_TIMER_SCREEN)
            PlatformPickers.assertTimePickerShown()
            assertEquals(TimerPicker.TIME, onMainThread { registrySettings().sleepTimer.state.value.picker })

            PlatformPickers.cancel()
            mCompose.waitUntil(TIMEOUT_MILLIS) {
                onMainThread { registrySettings().sleepTimer.state.value.picker } == TimerPicker.NONE
            }
            settings.click(SettingsTags.SLEEP_TIMER_SWITCH)
            settings.systemBack(MainScreenTags.TABS)
        }
    }

    @Test
    fun withoutAnEqualizerStateTheScreenSaysItIsNotAvailable() {
        mEqualizerStorage.saveEqualizerState("")

        launch { _, settings ->
            settings.openEqualizerFromOverflow()
            settings.await(SettingsTags.EQUALIZER_NOT_AVAILABLE)
            assertFalse(settings.isShown(SettingsTags.CHOICE_LIST))

            settings.back(MainScreenTags.TABS)
        }
    }

    @Test
    fun withAnEqualizerStateTheScreenShowsThePresetsAndTheBands() {
        mEqualizerStorage.saveEqualizerState(EqualizerJsonStateSerializer().serialize(journeyEqualizerState()))

        launch { _, settings ->
            settings.openEqualizerFromOverflow()
            assertTrue(settings.isChosen(SettingsTags.presetKey(1)))
            assertFalse(settings.isChosen(SettingsTags.presetKey(0)))

            settings.scrollChoiceListTo(SettingsTags.EQUALIZER_BANDS)
            settings.assertTableShows(SettingsTags.EQUALIZER_BANDS, "60 HZ")
            settings.assertTableShows(SettingsTags.EQUALIZER_BANDS, "+3.0 dB")
            settings.assertTableShows(SettingsTags.EQUALIZER_BANDS, "14000 HZ")
            settings.assertTableShows(SettingsTags.EQUALIZER_BANDS, "-1.5 dB")

            settings.back(MainScreenTags.TABS)
        }
    }

    private fun launch(case: (ActivityScenario<MainActivity>, SettingsView) -> Unit) {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            MainScreenView(mCompose).awaitTabs(mProfile.cleanInstallTabs())
            case(scenario, SettingsView(mCompose))
        }
    }

    /** Whether the sleep timer's preference file holds a time; its key is `SleepTimerStorage.TIME`. */
    private fun storedSleepTime(): Boolean =
        mContext.getSharedPreferences(SLEEP_TIMER_FILE, Context.MODE_PRIVATE).contains(SLEEP_TIMER_TIME_KEY)

    private fun registrySleepTimer(): SleepTimerModel {
        lateinit var found: SleepTimerModel
        DependencyRegistryCommon.injectSleepTimerModel(object : SleepTimerModelDependency {
            override fun configureWith(sleepTimerModel: SleepTimerModel) {
                found = sleepTimerModel
            }
        })
        return found
    }

    /** Three presets with the second selected and two bands, one above and one below zero. */
    private fun journeyEqualizerState(): EqualizerState = EqualizerState().apply {
        presets = listOf("Normal", "Jazz", "Rock")
        currentPreset = 1
        numOfBands = 2
        centerFrequencies = intArrayOf(60_000, 14_000_000)
        bandLevels = shortArrayOf(300, -150)
        bandLevelRange = shortArrayOf(-1500, 1500)
    }

    private companion object {
        const val TIMEOUT_MILLIS = 10_000L
        const val HOUR_MILLIS = 3_600_000L
        const val WAV_NAME = "journey-sleep-timer.wav"
        const val SLEEP_TIMER_FILE = "SleepTimerStorage"
        const val SLEEP_TIMER_TIME_KEY = "TIME"
    }
}
