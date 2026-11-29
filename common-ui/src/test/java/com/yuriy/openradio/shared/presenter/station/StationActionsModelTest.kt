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
import com.yuriy.openradio.shared.model.media.MediaId
import com.yuriy.openradio.shared.presenter.main.BrowseReload
import com.yuriy.openradio.shared.presenter.main.MoveTarget
import com.yuriy.openradio.shared.service.OpenRadioService
import com.yuriy.openradio.shared.service.OpenRadioStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The scope is [Dispatchers.Unconfined], so every command a call launches has been sent by the
 * time the call returns, because the fakes never suspend.
 */
class StationActionsModelTest {

    private val mEvents = mutableListOf<String>()
    private val mManager = FakeStationManager()
    private val mCommander = LoggingCommander(mEvents)
    private val mReload = BrowseReload { mEvents += "reload" }
    private val mScope = CoroutineScope(Dispatchers.Unconfined)
    private val mModel = StationActionsModel(
        ContextWrapper(null),
        mManager,
        mCommander,
        mReload,
        mScope,
    )

    @After
    fun tearDown() {
        mScope.cancel()
    }

    @Test
    fun aMoveSendsTheNewPositionAndThenReloads() {
        mModel.move(MoveTarget("s2", MINE, 2))

        assertEquals(
            listOf("send " + OpenRadioService.CMD_UPDATE_SORT_IDS, "reload"),
            mEvents,
        )
        val sent = mCommander.sent.single()
        assertEquals(OpenRadioService.CMD_UPDATE_SORT_IDS, sent.command)
        assertEquals("s2", sent.parameters.getString(OpenRadioStore.EXTRA_KEY_MEDIA_IDS))
        assertEquals(2, sent.parameters.getInt(OpenRadioStore.EXTRA_KEY_SORT_IDS))
        assertEquals(MINE, sent.parameters.getString(OpenRadioStore.EXTRA_KEY_MEDIA_ID))
    }

    @Test
    fun aMoveInFavoritesNamesTheFavoritesNode() {
        mModel.move(MoveTarget("x", FAV, 0))

        val sent = mCommander.sent.single()
        assertEquals(0, sent.parameters.getInt(OpenRadioStore.EXTRA_KEY_SORT_IDS))
        assertEquals(FAV, sent.parameters.getString(OpenRadioStore.EXTRA_KEY_MEDIA_ID))
    }

    @Test
    fun askingToRemoveHoldsTheRemovalAndDoesNothingElse() {
        mModel.askRemove("s1", "Jazz FM")

        assertEquals(Removal("s1", "Jazz FM"), mModel.state.value.removal)
        assertTrue(mManager.removals.isEmpty())
        assertTrue(mEvents.isEmpty())
    }

    @Test
    fun cancellingClearsTheRemovalAndRemovesNothing() {
        mModel.askRemove("s1", "Jazz FM")
        mModel.cancelRemove()

        assertNull(mModel.state.value.removal)
        assertTrue(mManager.removals.isEmpty())
        assertTrue(mEvents.isEmpty())
    }

    @Test
    fun confirmingRemovesTheStationAndOnItsAnswerUpdatesTheBrowseTree() {
        mModel.askRemove("s1", "Jazz FM")
        mModel.confirmRemove()

        assertNull(mModel.state.value.removal)
        assertEquals(listOf<String?>("s1"), mManager.removals)
        assertTrue("Nothing is refreshed before the removal answers", mEvents.isEmpty())

        mManager.answerRemoval()

        assertEquals(listOf("send " + OpenRadioService.CMD_UPDATE_TREE), mEvents)
    }

    @Test
    fun confirmingWithNothingAskedRemovesNothing() {
        mModel.confirmRemove()

        assertTrue(mManager.removals.isEmpty())
        assertTrue(mEvents.isEmpty())
    }

    private companion object {

        private const val MINE = MediaId.MEDIA_ID_LOCAL_RADIO_STATIONS_LIST
        private const val FAV = MediaId.MEDIA_ID_FAVORITES_LIST
    }
}
