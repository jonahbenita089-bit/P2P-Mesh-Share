package com.example.ui

import android.content.Intent
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.WifiTethering
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.model.NodeRole
import com.example.ui.components.HostQrSessionDialog
import com.example.ui.components.QrScannerDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NetworkAdminScreen
import com.example.ui.screens.RoleSelectionScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SharedSpaceScreen
import com.example.ui.theme.MeshMidnight
import com.example.ui.theme.MeshObsidian
import com.example.ui.theme.MeshSurfaceGlass
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.viewmodel.MeshViewModel

private enum class MeshTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("home", R.string.nav_home, Icons.Rounded.WifiTethering, Icons.Outlined.WifiTethering, "nav_home"),
    SHARED_SPACE("shared_space", R.string.nav_shared_space, Icons.Rounded.FolderCopy, Icons.Outlined.FolderCopy, "nav_shared_space"),
    NETWORK("network", R.string.nav_network, Icons.Rounded.AdminPanelSettings, Icons.Outlined.AdminPanelSettings, "nav_network"),
    SETTINGS("settings", R.string.nav_settings, Icons.Rounded.Security, Icons.Outlined.Security, "nav_settings")
}

@Composable
fun P2PMeshApp(
    viewModel: MeshViewModel,
    onRequestVpnConsent: (Intent) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showQrScanner by remember { mutableStateOf(false) }
    var showHostQr by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.statusMessage) {
        val message = uiState.statusMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearStatusMessage()
        }
    }

    if (uiState.role == NodeRole.UNSELECTED) {
        RoleSelectionScreen(
            onRoleSelected = { role -> viewModel.selectRole(role) }
        )
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val navigateToTab: (MeshTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MeshObsidian,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MeshMidnight,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        MeshTab.entries.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NeonCyan,
                                    selectedTextColor = NeonCyan,
                                    indicatorColor = MeshSurfaceGlass,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag(tab.testTag)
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
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MeshMidnight,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        MeshTab.entries.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NeonCyan,
                                    selectedTextColor = NeonCyan,
                                    indicatorColor = MeshSurfaceGlass,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = MeshTab.HOME.route,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(MeshTab.HOME.route) {
                        HomeScreen(
                            uiState = uiState,
                            onSwitchRole = { viewModel.selectRole(it) },
                            onToggleHostShareInternet = { enabled ->
                                viewModel.toggleHostShareInternet(enabled, onRequestVpnConsent)
                            },
                            onTogglePeerConnect = {
                                viewModel.togglePeerInternetConnection(onRequestVpnConsent)
                            },
                            onSelectHost = { viewModel.selectHost(it) },
                            onRefreshDiscovery = { viewModel.refreshHostDiscovery() },
                            onOpenQrScanner = { showQrScanner = true },
                            onOpenHostQr = { showHostQr = true },
                            onNavigateToSharedSpace = { navigateToTab(MeshTab.SHARED_SPACE) },
                            onNavigateToNetworkAdmin = { navigateToTab(MeshTab.NETWORK) }
                        )
                    }

                    composable(MeshTab.SHARED_SPACE.route) {
                        SharedSpaceScreen(
                            uiState = uiState,
                            onFilterChange = { viewModel.setMediaFilter(it) },
                            onAddLocalMedia = { uris, forcedType ->
                                viewModel.addLocalMediaFromUris(uris, forcedType)
                            },
                            onRemoveMedia = { viewModel.removeSharedMedia(it) },
                            onDownloadMedia = { viewModel.downloadMediaItem(it) }
                        )
                    }

                    composable(MeshTab.NETWORK.route) {
                        NetworkAdminScreen(
                            uiState = uiState,
                            onTogglePeerInternet = { peerId, allow ->
                                viewModel.togglePeerInternetAccess(peerId, allow)
                            },
                            onTogglePeerDownloads = { peerId, allow ->
                                viewModel.togglePeerMediaDownloads(peerId, allow)
                            },
                            onKickPeer = { peerId -> viewModel.kickPeer(peerId) },
                            onSimulateIncomingPeer = { viewModel.simulateIncomingPeer() },
                            onSwitchToHostMode = { viewModel.selectRole(NodeRole.HOST) }
                        )
                    }

                    composable(MeshTab.SETTINGS.route) {
                        SettingsScreen(
                            uiState = uiState,
                            onUpdateAlias = { viewModel.updateNodeAlias(it) },
                            onSwitchRole = { viewModel.selectRole(it) },
                            onToggleKillSwitch = { viewModel.updateKillSwitch(it) },
                            onToggleDnsOverMesh = { viewModel.updateDnsOverMesh(it) },
                            onToggleAutoReconnect = { viewModel.updateAutoReconnect(it) },
                            onSelectMtu = { viewModel.updateMtuSize(it) }
                        )
                    }
                }
            }
        }
    }

    if (showQrScanner) {
        QrScannerDialog(
            availableHosts = uiState.discoveredHosts,
            onDismiss = { showQrScanner = false },
            onTokenScanned = { token ->
                showQrScanner = false
                viewModel.connectViaQrToken(token, onRequestVpnConsent)
            }
        )
    }

    if (showHostQr) {
        HostQrSessionDialog(
            hostAlias = uiState.settings.localNodeAlias,
            sessionToken = uiState.hostSessionToken,
            onDismiss = { showHostQr = false }
        )
    }
}
