# LEGACY OS — APK Release and Recovery Plan

## Scope

This document covers the Android launcher APK only. It does not describe a firmware image, an OTA system, or a replacement for Samsung recovery. Android and Samsung firmware remain in control of device boot and recovery.

## Current build output

The GitHub Actions workflow builds a debug APK, runs the repository's automated tests, generates a SHA-256 checksum, verifies that checksum, and stores both files as a workflow artifact.

A checksum detects accidental file changes. It does not prove who built the APK or who published it. A debug artifact is for controlled testing, not a public production release.

## Production signing gate

A production release must use a dedicated Android release keystore. The private keystore and passwords must never be committed to this repository, embedded in source code, or pasted into chat.

Before enabling a signed release workflow:

1. Generate a dedicated release key in a trusted environment controlled by the project owner.
2. Keep an offline encrypted backup of the keystore and its recovery information.
3. Store the keystore and passwords in protected GitHub Actions secrets with least-privilege access.
4. Configure a release build that signs with that key only when all required secrets are present.
5. Verify the APK signature with Android SDK build tools.
6. Record the signing certificate SHA-256 fingerprint and compare it with the first approved test release.
7. Publish the APK, checksum, version, supported Android range, release notes and known issues together.

If the original signing key is lost, Android will normally reject an update signed by a different key. Do not rotate the key casually.

## Update policy

- Increase the app version code for every distributed update.
- Keep the same application ID and signing certificate for normal in-place updates.
- Test updates from the previous approved version before distribution.
- Do not implement silent downloads or installation. Android must show its normal package-installation consent flow.
- Do not claim an update is verified until signature and checksum checks have succeeded.
- Keep the Samsung/Android system update mechanism separate from LEGACY OS app updates.

## Launcher recovery

If LEGACY OS fails to start or the user wants to return to Samsung's launcher:

1. Use Android's system navigation to open Settings.
2. Open Apps, then Default apps, then Home app (wording may vary by One UI version).
3. Select the Samsung One UI Home launcher.
4. Keep Samsung One UI Home installed during testing.

The exact menu labels and recovery route must be checked on the target SM-G981V before release instructions are treated as device-verified.

## App update recovery

A failed update must not require firmware flashing or a bootloader operation. The release process must retain the last approved APK and its checksum. If an update fails, restore the previous supported app version only through a tested Android installation path and the same signing certificate. Android may block downgrading to a lower version code; if so, do not instruct users to force installation or clear package protections. Use the documented Samsung launcher fallback while a corrected higher-version update is prepared.

Because the current test build uses Android's debug signing configuration and no project-owned release key has been configured, in-place update compatibility between CI runs is not yet guaranteed.

## Release blockers

- Project-owned release keystore and protected CI secrets are not configured.
- Signed release variant and signature-verification CI are not implemented.
- In-place update from one approved build to the next has not been tested on the SM-G981V.
- Launcher fallback and app recovery steps have not been physically tested on the SM-G981V.
- No automatic updater or OTA firmware mechanism exists.

## Approval rule

Do not publish a production or paid release until the signing, update, recovery, privacy, accessibility and target-device test gates are passed and the owner explicitly approves the release.

## Local signed APK build

The repository includes `tools/release/build-signed-apk.sh` for a local release build when the existing keystore is present at `$HOME/legacy-os-signing/legacy-os-upload.jks`.

Run it from the repository root with:

```bash
bash tools/release/build-signed-apk.sh
```

The script prompts for the keystore password without echoing it, then prompts for the key password (press Enter if it is the same). It keeps credentials in the current shell process environment only, builds the release APK, verifies the APK signature with Android SDK `apksigner`, and prints a SHA-256 checksum. It does not upload the keystore or credentials.

A successful script run is still not a physical-device installation test. Confirm the certificate fingerprint against the approved keystore record and test installation/update behaviour on the target handset before distributing the APK.
