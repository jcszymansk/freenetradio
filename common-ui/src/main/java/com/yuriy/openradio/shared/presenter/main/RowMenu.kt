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

/**
 * One entry of a station row's long-press menu. The declaration order is also the order the menu
 * shows the entries in.
 */
enum class RowAction { EDIT, REMOVE, MOVE_UP, MOVE_DOWN }

/**
 * Where a move takes the station: [step] is how many places its sort id changes and [action] is
 * the menu entry that asks for it.
 */
enum class MoveDirection(val step: Int, val action: RowAction) {
    UP(-1, RowAction.MOVE_UP),
    DOWN(1, RowAction.MOVE_DOWN),
}

/**
 * What `CMD_UPDATE_SORT_IDS` needs for one move: the station, the node it is listed in, and the
 * position among that node's stations it moves to.
 */
data class MoveTarget(val mediaId: String, val parentId: String, val position: Int)

/**
 * The long-press entries a station row offers, decided by the node that lists it.
 *
 * A station of the locals node is edited and removed there; every sortable node offers the moves
 * that do not take the station past either end. A node that cannot be sorted offers nothing, and
 * neither does a single station that has nowhere to move, so an empty set means a long press does
 * nothing.
 *
 * @param nodeId the media id of the node that lists the station.
 * @param index the station's position among the node's stations, categories not counted.
 * @param count how many stations the node holds.
 * @return the entries in declaration order, as a set that keeps it.
 * @throws IllegalArgumentException when [index] is not a position in a node of [count] stations.
 */
fun rowMenu(nodeId: String, index: Int, count: Int): Set<RowAction> {
    require(index in 0 until count) { "index $index is not a station of the node '$nodeId' with $count of them" }
    val menu = linkedSetOf<RowAction>()
    if (nodeId == MediaId.MEDIA_ID_LOCAL_RADIO_STATIONS_LIST) {
        menu += RowAction.EDIT
        menu += RowAction.REMOVE
    }
    if (MediaId.isSortable(nodeId)) {
        if (index > 0) {
            menu += RowAction.MOVE_UP
        }
        if (index < count - 1) {
            menu += RowAction.MOVE_DOWN
        }
    }
    return menu
}
