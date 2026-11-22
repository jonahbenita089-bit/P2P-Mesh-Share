package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ConnectedPeer
import com.example.model.MeshUiState
import com.example.model.NodeRole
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
fun NetworkAdminScreen(
    uiState: MeshUiState,
    onTogglePeerInternet: (String, Boolean) -> Unit,
    onTogglePeerDownloads: (String, Boolean) -> Unit,
    onKickPeer: (String) -> Unit,
    onSimulateIncomingPeer: () -> Unit,
    onSwitchToHostMode: () -> Unit,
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
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = "Network Admin",
                            tint = CyberGreen
                        )
                        Text(
                            text = stringResource(R.string.network_admin_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Text(
                        text = if (uiState.role == NodeRole.HOST) {
                            "Real-time mesh throughput, peer access policies, and session moderation."
                        } else {
                            "Live P2P tunnel circuit telemetry & Host-assigned client permissions."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            item {
                MeshThroughputCard(uiState = uiState)
            }

            if (uiState.role == NodeRole.HOST) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${stringResource(R.string.active_peers_title)} (${uiState.activePeers.size})",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Encrypted packets routed: ${uiState.telemetry.encryptedPacketsCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        OutlinedButton(
                            onClick = onSimulateIncomingPeer,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("simulate_peer_button"),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PersonAdd,
                                contentDescription = "Simulate incoming peer",
                                tint = NeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Add Peer", color = NeonCyan)
                        }
                    }
                }

                if (uiState.activePeers.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MeshSurfaceElevated),
                            border = BorderStroke(1.dp, MeshBorderSubtle)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Router,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text("No peers currently connected", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Share your Host Session QR or tap Add Peer to simulate a connection.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                } else {
                    items(uiState.activePeers, key = { it.peerId }) { peer ->
                        AdminPeerControlCard(
                            peer = peer,
                            onToggleInternet = { allow -> onTogglePeerInternet(peer.peerId, allow) },
                            onToggleDownloads = { allow -> onTogglePeerDownloads(peer.peerId, allow) },
                            onKickPeer = { onKickPeer(peer.peerId) }
                        )
                    }
                }
            } else {
                item {
                    PeerCircuitStatusCard(
                        uiState = uiState,
                        onSwitchToHostMode = onSwitchToHostMode
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminPeerControlCard(
    peer: ConnectedPeer,
    onToggleInternet: (Boolean) -> Unit,
    onToggleDownloads: (Boolean) -> Unit,
    onKickPeer: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("peer_card_${peer.peerId}"),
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
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = peer.alias,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "PeerID: ${peer.peerId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan
                    )
                    Text(
                        text = "${peer.deviceModel} • TUN ${peer.ipTunnelAddress} • ${formatDuration(peer.connectedDurationSec)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                SignalBarsIndicator(
                    signalPercent = peer.signalQuality,
                    latencyMs = 24
                )
            }

            Surface(
                color = MeshSurfaceGlass,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Rx: ${String.format("%.1f", peer.downloadKbps / 1000f)} Mbps",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan
                    )
                    Text(
                        text = "Tx: ${String.format("%.1f", peer.uploadKbps / 1000f)} Mbps",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberGreen
                    )
                    Text(
                        text = "Total: ${String.format("%.1f", peer.bytesTransferredMb)} MB",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            HorizontalDivider(color = MeshBorderSubtle)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.allow_internet_access),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Route peer IPv4 packets through Host exit",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                Switch(
                    checked = peer.allowInternetAccess,
                    onCheckedChange = onToggleInternet,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MeshObsidian,
                        checkedTrackColor = CyberGreen
                    ),
                    modifier = Modifier.testTag("peer_internet_switch_${peer.peerId}")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.allow_media_downloads),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Permit Shared Space P2P file transfers",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                Switch(
                    checked = peer.allowMediaDownloads,
                    onCheckedChange = onToggleDownloads,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MeshObsidian,
                        checkedTrackColor = NeonCyan
                    ),
                    modifier = Modifier.testTag("peer_download_switch_${peer.peerId}")
                )
            }

            Button(
                onClick = onKickPeer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("kick_peer_button_${peer.peerId}"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AlertCoral.copy(alpha = 0.16f),
                    contentColor = AlertCoral
                ),
                border = BorderStroke(1.dp, AlertCoral.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.PersonRemove,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.kick_peer))
            }
        }
    }
}

@Composable
private fun PeerCircuitStatusCard(
    uiState: MeshUiState,
    onSwitchToHostMode: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MeshSurfaceElevated),
        border = BorderStroke(1.dp, MeshBorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = "Peer Circuit",
                    tint = NeonCyan
                )
                Text(
                    text = "Active Peer Circuit",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Text(
                text = "Host Gateway: ${uiState.selectedHost?.name ?: "None"}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Packet Loss: ${String.format("%.2f", uiState.telemetry.packetLossPercent)}% • Encrypted Frames: ${uiState.telemetry.encryptedPacketsCount}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            HorizontalDivider(color = MeshBorderSubtle)
            Text(
                text = "Want to manage connected peers, toggle per-peer internet access, or kick nodes?",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            OutlinedButton(
                onClick = onSwitchToHostMode,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.6f))
            ) {
                Text("Switch to Host Admin Mode", color = CyberGreen)
            }
        }
    }
}

private fun formatDuration(seconds: Long): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format("%02dm %02ds", mins, secs)
}
