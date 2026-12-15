#!/usr/bin/env python3
"""Read-only Android device audit for LEGACY OS firmware feasibility.

This tool uses ADB shell getprop only. It does not reboot, unlock, root,
flash, wipe, change settings, or read personal files from the device.
"""
from __future__ import annotations

import argparse
import json
import re
import subprocess
import sys
from typing import Sequence

PROPERTIES = {
    "model": "ro.product.model",
    "manufacturer": "ro.product.manufacturer",
    "device": "ro.product.device",
    "product": "ro.build.product",
    "hardware": "ro.hardware",
    "platform": "ro.board.platform",
    "soc_model": "ro.soc.model",
    "android_release": "ro.build.version.release",
    "sdk_level": "ro.build.version.sdk",
    "build_fingerprint": "ro.build.fingerprint",
    "build_id": "ro.build.id",
    "security_patch": "ro.build.version.security_patch",
    "bootloader": "ro.bootloader",
    "boot_device": "ro.boot.bootdevice",
    "slot_suffix": "ro.boot.slot_suffix",
    "flash_locked": "ro.boot.flash.locked",
    "verified_boot_state": "ro.boot.verifiedbootstate",
    "vbmeta_device_state": "ro.boot.vbmeta.device_state",
    "oem_unlock_supported": "ro.oem_unlock_supported",
}

GETPROP_LINE = re.compile(r"^\[([^]]+)\]: \[(.*)\]$")


class AuditError(RuntimeError):
    pass


def parse_getprop(output: str) -> dict[str, str]:
    properties: dict[str, str] = {}
    for line in output.splitlines():
        match = GETPROP_LINE.match(line.strip())
        if match:
            properties[match.group(1)] = match.group(2)
    return properties


def connected_device_count(output: str) -> tuple[int, int]:
    online = 0
    unauthorized = 0
    for line in output.splitlines()[1:]:
        fields = line.split()
        if len(fields) >= 2:
            if fields[1] == "device":
                online += 1
            elif fields[1] == "unauthorized":
                unauthorized += 1
    return online, unauthorized


def run_adb(adb: str, args: Sequence[str]) -> str:
    try:
        result = subprocess.run(
            [adb, *args],
            check=False,
            capture_output=True,
            text=True,
            timeout=20,
        )
    except FileNotFoundError as exc:
        raise AuditError("ADB was not found. Install Android platform-tools and retry.") from exc
    except subprocess.TimeoutExpired as exc:
        raise AuditError("ADB timed out. Check the USB connection and retry.") from exc

    if result.returncode != 0:
        detail = result.stderr.strip() or "ADB command failed."
        raise AuditError(detail)
    return result.stdout


def collect_audit(adb: str = "adb") -> dict[str, object]:
    devices = run_adb(adb, ["devices"])
    online, unauthorized = connected_device_count(devices)
    if online != 1:
        if unauthorized:
            raise AuditError("The device is not authorised. Approve the USB debugging prompt on the phone.")
        raise AuditError(f"Expected exactly one authorised device; found {online}.")

    raw_properties = parse_getprop(run_adb(adb, ["shell", "getprop"]))
    values = {name: raw_properties.get(prop, "") for name, prop in PROPERTIES.items()}
    missing = [name for name, value in values.items() if not value]
    return {
        "audit_version": 1,
        "method": "ADB getprop (read-only)",
        "device_count": online,
        "properties": values,
        "missing_properties": missing,
        "bootloader_assessment": (
            "UNVERIFIED: Android properties are clues only. They do not prove "
            "that this exact model/carrier variant can be bootloader-unlocked."
        ),
        "firmware_installation": "NOT TESTED; no bootloader or firmware operation was performed.",
    }


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--adb", default="adb", help="Path to the ADB executable")
    args = parser.parse_args()
    try:
        report = collect_audit(args.adb)
    except AuditError as exc:
        print(f"LEGACY OS device audit: {exc}", file=sys.stderr)
        return 2

    print(json.dumps(report, indent=2, sort_keys=True))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
