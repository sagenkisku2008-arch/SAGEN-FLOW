package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.BackendHealthState
import com.example.domain.ConnectionState
import com.example.domain.GenerationMode
import com.example.domain.PromptSuggestionItem
import com.example.domain.VideoDuration
import com.example.domain.VideoResolution
import com.example.domain.VideoStyle
import com.example.ui.components.BackendDiagnosticBanner
import com.example.ui.components.BackendStatusPill
import com.example.ui.components.DurationSelectorSection
import com.example.ui.components.GlassStudioCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.ResolutionSelectorSection
import com.example.ui.components.StudioBackdrop
import com.example.ui.components.StyleQuickSelector
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MutedPeriwinkle
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PureIceWhite
import com.example.ui.viewmodel.StudioDraftState

@Composable
fun TextToVideoScreen(
    draft: StudioDraftState,
    backendHealth: BackendHealthState,
    promptSuggestions: List<PromptSuggestionItem>,
    onPromptChange: (String) -> Unit,
    onNegativePromptChange: (String) -> Unit,
    onSelectStyle: (VideoStyle) -> Unit,
    onSelectDuration: (VideoDuration) -> Unit,
    onSelectResolution: (VideoResolution) -> Unit,
    onApplySuggestion: (PromptSuggestionItem) -> Unit,
    onInspireMe: () -> Unit,
    onBrowseAllStyles: () -> Unit,
    onOpenSettings: () -> Unit,
    onGenerate: () -> Unit,
) {
    var showNegativePrompt by remember { mutableStateOf(false) }
    val t2vSuggestions = remember(promptSuggestions) {
        promptSuggestions.filter { it.mode == GenerationMode.TEXT_TO_VIDEO }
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
                    .testTag("text_to_video_screen"),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = stringResource(id = R.string.title_text_to_video),
                            style = MaterialTheme.typography.headlineLarge,
                            color = PureIceWhite,
                        )
                        Text(
                            text = "Describe your scene in rich visual detail",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedPeriwinkle,
                        )
                    }
                    BackendStatusPill(
                        health = backendHealth,
                        onClick = onOpenSettings,
                    )
                }

                BackendDiagnosticBanner(
                    health = backendHealth,
                    onOpenSettings = onOpenSettings,
                )

                // Prompt Input Card
                GlassStudioCard(highlighted = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Scene Prompt",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureIceWhite,
                        )
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onInspireMe)
                                .testTag("t2v_inspire_me_button"),
                            shape = RoundedCornerShape(50),
                            color = DeepVioletContainer,
                            border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.55f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "Inspire prompt",
                                    tint = NeonPurple,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = stringResource(id = R.string.action_inspire_me),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureIceWhite,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = draft.textPrompt,
                        onValueChange = onPromptChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .testTag("t2v_prompt_input"),
                        placeholder = {
                            Text(
                                text = "Example: Slow aerial tracking shot over a futuristic rain-slicked neon harbor at twilight with glowing purple fog...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedPeriwinkle.copy(alpha = 0.7f),
                            )
                        },
                        trailingIcon = {
                            if (draft.textPrompt.isNotEmpty()) {
                                IconButton(
                                    onClick = { onPromptChange("") },
                                    modifier = Modifier.testTag("t2v_clear_prompt_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear prompt",
                                        tint = MutedPeriwinkle,
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = DeepNavy,
                            unfocusedContainerColor = DeepNavy,
                            focusedTextColor = PureIceWhite,
                            unfocusedTextColor = PureIceWhite,
                            cursorColor = NeonBlue,
                        ),
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showNegativePrompt = !showNegativePrompt }
                                .padding(vertical = 4.dp, horizontal = 4.dp)
                                .testTag("t2v_negative_prompt_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Negative Prompt (Optional)",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonBlue,
                            )
                            Icon(
                                imageVector = if (showNegativePrompt) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "Toggle negative prompt",
                                tint = NeonBlue,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Text(
                            text = "${draft.textPrompt.length}/1000",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedPeriwinkle,
                        )
                    }

                    AnimatedVisibility(visible = showNegativePrompt) {
                        Column {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = draft.negativePrompt,
                                onValueChange = onNegativePromptChange,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("t2v_negative_prompt_input"),
                                singleLine = true,
                                placeholder = {
                                    Text(
                                        text = "Avoid: blurry, watermark, flicker, artifacts",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedPeriwinkle.copy(alpha = 0.7f),
                                    )
                                },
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
                        }
                    }
                }

                // Quick Prompt Suggestion Chips
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Prompt Suggestions",
                        style = MaterialTheme.typography.titleSmall,
                        color = MutedPeriwinkle,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        t2vSuggestions.forEach { item ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onApplySuggestion(item) }
                                    .testTag("t2v_suggestion_chip_${item.id}"),
                                shape = RoundedCornerShape(50),
                                color = DeepNavy,
                                border = BorderStroke(1.dp, GlassBorder),
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureIceWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                }

                // Style Selection
                GlassStudioCard {
                    StyleQuickSelector(
                        selectedStyle = draft.selectedStyle,
                        onSelectStyle = onSelectStyle,
                        onBrowseAllStyles = onBrowseAllStyles,
                    )
                }

                // Duration & Resolution Controls
                GlassStudioCard {
                    DurationSelectorSection(
                        selectedDuration = draft.selectedDuration,
                        onSelectDuration = onSelectDuration,
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    ResolutionSelectorSection(
                        selectedResolution = draft.selectedResolution,
                        supportedResolutions = backendHealth.supportedResolutions,
                        backendOnline = backendHealth.connectionState == ConnectionState.READY ||
                            backendHealth.connectionState == ConnectionState.DEGRADED,
                        onSelectResolution = onSelectResolution,
                    )
                }

                // Primary CTA
                NeonPrimaryButton(
                    text = "Generate ${draft.selectedDuration.label} ${draft.selectedResolution.apiValue} Video",
                    onClick = onGenerate,
                    icon = Icons.Rounded.MovieFilter,
                    enabled = draft.textPrompt.trim().length >= 3,
                    loading = draft.isSubmitting,
                    testTag = "t2v_generate_button",
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
