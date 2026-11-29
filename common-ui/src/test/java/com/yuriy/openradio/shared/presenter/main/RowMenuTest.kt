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

package com.yuriy.openradio.shared.presenter.main

import com.yuriy.openradio.shared.model.media.MediaId
import org.junit.Assert.assertEquals
import org.junit.Test

class RowMenuTest {

    @Test
    fun aLocalStationInTheMiddleOffersEverything() {
        assertEquals(
            setOf(RowAction.EDIT, RowAction.REMOVE, RowAction.MOVE_UP, RowAction.MOVE_DOWN),
            rowMenu(MINE, 1, 3),
        )
    }

    @Test
    fun theFirstLocalStationCannotMoveUpAndTheLastCannotMoveDown() {
        assertEquals(setOf(RowAction.EDIT, RowAction.REMOVE, RowAction.MOVE_DOWN), rowMenu(MINE, 0, 3))
        assertEquals(setOf(RowAction.EDIT, RowAction.REMOVE, RowAction.MOVE_UP), rowMenu(MINE, 2, 3))
    }

    @Test
    fun aSingleLocalStationCanOnlyBeEditedOrRemoved() {
        assertEquals(setOf(RowAction.EDIT, RowAction.REMOVE), rowMenu(MINE, 0, 1))
    }

    @Test
    fun aFavoriteOffersMovesOnly() {
        assertEquals(setOf(RowAction.MOVE_UP, RowAction.MOVE_DOWN), rowMenu(FAV, 1, 3))
        assertEquals(setOf(RowAction.MOVE_DOWN), rowMenu(FAV, 0, 2))
        assertEquals(setOf(RowAction.MOVE_UP), rowMenu(FAV, 1, 2))
    }

    @Test
    fun aSingleFavoriteHasNoMenu() {
        assertEquals(emptySet<RowAction>(), rowMenu(FAV, 0, 1))
    }

    @Test
    fun stationsOfNodesThatCannotBeSortedHaveNoMenu() {
        listOf(
            MediaId.MEDIA_ID_POPULAR_STATIONS,
            MediaId.MEDIA_ID_COUNTRIES_LIST + "PL",
            MediaId.MEDIA_ID_SEARCH_FROM_APP,
        ).forEach { node ->
            assertEquals(node, emptySet<RowAction>(), rowMenu(node, 1, 3))
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun aPositionOutsideTheNodeIsRefused() {
        rowMenu(MINE, 3, 3)
    }

    @Test
    fun aMoveIsOnePlaceAndNamesItsMenuEntry() {
        assertEquals(-1, MoveDirection.UP.step)
        assertEquals(RowAction.MOVE_UP, MoveDirection.UP.action)
        assertEquals(1, MoveDirection.DOWN.step)
        assertEquals(RowAction.MOVE_DOWN, MoveDirection.DOWN.action)
    }

    private companion object {
        const val MINE = MediaId.MEDIA_ID_LOCAL_RADIO_STATIONS_LIST
        const val FAV = MediaId.MEDIA_ID_FAVORITES_LIST
    }
}
