/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.gal.key

import top.fifthlight.combine.core.data.Text
import top.fifthlight.mergetools.api.ExpectFactory
import kotlin.uuid.Uuid

enum class DefaultKeyBindingType {
    ATTACK,

    USE,

    INVENTORY,

    SWAP_HANDS,

    SNEAK,

    SPRINT,

    JUMP,

    PLAYER_LIST,

    LEFT,

    RIGHT,

    UP,

    DOWN,
}

interface KeyBindingEventsHandler {
    fun onKeyClicked(state: KeyBindingState)

    @ExpectFactory
    interface Factory {
        fun of(): KeyBindingEventsHandler
    }

    companion object: KeyBindingEventsHandler by KeyBindingEventsHandlerFactory.of()
}

abstract class KeyBindingState {
    abstract val id: String
    abstract val name: Text
    abstract val categoryId: String
    abstract val categoryName: Text

    // Click for once. You probably don't want to use this as it only increases press count, without actually pressing
    // the button. If it causes problems, use clicked = true instead.
    open fun click() {
        KeyBindingEventsHandler.onKeyClicked(this)
    }

    abstract fun haveClickCount(): Boolean

    private var passedClientTick = false
    private var wasClicked: Boolean = false

    fun renderTick(renderTick: Int) {
        lockedUuids.values.removeIf { it < renderTick - 1 }
        if (passedClientTick) {
            wasClicked = clicked || locked
            clicked = false
            passedClientTick = false
        }
    }

    fun clientTick(clientTick: Int) {
        passedClientTick = true
    }

    // Click for one tick (client tick). It will be reset every tick.
    var clicked: Boolean = false
        set(value) {
            if (!locked && !wasClicked && !field && value) {
                click()
            }
            field = value
        }

    protected val lockedUuids = mutableMapOf<Uuid, Int>()

    val locked: Boolean
        get() = lockedUuids.isNotEmpty()

    fun addLock(uuid: Uuid, renderTick: Int) {
        if (!clicked && !locked && !wasClicked) {
            click()
        }
        lockedUuids[uuid] = renderTick
    }

    fun clearLock() {
        lockedUuids.clear()
    }

    fun clearLock(uuid: Uuid) {
        lockedUuids.remove(uuid)
    }

    fun getLock(uuid: Uuid) = lockedUuids[uuid] != null

    fun refreshLock(uuid: Uuid, renderTick: Int) {
        val lastTick = lockedUuids[uuid]
        if (lastTick != null) {
            lockedUuids[uuid] = renderTick
        }
    }

    companion object Empty : KeyBindingState() {
        override val id: String = "empty"
        override val name: Text
            get() = Text.empty()
        override val categoryId: String = "empty"
        override val categoryName: Text
            get() = Text.empty()

        override fun haveClickCount() = false
    }
}

class RawKeyState(
    val keyCode: Int,
    private val onKeyAction: (keyCode: Int, pressed: Boolean) -> Unit,
) {
    private var passedClientTick = false
    private var isDown = false

    private fun updateDownState() {
        val shouldBeDown = clicked || locked
        if (shouldBeDown != isDown) {
            isDown = shouldBeDown
            onKeyAction(keyCode, shouldBeDown)
        }
    }

    fun tap() {
        onKeyAction(keyCode, true)
        onKeyAction(keyCode, false)
    }

    fun renderTick(renderTick: Int) {
        lockedUuids.values.removeIf { it < renderTick - 1 }
        if (passedClientTick) {
            clicked = false
            passedClientTick = false
        }
        updateDownState()
    }

    fun clientTick(clientTick: Int) {
        passedClientTick = true
    }

    var clicked: Boolean = false
        set(value) {
            field = value
            updateDownState()
        }

    private val lockedUuids = mutableMapOf<Uuid, Int>()

    val locked: Boolean
        get() = lockedUuids.isNotEmpty()

    fun addLock(uuid: Uuid, renderTick: Int) {
        lockedUuids[uuid] = renderTick
        updateDownState()
    }

    fun clearLock() {
        lockedUuids.clear()
        updateDownState()
    }

    fun clearLock(uuid: Uuid) {
        lockedUuids.remove(uuid)
        updateDownState()
    }

    fun getLock(uuid: Uuid) = lockedUuids[uuid] != null

    fun refreshLock(uuid: Uuid, renderTick: Int) {
        val lastTick = lockedUuids[uuid]
        if (lastTick != null) {
            lockedUuids[uuid] = renderTick
        }
    }
}

interface KeyBindingHandler {
    fun renderTick(renderTick: Int) {
        for (state in getExistingStates()) {
            state.renderTick(renderTick)
        }
        for (state in getExistingRawKeyStates()) {
            state.renderTick(renderTick)
        }
    }

    fun clientTick(clientTick: Int) {
        for (state in getExistingStates()) {
            state.clientTick(clientTick)
        }
        for (state in getExistingRawKeyStates()) {
            state.clientTick(clientTick)
        }
    }

    fun getState(type: DefaultKeyBindingType): KeyBindingState
    fun getState(id: String): KeyBindingState?
    fun getAllStates(): Map<String, KeyBindingState>
    fun getExistingStates(): Collection<KeyBindingState>

    fun getRawKeyState(keyCode: Int): RawKeyState? = null
    fun getExistingRawKeyStates(): Collection<RawKeyState> = emptyList()

    fun mapDefaultType(type: DefaultKeyBindingType) = getState(type).id

    object Empty : KeyBindingHandler {
        override fun getState(type: DefaultKeyBindingType) = KeyBindingState.Empty
        override fun getState(id: String): KeyBindingState? = null
        override fun getAllStates(): Map<String, KeyBindingState> = mapOf()
        override fun getExistingStates(): Collection<KeyBindingState> = listOf()
    }

    @ExpectFactory
    interface Factory {
        fun of(): KeyBindingHandler
    }
}
