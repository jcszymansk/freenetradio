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

package com.yuriy.openradio.shared.service.location

import com.yuriy.openradio.shared.model.media.item.STRING_RESOURCE
import com.yuriy.openradio.shared.model.media.item.testContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pins the country list behind the Default country picker.
 *
 * The picker keys its rows by country code, so a code that appears twice crashes the list, and a
 * stored code with no row leaves the selection blank. The aliases in [LocationService.COUNTRY_NAME_TO_CODE]
 * must therefore resolve to codes that still have a row after the picker switched to the canonical names.
 */
class LocationServiceTest {

    @Test
    fun everyCodeHasExactlyOneRow() {
        val countries = LocationService.getCountries()
        val codes = countries.map { it.code }

        assertEquals(LocationService.COUNTRY_CODE_TO_NAME.size, countries.size)
        assertEquals(codes.size, codes.toSet().size)
        assertEquals(LocationService.COUNTRY_CODE_TO_NAME.keys, codes.toSet())
    }

    @Test
    fun eachRowShowsTheCodeToNameName() {
        LocationService.getCountries().forEach { country ->
            assertEquals(LocationService.COUNTRY_CODE_TO_NAME[country.code], country.name)
        }
    }

    @Test
    fun aliasedCodesShowTheirCanonicalName() {
        val countries = LocationService.getCountries()

        assertEquals("Czech Republic", countries.single { it.code == "CZ" }.name)
        assertEquals("Russian Federation", countries.single { it.code == "RU" }.name)
        assertEquals(LocationService.GB_CORRECT, countries.single { it.code == "GB" }.name)
        assertEquals("United States of America", countries.single { it.code == "US" }.name)

        val names = countries.map { it.name }.toSet()
        assertFalse(names.contains("Czechia"))
        assertFalse(names.contains("Russia"))
        assertFalse(names.contains("United Kingdom"))
        assertFalse(names.contains("United States"))
    }

    @Test
    fun everyAliasResolvesToACodeThatHasARow() {
        val codes = LocationService.getCountries().map { it.code }.toSet()

        LocationService.COUNTRY_NAME_TO_CODE.values.forEach { code ->
            assertTrue("no row for code $code", codes.contains(code))
        }
    }

    @Test
    fun rowsAreSortedByName() {
        val names = LocationService.getCountries().map { it.name }

        assertEquals(names.sorted(), names)
    }

    @Test
    fun theLocationEntryComesFirst() {
        val countries = LocationService.getCountriesWithLocation(testContext())

        assertEquals(Country(STRING_RESOURCE, STRING_RESOURCE), countries.first())
        assertEquals(LocationService.getCountries().toList(), countries.drop(1))
    }
}
