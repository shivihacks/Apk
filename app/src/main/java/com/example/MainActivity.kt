package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NetworkCheck
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.Tune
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HeadshotScreen
import com.example.ui.screens.NetworkScreen
import com.example.ui.screens.OptimizerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TouchScreen
import com.example.ui.theme.SHVFFSmoothTheme

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val MAIN_DESTINATIONS = listOf(
    NavDestination("home", R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    NavDestination("optimizer", R.string.nav_optimizer, Icons.Filled.Tune, Icons.Outlined.Tune),
    NavDestination("aim", R.string.nav_aim, Icons.Filled.TrackChanges, Icons.Outlined.TrackChanges),
    NavDestination("touch", R.string.nav_touch, Icons.Filled.TouchApp, Icons.Outlined.TouchApp),
    NavDestination("network", R.string.nav_network, Icons.Filled.NetworkCheck, Icons.Outlined.NetworkCheck)
)

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        MainViewModel.Factory((application as ShvApp).container)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            SHVFFSmoothTheme(
                accentPreset = prefs.accentPreset,
                surfaceTone = prefs.surfaceTone
            ) {
                ShvMainShell(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun ShvMainShell(viewModel: MainViewModel) {
    var currentTab by rememberSaveable { mutableStateOf("home") }
    var showSettings by rememberSaveable { mutableStateOf(false) }

    val primary = MaterialTheme.colorScheme.primary
    val bg = MaterialTheme.colorScheme.background
    val surface = MaterialTheme.colorScheme.surface

    val ambientBg = Brush.verticalGradient(
        listOf(
            bg,
            primary.copy(alpha = 0.03f),
            bg
        )
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientBg)
    ) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                if (!showSettings) {
                    NavigationRail(
                        containerColor = surface.copy(alpha = 0.95f),
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MAIN_DESTINATIONS.forEach { dest ->
                            val selected = currentTab == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = dest.route },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = primary,
                                    selectedTextColor = primary,
                                    indicatorColor = primary.copy(alpha = 0.16f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    ScreenHost(
                        viewModel = viewModel,
                        currentTab = currentTab,
                        showSettings = showSettings,
                        onNavigateTab = { currentTab = it },
                        onOpenSettings = { showSettings = true },
                        onCloseSettings = { showSettings = false }
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = bg,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!showSettings) {
                        NavigationBar(
                            containerColor = surface.copy(alpha = 0.97f),
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            MAIN_DESTINATIONS.forEach { dest ->
                                val selected = currentTab == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = dest.route },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = primary,
                                        selectedTextColor = primary,
                                        indicatorColor = primary.copy(alpha = 0.16f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                ScreenHost(
                    viewModel = viewModel,
                    currentTab = currentTab,
                    showSettings = showSettings,
                    onNavigateTab = { currentTab = it },
                    onOpenSettings = { showSettings = true },
                    onCloseSettings = { showSettings = false },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun ScreenHost(
    viewModel: MainViewModel,
    currentTab: String,
    showSettings: Boolean,
    onNavigateTab: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeKey = if (showSettings) "settings" else currentTab
    Crossfade(
        targetState = activeKey,
        animationSpec = tween(durationMillis = 200),
        modifier = modifier.fillMaxSize(),
        label = "screen_crossfade"
    ) { key ->
        when (key) {
            "settings" -> SettingsScreen(viewModel = viewModel, onBack = onCloseSettings)
            "optimizer" -> OptimizerScreen(viewModel = viewModel)
            "aim" -> HeadshotScreen(viewModel = viewModel)
            "touch" -> TouchScreen(viewModel = viewModel)
            "network" -> NetworkScreen(viewModel = viewModel)
            else -> DashboardScreen(
                viewModel = viewModel,
                onNavigateTab = onNavigateTab,
                onOpenSettings = onOpenSettings
            )
        }
    }
}
