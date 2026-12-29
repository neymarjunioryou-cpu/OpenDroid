# OpenDroid

OpenDroid is an Android assistant project focused on voice and text control, on-screen understanding, and user-approved actions across apps.

The aim is to bring the useful parts of mobile computer-use projects into one Android app, without making the phone depend on a desktop companion or a paid assistant subscription. OpenDroid is being designed for ordinary Android devices as well as newer hardware.

This repository is under active development. It is not a finished app yet, and there is no release APK at this stage.

## What we're building

- A chat interface for voice and text requests.
- A floating assistant that can be opened over other apps.
- Screen understanding through Android's user-granted capture APIs.
- App interaction through an explicitly enabled Accessibility service.
- A task runner that shows planned actions, progress, results, and errors.
- Pause and stop controls that remain easy to reach.
- Multiple AI providers, including OpenAI-compatible API endpoints.
- Model and endpoint selection, with API credentials stored using Android's secure storage facilities.
- Conversation history and reusable user-created workflows.
- A lightweight mode for basic commands that do not need an AI request.

The intention is to make these parts work together as one coherent application, rather than ship a collection of unrelated tools.

## Device support

The initial compatibility targets are:

| Android ABI | Target |
| --- | --- |
| `armeabi-v7a` | Required |
| `arm64-v8a` | Required |

Both targets need to be built and tested independently. A successful build does not by itself prove that screen capture, speech, overlays, or accessibility actions work correctly on a physical device.

The project should remain usable on devices with limited memory. Heavy models and optional components must not be required for the basic app to start.

## Permissions and control

OpenDroid will ask for Android permissions when a feature needs them. Screen capture, microphone access, overlays, and Accessibility are separate capabilities and should be explained before they are enabled.

Actions that affect accounts, messages, payments, security settings, or other sensitive areas should require a clear confirmation. The user must be able to see when an automation session is active and stop it. OpenDroid will not attempt to bypass Android permission prompts or protected system boundaries.

## Project status

The repository is at the planning and foundation stage. The README and integration notes describe the intended direction; they are not claims that the listed features are already implemented.

Current priorities:

1. Review existing mobile and desktop agent projects and their licences.
2. Select an Android codebase that can be maintained as the core application.
3. Establish reproducible debug builds for both Android ABIs.
4. Add provider configuration and secure credential handling.
5. Build the floating assistant and permission flows.
6. Implement visible, cancellable tasks and verify results.
7. Test on real devices, including lower-memory ARM32 hardware.

Progress will be recorded against working builds and tests, not just planned features.

## Project research

The initial research list includes Android agents, iOS projects, desktop computer-use tools, and cross-platform experiments. They are not all Android applications and cannot all be copied into one APK. The integration review tracks which projects provide reusable Android code, which offer ideas worth implementing, and which are not suitable for direct inclusion.

See [the integration review](docs/INTEGRATION_REVIEW.md).

## Building

Build instructions will be added once the Android project structure and Gradle toolchain have been selected and checked in. The repository does not currently contain a verified application build.

## Contributing

Issues and focused pull requests are welcome. Please include the device model, Android version, ABI, steps to reproduce, and relevant logs when reporting a build or runtime problem.

## Licensing

OpenDroid's own licence and each incorporated component's licence will be documented separately. Third-party copyright notices and required licence texts will be kept with the code they cover.