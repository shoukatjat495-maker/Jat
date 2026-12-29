package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.CreatorViewModel
import com.example.ui.navigation.AppRoutes
import com.example.ui.navigation.PrimaryNavDestinations
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.ChannelScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.ShareScreen
import com.example.ui.screens.SocialScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VideosScreen
import com.example.ui.theme.ShoukatFunTheme

class MainActivity : ComponentActivity() {
    private val viewModel: CreatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
            val videosState by viewModel.videosState.collectAsStateWithLifecycle()
            val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
            var showSplash by rememberSaveable { mutableStateOf(true) }

            ShoukatFunTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AnimatedContent(
                        targetState = showSplash,
                        transitionSpec = {
                            fadeIn(tween(420)) togetherWith fadeOut(tween(380))
                        },
                        label = "splash_to_app"
                    ) { splashVisible ->
                        if (splashVisible) {
                            SplashScreen(onFinished = { showSplash = false })
                        } else {
                            ShoukatFunAppShell(
                                videosState = videosState,
                                isRefreshing = isRefreshing,
                                isDarkTheme = isDarkTheme,
                                onToggleTheme = { viewModel.toggleTheme() },
                                onSetDarkTheme = { viewModel.setDarkTheme(it) },
                                onRefresh = { viewModel.refreshChannelFeed() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShoukatFunAppShell(
    videosState: com.example.data.VideosUiState,
    isRefreshing: Boolean,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onRefresh: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.HOME

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val isSecondaryScreen = currentRoute in setOf(
        AppRoutes.ABOUT,
        AppRoutes.SOCIAL,
        AppRoutes.SHARE
    )
    val selectedTabRoute = if (isSecondaryScreen) AppRoutes.MORE else currentRoute

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail && !isSecondaryScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        PrimaryNavDestinations.forEach { destination ->
                            val selected = selectedTabRoute == destination.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(destination.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                        contentDescription = stringResource(destination.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(destination.labelRes),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(destination.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets(0, 0, 0, 0))
                    ) {
                        PrimaryNavDestinations.forEach { destination ->
                            val selected = selectedTabRoute == destination.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(destination.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                        contentDescription = stringResource(destination.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(destination.labelRes),
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(destination.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.HOME,
                    enterTransition = { fadeIn(tween(240)) },
                    exitTransition = { fadeOut(tween(180)) },
                    modifier = Modifier.weight(1f)
                ) {
                    composable(AppRoutes.HOME) {
                        HomeScreen(
                            videosState = videosState,
                            isRefreshing = isRefreshing,
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = onToggleTheme,
                            onRefresh = onRefresh,
                            onNavigateToVideos = { navigateTopLevel(AppRoutes.VIDEOS) },
                            onNavigateToChannel = { navigateTopLevel(AppRoutes.CHANNEL) },
                            onNavigateToContact = { navigateTopLevel(AppRoutes.CONTACT) }
                        )
                    }
                    composable(AppRoutes.VIDEOS) {
                        VideosScreen(
                            videosState = videosState,
                            isRefreshing = isRefreshing,
                            onRefresh = onRefresh
                        )
                    }
                    composable(AppRoutes.CHANNEL) {
                        ChannelScreen(
                            videosState = videosState,
                            onNavigateToVideos = { navigateTopLevel(AppRoutes.VIDEOS) }
                        )
                    }
                    composable(AppRoutes.CONTACT) {
                        ContactScreen()
                    }
                    composable(AppRoutes.MORE) {
                        MoreScreen(
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = onSetDarkTheme,
                            onNavigate = { route ->
                                if (route in setOf(
                                        AppRoutes.HOME,
                                        AppRoutes.VIDEOS,
                                        AppRoutes.CHANNEL,
                                        AppRoutes.CONTACT,
                                        AppRoutes.MORE
                                    )
                                ) {
                                    navigateTopLevel(route)
                                } else {
                                    navController.navigate(route) {
                                        launchSingleTop = true
                                    }
                                }
                            }
                        )
                    }
                    composable(AppRoutes.ABOUT) {
                        AboutScreen(
                            onBack = { navController.popBackStack() },
                            onNavigateToContact = { navigateTopLevel(AppRoutes.CONTACT) }
                        )
                    }
                    composable(AppRoutes.SOCIAL) {
                        SocialScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(AppRoutes.SHARE) {
                        ShareScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
