package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.net.VpnService
import android.os.Build
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.model.ConnectedPeer
import com.example.model.ConnectionStatus
import com.example.model.DiscoveredHost
import com.example.model.MediaType
import com.example.model.MeshSettings
import com.example.model.MeshUiState
import com.example.model.NetworkTelemetry
import com.example.model.NodeRole
import com.example.model.SharedMediaItem
import com.example.service.MeshVpnService
import com.example.service.TunnelRuntimeRegistry
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.max
import kotlin.random.Random

/**
 * Primary MVVM ViewModel managing decentralized P2P Mesh state, discovery,
 * media broadcasting, Admin peer permissions, and native [MeshVpnService] orchestration.
 *
 * NOTE ON REAL P2P TRANSPORT:
 * The coroutine loops in this ViewModel simulate peer discovery, handshake states,
 * and live throughput telemetry. In production, swap those simulation blocks with:
 *  - Libp2p DHT / mDNS + Relay Circuit v2 for peer discovery & PeerID routing
 *  - WebRTC `PeerConnectionFactory` + `RTCDataChannel` for NAT-traversed media & packet streams
 *  - WireGuard `Tunnel` keys exchanged via the QR session token
 */
class MeshViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<MeshUiState> = _uiState.asStateFlow()

    private var telemetryJob: Job? = null
    private var pendingVpnStartAction: (() -> Unit)? = null

    init {
        observeVpnRuntime()
        startLiveTelemetryEngine()
    }

    private fun observeVpnRuntime() {
        viewModelScope.launch {
            TunnelRuntimeRegistry.status.collect { runtime ->
                _uiState.update { state ->
                    state.copy(isVpnServiceActive = runtime.isRunning)
                }
            }
        }
    }

    /**
     * Simulates real-time P2P throughput, peer durations, and packet counters via Coroutines.
     * Replace with live callbacks from WebRTC `RTCStatsReport` or WireGuard `Statistics`.
     */
    private fun startLiveTelemetryEngine() {
        telemetryJob?.cancel()
        telemetryJob = viewModelScope.launch {
            while (isActive) {
                delay(1200L)
                _uiState.update { state ->
                    val isTunnelLive = state.connectionStatus == ConnectionStatus.TUNNEL_ACTIVE ||
                        (state.role == NodeRole.HOST && state.isHostSharingInternet)

                    if (!isTunnelLive) {
                        val idleHistory = (state.telemetry.historyPoints.drop(1) + (0.05f to 0.05f))
                        state.copy(
                            telemetry = state.telemetry.copy(
                                totalUploadMbps = 0f,
                                totalDownloadMbps = 0f,
                                historyPoints = idleHistory,
                                packetLossPercent = 0f
                            )
                        )
                    } else if (state.role == NodeRole.HOST) {
                        val updatedPeers = state.activePeers.map { peer ->
                            val rx = if (peer.allowInternetAccess) Random.nextFloat() * 6.5f + 1.4f else 0.02f
                            val tx = if (peer.allowInternetAccess) Random.nextFloat() * 14.2f + 3.1f else 0.04f
                            peer.copy(
                                connectedDurationSec = peer.connectedDurationSec + 1L,
                                uploadKbps = rx * 1000f,
                                downloadKbps = tx * 1000f,
                                bytesTransferredMb = peer.bytesTransferredMb + ((rx + tx) / 8f)
                            )
                        }
                        val aggUp = updatedPeers.sumOf { it.uploadKbps.toDouble() }.toFloat() / 1000f
                        val aggDown = updatedPeers.sumOf { it.downloadKbps.toDouble() }.toFloat() / 1000f
                        val nextHistory = state.telemetry.historyPoints.drop(1) + (aggUp to aggDown)

                        state.copy(
                            activePeers = updatedPeers,
                            telemetry = state.telemetry.copy(
                                totalUploadMbps = aggUp,
                                totalDownloadMbps = aggDown,
                                historyPoints = nextHistory,
                                packetLossPercent = (Random.nextFloat() * 0.4f),
                                encryptedPacketsCount = state.telemetry.encryptedPacketsCount + Random.nextLong(90, 340),
                                activeTunnelRoute = "Host Exit Gateway (${updatedPeers.size} peers) • 10.88.0.1/24"
                            )
                        )
                    } else {
                        val hostBw = state.selectedHost?.bandwidthMbps ?: 38f
                        val downMbps = if (state.peerHasInternetPermission) {
                            (hostBw * (0.45f + Random.nextFloat() * 0.35f))
                        } else {
                            0f
                        }
                        val upMbps = if (state.peerHasInternetPermission) {
                            (downMbps * (0.28f + Random.nextFloat() * 0.14f))
                        } else {
                            0f
                        }
                        val nextHistory = state.telemetry.historyPoints.drop(1) + (upMbps to downMbps)
                        val hostName = state.selectedHost?.name ?: "Mesh-Host"

                        state.copy(
                            telemetry = state.telemetry.copy(
                                totalUploadMbps = upMbps,
                                totalDownloadMbps = downMbps,
                                historyPoints = nextHistory,
                                packetLossPercent = Random.nextFloat() * 0.35f,
                                encryptedPacketsCount = state.telemetry.encryptedPacketsCount + Random.nextLong(60, 260),
                                activeTunnelRoute = "10.88.0.2/24 -> $hostName (${state.selectedHost?.endpointRegion ?: "P2P Relay"})"
                            )
                        )
                    }
                }
            }
        }
    }

    fun selectRole(role: NodeRole) {
        if (role == _uiState.value.role) return
        stopVpnService()
        _uiState.update { state ->
            state.copy(
                role = role,
                connectionStatus = if (role == NodeRole.HOST && state.isHostSharingInternet) {
                    ConnectionStatus.HOSTING_ACTIVE
                } else {
                    ConnectionStatus.DISCONNECTED
                },
                statusMessage = when (role) {
                    NodeRole.HOST -> "Switched to Host Node mode. Ready to share internet & media."
                    NodeRole.PEER -> "Switched to Peer Client mode. Discover a Host or scan QR."
                    NodeRole.UNSELECTED -> null
                }
            )
        }
    }

    fun refreshHostDiscovery() {
        if (_uiState.value.isScanningHosts) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isScanningHosts = true,
                    connectionStatus = if (it.connectionStatus == ConnectionStatus.DISCONNECTED) {
                        ConnectionStatus.DISCOVERING
                    } else {
                        it.connectionStatus
                    }
                )
            }
            // Simulate Libp2p Kademlia DHT + WebRTC ICE host announcement query
            delay(1100L)
            _uiState.update { state ->
                val jitteredHosts = state.discoveredHosts.map { host ->
                    val deltaSig = (-5..6).random()
                    val deltaLat = (-4..5).random()
                    host.copy(
                        signalStrengthPercent = (host.signalStrengthPercent + deltaSig).coerceIn(48, 99),
                        latencyMs = max(9, host.latencyMs + deltaLat)
                    )
                }.sortedByDescending { it.signalStrengthPercent }

                state.copy(
                    isScanningHosts = false,
                    discoveredHosts = jitteredHosts,
                    connectionStatus = if (state.connectionStatus == ConnectionStatus.DISCOVERING) {
                        ConnectionStatus.DISCONNECTED
                    } else {
                        state.connectionStatus
                    },
                    statusMessage = "Mesh scan complete: ${jitteredHosts.size} active exit Hosts found."
                )
            }
        }
    }

    fun selectHost(host: DiscoveredHost) {
        _uiState.update {
            it.copy(
                selectedHost = host,
                statusMessage = "Selected ${host.name} (${host.latencyMs}ms). Tap Connect to Internet to tunnel."
            )
        }
    }

    fun connectViaQrToken(token: String, onRequestVpnConsent: (Intent) -> Unit) {
        val trimmed = token.trim()
        val matchedHost = _uiState.value.discoveredHosts.find {
            it.qrSessionToken.equals(trimmed, ignoreCase = true) ||
                trimmed.contains(it.nodeFingerprint, ignoreCase = true) ||
                trimmed.contains(it.id, ignoreCase = true)
        } ?: DiscoveredHost(
            id = "host-qr-${UUID.randomUUID().toString().take(4)}",
            name = "QR-Paired-Node",
            nodeFingerprint = "QmQR${Random.nextInt(1000, 9999)}z9X",
            endpointRegion = "Direct WebRTC ICE",
            signalStrengthPercent = 96,
            latencyMs = 16,
            bandwidthMbps = 74.5f,
            activePeersCount = 1,
            maxPeers = 8,
            isSharingInternet = true,
            sharedMediaCount = _uiState.value.sharedMedia.size,
            protocolVersion = "WebRTC/ICE + WireGuard-v2",
            qrSessionToken = trimmed.ifEmpty { "p2pmesh://host/qr-direct" }
        )

        _uiState.update { state ->
            val updatedList = if (state.discoveredHosts.any { it.id == matchedHost.id }) {
                state.discoveredHosts
            } else {
                listOf(matchedHost) + state.discoveredHosts
            }
            state.copy(
                role = NodeRole.PEER,
                discoveredHosts = updatedList,
                selectedHost = matchedHost,
                statusMessage = "QR Session verified for ${matchedHost.name}. Initiating VPN handshake..."
            )
        }
        togglePeerInternetConnection(onRequestVpnConsent = onRequestVpnConsent)
    }

    fun togglePeerInternetConnection(onRequestVpnConsent: (Intent) -> Unit) {
        val currentState = _uiState.value
        if (currentState.connectionStatus == ConnectionStatus.TUNNEL_ACTIVE ||
            currentState.connectionStatus == ConnectionStatus.HANDSHAKING
        ) {
            disconnectPeerTunnel()
            return
        }

        val targetHost = currentState.selectedHost ?: currentState.discoveredHosts.firstOrNull()
        if (targetHost == null) {
            _uiState.update { it.copy(statusMessage = "No Host available. Run Mesh Scan or scan a QR code.") }
            return
        }

        val startBlock = {
            viewModelScope.launch {
                _uiState.update {
                    it.copy(
                        selectedHost = targetHost,
                        connectionStatus = ConnectionStatus.HANDSHAKING,
                        statusMessage = "Negotiating WebRTC ICE + WireGuard keys with ${targetHost.name}..."
                    )
                }
                delay(900L)
                startPeerVpnService(targetHost.name)
                _uiState.update {
                    it.copy(
                        connectionStatus = ConnectionStatus.TUNNEL_ACTIVE,
                        statusMessage = "Tunnel active via ${targetHost.name} (10.88.0.2/24)"
                    )
                }
            }
            Unit
        }

        val prepareIntent = VpnService.prepare(getApplication())
        if (prepareIntent != null) {
            pendingVpnStartAction = startBlock
            onRequestVpnConsent(prepareIntent)
        } else {
            startBlock()
        }
    }

    fun disconnectPeerTunnel() {
        stopVpnService()
        _uiState.update {
            it.copy(
                connectionStatus = ConnectionStatus.DISCONNECTED,
                statusMessage = "P2P VPN tunnel disconnected."
            )
        }
    }

    fun toggleHostShareInternet(enabled: Boolean, onRequestVpnConsent: (Intent) -> Unit) {
        if (!enabled) {
            stopVpnService()
            _uiState.update {
                it.copy(
                    isHostSharingInternet = false,
                    connectionStatus = ConnectionStatus.DISCONNECTED,
                    statusMessage = "Internet sharing disabled. Host tunnel closed."
                )
            }
            return
        }

        val startHostBlock = {
            startHostVpnService(_uiState.value.activePeers.size)
            _uiState.update {
                it.copy(
                    isHostSharingInternet = true,
                    connectionStatus = ConnectionStatus.HOSTING_ACTIVE,
                    statusMessage = "Host Gateway live! Sharing internet across ${_uiState.value.activePeers.size} peers."
                )
            }
        }

        val prepareIntent = VpnService.prepare(getApplication())
        if (prepareIntent != null) {
            pendingVpnStartAction = startHostBlock
            onRequestVpnConsent(prepareIntent)
        } else {
            startHostBlock()
        }
    }

    fun onVpnConsentResult(granted: Boolean) {
        val action = pendingVpnStartAction
        pendingVpnStartAction = null
        if (granted) {
            action?.invoke()
        } else {
            _uiState.update {
                it.copy(
                    connectionStatus = ConnectionStatus.ERROR,
                    isHostSharingInternet = false,
                    statusMessage = "Android VPN permission is required to establish the P2P tunnel."
                )
            }
        }
    }

    // =========================================================================
    // Host Network Admin Controls
    // =========================================================================

    fun togglePeerInternetAccess(peerId: String, allow: Boolean) {
        _uiState.update { state ->
            val updated = state.activePeers.map { peer ->
                if (peer.peerId == peerId) peer.copy(allowInternetAccess = allow) else peer
            }
            state.copy(
                activePeers = updated,
                statusMessage = "${if (allow) "Granted" else "Blocked"} internet routing for $peerId"
            )
        }
    }

    fun togglePeerMediaDownloads(peerId: String, allow: Boolean) {
        _uiState.update { state ->
            val updated = state.activePeers.map { peer ->
                if (peer.peerId == peerId) peer.copy(allowMediaDownloads = allow) else peer
            }
            state.copy(
                activePeers = updated,
                statusMessage = "${if (allow) "Enabled" else "Restricted"} media downloads for $peerId"
            )
        }
    }

    fun kickPeer(peerId: String) {
        _uiState.update { state ->
            val target = state.activePeers.find { it.peerId == peerId }
            val remaining = state.activePeers.filterNot { it.peerId == peerId }
            state.copy(
                activePeers = remaining,
                statusMessage = "Disconnected ${target?.alias ?: peerId} from the mesh session."
            )
        }
    }

    fun simulateIncomingPeer() {
        val randomNum = Random.nextInt(100, 999)
        val newPeer = ConnectedPeer(
            peerId = "12D3KooWPeer${randomNum}xQ",
            alias = "Field-Node-$randomNum",
            deviceModel = listOf("Pixel 9 Pro", "Galaxy S25", "Nothing Phone (3)", "OnePlus 13").random(),
            ipTunnelAddress = "10.88.0.${_uiState.value.activePeers.size + 10}",
            connectedDurationSec = 1L,
            allowInternetAccess = true,
            allowMediaDownloads = true,
            uploadKbps = 450f,
            downloadKbps = 1800f,
            bytesTransferredMb = 0.4f,
            signalQuality = (75..98).random()
        )
        _uiState.update { state ->
            state.copy(
                activePeers = listOf(newPeer) + state.activePeers,
                statusMessage = "${newPeer.alias} joined the mesh via WebRTC ICE."
            )
        }
    }

    // =========================================================================
    // Shared Space (Media Broadcasting & Peer Downloads)
    // =========================================================================

    fun setMediaFilter(filter: MediaType?) {
        _uiState.update { it.copy(mediaFilter = filter) }
    }

    fun addLocalMediaFromUris(uris: List<Uri>, forcedType: MediaType? = null) {
        if (uris.isEmpty()) return
        val app = getApplication<Application>()
        val cr = app.contentResolver

        val newItems = uris.mapIndexed { idx, uri ->
            try {
                cr.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
                // Photo Picker URIs may be temporary grants without persistable flag
            }

            val detectedMime = cr.getType(uri) ?: when (forcedType) {
                MediaType.AUDIO -> "audio/mpeg"
                MediaType.VIDEO -> "video/mp4"
                else -> "image/jpeg"
            }

            val resolvedType = forcedType ?: when {
                detectedMime.startsWith("video/") -> MediaType.VIDEO
                detectedMime.startsWith("audio/") -> MediaType.AUDIO
                else -> MediaType.PHOTO
            }

            var displayName = "Mesh_Media_${System.currentTimeMillis() % 10000}_$idx"
            var sizeBytes = 0L
            cr.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex >= 0) displayName = cursor.getString(nameIndex) ?: displayName
                    if (sizeIndex >= 0) sizeBytes = cursor.getLong(sizeIndex)
                }
            }

            val sizeLabel = if (sizeBytes > 0L) {
                val mb = sizeBytes / (1024f * 1024f)
                if (mb >= 1f) String.format("%.1f MB", mb) else "${max(1, (sizeBytes / 1024).toInt())} KB"
            } else {
                when (resolvedType) {
                    MediaType.PHOTO -> "3.4 MB"
                    MediaType.VIDEO -> "28.6 MB"
                    MediaType.AUDIO -> "7.2 MB"
                }
            }

            SharedMediaItem(
                id = "media-${UUID.randomUUID().toString().take(8)}",
                title = displayName,
                type = resolvedType,
                fileSizeLabel = sizeLabel,
                durationLabel = when (resolvedType) {
                    MediaType.VIDEO -> "01:14"
                    MediaType.AUDIO -> "03:48"
                    MediaType.PHOTO -> null
                },
                mimeType = detectedMime,
                contentUri = uri.toString(),
                sharedByHost = _uiState.value.settings.localNodeAlias,
                timestampLabel = "Just now"
            )
        }

        _uiState.update { state ->
            state.copy(
                sharedMedia = newItems + state.sharedMedia,
                statusMessage = "Broadcasted ${newItems.size} file(s) to the P2P Shared Space."
            )
        }
    }

    fun removeSharedMedia(itemId: String) {
        _uiState.update { state ->
            state.copy(
                sharedMedia = state.sharedMedia.filterNot { it.id == itemId },
                statusMessage = "Removed file from Shared Space broadcast."
            )
        }
    }

    fun downloadMediaItem(itemId: String) {
        val state = _uiState.value
        if (!state.peerHasDownloadPermission) {
            _uiState.update {
                it.copy(statusMessage = "Download blocked: Host restricted media transfers for your Peer ID.")
            }
            return
        }

        val target = state.sharedMedia.find { it.id == itemId } ?: return
        if (target.isDownloaded || target.downloadProgress != null) return

        // Simulate chunked Libp2p / WebRTC DataChannel file transfer
        viewModelScope.launch {
            var progress = 0.08f
            while (progress < 1.0f) {
                _uiState.update { current ->
                    current.copy(
                        sharedMedia = current.sharedMedia.map { item ->
                            if (item.id == itemId) item.copy(downloadProgress = progress) else item
                        }
                    )
                }
                delay(180L)
                progress += 0.23f
            }
            _uiState.update { current ->
                current.copy(
                    sharedMedia = current.sharedMedia.map { item ->
                        if (item.id == itemId) {
                            item.copy(downloadProgress = null, isDownloaded = true)
                        } else {
                            item
                        }
                    },
                    statusMessage = "Saved '${target.title}' to local Downloads/P2PMeshShare."
                )
            }
        }
    }

    // =========================================================================
    // Settings & Diagnostics
    // =========================================================================

    fun updateNodeAlias(newAlias: String) {
        if (newAlias.isBlank()) return
        _uiState.update {
            it.copy(
                settings = it.settings.copy(localNodeAlias = newAlias.trim()),
                statusMessage = "Node alias updated to '${newAlias.trim()}'."
            )
        }
    }

    fun updateKillSwitch(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(killSwitchEnabled = enabled)) }
    }

    fun updateDnsOverMesh(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(dnsOverMesh = enabled)) }
    }

    fun updateAutoReconnect(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(autoReconnect = enabled)) }
    }

    fun updateMtuSize(mtu: Int) {
        _uiState.update {
            it.copy(
                settings = it.settings.copy(mtuSize = mtu),
                statusMessage = "Mesh TUN MTU set to $mtu bytes."
            )
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun startPeerVpnService(hostName: String) {
        val app = getApplication<Application>()
        val intent = Intent(app, MeshVpnService::class.java).apply {
            action = MeshVpnService.ACTION_START_PEER
            putExtra(MeshVpnService.EXTRA_HOST_NAME, hostName)
            putExtra(MeshVpnService.EXTRA_MTU, _uiState.value.settings.mtuSize)
        }
        startForegroundServiceCompat(app, intent)
    }

    private fun startHostVpnService(peerCount: Int) {
        val app = getApplication<Application>()
        val intent = Intent(app, MeshVpnService::class.java).apply {
            action = MeshVpnService.ACTION_START_HOST
            putExtra(MeshVpnService.EXTRA_PEER_COUNT, peerCount)
            putExtra(MeshVpnService.EXTRA_MTU, _uiState.value.settings.mtuSize)
        }
        startForegroundServiceCompat(app, intent)
    }

    private fun stopVpnService() {
        val app = getApplication<Application>()
        val intent = Intent(app, MeshVpnService::class.java).apply {
            action = MeshVpnService.ACTION_STOP
        }
        app.startService(intent)
    }

    private fun startForegroundServiceCompat(app: Application, intent: Intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            app.startForegroundService(intent)
        } else {
            app.startService(intent)
        }
    }

    override fun onCleared() {
        telemetryJob?.cancel()
        super.onCleared()
    }

    private fun createInitialState(): MeshUiState {
        val mockHosts = listOf(
            DiscoveredHost(
                id = "host-alpha-01",
                name = "Relay-Zurich-04",
                nodeFingerprint = "QmX9a7vF2bK8pL4mN",
                endpointRegion = "WebRTC TURN • EU-Central",
                signalStrengthPercent = 94,
                latencyMs = 18,
                bandwidthMbps = 86.4f,
                activePeersCount = 3,
                maxPeers = 10,
                isSharingInternet = true,
                sharedMediaCount = 4,
                protocolVersion = "WebRTC/ICE + WireGuard-v2",
                qrSessionToken = "p2pmesh://host/QmX9a7vF2bK8pL4mN?relay=eu-central"
            ),
            DiscoveredHost(
                id = "host-beta-02",
                name = "MeshGate-Tokyo-9",
                nodeFingerprint = "12D3KooWTokyo99zR",
                endpointRegion = "Libp2p QUIC • AP-East",
                signalStrengthPercent = 81,
                latencyMs = 42,
                bandwidthMbps = 54.0f,
                activePeersCount = 5,
                maxPeers = 12,
                isSharingInternet = true,
                sharedMediaCount = 4,
                protocolVersion = "Libp2p-QUIC v1.4",
                qrSessionToken = "p2pmesh://host/12D3KooWTokyo99zR?relay=ap-east"
            ),
            DiscoveredHost(
                id = "host-gamma-03",
                name = "OrbitExit-NYC-2",
                nodeFingerprint = "QmN3rT8wY1uP6cV4j",
                endpointRegion = "WebRTC Direct • US-East",
                signalStrengthPercent = 67,
                latencyMs = 64,
                bandwidthMbps = 32.5f,
                activePeersCount = 2,
                maxPeers = 6,
                isSharingInternet = true,
                sharedMediaCount = 2,
                protocolVersion = "WebRTC/ICE + Noise_XX",
                qrSessionToken = "p2pmesh://host/QmN3rT8wY1uP6cV4j?relay=us-east"
            )
        )

        val mockPeers = listOf(
            ConnectedPeer(
                peerId = "12D3KooW9aP1mX4fK2",
                alias = "Aria-Pixel9",
                deviceModel = "Pixel 9 Pro",
                ipTunnelAddress = "10.88.0.2",
                connectedDurationSec = 1420L,
                allowInternetAccess = true,
                allowMediaDownloads = true,
                uploadKbps = 2400f,
                downloadKbps = 8900f,
                bytesTransferredMb = 312.4f,
                signalQuality = 95
            ),
            ConnectedPeer(
                peerId = "QmZ7vB3nL8qW5rT1y",
                alias = "Kael-Desktop-Linux",
                deviceModel = "Ubuntu Mesh CLI",
                ipTunnelAddress = "10.88.0.3",
                connectedDurationSec = 685L,
                allowInternetAccess = true,
                allowMediaDownloads = false,
                uploadKbps = 1150f,
                downloadKbps = 4200f,
                bytesTransferredMb = 128.7f,
                signalQuality = 84
            ),
            ConnectedPeer(
                peerId = "12D3KooW3cH8jM6pQ9",
                alias = "Sora-Fold6",
                deviceModel = "Galaxy Z Fold6",
                ipTunnelAddress = "10.88.0.4",
                connectedDurationSec = 240L,
                allowInternetAccess = false,
                allowMediaDownloads = true,
                uploadKbps = 120f,
                downloadKbps = 40f,
                bytesTransferredMb = 18.2f,
                signalQuality = 76
            )
        )

        val mockMedia = listOf(
            SharedMediaItem(
                id = "sample-photo-1",
                title = "NeoDistrict_NightRain_RAW.jpg",
                type = MediaType.PHOTO,
                fileSizeLabel = "6.8 MB",
                mimeType = "image/jpeg",
                drawableRes = R.drawable.img_media_cyber_city,
                sharedByHost = "Relay-Zurich-04",
                timestampLabel = "4m ago"
            ),
            SharedMediaItem(
                id = "sample-video-1",
                title = "Core_Fiber_Node_Tour_4K.mp4",
                type = MediaType.VIDEO,
                fileSizeLabel = "44.2 MB",
                durationLabel = "02:18",
                mimeType = "video/mp4",
                drawableRes = R.drawable.img_media_server_rack,
                sharedByHost = "Relay-Zurich-04",
                timestampLabel = "11m ago"
            ),
            SharedMediaItem(
                id = "sample-audio-1",
                title = "Subspace_Telemetry_Mix.mp3",
                type = MediaType.AUDIO,
                fileSizeLabel = "9.4 MB",
                durationLabel = "04:06",
                mimeType = "audio/mpeg",
                drawableRes = R.drawable.img_media_synth_album,
                sharedByHost = "Relay-Zurich-04",
                timestampLabel = "19m ago"
            ),
            SharedMediaItem(
                id = "sample-photo-2",
                title = "Mesh_Topology_Snapshot.jpg",
                type = MediaType.PHOTO,
                fileSizeLabel = "4.1 MB",
                mimeType = "image/jpeg",
                drawableRes = R.drawable.img_mesh_hero,
                sharedByHost = "Relay-Zurich-04",
                timestampLabel = "32m ago"
            )
        )

        return MeshUiState(
            role = NodeRole.UNSELECTED,
            discoveredHosts = mockHosts,
            selectedHost = mockHosts.first(),
            activePeers = mockPeers,
            sharedMedia = mockMedia
        )
    }
}
