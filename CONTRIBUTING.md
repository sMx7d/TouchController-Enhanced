# Contributing to TouchController-Enhanced

Thank you for helping improve this fork!

## Reporting Issues
- Include your **Minecraft version**, **NeoForge version**, **TouchController-Enhanced JAR version**, and whether you're using **Built-in Preset** or **Custom Layout** mode.
- If the `X` / `Esc` close button is missing or overlapping on a specific screen, please name the **mod and screen** and attach `logs/latest.log` if there is an error.

## Pull Requests
1. Fork the repository and create a branch for your change.
2. Keep changes focused and follow the existing Kotlin/Java code style and `LGPL-3.0-or-later` SPDX headers.
3. Add any new UI strings to `touchcontroller/resources/lang/en_us.json`.
4. Verify your build succeeds with:
   ```bash
   bazel build --worker_max_instances=2 //touchcontroller/neoforge:neoforge_1_21_1
   ```
5. Open a pull request describing what changed and how you tested it in-game.
