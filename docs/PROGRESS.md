# LEGACY OS — Engineering Progress

Last updated: 15 December 2026

This document records verified repository work. It deliberately does not assign a percentage to unfinished firmware work.

## Current product scope

LEGACY OS is being developed as an Android launcher for now. Firmware replacement is not an active build target. The only firmware-side work permitted at this stage is research into a verified bootloader path and a tested recovery route; no unlock, root, flashing, wiping, or repartitioning is authorised.

## Current verified state

| Area | State | Evidence |
|---|---|---|
| Android launcher prototype | Implemented in part | Existing Kotlin/Compose app builds in CI; default Home app handoff added |
| Home clock and app discovery | Implemented in part | Existing app code and successful CI runs |
| LEGACY ISLAND | Implemented in part | Existing Compose component and successful CI runs |
| Control Centre | Implemented in part | Reads selected device states; protected settings remain Android-owned |
| Security Centre | Early prototype | User-submitted URL heuristics and local feedback; no external threat intelligence |
| Device audit utility | Implemented and CI-tested | `tools/device-audit/`; Build #45 passed |
| Firmware source checkout | Not started | No AOSP/Lineage source manifest checkout in this repository |
| Device kernel/device tree/vendor integration | Not started | No device firmware source trees integrated |
| Bootable LEGACY OS image | Not built | No boot, vendor, system or product images produced |
| Physical-device firmware boot test | Not performed | No firmware installation attempted |
| Release/recovery/update validation | Not started | No signed firmware release or tested rollback path |

## Current CI evidence

- Build #37: passed — Control Centre touch targets and responsive sizing.
- Build #38: passed — app drawer touch accessibility and Home search reset.
- Build #39–#44: passed — firmware documentation and device audit additions.
- Build #45: passed — runs Python device-audit tests before the Android APK build.
- Build #46: passed — recorded verified engineering progress.
- Build #47: passed — documented AOSP foundation and host requirements.
- Build #48: passed — linked firmware assessment and progress documentation.
- Build #49: passed — hardened the audit against ambiguous ADB targets.
- Build #50: failed — two newly added tests used incorrectly escaped newline fixtures; the fixtures were corrected in commit `29fac414`, and Build #51 is queued for verification.

CI runs for the Kotlin application do not verify firmware compatibility or bootability.

## Firmware feasibility decision

The current first-device target is Samsung Galaxy S20 SM-G981V (Snapdragon 865, x1q). The available compatibility research does not establish a supported unlock-and-install path for this exact model. Treat the SM-G981V as **blocked for firmware installation pending direct, model-specific proof**.

The official LineageOS device catalogue lists the Exynos Galaxy S20 family as x1s, not the Snapdragon SM-G981V target. A third-party x1q build listing names selected variants but does not list SM-G981V. Neither source is evidence that a different variant's image can be used on this phone.

## Next milestones

1. Obtain a read-only ADB audit from the exact handset using a host computer with Android platform-tools; this remains pending. A browser-based Codespace cannot directly access the phone's USB connection.
2. Confirm the exact carrier/CSC and bootloader state without changing the phone.
3. Decide whether to retain SM-G981V as a non-flashable experience target or select a separate, officially supported and unlockable development device.
4. Select a maintained AOSP-derived base only after the device path is known.
5. Establish a dedicated Linux build host with sufficient storage and memory.
6. Reproduce an unmodified baseline build before adding LEGACY platform components.
7. Begin hardware bring-up only on a device with a verified bootloader and recovery route.

## Safety boundary

No bootloader unlocking, root, flashing, wiping, repartitioning, or firmware installation has been performed or authorised. Do not use x1s images or instructions on x1q hardware. No APK, screenshot, or CI result should be described as a completed operating system.


## Security Centre small-screen behaviour

- The Security Centre content now scrolls vertically instead of relying on a fixed-height layout, so longer assessments and saved-feedback controls remain reachable on shorter screens.
- The link field's Done keyboard action dismisses the keyboard, and the screen applies keyboard insets while editing.
- This is a layout and input interaction improvement; physical-device keyboard and scrolling behaviour still need verification.

## Home date localisation

- The Home date now uses Android's locale-aware date pattern, so weekday/month order and formatting follow the device language and region.
- The existing clock continues to follow Android's 12-hour or 24-hour preference.
- Compilation and unit-test verification are pending for this change; display formatting still needs handset verification.

## Launcher interaction polish

- The app search field now exposes the Search keyboard action and dismisses the keyboard when submitted.
- The app count now uses singular/plural wording and labels the result as apps.
- Header settings and bottom navigation actions now expose button roles for assistive technology.
- These changes are CI-verifiable; touch and screen-reader behaviour still require handset testing.

## Home clock behaviour

- The Home clock now follows Android's configured 12-hour or 24-hour preference.
- The displayed minute clock refreshes at the next minute boundary instead of recomposing every second.
- CI verifies compilation and unit tests; actual display formatting still requires handset verification.

## Launcher search refinement

- Added a one-tap clear action to the app search field; it appears only when a query is present.
- The app list heading now distinguishes the full application list from filtered search results, and the count displays the actual number without artificial zero padding.
- This is a launcher interaction improvement; physical-device visual verification remains pending.

## Hybrid integration milestone

- Added a Home app settings handoff so the user can select LEGACY OS using Android's supported default-launcher flow.
- The launcher checks the currently resolved Home activity and only shows the setup prompt when LEGACY OS is not the selected Home app.
- This does not replace Samsung System UI, the Android framework, kernel, or firmware.
- Physical-device behaviour remains unverified until tested on the SM-G981V.


## Scope decision — launcher-first

- The active deliverable is the LEGACY OS Android launcher and its supported companion features.
- Firmware replacement remains paused while a verified bootloader path and recovery route are investigated for a compatible device.
- No firmware compatibility, unlockability, or recovery claim is accepted without model-specific evidence and a practical recovery test.
- Existing launcher work must not be presented as firmware progress.
