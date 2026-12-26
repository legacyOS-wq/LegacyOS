package com.legacy.os

import android.os.BatteryManager
import org.junit.Assert.assertEquals
import org.junit.Test

class LegacyIslandTest {
    @Test
    fun reportsChargingState() {
        assertEquals("Charging", batteryChargingLabel(BatteryManager.BATTERY_STATUS_CHARGING))
    }

    @Test
    fun reportsFullyChargedState() {
        assertEquals("Fully charged", batteryChargingLabel(BatteryManager.BATTERY_STATUS_FULL))
    }

    @Test
    fun reportsDischargingState() {
        assertEquals("Not charging", batteryChargingLabel(BatteryManager.BATTERY_STATUS_DISCHARGING))
    }

    @Test
    fun reportsNotChargingState() {
        assertEquals("Not charging", batteryChargingLabel(BatteryManager.BATTERY_STATUS_NOT_CHARGING))
    }

    @Test
    fun reportsUnavailableForUnknownState() {
        assertEquals("Charging status unavailable", batteryChargingLabel(-1))
    }

    @Test
    fun calculatesBatteryPercentage() {
        assertEquals(50, batteryPercentage(50, 100))
        assertEquals(75, batteryPercentage(3, 4))
        assertEquals(100, batteryPercentage(100, 100))
    }

    @Test
    fun rejectsUnavailableBatteryMeasurements() {
        assertEquals(null, batteryPercentage(-1, 100))
        assertEquals(null, batteryPercentage(50, 0))
        assertEquals(null, batteryPercentage(50, -1))
    }

    @Test
    fun clampsBatteryPercentageToValidRange() {
        assertEquals(100, batteryPercentage(120, 100))
        assertEquals(0, batteryPercentage(0, 100))
    }
}
