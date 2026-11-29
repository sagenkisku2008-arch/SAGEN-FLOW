package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.GenerationMode
import com.example.domain.VideoCreation
import com.example.ui.components.CreationListCard
import com.example.ui.components.GlassStudioCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StudioBackdrop
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MutedPeriwinkle
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PureIceWhite

@Composable
fun MyCreationsScreen(
    savedCreations: List<VideoCreation>,
    allHistory: List<VideoCreation>,
    backendBaseUrl: String,
    isSyncing: Boolean,
    onSyncBackend: () -> Unit,
    onOpenCreation: (VideoCreation) -> Unit,
    onCreateNew: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Saved Creations, 1 = Generation History
    var modeFilter by remember { mutableStateOf<GenerationMode?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val baseList = if (selectedTab == 0) savedCreations else allHistory
    val filteredList = remember(baseList, modeFilter, searchQuery) {
        baseList.filter { item ->
            val matchesMode = modeFilter == null || item.mode == modeFilter
            val matchesQuery = searchQuery.isBlank() ||
                item.prompt.contains(searchQuery, ignoreCase = true) ||
                item.style.title.contains(searchQuery, ignoreCase = true)
            matchesMode && matchesQuery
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
                    .padding(horizontal = 18.dp, vertical = 16.dp)
                    .testTag("my_creations_screen"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = stringResource(id = R.string.title_my_creations),
                            style = MaterialTheme.typography.headlineLarge,
                            color = PureIceWhite,
                        )
                        Text(
                            text = "${savedCreations.size} saved • ${allHistory.size} total jobs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedPeriwinkle,
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !isSyncing, onClick = onSyncBackend)
                            .testTag("creations_sync_button"),
                        shape = RoundedCornerShape(14.dp),
                        color = DeepCyanContainer,
                        border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = NeonBlue,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(id = R.string.action_sync_history),
                                    tint = NeonBlue,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Text(
                                text = "Sync",
                                style = MaterialTheme.typography.labelMedium,
                                color = PureIceWhite,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Segmented Tabs: Saved Creations vs Generation History
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CreationsTabChip(
                        label = "Saved (${savedCreations.size})",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        testTag = "creations_tab_saved",
                        modifier = Modifier.weight(1f),
                    )
                    CreationsTabChip(
                        label = "History (${allHistory.size})",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        testTag = "creations_tab_history",
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("creations_search_input"),
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Search prompts or styles...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedPeriwinkle.copy(alpha = 0.7f),
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MutedPeriwinkle,
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = DeepNavy,
                        unfocusedContainerColor = DeepNavy,
                        focusedTextColor = PureIceWhite,
                        unfocusedTextColor = PureIceWhite,
                    ),
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Mode Filter Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterPill(
                        label = "All Modes",
                        selected = modeFilter == null,
                        onClick = { modeFilter = null },
                        testTag = "filter_mode_all",
                    )
                    FilterPill(
                        label = "Text to Video",
                        selected = modeFilter == GenerationMode.TEXT_TO_VIDEO,
                        onClick = { modeFilter = GenerationMode.TEXT_TO_VIDEO },
                        testTag = "filter_mode_t2v",
                    )
                    FilterPill(
                        label = "Image to Video",
                        selected = modeFilter == GenerationMode.IMAGE_TO_VIDEO,
                        onClick = { modeFilter = GenerationMode.IMAGE_TO_VIDEO },
                        testTag = "filter_mode_i2v",
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (filteredList.isEmpty()) {
                    GlassStudioCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("creations_empty_state"),
                        contentPadding = PaddingValues(26.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (selectedTab == 0) Icons.Rounded.MovieCreation else Icons.Rounded.History,
                                contentDescription = null,
                                tint = NeonPurple,
                                modifier = Modifier.size(42.dp),
                            )
                            Text(
                                text = stringResource(
                                    id = if (selectedTab == 0) R.string.empty_creations_title else R.string.empty_history_title
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = PureIceWhite,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = stringResource(
                                    id = if (selectedTab == 0) R.string.empty_creations_subtitle else R.string.empty_history_subtitle
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedPeriwinkle,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            NeonPrimaryButton(
                                text = "Create Your First Video",
                                onClick = onCreateNew,
                                testTag = "creations_empty_create_button",
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 20.dp),
                    ) {
                        items(filteredList, key = { it.jobId }) { creation ->
                            CreationListCard(
                                creation = creation,
                                backendBaseUrl = backendBaseUrl,
                                onClick = { onOpenCreation(creation) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreationsTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) DeepVioletContainer else DeepNavy,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) NeonPurple else GlassBorder,
        ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) PureIceWhite else MutedPeriwinkle,
            )
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(50),
        color = if (selected) DeepCyanContainer else DeepNavy,
        border = BorderStroke(1.dp, if (selected) NeonBlue else GlassBorder),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) PureIceWhite else MutedPeriwinkle,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}
