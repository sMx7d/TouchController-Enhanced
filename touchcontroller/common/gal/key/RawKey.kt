/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.gal.key

enum class RawKeyCategory(val displayName: String) {
    FUNCTION("Function"),
    CONTROL("Control & Navigation"),
    MODIFIER("Modifiers"),
    NUMBER("Numbers"),
    LETTER("Letters"),
    SYMBOL("Symbols"),
}

enum class RawKey(
    val keyCode: Int,
    val displayName: String,
    val shortLabel: String = displayName,
    val category: RawKeyCategory,
) {
    // Function keys
    F1(290, "F1", category = RawKeyCategory.FUNCTION),
    F2(291, "F2", category = RawKeyCategory.FUNCTION),
    F3(292, "F3", category = RawKeyCategory.FUNCTION),
    F4(293, "F4", category = RawKeyCategory.FUNCTION),
    F5(294, "F5", category = RawKeyCategory.FUNCTION),
    F6(295, "F6", category = RawKeyCategory.FUNCTION),
    F7(296, "F7", category = RawKeyCategory.FUNCTION),
    F8(297, "F8", category = RawKeyCategory.FUNCTION),
    F9(298, "F9", category = RawKeyCategory.FUNCTION),
    F10(299, "F10", category = RawKeyCategory.FUNCTION),
    F11(300, "F11", category = RawKeyCategory.FUNCTION),
    F12(301, "F12", category = RawKeyCategory.FUNCTION),

    // Control & Navigation
    ESCAPE(256, "Escape", "Esc", RawKeyCategory.CONTROL),
    TAB(258, "Tab", "Tab", RawKeyCategory.CONTROL),
    ENTER(257, "Enter", "Ent", RawKeyCategory.CONTROL),
    SPACE(32, "Space", "Spc", RawKeyCategory.CONTROL),
    BACKSPACE(259, "Backspace", "Bksp", RawKeyCategory.CONTROL),
    DELETE(261, "Delete", "Del", RawKeyCategory.CONTROL),
    INSERT(260, "Insert", "Ins", RawKeyCategory.CONTROL),
    HOME(268, "Home", "Home", RawKeyCategory.CONTROL),
    END(269, "End", "End", RawKeyCategory.CONTROL),
    PAGE_UP(266, "Page Up", "PgUp", RawKeyCategory.CONTROL),
    PAGE_DOWN(267, "Page Down", "PgDn", RawKeyCategory.CONTROL),
    UP(265, "Up Arrow", "Up", RawKeyCategory.CONTROL),
    DOWN(264, "Down Arrow", "Down", RawKeyCategory.CONTROL),
    LEFT(263, "Left Arrow", "Left", RawKeyCategory.CONTROL),
    RIGHT(262, "Right Arrow", "Right", RawKeyCategory.CONTROL),
    CAPS_LOCK(280, "Caps Lock", "Caps", RawKeyCategory.CONTROL),

    // Modifiers
    LEFT_SHIFT(340, "Left Shift", "Shift", RawKeyCategory.MODIFIER),
    RIGHT_SHIFT(344, "Right Shift", "RShift", RawKeyCategory.MODIFIER),
    LEFT_CTRL(341, "Left Ctrl", "Ctrl", RawKeyCategory.MODIFIER),
    RIGHT_CTRL(345, "Right Ctrl", "RCtrl", RawKeyCategory.MODIFIER),
    LEFT_ALT(342, "Left Alt", "Alt", RawKeyCategory.MODIFIER),
    RIGHT_ALT(346, "Right Alt", "RAlt", RawKeyCategory.MODIFIER),

    // Numbers
    KEY_1(49, "1", category = RawKeyCategory.NUMBER),
    KEY_2(50, "2", category = RawKeyCategory.NUMBER),
    KEY_3(51, "3", category = RawKeyCategory.NUMBER),
    KEY_4(52, "4", category = RawKeyCategory.NUMBER),
    KEY_5(53, "5", category = RawKeyCategory.NUMBER),
    KEY_6(54, "6", category = RawKeyCategory.NUMBER),
    KEY_7(55, "7", category = RawKeyCategory.NUMBER),
    KEY_8(56, "8", category = RawKeyCategory.NUMBER),
    KEY_9(57, "9", category = RawKeyCategory.NUMBER),
    KEY_0(48, "0", category = RawKeyCategory.NUMBER),

    // Letters
    A(65, "A", category = RawKeyCategory.LETTER),
    B(66, "B", category = RawKeyCategory.LETTER),
    C(67, "C", category = RawKeyCategory.LETTER),
    D(68, "D", category = RawKeyCategory.LETTER),
    E(69, "E", category = RawKeyCategory.LETTER),
    F(70, "F", category = RawKeyCategory.LETTER),
    G(71, "G", category = RawKeyCategory.LETTER),
    H(72, "H", category = RawKeyCategory.LETTER),
    I(73, "I", category = RawKeyCategory.LETTER),
    J(74, "J", category = RawKeyCategory.LETTER),
    K(75, "K", category = RawKeyCategory.LETTER),
    L(76, "L", category = RawKeyCategory.LETTER),
    M(77, "M", category = RawKeyCategory.LETTER),
    N(78, "N", category = RawKeyCategory.LETTER),
    O(79, "O", category = RawKeyCategory.LETTER),
    P(80, "P", category = RawKeyCategory.LETTER),
    Q(81, "Q", category = RawKeyCategory.LETTER),
    R(82, "R", category = RawKeyCategory.LETTER),
    S(83, "S", category = RawKeyCategory.LETTER),
    T(84, "T", category = RawKeyCategory.LETTER),
    U(85, "U", category = RawKeyCategory.LETTER),
    V(86, "V", category = RawKeyCategory.LETTER),
    W(87, "W", category = RawKeyCategory.LETTER),
    X(88, "X", category = RawKeyCategory.LETTER),
    Y(89, "Y", category = RawKeyCategory.LETTER),
    Z(90, "Z", category = RawKeyCategory.LETTER),

    // Symbols
    GRAVE(96, "Grave (`)", "`", RawKeyCategory.SYMBOL),
    MINUS(45, "Minus (-)", "-", RawKeyCategory.SYMBOL),
    EQUAL(61, "Equal (=)", "=", RawKeyCategory.SYMBOL),
    LEFT_BRACKET(91, "Left Bracket ([)", "[", RawKeyCategory.SYMBOL),
    RIGHT_BRACKET(93, "Right Bracket (])", "]", RawKeyCategory.SYMBOL),
    BACKSLASH(92, "Backslash (\\)", "\\", RawKeyCategory.SYMBOL),
    SEMICOLON(59, "Semicolon (;)", ";", RawKeyCategory.SYMBOL),
    APOSTROPHE(39, "Apostrophe (')", "'", RawKeyCategory.SYMBOL),
    COMMA(44, "Comma (,)", ",", RawKeyCategory.SYMBOL),
    PERIOD(46, "Period (.)", ".", RawKeyCategory.SYMBOL),
    SLASH(47, "Slash (/)", "/", RawKeyCategory.SYMBOL);

    companion object {
        private val byCode = entries.associateBy { it.keyCode }
        val byCategory: Map<RawKeyCategory, List<RawKey>> = entries.groupBy { it.category }

        fun fromKeyCode(keyCode: Int): RawKey? = byCode[keyCode]

        fun displayNameFor(keyCode: Int): String = byCode[keyCode]?.displayName ?: "Key $keyCode"

        fun shortLabelFor(keyCode: Int): String = byCode[keyCode]?.shortLabel ?: "K$keyCode"
    }
}
