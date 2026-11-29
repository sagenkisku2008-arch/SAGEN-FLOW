package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.BackendHealthState
import com.example.domain.GenerationMode
import com.example.domain.JobStatus
import com.example.domain.PromptSuggestionItem
import com.example.domain.VideoCreation
import com.example.domain.VideoStyle
import com.example.ui.components.BackendDiagnosticBanner
import com.example.ui.components.BackendStatusPill
import com.example.ui.components.CreationListCard
import com.example.ui.components.GlassStudioCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StudioBackdrop
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MutedPeriwinkle
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureIceWhite
import com.example.ui.theme.SagenGradients

@Composable
fun HomeScreen(
    backendHealth: BackendHealthState,
    promptSuggestions: List<PromptSuggestionItem>,
    recentCreations: List<VideoCreation>,
    onNavigateTextToVideo: () -> Unit,
    onNavigateImageToVideo: () -> Unit,
    onNavigateStyleSelection: () -> Unit,
    onSelectStyleAndCreate: (VideoStyle) -> Unit,
    onSelectPromptSuggestion: (PromptSuggestionItem) -> Unit,
    onOpenCreation: (VideoCreation) -> Unit,
    onNavigateMyCreations: () -> Unit,
    onNavigateSettings: () -> Unit,
) {
    StudioBackdrop {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .testTag("home_screen_list"),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                item {
                    HomeTopBar(
                        backendHealth = backendHealth,
                        onOpenSettings = onNavigateSettings,
                    )
                }

                item {
                    HeroStudioBanner(
                        onTextToVideo = onNavigateTextToVideo,
                        onImageToVideo = onNavigateImageToVideo,
                    )
                }

                item {
                    BackendDiagnosticBanner(
                        health = backendHealth,
                        onOpenSettings = onNavigateSettings,
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        StudioModeActionCard(
                            title = "Text to Video",
                            subtitle = "Prompt up to 60s scenes",
                            icon = Icons.Rounded.TextFields,
                            containerColor = DeepVioletContainer,
                            accentColor = NeonPurple,
                            onClick = onNavigateTextToVideo,
                            testTag = "home_text_to_video_card",
                            modifier = Modifier.weight(1f),
                        )
                        StudioModeActionCard(
                            title = "Image to Video",
                            subtitle = "Animate any photo",
                            icon = Icons.Rounded.Image,
                            containerColor = DeepCyanContainer,
                            accentColor = NeonBlue,
                            onClick = onNavigateImageToVideo,
                            testTag = "home_image_to_video_card",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeaderRow(
                            title = "AI Video Styles",
                            actionLabel = "Explore All",
                            onActionClick = onNavigateStyleSelection,
                            actionTestTag = "home_explore_styles_button",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            VideoStyle.entries.forEach { style ->
                                HomeStyleCard(
                                    style = style,
                                    onClick = { onSelectStyleAndCreate(style) },
                                )
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeaderRow(
                            title = "Prompt Suggestions",
                            actionLabel = "Create",
                            onActionClick = onNavigateTextToVideo,
                            actionTestTag = "home_prompts_create_button",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            promptSuggestions
                                .filter { it.mode == GenerationMode.TEXT_TO_VIDEO }
                                .take(5)
                                .forEach { suggestion ->
                                    PromptSuggestionCard(
                                        suggestion = suggestion,
                                        onClick = { onSelectPromptSuggestion(suggestion) },
                                    )
                                }
                        }
                    }
                }

                item {
                    SectionHeaderRow(
                        title = "Recent Creations",
                        actionLabel = "View All",
                        onActionClick = onNavigateMyCreations,
                        actionTestTag = "home_view_all_creations_button",
                    )
                }

                if (recentCreations.isEmpty()) {
                    item {
                        GlassStudioCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_empty_creations_card"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(DeepVioletContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MovieCreation,
                                        contentDescription = null,
                                        tint = NeonPurple,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(id = R.string.empty_creations_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureIceWhite,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(id = R.string.empty_creations_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedPeriwinkle,
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(recentCreations.take(4), key = { it.jobId }) { creation ->
                        CreationListCard(
                            creation = creation,
                            backendBaseUrl = backendHealth.baseUrl,
                            onClick = { onOpenCreation(creation) },
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    backendHealth: BackendHealthState,
    onOpenSettings: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_sagen_icon),
                contentDescription = stringResource(id = R.string.app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .border(1.dp, SagenGradients.primaryNeon, RoundedCornerShape(11.dp)),
            )
            Column {
                Text(
                    text = stringResource(id = R.string.brand_wordmark),
                    style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.sp),
                    color = PureIceWhite,
                )
                Text(
                    text = stringResource(id = R.string.brand_tagline),
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonBlue,
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            BackendStatusPill(
                health = backendHealth,
                onClick = onOpenSettings,
            )
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("home_settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = stringResource(id = R.string.action_settings),
                    tint = PureIceWhite,
                )
            }
        }
    }
}

@Composable
private fun HeroStudioBanner(
    onTextToVideo: () -> Unit,
    onImageToVideo: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.5.dp, SagenGradients.primaryNeon, RoundedCornerShape(24.dp)),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_studio),
            contentDescription = "Sagen AI Video Studio hero artwork",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBlack.copy(alpha = 0.25f),
                            ObsidianBlack.copy(alpha = 0.90f),
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = ObsidianBlack.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.55f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = NeonPurple,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "OPEN-SOURCE DIFFUSION • UP TO 60S",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureIceWhite,
                    )
                }
            }

            Column {
                Text(
                    text = "Direct Cinema From Pure Imagination.",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureIceWhite,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Generate 480p–1080p AI clips seamlessly stitched via FFmpeg on your open-source GPU backend.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureIceWhite.copy(alpha = 0.8f),
                    maxLines = 2,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onTextToVideo)
                            .testTag("hero_start_t2v_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = ElectricViolet,
                    ) {
                        Text(
                            text = "Start Creating",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureIceWhite,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onImageToVideo)
                            .testTag("hero_start_i2v_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianBlack.copy(alpha = 0.68f),
                        border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.7f)),
                    ) {
                        Text(
                            text = "Animate Photo",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonBlue,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioModeActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: androidx.compose.ui.graphics.Color,
    accentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    GlassStudioCard(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentPadding = PaddingValues(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(containerColor)
                .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = PureIceWhite,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MutedPeriwinkle,
        )
    }
}

@Composable
private fun HomeStyleCard(
    style: VideoStyle,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(142.dp)
            .height(112.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(style.accentStart.copy(alpha = 0.7f), style.accentEnd.copy(alpha = 0.3f))
                ),
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(onClick = onClick)
            .testTag("home_style_card_${style.apiValue}"),
    ) {
        Image(
            painter = painterResource(id = style.previewDrawable),
            contentDescription = "${style.title} AI style",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            style.accentStart.copy(alpha = 0.16f),
                            ObsidianBlack.copy(alpha = 0.9f),
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp),
        ) {
            Text(
                text = style.title,
                style = MaterialTheme.typography.titleSmall,
                color = PureIceWhite,
            )
            Text(
                text = style.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = PureIceWhite.copy(alpha = 0.75f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PromptSuggestionCard(
    suggestion: PromptSuggestionItem,
    onClick: () -> Unit,
) {
    GlassStudioCard(
        modifier = Modifier
            .width(248.dp)
            .clickable(onClick = onClick)
            .testTag("home_suggestion_${suggestion.id}"),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = DeepVioletContainer,
                border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.4f)),
            ) {
                Text(
                    text = suggestion.style.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonPurple,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
            Text(
                text = suggestion.recommendedDuration.label,
                style = MaterialTheme.typography.labelSmall,
                color = NeonBlue,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = suggestion.title,
            style = MaterialTheme.typography.titleSmall,
            color = PureIceWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = suggestion.prompt,
            style = MaterialTheme.typography.bodySmall,
            color = MutedPeriwinkle,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
