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
}
