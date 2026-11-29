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

package com.yuriy.openradio.mobile.view.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.github.jcszymansk.console.design.Console
import com.github.jcszymansk.console.design.ConsoleDimens
import com.github.jcszymansk.console.design.ConsoleShapes
import com.yuriy.openradio.mobile.R

/**
 * The main top bar's search field: `ConsoleTextField`'s look plus the keyboard's search action
 * and the "Search" hint, drawn from the same tokens because `ConsoleTextField` takes neither and
 * nothing under console-design may change here. It goes, together with
 * [com.yuriy.openradio.mobile.view.settings.MonoField], once `ConsoleTextField` takes both.
 *
 * The caller holds [value], so the text outlives the field; the field keeps only the cursor and
 * the composing region, and starts the cursor at the end of the text it is first handed. The
 * hint is not a floating label: it sits where the text goes and is gone while there is text.
 *
 * @param value the text the field shows.
 * @param onValueChange the caller's text, which also fires for a cursor move with unchanged text.
 * @param onSearch the keyboard's search action, with the text the field shows.
 */
@Composable
internal fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Console.colors
    var selection by remember { mutableStateOf(TextRange(value.length)) }
    var composition by remember { mutableStateOf<TextRange?>(null) }
    val field = TextFieldValue(
        text = value,
        selection = TextRange(
            selection.start.coerceIn(0, value.length),
            selection.end.coerceIn(0, value.length),
        ),
        composition = composition?.takeIf { it.max <= value.length },
    )
    val latestValue by rememberUpdatedState(value)
    BasicTextField(
        value = field,
        onValueChange = { changed ->
            selection = changed.selection
            composition = changed.composition
            onValueChange(changed.text)
        },
        textStyle = Console.type.body.copy(color = c.text),
        singleLine = true,
        cursorBrush = SolidColor(c.accent),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch(latestValue) }),
        modifier = modifier.fillMaxWidth(),
        decorationBox = { inner ->
            Row(
                Modifier
                    .defaultMinSize(minHeight = ConsoleDimens.fieldMinHeight)
                    .clip(ConsoleShapes.medium)
                    .background(c.surface1)
                    .border(1.dp, c.divider, ConsoleShapes.medium)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            stringResource(R.string.main_search),
                            style = Console.type.body,
                            color = c.textTertiary,
                            maxLines = 1,
                        )
                    }
                    inner()
                }
            }
        },
    )
}
