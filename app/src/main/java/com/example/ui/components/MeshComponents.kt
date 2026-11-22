package com.example.ui.components

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.ConnectionStatus
import com.example.model.DiscoveredHost
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.MeshBorderSubtle
import com.example.ui.theme.MeshObsidian
import com.example.ui.theme.MeshSurfaceElevated
import com.example.ui.theme.MeshSurfaceGlass
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.TextMuted
import kotlin.math.abs

@Composable
fun MeshStatusPill(
    status: ConnectionStatus,
    modifier: Modifier = Modifier
) {
    val (label, targetColor) = when (status) {
        ConnectionStatus.TUNNEL_ACTIVE -> "TUNNEL ACTIVE" to CyberGreen
        ConnectionStatus.HOSTING_ACTIVE -> "HOSTING MESH" to NeonCyan
        ConnectionStatus.HANDSHAKING -> "HANDSHAKING" to SignalAmber
        ConnectionStatus.DISCOVERING -> "SCANNING MESH" to NeonCyan
        ConnectionStatus.ERROR -> "VPN REQUIRED" to AlertCoral
        ConnectionStatus.DISCONNECTED -> "STANDBY" to TextMuted
    }

    val color by animateColorAsState(targetValue = targetColor, label = "statusColor")
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val isLive = status == ConnectionStatus.TUNNEL_ACTIVE ||
        status == ConnectionStatus.HOSTING_ACTIVE ||
        status == ConnectionStatus.HANDSHAKING ||
        status == ConnectionStatus.DISCOVERING

    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isLive) color.copy(alpha = pulseAlpha) else color)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SignalBarsIndicator(
    signalPercent: Int,
    latencyMs: Int,
    modifier: Modifier = Modifier
) {
    val barColor = when {
        signalPercent >= 85 -> CyberGreen
        signalPercent >= 65 -> NeonCyan
        else -> SignalAmber
    }
    val activeBars = when {
        signalPercent >= 85 -> 4
        signalPercent >= 70 -> 3
        signalPercent >= 50 -> 2
        else -> 1
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(2.5.dp)
        ) {
            for (i in 1..4) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height((6 + i * 4).dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (i <= activeBars) barColor else MeshBorderSubtle
                        )
                )
            }
        }
        Text(
            text = "${signalPercent}% • ${latencyMs}ms",
            style = MaterialTheme.typography.labelSmall,
            color = barColor
        )
    }
}

@Composable
fun LiveThroughputChart(
    historyPoints: List<Pair<Float, Float>>,
    modifier: Modifier = Modifier
) {
    val safePoints = if (historyPoints.size < 2) listOf(0f to 0f, 0f to 0f) else historyPoints
    val maxVal = remember(safePoints) {
        maxOf(
            10f,
            safePoints.maxOf { maxOf(it.first, it.second) } * 1.25f
        )
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(118.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MeshObsidian.copy(alpha = 0.72f))
            .border(1.dp, MeshBorderSubtle, RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        val w = size.width
        val h = size.height
        val stepX = w / (safePoints.size - 1).coerceAtLeast(1)

        // Horizontal dashed telemetry gridlines
        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        for (i in 1..3) {
            val y = h * (i / 4f)
            drawLine(
                color = MeshBorderSubtle.copy(alpha = 0.7f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dashEffect
            )
        }

        // Download Path (Neon Cyan)
        val downPath = Path()
        val downFill = Path()
        safePoints.forEachIndexed { idx, (_, down) ->
            val x = idx * stepX
            val y = h - ((down / maxVal).coerceIn(0f, 1f) * (h - 6.dp.toPx()))
            if (idx == 0) {
                downPath.moveTo(x, y)
                downFill.moveTo(x, h)
                downFill.lineTo(x, y)
            } else {
                downPath.lineTo(x, y)
                downFill.lineTo(x, y)
            }
        }
        downFill.lineTo(w, h)
        downFill.close()

        drawPath(
            path = downFill,
            brush = Brush.verticalGradient(
                colors = listOf(NeonCyan.copy(alpha = 0.25f), Color.Transparent)
            )
        )
        drawPath(
            path = downPath,
            color = NeonCyan,
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Upload Path (Cyber Green)
        val upPath = Path()
        safePoints.forEachIndexed { idx, (up, _) ->
            val x = idx * stepX
            val y = h - ((up / maxVal).coerceIn(0f, 1f) * (h - 6.dp.toPx()))
            if (idx == 0) upPath.moveTo(x, y) else upPath.lineTo(x, y)
        }
        drawPath(
            path = upPath,
            color = CyberGreen,
            style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QrScannerDialog(
    availableHosts: List<DiscoveredHost>,
    onDismiss: () -> Unit,
    onTokenScanned: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraError by remember { mutableStateOf(false) }
    var manualToken by remember {
        mutableStateOf(availableHosts.firstOrNull()?.qrSessionToken ?: "p2pmesh://host/QmX9a7vF2bK8pL4mN")
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MeshSurfaceElevated),
            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = "QR Scanner",
                            tint = NeonCyan
                        )
                        Text(
                            text = "Scan Host QR",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close scanner"
                        )
                    }
                }

                // CameraX Preview Box with Neon Targeting Reticle
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MeshObsidian)
                        .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasCameraPermission && !cameraError) {
                        val previewView = remember { PreviewView(context) }
                        DisposableEffect(lifecycleOwner) {
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                            val executor = ContextCompat.getMainExecutor(context)
                            cameraProviderFuture.addListener({
                                try {
                                    val cameraProvider = cameraProviderFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = previewView.surfaceProvider
                                    }
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview
                                    )
                                } catch (e: Exception) {
                                    Log.w("QrScannerDialog", "CameraX preview unavailable", e)
                                    cameraError = true
                                }
                            }, executor)
                            onDispose {
                                try {
                                    cameraProviderFuture.get().unbindAll()
                                } catch (_: Exception) {
                                }
                            }
                        }

                        AndroidView(
                            factory = { previewView },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VideocamOff,
                                contentDescription = "Camera unavailable",
                                tint = TextMuted,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = if (!hasCameraPermission) {
                                    "Camera permission needed for optical QR scanning."
                                } else {
                                    "Camera sensor unavailable in this environment."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                            if (!hasCameraPermission) {
                                OutlinedButton(
                                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }
                                ) {
                                    Text("Grant Camera Access")
                                }
                            }
                        }
                    }

                    // Targeting corners overlay
                    Canvas(modifier = Modifier.fillMaxSize().padding(28.dp)) {
                        val cornerLen = 22.dp.toPx()
                        val stroke = 3.dp.toPx()
                        // Top-left
                        drawLine(NeonCyan, Offset(0f, 0f), Offset(cornerLen, 0f), stroke)
                        drawLine(NeonCyan, Offset(0f, 0f), Offset(0f, cornerLen), stroke)
                        // Top-right
                        drawLine(NeonCyan, Offset(size.width, 0f), Offset(size.width - cornerLen, 0f), stroke)
                        drawLine(NeonCyan, Offset(size.width, 0f), Offset(size.width, cornerLen), stroke)
                        // Bottom-left
                        drawLine(CyberGreen, Offset(0f, size.height), Offset(cornerLen, size.height), stroke)
                        drawLine(CyberGreen, Offset(0f, size.height), Offset(0f, size.height - cornerLen), stroke)
                        // Bottom-right
                        drawLine(CyberGreen, Offset(size.width, size.height), Offset(size.width - cornerLen, size.height), stroke)
                        drawLine(CyberGreen, Offset(size.width, size.height), Offset(size.width, size.height - cornerLen), stroke)
                    }
                }

                Text(
                    text = "Quick-pair with detected mesh session token:",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableHosts.take(3).forEach { host ->
                        AssistChip(
                            onClick = { manualToken = host.qrSessionToken },
                            label = {
                                Text(
                                    text = host.name,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = MeshSurfaceGlass,
                                labelColor = NeonCyan
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = manualToken,
                    onValueChange = { manualToken = it },
                    label = { Text("P2P Session URI") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("qr_token_input")
                )

                Button(
                    onClick = { onTokenScanned(manualToken) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pair_qr_token_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = MeshObsidian
                    )
                ) {
                    Text(
                        text = "Pair & Connect Tunnel",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun HostQrSessionDialog(
    hostAlias: String,
    sessionToken: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MeshSurfaceElevated),
            border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            imageVector = Icons.Rounded.QrCode2,
                            contentDescription = "Host Session QR",
                            tint = CyberGreen
                        )
                        Text(
                            text = "Host Session QR",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close QR dialog")
                    }
                }

                // Deterministic high-contrast matrix QR graphic drawn via Compose Canvas
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFEAF4F4),
                    modifier = Modifier.size(188.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                        val grid = 15
                        val cell = size.width / grid
                        val seed = sessionToken.hashCode()
                        for (r in 0 until grid) {
                            for (c in 0 until grid) {
                                val inTopLeft = r < 4 && c < 4
                                val inTopRight = r < 4 && c >= grid - 4
                                val inBottomLeft = r >= grid - 4 && c < 4
                                val isFinder = inTopLeft || inTopRight || inBottomLeft
                                val filled = if (isFinder) {
                                    val lr = if (r >= grid - 4) r - (grid - 4) else r
                                    val lc = if (c >= grid - 4) c - (grid - 4) else c
                                    lr == 0 || lr == 3 || lc == 0 || lc == 3 || (lr in 1..2 && lc in 1..2)
                                } else {
                                    abs((seed * 31 + r * 17 + c * 13)) % 3 != 0
                                }
                                if (filled) {
                                    drawRoundRect(
                                        color = MeshObsidian,
                                        topLeft = Offset(c * cell, r * cell),
                                        size = Size(cell * 0.88f, cell * 0.88f),
                                        cornerRadius = CornerRadius(2f, 2f)
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = hostAlias,
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberGreen
                )

                Surface(
                    color = MeshObsidian,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MeshBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = sessionToken,
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("P2P Mesh Session", sessionToken))
                        copied = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.CheckCircle else Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = if (copied) CyberGreen else NeonCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (copied) "Token Copied" else "Copy Session URI")
                }
            }
        }
    }
}
