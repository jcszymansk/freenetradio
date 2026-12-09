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
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The decision an automatic resume acts on: whether the station the network stopped may start
 * playback again, or an app the user started while the station waited has the audio focus now.
 * Every case is a recovery state and an answer about the other app; none of them needs a network,
 * a stream or an [android.media.AudioManager].
 */
class AutomaticResumeTest {

    @Test
    fun reconnectResumesAWaitingStationWhenNoOtherAppPlays() {
        val resume = AutomaticResume(RecordingOtherAppAudio(false))

        assertEquals(ReconnectDecision.RESUME, resume.onReconnect(NetworkRecovery.AWAITING_NETWORK))
        assertEquals(
            ReconnectDecision.RESUME, resume.onReconnect(NetworkRecovery.PAUSED_BY_NETWORK_POLICY)
        )
    }

    @Test
    fun reconnectYieldsToAnotherAppPlaying() {
        val resume = AutomaticResume(RecordingOtherAppAudio(true))
        val states = listOf(
            NetworkRecovery.AWAITING_NETWORK, NetworkRecovery.PAUSED_BY_NETWORK_POLICY
        )

        for (state in states) {
            val decision = resume.onReconnect(state)
            assertEquals("from $state", ReconnectDecision.YIELD_TO_OTHER_APP, decision)
            assertEquals(
                "after yielding from $state",
                ReconnectDecision.NOTHING_TO_RESUME,
                resume.onReconnect(state.onStopRequested())
            )
        }
    }

    @Test
    fun reconnectWithNothingToResumeDoesNotAskAboutOtherApps() {
        val otherApp = RecordingOtherAppAudio(true)
        val resume = AutomaticResume(otherApp)

        assertEquals(ReconnectDecision.NOTHING_TO_RESUME, resume.onReconnect(NetworkRecovery.IDLE))
        assertEquals(0, otherApp.mCallCount)
    }

    @Test
    fun dueRetryRetriesWhenNoOtherAppPlays() {
        val resume = AutomaticResume(RecordingOtherAppAudio(false))

        assertEquals(
            StreamRetryDecision.RETRY,
            resume.onStreamRetryDue(
                NetworkRecovery.AWAITING_NETWORK,
                Player.STATE_IDLE,
                RecordingPolicy(false)
            )
        )
    }

    @Test
    fun dueRetryYieldsToAnotherAppPlaying() {
        val resume = AutomaticResume(RecordingOtherAppAudio(true))
        val policy = RecordingPolicy(false)

        val decision = resume.onStreamRetryDue(
            NetworkRecovery.AWAITING_NETWORK, Player.STATE_IDLE, policy
        )
        assertEquals(StreamRetryDecision.YIELD_TO_OTHER_APP, decision)

        val recovered = NetworkRecovery.AWAITING_NETWORK.onStopRequested()
        assertEquals(
            StreamRetryDecision.NOT_NEEDED,
            resume.onStreamRetryDue(recovered, Player.STATE_IDLE, policy)
        )
        assertEquals(ReconnectDecision.NOTHING_TO_RESUME, resume.onReconnect(recovered))
    }

    @Test
    fun dueRetryIsNotNeededOutsideAwaitingNetwork() {
        val otherApp = RecordingOtherAppAudio(false)
        val resume = AutomaticResume(otherApp)

        for (state in listOf(NetworkRecovery.IDLE, NetworkRecovery.PAUSED_BY_NETWORK_POLICY)) {
            val policy = RecordingPolicy(true)
            val decision = resume.onStreamRetryDue(state, Player.STATE_IDLE, policy)
            assertEquals("from $state", StreamRetryDecision.NOT_NEEDED, decision)
            assertEquals("policy asked from $state", 0, policy.mCallCount)
        }
        assertEquals(0, otherApp.mCallCount)
    }

    @Test
    fun dueRetryIsNotNeededWhileThePlayerIsNotIdle() {
        val resume = AutomaticResume(RecordingOtherAppAudio(false))

        for (state in listOf(Player.STATE_BUFFERING, Player.STATE_READY, Player.STATE_ENDED)) {
            val decision = resume.onStreamRetryDue(
                NetworkRecovery.AWAITING_NETWORK, state, RecordingPolicy(false)
            )
            assertEquals("in state $state", StreamRetryDecision.NOT_NEEDED, decision)
        }
    }

    @Test
    fun blockedRetryDoesNotAskAboutOtherApps() {
        val otherApp = RecordingOtherAppAudio(true)
        val resume = AutomaticResume(otherApp)

        val decision = resume.onStreamRetryDue(
            NetworkRecovery.AWAITING_NETWORK, Player.STATE_IDLE, RecordingPolicy(true)
        )

        assertEquals(StreamRetryDecision.BLOCKED_BY_POLICY, decision)
        assertEquals(0, otherApp.mCallCount)
    }

    @Test
    fun focusLossDuringABufferingRetryLeavesNothingToResume() {
        val otherApp = RecordingOtherAppAudio(false)
        val resume = AutomaticResume(otherApp)
        val recovered = NetworkRecovery.AWAITING_NETWORK.onPlayWhenReadyChanged(
            false, Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS
        )

        assertEquals(ReconnectDecision.NOTHING_TO_RESUME, resume.onReconnect(recovered))
        assertEquals(
            StreamRetryDecision.NOT_NEEDED,
            resume.onStreamRetryDue(recovered, Player.STATE_IDLE, RecordingPolicy(false))
        )
        assertEquals(0, otherApp.mCallCount)
    }
}

/**
 * An [OtherAppAudio] with a fixed answer that counts the questions.
 */
private class RecordingOtherAppAudio(private val mIsPlaying: Boolean) : OtherAppAudio {

    var mCallCount = 0
        private set

    override fun isPlaying(): Boolean {
        mCallCount++
        return mIsPlaying
    }
}

/**
 * A mobile-network policy with a fixed answer that counts the questions.
 */
private class RecordingPolicy(private val mBlocks: Boolean) : () -> Boolean {

    var mCallCount = 0
        private set

    override fun invoke(): Boolean {
        mCallCount++
        return mBlocks
    }
}
