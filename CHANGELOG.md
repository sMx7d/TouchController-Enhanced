# Changelog

All notable changes in **TouchController-Enhanced** on top of upstream **TouchController `0.3.2`**.

## Unreleased — 1.21.1 NeoForge Custom Build

### Added
- **Raw Keyboard Key Support (`RawKey` / `RawKeyState`)**
  - Added GLFW key definitions for `F1–F12`, `Esc`, `Tab`, `Enter`, `Space`, `Backspace`, `Delete`, `Insert`, `Home`, `End`, `Page Up/Down`, arrow keys, `Caps Lock`, `Shift`/`Ctrl`/`Alt`, `0–9`, `A–Z`, and symbols.
  - Dispatches native key press/release events through Minecraft `KeyboardHandler` for `1.21.1`.
  - Added `WidgetTriggerAction.RawKey` (`Click` & `Lock`) and `ButtonTrigger.pressRawKey` with Kondor JSON serialization.
- **Quick Key Picker Dialog**
  - Unified picker with **Game keybindings** and **Keyboard keys** tabs, search bar, custom label field, and **Hold / Tap / Toggle** mode selector.
- **Built-in Preset Key & Button Editor (`Customize keys & buttons`)**
  - Added `extraWidgets` and `hiddenButtons` fields to `BuiltinPresetKey` with JSON serialization.
  - Interactive free-position drag canvas displaying default buttons as a background reference.
  - **Added keys** tab for adding, renaming, selecting, and deleting extra keys.
  - **Default buttons** tab for toggling visibility of built-in HUD controls (`Movement`, `Jump`, `Sneak`, `Sprint`, `Attack`, `Use`, `Inventory`, `Shield`, `Boat`, `Ascend / Descend`).
- **Custom Layout Editor Improvements**
  - Added **`+ Add Key`** shortcut to the **Widgets** tab.
  - Added **Keyboard key** trigger option in widget **Properties → Trigger**.
- **Non-Overlaid Menu Close Button (`X` / `Esc`)**
  - Added `ScreenCloseButtonMixin` and `AbstractContainerScreenAccessor` for `1.21.1` to place a `20×20` `X` button outside container GUI frames and away from existing widgets/nested tab containers.
  - Sends `Esc` first and falls back to `screen.onClose()`.
  - Added **Menu close button (X / Esc)** toggle in **Regular Settings** (`RegularConfig.showMenuCloseButton`, enabled by default).
- **1.21.1-Only NeoForge Bazel Target & CI Workflow**
  - Added `//touchcontroller/neoforge:neoforge_1_21_1` target and `.github/workflows/build-neoforge-1.21.1.yml`.
- **Translations**
  - Added English UI strings for all new controls and settings in `touchcontroller/resources/lang/en_us.json`.

### Fixed
- Constructed `ControllerLayout(...)` directly instead of calling `.copy(...)` in `BuiltinPresetsProviderImpl.kt` (`ControllerLayout` is a `@JvmInline value class`).
- Guarded `ButtonTrigger` raw key tap fallback so quick taps do not fire a duplicate press when `clicked` is already active.
