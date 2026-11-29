package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.domain.JobStatus
import com.example.domain.UserProfile
import com.example.domain.VideoCreation
import com.example.ui.components.BackendStatusPill
import com.example.ui.components.GlassStudioCard
import com.example.ui.components.StudioBackdrop
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MutedPeriwinkle
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PureIceWhite
import com.example.ui.theme.SagenGradients

@Composable
fun ProfileScreen(
    profile: UserProfile,
    allHistory: List<VideoCreation>,
    savedCreations: List<VideoCreation>,
    backendHealth: BackendHealthState,
    onUpdateProfile: (UserProfile) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMyCreations: () -> Unit,
) {
    var showEditDialog by remember { mutableStateOf(false) }

    val completedCount = remember(allHistory) { allHistory.count { it.status == JobStatus.COMPLETED } }
    val favoriteCount = remember(allHistory) { allHistory.count { it.isFavorite } }
    val totalSeconds = remember(allHistory) {
        allHistory.filter { it.status == JobStatus.COMPLETED }.sumOf { it.durationSeconds }
    }
    val topStyle = remember(allHistory) {
        allHistory.groupingBy { it.style }.eachCount().maxByOrNull { it.value }?.key?.title ?: "Cinematic"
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
                    .padding(horizontal = 18.dp, vertical = 16.dp)
                    .testTag("profile_screen"),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(id = R.string.title_profile),
                        style = MaterialTheme.typography.headlineLarge,
                        color = PureIceWhite,
                    )
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("profile_settings_icon_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(id = R.string.action_settings),
                            tint = PureIceWhite,
                        )
                    }
                }

                // Creator Identity Card
                GlassStudioCard(highlighted = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(SagenGradients.primaryNeon),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = profile.displayName.take(2).uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureIceWhite,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureIceWhite,
                            )
                            Text(
                                text = profile.handle,
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonBlue,
                            )
                        }
                        IconButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier.testTag("profile_edit_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit profile",
                                tint = NeonPurple,
                            )
                        }
                    }
                    if (profile.bio.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = profile.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedPeriwinkle,
                        )
                    }
                }

                // Studio Telemetry Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ProfileStatCard(
                        value = "${allHistory.size}",
                        label = "Total Jobs",
                        accent = NeonPurple,
                        modifier = Modifier.weight(1f),
                    )
                    ProfileStatCard(
                        value = "$completedCount",
                        label = "Rendered",
                        accent = NeonBlue,
                        modifier = Modifier.weight(1f),
                    )
                    ProfileStatCard(
                        value = "${totalSeconds}s",
                        label = "Footage",
                        accent = NeonCoral,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Hardware Node Summary
                GlassStudioCard {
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
                                imageVector = Icons.Rounded.Memory,
                                contentDescription = null,
                                tint = NeonBlue,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Compute Node",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureIceWhite,
                            )
                        }
                        BackendStatusPill(
                            health = backendHealth,
                            onClick = onOpenSettings,
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileKeyValue("FastAPI Server", backendHealth.baseUrl)
                    ProfileKeyValue("GPU Accelerator", backendHealth.gpuName ?: "Not detected")
                    ProfileKeyValue("FFmpeg Pipeline", if (backendHealth.ffmpegAvailable) "Available" else "Unavailable")
                    ProfileKeyValue("Top Style", topStyle)
                    ProfileKeyValue("Favorites", "$favoriteCount video${if (favoriteCount == 1) "" else "s"}")
                }

                // Quick Navigation Links
                GlassStudioCard(contentPadding = PaddingValues(0.dp)) {
                    ProfileActionRow(
                        icon = Icons.Rounded.VideoLibrary,
                        iconTint = NeonPurple,
                        title = "My Creations & History",
                        subtitle = "${savedCreations.size} saved videos ready to watch or download",
                        onClick = onOpenMyCreations,
                        testTag = "profile_go_creations_row",
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(GlassBorder.copy(alpha = 0.45f))
                    )
                    ProfileActionRow(
                        icon = Icons.Rounded.Settings,
                        iconTint = NeonBlue,
                        title = "Studio Settings & Backend URL",
                        subtitle = "Configure FastAPI endpoint, defaults, and local storage",
                        onClick = onOpenSettings,
                        testTag = "profile_go_settings_row",
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showEditDialog) {
        var nameInput by remember(profile) { mutableStateOf(profile.displayName) }
        var handleInput by remember(profile) { mutableStateOf(profile.handle) }
        var bioInput by remember(profile) { mutableStateOf(profile.bio) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = MidnightSlate,
            titleContentColor = PureIceWhite,
            title = { Text("Edit Creator Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = PureIceWhite,
                            unfocusedTextColor = PureIceWhite,
                        ),
                        modifier = Modifier.testTag("profile_edit_name_input"),
                    )
                    OutlinedTextField(
                        value = handleInput,
                        onValueChange = { handleInput = it },
                        label = { Text("Handle") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonBlue,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = PureIceWhite,
                            unfocusedTextColor = PureIceWhite,
                        ),
                        modifier = Modifier.testTag("profile_edit_handle_input"),
                    )
                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { bioInput = it },
                        label = { Text("Bio") },
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = PureIceWhite,
                            unfocusedTextColor = PureIceWhite,
                        ),
                        modifier = Modifier.testTag("profile_edit_bio_input"),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateProfile(
                            UserProfile(
                                displayName = nameInput,
                                handle = handleInput,
                                bio = bioInput,
                            )
                        )
                        showEditDialog = false
                    },
                    modifier = Modifier.testTag("profile_edit_save_button"),
                ) {
                    Text("Save", color = NeonBlue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel", color = MutedPeriwinkle)
                }
            },
        )
    }
}

@Composable
private fun ProfileStatCard(
    value: String,
    label: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = DeepNavy,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = PureIceWhite,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )
        }
    }
}

@Composable
private fun ProfileKeyValue(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MutedPeriwinkle)
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = PureIceWhite)
    }
}

@Composable
private fun ProfileActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (iconTint == NeonPurple) DeepVioletContainer else DeepCyanContainer)
                .border(1.dp, iconTint.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = PureIceWhite)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MutedPeriwinkle)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = MutedPeriwinkle,
            modifier = Modifier.size(18.dp),
        )
    }
}
