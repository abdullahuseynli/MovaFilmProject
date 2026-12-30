package com.example.mova_projectfinal.screen.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mova_projectfinal.navigation.TabRoute
import com.example.mova_projectfinal.screen.explore.ExploreScreen
import com.example.mova_projectfinal.screen.home.HomeScreen
import com.example.mova_projectfinal.screen.mylist.MyListScreen
import com.example.mova_projectfinal.screen.profile.ProfileScreen
import com.example.mova_projectfinal.ui.theme.MovaBackground
import com.example.mova_projectfinal.ui.theme.MovaRed
import com.example.mova_projectfinal.ui.theme.MovaTextSecondary

private data class BottomTab(
    val route: TabRoute,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(TabRoute.Home, "Home", Icons.Outlined.Home, Icons.Filled.Home),
    BottomTab(TabRoute.Explore, "Explore", Icons.Outlined.Explore, Icons.Filled.Explore),
    BottomTab(TabRoute.MyList, "My List", Icons.Outlined.Bookmark, Icons.Filled.Bookmark),
    BottomTab(TabRoute.Download, "Download", Icons.Outlined.Download, Icons.Filled.Download),
    BottomTab(TabRoute.Profile, "Profile", Icons.Outlined.Person, Icons.Filled.Person)
)

@Composable
fun MainScreen(
    onNavigateToTop10: () -> Unit,
    onNavigateToNewReleases: () -> Unit,
    onNavigateToDetails: (Int) -> Unit,
    onNavigateToEditProfile: () -> Unit,
    onNavigateToDownloadSettings: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    fun navigateToTab(route: TabRoute) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaBackground)
    ) {
        NavHost(
            navController = navController,
            startDestination = TabRoute.Home,
            modifier = Modifier.weight(1f)
        ) {
            composable<TabRoute.Home> {
                HomeScreen(
                    onNavigateToTop10 = onNavigateToTop10,
                    onNavigateToNewReleases = onNavigateToNewReleases,
                    onNavigateToDetails = onNavigateToDetails
                )
            }
            composable<TabRoute.Explore> {
                ExploreScreen(onNavigateToDetails = onNavigateToDetails)
            }
            composable<TabRoute.MyList> {
                MyListScreen(
                    onNavigateToDetails = onNavigateToDetails,
                    onExploreClick = { navigateToTab(TabRoute.Explore) }
                )
            }
            composable<TabRoute.Download> { TabPlaceholder("Download") }
            composable<TabRoute.Profile> {
                ProfileScreen(
                    onNavigateToEditProfile = onNavigateToEditProfile,
                    onNavigateToDownloadSettings = onNavigateToDownloadSettings,
                    onNavigateToSubscription = onNavigateToSubscription,
                    onLoggedOut = onLogout
                )
            }
        }

        HorizontalDivider(color = Color(0xFF35383F))

        NavigationBar(
            containerColor = MovaBackground,
            tonalElevation = 0.dp
        ) {
            bottomTabs.forEach { tab ->
                val selected = currentDestination
                    ?.hierarchy
                    ?.any { it.hasRoute(tab.route::class) } == true

                NavigationBarItem(
                    selected = selected,
                    onClick = { navigateToTab(tab.route) },
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.icon,
                            contentDescription = tab.label
                        )
                    },
                    label = {
                        Text(text = tab.label, fontSize = 11.sp)
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MovaRed,
                        selectedTextColor = MovaRed,
                        unselectedIconColor = MovaTextSecondary,
                        unselectedTextColor = MovaTextSecondary,
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    }
}

@Composable
private fun TabPlaceholder(title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaBackground),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title, color = Color.White, fontSize = 18.sp)
    }
}