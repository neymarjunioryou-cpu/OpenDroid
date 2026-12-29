# OpenDroid

OpenDroid is an Android assistant project focused on helping people get things done across the apps they already use. The aim is to bring voice and text interaction, on-screen understanding and user-approved actions into one app that is practical on everyday phones.

The project is being developed for Android first. ARM64 and 32-bit ARM (`armeabi-v7a`) are both target architectures. Other platforms will need their own interfaces and system integrations; an Android APK is not a cross-platform desktop or iOS build.

## What it is intended to do

- Accept requests by text or voice.
- Understand on-screen content when the user starts a screen-sharing session.
- Use Android Accessibility for actions the user has enabled.
- Show a plan before acting, report progress, and let the user pause or stop a task.
- Connect to different AI providers, including OpenAI-compatible endpoints and custom model servers.
- Keep conversations, settings and reusable workflows on the device where practical.
- Offer a floating assistant interface without hiding when screen access or automation is active.

Actions that could affect accounts, purchases, messages, files or other sensitive data should require an appropriate review or confirmation. OpenDroid will not bypass Android permission prompts or operate secretly.

## Development status

This repository is at the start of implementation. The README and integration notes describe the intended direction; they are not evidence that those features are already working. The first engineering task is to establish a maintainable Android codebase and a repeatable build for both ARM ABIs.

[The integration catalogue](docs/INTEGRATION_CATALOG.md) tracks the projects under review. [The Android architecture and build plan](docs/ANDROID_PLAN.md) records the compatibility requirements and implementation sequence.

## Build targets

| Target | Status |
| --- | --- |
| Android ARM64 (`arm64-v8a`) | Planned; build and device verification required |
| Android 32-bit ARM (`armeabi-v7a`) | Planned; native dependency audit required |
| Android x86_64 emulator | CI/testing target |
| Windows, Linux, macOS and iOS | Separate clients or adapters; not part of the Android APK |

The minimum Android version and final APK variants will be set after the source and dependency audit. No device compatibility claim will be made until the APK has been built and tested.

## Contributing

Changes should be small enough to review and test. Keep third-party notices with the code they cover, document any added permissions, and include build or test results with platform-specific changes. Do not add API keys, signing credentials or personal tokens to the repository.

## Project links

- [Integration catalogue](docs/INTEGRATION_CATALOG.md)
- [Android plan](docs/ANDROID_PLAN.md)
- [Source review: Freedive](https://github.com/LarryWg/freedive)
