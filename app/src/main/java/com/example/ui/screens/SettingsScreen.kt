package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.BackendHealthState
import com.example.domain.ConnectionState
import com.example.domain.StudioSettings
import com.example.domain.VideoDuration
import com.example.domain.VideoResolution
import com.example.domain.VideoStyle
import com.example.ui.components.BackendStatusPill
import com.example.ui.components.GlassStudioCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StudioBackdrop
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MutedPeriwinkle
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PureIceWhite

@Composable
fun SettingsScreen(
    settings: StudioSettings,
    backendHealth: BackendHealthState,
    cacheSizeBytes: Long,
    onSaveBackendUrl: (String) -> Unit,
    onTestConnection: (String) -> Unit,
    onDefaultStyleChange: (VideoStyle) -> Unit,
    onDefaultDurationChange: (VideoDuration) -> Unit,
    onDefaultResolutionChange: (VideoResolution) -> Unit,
    onAutoSaveChange: (Boolean) -> Unit,
    onLoopPreviewChange: (Boolean) -> Unit,
    onClearVideoCache: () -> Unit,
    onClearAllHistory: () -> Unit,
    onBack: () -> Unit,
) {
    var urlInput by remember(settings.backendBaseUrl) { mutableStateOf(settings.backendBaseUrl) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }

    LaunchedEffect(settings.backendBaseUrl) {
        urlInput = settings.backendBaseUrl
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
                    .testTag("settings_screen"),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(id = R.string.action_back),
                            tint = PureIceWhite,
                        )
                    }
                    Text(
                        text = stringResource(id = R.string.title_settings),
                        style = MaterialTheme.typography.headlineLarge,
                        color = PureIceWhite,
                    )
                }

                // FastAPI Backend Connection Section
                GlassStudioCard(highlighted = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Dns,
                                contentDescription = null,
                                tint = NeonBlue,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "FastAPI Backend Server",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureIceWhite,
                            )
                        }
                        BackendStatusPill(
                            health = backendHealth,
                            onClick = { onTestConnection(urlInput) },
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_backend_url_input"),
                        singleLine = true,
                        label = { Text("Server Base URL") },
                        placeholder = { Text("http://10.0.2.2:8000") },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonBlue,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = DeepNavy,
                            unfocusedContainerColor = DeepNavy,
                            focusedTextColor = PureIceWhite,
                            unfocusedTextColor = PureIceWhite,
                        ),
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        NeonPrimaryButton(
                            text = "Save & Connect",
                            onClick = { onSaveBackendUrl(urlInput) },
                            icon = null,
                            testTag = "settings_save_url_button",
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onTestConnection(urlInput) }
                                .testTag("settings_test_connection_button"),
                            shape = RoundedCornerShape(16.dp),
                            color = DeepNavy,
                            border = BorderStroke(1.5.dp, NeonBlue),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(id = R.string.action_test_connection),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureIceWhite,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DeepNavy,
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            DiagnosticRow(
                                label = "GPU",
                                value = if (backendHealth.gpuAvailable) {
                                    "${backendHealth.gpuName ?: "CUDA"} (${backendHealth.vramGb?.let { "${it}GB" } ?: "Ready"})"
                                } else {
                                    "Unavailable"
                                },
                                positive = backendHealth.gpuAvailable,
                            )
                            DiagnosticRow(
                                label = "FFmpeg",
                                value = if (backendHealth.ffmpegAvailable) "Installed" else "Unavailable",
                                positive = backendHealth.ffmpegAvailable,
                            )
                            DiagnosticRow(
                                label = "Diffusers",
                                value = if (backendHealth.diffusersAvailable) "Installed" else "Unavailable",
                                positive = backendHealth.diffusersAvailable,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = backendHealth.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = when (backendHealth.connectionState) {
                                    ConnectionState.READY -> NeonEmerald
                                    ConnectionState.DEGRADED -> NeonAmber
                                    ConnectionState.UNREACHABLE -> NeonCoral
                                    ConnectionState.CHECKING -> NeonBlue
                                },
                            )
                        }
                    }
                }

                // Default Studio Preferences
                GlassStudioCard {
                    Text(
                        text = "Default Generation Settings",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureIceWhite,
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Default Style",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedPeriwinkle,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        VideoStyle.entries.forEach { style ->
                            val selected = style == settings.defaultStyle
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onDefaultStyleChange(style) }
                                    .testTag("settings_default_style_${style.apiValue}"),
                                shape = RoundedCornerShape(50),
                                color = if (selected) DeepVioletContainer else DeepNavy,
                                border = BorderStroke(1.dp, if (selected) NeonPurple else GlassBorder),
                            ) {
                                Text(
                                    text = style.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) PureIceWhite else MutedPeriwinkle,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Default Duration",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedPeriwinkle,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        VideoDuration.entries.forEach { dur ->
                            val selected = dur == settings.defaultDuration
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onDefaultDurationChange(dur) }
                                    .testTag("settings_default_duration_${dur.seconds}s"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) DeepVioletContainer else DeepNavy,
                                border = BorderStroke(1.dp, if (selected) NeonPurple else GlassBorder),
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = dur.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) PureIceWhite else MutedPeriwinkle,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Default Resolution",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedPeriwinkle,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        VideoResolution.entries.forEach { res ->
                            val selected = res == settings.defaultResolution
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onDefaultResolutionChange(res) }
                                    .testTag("settings_default_res_${res.apiValue}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) DeepCyanContainer else DeepNavy,
                                border = BorderStroke(1.dp, if (selected) NeonBlue else GlassBorder),
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = res.apiValue,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) PureIceWhite else MutedPeriwinkle,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    SettingsToggleRow(
                        title = "Auto-Save to My Creations",
                        subtitle = "Automatically pin completed renders to your saved gallery",
                        checked = settings.autoSaveToCreations,
                        onCheckedChange = onAutoSaveChange,
                        testTag = "settings_autosave_switch",
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingsToggleRow(
                        title = "Loop Video Previews",
                        subtitle = "Continuously replay videos on the preview screen",
                        checked = settings.loopVideoPreview,
                        onCheckedChange = onLoopPreviewChange,
                        testTag = "settings_loop_switch",
                    )
                }

                // Storage & Local Cache Management
                GlassStudioCard {
                    Text(
                        text = "Storage & History",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureIceWhite,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Cached video previews on device: ${formatFileSize(cacheSizeBytes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedPeriwinkle,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onClearVideoCache)
                                .testTag("settings_clear_cache_button"),
                            shape = RoundedCornerShape(14.dp),
                            color = DeepNavy,
                            border = BorderStroke(1.dp, GlassBorder),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CleaningServices,
                                    contentDescription = null,
                                    tint = NeonBlue,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = "Clear Cache",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureIceWhite,
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showClearHistoryDialog = true }
                                .testTag("settings_clear_history_button"),
                            shape = RoundedCornerShape(14.dp),
                            color = CoralContainer.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, NeonCoral.copy(alpha = 0.55f)),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteForever,
                                    contentDescription = null,
                                    tint = NeonCoral,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = "Clear History",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureIceWhite,
                                )
                            }
                        }
                    }
                }

                // Open-Source Model Stack Info
                GlassStudioCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = NeonPurple,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Open-Source AI Stack",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureIceWhite,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "SAGEN AI VIDEO connects exclusively to your self-hosted Python FastAPI backend running Apache-2.0 open-source Diffusers models (Wan2.1 / CogVideoX) and FFmpeg clip stitching. Zero paid AI APIs or exposed frontend keys.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedPeriwinkle,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            containerColor = MidnightSlate,
            titleContentColor = PureIceWhite,
            textContentColor = MutedPeriwinkle,
            title = { Text("Clear Local History?") },
            text = { Text("This clears all saved local job records and cached MP4 files on this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearHistoryDialog = false
                        onClearAllHistory()
                    },
                    modifier = Modifier.testTag("settings_confirm_clear_history"),
                ) {
                    Text("Clear All", color = NeonCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text("Cancel", color = PureIceWhite)
                }
            },
        )
    }
}

@Composable
private fun DiagnosticRow(label: String, value: String, positive: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MutedPeriwinkle)
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = if (positive) NeonEmerald else NeonAmber,
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = PureIceWhite)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MutedPeriwinkle)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureIceWhite,
                checkedTrackColor = NeonPurple,
                uncheckedThumbColor = MutedPeriwinkle,
                uncheckedTrackColor = DeepNavy,
                uncheckedBorderColor = GlassBorder,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

private fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb < 0.1) "${bytes / 1024} KB" else "%.1f MB".format(mb)
}
