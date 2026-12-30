package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppDestination
import com.example.ui.ScamShieldViewModel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AwarenessScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MessageScannerScreen
import com.example.ui.screens.UrlScannerScreen
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.ScamShieldTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            ScamShieldTheme {
                ScamShieldApp()
            }
        }
    }
}

private data class NavItemSpec(
    val destination: AppDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val primaryBottomNavItems = listOf(
    NavItemSpec(AppDestination.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavItemSpec(AppDestination.MESSAGE_SCANNER, "Messages", Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_messages"),
    NavItemSpec(AppDestination.URL_SCANNER, "URLs", Icons.Rounded.Link, Icons.Outlined.Link, "nav_urls"),
    NavItemSpec(AppDestination.DASHBOARD, "Dashboard", Icons.Rounded.Analytics, Icons.Outlined.Analytics, "nav_dashboard")
)

private val allRailNavItems = primaryBottomNavItems + listOf(
    NavItemSpec(AppDestination.AWARENESS, "Awareness", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_awareness"),
    NavItemSpec(AppDestination.ABOUT, "About", Icons.Rounded.Info, Icons.Outlined.Info, "nav_about")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScamShieldApp(
    viewModel: ScamShieldViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isSecondaryScreen = uiState.currentDestination == AppDestination.AWARENESS ||
        uiState.currentDestination == AppDestination.ABOUT

    // Ensure hardware/gesture Back returns cleanly through app destinations
    BackHandler(enabled = uiState.currentDestination != AppDestination.HOME) {
        viewModel.navigateBack()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0.0f to MidnightCanvas,
                    0.55f to DeepNavySurface,
                    1.0f to MidnightCanvas
                )
            )
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MidnightCanvas.copy(alpha = 0.88f),
                        titleContentColor = TextPrimary
                    ),
                    navigationIcon = {
                        if (isSecondaryScreen && !useNavigationRail) {
                            IconButton(
                                onClick = { viewModel.navigateBack() },
                                modifier = Modifier.testTag("topbar_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_navigate_back),
                                    tint = TextPrimary
                                )
                            }
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(ElectricCyanContainer)
                                    .border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(9.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = stringResource(R.string.cd_app_logo),
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "ScamShield",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    },
                    actions = {
                        if (!useNavigationRail) {
                            IconButton(
                                onClick = { viewModel.navigateTo(AppDestination.AWARENESS) },
                                modifier = Modifier.testTag("topbar_awareness_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.currentDestination == AppDestination.AWARENESS) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook,
                                    contentDescription = stringResource(R.string.cd_open_awareness),
                                    tint = if (uiState.currentDestination == AppDestination.AWARENESS) ElectricCyan else TextSecondary
                                )
                            }
                            IconButton(
                                onClick = { viewModel.navigateTo(AppDestination.ABOUT) },
                                modifier = Modifier.testTag("topbar_about_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.currentDestination == AppDestination.ABOUT) Icons.Rounded.Info else Icons.Outlined.Info,
                                    contentDescription = stringResource(R.string.cd_open_about),
                                    tint = if (uiState.currentDestination == AppDestination.ABOUT) ElectricCyan else TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = DeepNavySurface,
                        tonalElevation = 0.dp,
                        modifier = Modifier.border(width = 1.dp, color = CyberBorder)
                    ) {
                        primaryBottomNavItems.forEach { item ->
                            val selected = uiState.currentDestination == item.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(item.destination) },
                                modifier = Modifier.testTag(item.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricCyan,
                                    selectedTextColor = ElectricCyan,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = ElectricCyanContainer
                                )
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
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = DeepNavySurface.copy(alpha = 0.92f),
                        modifier = Modifier.border(width = 1.dp, color = CyberBorder)
                    ) {
                        Spacer(modifier = Modifier.weight(0.2f))
                        allRailNavItems.forEach { item ->
                            val selected = uiState.currentDestination == item.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(item.destination) },
                                modifier = Modifier.testTag("rail_${item.testTag}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ElectricCyan,
                                    selectedTextColor = ElectricCyan,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = ElectricCyanContainer
                                )
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Crossfade(
                    targetState = uiState.currentDestination,
                    animationSpec = tween(durationMillis = 180),
                    label = "screen_crossfade",
                    modifier = Modifier.weight(1f)
                ) { destination ->
                    when (destination) {
                        AppDestination.HOME -> HomeScreen(
                            uiState = uiState,
                            onNavigate = viewModel::navigateTo
                        )
                        AppDestination.MESSAGE_SCANNER -> MessageScannerScreen(
                            uiState = uiState,
                            onInputChange = viewModel::updateMessageInput,
                            onClear = viewModel::clearMessageInput,
                            onLoadSample = viewModel::loadSampleMessage,
                            onAnalyze = viewModel::analyzeMessage
                        )
                        AppDestination.URL_SCANNER -> UrlScannerScreen(
                            uiState = uiState,
                            onInputChange = viewModel::updateUrlInput,
                            onClear = viewModel::clearUrlInput,
                            onLoadSample = viewModel::loadSampleUrl,
                            onAnalyze = viewModel::analyzeUrl
                        )
                        AppDestination.DASHBOARD -> DashboardScreen(
                            uiState = uiState,
                            onOpenRecord = viewModel::openRecord,
                            onClearSession = viewModel::clearSessionStats,
                            onNavigate = viewModel::navigateTo
                        )
                        AppDestination.AWARENESS -> AwarenessScreen(
                            expandedCategoryId = uiState.expandedAwarenessId,
                            onToggleCategory = viewModel::toggleAwarenessCategory
                        )
                        AppDestination.ABOUT -> AboutScreen()
                    }
                }
            }
        }
    }
}
