# LEGACY OS — Engineering Progress

Last updated: 16 December 2026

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


## Launcher and first-party utility work — 16 December 2026

- App drawer filtering is remembered against its actual inputs to avoid repeating label filtering during unrelated recompositions.
- App tiles expose one screen-reader label through the visible app name; the Android icon view is decorative.
- App launch and app-details actions report unavailable or blocked destinations instead of silently failing.
- Android settings handoffs now use a guarded fallback and show a message if even general Settings cannot be opened.
- Added a first-party Device Information screen showing manufacturer, model, Android release, API level, build identifier and LEGACY OS app version. It deliberately avoids serial numbers, IMEI values, contacts and private files.
- Link input now rejects explicit non-HTTP(S) URI schemes instead of treating them as website addresses. Tests cover mailto, javascript, whitespace trimming and uppercase HTTPS.
- CI builds now generate and verify a SHA-256 checksum alongside the debug APK artifact. This detects accidental file changes; it is not a digital signature and does not establish publisher identity.
- Builds #93 and #94 passed after the app-drawer accessibility and filtering changes. Builds #95 and #96 passed after the URL-scheme validation changes. Build #97 passed after guarded settings navigation was added. New Device Information and checksum workflow changes are awaiting their own CI run.
- These results are automated Linux builds and unit tests. They do not replace visual, touch, accessibility, battery, settings-handoff or installation testing on the physical SM-G981V.

## Seven-stage delivery status

| Stage | Current state | Remaining proof |
|---|---|---|
| 1. LEGACY OS Core | App/build foundation exists | Full lifecycle and target-device verification |
| 2. LEGACY Home | Clock, launcher handoff, app search and drawer exist | Responsive and accessibility checks on handset |
| 3. LEGACY ISLAND | Battery/radio/location/audio status and expand/collapse exist | Live-state accuracy and visual checks on handset |
| 4. LEGACY Control Centre | Supported Android settings shortcuts exist | Confirm each destination on SM-G981V; no direct protected toggles claimed |
| 5. LEGACY Apps | Device Information utility added; system utilities still limited | Build out and test additional first-party utilities |
| 6. LEGACY Security | Local URL heuristics, validation, local feedback and user-controlled share-sheet reports exist | Threat-intelligence design and false-positive review; no antivirus claim |
| 7. LEGACY Updates & Recovery | CI APK build and SHA-256 artifact verification exist | Protected signing key, signed release, update channel, rollback and tested recovery |

The seven stages are not marked complete. A stage requires implementation, tests, target-device compatibility evidence, known limitations and recovery implications. The debug APK is a testing artifact, not a production release.

## Release and firmware boundary

- The CI checksum is an integrity aid only. It is not a cryptographic publisher signature.
- No release signing key or production signing configuration is stored in the repository. Do not commit signing keys or passwords.
- The current SM-G981V remains blocked for firmware installation because an exact supported unlock and recovery route has not been proven.
- No bootloader unlock, root, flashing, wiping, repartitioning or firmware installation has been performed.


- Security Centre now offers an explicit share-sheet report action for the submitted URL and local assessment. The user chooses whether and where to share it; LEGACY OS does not upload it to a reporting service.


- The Home clock's minute-refresh loop now restarts when the launcher resumes, so returning from Settings refreshes the displayed time instead of waiting for the next old timer boundary.
- The APK checksum is generated from the artifact's own directory so the checksum file remains verifiable after the downloaded artifact is extracted.

- Added [APK Release and Recovery Plan](RELEASE-AND-RECOVERY.md), covering signing-key custody, signature verification, update compatibility, and fallback to Samsung One UI Home. These are documented gates, not yet tested release capabilities.


## iOS-inspired home clock customisation — 16 December 2026

- Added a clock customisation dialog on the Home screen.
- Four selectable typography treatments are available: Classic, Rounded-style sans serif, Serif and Monospaced.
- Four clock colours are available: white, LEGACY neon blue, lavender and warm amber.
- Style and colour choices are saved in app preferences and restored on the next launch.
- The clock continues to use the device locale and Android 12/24-hour preference.
- Rounded is a bold sans-serif treatment using the available system font family; it is not Apple's proprietary San Francisco Rounded font.
- Automated build and unit-test verification is pending. Visual sizing, accessibility and touch testing still need the physical SM-G981V.

## Release signing preparation — 17 December 2026

- Added Gradle release signing configuration that reads the existing keystore path and passwords from environment variables; credentials are not stored in Git.
- Release packaging now stops with a clear error when the keystore or required credentials are missing, rather than silently creating an unsigned release.
- Added `tools/release/build-signed-apk.sh` to prompt locally for the existing keystore and key passwords, build the release APK, verify its signature with Android SDK `apksigner`, and print a SHA-256 checksum.
- Added local release-build instructions to `docs/RELEASE-AND-RECOVERY.md`.
- CI Build #127 passed on commit `b98be1b`: device-audit tests, Android unit tests, debug APK build, checksum verification and artifact upload all succeeded.
- Build #127 is a **debug APK**. It does not prove the local keystore has signed a release APK. The signed release build and signature verification still require running the local helper in the Codespaces environment where the keystore exists.
- No keystore or password was uploaded to GitHub. Physical installation, update-over-existing-install and recovery tests remain pending.
