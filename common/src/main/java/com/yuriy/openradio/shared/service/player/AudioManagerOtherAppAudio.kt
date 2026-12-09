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

import android.content.Context
import android.media.AudioManager

/**
 * Asks the [AudioManager] whether an app other than this one is playing audio now.
 *
 * It asks [AudioManager.isMusicActive] rather than [AudioManager.getActivePlaybackConfigurations]:
 * in the compile SDK, [android.media.AudioPlaybackConfiguration] has only two public getters, the
 * audio attributes and the audio device info. The client uid is a system API, and the list an
 * ordinary app receives is anonymized, so the configurations cannot tell this app's players from
 * another app's. `isMusicActive` has no such blind spot for this question, because it cannot
 * mistake this app's own player for another app's: the question is only asked while the station
 * waits, and then the player is either stopped or failed, or buffering in a retry, and a
 * buffering ExoPlayer has not started its [android.media.AudioTrack] yet.
 *
 * @param context Any context; the [AudioManager] is read once here.
 */
class AudioManagerOtherAppAudio(context: Context) : OtherAppAudio {

    private val mAudioManager = checkNotNull(context.getSystemService(AudioManager::class.java)) {
        "No AudioManager service on this device"
    }

    override fun isPlaying(): Boolean {
        return mAudioManager.isMusicActive
    }
}
