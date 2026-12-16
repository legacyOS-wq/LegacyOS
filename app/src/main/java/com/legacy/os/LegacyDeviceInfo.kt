package com.legacy.os

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DeviceInfoBackground = Color(0xFF050B16)
private val DeviceInfoSurface = Color(0xFF0D1B2C)
private val DeviceInfoBlue = Color(0xFF35BFFF)
private val DeviceInfoMuted = Color(0xFF91AFC8)

@Composable
fun LegacyDeviceInfo(onBack: () -> Unit) {
    val context = LocalContext.current
    val appVersion = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "Unavailable"
    }
    val details = listOf(
        "Manufacturer" to Build.MANUFACTURER.orEmpty().ifBlank { "Unavailable" },
        "Device model" to Build.MODEL.orEmpty().ifBlank { "Unavailable" },
        "Android version" to Build.VERSION.RELEASE.orEmpty().ifBlank { "Unavailable" },
        "Android API level" to Build.VERSION.SDK_INT.toString(),
        "Build identifier" to Build.DISPLAY.orEmpty().ifBlank { "Unavailable" },
        "LEGACY OS version" to appVersion
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeviceInfoBackground)
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = DeviceInfoBlue)
                Text(" BACK", color = DeviceInfoBlue)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = DeviceInfoBlue)
            Text(
                "DEVICE INFORMATION",
                modifier = Modifier.padding(start = 10.dp),
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            "Basic details reported by Android on this device.",
            color = DeviceInfoMuted,
            fontSize = 13.sp
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DeviceInfoSurface)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                details.forEachIndexed { index, item ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.first.uppercase(), color = DeviceInfoMuted, fontSize = 10.sp)
                        Text(item.second, color = Color.White, fontSize = 14.sp)
                    }
                    if (index != details.lastIndex) {
                        Spacer(
                            Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color(0xFF20364B))
                        )
                    }
                }
            }
        }
        Text(
            "This page does not read serial numbers, IMEI values, contacts, or private files. Android remains responsible for firmware and protected system services.",
            color = DeviceInfoMuted,
            fontSize = 11.sp
        )
    }
}
