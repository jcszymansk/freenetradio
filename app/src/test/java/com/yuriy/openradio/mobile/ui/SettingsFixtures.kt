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

package com.yuriy.openradio.mobile.ui

import com.yuriy.openradio.mobile.view.settings.SettingsActions
import com.yuriy.openradio.shared.model.source.Source
import com.yuriy.openradio.shared.model.storage.StartPlayback
import com.yuriy.openradio.shared.presenter.settings.AboutRow
import com.yuriy.openradio.shared.presenter.settings.BufferBounds
import com.yuriy.openradio.shared.presenter.settings.BufferField
import com.yuriy.openradio.shared.presenter.settings.BufferRule
import com.yuriy.openradio.shared.presenter.settings.BufferSettings
import com.yuriy.openradio.shared.presenter.settings.BufferTexts
import com.yuriy.openradio.shared.presenter.settings.DiagnosticsState
import com.yuriy.openradio.shared.presenter.settings.SettingsState
import com.yuriy.openradio.shared.presenter.settings.SourceChoiceState
import com.yuriy.openradio.shared.presenter.settings.StreamBufferingState
import com.yuriy.openradio.shared.presenter.settings.UserAgentState
import com.yuriy.openradio.shared.presenter.settings.aboutRows
import com.yuriy.openradio.shared.service.location.Country
import java.io.File

/**
 * Fixed states for the settings screenshots; every value is one a user can reach.
 */
internal object SettingsFixtures {

    const val VERSION = "1.4.0.27"

    val countries: List<Country> = listOf(
        Country("Use Location", "Use Location"),
        Country("Austria", "AT"),
        Country("Belgium", "BE"),
        Country("Canada", "CA"),
        Country("Germany", "DE"),
        Country("Poland", "PL"),
    )

    val sourceIdle = SourceChoiceState(
        sources = Source.entries,
        active = Source.RADIO_BROWSER,
        restartPending = false,
    )

    val sourceRestart = SourceChoiceState(
        sources = Source.entries,
        active = Source.WEB_RADIO,
        restartPending = true,
    )

    val about: List<AboutRow> = aboutRows(VERSION, "1.11.1")

    val defaults: SettingsState = SettingsState(
        startPlayback = StartPlayback.IF_PLAYING,
        masterVolume = 100,
        btAutoPlay = false,
        bufferingCustom = false,
        source = Source.RADIO_BROWSER,
        countryCode = "CA",
        useMobileData = true,
        userAgentCustom = false,
        version = VERSION,
    )

    val changed: SettingsState = SettingsState(
        startPlayback = StartPlayback.NEVER,
        masterVolume = 73,
        btAutoPlay = true,
        bufferingCustom = true,
        source = Source.WEB_RADIO,
        countryCode = "PL",
        useMobileData = false,
        userAgentCustom = true,
        version = VERSION,
    )

    val bounds: BufferBounds = BufferBounds(1000, 300000)

    val bufferingValid: StreamBufferingState = StreamBufferingState(
        texts = BufferTexts.of(BufferSettings(30000, 60000, 2000, 3000)),
        errors = emptyMap(),
    )

    val bufferingErrors: StreamBufferingState = StreamBufferingState(
        texts = BufferTexts(min = "30000", max = "20000", play = "", rebuffer = "40000"),
        errors = mapOf(
            BufferField.MAX to BufferRule.MAX_BELOW_MIN,
            BufferField.PLAY to BufferRule.INVALID_VALUE,
            BufferField.REBUFFER to BufferRule.REBUFFER_ABOVE_MIN,
        ),
    )

    val userAgentCustom: UserAgentState = UserAgentState(custom = true, text = "MyAgent/1.0 (FreeNetRadio)")

    val userAgentEmpty: UserAgentState = UserAgentState(custom = true, text = "")

    val diagnosticsIdle: DiagnosticsState = DiagnosticsState(collecting = false, report = null)

    val diagnosticsCollecting: DiagnosticsState = DiagnosticsState(collecting = true, report = null)

    val noActions: SettingsActions = object : SettingsActions {

        override fun onBack() = Unit
        override fun onOpenStartPlayback() = Unit
        override fun onOpenMasterVolume() = Unit
        override fun onBluetoothAutoPlay(on: Boolean) = Unit
        override fun onOpenStreamBuffering() = Unit
        override fun onOpenSource() = Unit
        override fun onOpenCountry() = Unit
        override fun onExportStations() = Unit
        override fun onImportStations() = Unit
        override fun onUseMobileData(on: Boolean) = Unit
        override fun onOpenUserAgent() = Unit
        override fun onClearCache() = Unit
        override fun onOpenDiagnostics() = Unit
        override fun onOpenAbout() = Unit
        override fun onChooseStartPlayback(value: StartPlayback) = Unit
        override fun onChooseSource(source: Source) = Unit
        override fun onRestart() = Unit
        override fun onChooseCountry(code: String) = Unit
        override fun onStepMasterVolume(delta: Int) = Unit
        override fun onEditBuffer(field: BufferField, text: String) = Unit
        override fun onRestoreBufferDefaults() = Unit
        override fun onSaveBuffering() = Unit
        override fun onCloseBuffering() = Unit
        override fun onCustomUserAgent(on: Boolean) = Unit
        override fun onEditUserAgent(text: String) = Unit
        override fun onCreateReport() = Unit
        override fun onOpenLink(url: String) = Unit
        override fun onChoosePreset(index: Int) = Unit
        override fun onSleepTimer(on: Boolean) = Unit
        override fun onOpenDatePicker() = Unit
        override fun onOpenTimePicker() = Unit
        override fun onDateSet(year: Int, month: Int, day: Int) = Unit
        override fun onTimeSet(hourOfDay: Int, minute: Int) = Unit
        override fun onPickerClosed() = Unit
    }
}
