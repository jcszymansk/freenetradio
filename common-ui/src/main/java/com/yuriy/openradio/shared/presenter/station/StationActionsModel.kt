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
import com.yuriy.openradio.shared.model.updateBrowseTree
import com.yuriy.openradio.shared.presenter.main.BrowseReload
import com.yuriy.openradio.shared.presenter.main.MoveTarget
import com.yuriy.openradio.shared.service.OpenRadioService
import com.yuriy.openradio.shared.service.OpenRadioStore
import com.yuriy.openradio.shared.utils.AppLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * A station the holder waits to remove: its media id and the name the confirmation shows.
 */
data class Removal(val mediaId: String, val name: String)

/**
 * What the holder shows: the removal it waits for a confirmation of, when there is one.
 */
data class StationActionsState(val removal: Removal? = null)

/**
 * A station row's menu actions other than Edit: the moves and the remove confirmation (REQ-004,
 * REQ-005).
 *
 * The registry builds it once, so a pending removal outlives an activity recreation. Its public
 * API holds no View, Activity or Compose type, and the context only reaches
 * [RadioStationManagerLayer]: the context is a constructor argument and no public method takes
 * one (plan decision 4).
 *
 * @param mContext the context handed to [RadioStationManagerLayer] when a station is removed.
 * @param mManager removes the station once the pending removal is confirmed.
 * @param mCommander sends the commands that reorder the stations and update the browse tree.
 * @param mReload asks the screen to reload the node it shows after a move.
 * @param mScope runs the launched commands and reloads; the main thread's scope in production.
 */
@MainThread
class StationActionsModel(
    private val mContext: Context,
    private val mManager: RadioStationManagerLayer,
    private val mCommander: ServiceCommander,
    private val mReload: BrowseReload,
    private val mScope: CoroutineScope,
) {

    private val mState = MutableStateFlow(StationActionsState())

    /** What the holder shows: the removal waiting for a confirmation, if any. */
    val state: StateFlow<StationActionsState> = mState.asStateFlow()

    /**
     * Moves the station [target] names to its new position, then reloads the node the screen
     * shows.
     */
    fun move(target: MoveTarget) {
        val parameters = OpenRadioStore.makeUpdateSortIdsBundle(
            target.mediaId,
            target.position,
            target.parentId,
        )
        mScope.launch {
            mCommander.sendCommand(OpenRadioService.CMD_UPDATE_SORT_IDS, parameters)
            mReload.reload()
        }
    }

    /** Holds the removal of [mediaId], shown as [name], until it is confirmed or cancelled. */
    fun askRemove(mediaId: String, name: String) {
        mState.value = StationActionsState(Removal(mediaId, name))
    }

    /** Drops the held removal without removing anything. */
    fun cancelRemove() {
        mState.value = StationActionsState()
    }

    /**
     * Removes the held station and, once the manager answers, updates the browse tree. A
     * confirmation with nothing asked removes nothing.
     */
    fun confirmRemove() {
        val removal = mState.value.removal
        if (removal == null) {
            AppLogger.w("$TAG remove confirmed with nothing asked")
            return
        }
        mState.value = StationActionsState()
        mManager.removeRadioStation(mContext, removal.mediaId) {
            mScope.launch {
                mCommander.updateBrowseTree()
            }
        }
    }

    private companion object {

        private const val TAG = "StationActions"
    }
}
