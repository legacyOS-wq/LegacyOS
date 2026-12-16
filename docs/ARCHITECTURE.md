# LEGACY OS — Product Architecture

## Product direction

**Current product scope: LEGACY OS is a launcher for now.** The immediate goal is to deliver a polished, reliable Android launcher and companion experience for the Samsung Galaxy S20 SM-G981V. Firmware replacement is paused as an implementation goal while we investigate a verified bootloader-unlock path and a tested recovery route for an explicitly supported device. The research gates and device constraints are defined in [FIRMWARE-REPLACEMENT.md](FIRMWARE-REPLACEMENT.md). Do not build or imply firmware replacement until those gates are satisfied and the user explicitly approves a separate platform project.

## Device reality and development path

A full replacement requires control of the device boot chain, a compatible kernel, device-specific hardware support, a bootable system image, and a recovery path. Android applications cannot replace these components on their own.

Development currently has one active track:

1. **Launcher track (active):** improve and verify the Android launcher using supported Android APIs, without replacing protected system components.

The firmware feasibility work is research-only and limited to finding reliable, model-specific evidence for bootloader eligibility and a safe, tested recovery route. No firmware build or device modification is in scope until both are verified.

No firmware flashing, bootloader unlocking, repartitioning, or destructive device operation is part of the initial work. Those steps require verified device compatibility, a tested recovery plan, and explicit approval.


## First-device compatibility note

The current development handset is the Samsung Galaxy S20 **SM-G981V** (Snapdragon 865, device family codename x1q). This is not the Exynos SM-G981B / x1s variant. Public device references describe the North American SM-G981V bootloader as locked, so a conventional custom-ROM installation must be treated as unavailable unless the exact handset independently proves otherwise. The x1s ROM images and instructions must never be used on this x1q handset.

For this handset, the practical product target is the fullest supported LEGACY experience running as an Android launcher and companion app suite. The separate custom-firmware track remains research-only until a documented, non-destructive bootloader check and a tested recovery route establish feasibility. Do not pay for unlock services, unlock, root, flash, wipe, or repartition this phone as part of routine development.

References:
- [SM-G981V model and bootloader compatibility overview](https://is-it-rootable.roufsweb.com/model/sm-g981v/)
- [Galaxy S20 model-variant compatibility notes](https://www.thecustomdroid.com/samsung-galaxy-s20-magisk-rooting-guide/)
- [Samsung Galaxy S20 SM-G981V firmware details](https://samfrew.com/download/Galaxy__S20__5G__/nhgz/CCT/G981VSQSCHYC1/G981VOYNCHYC1)

## Product architecture

- **LEGACY OS Core:** system identity, platform configuration, lifecycle, settings contracts, and shared system services.
- **LEGACY Home:** home screen, app discovery, navigation, widgets, and user-facing workspace.
- **LEGACY ISLAND:** notification and ongoing-activity surface, subject to platform capabilities.
- **LEGACY Control Centre:** supported device controls and shortcuts, with Android permission boundaries respected.
- **LEGACY Apps:** first-party system applications such as Settings, Files, Phone tools, and media utilities as they are implemented.
- **LEGACY Security:** permission transparency, privacy controls, update integrity, and clear security reporting.
- **LEGACY Updates & Recovery:** signed release process, update validation, rollback/recovery planning, and release notes.

## Engineering boundaries

- Keep LEGACY OS independent from YOUR SPACE and LEGACY MUSIC.
- Do not share private user data, credentials, databases, or runtime dependencies between products.
- Reuse company-wide design principles and engineering standards, not product internals.
- Request only Android permissions needed for a documented feature.
- Do not claim a feature is secure, private, encrypted, or tamper-proof without evidence and testing.
- Preserve a working build and keep changes small enough to review and revert.

## Delivery stages

1. **LEGACY OS Core:** establish app lifecycle, system identity, compatibility and build foundations.
2. **LEGACY Home:** deliver app discovery, search, navigation and responsive home-screen behaviour.
3. **LEGACY ISLAND:** provide the live activity surface using supported Android capabilities.
4. **LEGACY Control Centre:** build neon-blue quick settings surfaces and device-setting shortcuts without bypassing Android permission boundaries.
5. **LEGACY Apps:** add first-party utilities with clear scope and working behaviour.
6. **LEGACY Security:** introduce transparent permission controls, user-initiated scam checks, evidence-based warnings and feedback. Private content must not be inspected without explicit user action and consent.
7. **LEGACY Updates:** establish update verification, diagnostics, recovery planning and controlled releases.

The firmware feasibility track remains research-only. Launcher development continues independently while a verified bootloader and recovery route are investigated.

## Definition of done

A stage is complete only when its implementation, tests, device compatibility, known limitations, and recovery implications are documented. A successful launcher build does not count as a successful custom operating-system build.

## Visual design standard

LEGACY OS must have a deliberate, product-specific visual identity. The interface must not look like a generic AI-generated dashboard, template, or collection of unrelated cards.

- Design around real user tasks and device behaviour; every visible element must have a clear purpose.
- Keep a consistent type scale, spacing system, icon style, corner treatment, and motion language across the launcher and future system surfaces.
- Use the LEGACY identity with restraint. Neon blue (#35BFFF) is the signature accent against midnight-blue surfaces. Use cyber-inspired technical details sparingly and only when they improve hierarchy or communicate real system activity.
- Prefer strong hierarchy, considered negative space, precise alignment, and clear labels over crowded panels and repetitive cards.
- Do not add stock imagery, fake statistics, placeholder activity, invented system states, or controls that do not work.
- Use native Android capabilities where appropriate, while making the LEGACY interface feel like one coherent product.
- Respect accessibility, readable contrast, touch target sizes, reduced motion, and different screen sizes.
- Validate visual decisions on the actual target handset; a successful compile is not proof that the interface looks or behaves correctly.


## Firmware engineering records

- [Verified engineering progress](PROGRESS.md)
- [AOSP platform foundation assessment](PLATFORM-FOUNDATION.md)
- [Firmware replacement gates](FIRMWARE-REPLACEMENT.md)
- [APK release and recovery plan](RELEASE-AND-RECOVERY.md)


## LEGACY ISLAND status wording

The Island reports whether the Wi-Fi radio is enabled or disabled. This is not the same as confirming an active Wi-Fi connection, so the interface must not describe the radio state as connection status. The Island expand/collapse control exposes button and expanded-state semantics for accessibility.


## Hybrid system integration

For the SM-G981V experience release, LEGACY OS integrates at the Android application layer rather than replacing protected firmware components. The launcher can be selected through Android's supported Home app settings. Android remains responsible for the kernel, hardware drivers, privileged System UI, permission enforcement, telephony, biometrics, and system update process.

A component may move to a deeper platform layer only when a supported device build, source provenance, permissions model, security review, and tested recovery path exist. The application must not attempt to impersonate privileged system components or silently change protected settings.
