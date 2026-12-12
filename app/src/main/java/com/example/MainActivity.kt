package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.GuardDashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.KeywordsScreen
import com.example.ui.screens.PermissionExplanationScreen
import com.example.ui.screens.PrivacyInfoScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.FreakyGuardTheme
import com.example.ui.viewmodel.FreakyGuardViewModel
import com.example.util.SystemSetupHelper

object Routes {
    const val GUARD = "guard"
    const val KEYWORDS = "keywords"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val PERMISSIONS = "permissions"
    const val PRIVACY = "privacy"
}

private data class TopDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val TOP_DESTINATIONS = listOf(
    TopDestination(Routes.GUARD, "Guard", Icons.Filled.Shield, Icons.Outlined.Shield),
    TopDestination(Routes.KEYWORDS, "Keywords", Icons.Filled.ListAlt, Icons.Outlined.ListAlt),
    TopDestination(Routes.HISTORY, "History", Icons.Filled.History, Icons.Outlined.History),
    TopDestination(Routes.SETTINGS, "Settings", Icons.Filled.Settings, Icons.Outlined.Settings),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FreakyGuardTheme {
                FreakyGuardRoot()
            }
        }
    }
}

@Composable
fun FreakyGuardRoot(
    viewModel: FreakyGuardViewModel = viewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        viewModel.refreshReadiness()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshReadiness()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val requestNotifications: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.refreshReadiness()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isTopLevelRoute = TOP_DESTINATIONS.any { dest ->
        currentDestination?.hierarchy?.any { it.route == dest.route } == true
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavigationRail && isTopLevelRoute) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        TOP_DESTINATIONS.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavigationRail && isTopLevelRoute) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        TOP_DESTINATIONS.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.GUARD,
                    ) {
                        composable(Routes.GUARD) {
                            GuardDashboardScreen(
                                state = uiState,
                                onToggleProtection = viewModel::setProtectionEnabled,
                                onTestDetection = viewModel::testDetection,
                                onEnableKeyboard = { SystemSetupHelper.openKeyboardEnableSettings(context) },
                                onSelectKeyboard = { SystemSetupHelper.showKeyboardPicker(context) },
                                onRequestNotifications = requestNotifications,
                                onOpenOverlaySettings = { SystemSetupHelper.openOverlayPermissionSettings(context) },
                                onOpenPermissionsInfo = { navController.navigate(Routes.PERMISSIONS) },
                            )
                        }
                        composable(Routes.KEYWORDS) {
                            KeywordsScreen(
                                state = uiState,
                                onSearchChange = viewModel::updateKeywordSearch,
                                onAddKeyword = viewModel::addKeyword,
                                onDismissFeedback = viewModel::clearFeedbackMessage,
                                onToggleKeyword = viewModel::setKeywordEnabled,
                                onDeleteKeyword = viewModel::deleteKeyword,
                                onRestoreStarters = viewModel::restoreStarterKeywords,
                            )
                        }
                        composable(Routes.HISTORY) {
                            HistoryScreen(
                                state = uiState,
                                onClearHistory = viewModel::clearHistory,
                            )
                        }
                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                state = uiState,
                                onToggleProtection = viewModel::setProtectionEnabled,
                                onToggleSound = viewModel::setSoundEnabled,
                                onVolumeChange = viewModel::setSoundVolume,
                                onPreviewSound = viewModel::previewLightningSound,
                                onToggleHaptics = viewModel::setHapticsEnabled,
                                onOpenPermissions = { navController.navigate(Routes.PERMISSIONS) },
                                onOpenPrivacy = { navController.navigate(Routes.PRIVACY) },
                            )
                        }
                        composable(Routes.PERMISSIONS) {
                            PermissionExplanationScreen(
                                state = uiState,
                                onEnableKeyboard = { SystemSetupHelper.openKeyboardEnableSettings(context) },
                                onSelectKeyboard = { SystemSetupHelper.showKeyboardPicker(context) },
                                onRequestNotifications = requestNotifications,
                                onOpenOverlaySettings = { SystemSetupHelper.openOverlayPermissionSettings(context) },
                                onBack = { navController.popBackStack() },
                            )
                        }
                        composable(Routes.PRIVACY) {
                            PrivacyInfoScreen(
                                onBack = { navController.popBackStack() },
                            )
                        }
                    }
                }
            }
        }
    }
}
