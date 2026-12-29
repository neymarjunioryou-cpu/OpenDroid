# Integration catalogue

This catalogue records the projects named as possible sources for OpenDroid. A name in this list is a research lead, not a claim that its code has been inspected, licensed for reuse or included in the APK.

## Review rules

Before code is brought into OpenDroid, the source repository and maintainer must be identified, the licence and notices checked, the actual feature set reviewed, and the Android/ABI requirements tested. Repositories that are forks, mirrors, experiments or rebrands of the same code should be treated as one lineage. Features will be integrated through shared interfaces rather than by bundling several complete competing apps.

## Identified source lead

| Project | Source found | Current assessment |
| --- | --- | --- |
| Freedive | [LarryWg/freedive](https://github.com/LarryWg/freedive) | Public Kotlin Android project; repository declares MIT. Strong candidate for the first Android foundation. Source has not yet been imported into OpenDroid. Build configuration and native dependencies still need an ARM32/ARM64 audit. |

## Other named projects

The names below are retained as supplied. Some have similarly named GitHub repositories, but the correct project cannot be established from a name alone. Search matches are not proof of identity or permission to reuse code.

| Name | Review status |
| --- | --- |
| Skyphone | Candidate name; exact source not confirmed |
| Joyride | Candidate name; exact source not confirmed |
| OpenUltron Pilot | Candidate name; exact source not confirmed |
| Omalauncher | Candidate name; exact source not confirmed |
| Stardive | Candidate name; exact source not confirmed |
| Mobile-Dive | Candidate name; exact source not confirmed |
| MiniSkydive | Candidate name; exact source not confirmed |
| Mika | Candidate name; exact source not confirmed |
| Pocketdive | Candidate name; exact source not confirmed |
| Mobilerun Portal | Candidate name; exact source not confirmed |
| SpaceJump | Candidate name; exact source not confirmed |
| SkyTaps | Candidate name; exact source not confirmed |
| SkyPilot | Candidate name; exact source not confirmed |
| PhoneDive | Candidate name; exact source not confirmed |
| Droid | Too broad to identify a project |
| OpenSkydive Mobile | Candidate name; exact source not confirmed |
| Mosen | Candidate name; exact source not confirmed |
| Skydive-Mobile | Candidate name; exact source not confirmed |
| Scubadive | Candidate name; exact source not confirmed |
| Freefall (colonelpanic8) | Candidate name; exact source not confirmed |
| Skydive for iOS | Candidate name; exact source not confirmed |
| Kiki-Dive | Candidate name; exact source not confirmed |
| ZeroDrag | Candidate name; exact source not confirmed |
| SkyGlide | Candidate name; exact source not confirmed |
| SnowFall | Candidate name; exact source not confirmed |
| TuxDive | Candidate name; exact source not confirmed |
| SkyRush | Candidate name; exact source not confirmed |
| Wingmode | Candidate name; exact source not confirmed |
| Project OASIS | Candidate name; exact source not confirmed |
| Actilo | Candidate name; exact source not confirmed |
| Mitra | Candidate name; exact source not confirmed |
| Parachuting | Candidate name; exact source not confirmed |
| Pixie Voice Cursor | Candidate name; exact source not confirmed |
| ZEHEN | Candidate name; exact source not confirmed |
| Mikuda | Candidate name; exact source not confirmed |
| Seadive | Candidate name; exact source not confirmed |
| SkyCraft | Candidate name; exact source not confirmed |
| DeepFall | Candidate name; exact source not confirmed |
| SpaceDive | Candidate name; exact source not confirmed |
| Osmodive | Candidate name; exact source not confirmed |
| SkyDuplex | Candidate name; exact source not confirmed |
| SkyDrift | Candidate name; exact source not confirmed |
| OpenDive (Rust) | Candidate name; exact source not confirmed |
| OpenDive (Go) | Candidate name; exact source not confirmed |
| Open Skydive (Python) | Candidate name; exact source not confirmed |
| Open Skydive Windows | Candidate name; exact source not confirmed |
| Freefall for Windows | Candidate name; exact source not confirmed |
| Paraglide | Candidate name; exact source not confirmed |
| Glide | Candidate name; exact source not confirmed |
| SayDo | Candidate name; exact source not confirmed |
| Scuba | Candidate name; exact source not confirmed |
| VeilRig | Candidate name; exact source not confirmed |
| Joki | Candidate name; exact source not confirmed |
| Skyfall by PycKamil | Candidate name; exact source not confirmed |

## Integration approach

The first pass should compare each verified project by capability: voice input/output, screen capture and vision, accessibility actions, task planning, progress and recovery, provider support, memory, and user interface. Shared features should become OpenDroid modules. Platform-specific projects should inform separate clients or adapters rather than being copied into the Android application.

No project will be marked as integrated until its code is present in this repository, its required notices are included, and its build/tests pass. A feature will not be marked complete until it has been exercised on a real device where that matters.
