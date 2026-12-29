# OpenDroid

OpenDroid is an Android assistant project focused on voice and text interaction, configurable AI providers, screen understanding, and user-approved Android actions.

**Status: first OpenDroid-authored product features are implemented; the native automation engine is still in development.** The repository retains a separately attributed Android foundation derived from [Freedive](https://github.com/LarryWg/Freedive), pinned at upstream commit `231a5fb9155ac2b49ae3afd0502310d77be811e8`. The upstream MIT licence is preserved. Inherited automation code is not presented as original OpenDroid implementation.

## What OpenDroid owns today

- A native OpenDroid launcher/home screen and original adaptive launcher icon.
- A provider registry for multiple OpenAI-compatible API endpoints.
- Local provider profiles with API keys encrypted using Android Keystore AES-GCM.
- A provider connection test using `GET /models`; this does not send a chat completion.
- A native chat screen that uses the selected provider and sends `POST /chat/completions`.
- A stop control that cancels an active network request.
- Android CI that builds the Control variant and requires both ARM32 and ARM64 native libraries.

The provider and chat implementation is OpenDroid-authored. It is distinct from the inherited Freedive provider settings and assistant UI.

## Product direction

OpenDroid is intended to become a coherent Android assistant, not just a renamed upstream project. Planned capabilities include screen understanding through Android's user-granted capture APIs, Android app interaction through a separately enabled Accessibility service, a task planner that previews intended actions, visible progress and evidence, cancellation, result verification, conversation history, reusable workflows, and local commands that do not require an AI request.

These remain development goals unless identified as implemented above.

## Current implementation status

| Area | Status |
| --- | --- |
| Android source foundation | Freedive-derived, pinned and attributed |
| OpenDroid launcher/home screen | Implemented |
| OpenDroid adaptive launcher icon | Implemented |
| OpenDroid provider registry | Implemented |
| Encrypted API-key vault | Android Keystore AES-GCM implemented |
| Provider catalogue test | OpenAI-compatible `GET /models` implemented |
| OpenDroid chat | OpenAI-compatible `POST /chat/completions` implemented |
| Stop/cancel chat request | Implemented |
| Native OpenDroid task planner and action engine | Not implemented yet |
| OpenDroid-owned screen understanding / Accessibility automation | Not implemented yet; current related engine is upstream-derived |
| ARM32 packaging | Verified by GitHub Actions |
| ARM64 packaging | Verified by GitHub Actions |
| Physical-device runtime testing | Not completed |
| Public OpenDroid release | Not available |

A successful CI build establishes compilation and ABI packaging only. It does not prove that the app has been installed or exercised on a physical phone. CI APKs are internal development artifacts, not official public releases.

## Device support

The required Android ABIs are:

| Android ABI | Target |
| --- | --- |
| `armeabi-v7a` | Required |
| `arm64-v8a` | Required |

Both architectures must be built and tested. The project should remain usable on devices with limited memory; large on-device models and optional components must not be required for basic startup.

## Permissions and control

OpenDroid will request Android permissions only when a feature needs them. Screen capture, microphone access, overlays, and Accessibility are separate capabilities and must be explained before activation.

Actions affecting accounts, messages, payments, security settings, or other sensitive areas should require clear confirmation. The user must be able to see when automation is active and stop it. OpenDroid will not bypass Android permission prompts or protected system boundaries.

## Development sequence

1. Keep the imported foundation clearly attributed and reproducibly buildable.
2. Complete provider registry and chat integration; current OpenDroid-owned implementation is in place and undergoing CI validation.
3. Build OpenDroid's own task/session engine with action previews, progress, cancellation, and result verification.
4. Connect screen understanding and Android actions behind explicit permission and confirmation flows.
5. Add persistent conversation history, reusable workflows, and optional voice features.
6. Run unit, integration, ABI, security, and physical-device tests before a public release.

Progress will be recorded against working code and tests, not plans or renamed upstream screens.

## Project research

The integration review tracks projects that provide reusable Android code, projects useful as technical references, and projects unsuitable for direct inclusion. Their licences and platform limitations must be respected.

See [the integration review](docs/INTEGRATION_REVIEW.md).

## Building

GitHub Actions builds the Control debug variant, checks the APK for both `armeabi-v7a` and `arm64-v8a`, and stores the result as an internal workflow artifact. It does not publish foundation builds as GitHub Releases. Public releases will wait until OpenDroid-specific functionality is tested and the product is ready.

## Licensing

Freedive-derived code is covered by the MIT licence retained in `LICENSE-FREEDIVE`. See `THIRD_PARTY_NOTICES.md` for attribution. OpenDroid-authored code and any additional incorporated components will have their licences documented separately. Licences for other projects must be reviewed before their code is copied or adapted.
