package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.VideoStyle
import com.example.ui.components.GlassStudioCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StudioBackdrop
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MutedPeriwinkle
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureIceWhite

@Composable
fun StyleSelectionScreen(
    selectedStyle: VideoStyle,
    onSelectStyle: (VideoStyle) -> Unit,
    onApplyToTextToVideo: () -> Unit,
    onApplyToImageToVideo: () -> Unit,
    onBack: () -> Unit,
) {
    StudioBackdrop {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .testTag("style_selection_screen"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("style_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(id = R.string.action_back),
                            tint = PureIceWhite,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(id = R.string.title_style_selection),
                            style = MaterialTheme.typography.headlineLarge,
                            color = PureIceWhite,
                        )
                        Text(
                            text = "Select an open-source visual direction for your render",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedPeriwinkle,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 156.dp),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 12.dp),
                ) {
                    items(VideoStyle.entries, key = { it.apiValue }) { style ->
                        val isSelected = style == selectedStyle
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(186.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    brush = if (isSelected) {
                                        Brush.linearGradient(listOf(style.accentStart, style.accentEnd))
                                    } else {
                                        Brush.linearGradient(listOf(GlassBorder, GlassBorder))
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                )
                                .clickable { onSelectStyle(style) }
                                .testTag("style_grid_card_${style.apiValue}"),
                        ) {
                            Image(
                                painter = painterResource(id = style.previewDrawable),
                                contentDescription = "${style.title} video style",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                style.accentStart.copy(alpha = if (isSelected) 0.30f else 0.16f),
                                                ObsidianBlack.copy(alpha = 0.94f),
                                            )
                                        )
                                    )
                            )
                            if (isSelected) {
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(10.dp),
                                    shape = RoundedCornerShape(50),
                                    color = ObsidianBlack.copy(alpha = 0.8f),
                                    border = BorderStroke(1.dp, NeonBlue),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Active style",
                                            tint = NeonBlue,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "Active",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureIceWhite,
                                        )
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp),
                            ) {
                                Text(
                                    text = style.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureIceWhite,
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = style.tagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureIceWhite.copy(alpha = 0.8f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = style.licenseNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = style.accentStart,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                GlassStudioCard(
                    highlighted = true,
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Text(
                        text = "Selected: ${selectedStyle.title}",
                        style = MaterialTheme.typography.titleSmall,
                        color = PureIceWhite,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Prompt keywords: ${selectedStyle.promptKeywords}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedPeriwinkle,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        NeonPrimaryButton(
                            text = "Use in Text",
                            onClick = onApplyToTextToVideo,
                            icon = Icons.Rounded.TextFields,
                            testTag = "style_apply_t2v_button",
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = onApplyToImageToVideo)
                                .testTag("style_apply_i2v_button"),
                            shape = RoundedCornerShape(16.dp),
                            color = DeepNavy,
                            border = BorderStroke(1.5.dp, NeonBlue),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Image,
                                    contentDescription = null,
                                    tint = NeonBlue,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = "Use in Image",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureIceWhite,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
