package com.example.universityapp.ui.navigation

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.universityapp.ui.AppViewModel
import com.example.universityapp.ui.screens.CourseDetailScreen
import com.example.universityapp.ui.screens.CoursesScreen
import com.example.universityapp.ui.screens.HomeScreen
import com.example.universityapp.ui.screens.LandingScreen
import com.example.universityapp.ui.screens.ProfileScreen
import com.example.universityapp.ui.screens.ScheduleScreen
import com.example.universityapp.ui.screens.ScoresScreen

private data class Tab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val tabs = listOf(
    Tab("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    Tab("courses", "Courses", Icons.Filled.Book, Icons.Outlined.Book),
    Tab("schedule", "Schedule", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    Tab("scores", "Scores", Icons.Filled.Grade, Icons.Outlined.Grade),
    Tab("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun AppNavGraph(viewModel: AppViewModel) {
    val navController = rememberNavController()
    val startDestination = if (viewModel.onboardingDone) "main" else "landing"

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideInHorizontally(tween(400)) { it / 4 } + fadeIn(tween(400))
        },
        exitTransition = {
            slideOutHorizontally(tween(350)) { -it / 6 } + fadeOut(tween(350))
        },
        popEnterTransition = {
            slideInHorizontally(tween(400)) { -it / 6 } + fadeIn(tween(400))
        },
        popExitTransition = {
            slideOutHorizontally(tween(350)) { it / 4 } + fadeOut(tween(350))
        }
    ) {
        composable("landing") {
            LandingScreen(
                onGetStarted = {
                    viewModel.markOnboardingDone()
                    navController.navigate("main") {
                        popUpTo("landing") { inclusive = true }
                    }
                }
            )
        }
        composable("main") {
            MainScaffold(viewModel, navController)
        }
        composable(
            route = "course/{courseId}",
            arguments = listOf(navArgument("courseId") { type = NavType.LongType }),
            enterTransition = { slideInVertically(tween(420)) { it } + fadeIn(tween(420)) },
            popExitTransition = { slideOutVertically(tween(380)) { it } + fadeOut(tween(380)) }
        ) { entry ->
            val courseId = entry.arguments?.getLong("courseId") ?: 0L
            CourseDetailScreen(
                courseId = courseId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun MainScaffold(viewModel: AppViewModel, outerController: NavHostController) {
    val tabController = rememberNavController()
    val backStack by tabController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "home"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            ModernBottomBar(
                currentRoute = currentRoute,
                onSelect = { route ->
                    tabController.navigate(route) {
                        popUpTo(tabController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { padding ->
        NavHost(
            navController = tabController,
            startDestination = "home",
            modifier = Modifier.padding(padding),
            enterTransition = {
                slideInHorizontally(tween(320)) { it / 6 } + fadeIn(tween(320))
            },
            exitTransition = {
                fadeOut(tween(200))
            },
            popEnterTransition = {
                fadeIn(tween(250))
            },
            popExitTransition = {
                slideOutHorizontally(tween(320)) { it / 6 } + fadeOut(tween(320))
            }
        ) {
            composable("home") {
                HomeScreen(
                    viewModel = viewModel,
                    onOpenCourse = { outerController.navigate("course/$it") },
                    onNavigateTab = { index ->
                        tabController.navigate(tabs[index].route) {
                            popUpTo(tabController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable("courses") {
                CoursesScreen(
                    viewModel = viewModel,
                    onOpenCourse = { outerController.navigate("course/$it") }
                )
            }
            composable("schedule") {
                ScheduleScreen(viewModel)
            }
            composable("scores") {
                ScoresScreen(viewModel)
            }
            composable("profile") {
                ProfileScreen(
                    viewModel = viewModel,
                    onExitToLanding = {
                        outerController.navigate("landing") {
                            popUpTo("main") { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

/** Modern floating pill bottom bar with animated selection indicator. */
@Composable
private fun ModernBottomBar(
    currentRoute: String,
    onSelect: (String) -> Unit
) {
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 10.dp,
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .padding(horizontal = 6.dp, vertical = 10.dp)
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val interaction = remember { MutableInteractionSource() }
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.12f else 1f,
                        animationSpec = spring(dampingRatio = 0.5f, stiffness = 380f),
                        label = "tabIconScale"
                    )
                    val pillPadding by animateDpAsState(
                        targetValue = if (selected) 20.dp else 12.dp,
                        animationSpec = tween(280),
                        label = "tabPillPadding"
                    )
                    val bgAlpha by animateFloatAsState(
                        targetValue = if (selected) 1f else 0f,
                        animationSpec = tween(280),
                        label = "tabBgAlpha"
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(
                                interactionSource = interaction,
                                indication = null
                            ) { onSelect(tab.route) }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = bgAlpha))
                                .padding(horizontal = pillPadding, vertical = 6.dp)
                        ) {
                            Icon(
                                if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(22.dp)
                                    .scale(iconScale)
                            )
                        }
                        Text(
                            tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
