package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

object AppRoutes {
    const val HOME = "home"
    const val VIDEOS = "videos"
    const val CHANNEL = "channel"
    const val CONTACT = "contact"
    const val MORE = "more"
    const val ABOUT = "about"
    const val SOCIAL = "social"
    const val SHARE = "share"
}

data class BottomNavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

val PrimaryNavDestinations = listOf(
    BottomNavDestination(
        route = AppRoutes.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    BottomNavDestination(
        route = AppRoutes.VIDEOS,
        labelRes = R.string.nav_videos,
        selectedIcon = Icons.Filled.VideoLibrary,
        unselectedIcon = Icons.Outlined.VideoLibrary,
        testTag = "nav_videos"
    ),
    BottomNavDestination(
        route = AppRoutes.CHANNEL,
        labelRes = R.string.nav_channel,
        selectedIcon = Icons.Filled.PlayCircle,
        unselectedIcon = Icons.Outlined.PlayCircle,
        testTag = "nav_channel"
    ),
    BottomNavDestination(
        route = AppRoutes.CONTACT,
        labelRes = R.string.nav_contact,
        selectedIcon = Icons.Filled.Call,
        unselectedIcon = Icons.Outlined.Call,
        testTag = "nav_contact"
    ),
    BottomNavDestination(
        route = AppRoutes.MORE,
        labelRes = R.string.nav_more,
        selectedIcon = Icons.Filled.Menu,
        unselectedIcon = Icons.Outlined.Menu,
        testTag = "nav_more"
    )
)
