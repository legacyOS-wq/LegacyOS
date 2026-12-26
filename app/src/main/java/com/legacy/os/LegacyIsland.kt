package com.legacy.os

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val IslandSurface = Color(0xFF0D1B2C)
private val IslandMuted = Color(0xFF91AFC8)
private val IslandAccent = Color(0xFF35BFFF)

internal fun batteryPercentage(level: Int, scale: Int): Int? =
    if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else null

internal fun batteryChargingLabel(status: Int): String = when (status) {
    BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
    BatteryManager.BATTERY_STATUS_FULL -> "Fully charged"
    BatteryManager.BATTERY_STATUS_DISCHARGING -> "Not charging"
    BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not charging"
    else -> "Charging status unavailable"
}

internal data class BatterySnapshot(
    val percentage: Int?,
    val powerSaving: Boolean?,
    val chargingLabel: String
)

private fun readBatterySnapshot(context: Context): BatterySnapshot {
    val status = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = status?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = status?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val percentage = batteryPercentage(level, scale)
    val charging = batteryChargingLabel(
        status?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    )
    val powerManager = context.getSystemService(PowerManager::class.java)
    return BatterySnapshot(percentage, powerManager?.isPowerSaveMode, charging)
}

@Composable
fun LegacyIsland(refreshKey: Int, onOpenSettings: (String) -> Unit) {
    val context = LocalContext.current
    val batteryState = remember(context) {
        mutableStateOf(readBatterySnapshot(context))
    }
    DisposableEffect(context, refreshKey) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                batteryState.value = readBatterySnapshot(context)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(receiver, filter)
        }
        batteryState.value = readBatterySnapshot(context)
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    val battery = batteryState.value
    val media = LegacyMediaSessionState.snapshot.value
    val connectionStatus = remember(refreshKey) {
        val wifi = context.applicationContext.getSystemService(android.net.wifi.WifiManager::class.java)
        val audio = context.getSystemService(android.media.AudioManager::class.java)
        val airplaneEnabled: Boolean? = runCatching {
            android.provider.Settings.Global.getInt(
                context.contentResolver,
                android.provider.Settings.Global.AIRPLANE_MODE_ON,
                0
            ) == 1
        }.getOrNull()
        val locationEnabled: Boolean? = runCatching {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                context.getSystemService(android.location.LocationManager::class.java)
                    ?.isLocationEnabled
            } else {
                android.provider.Settings.Secure.getInt(
                    context.contentResolver,
                    "location_mode",
                    0
                ) != 0
            }
        }.getOrNull()
        val wifiLabel = runCatching {
            when {
                wifi == null -> "Wi-Fi unavailable"
                wifi.isWifiEnabled -> "Wi-Fi enabled"
                else -> "Wi-Fi disabled"
            }
        }.getOrDefault("Wi-Fi unavailable")
        val soundLabel = when (audio?.ringerMode) {
            android.media.AudioManager.RINGER_MODE_SILENT -> "Silent"
            android.media.AudioManager.RINGER_MODE_VIBRATE -> "Vibrate"
            android.media.AudioManager.RINGER_MODE_NORMAL -> "Sound on"
            else -> "Sound unavailable"
        }
        "$wifiLabel  ·  ${when (airplaneEnabled) { true -> "Airplane mode on"; false -> "Airplane mode off"; null -> "Airplane mode unavailable" }}  ·  ${when (locationEnabled) { true -> "Location on"; false -> "Location off"; null -> "Location unavailable" }}  ·  $soundLabel"
    }
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = Color(0xFF030305),
            shape = RoundedCornerShape(30.dp),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clickable(
                    onClickLabel = if (expanded) "Collapse LEGACY ISLAND" else "Expand LEGACY ISLAND",
                    role = Role.Button
                ) { expanded = !expanded }
                .semantics {
                    stateDescription = if (expanded) "Expanded" else "Collapsed"
                }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 17.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Surface(
                    color = IslandAccent,
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.height(7.dp).fillMaxWidth(0.035f)
                ) {}
                Text(
                    "LEGACY ISLAND",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.4.sp
                )
                Text(if (expanded) "−" else "+", color = IslandMuted, fontSize = 14.sp)
            }
        }

        AnimatedVisibility(visible = expanded) {
            Surface(
                color = IslandSurface,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "DEVICE STATUS",
                        color = IslandMuted,
                        fontSize = 10.sp,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(Modifier.height(7.dp))
                    Text(
                        buildString {
                            append(battery.percentage?.let { "Battery $it%" } ?: "Battery status unavailable")
                            append("  ·  ")
                            append(battery.chargingLabel)
                            append("  ·  ")
                            append(
                                when (battery.powerSaving) {
                                    true -> "Power saving on"
                                    false -> "Power saving off"
                                    null -> "Power saving status unavailable"
                                }
                            )
                        },
                        color = Color.White,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(7.dp))
                    Text(
                        connectionStatus,
                        color = IslandMuted,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "NOW PLAYING",
                        color = IslandMuted,
                        fontSize = 10.sp,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(Modifier.height(7.dp))
                    if (!media.accessEnabled) {
                        Text(
                            "Allow LEGACY OS media access to show playback details and controls.",
                            color = IslandMuted,
                            fontSize = 11.sp
                        )
                        Spacer(Modifier.height(7.dp))
                        Row(Modifier.fillMaxWidth()) {
                            IslandAction("Enable media access") { onOpenSettings("media") }
                        }
                    } else if (!media.hasSession) {
                        Text("No active media session.", color = IslandMuted, fontSize = 11.sp)
                    } else {
                        Text(
                            media.title.ifBlank { "Unknown track" },
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Text(
                            media.artist.ifBlank { "Unknown artist" },
                            color = IslandMuted,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            IslandAction("Previous") {
                                if (media.canSkipPrevious) LegacyMediaSessionState.skipPrevious()
                            }
                            IslandAction(if (media.isPlaying) "Pause" else "Play") {
                                LegacyMediaSessionState.togglePlayback()
                            }
                            IslandAction("Next") {
                                if (media.canSkipNext) LegacyMediaSessionState.skipNext()
                            }
                        }
                    }
                    Text(
                        "CONTROL CENTRE",
                        color = IslandMuted,
                        fontSize = 10.sp,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        IslandAction("Wi-Fi") { onOpenSettings("wifi") }
                        IslandAction("Sound") { onOpenSettings("sound") }
                        IslandAction("Display") { onOpenSettings("display") }
                    }
                    Spacer(Modifier.height(7.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        IslandAction("Battery") { onOpenSettings("battery") }
                        IslandAction("Airplane") { onOpenSettings("airplane") }
                        IslandAction("Location") { onOpenSettings("location") }
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.IslandAction(label: String, onClick: () -> Unit) {
    Surface(
        color = Color(0xFF142A40),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clickable(
                onClickLabel = "Open $label settings",
                role = Role.Button,
                onClick = onClick
            )
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.padding(horizontal = 3.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}
