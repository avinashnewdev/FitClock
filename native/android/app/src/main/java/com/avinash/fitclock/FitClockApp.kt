package com.avinash.fitclock

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlin.math.cos
import kotlin.math.sin
import com.avinash.fitclock.ui.FitClockTheme

private val Orange = Color(0xFFF2601F)
private val LightTrack = Color(0xFFDCDBD6)
private val DarkTrack = Color(0xFF34342F)

private val navItems = listOf(
    NavItem("Clock", "clock"),
    NavItem("Calendar", "calendar"),
    NavItem("Fitness", "fitness"),
    NavItem("Habits", "habits"),
    NavItem("Widgets", "widgets"),
    NavItem("Settings", "settings")
)

private data class NavItem(val label: String, val icon: String)

@Composable
fun FitClockApp() {
    val widgetContext = LocalContext.current
    var dark by rememberSaveable { mutableStateOf(false) }
    var setupComplete by rememberSaveable { mutableStateOf(false) }
    var page by rememberSaveable { mutableStateOf("Clock") }
    var sheet by rememberSaveable { mutableStateOf("") }
    var toastVisible by rememberSaveable { mutableStateOf(false) }

    FitClockTheme(darkTheme = dark) {
        val colors = MaterialTheme.colorScheme
        Box(Modifier.fillMaxSize().background(colors.background)) {
            if (!setupComplete) {
                OnboardingScreen(
                    onComplete = { setupComplete = true; page = "Clock" },
                    onTheme = { dark = it }
                )
            } else {
                Column(Modifier.fillMaxSize()) {
                    AppHeader(
                        page = page,
                        dark = dark,
                        onBack = {
                            page = when (page) {
                                "Alarm", "Timer", "Stopwatch" -> "Clock"
                                "Steps" -> "Fitness"
                                else -> sectionFor(page)
                            }
                        },
                        onTheme = { dark = !dark }
                    )
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        when (page) {
                            "Clock" -> ClockScreen(onOpen = { page = it })
                            "Alarm" -> AlarmScreen(onAdd = { sheet = "alarm" }, onHistory = { toastVisible = true })
                            "Timer" -> TimerScreen(onTune = { sheet = "timer" })
                            "Stopwatch" -> StopwatchScreen(onSaved = { toastVisible = true })
                            "Steps" -> StepsScreen(onGoal = { sheet = "goal" })
                            "Calendar" -> CalendarScreen(onAdd = { sheet = "event" })
                            "Fitness" -> FitnessScreen(onSteps = { page = "Steps" })
                            "Habits" -> HabitsScreen(onAdd = { sheet = "habit" })
                            "Widgets" -> WidgetsScreen(
                                onEdit = { sheet = "widget" },
                                onPinWidget = { requestFitClockHomeWidget(widgetContext, selected) }
                            )
                            "Settings" -> SettingsScreen(
                                dark = dark,
                                onTheme = { dark = it },
                                onColor = { sheet = "color" },
                                onSetup = { setupComplete = false },
                                onToast = { toastVisible = true },
                                onTool = { sheet = "tool" },
                                onConfirm = { sheet = "confirm" }
                            )
                            else -> ClockScreen(onOpen = { page = it })
                        }
                    }
                    BottomNavigationBar(
                        current = sectionFor(page),
                        onSelect = { page = it }
                    )
                }
            }

            if (toastVisible) {
                Surface(
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 68.dp, start = 20.dp, end = 20.dp),
                    color = colors.onSurface,
                    contentColor = colors.surface,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 10.dp
                ) {
                    Row(
                        Modifier.fillMaxWidth().clickable { toastVisible = false }.padding(horizontal = 18.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("Preview saved", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (sheet.isNotBlank()) {
                PreviewSheet(
                    kind = sheet,
                    onDismiss = { sheet = "" },
                    onDone = { sheet = ""; toastVisible = true }
                )
            }
        }
    }
}

private fun requestFitClockHomeWidget(context: Context, previewStyle: String) {
    val manager = AppWidgetManager.getInstance(context)
    val provider = ComponentName(context, FitClockHomeWidgetProvider::class.java)
    if (!manager.isRequestPinAppWidgetSupported) {
        Toast.makeText(
            context,
            "Open your launcher's widget picker and choose FitClock.",
            Toast.LENGTH_LONG
        ).show()
        return
    }
    val requestedStyle = when (previewStyle) {
        "Digital" -> FitClockHomeWidgetProvider.STYLE_DIGITAL
        "Minimal" -> FitClockHomeWidgetProvider.STYLE_MINIMAL
        "Analog" -> FitClockHomeWidgetProvider.STYLE_ANALOG
        "Flip" -> FitClockHomeWidgetProvider.STYLE_FLIP
        "Roman" -> FitClockHomeWidgetProvider.STYLE_ROMAN
        "Steps" -> FitClockHomeWidgetProvider.STYLE_STEPS
        "Next alarm" -> FitClockHomeWidgetProvider.STYLE_NEXT_ALARM
        "Battery" -> FitClockHomeWidgetProvider.STYLE_BATTERY
        else -> null
    }
    if (requestedStyle == null) {
        Toast.makeText(
            context,
            "The timer launcher widget is not ready yet. Choose another widget style.",
            Toast.LENGTH_LONG
        ).show()
        return
    }
    val configIntent = Intent(context, FitClockWidgetConfigActivity::class.java).apply {
        putExtra(FitClockHomeWidgetProvider.EXTRA_REQUESTED_STYLE, requestedStyle)
    }
    val configCallback = PendingIntent.getActivity(
        context,
        requestedStyle.hashCode(),
        configIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
    )
    val accepted = manager.requestPinAppWidget(provider, null, configCallback)
    val message = if (accepted) {
        "Confirm the widget placement. FitClock will open its style settings next."
    } else {
        "Your launcher did not accept the widget request. Use its widget picker."
    }
    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
}

private fun sectionFor(page: String): String = when (page) {
    "Alarm", "Timer", "Stopwatch" -> "Clock"
    "Steps" -> "Fitness"
    else -> page
}

@Composable
private fun AppHeader(page: String, dark: Boolean, onBack: () -> Unit, onTheme: () -> Unit) {
    val inner = page in listOf("Alarm", "Timer", "Stopwatch", "Steps")
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 18.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (inner) {
            RoundIconButton("back", onBack)
            Spacer(Modifier.width(12.dp))
        } else {
            FitClockMark(38.dp, dark)
            Spacer(Modifier.width(10.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                if (inner) page else "FitClock",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                letterSpacing = (-0.5).sp
            )
            if (!inner) {
                Text(page.uppercase(), fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary, letterSpacing = 1.7.sp, fontWeight = FontWeight.SemiBold)
            } else {
                Text("CLOCK · FITNESS · HABITS", fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary, letterSpacing = 1.2.sp)
            }
        }
        RoundIconButton(if (dark) "sun" else "moon", onTheme)
    }
}

@Composable
private fun BottomNavigationBar(current: String, onSelect: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 8.dp),
        shape = RoundedCornerShape(30.dp),
        color = colors.surface.copy(alpha = 0.96f),
        shadowElevation = 10.dp
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEach { item ->
                val selected = current == item.label
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(22.dp))
                        .background(if (selected) colors.background else Color.Transparent)
                        .clickable { onSelect(item.label) }
                        .testTag("nav-${item.label.lowercase()}")
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    LineIcon(item.icon, tint = if (selected) Orange else colors.secondary, size = 19.dp)
                    Text(item.label, fontSize = 9.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) colors.onSurface else colors.secondary, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun LineIcon(name: String, tint: Color = MaterialTheme.colorScheme.onSurface, size: Dp = 22.dp) {
    val image = when (name) {
        "clock" -> Icons.Outlined.AccessTime
        "alarm" -> Icons.Outlined.Alarm
        "timer" -> Icons.Outlined.Timer
        "stopwatch" -> Icons.Outlined.AvTimer
        "calendar" -> Icons.Outlined.CalendarMonth
        "fitness" -> Icons.Outlined.FitnessCenter
        "habits" -> Icons.Outlined.TaskAlt
        "widgets" -> Icons.Outlined.Widgets
        "settings" -> Icons.Outlined.Settings
        "steps" -> Icons.Outlined.DirectionsWalk
        "heart" -> Icons.Outlined.FavoriteBorder
        "plus" -> Icons.Outlined.Add
        "chevron" -> Icons.Outlined.ChevronRight
        "back" -> Icons.Outlined.ArrowBack
        "play" -> Icons.Outlined.PlayArrow
        "pause" -> Icons.Outlined.Pause
        "stop" -> Icons.Outlined.Stop
        "refresh" -> Icons.Outlined.Refresh
        "check" -> Icons.Outlined.Check
        "edit" -> Icons.Outlined.Edit
        "trash" -> Icons.Outlined.DeleteOutline
        "bell" -> Icons.Outlined.NotificationsNone
        "search" -> Icons.Outlined.Search
        "palette" -> Icons.Outlined.Palette
        "moon" -> Icons.Outlined.DarkMode
        "sun" -> Icons.Outlined.LightMode
        "breath" -> Icons.Outlined.Air
        "weather" -> Icons.Outlined.Cloud
        "voice" -> Icons.Outlined.MicNone
        "battery" -> Icons.Outlined.BatteryStd
        "tune" -> Icons.Outlined.Tune
        "more" -> Icons.Outlined.MoreHoriz
        "bed" -> Icons.Outlined.Bedtime
        "volume" -> Icons.Outlined.VolumeUp
        "vibration" -> Icons.Outlined.Vibration
        "focus" -> Icons.Outlined.CenterFocusStrong
        "event" -> Icons.Outlined.Event
        "archive" -> Icons.Outlined.Archive
        "drop" -> Icons.Outlined.WaterDrop
        "run" -> Icons.Outlined.DirectionsRun
        "insights" -> Icons.Outlined.Insights
        "close" -> Icons.Outlined.Close
        else -> Icons.Outlined.Circle
    }
    Icon(image, contentDescription = null, tint = tint, modifier = Modifier.size(size))
}

@Composable
private fun RoundIconButton(icon: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.size(42.dp).clickable(onClick = onClick),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            LineIcon(icon, tint = MaterialTheme.colorScheme.onSurface, size = 19.dp)
        }
    }
}

@Composable
private fun FitClockMark(size: Dp, dark: Boolean) {
    val base = if (dark) Color(0xFF1E1E1E) else Color(0xFFF3F3F3)
    val foreground = if (dark) Color(0xFFF3F3F3) else Color(0xFF1C1C1C)
    Box(
        Modifier.size(size).clip(RoundedCornerShape(size * 0.22f)).background(base)
            .border(1.dp, foreground.copy(alpha = 0.75f), RoundedCornerShape(size * 0.22f))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val hill = Path().apply {
                moveTo(0f, h * 0.64f)
                cubicTo(w * 0.16f, h * 0.57f, w * 0.27f, h * 0.59f, w * 0.38f, h * 0.66f)
                lineTo(w * 0.56f, h)
                lineTo(0f, h)
                close()
            }
            drawPath(hill, if (dark) Color(0xFF2C2C2C) else Color(0xFFDEDEDE))
            drawCircle(Orange, radius = w * 0.40f, center = Offset(w * 0.76f, h * 0.76f))
            drawLine(foreground, Offset(w * 0.75f, h * 0.74f), Offset(w * 0.27f, h * 0.31f), w * 0.018f, cap = StrokeCap.Round)
            drawLine(foreground, Offset(w * 0.75f, h * 0.72f), Offset(w * 0.75f, h * 0.20f), w * 0.014f, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(w * 0.03f, w * 0.025f)))
            drawCircle(foreground, w * 0.035f, Offset(w * 0.75f, h * 0.74f))
        }
        Text("10", Modifier.align(Alignment.TopStart).padding(start = size * 0.09f, top = size * 0.08f), fontSize = (size.value * 0.22f).sp, fontWeight = FontWeight.ExtraBold, color = foreground, lineHeight = (size.value * 0.24f).sp)
    }
}

@Composable
private fun OnboardingScreen(onComplete: () -> Unit, onTheme: (Boolean) -> Unit) {
    var steps by rememberSaveable { mutableStateOf(true) }
    var notifications by rememberSaveable { mutableStateOf(true) }
    var widgetStyle by rememberSaveable { mutableStateOf("Frosted") }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        FitClockMark(104.dp, false)
        Spacer(Modifier.height(22.dp))
        Text(buildAnnotatedString {
            pushStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground))
            append("Fit")
            pop()
            pushStyle(SpanStyle(fontWeight = FontWeight.Light, color = Orange))
            append("Clock")
            pop()
        }, fontSize = 36.sp)
        Text("CLOCK · FITNESS · HABITS", fontSize = 11.sp, letterSpacing = 2.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(30.dp))
        FitCard {
            Text("Welcome to your day", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("A calmer way to manage time, movement and daily habits.", color = MaterialTheme.colorScheme.secondary, fontSize = 13.sp)
            Spacer(Modifier.height(20.dp))
            ToggleRow("Step tracking", "Daily movement overview", steps) { steps = it }
            ToggleRow("Notifications", "Reminders and gentle prompts", notifications) { notifications = it }
            Spacer(Modifier.height(12.dp))
            Text("Default widget style", color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip("Frosted", widgetStyle == "Frosted") { widgetStyle = "Frosted" }
                ChoiceChip("Graphite", widgetStyle == "Graphite") { widgetStyle = "Graphite" }
            }
        }
        Spacer(Modifier.height(18.dp))
        PrimaryButton("Continue", Modifier.fillMaxWidth(), onComplete, accent = true)
        Spacer(Modifier.height(10.dp))
        Text("You can change these choices later in Settings.", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ClockScreen(onOpen: (String) -> Unit) {
    var mode by rememberSaveable { mutableStateOf("Digital") }
    var face by rememberSaveable { mutableIntStateOf(1) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 4.dp)) {
        FitCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("LOCAL TIME", fontSize = 10.sp, letterSpacing = 1.4.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                Text("FRIDAY · 01 JAN 2027", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
            }
            Spacer(Modifier.height(14.dp))
            if (mode == "Digital") {
                Text("09:41", fontSize = 64.sp, fontWeight = FontWeight.Light, letterSpacing = (-2.8).sp, lineHeight = 68.sp)
                Text("Good evening", color = MaterialTheme.colorScheme.secondary, fontSize = 13.sp)
            } else {
                ClockFace(face, Modifier.fillMaxWidth().height(220.dp))
            }
            Spacer(Modifier.height(16.dp))
            SegmentedControl(listOf("Digital", "Analog"), mode) { mode = it }
            if (mode == "Analog") {
                Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    (1..3).forEach { n ->
                        ChoiceChip("Face §{n}", face == n) { face = n }
                    }
                }
            }
        }
        SectionHeading("Favorites", "Your most-used tools")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FavoriteTile("Alarm", "06:30 AM · Daily", "alarm", Modifier.weight(1f)) { onOpen("Alarm") }
            FavoriteTile("Timer", "00:15:00 · Ready", "timer", Modifier.weight(1f)) { onOpen("Timer") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FavoriteTile("Stopwatch", "Last · 12:48", "stopwatch", Modifier.weight(1f)) { onOpen("Stopwatch") }
            FavoriteTile("Habits", "4 of 6 done", "habits", Modifier.weight(1f)) { onOpen("Habits") }
        }
        SectionHeading("Next alarm", "A little preparation goes a long way")
        FitCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("06:30", fontSize = 36.sp, fontWeight = FontWeight.Light, letterSpacing = (-1).sp)
                    Text("Morning routine · Tomorrow", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                }
                AccentCircleIcon("alarm")
            }
        }
    }
}

@Composable
private fun ClockFace(face: Int, modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val ink = MaterialTheme.colorScheme.onSurface
    Canvas(modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.39f
        drawCircle(track, radius, c, style = Stroke(width = 2.dp.toPx()))
        drawCircle(if (face == 2) Orange.copy(alpha = 0.20f) else ink.copy(alpha = 0.06f), radius * 0.94f, c, style = Stroke(width = if (face == 2) 8.dp.toPx() else 1.dp.toPx()))
        for (i in 0 until 60) {
            val a = Math.toRadians(i * 6.0 - 90.0)
            val outer = radius
            val inner = radius - if (i % 5 == 0) 14.dp.toPx() else 6.dp.toPx()
            drawLine(ink.copy(alpha = if (i % 5 == 0) 0.72f else 0.24f), Offset(c.x + cos(a).toFloat() * inner, c.y + sin(a).toFloat() * inner), Offset(c.x + cos(a).toFloat() * outer, c.y + sin(a).toFloat() * outer), if (i % 5 == 0) 2.dp.toPx() else 1.dp.toPx())
        }
        drawLine(ink, c, Offset(c.x - radius * 0.38f, c.y - radius * 0.22f), if (face == 3) 7.dp.toPx() else 5.dp.toPx(), cap = StrokeCap.Round)
        drawLine(ink, c, Offset(c.x + radius * 0.08f, c.y - radius * 0.62f), 3.dp.toPx(), cap = StrokeCap.Round)
        drawLine(Orange, c, Offset(c.x + radius * 0.54f, c.y + radius * 0.08f), 1.5.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(Orange, 5.dp.toPx(), c)
    }
}

@Composable
private fun FavoriteTile(title: String, subtitle: String, icon: String, modifier: Modifier, onClick: () -> Unit) {
    FitCard(modifier = modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            AccentCircleIcon(icon, 38.dp)
            LineIcon("chevron", tint = MaterialTheme.colorScheme.secondary, size = 16.dp)
        }
        Spacer(Modifier.height(14.dp))
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AlarmScreen(onAdd: () -> Unit, onHistory: () -> Unit) {
    var alarmOne by rememberSaveable { mutableStateOf(true) }
    var alarmTwo by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            SectionHeading("Your alarms", "Two reminders are saved")
            RoundIconButton("plus", onAdd)
        }
        AlarmCard("06:30", "Morning routine", "Mon  Tue  Wed  Thu  Fri", alarmOne) { alarmOne = it }
        AlarmCard("08:00", "Weekend walk", "Sat  Sun", alarmTwo) { alarmTwo = it }
        SectionHeading("Alarm history", "Recent activity")
        FitCard {
            HistoryRow("Yesterday", "06:30 · Morning routine", "Dismissed")
            HistoryRow("Wednesday", "06:30 · Morning routine", "Dismissed")
            HistoryRow("Monday", "08:00 · Weekend walk", "Snoozed once")
            TextButtonLabel("Clear history", onHistory)
        }
    }
}

@Composable
private fun AlarmCard(time: String, label: String, repeat: String, enabled: Boolean, onToggle: (Boolean) -> Unit) {
    FitCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(time, fontSize = 38.sp, fontWeight = FontWeight.Light, letterSpacing = (-1.5).sp)
                Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(repeat, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
                Spacer(Modifier.height(9.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEachIndexed { i, d ->
                        Box(Modifier.size(23.dp).clip(CircleShape).background(if ((i < 5 && label.startsWith("Morning")) || (i > 4 && label.startsWith("Weekend"))) Orange else MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                            Text(d, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if ((i < 5 && label.startsWith("Morning")) || (i > 4 && label.startsWith("Weekend"))) Color.White else MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
            Switch(checked = enabled, onCheckedChange = onToggle, colors = SwitchDefaults.colors(checkedTrackColor = Orange, checkedThumbColor = Color.White))
        }
    }
}

@Composable
private fun HistoryRow(day: String, title: String, status: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(day, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
        }
        Text(status, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
    }
}

@Composable
private fun TimerScreen(onTune: () -> Unit) {
    var hours by rememberSaveable { mutableIntStateOf(0) }
    var minutes by rememberSaveable { mutableIntStateOf(15) }
    var seconds by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        FitCard {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TimerDial(Modifier.size(230.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("%02d:%02d:%02d".format(hours, minutes, seconds), fontSize = 27.sp, fontWeight = FontWeight.Light)
                    Text("READY", fontSize = 10.sp, letterSpacing = 1.5.sp, color = MaterialTheme.colorScheme.secondary)
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                StepperControl("Hours", hours, 23, Modifier.weight(1f)) { hours = it }
                StepperControl("Minutes", minutes, 59, Modifier.weight(1f)) { minutes = it }
                StepperControl("Seconds", seconds, 59, Modifier.weight(1f)) { seconds = it }
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton("Start timer", Modifier.fillMaxWidth(), {}, accent = true)
        }
        SectionHeading("Quick presets", "One tap timer ideas")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip("5 min", false) { minutes = 5; seconds = 0 }
            ChoiceChip("15 min", true) { minutes = 15; seconds = 0 }
            ChoiceChip("25 min", false) { minutes = 25; seconds = 0 }
            ChoiceChip("45 min", false) { minutes = 45; seconds = 0 }
        }
        SectionHeading("Saved timers", "Your frequently used timers")
        FitCard {
            SavedTimerRow("Deep focus", "00:25:00")
            SavedTimerRow("Tea break", "00:05:00")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { TextButtonLabel("Tune sound", onTune) }
        }
    }
}

@Composable
private fun TimerDial(modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val ink = MaterialTheme.colorScheme.onSurface
    Canvas(modifier) {
        val radius = size.minDimension * 0.43f
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(track, radius, c, style = Stroke(width = 10.dp.toPx()))
        drawArc(Orange, -90f, 108f, false, topLeft = Offset(c.x - radius, c.y - radius), size = Size(radius * 2, radius * 2), style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round))
        for (i in 0 until 60) {
            val a = Math.toRadians(i * 6.0 - 90.0)
            val r1 = radius - if (i % 5 == 0) 14.dp.toPx() else 6.dp.toPx()
            drawLine(ink.copy(alpha = 0.32f), Offset(c.x + cos(a).toFloat() * r1, c.y + sin(a).toFloat() * r1), Offset(c.x + cos(a).toFloat() * (radius - 1.dp.toPx()), c.y + sin(a).toFloat() * (radius - 1.dp.toPx())), if (i % 5 == 0) 2.dp.toPx() else 1.dp.toPx())
        }
    }
}

@Composable
private fun StepperControl(label: String, value: Int, max: Int, modifier: Modifier, onChange: (Int) -> Unit) {
    FitCard(modifier = modifier) {
        Text(label, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onClick = { onChange((value - 1).coerceAtLeast(0)) }, modifier = Modifier.size(25.dp)) { LineIcon("back", size = 14.dp) }
            Text("%02d".format(value), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            IconButton(onClick = { onChange((value + 1).coerceAtMost(max)) }, modifier = Modifier.size(25.dp)) { LineIcon("chevron", size = 14.dp) }
        }
    }
}

@Composable
private fun SavedTimerRow(title: String, time: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(time, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
        }
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) { Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) { LineIcon("play", tint = Orange) } }
    }
}

@Composable
private fun StopwatchScreen(onSaved: () -> Unit) {
    var started by rememberSaveable { mutableStateOf(false) }
    var lapCount by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        FitCard {
            Text("STOPWATCH", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(28.dp))
            Text(if (started) "00:12.48" else "00:00.00", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontSize = 54.sp, fontWeight = FontWeight.Light, letterSpacing = (-2).sp)
            Spacer(Modifier.height(26.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                PrimaryButton("Lap", Modifier.weight(1f), { if (started) lapCount += 1 }, accent = false)
                PrimaryButton(if (started) "Stop" else "Start", Modifier.weight(1f), { started = !started }, accent = true)
            }
            Spacer(Modifier.height(9.dp))
            PrimaryButton("Reset", Modifier.fillMaxWidth(), { started = false; lapCount = 0; onSaved() }, accent = false, ghost = true)
            Text("UI preview · sample timing", modifier = Modifier.fillMaxWidth().padding(top = 12.dp), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp)
        }
        SectionHeading("Lap history", "Best and worst are highlighted")
        FitCard {
            LapRow("Lap 03", "00:12.48", "BEST", true)
            LapRow("Lap 02", "00:13.16", "", false)
            LapRow("Lap 01", "00:14.02", "WORST", false)
            if (lapCount > 0) Text("Preview laps added: §{lapCount}", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
        }
        SectionHeading("Saved results", "Your recent sessions")
        FitCard { HistoryRow("Today", "Morning run · 00:48:32", "Saved") }
    }
}

@Composable
private fun LapRow(label: String, time: String, tag: String, best: Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        if (tag.isNotEmpty()) Text(tag, color = Orange, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 10.dp))
        Text(time, fontSize = 14.sp, fontWeight = if (best) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
private fun StepsScreen(onGoal: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        FitCard {
            Text("TODAY'S ACTIVITY", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProgressRing(Modifier.size(150.dp), 0.684f, "6,842", "steps")
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("68%", fontSize = 34.sp, fontWeight = FontWeight.Light)
                    Text("of daily goal", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(8.dp))
                    Text("3,158 steps to go", fontSize = 11.sp, color = Orange, fontWeight = FontWeight.SemiBold)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MiniStat("Distance", "4.8 km", "steps")
                MiniStat("Calories", "286 kcal", "fitness")
                MiniStat("Active", "54 min", "clock")
            }
            TextButtonLabel("Edit daily goal", onGoal)
        }
        SectionHeading("Movement", "Walking and running today")
        FitCard {
            HistoryRow("Walking", "38 minutes · 2.9 km", "2 sessions")
            HistoryRow("Running", "16 minutes · 1.9 km", "1 session")
            PrimaryButton("Start walking session", Modifier.fillMaxWidth(), {}, accent = true)
        }
        SectionHeading("Weekly steps", "Your movement at a glance")
        FitCard {
            MiniBars(listOf(0.55f, 0.74f, 0.62f, 0.88f, 0.52f, 0.94f, 0.68f), listOf("M", "T", "W", "T", "F", "S", "S"))
            Text("Monthly trend", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            MiniBars(listOf(0.5f, 0.64f, 0.72f, 0.56f, 0.81f, 0.69f, 0.9f, 0.74f, 0.68f, 0.86f, 0.76f, 0.92f), (1..12).map { it.toString() })
        }
    }
}

@Composable
private fun FitnessScreen(onSteps: () -> Unit) {
    var workout by rememberSaveable { mutableStateOf("Walking") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        FitCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("BODY PROFILE", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary, letterSpacing = 1.3.sp, fontWeight = FontWeight.Bold)
                    Text("Your baseline", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                AccentCircleIcon("fitness")
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MiniStat("Age", "22", "clock")
                MiniStat("Weight", "68 kg", "fitness")
                MiniStat("Height", "172 cm", "steps")
                MiniStat("BMI", "23.0", "heart")
            }
        }
        SectionHeading("Workout type", "Choose a sample activity")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip("Walking", workout == "Walking") { workout = "Walking" }
            ChoiceChip("Running", workout == "Running") { workout = "Running" }
            ChoiceChip("Cycling", workout == "Cycling") { workout = "Cycling" }
        }
        FitCard {
            Text("Today's workout", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(workout, color = Orange, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MiniStat("Duration", "38 min", "clock")
                MiniStat("Calories", "214 kcal", "fitness")
                MiniStat("Distance", "3.2 km", "steps")
            }
            PrimaryButton("View step details", Modifier.fillMaxWidth(), onSteps, accent = true)
        }
        SectionHeading("Workout history", "Recent sessions")
        FitCard {
            HistoryRow("Today · 7:40 AM", "Morning walk", "38 min")
            HistoryRow("Yesterday · 6:15 PM", "Evening run", "24 min")
            HistoryRow("Tuesday · 7:00 AM", "Easy cycling", "42 min")
        }
        SectionHeading("Weekly calories", "Estimated active energy")
        FitCard { MiniBars(listOf(0.45f, 0.7f, 0.56f, 0.82f, 0.62f, 0.9f, 0.74f), listOf("M", "T", "W", "T", "F", "S", "S")) }
    }
}

@Composable
private fun CalendarScreen(onAdd: () -> Unit) {
    var selectedDay by rememberSaveable { mutableIntStateOf(1) }
    var view by rememberSaveable { mutableStateOf("Month") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        FitCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("JANUARY 2027", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Keep your plans in view", color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
                }
                Row {
                    RoundIconButton("back") {}
                    Spacer(Modifier.width(6.dp))
                    RoundIconButton("chevron") {}
                }
            }
            Spacer(Modifier.height(12.dp))
            SegmentedControl(listOf("Day", "Week", "Month"), view) { view = it }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach { Text(it, Modifier.weight(1f), color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold) }
            }
            repeat(5) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    repeat(7) { col ->
                        val day = row * 7 + col - 3
                        Box(Modifier.weight(1f).height(42.dp).padding(2.dp).clip(CircleShape).background(if (day == selectedDay) Orange else Color.Transparent).clickable { if (day in 1..31) selectedDay = day }, contentAlignment = Alignment.Center) {
                            if (day in 1..31) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(day.toString(), fontSize = 12.sp, color = if (day == selectedDay) Color.White else MaterialTheme.colorScheme.onSurface)
                                    if (day in listOf(3, 8, 14, 21, 27)) Box(Modifier.size(3.dp).clip(CircleShape).background(if (day == selectedDay) Color.White else Orange))
                                }
                            }
                        }
                    }
                }
            }
            TextButtonLabel("Today", { selectedDay = 1 })
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            SectionHeading("Friday, §{selectedDay} Jan", "Your selected day")
            PrimaryButton("+ Event", Modifier.width(108.dp).height(40.dp), onAdd, accent = true)
        }
        FitCard {
            EventRow("08:30", "Morning walk", "Fitness", Orange)
            EventRow("11:00", "Project planning", "Work", MaterialTheme.colorScheme.onSurfaceVariant)
            EventRow("19:00", "Reading time", "Personal", Orange)
        }
        SectionHeading("Coming up", "Next on your calendar")
        FitCard {
            HistoryRow("Tomorrow · 6:30 AM", "Morning alarm", "Reminder")
            HistoryRow("Sunday · 9:00 AM", "Weekly review", "Personal")
        }
    }
}

@Composable
private fun EventRow(time: String, title: String, category: String, color: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(time, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp, modifier = Modifier.width(56.dp))
        Box(Modifier.width(3.dp).height(34.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(category, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun HabitsScreen(onAdd: () -> Unit) {
    var category by rememberSaveable { mutableStateOf("All") }
    var completed by rememberSaveable { mutableStateOf(listOf(true, true, false, true)) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        FitCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("TODAY'S PROGRESS", color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text("67%", fontSize = 42.sp, fontWeight = FontWeight.Light)
                    Text("4 of 6 habits completed", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                }
                ProgressRing(Modifier.size(112.dp), 0.67f, "67%", "today")
            }
            Spacer(Modifier.height(16.dp))
            Text("JANUARY 2027", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            LazyVerticalGrid(columns = GridCells.Fixed(10), modifier = Modifier.fillMaxWidth().height(112.dp), userScrollEnabled = false, horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                items((1..30).toList()) { day ->
                    val status = when {
                        day % 7 == 0 -> MaterialTheme.colorScheme.surfaceVariant
                        day % 5 == 0 -> MaterialTheme.colorScheme.error.copy(alpha = 0.22f)
                        day < 23 -> Orange.copy(alpha = 0.82f)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    Box(Modifier.aspectRatio(1f).clip(RoundedCornerShape(5.dp)).background(status), contentAlignment = Alignment.Center) {
                        if (day < 23 && day % 5 != 0) LineIcon("check", tint = Color.White, size = 9.dp)
                        else if (day % 5 == 0) LineIcon("close", tint = Orange, size = 9.dp)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            SectionHeading("Your habits", "Keep your rhythm")
            RoundIconButton("plus", onAdd)
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("All", "Health", "Learning", "Mindful", "Personal").forEach { ChoiceChip(it, category == it) { category = it } }
        }
        HabitCard("Drink water", "Health · Every day", "12 day streak", completed[0]) { completed = completed.toMutableList().also { it[0] = !it[0] } }
        HabitCard("Read 20 minutes", "Learning · Every day", "8 day streak", completed[1]) { completed = completed.toMutableList().also { it[1] = !it[1] } }
        HabitCard("Morning stretch", "Health · Weekdays", "5 day streak", completed[2]) { completed = completed.toMutableList().also { it[2] = !it[2] } }
        HabitCard("No phone at lunch", "Mindful · Every day", "3 day streak", completed[3]) { completed = completed.toMutableList().also { it[3] = !it[3] } }
    }
}

@Composable
private fun HabitCard(title: String, subtitle: String, streak: String, done: Boolean, onToggle: () -> Unit) {
    FitCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                Text(streak, fontSize = 10.sp, color = Orange, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 5.dp))
            }
            Surface(Modifier.size(42.dp).clickable(onClick = onToggle), shape = CircleShape, color = if (done) Orange else MaterialTheme.colorScheme.surfaceVariant) {
                Box(contentAlignment = Alignment.Center) { LineIcon("check", tint = if (done) Color.White else MaterialTheme.colorScheme.secondary) }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButtonLabel("Edit", {})
            TextButtonLabel("Archive", {})
        }
    }
}

@Composable
private fun WidgetsScreen(onEdit: () -> Unit, onPinWidget: () -> Unit) {
    var selected by rememberSaveable { mutableStateOf("Digital") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        SectionHeading("Home-screen widgets", "Pick a style to preview")
        FitCard {
            Text("Real Android launcher widget", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(
                "Add a live clock, analog face, next alarm or device battery tile to your phone's home screen.",
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 11.sp
            )
            Spacer(Modifier.height(12.dp))
            PrimaryButton("Add to home screen", Modifier.fillMaxWidth(), onPinWidget, accent = true)
            Text(
                "The launcher may ask you to confirm placement and widget style.",
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 10.sp
            )
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WidgetPreview("Digital", selected == "Digital", "09:41", "FRI · 01 JAN") { selected = "Digital" }
            WidgetPreview("Analog", selected == "Analog", "09:41", "FRIDAY") { selected = "Analog" }
            WidgetPreview("Minimal", selected == "Minimal", "09:41", "ANALOG + TIME") { selected = "Minimal" }
            WidgetPreview("Steps", selected == "Steps", "6,842", "OF 10,000") { selected = "Steps" }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WidgetPreview("Flip", selected == "Flip", "09 41", "FRI · 01 JAN") { selected = "Flip" }
            WidgetPreview("Roman", selected == "Roman", "IX: XLI", "CLASSIC FACE") { selected = "Roman" }
            WidgetPreview("Next alarm", selected == "Next alarm", "06:30", "MORNING ROUTINE") { selected = "Next alarm" }
            WidgetPreview("Timer", selected == "Timer", "00:15", "PREVIEW ONLY") { selected = "Timer" }
            WidgetPreview("Battery", selected == "Battery", "84%", "DEVICE POWER") { selected = "Battery" }
        }
        SectionHeading("Widget designer", "Customise the look")
        FitCard {
            Text("Selected widget · §{selected}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("Preview size", color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                ChoiceChip("Small", true) {}
                ChoiceChip("Medium", false) {}
                ChoiceChip("Large", false) {}
            }
            SettingsChoiceRow("Background", "Frosted white", "palette", onEdit)
            SettingsChoiceRow("Accent", "Orange", "palette", onEdit)
            SettingsChoiceRow("Radius", "24 px", "tune", onEdit)
            SettingsChoiceRow("Font", "Light numerals", "clock", onEdit)
            ToggleRow("Frosted glass", "Soft translucent card", true) {}
            ToggleRow("Show date", "Display day and month", true) {}
            PrimaryButton("Edit widget", Modifier.fillMaxWidth(), onEdit, accent = true)
        }
        SectionHeading("More widget types", "A small collection for your home screen")
        FitCard {
            HistoryRow("Flip digital", "Seven-segment style with date pill", "Medium")
            HistoryRow("Roman analog", "Classic numerals", "Square")
            HistoryRow("Next alarm", "Upcoming alarm details", "Small")
            HistoryRow("Battery", "Battery percentage", "Small")
        }
    }
}

@Composable
private fun WidgetPreview(title: String, selected: Boolean, value: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        Modifier.width(142.dp).height(144.dp).clickable(onClick = onClick).border(if (selected) 2.dp else 0.dp, if (selected) Orange else Color.Transparent, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Light)
            Text(subtitle, fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.height(14.dp))
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selected) Orange else MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun SettingsScreen(
    dark: Boolean,
    onTheme: (Boolean) -> Unit,
    onColor: () -> Unit,
    onSetup: () -> Unit,
    onToast: () -> Unit,
    onTool: () -> Unit,
    onConfirm: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        SectionHeading("Appearance", "Make FitClock feel like yours")
        FitCard {
            Text("Theme", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            SegmentedControl(listOf("Light", "Dark"), if (dark) "Dark" else "Light") { onTheme(it == "Dark") }
            SettingsChoiceRow("Accent colour", "Orange · #F2601F", "palette", onColor)
            SettingsChoiceRow("Clock font", "Manrope · Light", "clock", onTool)
            SettingsChoiceRow("Clock size", "Large · 64 px", "tune", onTool)
        }
        SectionHeading("Tools", "Your everyday companions")
        FitCard {
            SettingsChoiceRow("Sleep", "Bedtime and wind-down", "bed", onTool)
            SettingsChoiceRow("Focus", "Deep work sessions", "focus", onTool)
            SettingsChoiceRow("Breathing", "Guided breathing", "breath", onTool)
            SettingsChoiceRow("Reminders", "Gentle notifications", "bell", onTool)
            SettingsChoiceRow("Weather", "Local conditions", "weather", onTool)
            SettingsChoiceRow("Voice", "Voice shortcuts", "voice", onTool)
        }
        SectionHeading("Preferences", "Small details")
        FitCard {
            ToggleRow("Haptic feedback", "Touch response", true) {}
            ToggleRow("Show seconds", "Digital clock precision", false) {}
            TimeFormatDropdown()
        }
        SectionHeading("Data", "Manage your information")
        FitCard {
            SettingsChoiceRow("Export preview", "A sample export action", "archive", onToast)
            SettingsChoiceRow("Reset preferences", "Restore the default appearance", "refresh", onConfirm, danger = true)
            SettingsChoiceRow("Clear app data", "Show destructive confirmation", "trash", onConfirm, danger = true)
        }
        SectionHeading("Prototype tools", "Preview the requested screens")
        FitCard {
            SettingsChoiceRow("Onboarding", "Welcome and setup", "check", onSetup)
            SettingsChoiceRow("Toast preview", "Transient feedback", "bell", onToast)
            SettingsChoiceRow("Custom colour editor", "HEX and RGB controls", "palette", onColor)
        }
        Spacer(Modifier.height(12.dp))
        Text("FITClock · DESIGN PREVIEW 1.0", Modifier.fillMaxWidth(), fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center, letterSpacing = 1.2.sp)
    }
}

@Composable
private fun TimeFormatDropdown() {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf("12-hour") }
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AccentCircleIcon("clock", 34.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Time format", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text("Choose how time is displayed", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
        }
        Box {
            Row(
                Modifier.clip(RoundedCornerShape(13.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { expanded = true }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(selected, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(5.dp))
                LineIcon("chevron", tint = MaterialTheme.colorScheme.secondary, size = 14.dp)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                listOf("12-hour", "24-hour").forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = { selected = option; expanded = false },
                        trailingIcon = {
                            if (selected == option) LineIcon("check", tint = Orange, size = 16.dp)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsChoiceRow(title: String, subtitle: String, icon: String, onClick: () -> Unit, danger: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AccentCircleIcon(icon, 34.dp, danger)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = if (danger) Orange else MaterialTheme.colorScheme.onSurface)
            Text(subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
        }
        LineIcon("chevron", tint = MaterialTheme.colorScheme.secondary, size = 16.dp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PreviewSheet(kind: String, onDismiss: () -> Unit, onDone: () -> Unit) {
    var value by rememberSaveable(kind) { mutableStateOf("") }
    var slider by rememberSaveable(kind) { mutableFloatStateOf(0.5f) }
    var repeat by rememberSaveable(kind) { mutableStateOf("Every day") }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        dragHandle = { Box(Modifier.padding(top = 8.dp, bottom = 8.dp).size(width = 42.dp, height = 5.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) }
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp).padding(bottom = 34.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    when (kind) {
                        "alarm" -> "New alarm"
                        "event" -> "New event"
                        "habit" -> "New habit"
                        "widget" -> "Widget settings"
                        "color" -> "Custom colour"
                        "confirm" -> "Are you sure?"
                        "goal" -> "Daily step goal"
                        "timer" -> "Timer sound"
                        else -> "Quick settings"
                    },
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                RoundIconButton("close", onDismiss)
            }
            Spacer(Modifier.height(14.dp))
            when (kind) {
                "alarm" -> {
                    Text("06:30", Modifier.fillMaxWidth(), fontSize = 48.sp, fontWeight = FontWeight.Light, textAlign = TextAlign.Center)
                    PreviewInput("Alarm label", "Morning routine", value) { value = it }
                    SheetLabel("Repeat")
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) { listOf("M", "T", "W", "T", "F", "S", "S").forEachIndexed { i, day -> ChoiceChip(day, i < 5) {} } }
                    SettingsChoiceRow("Tone", "Soft morning", "volume", {})
                    SliderRow("Volume", slider) { slider = it }
                    ToggleRow("Fade in", "Gradually increase volume", true) {}
                    ToggleRow("Vibration", "Gentle vibration pattern", true) {}
                    ToggleRow("Snooze", "Allow 5 minute snooze", true) {}
                    ToggleRow("Auto-stop", "Stop after 10 minutes", false) {}
                }
                "event" -> {
                    PreviewInput("Event title", "Morning walk", value) { value = it }
                    PreviewInput("Date", "01 January 2027", "") {}
                    PreviewInput("Start time", "08:30 AM", "") {}
                    PreviewInput("End time", "09:00 AM", "") {}
                    SheetLabel("Repeat")
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) { listOf("Never", "Daily", "Weekly").forEach { ChoiceChip(it, repeat == it || (repeat == "Every day" && it == "Never")) { repeat = it } } }
                    SheetLabel("Colour")
                    SwatchRow()
                }
                "habit" -> {
                    PreviewInput("Habit name", "Read 20 minutes", value) { value = it }
                    SheetLabel("Category")
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) { listOf("Health", "Learning", "Mindful").forEach { ChoiceChip(it, it == "Health") {} } }
                    SheetLabel("Frequency")
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) { listOf("Daily", "Weekdays", "Custom").forEach { ChoiceChip(it, it == "Daily") {} } }
                    ToggleRow("Reminder", "Add a gentle prompt", true) {}
                }
                "widget" -> {
                    SheetLabel("Widget size")
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) { listOf("Small", "Medium", "Large", "Square").forEach { ChoiceChip(it, it == "Medium") {} } }
                    SheetLabel("Accent colour")
                    SwatchRow()
                    SliderRow("Corner radius", slider) { slider = it }
                    SliderRow("Frosted glass", slider) { slider = it }
                    ToggleRow("Show date", "Day and month", true) {}
                    ToggleRow("Use 24-hour clock", "Display time in 24-hour format", false) {}
                }
                "color" -> {
                    Box(Modifier.size(94.dp).clip(CircleShape).background(Orange).align(Alignment.CenterHorizontally))
                    Spacer(Modifier.height(12.dp))
                    PreviewInput("HEX", "#F2601F", value) { value = it }
                    SliderRow("Red", slider) { slider = it }
                    SliderRow("Green", slider) { slider = it }
                    SliderRow("Blue", slider) { slider = it }
                }
                "confirm" -> {
                    Text("This action cannot be undone. This is only a confirmation preview; no app data will be deleted.", color = MaterialTheme.colorScheme.secondary, fontSize = 13.sp)
                    Spacer(Modifier.height(18.dp))
                    PrimaryButton("Cancel", Modifier.fillMaxWidth(), onDismiss, accent = false, ghost = true)
                    Spacer(Modifier.height(8.dp))
                    PrimaryButton("Delete", Modifier.fillMaxWidth(), onDone, accent = true)
                }
                "goal" -> {
                    Text("10,000 steps", fontSize = 34.sp, fontWeight = FontWeight.Light)
                    SliderRow("Daily goal", slider) { slider = it }
                    Text("A sample target for your daily movement.", color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
                }
                "timer" -> {
                    SettingsChoiceRow("Timer tone", "Soft chime", "volume", {})
                    SliderRow("Preview volume", slider) { slider = it }
                    ToggleRow("Vibration", "At the end of timer", true) {}
                }
                else -> {
                    SettingsChoiceRow("Time format", "12-hour", "clock", {})
                    ToggleRow("Haptic feedback", "Touch feedback", true) {}
                }
            }
            if (kind != "confirm") {
                Spacer(Modifier.height(18.dp))
                PrimaryButton(if (kind == "color") "Apply colour" else "Save preview", Modifier.fillMaxWidth(), onDone, accent = true)
            }
        }
    }
}

@Composable
private fun PreviewInput(label: String, placeholder: String, value: String, onValue: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.height(5.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValue,
            placeholder = { Text(placeholder, fontSize = 13.sp) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(15.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Orange,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            )
        )
    }
}

@Composable
private fun SliderRow(label: String, value: Float, onChange: (Float) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text("§{(value * 100).toInt()}%", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
        }
        Slider(value = value, onValueChange = onChange, colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Orange, inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant))
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, initial: Boolean, onChecked: (Boolean) -> Unit) {
    var checked by rememberSaveable(title) { mutableStateOf(initial) }
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(subtitle, color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp)
        }
        Switch(checked = checked, onCheckedChange = { checked = it; onChecked(it) }, colors = SwitchDefaults.colors(checkedTrackColor = Orange, checkedThumbColor = Color.White))
    }
}

@Composable
private fun SegmentedControl(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            val active = option == selected
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(13.dp))
                    .background(if (active) MaterialTheme.colorScheme.surface else Color.Transparent)
                    .clickable { onSelect(option) }.padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(option, fontSize = 12.sp, color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clip(CircleShape).clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(label, Modifier.padding(horizontal = 13.dp, vertical = 8.dp), color = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PrimaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit, accent: Boolean, ghost: Boolean = false) {
    val bg = when {
        ghost -> MaterialTheme.colorScheme.surface
        accent -> Orange
        else -> MaterialTheme.colorScheme.onSurface
    }
    val fg = when {
        ghost -> MaterialTheme.colorScheme.onSurface
        accent -> Color.White
        else -> MaterialTheme.colorScheme.surface
    }
    Surface(
        modifier = modifier.height(50.dp).clip(RoundedCornerShape(17.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        color = bg,
        shadowElevation = if (accent) 3.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, color = fg, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
private fun AccentCircleIcon(icon: String, size: Dp = 42.dp, danger: Boolean = false) {
    Surface(shape = CircleShape, color = if (danger) Orange.copy(alpha = 0.13f) else Orange.copy(alpha = 0.12f)) {
        Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            LineIcon(icon, tint = Orange, size = size * 0.48f)
        }
    }
}

@Composable
private fun FitCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Column(Modifier.padding(18.dp), content = content)
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(start = 5.dp, top = 10.dp, bottom = 9.dp)) {
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text(subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
    }
}

@Composable
private fun MiniStat(label: String, value: String, icon: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 6.dp)) {
        LineIcon(icon, tint = Orange, size = 17.dp)
        Spacer(Modifier.height(5.dp))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(label, fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary)
    }
}

@Composable
private fun ProgressRing(modifier: Modifier, progress: Float, value: String, label: String) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 10.dp.toPx()
            val inset = stroke / 2f
            drawArc(track, -90f, 360f, false, Offset(inset, inset), Size(size.width - stroke, size.height - stroke), style = Stroke(stroke))
            drawArc(Orange, -90f, 360f * progress.coerceIn(0f, 1f), false, Offset(inset, inset), Size(size.width - stroke, size.height - stroke), style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Light)
            Text(label, fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun MiniBars(values: List<Float>, labels: List<String>) {
    Row(Modifier.fillMaxWidth().height(112.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
        values.forEachIndexed { index, value ->
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                Box(
                    Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(Modifier.fillMaxWidth().fillMaxHeight(value.coerceIn(0.04f, 1f)).clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp)).background(if (index == values.lastIndex) MaterialTheme.colorScheme.onSurface else Orange.copy(alpha = 0.78f)))
                }
                Spacer(Modifier.height(5.dp))
                Text(labels.getOrElse(index) { "" }, fontSize = 8.sp, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

@Composable
private fun TextButtonLabel(label: String, onClick: () -> Unit) {
    Text(label, Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 8.dp), fontSize = 10.sp, color = Orange, fontWeight = FontWeight.Bold)
}

@Composable
private fun SheetLabel(text: String) {
    Text(text, Modifier.padding(top = 12.dp, bottom = 7.dp), fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
}

@Composable
private fun SwatchRow() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        listOf(Color(0xFFF2601F), Color(0xFF242424), Color(0xFF9BB7A3), Color(0xFFB8A9D2), Color(0xFFD6B36A), Color(0xFF8A9BAE)).forEachIndexed { i, color ->
            Box(Modifier.size(26.dp).clip(CircleShape).background(color).border(if (i == 0) 2.dp else 0.dp, if (i == 0) MaterialTheme.colorScheme.onSurface else Color.Transparent, CircleShape))
        }
        AccentCircleIcon("plus", 28.dp)
    }
}
