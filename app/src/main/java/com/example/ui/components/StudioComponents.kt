package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.BackendHealthState
import com.example.domain.ConnectionState
import com.example.domain.JobStatus
import com.example.domain.VideoCreation
import com.example.domain.VideoDuration
import com.example.domain.VideoResolution
import com.example.domain.VideoStyle
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MutedPeriwinkle
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureIceWhite
import com.example.ui.theme.SagenGradients

@Composable
fun StudioBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ElectricViolet.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.08f),
                        radius = size.width * 0.85f,
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.15f, size.height * 0.08f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ElectricBlue.copy(alpha = 0.13f), Color.Transparent),
                        center = Offset(size.width * 0.9f, size.height * 0.35f),
                        radius = size.width * 0.75f,
                    ),
                    radius = size.width * 0.75f,
                    center = Offset(size.width * 0.9f, size.height * 0.35f),
                )
            }
    ) {
        content()
    }
}

@Composable
fun GlassStudioCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val borderBrush = if (highlighted) {
        SagenGradients.primaryNeon
    } else {
        SagenGradients.subtleCardBorder
    }

    Surface(
        modifier = modifier
            .border(
                width = if (highlighted) 1.5.dp else 1.dp,
                brush = borderBrush,
                shape = shape,
            ),
        shape = shape,
        color = MidnightSlate.copy(alpha = 0.86f),
        tonalElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun NeonPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = Icons.Rounded.AutoAwesome,
    enabled: Boolean = true,
    loading: Boolean = false,
    testTag: String,
) {
    val shape = RoundedCornerShape(16.dp)
    val brush = if (enabled) {
        SagenGradients.primaryNeon
    } else {
        Brush.horizontalGradient(listOf(ElevatedNavy, ElevatedNavy))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(shape)
            .background(brush)
            .clickable(enabled = enabled && !loading, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = PureIceWhite,
                    strokeWidth = 2.5.dp,
                )
                Text(
                    text = "Dispatching Job...",
                    style = MaterialTheme.typography.labelLarge,
                    color = PureIceWhite,
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (enabled) PureIceWhite else MutedPeriwinkle,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (enabled) PureIceWhite else MutedPeriwinkle,
                )
            }
        }
    }
}

@Composable
fun BackendStatusPill(
    health: BackendHealthState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (bg, fg, icon, label) = when (health.connectionState) {
        ConnectionState.READY -> Quadruple(
            EmeraldContainer,
            NeonEmerald,
            Icons.Rounded.CheckCircle,
            health.gpuName?.take(14) ?: "GPU Ready",
        )
        ConnectionState.DEGRADED -> Quadruple(
            AmberContainer,
            NeonAmber,
            Icons.Rounded.WarningAmber,
            "No GPU / Model",
        )
        ConnectionState.UNREACHABLE -> Quadruple(
            CoralContainer,
            NeonCoral,
            Icons.Rounded.CloudOff,
            "Backend Offline",
        )
        ConnectionState.CHECKING -> Quadruple(
            DeepCyanContainer,
            NeonBlue,
            Icons.Rounded.Memory,
            "Checking...",
        )
    }

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("backend_status_pill"),
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Backend hardware status",
                tint = fg,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun BackendDiagnosticBanner(
    health: BackendHealthState,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (health.connectionState == ConnectionState.READY || health.connectionState == ConnectionState.CHECKING) {
        return
    }
    val isOffline = health.connectionState == ConnectionState.UNREACHABLE
    val accent = if (isOffline) NeonCoral else NeonAmber
    val bg = if (isOffline) CoralContainer.copy(alpha = 0.85f) else AmberContainer.copy(alpha = 0.85f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("backend_diagnostic_banner"),
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = if (isOffline) Icons.Rounded.CloudOff else Icons.Rounded.WarningAmber,
                contentDescription = "Backend status warning",
                tint = accent,
                modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isOffline) "FastAPI Backend Unreachable" else "GPU / Open-Source Model Unavailable",
                    style = MaterialTheme.typography.titleSmall,
                    color = PureIceWhite,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = health.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = PureIceWhite.copy(alpha = 0.82f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenSettings)
                    .testTag("banner_configure_server_button"),
                shape = RoundedCornerShape(12.dp),
                color = DeepNavy.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Setup",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                    )
                }
            }
        }
    }
}

@Composable
fun StyleQuickSelector(
    selectedStyle: VideoStyle,
    onSelectStyle: (VideoStyle) -> Unit,
    onBrowseAllStyles: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "AI Video Style",
                style = MaterialTheme.typography.titleMedium,
                color = PureIceWhite,
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onBrowseAllStyles)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("browse_all_styles_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = "Browse all styles",
                    tint = NeonBlue,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "All Styles",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonBlue,
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            VideoStyle.entries.forEach { style ->
                val isSelected = style == selectedStyle
                Box(
                    modifier = Modifier
                        .width(106.dp)
                        .height(86.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            brush = if (isSelected) {
                                Brush.linearGradient(listOf(style.accentStart, style.accentEnd))
                            } else {
                                Brush.linearGradient(listOf(GlassBorder, GlassBorder))
                            },
                            shape = RoundedCornerShape(16.dp),
                        )
                        .clickable { onSelectStyle(style) }
                        .testTag("style_chip_${style.apiValue}"),
                ) {
                    Image(
                        painter = painterResource(id = style.previewDrawable),
                        contentDescription = "${style.title} style preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        style.accentStart.copy(alpha = if (isSelected) 0.25f else 0.14f),
                                        ObsidianBlack.copy(alpha = 0.88f),
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp),
                    ) {
                        Text(
                            text = style.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = PureIceWhite,
                            maxLines = 1,
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Selected",
                            tint = NeonBlue,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DurationSelectorSection(
    selectedDuration: VideoDuration,
    onSelectDuration: (VideoDuration) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Duration",
                style = MaterialTheme.typography.titleMedium,
                color = PureIceWhite,
            )
            Text(
                text = if (selectedDuration.estimatedClips > 1) {
                    "${selectedDuration.estimatedClips} clips • FFmpeg stitched"
                } else {
                    "Single 5s open-source clip"
                },
                style = MaterialTheme.typography.labelMedium,
                color = NeonBlue,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            VideoDuration.entries.forEach { duration ->
                val selected = duration == selectedDuration
                val bg by animateColorAsState(
                    targetValue = if (selected) DeepVioletContainer else DeepNavy,
                    label = "duration_bg",
                )
                val borderColor by animateColorAsState(
                    targetValue = if (selected) NeonPurple else GlassBorder,
                    label = "duration_border",
                )
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectDuration(duration) }
                        .testTag("duration_chip_${duration.seconds}s"),
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = duration.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) PureIceWhite else MutedPeriwinkle,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ResolutionSelectorSection(
    selectedResolution: VideoResolution,
    supportedResolutions: List<VideoResolution>,
    backendOnline: Boolean,
    onSelectResolution: (VideoResolution) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Resolution",
                style = MaterialTheme.typography.titleMedium,
                color = PureIceWhite,
            )
            Text(
                text = selectedResolution.dimensionsLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MutedPeriwinkle,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            VideoResolution.entries.forEach { resolution ->
                val selected = resolution == selectedResolution
                val supported = !backendOnline || resolution in supportedResolutions
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectResolution(resolution) }
                        .testTag("resolution_chip_${resolution.apiValue}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) DeepCyanContainer else DeepNavy,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = when {
                            selected -> NeonBlue
                            !supported -> NeonAmber.copy(alpha = 0.45f)
                            else -> GlassBorder
                        },
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = resolution.apiValue,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) PureIceWhite else MutedPeriwinkle,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (supported) resolution.vramHint else "High VRAM",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (supported) MutedPeriwinkle else NeonAmber,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun JobStatusBadge(
    status: JobStatus,
    modifier: Modifier = Modifier,
) {
    val (bg, fg) = when (status) {
        JobStatus.COMPLETED -> EmeraldContainer to NeonEmerald
        JobStatus.QUEUED, JobStatus.PROCESSING, JobStatus.STITCHING -> DeepCyanContainer to NeonBlue
        JobStatus.UNAVAILABLE -> AmberContainer to NeonAmber
        JobStatus.FAILED -> CoralContainer to NeonCoral
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f)),
    ) {
        Text(
            text = status.displayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun CreationListCard(
    creation: VideoCreation,
    backendBaseUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val thumbUrl = creation.resolveThumbnailUrl(backendBaseUrl)
    GlassStudioCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("creation_card_${creation.jobId}"),
        contentPadding = PaddingValues(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(width = 92.dp, height = 74.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DeepNavy),
                contentAlignment = Alignment.Center,
            ) {
                if (thumbUrl != null) {
                    AsyncImage(
                        model = thumbUrl,
                        contentDescription = "Generated video thumbnail",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Image(
                        painter = painterResource(id = creation.style.previewDrawable),
                        contentDescription = "${creation.style.title} placeholder artwork",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBlack.copy(alpha = 0.4f))
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(ObsidianBlack.copy(alpha = 0.72f))
                        .border(1.dp, NeonPurple.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = when {
                            creation.status == JobStatus.COMPLETED -> Icons.Rounded.PlayArrow
                            creation.status.isActive -> Icons.Rounded.Movie
                            else -> Icons.Rounded.ErrorOutline
                        },
                        contentDescription = null,
                        tint = when {
                            creation.status == JobStatus.COMPLETED -> PureIceWhite
                            creation.status.isActive -> NeonBlue
                            else -> NeonAmber
                        },
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    JobStatusBadge(status = creation.status)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (creation.isFavorite) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "Favorited",
                                tint = NeonCoral,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Text(
                            text = "${creation.durationSeconds}s • ${creation.resolution.apiValue}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedPeriwinkle,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = creation.prompt,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureIceWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${creation.mode.label} • ${creation.style.title}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedPeriwinkle,
                )
                if (creation.status.isActive) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (creation.progress / 100f).coerceIn(0.05f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50)),
                        color = NeonPurple,
                        trackColor = ElevatedNavy,
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    actionTestTag: String = "section_action",
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = PureIceWhite,
        )
        if (actionLabel != null && onActionClick != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag(actionTestTag),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonBlue,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = actionLabel,
                    tint = NeonBlue,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun PulsingNeonDot(
    color: Color = NeonPurple,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "neon_dot")
    val alpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "neon_dot_alpha",
    )
    Box(
        modifier = modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha))
    )
}
