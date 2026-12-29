# OpenDroid

OpenDroid is an Android-first, user-controlled AI assistant for interacting with apps and on-screen content through voice and text.

## Project goals

- Support Android devices with a first-class `armeabi-v7a` (32-bit ARM) build target, alongside ARM64 where dependencies permit.
- Provide voice and text conversations with configurable AI providers, including OpenAI-compatible endpoints.
- Offer an optional floating assistant interface and user-controlled accessibility actions.
- Make every device action visible, reviewable, pausable, and cancellable.
- Keep permissions explicit and explain why each permission is needed.
- Store provider credentials using Android's secure storage facilities; never commit API keys.
- Design for constrained devices, including 4 GB RAM configurations.

## Safety and user control

OpenDroid is not intended to operate invisibly. Screen access and accessibility capabilities must be enabled by the device owner. Sensitive actions should require confirmation, and active automation must expose a clear stop control. The assistant must not bypass Android security boundaries or permission prompts.

## Development status

This repository is the project home. Features are not considered complete until they have been built and tested on supported Android architectures. In particular, `armeabi-v7a` compatibility must be verified in CI and on real hardware before a release is advertised as supported.

## Planned milestones

1. Audit and adapt the upstream Android assistant foundation; preserve all applicable licenses and notices.
2. Establish reproducible Android builds for ARM32 and ARM64.
3. Implement provider configuration, secure credential storage, and conversation history.
4. Implement the floating assistant, permission onboarding, and transparent action controls.
5. Add task planning, previews, execution feedback, and verification.
6. Test on physical Android devices and publish signed release artifacts.

## Contributing

Changes should include build or test evidence where practical. Do not submit secrets, private tokens, or personal data.
