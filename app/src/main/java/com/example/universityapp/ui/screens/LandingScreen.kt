package com.example.universityapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.universityapp.ui.theme.Amber
import com.example.universityapp.ui.theme.Cyan
import com.example.universityapp.ui.theme.Indigo
import kotlinx.coroutines.delay

@Composable
fun LandingScreen(onGetStarted: () -> Unit) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(150)
        started = true
    }

    val logoScale by animateFloatAsState(
        targetValue = if (started) 1f else 0.3f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 120f),
        label = "logoScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.sweepGradient(
                    listOf(
                        Color(0xFF1E1B4B),
                        Color(0xFF312E81),
                        Color(0xFF0C4A6E),
                        Color(0xFF1E1B4B)
                    )
                )
            )
    ) {
        // Decorative floating blobs
        FloatingBlob(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-30).dp, y = 90.dp),
            size = 160.dp,
            color = Cyan.copy(alpha = 0.25f)
        )
        FloatingBlob(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 40.dp, y = (-120).dp),
            size = 220.dp,
            color = Indigo.copy(alpha = 0.35f)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
        ) {
            // Animated logo
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(120.dp)
                    .scale(logoScale)
                    .background(
                        Brush.linearGradient(listOf(Indigo, Cyan)),
                        CircleShape
                    )
            ) {
                Icon(
                    Icons.Rounded.School,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(56.dp)
                )
                PulseRing()
            }

            Spacer(Modifier.height(28.dp))
            AnimatedVisibility(started, enter = fadeIn(tween(600)) + slideInVertically { it / 2 }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Horizon",
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = (-1).sp
                    )
                    Text(
                        "UNIVERSITY APP",
                        style = MaterialTheme.typography.titleSmall,
                        color = Cyan,
                        letterSpacing = 6.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            AnimatedVisibility(started, enter = fadeIn(tween(600, delayMillis = 200))) {
                Text(
                    "Your campus in your pocket —\ncourses, scores & attendance, beautifully organized.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(36.dp))
            AnimatedVisibility(started, enter = fadeIn(tween(600, delayMillis = 400))) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FeaturePill(Icons.Rounded.Grade, "Scores", Amber)
                    FeaturePill(Icons.Rounded.CalendarMonth, "Attendance", Cyan)
                    FeaturePill(Icons.Rounded.AutoAwesome, "Insights", Indigo)
                }
            }

            Spacer(Modifier.height(56.dp))
            AnimatedVisibility(started, enter = fadeIn(tween(600, delayMillis = 600))) {
                Button(
                    onClick = onGetStarted,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        "Get Started",
                        color = Color(0xFF1E1B4B),
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            AnimatedVisibility(started, enter = fadeIn(tween(600, delayMillis = 750))) {
                Text(
                    "Works offline · Data synced from campus server",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
private fun PulseRing() {
    val transition = rememberInfiniteTransition(label = "pulse")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart),
        label = "pulseScale"
    )
    val alpha by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart),
        label = "pulseAlpha"
    )
    Box(
        modifier = Modifier
            .size(120.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .background(Color.White.copy(alpha = 0.6f), CircleShape)
    )
}

@Composable
private fun FloatingBlob(modifier: Modifier, size: androidx.compose.ui.unit.Dp, color: Color) {
    val transition = rememberInfiniteTransition(label = "blob")
    val float by transition.animateFloat(
        initialValue = 0f,
        targetValue = -18f,
        animationSpec = infiniteRepeatable(tween(2400), RepeatMode.Reverse),
        label = "blobFloat"
    )
    Box(
        modifier
            .offset(y = float.dp)
            .size(size)
            .background(
                Brush.radialGradient(listOf(color, Color.Transparent)),
                CircleShape
            )
    )
}

@Composable
private fun FeaturePill(icon: ImageVector, label: String, accent: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
        Text(label, color = Color.White, style = MaterialTheme.typography.labelMedium)
    }
}
