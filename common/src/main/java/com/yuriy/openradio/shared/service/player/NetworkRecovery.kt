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
 * Whether a regained network connection should start playback again.
 *
 * Only a station the network stopped while the user wanted it playing is resumed. The network
 * stops a station in two ways: the stream fails because the connection went away, or the
 * mobile-network policy pauses it because the connection that remains may not be used. Each event
 * returns the state that follows it, so the player keeps a single value and every transition is
 * visible here rather than spread over its callbacks.
 *
 * ```
 *                network lost while play is requested
 *         +-----------------------------------------------------+
 *         |                                                     v
 *       IDLE <------------------------------------------ AWAITING_NETWORK
 *       ^  |   playback ready, stop requested, or network      |    ^
 *       |  |   lost while play is not requested                |    |
 *       |  |                                                   |    |
 *       |  | policy pause while               policy pause while    |
 *       |  | play is requested                play is requested     |
 *       |  v                                                   |    |
 *       |  PAUSED_BY_NETWORK_POLICY <--------------------------+    |
 *       |           |   |                                          |
 *       +-----------+   +------------------------------------------+
 *   play requested, playback ready,         network lost while play
 *   stop requested, or network lost         is requested
 *   while play is not requested
 * ```
 *
 * The policy pauses the player itself, so while it holds the station paused, play is not
 * requested because of the policy and not because of the user. The policy also stops the player,
 * so the stream neither becomes ready nor fails until someone prepares it again; whoever does
 * has taken the station over, and a ready stream or a network failure after that is theirs. A
 * permanent loss of the audio focus counts as a stop, and a transient one is no event here.
 *
 * The service stops the player too, when it could not read a station's stream, while it finds
 * the one to play in its place: a playlist the station url names, or the next stream that
 * playlist named. That stop is no event here: the user still wants the station, and a policy
 * pause that lands before the replacement starts has to resume it like any other.
 */
enum class NetworkRecovery {

    /**
     * Nothing to resume: playback is fine, or whoever stopped it was not the network.
     */
    IDLE,

    /**
     * The stream failed because the network went away while the user wanted the station playing,
     * and nothing has stopped it since.
     */
    AWAITING_NETWORK,

    /**
     * The mobile-network policy paused a station the user wanted playing, and nothing has played
     * or stopped it since.
     */
    PAUSED_BY_NETWORK_POLICY;

    /**
     * Whether a network-connected event should start playback again.
     */
    val resumesOnReconnect: Boolean
        get() = this != IDLE

    /**
     * The stream failed because the network went away.
     *
     * @param isPlayRequested Whether the player was asked to play when the stream failed. A stream
     * that fails while paused still loads, and the network taking it away must not turn the
     * user's pause into playback once it comes back.
     */
    fun onNetworkLost(isPlayRequested: Boolean): NetworkRecovery {
        return if (isPlayRequested) AWAITING_NETWORK else IDLE
    }

    /**
     * The mobile-network policy paused playback because the current network may not be used.
     *
     * @param isPlayRequested Whether the player was asked to play when the policy paused it. A
     * station the user had paused stays as it was, and so does a station a policy pause has
     * already paused, which no longer requests play when the policy reports again.
     */
    fun onPolicyPause(isPlayRequested: Boolean): NetworkRecovery {
        return if (isPlayRequested) PAUSED_BY_NETWORK_POLICY else this
    }

    /**
     * The player was asked to play, which ends a pause the policy held: by a reconnect resuming
     * it, or by the user taking over. A stream that is still waiting for the network keeps
     * waiting until it is ready.
     */
    fun onPlayRequested(): NetworkRecovery {
        return if (this == PAUSED_BY_NETWORK_POLICY) IDLE else this
    }

    /**
     * The stream reached a ready state, which leaves nothing for a reconnect to restore.
     */
    fun onPlaybackReady(): NetworkRecovery {
        return IDLE
    }

    /**
     * Something other than the network paused or stopped playback, which a reconnect must respect.
     */
    fun onStopRequested(): NetworkRecovery {
        return IDLE
    }

    /**
     * The player changed playWhenReady itself.
     *
     * A permanent loss of the audio focus means the user started another app, which a reconnect
     * must respect as it respects a stop. A transient loss never changes playWhenReady, and the
     * player's own pause, stop and setPlayWhenReady(false) already end recovery, so any other
     * reason leaves the state as it was.
     *
     * @param playWhenReady The player's new playWhenReady.
     * @param reason The [Player.PlayWhenReadyChangeReason] the player reported.
     */
    fun onPlayWhenReadyChanged(
        playWhenReady: Boolean,
        @Player.PlayWhenReadyChangeReason reason: Int
    ): NetworkRecovery {
        if (playWhenReady) {
            return onPlayRequested()
        }
        if (reason == Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS) {
            return onStopRequested()
        }
        return this
    }

    companion object {

        /**
         * Whether a stream is meant to be playing. playWhenReady alone does not say so: the player
         * starts with it set, and neither a stop nor a failed stream clears it, so a station that
         * was stopped, never started, or rejected would otherwise count as playing. A stream is
         * meant to be playing while it is loading or ready, and also while the service has stopped
         * the player to find a stream to replace one it could not read, which it starts once it
         * has one.
         *
         * @param playWhenReady The player's playWhenReady.
         * @param playbackState The player's [Player.State].
         * @param isAwaitingStream Whether the player was stopped for a replacement stream and has
         * not been prepared, stopped or paused since.
         */
        fun isStreamPlayRequested(
            playWhenReady: Boolean,
            @Player.State playbackState: Int,
            isAwaitingStream: Boolean
        ): Boolean {
            if (playWhenReady.not()) {
                return false
            }
            return isAwaitingStream
                    || playbackState == Player.STATE_BUFFERING
                    || playbackState == Player.STATE_READY
        }
    }
}
