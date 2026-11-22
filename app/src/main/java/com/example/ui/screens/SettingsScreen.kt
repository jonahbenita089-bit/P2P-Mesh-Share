package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.MeshUiState
import com.example.model.NodeRole
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.MeshBorderSubtle
import com.example.ui.theme.MeshObsidian
import com.example.ui.theme.MeshSurfaceElevated
import com.example.ui.theme.MeshSurfaceGlass
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted

@Composable
fun SettingsScreen(
    uiState: MeshUiState,
    onUpdateAlias: (String) -> Unit,
    onSwitchRole: (NodeRole) -> Unit,
    onToggleKillSwitch: (Boolean) -> Unit,
    onToggleDnsOverMesh: (Boolean) -> Unit,
    onToggleAutoReconnect: (Boolean) -> Unit,
    onSelectMtu: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var aliasDraft by remember(uiState.settings.localNodeAlias) {
        mutableStateOf(uiState.settings.localNodeAlias)
    }
    var copiedPeerId by remember { mutableStateOf(false) }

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = "Settings & Security",
                        tint = NeonCyan
                    )
                    Text(
                        text = "Mesh Settings & Security",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Node Identity Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MeshSurfaceElevated),
                    border = BorderStroke(1.dp, MeshBorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Decentralized Node Identity",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = aliasDraft,
                                onValueChange = { aliasDraft = it },
                                label = { Text("Node Alias") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("node_alias_input")
                            )
                            Button(
                                onClick = { onUpdateAlias(aliasDraft) },
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("save_alias_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonCyan,
                                    contentColor = MeshObsidian
                                )
                            ) {
                                Text("Save")
                            }
                        }

                        Surface(
                            color = MeshSurfaceGlass,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Ed25519 Peer ID",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                    Text(
                                        text = uiState.settings.localPeerId,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(
                                            ClipData.newPlainText("Peer ID", uiState.settings.localPeerId)
                                        )
                                        copiedPeerId = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (copiedPeerId) Icons.Rounded.CheckCircle else Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy Peer ID",
                                        tint = if (copiedPeerId) CyberGreen else NeonCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Role Selection Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MeshSurfaceElevated),
                    border = BorderStroke(1.dp, MeshBorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Operating Mode",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilterChip(
                                selected = uiState.role == NodeRole.HOST,
                                onClick = { onSwitchRole(NodeRole.HOST) },
                                label = { Text("Host (Sharing)") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.WifiTethering, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberGreen.copy(alpha = 0.18f),
                                    selectedLabelColor = CyberGreen,
                                    selectedLeadingIconColor = CyberGreen
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = uiState.role == NodeRole.PEER,
                                onClick = { onSwitchRole(NodeRole.PEER) },
                                label = { Text("Peer (Client)") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Hub, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan.copy(alpha = 0.18f),
                                    selectedLabelColor = NeonCyan,
                                    selectedLeadingIconColor = NeonCyan
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Tunnel & Security Toggles
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MeshSurfaceElevated),
                    border = BorderStroke(1.dp, MeshBorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "VPN Tunnel & Encryption",
                            style = MaterialTheme.typography.titleLarge
                        )

                        SettingToggleRow(
                            title = "Tunnel Kill Switch",
                            subtitle = "Drop outbound packets if P2P ICE tunnel drops unexpectedly",
                            checked = uiState.settings.killSwitchEnabled,
                            onCheckedChange = onToggleKillSwitch
                        )
                        HorizontalDivider(color = MeshBorderSubtle)
                        SettingToggleRow(
                            title = "DNS-over-Mesh (1.1.1.1 / 9.9.9.9)",
                            subtitle = "Force all DNS queries inside Android VpnService TUN",
                            checked = uiState.settings.dnsOverMesh,
                            onCheckedChange = onToggleDnsOverMesh
                        )
                        HorizontalDivider(color = MeshBorderSubtle)
                        SettingToggleRow(
                            title = "Auto-Reconnect ICE Relay",
                            subtitle = "Re-negotiate WebRTC candidates on Wi-Fi / 5G handoff",
                            checked = uiState.settings.autoReconnect,
                            onCheckedChange = onToggleAutoReconnect
                        )

                        HorizontalDivider(color = MeshBorderSubtle)
                        Text(
                            text = "TUN Interface MTU",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1280, 1420, 1500).forEach { mtu ->
                                FilterChip(
                                    selected = uiState.settings.mtuSize == mtu,
                                    onClick = { onSelectMtu(mtu) },
                                    label = { Text("$mtu B") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                                        selectedLabelColor = NeonCyan
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Transport Architecture Info
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MeshSurfaceElevated),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "P2P Protocol Integration Blueprint",
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonCyan
                        )
                        Text(
                            text = "• Signaling & NAT Traversal: WebRTC ICE (STUN/TURN) + QR SDP tokens\n" +
                                "• Tunnel Transport: Libp2p QUIC streams / WireGuard AEAD over TUN fd\n" +
                                "• OS Integration: Android VpnService (10.88.0.0/24) + Foreground Service",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MeshObsidian,
                checkedTrackColor = CyberGreen
            )
        )
    }
}
