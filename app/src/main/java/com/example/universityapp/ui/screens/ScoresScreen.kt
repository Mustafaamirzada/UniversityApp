package com.example.universityapp.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.universityapp.data.AttendanceStatus
import com.example.universityapp.ui.AppViewModel
import com.example.universityapp.ui.collectAsStateSafe
import com.example.universityapp.ui.components.SectionHeader
import com.example.universityapp.ui.components.pressScale
import com.example.universityapp.ui.theme.DangerRed
import com.example.universityapp.ui.theme.DangerRedContainer
import com.example.universityapp.ui.theme.SuccessGreen
import com.example.universityapp.ui.theme.SuccessGreenContainer
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun ScoresScreen(viewModel: AppViewModel) {
    val courses by viewModel.courses.collectAsStateSafe()
    val scores by viewModel.scores.collectAsStateSafe()
    val attendance by viewModel.attendance.collectAsStateSafe()

    var selectedCourseId by rememberSaveable { mutableStateOf<Long?>(null) }
    LaunchedEffect(courses) {
        if (selectedCourseId == null) selectedCourseId = courses.firstOrNull()?.id
    }

    val course = courses.find { it.id == selectedCourseId }
    val courseScores = selectedCourseId?.let { scores[it] } ?: emptyList()
    val courseAttendance = selectedCourseId?.let { attendance[it] } ?: emptyList()
    val presentCount = courseAttendance.count { it.status == AttendanceStatus.PRESENT }
    val attendancePercent = if (courseAttendance.isEmpty()) 0
    else presentCount * 100 / courseAttendance.size
    val weightedPercent = remember(courseScores) {
        if (courseScores.isEmpty()) 0 else courseScores.sumOf { it.score * 100 / it.max * it.weight } /
            courseScores.sumOf { it.weight }
    }

    Column(Modifier.fillMaxSize()) {
        Text(
            "Scores & Attendance",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        // Course chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            courses.forEach { c ->
                val selected = c.id == selectedCourseId
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) parseColorSafe(c.accentHex)
                    else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { selectedCourseId = c.id }
                ) {
                    Text(
                        c.code,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        androidx.compose.animation.AnimatedContent(
            targetState = selectedCourseId,
            transitionSpec = {
                (slideInVertically { it / 3 } + fadeIn(tween(350)))
                    .togetherWith(slideOutVertically { -it / 3 } + fadeOut(tween(250)))
            },
            label = "scoresContent",
            modifier = Modifier.fillMaxSize()
        ) { courseId ->
            if (course == null) {
                Text(
                    "No courses available",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp)
                ) {
                    Spacer(Modifier.height(16.dp))

                    // Summary cards
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        SummaryCard(
                            title = "Overall Grade",
                            value = "$weightedPercent%",
                            accent = parseColorSafe(course.accentHex),
                            modifier = Modifier.weight(1f)
                        )
                        SummaryCard(
                            title = "Attendance",
                            value = "$attendancePercent%",
                            accent = if (attendancePercent >= 75) SuccessGreen else DangerRed,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(18.dp))
                    SectionHeader("Subject Scores")
                    Spacer(Modifier.height(10.dp))
                    courseScores.forEachIndexed { index, item ->
                        ScoreRow(item.title, item.score, item.max, item.weight, parseColorSafe(course.accentHex), index)
                        Spacer(Modifier.height(10.dp))
                    }

                    Spacer(Modifier.height(18.dp))
                    SectionHeader(
                        "Attendance Calendar",
                        action = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LegendDot(SuccessGreen, "Present")
                                Spacer(Modifier.width(10.dp))
                                LegendDot(DangerRed, "Absent")
                            }
                        }
                    )
                    Spacer(Modifier.height(10.dp))
                    AttendanceCalendar(courseAttendance.mapNotNull { rec ->
                        if (rec.status == AttendanceStatus.PRESENT) rec.date else null
                    }, courseAttendance.mapNotNull { rec ->
                        if (rec.status == AttendanceStatus.ABSENT) rec.date else null
                    })

                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Present: $presentCount · Absent: ${courseAttendance.size - presentCount} " +
                            "· Total sessions: ${courseAttendance.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(title: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = 0.12f),
        modifier = modifier
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
        }
    }
}

@Composable
private fun ScoreRow(
    title: String,
    score: Int,
    max: Int,
    weight: Int,
    accent: Color,
    index: Int
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(index * 80L)
        visible = true
    }
    val fraction by animateFloatAsState(
        targetValue = if (visible) score.toFloat() / max else 0f,
        animationSpec = tween(800),
        label = "scoreBar"
    )
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "$score/$max",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Spacer(Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(6.dp), color = accent.copy(alpha = 0.15f)) {
                    Text(
                        "w $weight%",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(accent)
                )
            }
            Text(
                "${(fraction * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * Month calendar grid. Present days are green, absent days are red.
 */
@Composable
private fun AttendanceCalendar(presentDays: List<Long>, absentDays: List<Long>) {
    val calendar = remember { Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, 1) } }
    var monthOffset by rememberSaveable { mutableIntStateOf(0) }

    val displayCal = remember(monthOffset) {
        (calendar.clone() as Calendar).apply {
            add(Calendar.MONTH, monthOffset)
        }
    }
    val monthFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.ENGLISH) }

    val daysInMonth = displayCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = displayCal.get(Calendar.DAY_OF_WEEK) // 1 = Sunday
    val leadingBlanks = firstDayOfWeek - 1

    val sdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH) }
    val presentSet = remember(presentDays, monthOffset) {
        presentDays.map { sdf.format(Date(it)) }.toSet()
    }
    val absentSet = remember(absentDays, monthOffset) {
        absentDays.map { sdf.format(Date(it)) }.toSet()
    }
    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date()) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .animateContentSize()
    ) {
        Column(Modifier.padding(14.dp)) {
            // Month navigation
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { monthOffset-- }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "Previous month")
                }
                Text(
                    monthFormat.format(displayCal.time),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { if (monthOffset < 0) monthOffset++ },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        "Next month",
                        tint = if (monthOffset < 0) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.outline
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            // Weekday header
            Row(Modifier.fillMaxWidth()) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                    Text(
                        it,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))

            // Day grid
            val cells = leadingBlanks + daysInMonth
            Column {
                var dayCounter = 1 - leadingBlanks
                val rows = (cells + 6) / 7
                repeat(rows) {
                    Row(Modifier.fillMaxWidth()) {
                        repeat(7) {
                            val day = dayCounter
                            dayCounter++
                            Box(
                                Modifier
                                    .weight(1f)
                                    .aspectRatio(1.4f)
                                    .padding(2.dp)
                            ) {
                                if (day in 1..daysInMonth) {
                                    val probe = (displayCal.clone() as Calendar).apply {
                                        set(Calendar.DAY_OF_MONTH, day)
                                    }
                                    val key = sdf.format(probe.time)
                                    val isPresent = key in presentSet
                                    val isAbsent = key in absentSet
                                    val isToday = key == todayKey && monthOffset == 0
                                    DayCell(
                                        day = day,
                                        isPresent = isPresent,
                                        isAbsent = isAbsent,
                                        isToday = isToday
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(day: Int, isPresent: Boolean, isAbsent: Boolean, isToday: Boolean) {
    val container = when {
        isPresent -> SuccessGreenContainer
        isAbsent -> DangerRedContainer
        else -> Color.Transparent
    }
    val content = when {
        isPresent -> Color(0xFF14532D)
        isAbsent -> Color(0xFF7F1D1D)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val dotColor = when {
        isPresent -> SuccessGreen
        isAbsent -> DangerRed
        else -> Color.Transparent
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(10.dp))
            .background(container)
            .then(
                if (isToday) Modifier.border(
                    2.dp,
                    MaterialTheme.colorScheme.primary,
                    RoundedCornerShape(10.dp)
                ) else Modifier
            )
    ) {
        Text(
            "$day",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isPresent || isAbsent || isToday) FontWeight.Bold else FontWeight.Normal,
            color = content
        )
        Box(
            Modifier
                .padding(bottom = 3.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
    }
}
