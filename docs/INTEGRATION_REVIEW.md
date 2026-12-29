# Integration review

This is a working review of the projects named during OpenDroid planning. It is deliberately conservative: a project is not treated as reusable code until its repository, licence, platform, build system, and dependencies have been checked.

## Current findings

| Project | What it appears to offer | Initial decision |
| --- | --- | --- |
| [Joyride](https://github.com/fundotinc/joyride) | Android Skydive port with voice sessions and a floating pointer. MIT licence. | First source to audit for a dual-ABI Android base. Release notes describe both `armeabi-v7a` and `arm64-v8a` in one APK on Android 13+, but say a live session had not yet been tested on a 32-bit device. Build and test it before treating ARM32 as working. |
| [Freedive](https://github.com/LarryWg/Freedive) | Native Android assistant with voice/text tasks, an overlay, Accessibility-based interaction, and screen understanding. Kotlin project; MIT licence. It documents Control and Assist for Android 12+, and Typed for Android 8+. | Strong second foundation candidate and feature reference. Compare its Android modules with Joyride before choosing one core; audit Gradle, native libraries, ABI filters, and permissions. Keep its MIT notice. |
| [OpenUltron](https://github.com/codeWithNitish01/OpenUltron) | Android voice assistant and Pilot mode, alongside a desktop application. Apache-2.0 licence. | High-priority feature and UX reference. Current Android release material points to an ARM64 APK; do not assume ARM32 support. Review its NOTICE file and bundled third-party notices before reuse. |
| [MiniSkydive](https://github.com/MiG-NJU/MiniSkydive) | Full-duplex computer-use research project with Android, desktop, and agent components. Apache-2.0 licence. | Research candidate for real-time interaction and architecture. Audit the Android module separately; repository presence alone does not prove a production-ready Android build. |
| [Omalauncher](https://github.com/SimonSchubert/omalauncher) | Agent-oriented Android launcher with widgets and Linux integration. | Reference for launcher integration and agent workflows, not a drop-in automation module. Its current release notes specify an ARM64 phone. |
| [Mobilerun Portal](https://github.com/droidrun/mobilerun-portal) | Android Accessibility service, overlay, local control APIs, screen streaming, and cloud connection. | Useful technical reference for the Android control layer. AGPL-3.0 obligations and its cloud-oriented design need review; do not copy it into a differently licensed app without resolving those obligations. |
| [Skyphone](https://github.com/qybaihe/skyphone) | Rust CLI and desktop bridge that connects Android devices through ADB and exposes agent/MCP controls. | Not an Android APK foundation. Consider only as an optional developer-side bridge or test tool after reviewing dependencies and licence. |
| [Stardive](https://github.com/DanielOu1208/stardive) | Voice-driven agent that operates an iPhone. | iOS-specific reference; not code to place in an Android APK. |
| [Freefall (colonelpanic8)](https://github.com/colonelpanic8/freefall) | Desktop computer-use agent with Linux and Windows packages. | Desktop-only reference for task planning and interaction patterns; not an Android app module. |

## Other cross-platform projects found

These projects are present in a public index of open-source Skydive agents. The index describes them as desktop-oriented; this is enough to keep them on the research map, but not enough to approve their code for Android:

- [ZeroDrag](https://github.com/GeekLuffy/ZeroDrag) — Rust desktop agent.
- [Mikuda](https://github.com/ferdousmikdad/Mikuda) — Rust agent.
- [OpenDive (Rust)](https://github.com/sourabhsinha396/opendive) — Rust agent.
- [OpenSkydive (Python)](https://github.com/wr-web/openskydive) — Python agent.
- [Paraglide](https://github.com/priyanshusaini105/paraglide) — Rust agent.

Each still needs a source-level platform, licence, and dependency review before any reuse. The index is [RealtimeAgents' open-source Skydive agents list](https://github.com/RealtimeAgents/awesome-skydive-agents).

## Feature areas worth combining

- **Phone-native control:** Android Accessibility APIs, visible overlays, user-approved screen capture, touch/text actions, and explicit session controls.
- **Task execution:** action plans, a readable activity timeline, cancellation, error handling, and checks that confirm the requested result actually happened.
- **Voice and conversation:** speech input/output, text chat, follow-up turns, and history.
- **Model connectivity:** provider and model selection, OpenAI-compatible endpoints, request timeouts, and secure local credential storage.
- **Real-time interaction:** investigate full-duplex audio/video and streaming separately. These features have heavier native dependencies and should not block a reliable basic build.
- **Developer tooling:** optional ADB/MCP bridges and test harnesses should remain outside the installed phone app unless there is a clear on-device use case.

## Compatibility policy

OpenDroid's required Android targets are `armeabi-v7a` and `arm64-v8a`. Each native dependency must either publish both ABIs, be replaced with a portable implementation, or be made optional. CI must build both variants and inspect the APK/AAB contents. Runtime testing is still required on real devices; CI alone cannot prove that microphone, overlay, screen capture, or Accessibility flows work.

Do not add large local language models or desktop runtimes to the base APK. They would make installation and memory use unreasonable on lower-memory phones. Remote providers and optional local inference should be separate choices.

## Licensing rules

Before importing any code:

1. Record the exact repository URL and commit or release being used.
2. Read the project licence and every relevant third-party notice.
3. Keep copyright and licence files with copied code.
4. Add a third-party notices index that identifies the files or modules derived from each upstream project.
5. Check whether the licence is compatible with OpenDroid's distribution model. In particular, AGPL components need a deliberate compliance decision; they are not interchangeable with MIT or Apache-2.0 code.

Freedive and Joyride are MIT-licensed. OpenUltron and MiniSkydive identify Apache-2.0 licensing. Mobilerun Portal identifies AGPL-3.0. These are different obligations and must remain clearly separated.

## Names still needing an exact source

The following names were supplied as research leads. A reliable repository or official project page has not yet been matched to each name, so none of them is approved for code reuse at this stage:

`OpenUltron Pilot`, `Mobile-Dive`, `Mika`, `Pocketdive`, `SpaceJump`, `SkyTaps`, `SkyPilot`, `PhoneDive`, `Droid`, `OpenSkydive Mobile`, `Mosen`, `Skydive-Mobile`, `Scubadive`, `Skydive for iOS`, `Kiki-Dive`, `SkyGlide`, `SnowFall`, `TuxDive`, `SkyRush`, `Wingmode`, `Project OASIS`, `Actilo`, `Mitra`, `Parachuting`, `Pixie Voice Cursor`, `ZEHEN`, `Seadive`, `SkyCraft`, `DeepFall`, `SpaceDive`, `Osmodive`, `SkyDuplex`, `SkyDrift`, `OpenDive (Go)`, `Open Skydive Windows`, `Freefall for Windows`, `Glide`, `SayDo`, `Scuba`, `VeilRig`, `Joki`, and `Skyfall by PycKamil`.

Some names may be aliases, forks, renamed projects, or projects with no public source. Do not infer a repository from a similar name. Add a canonical URL and licence evidence before promoting any of these to the integration shortlist.

## Next engineering steps

1. Audit Joyride's Android source and native dependencies for both ABIs.
2. Audit Freedive's Control, Assist, and Typed modules and compare their service, overlay, networking, and build architecture with Joyride.
3. Inspect OpenUltron's Android module for features that can be independently implemented or safely adapted.
4. Build a minimal Android shell and establish CI for both required ABIs before bringing in large native components.
5. Choose one primary Android control implementation. Avoid maintaining several competing Accessibility services in the same app.
6. Add features incrementally, with permission-flow tests and a physical-device test checklist.

## Sources checked

- [Joyride releases](https://github.com/fundotinc/joyride/releases) and [MIT licence](https://github.com/fundotinc/joyride/blob/main/LICENSE)
- [Freedive repository and licence](https://github.com/LarryWg/Freedive) and [Android build guide](https://github.com/LarryWg/Freedive/blob/main/docs/ANDROID.md)
- [OpenUltron repository](https://github.com/codeWithNitish01/OpenUltron) and [Android guide](https://github.com/codeWithNitish01/OpenUltron/tree/main/android)
- [MiniSkydive repository](https://github.com/MiG-NJU/MiniSkydive) and [Apache-2.0 licence](https://github.com/MiG-NJU/MiniSkydive/blob/main/LICENSE)
- [Omalauncher repository](https://github.com/SimonSchubert/omalauncher)
- [Mobilerun Portal repository](https://github.com/droidrun/mobilerun-portal) and [AGPL-3.0 licence](https://github.com/droidrun/mobilerun-portal/blob/main/LICENSE)
- [Skyphone project](https://github.com/qybaihe/skyphone)
- [Stardive repository](https://github.com/DanielOu1208/stardive)
- [Freefall repository](https://github.com/colonelpanic8/freefall)
- [RealtimeAgents project index](https://github.com/RealtimeAgents/awesome-skydive-agents)