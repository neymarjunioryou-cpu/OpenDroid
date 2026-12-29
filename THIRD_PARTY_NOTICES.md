# Third-party notices

## Freedive Android foundation

OpenDroid's initial Android source foundation is derived from
[Freedive](https://github.com/LarryWg/Freedive), pinned at commit
`231a5fb9155ac2b49ae3afd0502310d77be811e8`.

Copyright (c) 2026 Larry Wang. Licensed under the MIT License.
The complete upstream license text is retained in `LICENSE-FREEDIVE`.
The imported upstream Kotlin namespace remains `dev.freedive`.

## OpenDroid-authored modules

The following modules are original OpenDroid implementation in the
`dev.opendroid` namespace and are not copied from the Freedive source:

- `ui/OpenDroidHomeActivity.kt` — OpenDroid launcher/home screen.
- `providers/OpenDroidProviderVault.kt` — encrypted provider profile storage.
- `providers/OpenDroidProvidersActivity.kt` — provider configuration and endpoint test UI.
- `chat/OpenDroidChatActivity.kt` — direct OpenAI-compatible chat client.

These modules currently coexist with the separately attributed upstream
Android automation foundation. The independent OpenDroid task planner and
automation engine are still under development.
