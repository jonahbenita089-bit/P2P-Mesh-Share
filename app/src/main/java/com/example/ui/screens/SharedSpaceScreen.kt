package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.MediaType
import com.example.model.MeshUiState
import com.example.model.NodeRole
import com.example.model.SharedMediaItem
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.ElectricAzure
import com.example.ui.theme.MeshBorderSubtle
import com.example.ui.theme.MeshObsidian
import com.example.ui.theme.MeshSurfaceElevated
import com.example.ui.theme.MeshSurfaceGlass
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted

@Composable
fun SharedSpaceScreen(
    uiState: MeshUiState,
    onFilterChange: (MediaType?) -> Unit,
    onAddLocalMedia: (List<Uri>, MediaType?) -> Unit,
    onRemoveMedia: (String) -> Unit,
    onDownloadMedia: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var previewItem by remember { mutableStateOf<SharedMediaItem?>(null) }

    val visualMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onAddLocalMedia(uris, null)
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onAddLocalMedia(uris, MediaType.AUDIO)
        }
    }

    val filteredItems = remember(uiState.sharedMedia, uiState.mediaFilter) {
        val filter = uiState.mediaFilter
        if (filter == null) uiState.sharedMedia else uiState.sharedMedia.filter { it.type == filter }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderCopy,
                            contentDescription = "Shared Space",
                            tint = NeonCyan
                        )
                        Text(
                            text = stringResource(R.string.nav_shared_space),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Text(
                        text = if (uiState.role == NodeRole.HOST) {
                            stringResource(R.string.shared_space_host_subtitle)
                        } else {
                            stringResource(R.string.shared_space_peer_subtitle)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            if (uiState.role == NodeRole.HOST) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                visualMediaPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("add_visual_media_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                contentColor = MeshObsidian
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Photos / Video",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = { audioPicker.launch(arrayOf("audio/*")) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("add_audio_media_button"),
                            border = BorderStroke(1.dp, CyberGreen.copy(alpha = 0.6f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AudioFile,
                                contentDescription = null,
                                tint = CyberGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.add_audio_media),
                                color = CyberGreen,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = uiState.mediaFilter == null,
                            onClick = { onFilterChange(null) },
                            label = { Text("All (${uiState.sharedMedia.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                                selectedLabelColor = NeonCyan
                            )
                        )
                    }
                    items(MediaType.entries) { mediaType ->
                        val count = uiState.sharedMedia.count { it.type == mediaType }
                        FilterChip(
                            selected = uiState.mediaFilter == mediaType,
                            onClick = { onFilterChange(mediaType) },
                            label = { Text("${mediaType.label} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberGreen.copy(alpha = 0.18f),
                                selectedLabelColor = CyberGreen
                            )
                        )
                    }
                }
            }

            if (filteredItems.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MeshSurfaceElevated),
                        border = BorderStroke(1.dp, MeshBorderSubtle)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderCopy,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "No media in this category yet",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (uiState.role == NodeRole.HOST) {
                                    "Tap Photos / Video or Add MP3 Audio above to broadcast files."
                                } else {
                                    "Waiting for the Host node to broadcast files over the mesh."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    SharedMediaCard(
                        item = item,
                        isHost = uiState.role == NodeRole.HOST,
                        canDownload = uiState.peerHasDownloadPermission,
                        onPreview = { previewItem = item },
                        onRemove = { onRemoveMedia(item.id) },
                        onDownload = { onDownloadMedia(item.id) }
                    )
                }
            }
        }
    }

    previewItem?.let { item ->
        MediaPreviewDialog(
            item = item,
            onDismiss = { previewItem = null }
        )
    }
}

@Composable
private fun SharedMediaCard(
    item: SharedMediaItem,
    isHost: Boolean,
    canDownload: Boolean,
    onPreview: () -> Unit,
    onRemove: () -> Unit,
    onDownload: () -> Unit
) {
    val context = LocalContext.current
    val typeColor = when (item.type) {
        MediaType.PHOTO -> NeonCyan
        MediaType.VIDEO -> ElectricAzure
        MediaType.AUDIO -> CyberGreen
    }
    val typeIcon = when (item.type) {
        MediaType.PHOTO -> Icons.Rounded.Image
        MediaType.VIDEO -> Icons.Rounded.Videocam
        MediaType.AUDIO -> Icons.Rounded.MusicNote
    }

    Card(
        onClick = onPreview,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("media_card_${item.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MeshSurfaceElevated),
        border = BorderStroke(1.dp, MeshBorderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Coil Image/Video/Audio artwork thumbnail
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MeshSurfaceGlass),
                    contentAlignment = Alignment.Center
                ) {
                    val modelData: Any? = item.drawableRes ?: item.contentUri
                    if (modelData != null && (item.type != MediaType.AUDIO || item.drawableRes != null)) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(modelData)
                                .crossfade(true)
                                .build(),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = typeIcon,
                            contentDescription = item.type.label,
                            tint = typeColor,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    if (item.type == MediaType.VIDEO) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MeshObsidian.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircleOutline,
                                contentDescription = "Video",
                                tint = NeonCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = typeColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = item.type.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = typeColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        item.durationLabel?.let { dur ->
                            Text(
                                text = dur,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }

                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${item.fileSizeLabel} • Host: ${item.sharedByHost} • ${item.timestampLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isHost) {
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.testTag("remove_media_button_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Remove from broadcast",
                            tint = AlertCoral
                        )
                    }
                } else {
                    when {
                        item.isDownloaded -> {
                            Surface(
                                color = CyberGreen.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Downloaded",
                                        tint = CyberGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.saved_locally),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberGreen
                                    )
                                }
                            }
                        }
                        !canDownload -> {
                            Surface(
                                color = AlertCoral.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Block,
                                        contentDescription = "Downloads blocked",
                                        tint = AlertCoral,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Blocked",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AlertCoral
                                    )
                                }
                            }
                        }
                        else -> {
                            Button(
                                onClick = onDownload,
                                enabled = item.downloadProgress == null,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("download_media_button_${item.id}"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonCyan,
                                    contentColor = MeshObsidian
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = "Download ${item.title}",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (item.downloadProgress != null) "Syncing" else "Save",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            item.downloadProgress?.let { progress ->
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50)),
                    color = NeonCyan,
                    trackColor = MeshSurfaceGlass
                )
            }
        }
    }
}

@Composable
private fun MediaPreviewDialog(
    item: SharedMediaItem,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MeshSurfaceElevated),
            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.type.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonCyan
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close preview")
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MeshObsidian),
                    contentAlignment = Alignment.Center
                ) {
                    val modelData: Any? = item.drawableRes ?: item.contentUri
                    if (modelData != null && (item.type != MediaType.AUDIO || item.drawableRes != null)) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(modelData)
                                .crossfade(true)
                                .build(),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = "Audio track",
                            tint = CyberGreen,
                            modifier = Modifier.size(56.dp)
                        )
                    }
                }

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Size: ${item.fileSizeLabel} • MIME: ${item.mimeType} • Streamed via P2P DataChannel",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }
}
