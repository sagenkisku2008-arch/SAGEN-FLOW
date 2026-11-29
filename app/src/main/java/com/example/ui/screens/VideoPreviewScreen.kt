package com.example.ui.screens

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.domain.VideoCreation
import com.example.ui.components.GlassStudioCard
import com.example.ui.components.JobStatusBadge
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StudioBackdrop
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MutedPeriwinkle
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureIceWhite
import com.example.ui.theme.SagenGradients
import com.example.ui.viewmodel.MediaTransferState
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun VideoPreviewScreen(
    creation: VideoCreation?,
    backendBaseUrl: String,
    loopPlayback: Boolean,
    mediaTransfer: MediaTransferState,
    onDownload: (VideoCreation) -> Unit,
    onShare: (VideoCreation, (Intent) -> Unit) -> Unit,
    onToggleFavorite: (VideoCreation) -> Unit,
    onToggleSaved: (VideoCreation) -> Unit,
    onDelete: (VideoCreation) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPrepared by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var currentPosMs by remember { mutableIntStateOf(0) }
    var durationMs by remember { mutableIntStateOf(0) }
    var playbackError by remember { mutableStateOf<String?>(null) }

    val resolvedUrl = remember(creation, backendBaseUrl) {
        creation?.resolveVideoUrl(backendBaseUrl)
    }

    LaunchedEffect(isPlaying, isPrepared) {
        while (isPlaying && isPrepared) {
            videoViewRef?.let { view ->
                runCatching {
                    currentPosMs = view.currentPosition
                    if (view.duration > 0) durationMs = view.duration
                }
            }
            delay(250L)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
        }
    }

    StudioBackdrop {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .testTag("video_preview_screen"),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("preview_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(id = R.string.action_back),
                                tint = PureIceWhite,
                            )
                        }
                        Text(
                            text = stringResource(id = R.string.title_video_preview),
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureIceWhite,
                        )
                    }
                    if (creation != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = { onToggleFavorite(creation) },
                                modifier = Modifier.testTag("preview_favorite_button"),
                            ) {
                                Icon(
                                    imageVector = if (creation.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Favorite video",
                                    tint = if (creation.isFavorite) NeonCoral else PureIceWhite,
                                )
                            }
                            IconButton(
                                onClick = { onToggleSaved(creation) },
                                modifier = Modifier.testTag("preview_save_button"),
                            ) {
                                Icon(
                                    imageVector = if (creation.isSavedToCreations) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Save to My Creations",
                                    tint = if (creation.isSavedToCreations) NeonBlue else PureIceWhite,
                                )
                            }
                            IconButton(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier.testTag("preview_delete_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(id = R.string.action_delete),
                                    tint = MutedPeriwinkle,
                                )
                            }
                        }
                    }
                }

                if (creation == null) {
                    GlassStudioCard {
                        Text(
                            text = "This video creation could not be found.",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureIceWhite,
                        )
                    }
                } else {
                    // Video Player Container
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(ObsidianBlack)
                            .border(1.5.dp, SagenGradients.primaryNeon, RoundedCornerShape(22.dp))
                            .testTag("preview_video_player_box"),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (resolvedUrl != null && playbackError == null) {
                            AndroidView(
                                factory = { ctx ->
                                    VideoView(ctx).apply {
                                        videoViewRef = this
                                        setOnPreparedListener { mp ->
                                            mediaPlayerRef = mp
                                            mp.isLooping = loopPlayback
                                            durationMs = mp.duration
                                            isPrepared = true
                                            start()
                                            isPlaying = true
                                        }
                                        setOnCompletionListener {
                                            if (!loopPlayback) {
                                                isPlaying = false
                                            }
                                        }
                                        setOnErrorListener { _, what, extra ->
                                            playbackError = "Playback failed (code $what/$extra). Verify the FastAPI backend is reachable or download the file locally."
                                            isPlaying = false
                                            true
                                        }
                                        val uri = if (resolvedUrl.startsWith("http://") || resolvedUrl.startsWith("https://")) {
                                            Uri.parse(resolvedUrl)
                                        } else {
                                            Uri.fromFile(File(resolvedUrl))
                                        }
                                        setVideoURI(uri)
                                    }
                                },
                                modifier = Modifier.fillMaxSize(),
                            )

                            if (!isPrepared) {
                                CircularProgressIndicator(
                                    color = NeonPurple,
                                    strokeWidth = 3.dp,
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = NeonAmber,
                                    modifier = Modifier.size(36.dp),
                                )
                                Text(
                                    text = playbackError ?: "Video file not available for playback.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PureIceWhite,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    // Custom Playback HUD Controls
                    GlassStudioCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(DeepNavy)
                                    .border(1.dp, NeonPurple, CircleShape)
                                    .clickable(enabled = isPrepared) {
                                        val vv = videoViewRef ?: return@clickable
                                        if (vv.isPlaying) {
                                            vv.pause()
                                            isPlaying = false
                                        } else {
                                            vv.start()
                                            isPlaying = true
                                        }
                                    }
                                    .testTag("preview_play_pause_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = PureIceWhite,
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Slider(
                                    value = if (durationMs > 0) (currentPosMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f,
                                    onValueChange = { fraction ->
                                        if (durationMs > 0) {
                                            val target = (fraction * durationMs).toInt()
                                            currentPosMs = target
                                            videoViewRef?.seekTo(target)
                                        }
                                    },
                                    enabled = isPrepared && durationMs > 0,
                                    colors = SliderDefaults.colors(
                                        thumbColor = NeonBlue,
                                        activeTrackColor = NeonPurple,
                                        inactiveTrackColor = ElevatedNavy,
                                    ),
                                    modifier = Modifier.testTag("preview_seek_slider"),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = formatDurationMs(currentPosMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedPeriwinkle,
                                    )
                                    Text(
                                        text = formatDurationMs(if (durationMs > 0) durationMs else creation.durationSeconds * 1000),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedPeriwinkle,
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    isMuted = !isMuted
                                    val vol = if (isMuted) 0f else 1f
                                    runCatching { mediaPlayerRef?.setVolume(vol, vol) }
                                },
                                modifier = Modifier.testTag("preview_mute_button"),
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = if (isMuted) "Unmute" else "Mute",
                                    tint = if (isMuted) MutedPeriwinkle else NeonBlue,
                                )
                            }
                        }
                    }

                    // Download & Share Actions
                    if (mediaTransfer.isDownloading) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Downloading MP4 to Movies/SagenAIVideo (${(mediaTransfer.downloadProgress * 100).toInt()}%)...",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonBlue,
                            )
                            LinearProgressIndicator(
                                progress = { mediaTransfer.downloadProgress.coerceIn(0.05f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = NeonBlue,
                                trackColor = ElevatedNavy,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        NeonPrimaryButton(
                            text = stringResource(id = R.string.action_download),
                            onClick = { onDownload(creation) },
                            icon = Icons.Rounded.Download,
                            enabled = resolvedUrl != null && !mediaTransfer.isDownloading,
                            loading = mediaTransfer.isDownloading,
                            testTag = "preview_download_button",
                            modifier = Modifier.weight(1f),
                        )

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = resolvedUrl != null && !mediaTransfer.isPreparingShare) {
                                    onShare(creation) { shareIntent ->
                                        context.startActivity(
                                            Intent.createChooser(shareIntent, "Share SAGEN AI Video")
                                        )
                                    }
                                }
                                .testTag("preview_share_button"),
                            shape = RoundedCornerShape(16.dp),
                            color = DeepNavy,
                            border = BorderStroke(1.5.dp, NeonBlue),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                if (mediaTransfer.isPreparingShare) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = NeonBlue,
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = null,
                                        tint = NeonBlue,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = stringResource(id = R.string.action_share),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureIceWhite,
                                )
                            }
                        }
                    }

                    // Metadata Card
                    GlassStudioCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Creation Details",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureIceWhite,
                            )
                            JobStatusBadge(status = creation.status)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = creation.prompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureIceWhite,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        MetaLine("Style", creation.style.title)
                        MetaLine("Mode", creation.mode.label)
                        MetaLine("Duration", "${creation.durationSeconds}s (${creation.clipCount} FFmpeg clip${if (creation.clipCount > 1) "s" else ""})")
                        MetaLine("Resolution", "${creation.resolution.apiValue} (${creation.resolution.dimensionsLabel})")
                        MetaLine("Model", creation.modelId ?: "Open-Source Diffusers")
                    }
                }
            }
        }
    }

    if (showDeleteDialog && creation != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = MidnightSlate,
            titleContentColor = PureIceWhite,
            textContentColor = MutedPeriwinkle,
            title = { Text("Delete Video Creation?") },
            text = { Text("This removes the job from your local library and requests deletion from the FastAPI backend.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete(creation)
                        onBack()
                    },
                    modifier = Modifier.testTag("preview_confirm_delete_button"),
                ) {
                    Text("Delete", color = NeonCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = PureIceWhite)
                }
            },
        )
    }
}

@Composable
private fun MetaLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MutedPeriwinkle)
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = PureIceWhite)
    }
}

private fun formatDurationMs(ms: Int): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return "%d:%02d".format(mins, secs)
}
