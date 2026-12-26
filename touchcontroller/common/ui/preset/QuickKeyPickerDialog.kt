/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.preset

import androidx.compose.runtime.*
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.core.layout.Alignment
import top.fifthlight.combine.core.layout.Arrangement
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.placement.fillMaxHeight
import top.fifthlight.combine.core.modifier.placement.fillMaxWidth
import top.fifthlight.combine.core.modifier.placement.padding
import top.fifthlight.combine.core.modifier.scroll.verticalScroll
import top.fifthlight.combine.core.widget.layout.Column
import top.fifthlight.combine.core.widget.layout.Row
import top.fifthlight.combine.theme.blackstone.widget.AlertDialog
import top.fifthlight.combine.theme.blackstone.widget.CheckButton
import top.fifthlight.combine.theme.blackstone.widget.ListButton
import top.fifthlight.combine.theme.blackstone.widget.NavigationButton
import top.fifthlight.combine.theme.blackstone.widget.RadioRow
import top.fifthlight.combine.widget.*
import top.fifthlight.data.IntOffset
import top.fifthlight.data.IntPadding
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.assets.texture.empty.EmptyTexture
import top.fifthlight.touchcontroller.common.control.action.ButtonTrigger
import top.fifthlight.touchcontroller.common.control.action.WidgetTriggerAction
import top.fifthlight.touchcontroller.common.control.widget.custom.ButtonActiveTexture
import top.fifthlight.touchcontroller.common.control.widget.custom.ButtonTexture
import top.fifthlight.touchcontroller.common.control.widget.custom.CustomWidget
import top.fifthlight.touchcontroller.common.gal.key.KeyBindingHandler
import top.fifthlight.touchcontroller.common.gal.key.KeyBindingHandlerFactory
import top.fifthlight.touchcontroller.common.gal.key.RawKey
import top.fifthlight.touchcontroller.common.gal.key.RawKeyCategory
import top.fifthlight.touchcontroller.common.layout.align.Align
import top.fifthlight.touchcontroller.common.util.name.TranslatableName

enum class QuickKeyMode {
    HOLD,
    TAP,
    TOGGLE,
}

private enum class QuickKeySourceTab {
    KEYBINDING,
    RAW_KEY,
}

fun createQuickKeyWidget(
    label: String,
    keyBindingId: String? = null,
    rawKeyCode: Int? = null,
    mode: QuickKeyMode = QuickKeyMode.HOLD,
    opacity: Float = .6f,
    align: Align = Align.CENTER_CENTER,
    offset: IntOffset = IntOffset.ZERO,
): CustomWidget {
    val action = when {
        keyBindingId != null -> when (mode) {
            QuickKeyMode.HOLD -> ButtonTrigger(press = keyBindingId)
            QuickKeyMode.TAP -> ButtonTrigger(
                down = WidgetTriggerAction.Key.Click(
                    keyBinding = keyBindingId,
                    keepInClientTick = false,
                )
            )
            QuickKeyMode.TOGGLE -> ButtonTrigger(
                down = WidgetTriggerAction.Key.Lock(
                    keyBinding = keyBindingId,
                    lockType = WidgetTriggerAction.Key.Lock.LockActionType.INVERT,
                )
            )
        }

        rawKeyCode != null -> when (mode) {
            QuickKeyMode.HOLD -> ButtonTrigger(pressRawKey = rawKeyCode)
            QuickKeyMode.TAP -> ButtonTrigger(
                down = WidgetTriggerAction.RawKey.Click(
                    keyCode = rawKeyCode,
                    keepInClientTick = false,
                )
            )
            QuickKeyMode.TOGGLE -> ButtonTrigger(
                down = WidgetTriggerAction.RawKey.Lock(
                    keyCode = rawKeyCode,
                    lockType = WidgetTriggerAction.Key.Lock.LockActionType.INVERT,
                )
            )
        }

        else -> ButtonTrigger()
    }

    return CustomWidget(
        normalTexture = ButtonTexture.NinePatch(
            texture = EmptyTexture.EMPTY_1,
            extraPadding = IntPadding(8),
        ),
        activeTexture = ButtonActiveTexture.Texture(
            ButtonTexture.NinePatch(
                texture = EmptyTexture.EMPTY_1_ACTIVE,
                extraPadding = IntPadding(8),
            )
        ),
        centerText = label,
        action = action,
        name = TranslatableName.Literal(label),
        align = align,
        autoAlign = true,
        offset = offset,
        opacity = opacity,
    )
}

@Composable
fun QuickKeyPickerDialog(
    visible: Boolean,
    defaultOpacity: Float = .6f,
    onDismissRequest: () -> Unit,
    onKeyCreated: (CustomWidget) -> Unit,
) {
    val keyBindingHandler: KeyBindingHandler = KeyBindingHandlerFactory.of()
    val keyBindings = remember(keyBindingHandler) { keyBindingHandler.getAllStates() }
    val (keyBindingsWithCategories, keyCategories) = remember(keyBindings) {
        val grouped = keyBindings.values
            .groupBy { it.categoryId }
            .mapValues { (_, bindings) -> bindings.sortedBy { it.id } }
        Pair(grouped, grouped.keys.toList().sorted())
    }
    val rawKeyCategories = remember { RawKeyCategory.entries }

    var sourceTab by remember(visible) { mutableStateOf(QuickKeySourceTab.KEYBINDING) }
    var keyMode by remember(visible) { mutableStateOf(QuickKeyMode.HOLD) }
    var customLabel by remember(visible) { mutableStateOf("") }
    var searchQuery by remember(visible) { mutableStateOf("") }
    var selectedKeyBindingId by remember(visible) { mutableStateOf<String?>(null) }
    var selectedRawKey by remember(visible) { mutableStateOf<RawKey?>(null) }
    var selectedKeyCategory by remember(visible, keyCategories) {
        mutableStateOf(keyCategories.firstOrNull())
    }
    var selectedRawCategory by remember(visible) {
        mutableStateOf(rawKeyCategories.first())
    }

    val canAdd = when (sourceTab) {
        QuickKeySourceTab.KEYBINDING -> selectedKeyBindingId != null
        QuickKeySourceTab.RAW_KEY -> selectedRawKey != null
    }

    AlertDialog(
        visible = visible,
        modifier = Modifier
            .fillMaxWidth(.75f)
            .fillMaxHeight(.85f),
        onDismissRequest = onDismissRequest,
        title = {
            Text(Text.translatable(Texts.SCREEN_QUICK_KEY_PICKER_TITLE))
        },
        actions = {
            GuideButton(
                enabled = canAdd,
                onClick = {
                    val widget = when (sourceTab) {
                        QuickKeySourceTab.KEYBINDING -> {
                            val id = selectedKeyBindingId ?: return@GuideButton
                            val defaultLabel = keyBindings[id]?.name?.string ?: id
                            val label = customLabel.trim().ifEmpty { defaultLabel }
                            createQuickKeyWidget(
                                label = label,
                                keyBindingId = id,
                                mode = keyMode,
                                opacity = defaultOpacity,
                            )
                        }

                        QuickKeySourceTab.RAW_KEY -> {
                            val rawKey = selectedRawKey ?: return@GuideButton
                            val label = customLabel.trim().ifEmpty { rawKey.shortLabel }
                            createQuickKeyWidget(
                                label = label,
                                rawKeyCode = rawKey.keyCode,
                                mode = keyMode,
                                opacity = defaultOpacity,
                            )
                        }
                    }
                    onKeyCreated(widget)
                    onDismissRequest()
                },
            ) {
                Text(Text.translatable(Texts.SCREEN_QUICK_KEY_PICKER_ADD))
            }
            Button(onClick = onDismissRequest) {
                Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_WIDGETS_NEW_WIDGET_CANCEL))
            }
        },
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4),
            ) {
                CheckButton(
                    modifier = Modifier.weight(1f),
                    checked = sourceTab == QuickKeySourceTab.KEYBINDING,
                    onClick = { sourceTab = QuickKeySourceTab.KEYBINDING },
                ) {
                    Text(Text.translatable(Texts.SCREEN_QUICK_KEY_PICKER_TAB_KEYBINDINGS))
                }
                CheckButton(
                    modifier = Modifier.weight(1f),
                    checked = sourceTab == QuickKeySourceTab.RAW_KEY,
                    onClick = { sourceTab = QuickKeySourceTab.RAW_KEY },
                ) {
                    Text(Text.translatable(Texts.SCREEN_QUICK_KEY_PICKER_TAB_KEYBOARD))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(Text.translatable(Texts.SCREEN_QUICK_KEY_PICKER_MODE))
                RadioRow {
                    RadioBoxItem(
                        value = keyMode == QuickKeyMode.HOLD,
                        onValueChanged = { if (it) keyMode = QuickKeyMode.HOLD },
                    ) {
                        Text(Text.translatable(Texts.SCREEN_QUICK_KEY_PICKER_MODE_HOLD))
                    }
                    RadioBoxItem(
                        value = keyMode == QuickKeyMode.TAP,
                        onValueChanged = { if (it) keyMode = QuickKeyMode.TAP },
                    ) {
                        Text(Text.translatable(Texts.SCREEN_QUICK_KEY_PICKER_MODE_TAP))
                    }
                    RadioBoxItem(
                        value = keyMode == QuickKeyMode.TOGGLE,
                        onValueChanged = { if (it) keyMode = QuickKeyMode.TOGGLE },
                    ) {
                        Text(Text.translatable(Texts.SCREEN_QUICK_KEY_PICKER_MODE_TOGGLE))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(Text.translatable(Texts.SCREEN_QUICK_KEY_PICKER_LABEL))
                EditText(
                    modifier = Modifier.weight(1f),
                    value = customLabel,
                    onValueChanged = { customLabel = it },
                    placeholder = Text.translatable(Texts.SCREEN_QUICK_KEY_PICKER_LABEL_PLACEHOLDER),
                )
                EditText(
                    modifier = Modifier.weight(1f),
                    value = searchQuery,
                    onValueChanged = { searchQuery = it },
                    placeholder = Text.translatable(Texts.SCREEN_QUICK_KEY_PICKER_SEARCH_PLACEHOLDER),
                )
            }

            val query = searchQuery.trim().lowercase()
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2),
            ) {
                when (sourceTab) {
                    QuickKeySourceTab.KEYBINDING -> {
                        if (query.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .weight(3f)
                                    .padding(right = 3)
                                    .verticalScroll(),
                            ) {
                                for (category in keyCategories) {
                                    val firstKey = keyBindingsWithCategories[category]?.firstOrNull() ?: continue
                                    NavigationButton(
                                        modifier = Modifier.fillMaxWidth(),
                                        checked = selectedKeyCategory == category,
                                        onClick = { selectedKeyCategory = category },
                                    ) {
                                        Text(firstKey.categoryName)
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .weight(7f)
                                    .verticalScroll(),
                            ) {
                                val categoryKeys = selectedKeyCategory?.let { keyBindingsWithCategories[it] } ?: emptyList()
                                for (key in categoryKeys) {
                                    ListButton(
                                        modifier = Modifier.fillMaxWidth(),
                                        checked = selectedKeyBindingId == key.id,
                                        onClick = { selectedKeyBindingId = key.id },
                                    ) {
                                        Text(key.name)
                                    }
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(),
                            ) {
                                val filtered = keyBindings.values.filter {
                                    it.name.string.lowercase().contains(query) ||
                                        it.id.lowercase().contains(query)
                                }.sortedBy { it.id }
                                for (key in filtered) {
                                    ListButton(
                                        modifier = Modifier.fillMaxWidth(),
                                        checked = selectedKeyBindingId == key.id,
                                        onClick = { selectedKeyBindingId = key.id },
                                    ) {
                                        Text(key.name)
                                    }
                                }
                            }
                        }
                    }

                    QuickKeySourceTab.RAW_KEY -> {
                        if (query.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .weight(3f)
                                    .padding(right = 3)
                                    .verticalScroll(),
                            ) {
                                for (category in rawKeyCategories) {
                                    NavigationButton(
                                        modifier = Modifier.fillMaxWidth(),
                                        checked = selectedRawCategory == category,
                                        onClick = { selectedRawCategory = category },
                                    ) {
                                        Text(Text.literal(category.displayName))
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .weight(7f)
                                    .verticalScroll(),
                            ) {
                                val categoryKeys = RawKey.byCategory[selectedRawCategory] ?: emptyList()
                                for (key in categoryKeys) {
                                    ListButton(
                                        modifier = Modifier.fillMaxWidth(),
                                        checked = selectedRawKey == key,
                                        onClick = { selectedRawKey = key },
                                    ) {
                                        Text(Text.literal(key.displayName))
                                    }
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(),
                            ) {
                                val filtered = RawKey.entries.filter {
                                    it.displayName.lowercase().contains(query) ||
                                        it.shortLabel.lowercase().contains(query)
                                }
                                for (key in filtered) {
                                    ListButton(
                                        modifier = Modifier.fillMaxWidth(),
                                        checked = selectedRawKey == key,
                                        onClick = { selectedRawKey = key },
                                    ) {
                                        Text(Text.literal(key.displayName))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
