# LEGACY OS — Firmware Replacement Track

## Goal

Build LEGACY OS as a complete, independently branded operating-system distribution rather than treating the launcher as the operating system. The Android launcher remains a separate experience prototype; it is not firmware and cannot replace the boot chain, kernel, system image, or recovery environment.

## First target and hard constraint

- Device: Samsung Galaxy S20 5G, model **SM-G981V**.
- SoC/device family: Snapdragon 865 / **x1q**.
- The Exynos **SM-G981B / x1s** is a different hardware target. Its images, kernels, device trees, and flashing instructions are incompatible and must not be used.
- Public compatibility references describe the SM-G981V bootloader as locked. This is a blocker until the exact handset's unlockability is established from reliable, device-specific evidence.
- No bootloader unlock, root, flashing, wiping, repartitioning, or firmware installation is authorised by this document.


## Initial compatibility research (15 December 2026)

The available community compatibility listing for the Snapdragon S20 family names SM-G981N, SM-G9810, SM-G981U1 and selected regional variants under x1q. It separately says US carrier U and Canadian W models require an unlocked bootloader. It does **not** list SM-G981V in the supported x1q variants. This must not be interpreted as SM-G981V support.

A model-specific compatibility reference classifies SM-G981V as bootloader-locked and reports no supported custom recovery or kernel route. However, further research found an important historical exception: a 2021 guide to the paid SamPWND remote service explicitly lists **SM-G981V** among supported Snapdragon Galaxy S20 models. The guide describes a device-specific unlock token and a process requiring a Windows computer and remote assistance. This means it would be inaccurate to say that no unlock route has ever existed for SM-G981V.

That historical listing does **not** prove that SamPWND is still operating, that it supports the handset's current bootloader revision/security state, or that a token can currently be obtained. The official service website could not be independently verified during this research. It is also a third-party paid process, not an official Samsung unlock method. Do not pay, share device identifiers, install remote-access software, or attempt an unlock based on the old guide.

The current MinsOS x1q page still does not list SM-G981V among its S20 build targets. It lists selected models and says US carrier U and Canadian W variants require an unlocked bootloader; it does not explicitly extend that statement to the V variant. Therefore, the precise decision is: **hardware family match confirmed; current bootloader unlockability unverified; MinsOS/other firmware compatibility for SM-G981V not confirmed; no safe flash path established.**

Sources:
- [Community x1q compatibility listing and exact supported model table](https://sourceforge.net/projects/minsos/files/x1q/)
- [2021 SamPWND guide — explicitly lists SM-G981V, but is historical](https://www.thecustomdroid.com/sampwnd-unlock-bootloader-samsung-snapdragon/)
- [SM-G981V bootloader compatibility reference](https://is-it-rootable.roufsweb.com/model/sm-g981v/)
- [SM-G981V stock firmware identifiers and hardware details](https://samfrew.com/download/Galaxy__S20__5G__/nhgz/CCT/G981VSQSCHYC1/G981VOYNCHYC1)

No instructions in these sources authorise flashing. Do not attempt to substitute SM-G981U1, SM-G9810, SM-G981N, or x1s packages for SM-G981V.

## What a real firmware replacement requires

1. A legally and technically usable base platform and a reproducible source/build environment.
2. Confirmed boot-chain and bootloader unlock path for the exact device SKU and carrier variant.
3. Device-specific kernel source/configuration, device tree, vendor interface and proprietary hardware components where required.
4. A compatible boot, vendor, system and product image layout, including verified partition sizes and slot/recovery behaviour.
5. Working display/touch, modem, Wi-Fi, Bluetooth, audio, camera, sensors, GPS, storage, power management, biometrics and encryption.
6. A safe recovery route and a tested way to restore known-good stock firmware before any installation attempt.
7. A maintainable update design, signing keys kept private, integrity checks, rollback strategy and documented release process.
8. Functional, compatibility, privacy and security testing on the exact target hardware.

A launcher APK, a successful Gradle build, or an emulator screenshot does not satisfy these requirements.

## Work gates

### Gate 0 — Device feasibility (must pass first)

- Record the exact model, carrier/CSC, current firmware build and bootloader revision from Android's device information.
- Establish whether the bootloader can be unlocked on this exact SM-G981V. Do not infer this from another S20 model.
- Identify trustworthy device-specific kernel, device-tree, vendor and recovery sources.
- Confirm that a complete stock restore package and a reliable recovery method exist.
- Produce a written compatibility decision with source links and unresolved risks.

**Stop condition:** if the bootloader cannot be unlocked or there is no tested recovery route, do not attempt to flash a replacement OS on this handset. Continue platform development using an emulator or a supported development device instead.

### Gate 1 — Platform foundation

- Select and pin a supported AOSP-derived base after checking maintenance status, security support and device compatibility.
- Reproduce an unmodified baseline build before adding LEGACY OS branding or features.
- Document build host requirements, source manifests, toolchain versions, proprietary component provenance and licensing.
- Keep the build reproducible and record source revisions.

### Gate 2 — Device bring-up

- Build and boot a device-specific image only after Gate 0 is passed.
- Validate each hardware subsystem independently.
- Keep recovery and stock restore available throughout testing.
- Do not call the system daily-driver ready while core hardware, encryption, update or recovery paths remain unverified.

### Gate 3 — LEGACY platform integration

- Integrate the LEGACY system identity, home experience, Island, Control Centre, first-party apps and Security Centre at the appropriate system layers.
- Define system permissions and privacy boundaries; private conversations and notification contents must not be silently inspected or transmitted.
- Replace prototype-only behaviours with real platform services and auditable implementations.

### Gate 4 — Release readiness

- Test clean installation, upgrades, failed updates, rollback/recovery, data migration, factory reset, hardware compatibility and security controls.
- Publish a signed build, checksums, supported-device list, known issues and recovery instructions.
- Release only for devices that passed the complete test matrix.

## Immediate work before any device operation

The next deliverable is a device-feasibility report for the exact SM-G981V, not a flashable image. Until the unlock and recovery gates are proven, firmware work must stay in source research, reproducible host builds and emulator/device-independent platform development.

## Current repository status

The existing `app/` module is a Kotlin/Jetpack Compose Android application. It contains launcher, Island, Control Centre and user-initiated link-checking prototypes. It does not currently contain an AOSP manifest checkout, kernel tree, device tree, vendor blobs, boot image, recovery image, or firmware build configuration.

The existing APK CI workflow verifies the Android application only. It is not a firmware build or device-compatibility test.

## Deadline honesty

A complete, hardware-tested replacement firmware cannot be responsibly promised for the current handset by a short same-night deadline. The near-term milestone is to establish whether this exact device is a viable target and produce a verified platform-development path. No destructive device operation is part of that milestone.
