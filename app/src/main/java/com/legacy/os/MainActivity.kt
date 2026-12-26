package com.legacy.os

import android.content.Intent
import android.net.Uri
import android.content.pm.ResolveInfo
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.shape.CircleShape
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

private fun openAndroidSettings(context: android.content.Context, action: String) {
    val opened = runCatching {
        context.startActivity(Intent(action))
    }.isSuccess
    if (!opened) {
        val fallbackOpened = runCatching {
            context.startActivity(Intent(Settings.ACTION_SETTINGS))
        }.isSuccess
        if (!fallbackOpened) {
            Toast.makeText(
                context,
                "Android settings could not be opened.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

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
    var deviceInfoOpen by remember { mutableStateOf(false) }
    if (securityOpen) {
        LegacySecurityCentre(onBack = { securityOpen = false })
        return
    }
    if (deviceInfoOpen) {
        LegacyDeviceInfo(onBack = { deviceInfoOpen = false })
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
    LaunchedEffect(resumeVersion) {
        while (true) {
            val currentTime = System.currentTimeMillis()
            now = currentTime
            val millisUntilNextMinute = 60_000L - (currentTime % 60_000L)
            delay(millisUntilNextMinute)
        }
    }

    val deviceLocale = remember(context.resources.configuration) {
        context.resources.configuration.locales[0] ?: Locale.getDefault()
    }
    val time = remember(now, deviceLocale) {
        val skeleton = if (AndroidDateFormat.is24HourFormat(context)) "Hm" else "hm"
        val timePattern = AndroidDateFormat.getBestDateTimePattern(deviceLocale, skeleton)
        SimpleDateFormat(timePattern, deviceLocale).format(Date(now))
    }
    val date = remember(now, deviceLocale) {
        val datePattern = AndroidDateFormat.getBestDateTimePattern(deviceLocale, "EEEEdMMMM")
        SimpleDateFormat(datePattern, deviceLocale).format(Date(now))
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

    val clockPreferences = remember(context) {
        context.getSharedPreferences("legacy_clock_preferences", android.content.Context.MODE_PRIVATE)
    }
    var clockStyle by remember {
        mutableIntStateOf(clockPreferences.getInt("clock_style", 0).coerceIn(0, 3))
    }
    var clockColor by remember {
        mutableIntStateOf(clockPreferences.getInt("clock_color", 0).coerceIn(0, 3))
    }
    var clockSize by remember {
        mutableFloatStateOf(clockPreferences.getInt("clock_size", 60).coerceIn(48, 72).toFloat())
    }
    var clockCustomisationOpen by remember { mutableStateOf(false) }
    val clockStyles = listOf(
        "CLASSIC" to FontFamily.SansSerif,
        "ROUNDED" to FontFamily.SansSerif,
        "SERIF" to FontFamily.Serif,
        "MONOSPACED" to FontFamily.Monospace
    )
    val clockColors = listOf(
        Color.White,
        NeonBlue,
        Color(0xFFB9A5FF),
        Color(0xFFFFD6A5)
    )

    var search by remember { mutableStateOf("") }
    var showFavorites by remember { mutableStateOf(false) }
    val favoritesPreferences = remember(context) {
        context.getSharedPreferences("legacy_app_drawer", android.content.Context.MODE_PRIVATE)
    }
    var favoritePackages by remember {
        mutableStateOf(favoritesPreferences.getStringSet("favorite_packages", emptySet()).orEmpty().toSet())
    }
    fun toggleFavorite(packageName: String) {
        val updated = favoritePackages.toMutableSet().apply {
            if (!add(packageName)) remove(packageName)
        }
        favoritePackages = updated
        favoritesPreferences.edit().putStringSet("favorite_packages", updated.toSet()).apply()
    }
    val searchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    Box(
        Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp)
    ) {
        Column(Modifier.fillMaxSize()) {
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
                    openAndroidSettings(context, Settings.ACTION_SETTINGS)
                }
            )
        }

        if (!isDefaultHome) {
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().clickable(role = Role.Button) {
                    openAndroidSettings(context, Settings.ACTION_HOME_SETTINGS)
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
        Text(
            time,
            color = clockColors[clockColor],
            fontSize = clockSize.sp,
            fontWeight = when (clockStyle) {
                0 -> FontWeight.Light
                1 -> FontWeight.SemiBold
                2 -> FontWeight.Normal
                else -> FontWeight.Light
            },
            fontFamily = clockStyles[clockStyle].second,
            letterSpacing = if (clockStyle == 3) 1.sp else 0.sp,
            maxLines = 1
        )
        Text(date, color = Muted, fontSize = 14.sp)
        TextButton(
            onClick = { clockCustomisationOpen = true },
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp)
        ) {
            Text("CUSTOMISE CLOCK", color = NeonBlue, fontSize = 10.sp, letterSpacing = 1.2.sp)
        }

        Spacer(Modifier.height(25.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(25.dp),
            modifier = Modifier.fillMaxWidth().clickable(role = Role.Button) { securityOpen = true }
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

        Spacer(Modifier.height(10.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth().clickable(role = Role.Button) {
                deviceInfoOpen = true
            }
        ) {
            Row(
                Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = NeonBlue)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("DEVICE INFORMATION", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("View this device's basic system details.", color = Muted, fontSize = 12.sp)
                }
                Icon(Icons.Default.ChevronRight, contentDescription = "Open device information", tint = Muted)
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

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !showFavorites,
                onClick = { showFavorites = false },
                label = { Text("ALL APPS") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF17344B),
                    selectedLabelColor = NeonBlue,
                    labelColor = Muted
                )
            )
            FilterChip(
                selected = showFavorites,
                onClick = { showFavorites = true },
                label = { Text("FAVOURITES") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF17344B),
                    selectedLabelColor = NeonBlue,
                    labelColor = Muted
                )
            )
        }
        Spacer(Modifier.height(8.dp))
        val filtered = remember(apps, search, pm, showFavorites, favoritePackages) {
            apps.filter {
                (!showFavorites || it.activityInfo.packageName in favoritePackages) &&
                    it.loadLabel(pm).toString().contains(search, true)
            }
        }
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
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (search.isBlank()) "No launchable apps found." else "No apps match your search.",
                        color = Muted,
                        fontSize = 13.sp
                    )
                    if (search.isNotBlank()) {
                        TextButton(onClick = {
                            search = ""
                            keyboardController?.hide()
                        }) {
                            Text("CLEAR SEARCH", color = NeonBlue, fontSize = 11.sp)
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 72.dp),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                items(filtered, key = { it.activityInfo.packageName }) { app ->\n                    val packageName = app.activityInfo.packageName\n                    AppTile(app, packageName in favoritePackages, { toggleFavorite(packageName) })\n                }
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
                                2 -> openAndroidSettings(context, Settings.ACTION_SETTINGS)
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

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        ) {
            LegacyIsland(resumeVersion) { destination ->
                val settingsAction = when (destination) {
                    "wifi" -> android.provider.Settings.ACTION_WIFI_SETTINGS
                    "sound" -> android.provider.Settings.ACTION_SOUND_SETTINGS
                    "display" -> android.provider.Settings.ACTION_DISPLAY_SETTINGS
                    "airplane" -> android.provider.Settings.ACTION_AIRPLANE_MODE_SETTINGS
                    "location" -> android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS
                    "media" -> android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
                    else -> android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS
                }
                openAndroidSettings(context, settingsAction)
            }
        }
    }

    if (clockCustomisationOpen) {
        AlertDialog(
            onDismissRequest = { clockCustomisationOpen = false },
            containerColor = SurfaceDark,
            title = {
                Text("CLOCK STYLE", color = Color.White, fontWeight = FontWeight.SemiBold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Choose a type style", color = Muted, fontSize = 12.sp)
                    clockStyles.forEachIndexed { index, style ->
                        Surface(
                            color = if (clockStyle == index) Color(0xFF17344B) else Background,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().clickable(role = Role.RadioButton) {
                                clockStyle = index
                                clockPreferences.edit().putInt("clock_style", index).apply()
                            }
                        ) {
                            Row(
                                Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "12:45",
                                    color = clockColors[clockColor],
                                    fontSize = 25.sp,
                                    fontFamily = style.second,
                                    fontWeight = when (index) {
                                        0, 3 -> FontWeight.Light
                                        1 -> FontWeight.SemiBold
                                        else -> FontWeight.Normal
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                Text(style.first, color = if (clockStyle == index) NeonBlue else Muted, fontSize = 11.sp)
                                if (clockStyle == index) {
                                    Spacer(Modifier.width(8.dp))
                                    Icon(Icons.Default.Check, contentDescription = "Selected", tint = NeonBlue)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text("Clock colour", color = Muted, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        clockColors.forEachIndexed { index, color ->
                            Surface(
                                color = color,
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable(role = Role.RadioButton) {
                                        clockColor = index
                                        clockPreferences.edit().putInt("clock_color", index).apply()
                                    },
                                border = if (clockColor == index) androidx.compose.foundation.BorderStroke(2.dp, Color.White) else null
                            ) {
                                if (clockColor == index) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Check, contentDescription = "Selected clock colour", tint = Background, modifier = Modifier.size(17.dp))
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text("Clock size · ${clockSize.toInt()} sp", color = Muted, fontSize = 12.sp)
                    Slider(
                        value = clockSize,
                        onValueChange = { newSize ->
                            clockSize = newSize
                            clockPreferences.edit().putInt("clock_size", newSize.toInt()).apply()
                        },
                        valueRange = 48f..72f,
                        steps = 5,
                        colors = SliderDefaults.colors(
                            thumbColor = NeonBlue,
                            activeTrackColor = NeonBlue,
                            inactiveTrackColor = Muted
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { clockCustomisationOpen = false }) {
                    Text("DONE", color = NeonBlue)
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppTile(app: ResolveInfo, isFavorite: Boolean, onToggleFavorite: () -> Unit) {
    val context = LocalContext.current
    val pm = context.packageManager
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                role = Role.Button,
                onClick = {
                    val launchIntent = pm.getLaunchIntentForPackage(app.activityInfo.packageName)
                    if (launchIntent == null) {
                        Toast.makeText(
                            context,
                            "This app has no launcher activity.",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        try {
                            context.startActivity(launchIntent)
                        } catch (_: android.content.ActivityNotFoundException) {
                            Toast.makeText(
                                context,
                                "Android could not open this app.",
                                Toast.LENGTH_SHORT
                            ).show()
                        } catch (_: SecurityException) {
                            Toast.makeText(
                                context,
                                "Android blocked this app from opening.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },
                onLongClick = {
                    val details = Intent(
                        android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                    ).apply {
                        data = Uri.parse("package:${app.activityInfo.packageName}")
                    }
                    try {
                        context.startActivity(details)
                    } catch (_: android.content.ActivityNotFoundException) {
                        Toast.makeText(
                            context,
                            "App details are unavailable.",
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (_: SecurityException) {
                        Toast.makeText(
                            context,
                            "Android blocked access to app details.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onLongClickLabel = "Open app details"
            )
            .padding(vertical = 8.dp)
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) {
            AndroidView(
                factory = {
                    ImageView(it).apply {
                        setImageDrawable(app.loadIcon(pm))
                        contentDescription = app.loadLabel(pm).toString()
                        scaleType = ImageView.ScaleType.FIT_CENTER
                    }
                },
                modifier = Modifier.size(48.dp).align(Alignment.Center)
            )
            Icon(
                if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                contentDescription = if (isFavorite) "Remove from favourites" else "Add to favourites",
                tint = if (isFavorite) NeonBlue else Muted,
                modifier = Modifier
                    .size(20.dp)
                    .clickable(role = Role.Button, onClickLabel = if (isFavorite) "Remove favourite" else "Add favourite") {
                        onToggleFavorite()
                    }
            )
        }
        Spacer(Modifier.height(7.dp))
        Text(app.loadLabel(pm).toString(), color = Color.White, fontSize = 11.sp, maxLines = 1)
    }
}
