/*
 * Copyright 2021 The "Open Radio" Project. Author: Chernyshov Yuriy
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

package com.yuriy.openradio.shared.utils

import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import com.yuriy.openradio.shared.view.dialog.SearchDialog

fun View.findButton(id: Int): Button {
    return findViewById(id)
}

fun View.findEditText(id: Int): EditText {
    return findViewById(id)
}

object UiUtils {

    /**
     * Clears any active dialog.
     *
     * @param manager Reference to the fragment manager.
     * @param transaction Instance of Fragment transaction.
     */
    fun clearDialogs(manager: FragmentManager, transaction: FragmentTransaction) {
        removeFragment(transaction, manager.findFragmentByTag(SearchDialog.DIALOG_TAG))
        try {
            transaction.commitNow()
        } catch (exception: IllegalStateException) {
            AppLogger.e("Can't clear dialogs", exception)
        }
    }

    private fun removeFragment(transaction: FragmentTransaction, fragment: Fragment?) {
        if (fragment != null) {
            transaction.remove(fragment)
        }
    }
}
