# LEGACY OS — Platform Foundation Assessment

Last updated: 15 December 2026

## Platform direction

LEGACY OS should be developed as a maintained Android Open Source Project (AOSP)-derived platform distribution. AOSP is the platform source foundation; LEGACY OS product identity, system applications, user experience, platform policy and release engineering are developed on top of a compatible base.

AOSP uses Soong, with build definitions in `Android.bp`, and Ninja as part of its build pipeline. AOSP source is assembled from multiple Git repositories using Repo manifests. Do not treat the current Gradle launcher project as an AOSP tree.

## Build-host requirement

The current AOSP setup documentation states that a development workstation should be 64-bit x86 Linux with at least 400 GB free disk space and 64 GB RAM for a full current source checkout/build workflow. This is far beyond the requirements of the existing APK CI job. The full platform source must not be downloaded into the phone or a small Codespace volume.

A dedicated Linux workstation or appropriately sized remote build host is required before a full AOSP checkout is attempted.

## Device compatibility research

- Target phone: Samsung SM-G981V, Snapdragon 865, x1q.
- Official LineageOS catalogue lists the Exynos Galaxy S20 as x1s; it does not list the target SM-G981V as a supported device.
- A third-party x1q package listing names SM-G981N, SM-G9810, selected Japanese variants and SM-G981U1. It does not name SM-G981V.
- The same third-party listing says US carrier U and Canadian W variants require an unlocked bootloader. It does not establish an unlock method for SM-G981V.
- A third-party model reference reports SM-G981V as locked, but this is not manufacturer confirmation.

These sources establish no safe, supported firmware installation path for SM-G981V. The exact device remains blocked pending trustworthy evidence and a non-destructive audit.

## Base selection status

**No base has been selected yet.**

This is intentional. Selecting a ROM based only on a shared SoC or codename is not enough. A viable base must have:
- active and credible maintenance,
- an exact supported device target,
- compatible kernel and vendor interfaces,
- a documented installation path,
- a tested recovery/restore path,
- acceptable security update practices and licensing.

The official AOSP baseline and an AOSP-derived community platform should be compared after the device target is chosen. No third-party image is being recommended for the SM-G981V.

## Source references

- AOSP setup and host requirements: https://source.android.com/docs/setup/start/requirements
- AOSP build overview: https://source.android.com/docs/setup/build
- Official LineageOS device catalogue: https://lineageos.github.io/lineage_wiki/devices/
- Community x1q compatibility listing: https://sourceforge.net/projects/minsos/files/x1q/
- SM-G981V model-specific bootloader reference (third-party): https://is-it-rootable.roufsweb.com/model/sm-g981v/

## Next engineering action

Run the read-only audit from a trusted computer with ADB installed, then inspect the resulting JSON locally. Share only the fields needed for compatibility review; remove serial numbers and other personal identifiers if present. The script itself reads selected system properties only and does not invoke fastboot or change device state.
