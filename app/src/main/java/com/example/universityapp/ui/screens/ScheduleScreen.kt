package com.example.universityapp.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.universityapp.data.Course
import com.example.universityapp.ui.AppViewModel
import com.example.universityapp.ui.collectAsStateSafe
import com.example.universityapp.ui.components.OfflineBanner
import java.util.Calendar

private val dayOrder = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
private val dayLabels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

@Composable
fun ScheduleScreen(viewModel: AppViewModel) {
    val courses by viewModel.courses.collectAsStateSafe()
    val isOnline by viewModel.isOnline.collectAsStateSafe()

    val registered = courses.filter { it.registered }
    val todayIdx = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 6) % 7
    var selectedDay by rememberSaveable { mutableIntStateOf(todayIdx) }

    val dayCourses = registered
        .filter { it.daysCsv.split(",").map { d -> d.trim().uppercase() }.contains(dayOrder[selectedDay]) }
        .sortedBy { startMinutes(it.time) }

    Column(Modifier.fillMaxSize()) {
        Text(
            "Weekly Schedule",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
        OfflineBanner(!isOnline)
        Spacer(Modifier.height(10.dp))

        // Day chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            dayLabels.forEachIndexed { index, label ->
                val selected = index == selectedDay
                val isToday = index == todayIdx
                Surface(
                    shape = CircleShape,
                    color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { selectedDay = index }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 10.dp)
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected || isToday) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(3.dp))
                        Box(
                            Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        selected -> MaterialTheme.colorScheme.onPrimary
                                        isToday -> MaterialTheme.colorScheme.primary
                                        else -> Color.Transparent
                                    }
                                )
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Weekly summary
        val totalHours = registered.sumOf { durationMinutes(it.time) * it.daysCsv.split(",").size } / 60
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Icon(
                    Icons.Rounded.School, null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Column {
                    Text(
                        "$totalHours campus hours per week",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        "${registered.size} registered courses · ${dayCourses.size} classes on ${dayLabels[selectedDay]}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        AnimatedContent(
            targetState = selectedDay,
            transitionSpec = {
                if (targetState > initialState) {
                    (slideInHorizontally(tween(320)) { it / 4 } + fadeIn(tween(320)))
                        .togetherWith(slideOutHorizontally(tween(250)) { -it / 4 } + fadeOut(tween(250)))
                } else {
                    (slideInHorizontally(tween(320)) { -it / 4 } + fadeIn(tween(320)))
                        .togetherWith(slideOutHorizontally(tween(250)) { it / 4 } + fadeOut(tween(250)))
                }
            },
            label = "scheduleDay",
            modifier = Modifier.fillMaxSize()
        ) { day ->
            val list = registered
                .filter { it.daysCsv.split(",").map { d -> d.trim().uppercase() }.contains(dayOrder[day]) }
                .sortedBy { startMinutes(it.time) }

            if (list.isEmpty()) {
                FreeDayState()
            } else {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp)
                ) {
                    list.forEachIndexed { index, course ->
                        ScheduleRow(
                            course = course,
                            isToday = day == todayIdx,
                            isFirst = index == 0
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleRow(course: Course, isToday: Boolean, isFirst: Boolean) {
    val accent = parseColorSafe(course.accentHex)
    val start = startMinutes(course.time)
    val end = start + durationMinutes(course.time)
    val now = Calendar.getInstance().let {
        it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE)
    }
    val isLive = isToday && now in start until end

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        // Time column
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(64.dp)
        ) {
            Text(
                formatTime(start),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Text(
                formatTime(end),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier
                    .size(width = 3.dp, height = 58.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accent.copy(alpha = 0.45f))
            )
        }
        Spacer(Modifier.width(10.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                accent.copy(alpha = if (isLive) 0.6f else 0.25f)
            ),
            modifier = Modifier.weight(1f)
        ) {
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(width = 4.dp, height = 34.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(accent)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            course.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "${course.code} · ${course.room}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isLive) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.PlayCircle, null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "In session now",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FreeDayState() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 70.dp)
    ) {
        Icon(
            Icons.Rounded.EventBusy, null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(44.dp)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "No classes on this day",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            "Enjoy your free time or explore courses to register",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun startMinutes(time: String): Int {
    val first = time.split("-").firstOrNull()?.trim() ?: return 0
    val parts = first.split(":")
    return (parts.getOrNull(0)?.trim()?.toIntOrNull() ?: 0) * 60 +
        (parts.getOrNull(1)?.trim()?.toIntOrNull() ?: 0)
}

private fun durationMinutes(time: String): Int {
    val parts = time.split("-")
    if (parts.size < 2) return 90
    val end = parts[1].trim().split(":")
    val endMins = (end.getOrNull(0)?.trim()?.toIntOrNull() ?: 0) * 60 +
        (end.getOrNull(1)?.trim()?.toIntOrNull() ?: 0)
    return (endMins - startMinutes(time)).coerceAtLeast(30)
}

private fun formatTime(mins: Int): String =
    "%02d:%02d".format(mins / 60, mins % 60)
