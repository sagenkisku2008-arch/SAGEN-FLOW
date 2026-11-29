package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.JobStatus
import com.example.domain.VideoCreation
import com.example.ui.components.GlassStudioCard
import com.example.ui.components.JobStatusBadge
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StudioBackdrop
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MutedPeriwinkle
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PureIceWhite

@Composable
fun VideoGenerationScreen(
    jobId: String,
    creation: VideoCreation?,
    onStartPolling: (String) -> Unit,
    onStopPolling: () -> Unit,
    onOpenPreview: (String) -> Unit,
    onRetry: (VideoCreation) -> Unit,
    onConfigureBackend: () -> Unit,
    onBack: () -> Unit,
) {
    LaunchedEffect(jobId) {
        onStartPolling(jobId)
    }
    DisposableEffect(Unit) {
        onDispose { onStopPolling() }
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
                    .testTag("video_generation_screen"),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("generation_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(id = R.string.action_back),
                            tint = PureIceWhite,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(id = R.string.title_video_generation),
                            style = MaterialTheme.typography.headlineLarge,
                            color = PureIceWhite,
                        )
                        Text(
                            text = "Job #${jobId.take(10)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedPeriwinkle,
                        )
                    }
                    if (creation != null) {
                        JobStatusBadge(status = creation.status)
                    }
                }

                if (creation == null) {
                    GlassStudioCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(28.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OrbitalRenderRing(progress = 0.1f, isActive = true)
                            Text(
                                text = "Loading render job details...",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureIceWhite,
                            )
                        }
                    }
                } else {
                    when (creation.status) {
                        JobStatus.QUEUED, JobStatus.PROCESSING, JobStatus.STITCHING -> {
                            ActiveRenderCard(creation = creation)
                        }

                        JobStatus.COMPLETED -> {
                            CompletedRenderCard(
                                creation = creation,
                                onWatchPreview = { onOpenPreview(creation.jobId) },
                            )
                        }

                        JobStatus.UNAVAILABLE, JobStatus.FAILED -> {
                            UnavailableOrFailedCard(
                                creation = creation,
                                onRetry = { onRetry(creation) },
                                onConfigureBackend = onConfigureBackend,
                            )
                        }
                    }

                    // Render Specifications Card
                    GlassStudioCard {
                        Text(
                            text = "Render Specifications",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureIceWhite,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = creation.prompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureIceWhite,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        SpecRow(label = "Mode", value = creation.mode.label)
                        SpecRow(label = "Style", value = creation.style.title)
                        SpecRow(
                            label = "Duration",
                            value = "${creation.durationSeconds}s (${creation.clipCount} clip${if (creation.clipCount > 1) "s" else ""} via FFmpeg)",
                        )
                        SpecRow(
                            label = "Resolution",
                            value = "${creation.resolution.apiValue} (${creation.resolution.dimensionsLabel})",
                        )
                        SpecRow(
                            label = "Open-Source Model",
                            value = creation.modelId ?: "FastAPI Diffusers Pipeline",
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ActiveRenderCard(creation: VideoCreation) {
    GlassStudioCard(
        highlighted = true,
        contentPadding = PaddingValues(22.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            OrbitalRenderRing(
                progress = (creation.progress / 100f).coerceIn(0.05f, 1f),
                isActive = true,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "${creation.progress}%",
                style = MaterialTheme.typography.displayMedium,
                color = PureIceWhite,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = creation.stageLabel,
                style = MaterialTheme.typography.titleMedium,
                color = NeonBlue,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { (creation.progress / 100f).coerceIn(0.05f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = NeonPurple,
                trackColor = ElevatedNavy,
            )
            Spacer(modifier = Modifier.height(18.dp))
            PipelineStageStepper(creation = creation)
        }
    }
}

@Composable
private fun CompletedRenderCard(
    creation: VideoCreation,
    onWatchPreview: () -> Unit,
) {
    GlassStudioCard(
        highlighted = true,
        contentPadding = PaddingValues(22.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(EmeraldContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Render complete",
                    tint = NeonEmerald,
                    modifier = Modifier.size(40.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Video Ready to Watch",
                style = MaterialTheme.typography.headlineMedium,
                color = PureIceWhite,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Rendered with open-source diffusion & encoded via FFmpeg at ${creation.resolution.apiValue}.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedPeriwinkle,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(18.dp))
            NeonPrimaryButton(
                text = stringResource(id = R.string.action_watch_preview),
                onClick = onWatchPreview,
                icon = Icons.Rounded.PlayArrow,
                testTag = "generation_watch_preview_button",
            )
        }
    }
}

@Composable
private fun UnavailableOrFailedCard(
    creation: VideoCreation,
    onRetry: () -> Unit,
    onConfigureBackend: () -> Unit,
) {
    val isUnavailable = creation.status == JobStatus.UNAVAILABLE
    val accent = if (isUnavailable) NeonAmber else NeonCoral
    val container = if (isUnavailable) AmberContainer else CoralContainer

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("generation_unavailable_card"),
        shape = RoundedCornerShape(22.dp),
        color = container.copy(alpha = 0.85f),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.65f)),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(DeepNavy.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (creation.errorCode == "BACKEND_UNREACHABLE") {
                        Icons.Rounded.CloudOff
                    } else {
                        Icons.Rounded.WarningAmber
                    },
                    contentDescription = "Generation unavailable",
                    tint = accent,
                    modifier = Modifier.size(34.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (isUnavailable) "Model or GPU Unavailable" else "Generation Failed",
                style = MaterialTheme.typography.headlineMedium,
                color = PureIceWhite,
                textAlign = TextAlign.Center,
            )
            if (!creation.errorCode.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = DeepNavy.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                ) {
                    Text(
                        text = creation.errorCode,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = creation.errorMessage
                    ?: stringResource(id = R.string.error_hardware_unavailable),
                style = MaterialTheme.typography.bodyMedium,
                color = PureIceWhite.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "SAGEN AI VIDEO never fabricates fake placeholder videos when real GPU inference or FFmpeg is offline.",
                style = MaterialTheme.typography.bodySmall,
                color = MutedPeriwinkle,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onConfigureBackend)
                        .testTag("generation_configure_server_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = DeepNavy,
                    border = BorderStroke(1.dp, NeonBlue),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = NeonBlue,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "Server Setup",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureIceWhite,
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onRetry)
                        .testTag("generation_retry_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = ElectricViolet,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = PureIceWhite,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(id = R.string.action_retry),
                            style = MaterialTheme.typography.labelLarge,
                            color = PureIceWhite,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrbitalRenderRing(
    progress: Float,
    isActive: Boolean,
) {
    val infinite = rememberInfiniteTransition(label = "render_orbit")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "render_orbit_angle",
    )

    Box(
        modifier = Modifier.size(136.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 10.dp.toPx()
            drawArc(
                color = ElevatedNavy,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            rotate(degrees = if (isActive) angle else 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(ElectricViolet, NeonPurple, NeonBlue, ElectricViolet)
                    ),
                    startAngle = -90f,
                    sweepAngle = (progress * 360f).coerceAtLeast(52f),
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        Icon(
            imageVector = Icons.Rounded.Memory,
            contentDescription = null,
            tint = NeonBlue,
            modifier = Modifier.size(34.dp),
        )
    }
}

@Composable
private fun PipelineStageStepper(creation: VideoCreation) {
    val steps = listOf(
        "Queued on FastAPI worker" to (creation.progress >= 0),
        "Open-source diffusion clips (${creation.clipCount}×)" to (creation.progress >= 10),
        "FFmpeg stitching & ${creation.resolution.apiValue} encode" to (creation.progress >= 85),
        "MP4 & thumbnail ready" to (creation.status == JobStatus.COMPLETED),
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        steps.forEach { (label, reached) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = if (reached) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (reached) NeonBlue else GlassBorder,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (reached) PureIceWhite else MutedPeriwinkle,
                )
            }
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MutedPeriwinkle,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = PureIceWhite,
        )
    }
}
