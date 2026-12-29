# Integration catalogue

This is the working source register for the projects suggested for OpenDroid. The names came from the initial project shortlist. Where a likely repository could be identified, it is linked below. A match in a directory is a lead, not proof that the repository is the intended project or that its code is suitable for reuse.

The discovery index used for cross-checking is [RealtimeAgents/awesome-skydive-agents](https://github.com/RealtimeAgents/awesome-skydive-agents) and the [SuperSkydive project directory](https://superskydive.ai/projects). Both are useful for finding projects, but the source repository's own licence, code and build instructions remain the authority.

## Android and mobile projects

| Project | Source | Platform / licence reported by directory | OpenDroid assessment |
| --- | --- | --- | --- |
| Freedive | [LarryWg/freedive](https://github.com/LarryWg/freedive) | Android · MIT | Main Android foundation candidate. Kotlin app with voice, screen and Accessibility features. Source not yet imported; native dependencies and both ARM ABIs need testing. |
| Skyphone | [qybaihe/skyphone](https://github.com/qybaihe/skyphone) | Android · MIT | Connects a phone to the Skydive service. Compare its screen-streaming and connection layer; do not assume it is a standalone general-purpose agent. |
| Joyride | [fundotinc/joyride](https://github.com/fundotinc/joyride) | Android · MIT | Android Skydive client. Compare its overlay and interaction handling with Freedive before deciding whether any code is worth adapting. |
| OpenUltron Pilot | [codeWithNitish01/OpenUltron](https://github.com/codeWithNitish01/OpenUltron) | Windows and Android · Apache-2.0 | Android Pilot is reported as ARM64-only and emulator-tested. Useful comparison for desktop/mobile split; not an ARM32 solution as-is. |
| Omalauncher | [SimonSchubert/omalauncher](https://github.com/SimonSchubert/omalauncher) | Android · MIT | Floating assistant and on-device coding-agent workflow. Review its permission model and local execution design. |
| Stardive | [DanielOu1208/stardive](https://github.com/DanielOu1208/stardive) | iOS · Apache-2.0 | iPhone-specific implementation. Concepts may inform a future iOS client; Swift code does not belong in the Android APK. |
| Mobile-Dive | [PallavAg/mobile-dive](https://github.com/PallavAg/mobile-dive) | iOS · Apache-2.0 | iPhone project, not an Android module. Treat as a source of interaction ideas only. |
| MiniSkydive | [MiG-NJU/MiniSkydive](https://github.com/MiG-NJU/MiniSkydive) | macOS, Windows, Android, Linux · Apache-2.0 | Cross-platform project with an Android build. Inspect its Android module and packaging separately from its desktop clients. |
| Mika | [wangzan101/Mika](https://github.com/wangzan101/Mika) | Android · Apache-2.0 | Android virtual-screen / remote-control approach. Check how it depends on Skydive access and how screen data is handled. |
| Pocketdive | [Samraaj/Pocketdive](https://github.com/Samraaj/Pocketdive) | Mobile browser · licence to verify | Browser-based phone interface. Not an APK module; potentially useful for a web companion or interaction patterns. |
| Mobilerun Portal | [droidrun/mobilerun-portal](https://github.com/droidrun/mobilerun-portal) | Android · AGPL-3.0-or-later | Android Portal integration. AGPL obligations need a separate review before code is copied or modified. |
| SkyTaps | [himanshujain112/skytaps](https://github.com/himanshujain112/skytaps) | Android · AGPL-3.0-or-later | Floating controls for taps, scrolling and typing. Review the licence carefully and compare its action adapter. |
| SkyPilot | [omarourrami0-droid/skypilot-android](https://github.com/omarourrami0-droid/skypilot-android) and [nawalmnit/SkyPilot](https://github.com/nawalmnit/SkyPilot) | Android · MIT (both listed) | Two different Android projects share this name. Keep them separate until the intended source is confirmed. |
| PhoneDive | [hl-yang96/PhoneDive](https://github.com/hl-yang96/PhoneDive) | Android and macOS · MIT | Desktop-assisted phone control; directory notes an ARM64 Android preview. Not a verified ARM32 base. |
| Droid | [AlexanderDetkov/droid](https://github.com/AlexanderDetkov/droid) | Android · GPL-3.0 | Android agent with a separate-screen approach. GPL-3.0 has source-sharing obligations; review before considering integration. |
| OpenSkydive Mobile | [StarLight1212/open-skydive-mobile](https://github.com/StarLight1212/open-skydive-mobile) | Android candidate · licence to verify | Repository name matches the supplied title, but its current code, provenance and licence still need direct inspection. |
| Skydive-Mobile | [kisara115522/Skydive-Mobile](https://github.com/kisara115522/Skydive-Mobile) | Android candidate · licence to verify | Candidate repository found by name. Confirm it is the intended project before attributing features or reusing code. |
| Freefall (colonelpanic8) | [colonelpanic8/freefall](https://github.com/colonelpanic8/freefall) | Android, Linux, Windows and iOS · MIT | Cross-platform Skydive client. Review its Android path and native WebRTC dependencies; platform breadth does not prove ABI compatibility. |
| Skydive for iOS | [JuanQuenga/skydive-ios](https://github.com/JuanQuenga/skydive-ios) | iOS · Apache-2.0 | iOS-only client. Keep separate from the Android app. |
| Kiki-Dive | [X-T-E-R/kiki-dive](https://github.com/X-T-E-R/kiki-dive) | Windows, macOS and Linux · MIT or Apache-2.0 | Desktop client with Android-over-ADB capability. Useful for protocol or tool ideas, not as an Android-native module without further work. |
| SkyGlide | [sivasaiboggu/SkyGlide](https://github.com/sivasaiboggu/SkyGlide) | Windows and Android · MIT | Android companion and desktop app. Inspect Android source and signing/build setup before considering reuse. |
| Skyfall by PycKamil | [PycKamil/skyfall](https://github.com/PycKamil/skyfall) | macOS · MIT | Desktop-only project; not APK code. |
| Scubadive | [HamedMP/scubadive](https://github.com/HamedMP/scubadive) | macOS, iOS and Web · Apache-2.0 | Not an Android application. Potential design reference for voice and remote-control workflows. |

## Desktop and cross-platform projects

These may inform a future OpenDroid desktop client or shared task protocol. Their desktop UI and OS automation code should not be copied into the Android APK wholesale.

| Project | Source | Platform / licence reported by directory | OpenDroid assessment |
| --- | --- | --- | --- |
| Mosen | [basionwang-bot/mosen](https://github.com/basionwang-bot/mosen) | macOS and Web · Apache-2.0 | Remote voice kit for a Mac Skydive session; not a standalone Android agent. |
| ZeroDrag | [GeekLuffy/ZeroDrag](https://github.com/GeekLuffy/ZeroDrag) | Windows and Linux · MIT | Rust desktop agent. Review planning and dry-run concepts for the shared task engine. |
| SnowFall | [hrabanazviking/RuneForgeAI-SnowFall](https://github.com/hrabanazviking/RuneForgeAI-SnowFall) | Linux · MIT | Research prototype; live desktop validation is reported as pending. |
| TuxDive | [NeelParekh17/TuxDive](https://github.com/NeelParekh17/TuxDive) | Linux · MIT | Linux desktop action preview. Useful as a design reference for review-before-action. |
| Wingmode | [fursonek/wingmode](https://github.com/fursonek/wingmode) | Windows · MIT or Apache-2.0 | Windows desktop agent. Its confirmation workflow may inform the common action-review interface. |
| Project OASIS | [dhanushscience/PROJECT-OASIS](https://github.com/dhanushscience/PROJECT-OASIS) | Windows · licence to verify | Desktop goal-oriented agent; inspect source and licence directly. |
| Actilo | [HosniBelfeki/actilo](https://github.com/HosniBelfeki/actilo) | Windows, macOS and Linux · MIT | Desktop app with x64 and ARM64 packages; this does not imply Android ARM64 support. |
| Mitra | [VishalRaut2106/mitra](https://github.com/VishalRaut2106/mitra) | Windows and macOS · MIT | Desktop voice-command project. |
| Parachuting | [pesach/Parachuting](https://github.com/pesach/Parachuting) | Windows · MIT | Windows action-preview project. |
| ZEHEN | [priyanshusta/ZEHEN](https://github.com/priyanshusta/ZEHEN) | Windows · AGPL-3.0 | Windows screen reader/control project; AGPL terms require review. |
| Mikuda | [ferdousmikdad/Mikuda](https://github.com/ferdousmikdad/Mikuda) | Windows and macOS · MIT | Desktop agent. |
| Seadive | [pagebook1/seadive](https://github.com/pagebook1/seadive) and [Biki-hacker/seadive](https://github.com/Biki-hacker/seadive) | macOS · MIT; Windows · Apache-2.0 | More than one project uses this name. Neither is an Android foundation. |
| SkyCraft | [AlanECE/skycraft](https://github.com/AlanECE/skycraft) | Windows · MIT | Windows command bar that launches a separate Freefall app. |
| DeepFall | [kingcharleslzy-ai/deepfall](https://github.com/kingcharleslzy-ai/deepfall) | macOS and Windows · MIT | Desktop voice/text agent. |
| SpaceDive | [abuzar0013/spacedive](https://github.com/abuzar0013/spacedive) | macOS · MIT | Mac-specific Gemini Live control. |
| Osmodive | [shreyvaughn/osmodive](https://github.com/shreyvaughn/osmodive) | macOS and Windows · MIT | Desktop project; platform adapters would be separate. |
| SkyDuplex | [lose4578/skyduplex](https://github.com/lose4578/skyduplex) | Linux research · MIT | Research code using Python/CUDA; not an Android app. |
| SkyDrift | [Heman10x-NGU/skydrift-openskydive](https://github.com/Heman10x-NGU/skydrift-openskydive) | macOS · MIT | Mac desktop agent. |
| OpenDive (Rust) | [sourabhsinha396/opendive](https://github.com/sourabhsinha396/opendive) | Windows and macOS · MIT | Rust desktop implementation. The language alone does not make it Android-ready. |
| OpenDive (Go) | No unambiguous source identified | Unknown | Need the exact repository URL. |
| Open Skydive (Python) | [wr-web/openskydive](https://github.com/wr-web/openskydive) | macOS, Windows and Linux · licence to verify | Python desktop implementation. |
| Open Skydive Windows | [ChenlizheMe/deepseek-open-skydive](https://github.com/ChenlizheMe/deepseek-open-skydive) | Windows · licence to verify | Windows-specific implementation; verify whether this is the intended project. |
| Freefall for Windows | [voyager67/freefall-windows](https://github.com/voyager67/freefall-windows) and [swimchicken777/Freefall-for-Windows-GPU-edition-](https://github.com/swimchicken777/Freefall-for-Windows-GPU-edition-) | Windows · MIT (directory listings) | Multiple Windows ports/variants. Keep separate pending source review. |
| Paraglide | [priyanshusaini105/paraglide](https://github.com/priyanshusaini105/paraglide) | Linux, Windows and macOS · MIT or Apache-2.0 | Rust desktop agent; possible architecture reference, not APK code. |
| Glide | [apoorvgarg31/glide](https://github.com/apoorvgarg31/glide) | macOS · MIT | Mac-specific assistant. |
| SayDo | [itcharge/SayDo](https://github.com/itcharge/SayDo) and [ramgopal99/saydo](https://github.com/ramgopal99/saydo) | macOS · Apache-2.0; Windows · MIT | Two distinct projects share the name. |
| Scuba | No unambiguous source identified | Unknown | Could refer to Scubadive or another project; exact URL needed. |
| Pixie Voice Cursor | No exact source identified | Unknown | Similar name to Open Voice Cursor, but not assumed to be the same project. |
| SkyRush | No unambiguous source identified | Unknown | Exact repository URL needed. |
| VeilRig | No unambiguous source identified | Unknown | Exact repository URL needed. |
| Joki | No unambiguous source identified | Unknown | Exact repository URL needed. |
| SpaceJump | No matching Skydive-agent source confirmed | Unknown | Exact repository URL needed. |

## Integration rules

1. Confirm each candidate against its own repository, not just a directory listing.
2. Read the actual licence and preserve required copyright, NOTICE and dependency notices.
3. Identify whether the project is an app, library, service client, desktop-only prototype or research artifact.
4. Compare features and dependencies before choosing what to reuse. Several projects are clients for the same external Skydive service, not independent AI engines.
5. Prefer one Android action engine and one provider abstraction. Add other projects' useful capabilities through adapters or isolated modules.
6. Check native libraries for both `arm64-v8a` and `armeabi-v7a`. Never infer 32-bit support from a project being described as “Android”.
7. Do not mark a source as integrated until code, notices and tests are present in this repository.

## Current implementation status

OpenDroid still contains documentation only. Freedive is the first Android base under evaluation; none of the projects in this catalogue has been copied into the APK yet. The next code milestone is to establish a clean Android project, import the selected foundation with its licence notices, and build/test both target ABIs.
