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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The decision a network-connected event acts on: whether the station that stopped is one the
 * network, rather than the user, stopped. Every case is a sequence of player events; none of them
 * needs a network or a stream.
 */
class NetworkRecoveryTest {

    @Test
    fun freshPlayerDoesNotResumeOnReconnect() {
        assertFalse(NetworkRecovery.IDLE.resumesOnReconnect)
    }

    @Test
    fun stationStoppedByTheNetworkResumesOnReconnect() {
        val recovery = NetworkRecovery.IDLE.onNetworkLost(isPlayRequested = true)

        assertEquals(NetworkRecovery.AWAITING_NETWORK, recovery)
        assertTrue(recovery.resumesOnReconnect)
    }

    @Test
    fun repeatedNetworkFailureKeepsWaitingForTheNetwork() {
        val recovery = NetworkRecovery.IDLE
            .onNetworkLost(isPlayRequested = true)
            .onNetworkLost(isPlayRequested = true)

        assertTrue(recovery.resumesOnReconnect)
    }

    @Test
    fun networkFailureWhilePausedDoesNotResumeOnReconnect() {
        val recovery = NetworkRecovery.IDLE.onNetworkLost(isPlayRequested = false)

        assertFalse(recovery.resumesOnReconnect)
    }

    @Test
    fun networkFailureAfterUserPausedForgetsAnEarlierNetworkStop() {
        val recovery = NetworkRecovery.IDLE
            .onNetworkLost(isPlayRequested = true)
            .onNetworkLost(isPlayRequested = false)

        assertFalse(recovery.resumesOnReconnect)
    }

    @Test
    fun recoveredPlaybackDoesNotResumeOnALaterReconnect() {
        val recovery = NetworkRecovery.IDLE
            .onNetworkLost(isPlayRequested = true)
            .onPlaybackReady()

        assertEquals(NetworkRecovery.IDLE, recovery)
        assertFalse(recovery.resumesOnReconnect)
    }

    @Test
    fun userStopAfterNetworkLossDoesNotResumeOnReconnect() {
        val recovery = NetworkRecovery.IDLE
            .onNetworkLost(isPlayRequested = true)
            .onStopRequested()

        assertFalse(recovery.resumesOnReconnect)
    }

    @Test
    fun userStopOfAHealthyStationDoesNotResumeOnReconnect() {
        val recovery = NetworkRecovery.IDLE
            .onPlaybackReady()
            .onStopRequested()

        assertFalse(recovery.resumesOnReconnect)
    }

    @Test
    fun secondOutageAfterRecoveryResumesAgain() {
        val recovery = NetworkRecovery.IDLE
            .onNetworkLost(isPlayRequested = true)
            .onPlaybackReady()
            .onNetworkLost(isPlayRequested = true)

        assertTrue(recovery.resumesOnReconnect)
    }

    @Test
    fun readyStateWithoutAnOutageStaysIdle() {
        assertEquals(NetworkRecovery.IDLE, NetworkRecovery.IDLE.onPlaybackReady())
    }

    @Test
    fun stopRequestedWithoutAnOutageStaysIdle() {
        assertEquals(NetworkRecovery.IDLE, NetworkRecovery.IDLE.onStopRequested())
    }

    @Test
    fun playingStationPausedByThePolicyResumesOnReconnect() {
        val recovery = NetworkRecovery.IDLE.onPolicyPause(isPlayRequested = true)

        assertEquals(NetworkRecovery.PAUSED_BY_NETWORK_POLICY, recovery)
        assertTrue(recovery.resumesOnReconnect)
    }

    @Test
    fun stationTheUserPausedStaysPausedAfterAPolicyPause() {
        val recovery = NetworkRecovery.IDLE
            .onStopRequested()
            .onPolicyPause(isPlayRequested = false)

        assertEquals(NetworkRecovery.IDLE, recovery)
        assertFalse(recovery.resumesOnReconnect)
    }

    @Test
    fun repeatedPolicyPauseKeepsWaitingForAUsableNetwork() {
        val recovery = NetworkRecovery.IDLE
            .onPolicyPause(isPlayRequested = true)
            .onPolicyPause(isPlayRequested = false)

        assertEquals(NetworkRecovery.PAUSED_BY_NETWORK_POLICY, recovery)
        assertTrue(recovery.resumesOnReconnect)
    }

    @Test
    fun policyPauseOfAStationWaitingForTheNetworkKeepsItWaiting() {
        val recovery = NetworkRecovery.IDLE
            .onNetworkLost(isPlayRequested = true)
            .onPolicyPause(isPlayRequested = true)

        assertTrue(recovery.resumesOnReconnect)
    }

    @Test
    fun policyPauseWithoutPlayLeavesAStationWaitingForTheNetworkWaiting() {
        val recovery = NetworkRecovery.AWAITING_NETWORK.onPolicyPause(isPlayRequested = false)

        assertEquals(NetworkRecovery.AWAITING_NETWORK, recovery)
    }

    @Test
    fun streamPreparedAgainAfterAPolicyPauseNoLongerResumesOnReconnect() {
        val recovery = NetworkRecovery.IDLE
            .onPolicyPause(isPlayRequested = true)
            .onPlaybackReady()

        assertEquals(NetworkRecovery.IDLE, recovery)
        assertFalse(recovery.resumesOnReconnect)
    }

    @Test
    fun pausedStreamPreparedAgainAfterAPolicyPauseThatFailsDoesNotResumeOnReconnect() {
        val recovery = NetworkRecovery.IDLE
            .onPolicyPause(isPlayRequested = true)
            .onNetworkLost(isPlayRequested = false)

        assertEquals(NetworkRecovery.IDLE, recovery)
        assertFalse(recovery.resumesOnReconnect)
    }

    @Test
    fun playingStreamThatFailsAfterAPolicyPauseWaitsForTheNetwork() {
        val recovery = NetworkRecovery.IDLE
            .onPolicyPause(isPlayRequested = true)
            .onNetworkLost(isPlayRequested = true)

        assertEquals(NetworkRecovery.AWAITING_NETWORK, recovery)
        assertTrue(recovery.resumesOnReconnect)
    }

    @Test
    fun userPauseAfterAPolicyPauseDoesNotResumeOnReconnect() {
        val recovery = NetworkRecovery.IDLE
            .onPolicyPause(isPlayRequested = true)
            .onStopRequested()

        assertEquals(NetworkRecovery.IDLE, recovery)
        assertFalse(recovery.resumesOnReconnect)
    }

    @Test
    fun playRequestEndsAPolicyPause() {
        val recovery = NetworkRecovery.IDLE
            .onPolicyPause(isPlayRequested = true)
            .onPlayRequested()

        assertEquals(NetworkRecovery.IDLE, recovery)
        assertFalse(recovery.resumesOnReconnect)
    }

    @Test
    fun resumedStationThatLosesTheNetworkAgainWaitsForIt() {
        val recovery = NetworkRecovery.IDLE
            .onPolicyPause(isPlayRequested = true)
            .onPlayRequested()
            .onNetworkLost(isPlayRequested = true)

        assertEquals(NetworkRecovery.AWAITING_NETWORK, recovery)
    }

    @Test
    fun playRequestKeepsAStationWaitingForTheNetworkWaiting() {
        assertEquals(
            NetworkRecovery.AWAITING_NETWORK,
            NetworkRecovery.AWAITING_NETWORK.onPlayRequested()
        )
    }

    @Test
    fun playRequestWithoutAnOutageStaysIdle() {
        assertEquals(NetworkRecovery.IDLE, NetworkRecovery.IDLE.onPlayRequested())
    }

    @Test
    fun permanentFocusLossWhileAwaitingTheNetworkEndsRecovery() {
        val recovery = NetworkRecovery.AWAITING_NETWORK.onPlayWhenReadyChanged(
            false, Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS
        )

        assertEquals(NetworkRecovery.IDLE, recovery)
        assertFalse(recovery.resumesOnReconnect)
    }

    @Test
    fun permanentFocusLossWhilePausedByThePolicyEndsRecovery() {
        val recovery = NetworkRecovery.PAUSED_BY_NETWORK_POLICY.onPlayWhenReadyChanged(
            false, Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS
        )

        assertEquals(NetworkRecovery.IDLE, recovery)
        assertFalse(recovery.resumesOnReconnect)
    }

    @Test
    fun playWhenReadyOffForAnotherReasonKeepsTheState() {
        val reasons = listOf(
            Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST,
            Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_BECOMING_NOISY,
            Player.PLAY_WHEN_READY_CHANGE_REASON_REMOTE,
            Player.PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM,
            Player.PLAY_WHEN_READY_CHANGE_REASON_SUPPRESSED_TOO_LONG,
        )

        for (state in NetworkRecovery.entries) {
            for (reason in reasons) {
                assertEquals(
                    "from $state for reason $reason",
                    state,
                    state.onPlayWhenReadyChanged(false, reason)
                )
            }
        }
    }

    @Test
    fun playWhenReadyOnIsAPlayRequest() {
        val reasons = listOf(
            Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST,
            Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS,
        )

        for (state in NetworkRecovery.entries) {
            for (reason in reasons) {
                assertEquals(
                    "from $state for reason $reason",
                    state.onPlayRequested(),
                    state.onPlayWhenReadyChanged(true, reason)
                )
            }
        }
    }

    @Test
    fun everyStateFollowsTheTransitionTable() {
        val idle = NetworkRecovery.IDLE
        val awaiting = NetworkRecovery.AWAITING_NETWORK
        val policy = NetworkRecovery.PAUSED_BY_NETWORK_POLICY
        val expected = mapOf(
            idle to listOf(awaiting, idle, policy, idle, idle, idle, idle, idle),
            awaiting to listOf(awaiting, idle, policy, awaiting, awaiting, idle, idle, idle),
            policy to listOf(awaiting, idle, policy, policy, idle, idle, idle, idle),
        )

        assertEquals(NetworkRecovery.entries.toSet(), expected.keys)
        for ((state, next) in expected) {
            val actual = listOf(
                state.onNetworkLost(isPlayRequested = true),
                state.onNetworkLost(isPlayRequested = false),
                state.onPolicyPause(isPlayRequested = true),
                state.onPolicyPause(isPlayRequested = false),
                state.onPlayRequested(),
                state.onPlaybackReady(),
                state.onStopRequested(),
                state.onPlayWhenReadyChanged(
                    false, Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS
                ),
            )
            assertEquals("transitions from $state", next, actual)
            assertEquals("resume from $state", state != idle, state.resumesOnReconnect)
        }
    }

    @Test
    fun bufferingOrReadyStreamThatShouldPlayIsPlayRequested() {
        assertTrue(NetworkRecovery.isStreamPlayRequested(true, Player.STATE_BUFFERING, false))
        assertTrue(NetworkRecovery.isStreamPlayRequested(true, Player.STATE_READY, false))
    }

    @Test
    fun pausedStreamIsNotPlayRequested() {
        assertFalse(NetworkRecovery.isStreamPlayRequested(false, Player.STATE_BUFFERING, false))
        assertFalse(NetworkRecovery.isStreamPlayRequested(false, Player.STATE_READY, false))
    }

    @Test
    fun stoppedFailedOrNeverStartedStreamIsNotPlayRequested() {
        assertFalse(NetworkRecovery.isStreamPlayRequested(true, Player.STATE_IDLE, false))
        assertFalse(NetworkRecovery.isStreamPlayRequested(false, Player.STATE_IDLE, false))
    }

    @Test
    fun endedStreamIsNotPlayRequested() {
        assertFalse(NetworkRecovery.isStreamPlayRequested(true, Player.STATE_ENDED, false))
    }

    @Test
    fun streamAwaitedFromAPlaylistIsPlayRequestedInEveryPlaybackState() {
        for (state in PLAYBACK_STATES) {
            assertTrue("state $state", NetworkRecovery.isStreamPlayRequested(true, state, true))
        }
    }

    @Test
    fun pausedStreamAwaitedFromAPlaylistIsNotPlayRequested() {
        for (state in PLAYBACK_STATES) {
            assertFalse("state $state", NetworkRecovery.isStreamPlayRequested(false, state, true))
        }
    }

    @Test
    fun policyPauseOfAStoppedStationThatStillHasPlayWhenReadyDoesNotResume() {
        val recovery = NetworkRecovery.IDLE
            .onStopRequested()
            .onPolicyPause(NetworkRecovery.isStreamPlayRequested(true, Player.STATE_IDLE, false))

        assertFalse(recovery.resumesOnReconnect)
    }

    /**
     * The service stops the player to read the station's playlist, and the policy can pause the
     * station before the stream the playlist names has started. The user never stopped it.
     */
    @Test
    fun policyPauseWhileAPlaylistIsReadResumesTheStation() {
        val recovery = NetworkRecovery.IDLE
            .onPolicyPause(NetworkRecovery.isStreamPlayRequested(true, Player.STATE_IDLE, true))

        assertEquals(NetworkRecovery.PAUSED_BY_NETWORK_POLICY, recovery)
        assertTrue(recovery.resumesOnReconnect)
    }

    @Test
    fun policyPauseOfAStreamThatFailedForTheNetworkKeepsItWaiting() {
        val recovery = NetworkRecovery.IDLE
            .onNetworkLost(isPlayRequested = true)
            .onPolicyPause(NetworkRecovery.isStreamPlayRequested(true, Player.STATE_IDLE, false))

        assertEquals(NetworkRecovery.AWAITING_NETWORK, recovery)
    }

    private companion object {

        val PLAYBACK_STATES = listOf(
            Player.STATE_IDLE, Player.STATE_BUFFERING, Player.STATE_READY, Player.STATE_ENDED
        )
    }
}
