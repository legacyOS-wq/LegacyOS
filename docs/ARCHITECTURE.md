# LEGACY OS — Product Architecture

## Product direction

LEGACY OS is intended to become an independent operating system, not remain a launcher skin. The first development target is the Samsung Galaxy S20 family. The current Android application is a prototype and compatibility starting point; it is not the operating system itself.

## Device reality and development path

A full replacement requires control of the device boot chain, a compatible kernel, device-specific hardware support, a bootable system image, and a recovery path. Android applications cannot replace these components on their own.

Development therefore proceeds in two tracks:

1. **Experience track:** continue improving the existing Android launcher so it can be installed and tested safely on the current phone.
2. **Platform track:** investigate bootloader unlockability, device variant, kernel sources, device trees, vendor components, recovery support, and the feasibility of a custom Android-based system image.

No firmware flashing, bootloader unlocking, repartitioning, or destructive device operation is part of the initial work. Those steps require verified device compatibility, a tested recovery plan, and explicit approval.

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

1. **Baseline and feasibility:** inventory the repository, verify repeatable APK builds, identify the exact phone model/variant and bootloader constraints, and document recovery options.
2. **Launcher foundation:** improve app discovery, navigation, responsive layouts, accessibility, and lifecycle behaviour.
3. **System experience:** build LEGACY ISLAND and Control Centre features that Android exposes through supported APIs.
4. **First-party apps:** add coherent system apps only when their scope and permissions are clear.
5. **Security and updates:** define permission handling, update verification, diagnostics, and recovery procedures.
6. **Platform prototype:** only after device feasibility is established, create a separate device-specific platform branch and bootable-image plan.
7. **Administration:** maintain release, signing, support, and operational controls outside the end-user launcher.
8. **Validation and release:** test on emulators and physical devices, document known limitations, and publish controlled releases.

## Definition of done

A stage is complete only when its implementation, tests, device compatibility, known limitations, and recovery implications are documented. A successful launcher build does not count as a successful custom operating-system build.
