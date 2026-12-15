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


def connected_device_states(output: str) -> list[str]:
    lines = output.splitlines()
    if not lines or lines[0].strip() != "List of devices attached":
        raise AuditError("ADB returned an unrecognised device list.")
    states = []
    for line in lines[1:]:
        fields = line.split()
        if len(fields) >= 2:
            states.append(fields[1])
    return states


def connected_device_count(output: str) -> tuple[int, int]:
    states = connected_device_states(output)
    return states.count("device"), states.count("unauthorized")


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
    states = connected_device_states(devices)
    online = states.count("device")
    unauthorized = states.count("unauthorized")
    if len(states) != 1 or online != 1:
        if unauthorized:
            raise AuditError("A connected device is not authorised. Approve the USB debugging prompt and leave only the intended device connected.")
        raise AuditError(
            f"Expected exactly one listed and authorised device; found {len(states)} listed, {online} authorised."
        )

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
