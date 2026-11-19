package com.example.universityapp.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.universityapp.data.AttendanceStatus
import com.example.universityapp.data.Course
import com.example.universityapp.data.Student
import com.example.universityapp.ui.AppViewModel
import com.example.universityapp.ui.collectAsStateSafe
import com.example.universityapp.ui.components.AnimatedCounter
import com.example.universityapp.ui.components.NetworkImage
import com.example.universityapp.ui.components.OfflineBanner
import com.example.universityapp.ui.components.SectionHeader
import com.example.universityapp.ui.components.pressScale
import com.example.universityapp.ui.theme.Amber
import com.example.universityapp.ui.theme.Cyan
import com.example.universityapp.ui.theme.Indigo
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    onOpenCourse: (Long) -> Unit,
    onNavigateTab: (Int) -> Unit
) {
    val student by viewModel.student.collectAsStateSafe()
    val courses by viewModel.courses.collectAsStateSafe()
    val isOnline by viewModel.isOnline.collectAsStateSafe()
    val attendance by viewModel.attendance.collectAsStateSafe()

    val registered = courses.filter { it.registered }
    val totalCredits = registered.sumOf { it.credits }
    val attendancePercent = remember(attendance, courses) {
        val recs = attendance.values.flatten()
        if (recs.isEmpty()) 0 else recs.count { it.status == AttendanceStatus.PRESENT } * 100 / recs.size
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            HeaderSection(student, isOnline)
            OfflineBanner(isOnline.not())
        }
        item { Spacer(Modifier.height(8.dp)) }

        // Campus slider
        item {
            CampusSlider()
        }
        item { Spacer(Modifier.height(20.dp)) }

        // Rotating quote card
        item {
            QuoteCard()
        }
        item { Spacer(Modifier.height(20.dp)) }

        // Stats
        item {
            SectionHeader("Your Semester at a Glance")
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                StatCard("GPA", student?.gpa?.let { "%.2f".format(it) } ?: "–", Icons.Rounded.Grade, Indigo, Modifier.weight(1f))
                StatCard("Credits", "$totalCredits", Icons.Rounded.School, Cyan, Modifier.weight(1f))
                StatCard("Attendance", "$attendancePercent%", Icons.Rounded.QueryStats, Amber, Modifier.weight(1f))
            }
        }
        item { Spacer(Modifier.height(20.dp)) }

        // Today's classes
        item {
            SectionHeader(
                "Upcoming Classes",
                action = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onNavigateTab(1) }
                    ) {
                        Text("All courses", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                        Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
        }
        val today = todaysCourses(courses)
        items(today.size) { index ->
            TodayClassRow(today[index]) { onOpenCourse(it) }
            if (index != today.lastIndex) Spacer(Modifier.height(10.dp))
        }
        if (today.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(Icons.Rounded.SentimentSatisfied, null, tint = MaterialTheme.colorScheme.tertiary)
                        Text("No classes today. Enjoy your free day!", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
        item {
            SectionHeader("Quick Actions")
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                QuickAction(Icons.Rounded.Book, "Register", Modifier.weight(1f)) { onNavigateTab(1) }
                QuickAction(Icons.Rounded.EventNote, "Schedule", Modifier.weight(1f)) { onNavigateTab(2) }
                QuickAction(Icons.Rounded.Grade, "Profile", Modifier.weight(1f)) { onNavigateTab(4) }
            }
        }
    }
}

@Composable
private fun HeaderSection(student: Student?, isOnline: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "Good ${greeting()},",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                student?.name ?: "Student",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "${student?.program ?: ""} · Year ${student?.year ?: ""}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        IconButton(onClick = {}) {
            Icon(
                Icons.Rounded.Notifications,
                contentDescription = "Notifications",
                tint = if (isOnline) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
            )
        }
        AsyncImage(
            model = student?.avatarUrl,
            contentDescription = "Profile",
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
    }
    Spacer(Modifier.height(4.dp))
}

private fun greeting(): String {
    val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        h < 12 -> "morning"
        h < 17 -> "afternoon"
        else -> "evening"
    }
}

@Composable
private fun CampusSlider() {
    val images = AppViewModel.sliderImages
    val pagerState = rememberPagerState { images.size }

    LaunchedEffect(pagerState) {
        while (true) {
            delay(4000)
            if (!pagerState.isScrollInProgress) {
                val next = (pagerState.currentPage + 1) % images.size
                runCatching {
                    pagerState.animateScrollToPage(
                        next,
                        animationSpec = tween(700)
                    )
                }
            }
        }
    }

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(20.dp))
        ) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                Box {
                    NetworkImage(
                        url = images[page],
                        contentDescription = "Campus photo",
                        modifier = Modifier.fillMaxSize()
                    )
                    // Subtle gradient so labels are readable
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    1f to Color.Black.copy(alpha = 0.55f)
                                )
                            )
                    )
                    Column(
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                    ) {
                        Text(
                            AppViewModel.universityName,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            AppViewModel.campus,
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {
                repeat(images.size) { i ->
                    val active = pagerState.currentPage == i
                    val width by animateFloatAsState(if (active) 18f else 7f, label = "dotW")
                    Box(
                        Modifier
                            .size(width.dp, 7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = if (active) 1f else 0.5f))
                    )
                }
            }
        }
    }
}

@Composable
private fun QuoteCard() {
    var index by remember { mutableIntStateOf(0) }
    val quotes = AppViewModel.quotes
    LaunchedEffect(Unit) {
        while (true) {
            delay(6000)
            index = (index + 1) % quotes.size
        }
    }
    val transition = rememberInfiniteTransition(label = "quoteBg")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5000), RepeatMode.Reverse),
        label = "quoteShift"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Indigo,
                            Cyan.copy(alpha = 0.5f + 0.3f * shift)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Text(
                "“",
                color = Color.White.copy(alpha = 0.3f),
                fontSize = 48.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.align(Alignment.TopStart)
            )
            AnimatedContent(
                targetState = index,
                transitionSpec = {
                    (slideInHorizontally { it / 4 } + fadeIn(tween(700)))
                        .togetherWith(slideOutHorizontally { -it / 4 } + fadeOut(tween(500)))
                },
                label = "quote",
                modifier = Modifier.padding(start = 24.dp, top = 10.dp)
            ) { i ->
                Column {
                    Text(
                        quotes[i].text,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "— ${quotes[i].author}",
                        color = Color.White.copy(alpha = 0.75f),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = modifier.pressScale(interaction)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 14.dp)
        ) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(6.dp))
            if (value.endsWith("%")) {
                AnimatedCounter(value.removeSuffix("%").toInt(), "%", color = MaterialTheme.colorScheme.onSurface)
            } else {
                Text(
                    value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TodayClassRow(course: Course, onClick: (Long) -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val accent = remember(course.accentHex) { parseColorSafe(course.accentHex) }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null) { onClick(course.id) }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
            Box(
                Modifier
                    .size(width = 5.dp, height = 44.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(accent)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(course.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    "${course.code} · ${course.room} · ${course.time}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
private fun QuickAction(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 14.dp)
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(Modifier.height(4.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

private fun todaysCourses(courses: List<Course>): List<Course> {
    val today = dayName(Calendar.getInstance().get(Calendar.DAY_OF_WEEK))
    val registeredToday = courses.filter { it.registered && it.daysCsv.split(",").map { d -> d.trim() }.contains(today) }
    if (registeredToday.isNotEmpty()) return registeredToday
    // Fall back to the next scheduled day of the week
    val order = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
    val todayIdx = order.indexOf(today)
    for (step in 1..7) {
        val day = order[(todayIdx + step) % 7]
        val next = courses.filter { it.registered && it.daysCsv.split(",").map { d -> d.trim() }.contains(day) }
        if (next.isNotEmpty()) return next.take(2)
    }
    return emptyList()
}

private fun dayName(calendarDay: Int): String = when (calendarDay) {
    Calendar.SUNDAY -> "SUN"
    Calendar.MONDAY -> "MON"
    Calendar.TUESDAY -> "TUE"
    Calendar.WEDNESDAY -> "WED"
    Calendar.THURSDAY -> "THU"
    Calendar.FRIDAY -> "FRI"
    else -> "SAT"
}

fun parseColorSafe(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: Exception) {
    Indigo
}
