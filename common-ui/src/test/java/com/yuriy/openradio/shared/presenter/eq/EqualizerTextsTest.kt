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

package com.yuriy.openradio.shared.presenter.eq

import org.junit.Assert.assertEquals
import org.junit.Test

class EqualizerTextsTest {

    @Test
    fun aFrequencyIsShownInWholeHertzAsTheOldDialogShowedIt() {
        assertEquals("60 Hz", bandFrequencyText(60_000))
        assertEquals("230 Hz", bandFrequencyText(230_000))
        assertEquals("14000 Hz", bandFrequencyText(14_000_000))
    }

    @Test
    fun aFrequencyBetweenWholeHertzIsCutDownNotRounded() {
        assertEquals("31 Hz", bandFrequencyText(31_999))
    }

    @Test
    fun wholeAndHalfDecibelsHaveOneDecimalAndASign() {
        assertEquals("+3.0 dB", bandLevelText(300))
        assertEquals("-1.5 dB", bandLevelText(-150))
        assertEquals("+0.5 dB", bandLevelText(50))
        assertEquals("-0.5 dB", bandLevelText(-50))
    }

    @Test
    fun zeroHasNoSign() {
        assertEquals("0.0 dB", bandLevelText(0))
    }

    @Test
    fun theUsualBandLevelRangeBoundsAreShownWhole() {
        assertEquals("+15.0 dB", bandLevelText(1500))
        assertEquals("-15.0 dB", bandLevelText(-1500))
    }

    @Test
    fun aLevelBetweenTenthsIsRoundedHalfAwayFromZero() {
        assertEquals("+0.1 dB", bandLevelText(5))
        assertEquals("-0.1 dB", bandLevelText(-5))
        assertEquals("+0.1 dB", bandLevelText(14))
        assertEquals("+0.2 dB", bandLevelText(15))
        assertEquals("-1.6 dB", bandLevelText(-155))
    }

    @Test
    fun aLevelThatRoundsToZeroIsShownAsZero() {
        assertEquals("0.0 dB", bandLevelText(4))
        assertEquals("0.0 dB", bandLevelText(-4))
    }

    @Test
    fun theExtremesOfAShortDoNotOverflow() {
        assertEquals("+327.7 dB", bandLevelText(Short.MAX_VALUE))
        assertEquals("-327.7 dB", bandLevelText(Short.MIN_VALUE))
    }
}
