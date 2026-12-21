package com.wlsjr.picsivo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.wlsjr.picsivo.app.data.repository.SettingsRepository
import com.wlsjr.picsivo.app.notification.CompressionNotifier
import com.wlsjr.picsivo.app.ui.components.BottomNavBar
import com.wlsjr.picsivo.app.ui.components.BottomNavTab
import com.wlsjr.picsivo.app.ui.detail.ImageDetailScreen
import com.wlsjr.picsivo.app.ui.history.HistoryScreen
import com.wlsjr.picsivo.app.ui.home.HomeScreen
import com.wlsjr.picsivo.app.ui.progress.ProgressScreen
import com.wlsjr.picsivo.app.ui.results.ResultsScreen
import com.wlsjr.picsivo.app.ui.settings.SettingsScreen
import com.wlsjr.picsivo.app.ui.theme.AppBackground
import com.wlsjr.picsivo.app.ui.theme.PicSivoTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object History : Screen("history")
    object Settings : Screen("settings")
    object Progress : Screen("progress")
    object Results : Screen("results")
    object ImageDetail : Screen("image_detail/{recordId}") {
        fun createRoute(recordId: String) = "image_detail/$recordId"
        fun createResultRoute(index: Int) = "image_detail/r$index"
        fun createHistoryRoute(recordId: Long) = "image_detail/h$recordId"
    }
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var compressionNotifier: CompressionNotifier

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        compressionNotifier.createNotificationChannels()

        setContent {
            PicSivoTheme {
                val navController = rememberNavController()
                var selectedTab by remember { mutableStateOf(BottomNavTab.Home) }
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // 判断是否显示底部导航（仅主 Tab 页面显示）
                val showBottomNav = currentRoute in listOf(
                    Screen.Home.route,
                    Screen.History.route,
                    Screen.Settings.route
                )

                Box(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = Screen.Home.route,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(Screen.Home.route) {
                                HomeScreen(
                                    onNavigateToProgress = { navController.navigate(Screen.Progress.route) },
                                    onNavigateToResults = { navController.navigate(Screen.Results.route) }
                                )
                            }
                            composable(Screen.History.route) {
                                HistoryScreen(
                                    onRecordClick = { recordId ->
                                        navController.navigate(Screen.ImageDetail.createHistoryRoute(recordId))
                                    }
                                )
                            }
                            composable(Screen.Settings.route) {
                                SettingsScreen(settingsRepository = settingsRepository)
                            }
                            composable(Screen.Progress.route) {
                                ProgressScreen(
                                    onNavigateToResults = {
                                        navController.navigate(Screen.Results.route) {
                                            popUpTo(Screen.Progress.route) { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    },
                                    onBackClick = { navController.popBackStack() }
                                )
                            }
                            composable(Screen.Results.route) {
                                ResultsScreen(
                                    onImageClick = { index ->
                                        navController.navigate(Screen.ImageDetail.createResultRoute(index))
                                    },
                                    onBackToHome = {
                                        navController.navigate(Screen.Home.route) {
                                            popUpTo(Screen.Home.route) { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }
                            composable(Screen.ImageDetail.route) { backStackEntry ->
                                val recordId = backStackEntry.arguments?.getString("recordId") ?: "r0"
                                ImageDetailScreen(
                                    recordId = recordId,
                                    onBackClick = { navController.popBackStack() }
                                )
                            }
                        }

                        // 底部导航栏
                        if (showBottomNav) {
                            BottomNavBar(
                                selectedTab = selectedTab,
                                onTabSelected = { tab ->
                                    selectedTab = tab
                                    when (tab) {
                                        BottomNavTab.Home -> {
                                            navController.navigate(Screen.Home.route) {
                                                popUpTo(Screen.Home.route) { inclusive = true }
                                                launchSingleTop = true
                                            }
                                        }
                                        BottomNavTab.History -> {
                                            navController.navigate(Screen.History.route) {
                                                launchSingleTop = true
                                            }
                                        }
                                        BottomNavTab.Settings -> {
                                            navController.navigate(Screen.Settings.route) {
                                                launchSingleTop = true
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.background(AppBackground)
                            )
                        }
                    }
                }
            }
        }
    }
}
