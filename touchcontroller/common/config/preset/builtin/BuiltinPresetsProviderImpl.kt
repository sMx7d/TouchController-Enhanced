/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.config.preset.builtin

import kotlinx.collections.immutable.toPersistentList
import top.fifthlight.mergetools.api.ActualConstructor
import top.fifthlight.mergetools.api.ActualImpl
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.assets.texture.set.BuiltInTextureItems
import top.fifthlight.touchcontroller.common.condition.compound.OrCondition
import top.fifthlight.touchcontroller.common.config.layout.ControllerLayout
import top.fifthlight.touchcontroller.common.config.layout.LayoutLayer
import top.fifthlight.touchcontroller.common.config.layout.controllerLayoutOf
import top.fifthlight.touchcontroller.common.config.preset.LayoutPreset
import top.fifthlight.touchcontroller.common.config.preset.builtin.key.BuiltinPresetKey
import top.fifthlight.touchcontroller.common.config.preset.builtin.key.BuiltinPresetsProvider
import top.fifthlight.touchcontroller.common.config.preset.info.PresetControlInfo
import top.fifthlight.touchcontroller.common.config.preset.topbar.TopBarWidgets
import top.fifthlight.touchcontroller.common.control.ControllerWidget
import top.fifthlight.touchcontroller.common.control.widget.boat.BoatButton
import top.fifthlight.touchcontroller.common.control.widget.custom.ButtonActiveTexture
import top.fifthlight.touchcontroller.common.control.widget.custom.ButtonTexture
import top.fifthlight.touchcontroller.common.control.widget.custom.CustomWidget
import top.fifthlight.touchcontroller.common.control.widget.dpad.DPad
import top.fifthlight.touchcontroller.common.control.widget.joystick.Joystick
import top.fifthlight.touchcontroller.common.util.name.TranslatableName

@ActualImpl(BuiltinPresetsProvider::class)
object BuiltinPresetsProviderImpl : BuiltinPresetsProvider {
    @JvmStatic
    @ActualConstructor
    fun of(): BuiltinPresetsProvider = BuiltinPresetsProviderImpl

    private fun isWidgetHidden(
        widget: ControllerWidget,
        hidden: Set<BuiltinPresetKey.HiddenBuiltinButton>,
    ): Boolean {
        if (hidden.isEmpty()) return false
        return when (widget) {
            is DPad, is Joystick -> BuiltinPresetKey.HiddenBuiltinButton.MOVEMENT in hidden
            is BoatButton -> BuiltinPresetKey.HiddenBuiltinButton.BOAT in hidden
            is CustomWidget -> when (val name = widget.name) {
                is TranslatableName.Translatable -> when (name.identifier) {
                    Texts.WIDGET_FORWARD_BUTTON_NAME -> BuiltinPresetKey.HiddenBuiltinButton.MOVEMENT in hidden
                    Texts.WIDGET_JUMP_BUTTON_NAME -> BuiltinPresetKey.HiddenBuiltinButton.JUMP in hidden
                    Texts.WIDGET_SNEAK_BUTTON_NAME -> BuiltinPresetKey.HiddenBuiltinButton.SNEAK in hidden
                    Texts.WIDGET_SPRINT_BUTTON_NAME -> BuiltinPresetKey.HiddenBuiltinButton.SPRINT in hidden
                    Texts.WIDGET_ATTACK_BUTTON_NAME -> BuiltinPresetKey.HiddenBuiltinButton.ATTACK in hidden
                    Texts.WIDGET_USE_BUTTON_NAME -> BuiltinPresetKey.HiddenBuiltinButton.USE in hidden
                    Texts.WIDGET_INVENTORY_BUTTON_NAME -> BuiltinPresetKey.HiddenBuiltinButton.INVENTORY in hidden
                    Texts.WIDGET_SHIELD_BUTTON_NAME -> BuiltinPresetKey.HiddenBuiltinButton.SHIELD in hidden
                    Texts.WIDGET_ASCEND_BUTTON_NAME,
                    Texts.WIDGET_DESCEND_BUTTON_NAME -> BuiltinPresetKey.HiddenBuiltinButton.ASCEND_DESCEND in hidden
                    else -> false
                }

                else -> false
            }

            else -> false
        }
    }

    override fun generate(key: BuiltinPresetKey): LayoutPreset {
        val textureSet = key.textureSet
        val layers = BuiltinLayers(
            textureSet = textureSet,
            topBarWidgets = key.topBar.widgets ?: TopBarWidgets.defaultAdded.toPersistentList(),
        )
        val sprintButton = when (key.sprintButtonLocation) {
            BuiltinPresetKey.SprintButtonLocation.NONE -> null
            BuiltinPresetKey.SprintButtonLocation.RIGHT_TOP -> layers.sprintRightTopButton
            BuiltinPresetKey.SprintButtonLocation.RIGHT -> layers.sprintRightButton
        }
        val controlStyle = key.controlStyle
        val basePreset = LayoutPreset(
            name = TranslatableName.Translatable(Texts.PRESET_NAME_BUILTIN),
            controlInfo = PresetControlInfo(
                splitControls = controlStyle is BuiltinPresetKey.ControlStyle.SplitControls,
                disableCrosshair = controlStyle !is BuiltinPresetKey.ControlStyle.SplitControls,
                disableTouchGesture = controlStyle is BuiltinPresetKey.ControlStyle.SplitControls && controlStyle.buttonInteraction,
            ),
            layout = controllerLayoutOf(
                layers.controlLayer,
                layers.interactionLayer.takeIf {
                    controlStyle is BuiltinPresetKey.ControlStyle.SplitControls && controlStyle.buttonInteraction
                },
                layers.normalLayer.getByKey(key) + sprintButton,
                layers.swimmingLayer.getByKey(key),
                layers.flyingLayer.getByKey(key),
                layers.onBoatLayer?.getByKey(key),
                layers.onMinecartLayer?.getByKey(key),
                layers.ridingOnEntityLayer.getByKey(key),
                layers.shieldLayer.getByKey(key).takeIf {
                    controlStyle !is BuiltinPresetKey.ControlStyle.SplitControls || !controlStyle.buttonInteraction
                },
            )
        ).let { preset ->
            if (key.hiddenButtons.isEmpty()) {
                preset
            } else {
                preset.copy(
                    layout = ControllerLayout(
                        preset.layout.layers.map { layer ->
                            layer.copy(
                                widgets = layer.widgets
                                    .filterNot { isWidgetHidden(it, key.hiddenButtons) }
                                    .toPersistentList()
                            )
                        }.toPersistentList()
                    )
                )
            }
        }.mapWidgets { widget ->
            when (widget) {
                is CustomWidget -> {
                    if ((widget.normalTexture as? ButtonTexture.Fixed)?.texture?.textureItem == BuiltInTextureItems.inventory) {
                        return@mapWidgets widget
                    }

                    fun scaleTexture(scale: Float, texture: ButtonTexture) = when (texture) {
                        is ButtonTexture.Fixed -> texture.copy(scale = texture.scale * scale)
                        else -> texture
                    }

                    fun scaleActiveTexture(scale: Float, texture: ButtonActiveTexture) = when (texture) {
                        is ButtonActiveTexture.Texture -> ButtonActiveTexture.Texture(
                            scaleTexture(
                                scale,
                                texture.texture
                            )
                        )

                        else -> texture
                    }
                    widget.copy(
                        normalTexture = scaleTexture(key.scale, widget.normalTexture),
                        activeTexture = scaleActiveTexture(key.scale, widget.activeTexture),
                    )
                }

                is DPad -> run {
                    val isClassic = textureSet.classic
                    widget.copy(
                        size = widget.size * key.scale,
                        textureSet = textureSet,
                        padding = if (isClassic) 4 else -1,
                        showBackwardButton = !isClassic,
                    )
                }

                is Joystick -> widget.copy(
                    size = widget.size * key.scale,
                    stickSize = widget.stickSize * key.scale,
                    textureSet = textureSet,
                )

                is BoatButton -> widget.copy(
                    size = widget.size * key.scale,
                    textureSet = textureSet,
                )

                else -> widget
            }.cloneBase(
                opacity = key.opacity,
                offset = (widget.offset.toOffset() * key.scale).toIntOffset(),
            )
        }
        if (key.extraWidgets.isEmpty()) {
            return basePreset
        }
        val extraLayer = LayoutLayer(
            name = TranslatableName.Translatable(Texts.LAYER_CUSTOM_KEYS_NAME),
            condition = OrCondition(),
            widgets = key.extraWidgets.map { it.cloneBase(opacity = key.opacity) }.toPersistentList(),
        )
        return basePreset.copy(
            layout = ControllerLayout(
                basePreset.layout.layers.add(extraLayer),
            )
        )
    }
}
