# LEGACY OS device audit

This is the first read-only step in the firmware replacement feasibility work.

## What it collects

The script reads Android system properties for the model, product/device identifiers, hardware platform, Android release, build fingerprint, security patch, bootloader identifier, boot slot, and selected verified-boot / unlock-related properties.

It does not read messages, contacts, photos, application data, account details, or personal files.

## Requirements

- A computer or Codespace with Android Platform Tools (ADB) installed.
- USB debugging enabled on the phone.
- The phone connected over USB and the debugging computer authorised on the phone.

## Run

From the repository root:

```sh
python3 tools/device-audit/audit_device.py
```

To use a non-default ADB executable:

```sh
python3 tools/device-audit/audit_device.py --adb /path/to/adb
```

Save a report locally if needed:

```sh
python3 tools/device-audit/audit_device.py > sm-g981v-device-audit.json
```

Review the report before sharing it. The build fingerprint and bootloader identifiers are device configuration information.

## Important limits

- Exactly one authorised ADB device must be connected.
- Missing properties are reported rather than guessed.
- Values such as `ro.boot.flash.locked`, `ro.oem_unlock_supported`, and verified-boot state are diagnostic clues, not proof that a carrier-specific bootloader can be unlocked.
- This tool never invokes fastboot and never changes the device.
- A successful report is not a firmware compatibility result. The exact model and carrier unlock path still need independent verification.

## Tests

```sh
python3 -m unittest discover -s tools/device-audit -p 'test_*.py' -v
```
