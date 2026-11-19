package com.example.universityapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.example.universityapp.ui.components.NetworkImage
import com.example.universityapp.ui.components.OfflineBanner
import com.example.universityapp.ui.components.StatusChip
import com.example.universityapp.ui.components.pressScale

@Composable
fun CoursesScreen(viewModel: AppViewModel, onOpenCourse: (Long) -> Unit) {
    val courses by viewModel.courses.collectAsStateSafe()
    val isOnline by viewModel.isOnline.collectAsStateSafe()

    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("All") }

    val filtered = courses.filter { c ->
        val matchesQuery = query.isBlank() ||
            c.title.contains(query, ignoreCase = true) ||
            c.code.contains(query, ignoreCase = true) ||
            c.instructor.contains(query, ignoreCase = true)
        val matchesFilter = when (filter) {
            "Registered" -> c.registered
            "Available" -> !c.registered
            else -> true
        }
        matchesQuery && matchesFilter
    }

    Column(Modifier.fillMaxSize()) {
        Text(
            "Courses",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
        OfflineBanner(!isOnline)
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            placeholder = { Text("Search courses, codes or instructors") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            listOf("All", "Registered", "Available").forEach { f ->
                FilterChip(
                    selected = filter == f,
                    onClick = { filter = f },
                    label = { Text(f) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            EmptyCourses(query)
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filtered.size) { index ->
                    CourseCard(filtered[index]) { onOpenCourse(it) }
                }
            }
        }
    }
}

@Composable
private fun EmptyCourses(query: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 60.dp)
    ) {
        Icon(
            Icons.Rounded.SentimentSatisfied,
            null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(44.dp)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            if (query.isBlank()) "No courses match this filter"
            else "Nothing found for \"$query\"",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun CourseCard(course: Course, onClick: (Long) -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val accent = parseColorSafe(course.accentHex)
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null) { onClick(course.id) }
    ) {
        Column {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                NetworkImage(
                    url = course.imageUrl,
                    contentDescription = course.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                0f to Color.Transparent,
                                1f to Color.Black.copy(alpha = 0.6f)
                            )
                        )
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                ) {
                    Surface(
                        color = accent,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            course.code,
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${course.credits} credits · ${course.instructor}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                if (course.registered) {
                    StatusChip(
                        "Enrolled",
                        containerColor = if (isSystemInDarkTheme())
                            com.example.universityapp.ui.theme.SuccessGreenDarkContainer
                        else com.example.universityapp.ui.theme.SuccessGreenContainer,
                        contentColor = if (isSystemInDarkTheme())
                            com.example.universityapp.ui.theme.OnSuccessGreenDarkContainer
                        else com.example.universityapp.ui.theme.OnSuccessGreenContainer,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    )
                }
            }
            Column(Modifier.padding(14.dp)) {
                Text(
                    course.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.AccessTime, null,
                        tint = accent, modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${formatDays(course.daysCsv)} ${course.time}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(14.dp))
                    Icon(
                        Icons.Rounded.Place, null,
                        tint = accent, modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        course.room,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                SeatsBar(course)
            }
        }
    }
}

@Composable
fun SeatsBar(course: Course) {
    val fraction = remember(course.id, course.seatsTaken) {
        if (course.seatsTotal == 0) 0f else course.seatsTaken.toFloat() / course.seatsTotal
    }
    val animated by animateFloatAsState(fraction, tween(900), label = "seats")
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(animated.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(parseColorSafe(course.accentHex))
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            "${course.seatsTotal - course.seatsTaken} seats left",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

fun formatDays(daysCsv: String): String =
    daysCsv.split(",").map { it.trim().uppercase() }.joinToString(" / ") { d ->
        when (d) {
            "MON" -> "Mon"; "TUE" -> "Tue"; "WED" -> "Wed"
            "THU" -> "Thu"; "FRI" -> "Fri"; "SAT" -> "Sat"
            else -> "Sun"
        }
    }

