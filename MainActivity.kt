package com.personal.focusguard

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.focusguard.data.PrefsManager
import com.personal.focusguard.service.FocusDeviceAdminReceiver
import com.personal.focusguard.utils.UsageStatsHelper
import kotlinx.coroutines.delay

val BgDark = Color(0xFF0D0F0E)
val CardDark = Color(0xFF171B19)
val AccentGreen = Color(0xFF22C55E)
val TextPrimary = Color(0xFFF3F4F6)
val TextSecondary = Color(0xFF9CA3AF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = PrefsManager(this)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = BgDark,
                    surface = CardDark,
                    primary = AccentGreen,
                    onPrimary = Color.Black,
                    onBackground = TextPrimary,
                    onSurface = TextPrimary
                )
            ) {
                FocusGuardApp(prefs)
            }
        }
    }
}

@Composable
fun FocusGuardApp(prefs: PrefsManager) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = BgDark,
        bottomBar = {
            NavigationBar(containerColor = CardDark) {
                val items = listOf(
                    Triple("Focus", Icons.Default.Home, 0),
                    Triple("Schedules", Icons.Default.DateRange, 1),
                    Triple("Blocks", Icons.Default.Lock, 2),
                    Triple("Profile", Icons.Default.Person, 3)
                )
                items.forEach { (label, icon, index) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AccentGreen,
                            selectedTextColor = AccentGreen,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = AccentGreen.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BgDark)
        ) {
            when (selectedTab) {
                0 -> HomeDashboardScreen(prefs)
                1 -> SchedulesScreen(prefs)
                2 -> BlocksScreen(prefs)
                3 -> ProfileScreen(prefs)
            }
        }
    }
}

@Composable
fun HomeDashboardScreen(prefs: PrefsManager) {
    val context = LocalContext.current
    var todayFocus by remember { mutableIntStateOf(prefs.todayFocusedMinutes) }
    val goalMinutes = prefs.dailyGoalMinutes
    val screenTimeMinutes = remember { UsageStatsHelper.getTodayTotalScreenTimeMinutes(context) }

    // Focus Timer State (default 25 min Pomodoro)
    var isTimerRunning by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(25 * 60) }

    LaunchedEffect(isTimerRunning) {
        while (isTimerRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
            if (secondsLeft % 60 == 0) {
                todayFocus++
                prefs.todayFocusedMinutes = todayFocus
                prefs.totalFocusedMinutes = prefs.totalFocusedMinutes + 1
            }
        }
        if (secondsLeft == 0) isTimerRunning = false
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("FocusGuard", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Surface(
                    color = AccentGreen.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "🔥 ${prefs.currentStreak} Day Streak",
                        color = AccentGreen,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Circular Focus Goal Ring
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val progress = (todayFocus.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
                        Canvas(modifier = Modifier.size(180.dp)) {
                            drawArc(
                                color = Color(0xFF272D2A),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = AccentGreen,
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Focus Goal", color = TextSecondary, fontSize = 13.sp)
                            Text(
                                "${UsageStatsHelper.formatMinutes(todayFocus)} / ${UsageStatsHelper.formatMinutes(goalMinutes)}",
                                color = TextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isTimerRunning) {
                        val m = secondsLeft / 60
                        val s = secondsLeft % 60
                        Text(
                            text = String.format("%02d:%02d", m, s),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentGreen
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Button(
                        onClick = { isTimerRunning = !isTimerRunning },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(
                            if (isTimerRunning) "Pause Focus Timer" else "Start Focus Timer (25m)",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }

        // Screen Time Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Today's Screen Time", color = TextSecondary, fontSize = 13.sp)
                        Text(
                            UsageStatsHelper.formatMinutes(screenTimeMinutes),
                            color = TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = AccentGreen)
                }
            }
        }

        // Upcoming Schedule Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Upcoming Schedule", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Morning Study", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("06:00 AM - 09:00 AM • Distractions Blocked", color = AccentGreen, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun SchedulesScreen(prefs: PrefsManager) {
    var schedules by remember { mutableStateOf(prefs.getDefaultSchedules()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Focus Schedules", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("Auto-block distractions during study slots", color = TextSecondary, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(schedules) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(item.title, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text(item.timeRange, color = TextSecondary, fontSize = 13.sp)
                    }
                    Switch(
                        checked = item.enabled,
                        onCheckedChange = { checked ->
                            prefs.setScheduleEnabled(item.id, checked)
                            schedules = prefs.getDefaultSchedules()
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = AccentGreen)
                    )
                }
            }
        }
    }
}

@Composable
fun BlocksScreen(prefs: PrefsManager) {
    val context = LocalContext.current
    var ytShorts by remember { mutableStateOf(prefs.blockYtShorts) }
    var igReels by remember { mutableStateOf(prefs.blockIgReels) }
    var fbReels by remember { mutableStateOf(prefs.blockFbReels) }
    var snapSpotlight by remember { mutableStateOf(prefs.blockSnapSpotlight) }
    var strictMode by remember { mutableStateOf(prefs.strictModeEnabled) }
    var igLimit by remember { mutableIntStateOf(prefs.igLimitMinutes) }
    var ytLimit by remember { mutableIntStateOf(prefs.ytLimitMinutes) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Blocks & Strict Mode", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }

        // Permissions Setup Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A2820)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Required Permissions (One-Time Setup)", color = AccentGreen, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Accessibility", fontSize = 12.sp, color = TextPrimary) }

                        OutlinedButton(
                            onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Usage Access", fontSize = 12.sp, color = TextPrimary) }
                    }
                    OutlinedButton(
                        onClick = {
                            val compName = ComponentName(context, FocusDeviceAdminReceiver::class.java)
                            val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, compName)
                                putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Prevents uninstalling FocusGuard in Strict Mode.")
                            }
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Enable Uninstall Protection (Device Admin)", fontSize = 12.sp, color = TextPrimary) }
                }
            }
        }

        // Block Shorts & Reels
        item {
            Text("Block Short-Form Videos", color = TextSecondary, fontWeight = FontWeight.SemiBold)
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ToggleRow("YouTube Shorts", ytShorts) { ytShorts = it; prefs.blockYtShorts = it }
                    ToggleRow("Instagram Reels", igReels) { igReels = it; prefs.blockIgReels = it }
                    ToggleRow("Facebook Reels", fbReels) { fbReels = it; prefs.blockFbReels = it }
                    ToggleRow("Snapchat Spotlight", snapSpotlight) { snapSpotlight = it; prefs.blockSnapSpotlight = it }
                }
            }
        }

        // Daily App Limits
        item {
            Text("Daily App Limits", color = TextSecondary, fontWeight = FontWeight.SemiBold)
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LimitRow("Instagram", igLimit) { igLimit = it; prefs.igLimitMinutes = it }
                    LimitRow("YouTube", ytLimit) { ytLimit = it; prefs.ytLimitMinutes = it }
                }
            }
        }

        // Strict Mode
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ToggleRow("Strict Mode (Block Uninstall & Settings)", strictMode) {
                        strictMode = it
                        prefs.strictModeEnabled = it
                    }
                }
            }
        }
    }
}

@Composable
fun ToggleRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = TextPrimary, fontSize = 15.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = AccentGreen)
        )
    }
}

@Composable
fun LimitRow(appName: String, limitMinutes: Int, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(appName, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(if (limitMinutes == 0) "No limit" else "${limitMinutes} min/day", color = AccentGreen, fontSize = 13.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = { onChange((limitMinutes - 15).coerceAtLeast(0)) }) { Text("-15m") }
            FilledTonalButton(onClick = { onChange(limitMinutes + 15) }) { Text("+15m") }
        }
    }
}

@Composable
fun ProfileScreen(prefs: PrefsManager) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Profile & Achievements", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

        Card(
            colors = CardDefaults.cardColors(containerColor = CardDark),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(UsageStatsHelper.formatMinutes(prefs.totalFocusedMinutes), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AccentGreen)
                    Text("Total Focused", fontSize = 12.sp, color = TextSecondary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${prefs.currentStreak} Days", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AccentGreen)
                    Text("Current Streak", fontSize = 12.sp, color = TextSecondary)
                }
            }
        }

        Text("Milestones", color = TextSecondary, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BadgeCard("1H FOCUS", prefs.totalFocusedMinutes >= 60, Modifier.weight(1f))
            BadgeCard("SHORTS FREE", prefs.blockYtShorts || prefs.blockIgReels, Modifier.weight(1f))
        }
    }
}

@Composable
fun BadgeCard(title: String, unlocked: Boolean, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if (unlocked) Color(0xFF1A2820) else CardDark),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (unlocked) AccentGreen else Color(0xFF272D2A)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Star, contentDescription = null, tint = if (unlocked) Color.Black else TextSecondary)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, color = if (unlocked) AccentGreen else TextSecondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
