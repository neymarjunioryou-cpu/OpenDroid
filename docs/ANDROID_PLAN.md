# Android architecture and build plan

## Platform priorities

OpenDroid is an Android application first. The Android codebase should build for both:

- `arm64-v8a` (64-bit ARM)
- `armeabi-v7a` (32-bit ARM)

The 32-bit ABI is a deliberate compatibility target, not an afterthought. Native libraries, SDKs, WebRTC components, model runtimes and prebuilt binaries must be checked individually. A Gradle ABI filter alone does not make an ARM32 build compatible.

Windows, Linux, macOS and iOS support will require separate clients or platform adapters around shared protocols. Android Accessibility and MediaProjection cannot be reused as-is on those systems.

## Proposed module boundaries

1. **Android app and presentation** — onboarding, chat, settings, floating assistant and task timeline.
2. **Assistant core** — request lifecycle, conversation context, cancellation and structured task state.
3. **Provider layer** — provider registry, OpenAI-compatible HTTP transport, model metadata and secure credential access.
4. **Perception layer** — explicit screen-sharing sessions, OCR, screenshot handling and visual context.
5. **Android action adapter** — Accessibility-based UI actions, app launching and navigation, subject to Android's permission model.
6. **Safety and review** — action previews, confirmation gates, visible active-session state, pause and stop.
7. **Storage** — conversations, user settings and reusable workflows, with export and deletion controls.

The core should communicate through narrow interfaces. Android-only services must not leak into provider or planning code.

## Build and test sequence

1. Establish the Gradle project and pin the Android Gradle Plugin, Kotlin and SDK versions.
2. Build debug APKs for both ARM ABIs in GitHub Actions.
3. Inspect the APK contents to confirm the expected native libraries are present for each ABI.
4. Run unit tests and Android emulator smoke tests.
5. Install and exercise both variants on physical ARM64 and ARM32 devices where available.
6. Add features in small increments, keeping the build green.

## Resource constraints

The app should remain usable on phones with 4 GB RAM. Avoid bundling large local models or unnecessary native runtimes in the base APK. Heavy or optional capabilities should be modular and downloaded only when the user chooses them. Network model use may incur provider limits or charges; OpenDroid cannot promise unlimited free inference.

## Permission and action model

- Ask for Accessibility, microphone, overlay and MediaProjection permissions only when a feature needs them.
- Explain what each permission enables before opening Android's system settings or consent screen.
- Keep screen capture and automation visibly active while running.
- Present a task plan and allow cancellation before consequential actions.
- Verify the result where possible; report uncertainty instead of claiming success.
- Never attempt to evade Android security boundaries or silently control a device.

## Current state

The repository currently contains project documentation only. The Freedive source is being evaluated as a possible Android base; it has not yet been copied into this repository. No APK has been produced by this project yet.
