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

package com.yuriy.openradio.shared.service.player

import androidx.media3.common.Player

/**
 * Decides whether an automatic resume may start playback again, or whether an app the user started
 * while the station waited for the network has the audio focus now.
 *
 * It asks [OtherAppAudio] only once every cheaper answer says the resume is otherwise due, so a
 * station with nothing to resume and a retry the mobile-network policy blocks never ask.
 *
 * @param mOtherAppAudio Whether an app other than this one is playing audio now.
 */
class AutomaticResume(private val mOtherAppAudio: OtherAppAudio) {

    /**
     * Decides whether a regained network connection should start the waiting station again.
     *
     * @param recovery The player's recovery state.
     */
    fun onReconnect(recovery: NetworkRecovery): ReconnectDecision {
        if (recovery.resumesOnReconnect.not()) {
            return ReconnectDecision.NOTHING_TO_RESUME
        }
        if (mOtherAppAudio.isPlaying()) {
            return ReconnectDecision.YIELD_TO_OTHER_APP
        }
        return ReconnectDecision.RESUME
    }

    /**
     * Decides whether a retry of a stream the network stopped should prepare the stream again.
     *
     * The checks run in the order the player used before this decision existed: the retry is due at
     * all, then the mobile-network policy, so a blocked retry still becomes a policy pause, and
     * only then the other app.
     *
     * @param recovery The player's recovery state.
     * @param playbackState The player's [Player.State].
     * @param isPlaybackBlocked What the mobile-network policy answers now.
     */
    fun onStreamRetryDue(
        recovery: NetworkRecovery,
        @Player.State playbackState: Int,
        isPlaybackBlocked: () -> Boolean
    ): StreamRetryDecision {
        if (recovery != NetworkRecovery.AWAITING_NETWORK || playbackState != Player.STATE_IDLE) {
            return StreamRetryDecision.NOT_NEEDED
        }
        if (isPlaybackBlocked()) {
            return StreamRetryDecision.BLOCKED_BY_POLICY
        }
        if (mOtherAppAudio.isPlaying()) {
            return StreamRetryDecision.YIELD_TO_OTHER_APP
        }
        return StreamRetryDecision.RETRY
    }
}

/**
 * What a regained network connection should do with the station the network stopped.
 */
enum class ReconnectDecision {

    /**
     * The network stopped no station the user wanted playing, so there is nothing to resume.
     */
    NOTHING_TO_RESUME,

    /**
     * Another app plays audio, so the station stays stopped: the caller ends recovery with
     * [NetworkRecovery.onStopRequested] and leaves the player stopped.
     */
    YIELD_TO_OTHER_APP,

    /**
     * Nothing else plays, so the caller resumes the station as it does after any reconnect.
     */
    RESUME,
}

/**
 * What a due retry of a stream the network stopped should do.
 */
enum class StreamRetryDecision {

    /**
     * No retry is due: either nothing awaits the network, or the stream is no longer idle.
     */
    NOT_NEEDED,

    /**
     * The mobile-network policy forbids playback, so the retry becomes a policy pause.
     */
    BLOCKED_BY_POLICY,

    /**
     * Another app plays audio, so the stream retry gives the station up: the caller ends recovery
     * with [NetworkRecovery.onStopRequested] and leaves the player stopped.
     */
    YIELD_TO_OTHER_APP,

    /**
     * Nothing else plays, so the caller prepares the stream again.
     */
    RETRY,
}
