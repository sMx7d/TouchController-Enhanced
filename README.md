# TouchController-Enhanced (1.21.1 NeoForge)

An enhanced fork of **[TouchController](https://github.com/TouchController/TouchController)** designed so you can play **Minecraft 1.21.1 (NeoForge)** on a tablet browser without ever needing a virtual keyboard.

> **Upstream credit:** Forked from [TouchController/TouchController](https://github.com/TouchController/TouchController) (`0.3.2`) by `fifth_light` and contributors. Licensed under **LGPL-3.0-or-later**.

---

## What's New in TouchController-Enhanced

### 1. Add Any Key to the HUD (Game Keybindings + Raw Keyboard Keys)
- **Game Keybindings:** Pick any vanilla or modded Minecraft `KeyBinding`, grouped by category.
- **Raw Keyboard Keys:** Trigger physical GLFW keys that don't have a Minecraft keybinding (`F1–F12`, `Esc`, `Tab`, `Enter`, `Space`, arrows, `Shift`/`Ctrl`/`Alt`, `0–9`, `A–Z`, symbols).
- **Trigger Modes:** Every added key button supports:
  - **Hold** — held down while your finger is on it
  - **Tap** — single key press
  - **Toggle** — tap once to lock/hold, tap again to release
- **Searchable Picker & Custom Labels:** Search keys by name, give each button a short custom label (e.g. `F3`, `Q`, `Tab`), and add/remove keys with one tap.

### 2. Works in Both Preset Mode and Custom Layout Mode
- **Built-in Preset Mode (`Touch Settings → Control Presets → Customize keys & buttons`):**
  - **Added keys tab:** Add, select, rename, or delete extra key buttons.
  - **Free-position drag canvas:** Drag any added key freely anywhere on screen over a preview of your default buttons (with automatic anchor alignment so buttons stay in place when resizing).
  - **Default buttons tab:** Toggle built-in HUD buttons on/off (`Movement`, `Jump`, `Sneak / Dismount`, `Sprint`, `Attack`, `Use`, `Inventory`, `Shield`, `Boat controls`, `Ascend / Descend`).
- **Custom Layout Editor (`Touch Settings → Custom Layout → Widgets`):**
  - Quick **`+ Add Key`** button to drop a pre-labeled, pre-wired key widget directly onto the current layer.
  - New **Keyboard key** trigger option in **Properties → Trigger**.

### 3. Non-Overlaid `X` / `Esc` Close Button for Menus & Modded Screens
- Automatically injects a `20×20` **`X`** button on closable vanilla and modded screens (`AbstractContainerScreen`, menus, inventories, chests, modded tabs).
- Placed **outside** container GUI frames and checked recursively against existing widget and container bounds so it does not overlap slots or modded tabs.
- Sends an `Esc` key event first (so sub-tabs and search bars back out cleanly) and falls back to `screen.onClose()`.
- Skips the Title Screen, loading screens, and TouchController's own settings screens.
- Toggleable in **Touch Settings → Regular → Menu close button (X / Esc)**.

---

## Requirements

- **Minecraft:** `1.21.1`
- **Mod Loader:** **NeoForge**
- **Required Dependency:** [Kotlin for Forge](https://modrinth.com/mod/kotlin-for-forge)

---

## Installation

1. Install **NeoForge** for Minecraft `1.21.1`.
2. Download **[Kotlin for Forge](https://modrinth.com/mod/kotlin-for-forge)** for `1.21.1` NeoForge and place it in your `mods` folder.
3. Download **`TouchController-neoforge-1.21.1-custom.jar`** from [Releases](https://github.com/sMx7d/TouchController-Enhanced/releases) and place it in your `mods` folder (remove any older TouchController JAR first).
4. Launch Minecraft.

---

## Usage

| Goal | Where to go |
| --- | --- |
| Add/remove keys in **Preset mode** | `Controls → Touch Settings… → Control Presets → Customize keys & buttons` |
| Move added keys | Drag them directly on the preview canvas in **Customize keys & buttons** |
| Hide default HUD buttons | **Customize keys & buttons → Default buttons** tab |
| Add a key in **Custom Layout mode** | `Touch Settings… → Custom Layout → Widgets → + Add Key` |
| Toggle the `X` / `Esc` menu button | `Touch Settings… → Regular → Menu close button (X / Esc)` |

---

## Building from Source

This repository uses **Bazel** (via [Bazelisk](https://github.com/bazelbuild/bazelisk)) — there is no Gradle setup.

### Prerequisites
- [Bazelisk](https://github.com/bazelbuild/bazelisk)
- Android SDK (`build-tools >= 35.0.0`) and Android NDK, with `ANDROID_HOME` and `ANDROID_NDK_HOME` set
- **Windows:** Keep the checkout in a **short ASCII-only path** (no spaces or non-ASCII characters, e.g. `C:\tc_build`), and set `BAZEL_SH` to Git Bash (`C:\Program Files\Git\bin\bash.exe`) with `MSYS_NO_PATHCONV=1`.

### Build the 1.21.1 NeoForge JAR
```bash
bazel build --worker_max_instances=2 //touchcontroller/neoforge:neoforge_1_21_1
```

The output JAR is generated at:
```text
bazel-bin/touchcontroller/neoforge/neoforge_1_21_1.jar
```

> **Tip:** The upstream `//touchcontroller/neoforge` target builds *all* supported Minecraft versions at once and can hit `OutOfMemoryError` on lower-RAM machines. Building `//touchcontroller/neoforge:neoforge_1_21_1` compiles only `1.21.1` NeoForge.

See [ENVIRONMENT_SETUP.md](ENVIRONMENT_SETUP.md) for upstream environment details.

---

## License

This project follows the upstream **GNU Lesser General Public License v3.0 or later (`LGPL-3.0-or-later`)**. See [touchcontroller/LICENSE](touchcontroller/LICENSE).
