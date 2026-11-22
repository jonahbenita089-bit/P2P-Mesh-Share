package com.example.model

import androidx.annotation.DrawableRes

enum class NodeRole {
    UNSELECTED,
    HOST,
    PEER
}

enum class ConnectionStatus {
    DISCONNECTED,
    DISCOVERING,
    HANDSHAKING,
    TUNNEL_ACTIVE,
    HOSTING_ACTIVE,
    ERROR
}

enum class MediaType(val label: String) {
    PHOTO("Photo"),
    VIDEO("Video"),
    AUDIO("MP3 Audio")
}

data class DiscoveredHost(
    val id: String,
    val name: String,
    val nodeFingerprint: String,
    val endpointRegion: String,
    val signalStrengthPercent: Int,
    val latencyMs: Int,
    val bandwidthMbps: Float,
    val activePeersCount: Int,
    val maxPeers: Int,
    val isSharingInternet: Boolean,
    val sharedMediaCount: Int,
    val protocolVersion: String,
    val qrSessionToken: String
)

data class ConnectedPeer(
    val peerId: String,
    val alias: String,
    val deviceModel: String,
    val ipTunnelAddress: String,
    val connectedDurationSec: Long,
    val allowInternetAccess: Boolean,
    val allowMediaDownloads: Boolean,
    val uploadKbps: Float,
    val downloadKbps: Float,
    val bytesTransferredMb: Float,
    val signalQuality: Int
)

data class SharedMediaItem(
    val id: String,
    val title: String,
    val type: MediaType,
    val fileSizeLabel: String,
    val durationLabel: String? = null,
    val mimeType: String,
    @DrawableRes val drawableRes: Int? = null,
    val contentUri: String? = null,
    val sharedByHost: String,
    val timestampLabel: String,
    val isDownloaded: Boolean = false,
    val downloadProgress: Float? = null
)

data class NetworkTelemetry(
    val totalUploadMbps: Float = 0f,
    val totalDownloadMbps: Float = 0f,
    val historyPoints: List<Pair<Float, Float>> = List(20) { 0f to 0f },
    val packetLossPercent: Float = 0.0f,
    val encryptedPacketsCount: Long = 0L,
    val activeTunnelRoute: String = "Standby (No active tunnel)"
)

data class MeshSettings(
    val localNodeAlias: String = "Node-Android-7X",
    val localPeerId: String = "12D3KooWQp8mRz4vN7xK2bL9eT5wJ1cH6yF3sA8dM",
    val autoReconnect: Boolean = true,
    val killSwitchEnabled: Boolean = true,
    val dnsOverMesh: Boolean = true,
    val mtuSize: Int = 1420
)

data class MeshUiState(
    val role: NodeRole = NodeRole.UNSELECTED,
    val connectionStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val isHostSharingInternet: Boolean = false,
    val hostSessionToken: String = "p2pmesh://host/12D3KooWQp8mRz4vN7?ice=turn:relay.mesh&wg=v2",
    val discoveredHosts: List<DiscoveredHost> = emptyList(),
    val selectedHost: DiscoveredHost? = null,
    val activePeers: List<ConnectedPeer> = emptyList(),
    val sharedMedia: List<SharedMediaItem> = emptyList(),
    val mediaFilter: MediaType? = null,
    val telemetry: NetworkTelemetry = NetworkTelemetry(),
    val settings: MeshSettings = MeshSettings(),
    val peerHasInternetPermission: Boolean = true,
    val peerHasDownloadPermission: Boolean = true,
    val isScanningHosts: Boolean = false,
    val isVpnServiceActive: Boolean = false,
    val statusMessage: String? = null
)
