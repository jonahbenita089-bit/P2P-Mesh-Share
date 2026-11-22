package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ConnectionStatus
import com.example.model.DiscoveredHost
import com.example.model.MeshUiState
import com.example.model.NodeRole
import com.example.ui.components.LiveThroughputChart
import com.example.ui.components.MeshStatusPill
import com.example.ui.components.SignalBarsIndicator
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.MeshBorderSubtle
import com.example.ui.theme.MeshObsidian
import com.example.ui.theme.MeshSurfaceElevated
import com.example.ui.theme.MeshSurfaceGlass
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted

@Composable
fun HomeScreen(
    uiState: MeshUiState,
    onSwitchRole: (NodeRole) -> Unit,
    onToggleHostShareInternet: (Boolean) -> Unit,
    onTogglePeerConnect: () -> Unit,
    onSelectHost: (DiscoveredHost) -> Unit,
    onRefreshDiscovery: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onOpenHostQr: () -> Unit,
    onNavigateToSharedSpace: () -> Unit,
    onNavigateToNetworkAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HomeTopHeader(
                    uiState = uiState,
                    onSwitchRole = onSwitchRole
                )
            }

            if (uiState.role == NodeRole.HOST) {
                item {
                    HostGatewayHeroCard(
                        uiState = uiState,
                        onToggleHostShareInternet = onToggleHostShareInternet,
                        onOpenHostQr = onOpenHostQr
                    )
                }
                item {
                    MeshThroughputCard(uiState = uiState)
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickStatActionCard(
                            title = "Active Peers",
                            value = "${uiState.activePeers.size} Connected",
                            icon = Icons.Rounded.AdminPanelSettings,
                            accent = CyberGreen,
                            onClick = onNavigateToNetworkAdmin,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_admin_card")
                        )
                        QuickStatActionCard(
                            title = "Shared Space",
                            value = "${uiState.sharedMedia.size} Files",
                            icon = Icons.Rounded.FolderCopy,
                            accent = NeonCyan,
                            onClick = onNavigateToSharedSpace,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_shared_space_card")
                        )
                    }
                }
            } else {
                item {
                    PeerTunnelHeroCard(
                        uiState = uiState,
                        onTogglePeerConnect = onTogglePeerConnect,
                        onOpenQrScanner = onOpenQrScanner
                    )
                }

                item {
                    AnimatedVisibility(
                        visible = uiState.connectionStatus == ConnectionStatus.TUNNEL_ACTIVE
                    ) {
                        MeshThroughputCard(uiState = uiState)
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.available_hosts_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "WebRTC ICE & Libp2p relays online",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        OutlinedButton(
                            onClick = onRefreshDiscovery,
                            enabled = !uiState.isScanningHosts,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("scan_mesh_button"),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
                        ) {
                            if (uiState.isScanningHosts) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = NeonCyan
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Scan mesh",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (uiState.isScanningHosts) "Scanning..." else stringResource(R.string.refresh_discovery),
                                color = NeonCyan
                            )
                        }
                    }
                }

                items(uiState.discoveredHosts, key = { it.id }) { host ->
                    val isSelected = uiState.selectedHost?.id == host.id
                    val isTunnelConnectedHere = isSelected &&
                        uiState.connectionStatus == ConnectionStatus.TUNNEL_ACTIVE
                    DiscoveredHostCard(
                        host = host,
                        isSelected = isSelected,
                        isConnected = isTunnelConnectedHere,
                        onSelect = { onSelectHost(host) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTopHeader(
    uiState: MeshUiState,
    onSwitchRole: (NodeRole) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = uiState.settings.localNodeAlias,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "ID: ${uiState.settings.localPeerId.take(14)}…",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
                selected = uiState.role == NodeRole.HOST,
                onClick = { onSwitchRole(NodeRole.HOST) },
                label = { Text("Host") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.WifiTethering,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CyberGreen.copy(alpha = 0.18f),
                    selectedLabelColor = CyberGreen,
                    selectedLeadingIconColor = CyberGreen
                ),
                modifier = Modifier.testTag("switch_role_host")
            )
            FilterChip(
                selected = uiState.role == NodeRole.PEER,
                onClick = { onSwitchRole(NodeRole.PEER) },
                label = { Text("Peer") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Hub,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NeonCyan.copy(alpha = 0.18f),
                    selectedLabelColor = NeonCyan,
                    selectedLeadingIconColor = NeonCyan
                ),
                modifier = Modifier.testTag("switch_role_peer")
            )
        }
    }
}

@Composable
private fun HostGatewayHeroCard(
    uiState: MeshUiState,
    onToggleHostShareInternet: (Boolean) -> Unit,
    onOpenHostQr: () -> Unit
) {
    val active = uiState.isHostSharingInternet
    val borderColor = if (active) CyberGreen.copy(alpha = 0.6f) else MeshBorderSubtle

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MeshSurfaceElevated),
        border = BorderStroke(1.2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MeshStatusPill(status = uiState.connectionStatus)
                Surface(
                    color = MeshSurfaceGlass,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (uiState.isVpnServiceActive) "TUN 10.88.0.1/24" else "VPN Standby",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.share_internet_label),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (active) {
                            "Routing peer packets through encrypted WebRTC exit gateway."
                        } else {
                            "Enable to expose your internet connection to authorized mesh peers."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = active,
                    onCheckedChange = onToggleHostShareInternet,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MeshObsidian,
                        checkedTrackColor = CyberGreen,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = MeshSurfaceGlass
                    ),
                    modifier = Modifier.testTag("share_internet_switch")
                )
            }

            OutlinedButton(
                onClick = onOpenHostQr,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("show_host_qr_button"),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.QrCode2,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.show_host_qr),
                    color = NeonCyan
                )
            }
        }
    }
}

@Composable
private fun PeerTunnelHeroCard(
    uiState: MeshUiState,
    onTogglePeerConnect: () -> Unit,
    onOpenQrScanner: () -> Unit
) {
    val isConnected = uiState.connectionStatus == ConnectionStatus.TUNNEL_ACTIVE
    val isConnecting = uiState.connectionStatus == ConnectionStatus.HANDSHAKING
    val selectedHost = uiState.selectedHost
    val borderColor = when {
        isConnected -> CyberGreen.copy(alpha = 0.65f)
        isConnecting -> NeonCyan.copy(alpha = 0.65f)
        else -> MeshBorderSubtle
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MeshSurfaceElevated),
        border = BorderStroke(1.2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MeshStatusPill(status = uiState.connectionStatus)
                Text(
                    text = if (isConnected) "VPN TUN 10.88.0.2" else "Direct P2P Ready",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isConnected) CyberGreen else TextMuted
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = selectedHost?.name ?: "No Host Selected",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = selectedHost?.let {
                        "${it.endpointRegion} • ${it.protocolVersion}"
                    } ?: "Select a discovered Host below or scan a Host QR code.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }

            Button(
                onClick = onTogglePeerConnect,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("connect_internet_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isConnected) AlertCoral else NeonCyan,
                    contentColor = MeshObsidian
                )
            ) {
                if (isConnecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.4.dp,
                        color = MeshObsidian
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Establishing P2P VPN...")
                } else {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isConnected) {
                            stringResource(R.string.disconnect_tunnel)
                        } else {
                            stringResource(R.string.connect_to_internet)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            OutlinedButton(
                onClick = onOpenQrScanner,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("scan_qr_button"),
                border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.QrCodeScanner,
                    contentDescription = null,
                    tint = CyberGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.scan_qr_code),
                    color = CyberGreen
                )
            }
        }
    }
}

@Composable
fun MeshThroughputCard(
    uiState: MeshUiState,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MeshSurfaceElevated),
        border = BorderStroke(1.dp, MeshBorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDownward,
                        contentDescription = "Download speed",
                        tint = NeonCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text("DOWNLOAD", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = String.format("%.1f Mbps", uiState.telemetry.totalDownloadMbps),
                            style = MaterialTheme.typography.titleLarge,
                            color = NeonCyan
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = "Upload speed",
                        tint = CyberGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text("UPLOAD", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = String.format("%.1f Mbps", uiState.telemetry.totalUploadMbps),
                            style = MaterialTheme.typography.titleLarge,
                            color = CyberGreen
                        )
                    }
                }
            }

            LiveThroughputChart(historyPoints = uiState.telemetry.historyPoints)

            Text(
                text = uiState.telemetry.activeTunnelRoute,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun QuickStatActionCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MeshSurfaceElevated),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Text(text = title, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DiscoveredHostCard(
    host: DiscoveredHost,
    isSelected: Boolean,
    isConnected: Boolean,
    onSelect: () -> Unit
) {
    val borderColor = when {
        isConnected -> CyberGreen
        isSelected -> NeonCyan
        else -> MeshBorderSubtle
    }

    Card(
        onClick = onSelect,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("host_card_${host.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MeshSurfaceGlass else MeshSurfaceElevated
        ),
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = host.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${host.endpointRegion} • ${host.nodeFingerprint}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
                SignalBarsIndicator(
                    signalPercent = host.signalStrengthPercent,
                    latencyMs = host.latencyMs
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${String.format("%.1f", host.bandwidthMbps)} Mbps cap • ${host.activePeersCount}/${host.maxPeers} peers",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Surface(
                    color = if (isConnected) CyberGreen.copy(alpha = 0.16f) else NeonCyan.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = when {
                            isConnected -> "CONNECTED"
                            isSelected -> "SELECTED"
                            else -> "${host.sharedMediaCount} MEDIA"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isConnected) CyberGreen else NeonCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
