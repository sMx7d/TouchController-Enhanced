/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.preset

import androidx.compose.runtime.*
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.PersistentSet
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.core.layout.Alignment
import top.fifthlight.combine.core.layout.Arrangement
import top.fifthlight.combine.core.layout.Layout
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.ParentDataModifierNode
import top.fifthlight.combine.core.modifier.drawing.background
import top.fifthlight.combine.core.modifier.drawing.border
import top.fifthlight.combine.core.modifier.drawing.innerLine
import top.fifthlight.combine.core.modifier.placement.*
import top.fifthlight.combine.core.modifier.pointer.consumePress
import top.fifthlight.combine.core.modifier.pointer.draggable
import top.fifthlight.combine.core.modifier.scroll.verticalScroll
import top.fifthlight.combine.core.paint.Colors
import top.fifthlight.combine.core.widget.layout.Box
import top.fifthlight.combine.core.widget.layout.Column
import top.fifthlight.combine.core.widget.layout.Row
import top.fifthlight.combine.theme.blackstone.widget.CheckButton
import top.fifthlight.combine.theme.blackstone.widget.ListButton
import top.fifthlight.combine.theme.blackstone.widget.LocalListButtonTheme
import top.fifthlight.combine.widget.*
import top.fifthlight.data.IntOffset
import top.fifthlight.data.IntSize
import top.fifthlight.data.Offset
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.assets.texture.Textures
import top.fifthlight.touchcontroller.common.config.preset.builtin.key.BuiltinPresetKey
import top.fifthlight.touchcontroller.common.control.ControllerWidget
import top.fifthlight.touchcontroller.common.control.widget.custom.CustomWidget
import top.fifthlight.touchcontroller.common.layout.align.Align
import top.fifthlight.touchcontroller.common.layout.data.ContextInput
import top.fifthlight.touchcontroller.common.ui.control.AutoScaleControllerWidget
import top.fifthlight.touchcontroller.common.ui.theme.LocalTouchControllerTheme
import top.fifthlight.touchcontroller.common.ui.widget.Scaffold
import top.fifthlight.touchcontroller.common.ui.widget.navigation.AppBar
import top.fifthlight.touchcontroller.common.ui.widget.navigation.BackButton
import top.fifthlight.touchcontroller.common.util.name.TranslatableName

private enum class PresetKeysTab {
    ADDED_KEYS,
    DEFAULT_BUTTONS,
}

private data class ExtraKeyParentData(
    val align: Align,
    val offset: IntOffset,
    val size: IntSize,
)

private data class ExtraKeyDataModifierNode(
    val align: Align,
    val offset: IntOffset,
    val size: IntSize,
) : ParentDataModifierNode, Modifier.Node<ExtraKeyDataModifierNode> {
    constructor(widget: ControllerWidget, offset: IntOffset? = null) : this(
        widget.align,
        offset ?: widget.offset,
        widget.size(),
    )

    override fun modifierParentData(parentData: Any?): ExtraKeyParentData = ExtraKeyParentData(
        align = align,
        offset = offset,
        size = size,
    )
}

@Composable
private fun ExtraKeysDragCanvas(
    modifier: Modifier = Modifier,
    presetKey: BuiltinPresetKey,
    extraWidgets: PersistentList<CustomWidget>,
    selectedIndex: Int,
    onSelectedIndexChanged: (Int) -> Unit,
    onExtraWidgetChanged: (Int, CustomWidget) -> Unit,
) {
    var panelSize by remember { mutableStateOf(IntSize.ZERO) }
    val backgroundPreset = remember(
        presetKey.textureSet,
        presetKey.controlStyle,
        presetKey.moveMethod,
        presetKey.sprintButtonLocation,
        presetKey.opacity,
        presetKey.scale,
        presetKey.topBar,
        presetKey.hiddenButtons,
    ) {
        presetKey.copy(extraWidgets = kotlinx.collections.immutable.persistentListOf()).preset.layout
    }

    Box(modifier = modifier) {
        // Non-interactive preview of built-in buttons so user can place keys around them
        Layout(
            modifier = Modifier.fillMaxSize(),
            measurePolicy = { measurables, constraints ->
                val size = IntSize(constraints.maxWidth, constraints.maxHeight)
                val childConstraint = constraints.copy(minWidth = 0, minHeight = 0)
                val placeables = measurables.map { it.measure(childConstraint) }
                layout(size) {
                    placeables.forEachIndexed { index, placeable ->
                        val parentData = measurables[index].parentData as ExtraKeyParentData
                        placeable.placeAt(
                            parentData.align.alignOffset(
                                windowSize = size,
                                size = parentData.size,
                                offset = parentData.offset,
                            )
                        )
                    }
                }
            },
        ) {
            for ((_, widgets, conditions) in backgroundPreset.layers) {
                if (!conditions.isFulfilled(ContextInput.EMPTY)) continue
                for (widget in widgets) {
                    top.fifthlight.touchcontroller.common.ui.control.ControllerWidget(
                        modifier = Modifier.then(ExtraKeyDataModifierNode(widget)),
                        widget = widget.cloneBase(opacity = (widget.opacity * 0.55f).coerceAtLeast(0.15f)),
                    )
                }
            }
        }

        // Interactive draggable layer for extra key widgets
        val selectedWidget = extraWidgets.getOrNull(selectedIndex)
        Layout(
            modifier = Modifier
                .fillMaxSize()
                .consumePress {
                    onSelectedIndexChanged(-1)
                },
            measurePolicy = { measurables, constraints ->
                val childConstraint = constraints.copy(minWidth = 0, minHeight = 0)
                val placeables = measurables.map { it.measure(childConstraint) }
                val width = constraints.maxWidth
                val height = constraints.maxHeight
                panelSize = IntSize(width, height)
                layout(width, height) {
                    placeables.forEachIndexed { index, placeable ->
                        val parentData = measurables[index].parentData as ExtraKeyParentData
                        placeable.placeAt(
                            parentData.align.alignOffset(
                                windowSize = IntSize(width, height),
                                size = parentData.size,
                                offset = parentData.offset,
                            )
                        )
                    }
                }
            },
        ) {
            fun Int.safeCoerceIn(min: Int, max: Int): Int = if (min > max) min else coerceIn(min, max)

            fun clampOffset(align: Align, widgetSize: IntSize, widgetOffset: IntOffset) = IntOffset(
                x = when (align) {
                    Align.LEFT_TOP, Align.LEFT_CENTER, Align.LEFT_BOTTOM,
                    Align.RIGHT_TOP, Align.RIGHT_CENTER, Align.RIGHT_BOTTOM ->
                        widgetOffset.x.safeCoerceIn(0, panelSize.width - widgetSize.width)

                    Align.CENTER_CENTER, Align.CENTER_BOTTOM, Align.CENTER_TOP ->
                        widgetOffset.x.safeCoerceIn(
                            -panelSize.width / 2 + widgetSize.width / 2,
                            panelSize.width / 2 - widgetSize.width / 2,
                        )
                },
                y = when (align) {
                    Align.LEFT_TOP, Align.CENTER_TOP, Align.RIGHT_TOP,
                    Align.LEFT_BOTTOM, Align.CENTER_BOTTOM, Align.RIGHT_BOTTOM ->
                        widgetOffset.y.safeCoerceIn(0, panelSize.height - widgetSize.height)

                    Align.LEFT_CENTER, Align.CENTER_CENTER, Align.RIGHT_CENTER ->
                        widgetOffset.y.safeCoerceIn(
                            -panelSize.height / 2 + widgetSize.height / 2,
                            panelSize.height / 2 - widgetSize.height / 2,
                        )
                },
            )

            var dragTotalOffset by remember(selectedIndex) { mutableStateOf(Offset.ZERO) }
            LaunchedEffect(selectedWidget) {
                dragTotalOffset = Offset.ZERO
            }

            for ((index, widget) in extraWidgets.withIndex()) {
                val borderModifier = if (index == selectedIndex) {
                    Modifier.innerLine(Colors.WHITE)
                } else {
                    Modifier.innerLine(Colors.YELLOW)
                }

                val widgetOffset = if (index == selectedIndex) {
                    val dragIntOffset = dragTotalOffset.toIntOffset()
                    val normalizedOffset = widget.align.normalizeOffset(dragIntOffset)
                    clampOffset(widget.align, widget.size(), normalizedOffset + widget.offset)
                } else {
                    null
                }

                val dragModifier = borderModifier.draggable(
                    onPress = { _, _ ->
                        if (index != selectedIndex) {
                            onSelectedIndexChanged(index)
                        }
                        dragTotalOffset = Offset.ZERO
                    },
                    onDrag = { relative, _ ->
                        dragTotalOffset += relative
                    },
                    onRelease = { _, _ ->
                        val currentOffset = widgetOffset ?: return@draggable
                        val widgetSize = widget.size()
                        val clampedOffset = clampOffset(widget.align, widgetSize, currentOffset)
                        val absolutePos = widget.align.alignOffset(panelSize, widgetSize, clampedOffset)
                        val newAlign = Align.fromPosition(
                            windowSize = panelSize,
                            size = widgetSize,
                            absolutePos = absolutePos,
                        )
                        val newOffset = newAlign.offsetAt(
                            windowSize = panelSize,
                            size = widgetSize,
                            absolutePos = absolutePos,
                        )
                        dragTotalOffset = Offset.ZERO
                        onExtraWidgetChanged(index, widget.copy(align = newAlign, offset = newOffset))
                    },
                )

                top.fifthlight.touchcontroller.common.ui.control.ControllerWidget(
                    modifier = Modifier
                        .then(ExtraKeyDataModifierNode(widget, widgetOffset))
                        .then(dragModifier),
                    widget = widget.copy(opacity = presetKey.opacity),
                )
            }
        }
    }
}

@Composable
fun PresetKeysConfigureScreen(
    key: BuiltinPresetKey,
    onKeyChanged: (BuiltinPresetKey) -> Unit,
    onBack: () -> Unit,
) {
    var currentKey by remember { mutableStateOf(key) }
    var activeTab by remember { mutableStateOf(PresetKeysTab.ADDED_KEYS) }
    var selectedIndex by remember { mutableStateOf(-1) }
    var showAddKeyDialog by remember { mutableStateOf(false) }

    fun updateKey(transform: BuiltinPresetKey.() -> BuiltinPresetKey) {
        val updated = currentKey.transform()
        currentKey = updated
        onKeyChanged(updated)
    }

    QuickKeyPickerDialog(
        visible = showAddKeyDialog,
        defaultOpacity = currentKey.opacity,
        onDismissRequest = { showAddKeyDialog = false },
        onKeyCreated = { newWidget ->
            updateKey { copy(extraWidgets = extraWidgets.add(newWidget)) }
            selectedIndex = currentKey.extraWidgets.lastIndex
        },
    )

    Scaffold(
        topBar = {
            AppBar(
                modifier = Modifier.fillMaxWidth(),
                leading = {
                    BackButton(
                        screenName = Text.translatable(Texts.SCREEN_PRESET_KEYS_TITLE),
                        onClick = onBack,
                    )
                },
                trailing = {
                    GuideButton(onClick = { showAddKeyDialog = true }) {
                        Text(Text.translatable(Texts.SCREEN_PRESET_KEYS_ADD_KEY))
                    }
                },
            )
        },
    ) { modifier ->
        Row(
            modifier = Modifier
                .background(LocalTouchControllerTheme.current.background)
                .then(modifier),
        ) {
            // Left: Interactive free-position drag canvas
            ExtraKeysDragCanvas(
                modifier = Modifier
                    .weight(6f)
                    .fillMaxHeight()
                    .border(LocalTouchControllerTheme.current.borderBackgroundDark),
                presetKey = currentKey,
                extraWidgets = currentKey.extraWidgets,
                selectedIndex = selectedIndex,
                onSelectedIndexChanged = { selectedIndex = it },
                onExtraWidgetChanged = { idx, updatedWidget ->
                    if (idx in currentKey.extraWidgets.indices) {
                        updateKey { copy(extraWidgets = extraWidgets.set(idx, updatedWidget)) }
                    }
                },
            )

            // Right: Organized sidebar for Added Keys & Default Buttons
            Column(
                modifier = Modifier
                    .weight(4f)
                    .fillMaxHeight()
                    .padding(4),
                verticalArrangement = Arrangement.spacedBy(4),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4),
                ) {
                    CheckButton(
                        modifier = Modifier.weight(1f),
                        checked = activeTab == PresetKeysTab.ADDED_KEYS,
                        onClick = { activeTab = PresetKeysTab.ADDED_KEYS },
                    ) {
                        Text(Text.translatable(Texts.SCREEN_PRESET_KEYS_TAB_ADDED))
                    }
                    CheckButton(
                        modifier = Modifier.weight(1f),
                        checked = activeTab == PresetKeysTab.DEFAULT_BUTTONS,
                        onClick = { activeTab = PresetKeysTab.DEFAULT_BUTTONS },
                    ) {
                        Text(Text.translatable(Texts.SCREEN_PRESET_KEYS_TAB_DEFAULTS))
                    }
                }

                when (activeTab) {
                    PresetKeysTab.ADDED_KEYS -> {
                        val selectedWidget = currentKey.extraWidgets.getOrNull(selectedIndex)
                        if (selectedWidget != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(2),
                                horizontalArrangement = Arrangement.spacedBy(4),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(Text.translatable(Texts.SCREEN_QUICK_KEY_PICKER_LABEL))
                                EditText(
                                    modifier = Modifier.weight(1f),
                                    value = selectedWidget.centerText ?: "",
                                    onValueChanged = { newText ->
                                        updateKey {
                                            copy(
                                                extraWidgets = extraWidgets.set(
                                                    selectedIndex,
                                                    selectedWidget.copy(
                                                        centerText = newText,
                                                        name = TranslatableName.Literal(newText),
                                                    )
                                                )
                                            )
                                        }
                                    },
                                )
                            }
                        }

                        if (currentKey.extraWidgets.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .border(LocalTouchControllerTheme.current.borderBackgroundDark),
                                alignment = Alignment.Center,
                            ) {
                                Text(Text.translatable(Texts.SCREEN_PRESET_KEYS_EMPTY_TIP))
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .verticalScroll()
                                    .border(LocalTouchControllerTheme.current.borderBackgroundDark)
                                    .padding(4),
                                verticalArrangement = Arrangement.spacedBy(2),
                            ) {
                                for ((index, widget) in currentKey.extraWidgets.withIndex()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Min),
                                    ) {
                                        ListButton(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight(),
                                            checked = index == selectedIndex,
                                            onClick = { selectedIndex = index },
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4),
                                            ) {
                                                AutoScaleControllerWidget(
                                                    modifier = Modifier.size(16),
                                                    widget = widget,
                                                )
                                                Text(
                                                    modifier = Modifier.weight(1f),
                                                    text = widget.name.getText(),
                                                )
                                            }
                                        }
                                        IconButton(
                                            modifier = Modifier
                                                .width(24)
                                                .fillMaxHeight(),
                                            drawableSet = LocalListButtonTheme.current.drawableSet.off,
                                            onClick = {
                                                updateKey {
                                                    copy(extraWidgets = extraWidgets.removeAt(index))
                                                }
                                                selectedIndex = when {
                                                    selectedIndex == index -> -1
                                                    selectedIndex > index -> selectedIndex - 1
                                                    else -> selectedIndex
                                                }
                                            },
                                        ) {
                                            Icon(Textures.icon_delete)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    PresetKeysTab.DEFAULT_BUTTONS -> {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll()
                                .border(LocalTouchControllerTheme.current.borderBackgroundDark)
                                .padding(6),
                            verticalArrangement = Arrangement.spacedBy(6),
                        ) {
                            for (button in BuiltinPresetKey.HiddenBuiltinButton.entries) {
                                val visible = button !in currentKey.hiddenButtons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        modifier = Modifier.weight(1f),
                                        text = Text.translatable(button.nameId),
                                    )
                                    Switch(
                                        value = visible,
                                        onValueChanged = { show ->
                                            updateKey {
                                                val updatedHidden: PersistentSet<BuiltinPresetKey.HiddenBuiltinButton> =
                                                    if (show) {
                                                        hiddenButtons.remove(button)
                                                    } else {
                                                        hiddenButtons.add(button)
                                                    }
                                                copy(hiddenButtons = updatedHidden)
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
