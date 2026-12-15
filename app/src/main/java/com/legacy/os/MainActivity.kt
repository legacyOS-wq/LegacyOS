package com.legacy.os

import android.content.Intent
import android.content.ComponentName
import android.net.Uri
import android.content.pm.ResolveInfo
import android.os.Bundle
import android.widget.ImageView
import android.provider.Settings
import android.text.format.DateFormat as AndroidDateFormat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Background = Color(0xFF050B16)
private val SurfaceDark = Color(0xFF0D1B2C)
private val NeonBlue = Color(0xFF35BFFF)
private val Muted = Color(0xFF91AFC8)

class MainActivity : ComponentActivity() {
    private var resumeVersion by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(5, 11, 22)
        window.navigationBarColor = android.graphics.Color.rgb(8, 8, 13)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Background,
                    surface = SurfaceDark,
                    primary = NeonBlue
                )
            ) {
                LegacyHome(resumeVersion)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumeVersion++
    }
}

@Composable
fun LegacyHome(resumeVersion: Int) {
    var securityOpen by remember { mutableStateOf(false) }
    if (securityOpen) {
        LegacySecurityCentre(onBack = { securityOpen = false })
        return
    }
    val context = LocalContext.current
    val pm = context.packageManager
    val isDefaultHome = remember(resumeVersion) {
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        pm.resolveActivity(homeIntent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo?.packageName == context.packageName
    }
    val apps = remember(resumeVersion) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        pm.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != context.packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(pm).toString().lowercase() }
    }

    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            val currentTime = System.currentTimeMillis()
            now = currentTime
            val millisUntilNextMinute = 60_000L - (currentTime % 60_000L)
            delay(millisUntilNextMinute)
        }
    }

    val time = remember(now) {
        val pattern = if (AndroidDateFormat.is24HourFormat(context)) "HH:mm" else "h:mm"
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(now))
    }
    val date = remember(now) {
        val locale = context.resources.configuration.locales[0] ?: Locale.getDefault()
        val datePattern = AndroidDateFormat.getBestDateTimePattern(locale, "EEEEdMMMM")
        SimpleDateFormat(datePattern, locale).format(Date(now))
    }
    val hour = remember(now) {
        java.util.Calendar.getInstance().apply { timeInMillis = now }
            .get(java.util.Calendar.HOUR_OF_DAY)
    }
    val greeting = when (hour) {
        in 5..11 -> "GOOD MORNING."
        in 12..16 -> "GOOD AFTERNOON."
        in 17..21 -> "GOOD EVENING."
        else -> "GOOD NIGHT."
    }

    var search by remember { mutableStateOf("") }
    val searchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("LEGACY", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(" ♧", color = NeonBlue, fontSize = 22.sp)
            Spacer(Modifier.weight(1f))
            Icon(
                Icons.Default.Settings,
                contentDescription = "Open device settings",
                tint = Muted,
                modifier = Modifier.clickable(role = Role.Button) {
                    context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                }
            )
        }

        Spacer(Modifier.height(16.dp))
        LegacyIsland(resumeVersion) { destination ->
            val settingsAction = when (destination) {
                "wifi" -> android.provider.Settings.ACTION_WIFI_SETTINGS
                "sound" -> android.provider.Settings.ACTION_SOUND_SETTINGS
                "display" -> android.provider.Settings.ACTION_DISPLAY_SETTINGS
                else -> android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS
            }
            runCatching {
                context.startActivity(Intent(settingsAction))
            }.onFailure {
                context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
            }
        }
        Spacer(Modifier.height(22.dp))
        if (!isDefaultHome) {
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().clickable(role = Role.Button) {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                    }.onFailure {
                        context.startActivity(Intent(Settings.ACTION_SETTINGS))
                    }
                }
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Home, contentDescription = null, tint = NeonBlue)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("MAKE LEGACY YOUR HOME", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Choose LEGACY OS in Android's home app settings.", color = Muted, fontSize = 11.sp)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = "Open home app settings", tint = Muted)
                }
            }
            Spacer(Modifier.height(18.dp))
        }
        Text(greeting, color = Muted, fontSize = 12.sp, letterSpacing = 3.sp)
        Spacer(Modifier.height(8.dp))
        Text(time, color = Color.White, fontSize = 60.sp, fontWeight = FontWeight.Light)
        Text(date, color = Muted, fontSize = 14.sp)

        Spacer(Modifier.height(25.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(25.dp),
            modifier = Modifier.fillMaxWidth().clickable { securityOpen = true }
        ) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Security, contentDescription = null, tint = NeonBlue)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("SECURITY CENTRE", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("Check suspicious links on this device.", color = Muted, fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(25.dp))
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth().focusRequester(searchFocusRequester),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
            placeholder = { Text("Search your apps...", color = Muted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Muted) },
            shape = RoundedCornerShape(18.dp),
            trailingIcon = {
                if (search.isNotEmpty()) {
                    IconButton(onClick = { search = "" }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Clear app search",
                            tint = Muted
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonBlue,
                unfocusedBorderColor = SurfaceDark,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )

        Spacer(Modifier.height(20.dp))
        val notificationAccessEnabled = remember(resumeVersion) {
            val enabledListeners = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ).orEmpty()
            enabledListeners.split(':').contains(
                ComponentName(context, LegacyNotificationListener::class.java).flattenToString()
            )
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(17.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = NeonBlue)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("NOTIFICATION ACCESS", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (notificationAccessEnabled) "Permission enabled" else "Permission not enabled",
                            color = if (notificationAccessEnabled) NeonBlue else Muted,
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Android will let LEGACY OS receive notification events while access is enabled. This version does not save or send notification content.",
                    color = Muted,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    }.onFailure {
                        context.startActivity(Intent(Settings.ACTION_SETTINGS))
                    }
                }) {
                    Text("OPEN NOTIFICATION ACCESS", color = NeonBlue, fontSize = 11.sp)
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        val filtered = apps.filter { it.loadLabel(pm).toString().contains(search, true) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (search.isBlank()) "YOUR APPLICATIONS" else "SEARCH RESULTS",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.weight(1f))
            Text(
                if (filtered.size == 1) "1 APP" else "${filtered.size} APPS",
                color = NeonBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(14.dp))
        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (search.isBlank()) "No launchable apps found." else "No apps match your search.",
                    color = Muted,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 72.dp),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                items(filtered, key = { it.activityInfo.packageName }) { AppTile(it) }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf(
                Icons.Default.Home to "Home",
                Icons.Default.Search to "Search",
                Icons.Default.Settings to "Settings"
            ).forEachIndexed { index, pair ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable(role = Role.Button) {
                            when (index) {
                                0 -> search = ""
                                1 -> {
                                    searchFocusRequester.requestFocus()
                                    keyboardController?.show()
                                }
                                2 -> context.startActivity(
                                    Intent(android.provider.Settings.ACTION_SETTINGS)
                                )
                            }
                        }
                        .padding(8.dp)
                ) {
                    Icon(pair.first, contentDescription = pair.second, tint = if (index == 0) NeonBlue else Muted)
                    Text(pair.second, color = Muted, fontSize = 10.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppTile(app: ResolveInfo) {
    val context = LocalContext.current
    val pm = context.packageManager
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                role = Role.Button,
                onClick = {
                    pm.getLaunchIntentForPackage(app.activityInfo.packageName)?.let {
                        context.startActivity(it)
                    }
                },
                onLongClick = {
                    val details = Intent(
                        android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                    ).apply {
                        data = Uri.parse("package:${app.activityInfo.packageName}")
                    }
                    runCatching { context.startActivity(details) }
                },
                onLongClickLabel = "Open app details"
            )
            .padding(vertical = 8.dp)
    ) {
        AndroidView(
            factory = {
                ImageView(it).apply {
                    setImageDrawable(app.loadIcon(pm))
                    contentDescription = app.loadLabel(pm).toString()
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }
            },
            modifier = Modifier.size(48.dp)
        )
        Spacer(Modifier.height(7.dp))
        Text(app.loadLabel(pm).toString(), color = Color.White, fontSize = 11.sp, maxLines = 1)
    }
}
