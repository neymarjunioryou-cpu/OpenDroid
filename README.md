# OpenDroid

OpenDroid is an Android assistant project intended to combine voice and text interaction, screen understanding, user-approved Android actions, and configurable AI providers in one app.

**Status: foundation imported; original OpenDroid product work is still in progress.** The current Android code in this branch is derived from [Freedive](https://github.com/LarryWg/Freedive), pinned at upstream commit `231a5fb9155ac2b49ae3afd0502310d77be811e8`. It has been imported as a buildable starting point, with the upstream MIT licence retained. It is not an independently implemented OpenDroid app, and a build of this foundation must not be described as an OpenDroid product release.

## Product direction

OpenDroid is intended to become a distinct Android assistant, not just a renamed copy of another project. The implementation will be tracked feature by feature, with upstream-derived code identified and OpenDroid-authored work kept distinguishable.

The product direction includes:

- A native chat workspace for voice and text requests.
- A floating assistant that can be opened over other apps.
- Screen understanding through Android's user-granted screen-capture APIs.
- Android app interaction through a separately enabled Accessibility service.
- A task planner that shows intended actions, progress, evidence, results, and errors.
- Persistent pause and stop controls during automation.
- Multiple AI providers, including OpenAI-compatible endpoints and configurable base URLs.
- Secure credential storage, provider/model testing, and conversation history.
- Reusable user-created workflows and local commands that do not need an AI request.

These are product goals, not a claim that every item is implemented in the current foundation.

## Current implementation status

| Area | Status |
| --- | --- |
| Android source foundation | Freedive-derived source imported |
| Initial Control debug build | Builds in GitHub Actions |
| ARM32 packaging | Verified in the foundation APK |
| ARM64 packaging | Verified in the foundation APK |
| OpenDroid-authored app identity and UI | Not implemented yet |
| OpenDroid provider configuration and secure key management | Not implemented as an OpenDroid feature yet |
| OpenDroid-owned task orchestration and verification | Not implemented as an OpenDroid feature yet |
| Physical-device runtime testing | Not completed |
| Public OpenDroid release | Not available |

GitHub Actions may retain foundation builds as short-lived test artifacts. They are not published as GitHub Releases. Public releases will wait until OpenDroid-specific functionality is implemented, tested, and clearly distinguished from upstream components.

## Device support

The required Android ABIs are:

| Android ABI | Target |
| --- | --- |
| `armeabi-v7a` | Required |
| `arm64-v8a` | Required |

Both architectures must be built and tested. Packaging native libraries is not proof that the app runs correctly on a physical device. The project should remain usable on devices with limited memory; large on-device models and optional components must not be required for basic startup.

## Permissions and control

OpenDroid will request Android permissions only when a feature needs them. Screen capture, microphone access, overlays, and Accessibility are separate capabilities and must be explained before activation.

Actions affecting accounts, messages, payments, security settings, or other sensitive areas should require clear confirmation. The user must be able to see when automation is active and stop it. OpenDroid will not bypass Android permission prompts or protected system boundaries.

## Development sequence

1. Keep the imported foundation clearly attributed and reproducibly buildable.
2. Establish an OpenDroid-owned package, app identity, navigation, and main workspace.
3. Implement OpenDroid's provider registry, custom endpoint configuration, connection tests, and secure key storage.
4. Implement an OpenDroid-owned task/session layer with action previews, progress, cancellation, and result verification.
5. Integrate screen understanding and Android actions behind explicit permission and confirmation flows.
6. Add persistent history, reusable workflows, and optional voice features.
7. Run unit, integration, ABI, and physical-device tests before a public release.

Progress will be recorded against working code and tests, not plans or renamed upstream screens.

## Project research

The integration review tracks projects that provide reusable Android code, projects useful as technical references, and projects unsuitable for direct inclusion. Their licences and platform limitations must be respected.

See [the integration review](docs/INTEGRATION_REVIEW.md).

## Building

The current GitHub Actions foundation build produces a debug APK for internal testing. It is not a public OpenDroid release. Build instructions and release criteria will be updated as OpenDroid-owned modules are implemented.

## Licensing

Freedive-derived code is covered by the MIT licence retained in `LICENSE-FREEDIVE`. See `THIRD_PARTY_NOTICES.md` for attribution. OpenDroid-authored code and any additional incorporated components will have their licences documented separately. Licences for other projects must be reviewed before their code is copied or adapted.
