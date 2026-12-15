import unittest
from unittest.mock import patch

from audit_device import AuditError, collect_audit, connected_device_count, parse_getprop


class DeviceAuditTests(unittest.TestCase):
    def test_parse_getprop_keeps_values_with_spaces(self):
        values = parse_getprop(
            "[ro.product.model]: [SM-G981V]\n"
            "[ro.build.fingerprint]: [samsung/x1q/x1q:13/BUILD/123:user/release-keys]\n"
        )
        self.assertEqual(values["ro.product.model"], "SM-G981V")
        self.assertIn("release-keys", values["ro.build.fingerprint"])

    def test_connected_device_count_ignores_offline_devices(self):
        online, unauthorized = connected_device_count(
            "List of devices attached\n"
            "serial-one device product:x1q\n"
            "serial-two unauthorized usb:1-2\n"
            "serial-three offline usb:1-3\n"
        )
        self.assertEqual((online, unauthorized), (1, 1))

    def test_audit_refuses_one_online_device_when_another_is_unauthorised(self):
        output = (
            "List of devices attached\\n"
            "serial-one device\\n"
            "serial-two unauthorized usb:1-2\\n"
        )
        with patch("audit_device.run_adb", return_value=output):
            with self.assertRaisesRegex(AuditError, "not authorised"):
                collect_audit()

    def test_audit_refuses_an_offline_device_alongside_the_target(self):
        output = (
            "List of devices attached\\n"
            "serial-one device\\n"
            "serial-two offline usb:1-3\\n"
        )
        with patch("audit_device.run_adb", return_value=output):
            with self.assertRaisesRegex(AuditError, "exactly one listed"):
                collect_audit()

    def test_audit_refuses_multiple_connected_devices(self):
        with patch("audit_device.run_adb", return_value=(
            "List of devices attached\nserial-one device\nserial-two device\n"
        )):
            with self.assertRaisesRegex(AuditError, "exactly one"):
                collect_audit()

    def test_audit_marks_bootloader_unlockability_unverified(self):
        props = (
            "[ro.product.model]: [SM-G981V]\n"
            "[ro.product.device]: [x1q]\n"
            "[ro.boot.flash.locked]: [1]\n"
        )
        with patch("audit_device.run_adb", side_effect=[
            "List of devices attached\nserial-one device\n",
            props,
        ]):
            report = collect_audit()
        self.assertEqual(report["properties"]["model"], "SM-G981V")
        self.assertIn("UNVERIFIED", report["bootloader_assessment"])
        self.assertIn("NOT TESTED", report["firmware_installation"])


if __name__ == "__main__":
    unittest.main()
