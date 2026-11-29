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
import android.os.Bundle
import com.yuriy.openradio.shared.model.ServiceCommander
import com.yuriy.openradio.shared.model.media.MediaStream
import com.yuriy.openradio.shared.model.media.RadioStation
import com.yuriy.openradio.shared.model.media.RadioStationManagerLayer
import com.yuriy.openradio.shared.model.media.RadioStationToAdd
import com.yuriy.openradio.shared.model.media.setVariant

/**
 * Records the station edits and removals it is asked for and answers a removal only when the test
 * asks it to, so a test can see what happened before the answer arrived.
 */
internal class FakeStationManager : RadioStationManagerLayer {

    /** One add or edit call with the callbacks its caller handed over. */
    class Save(
        val mediaId: String?,
        val station: RadioStationToAdd,
        val onSuccess: (String) -> Unit,
        val onFailure: (String) -> Unit,
    )

    /** The adds and edits in call order, none of them answered. */
    val saves: MutableList<Save> = mutableListOf()

    /** The media id of every removal in call order. */
    val removals: MutableList<String?> = mutableListOf()

    private val mRemoveAnswers = ArrayDeque<() -> Unit>()

    override fun addRadioStation(
        context: Context,
        rsToAdd: RadioStationToAdd,
        onSuccess: (msg: String) -> Unit,
        onFailure: (msg: String) -> Unit,
    ) {
        saves += Save(null, rsToAdd, onSuccess, onFailure)
    }

    override fun editRadioStation(
        context: Context,
        mediaId: String,
        rsToAdd: RadioStationToAdd,
        onSuccess: (msg: String) -> Unit,
        onFailure: (msg: String) -> Unit,
    ) {
        saves += Save(mediaId, rsToAdd, onSuccess, onFailure)
    }

    override fun removeRadioStation(context: Context?, mediaId: String?, onSuccess: () -> Unit) {
        removals += mediaId
        mRemoveAnswers.addLast(onSuccess)
    }

    /** Runs the oldest queued removal answer, as a late answer from the manager would. */
    fun answerRemoval() {
        mRemoveAnswers.removeFirst().invoke()
    }
}

/** One command sent through [LoggingCommander], with the parameters it carried. */
internal data class LoggedCommand(val command: String, val parameters: Bundle)

/**
 * Records every command it is sent in [sent] and in the shared [events] log, and answers at once
 * with success.
 */
internal class LoggingCommander(private val events: MutableList<String>) : ServiceCommander {

    /** The commands in send order. */
    val sent: MutableList<LoggedCommand> = mutableListOf()

    override suspend fun sendCommand(command: String, parameters: Bundle): Boolean {
        sent += LoggedCommand(command, parameters)
        events += "send $command"
        return true
    }

    override suspend fun sendCommand(
        command: String,
        parameters: Bundle,
        resultCallback: ((Int, Bundle?) -> Unit),
    ): Boolean {
        return sendCommand(command, parameters)
    }
}

/**
 * The user's own stations as the form reads them: [stations] by media id, and [favorites] by
 * media id.
 */
internal class FakeLocalStations : LocalStations {

    val stations: MutableMap<String, RadioStation> = mutableMapOf()

    val favorites: MutableSet<String> = mutableSetOf()

    override fun station(mediaId: String): RadioStation =
        stations[mediaId] ?: RadioStation.INVALID_INSTANCE

    override fun isFavorite(station: RadioStation): Boolean = station.id in favorites
}

/** A [StationNotices] that records every text, in order. */
internal class RecordingTexts : StationNotices {

    val shown: MutableList<String> = mutableListOf()

    override fun show(text: String) {
        shown += text
    }
}

/** An [ImagePermission] that answers [required]. */
internal class FakeImagePermission(var required: Boolean = false) : ImagePermission {

    override fun isRequired(): Boolean = required
}

/**
 * A local station stored the way `RadioStationManagerLayerImpl.addRadioStation` stores one.
 */
internal fun localStation(
    id: String,
    name: String,
    url: String,
    homePage: String = "",
    image: String = "",
    country: String = "",
    genre: String = "",
): RadioStation {
    val station = RadioStation.makeDefaultInstance(id)
    station.name = name
    station.setVariant(MediaStream.BIT_RATE_DEFAULT, url)
    station.homePage = homePage
    station.imageUrl = image
    station.country = country
    station.genre = genre
    station.isLocal = true
    return station
}
