package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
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
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MutedPeriwinkle
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureIceWhite
import com.example.ui.theme.SagenGradients
import com.example.ui.viewmodel.StudioDraftState

@Composable
fun ImageToVideoScreen(
    draft: StudioDraftState,
    backendHealth: BackendHealthState,
    promptSuggestions: List<PromptSuggestionItem>,
    onImageSelected: (Uri?) -> Unit,
    onMotionPromptChange: (String) -> Unit,
    onSelectStyle: (VideoStyle) -> Unit,
    onSelectDuration: (VideoDuration) -> Unit,
    onSelectResolution: (VideoResolution) -> Unit,
    onApplySuggestion: (PromptSuggestionItem) -> Unit,
    onInspireMe: () -> Unit,
    onBrowseAllStyles: () -> Unit,
    onOpenSettings: () -> Unit,
    onGenerate: () -> Unit,
) {
    // Play Policy compliant zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onImageSelected(uri)
            }
        },
    )

    val i2vSuggestions = remember(promptSuggestions) {
        promptSuggestions.filter { it.mode == GenerationMode.IMAGE_TO_VIDEO }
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
                    .testTag("image_to_video_screen"),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = stringResource(id = R.string.title_image_to_video),
                            style = MaterialTheme.typography.headlineLarge,
                            color = PureIceWhite,
                        )
                        Text(
                            text = "Upload any photo and direct its camera motion",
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

                // Photo Upload Zone
                GlassStudioCard(highlighted = true) {
                    Text(
                        text = "Source Photo",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureIceWhite,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val selectedUri = draft.selectedImageUri
                    if (selectedUri == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(DeepNavy)
                                .border(1.5.dp, SagenGradients.primaryNeon, RoundedCornerShape(18.dp))
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("i2v_pick_photo_box"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(20.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(DeepCyanContainer)
                                        .border(1.dp, NeonBlue.copy(alpha = 0.6f), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = "Select photo",
                                        tint = NeonBlue,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                                Text(
                                    text = "Tap to Upload Photo from Gallery",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureIceWhite,
                                )
                                Text(
                                    text = "Uses Android Photo Picker • JPG, PNG, WebP up to 15MB",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedPeriwinkle,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .border(1.5.dp, NeonBlue, RoundedCornerShape(18.dp)),
                        ) {
                            AsyncImage(
                                model = selectedUri,
                                contentDescription = "Selected source image for video animation",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                        .testTag("i2v_replace_photo_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = ObsidianBlack.copy(alpha = 0.78f),
                                    border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.6f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SwapHoriz,
                                            contentDescription = "Replace photo",
                                            tint = NeonBlue,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "Replace",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PureIceWhite,
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onImageSelected(null) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(ObsidianBlack.copy(alpha = 0.78f))
                                        .testTag("i2v_remove_photo_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove photo",
                                        tint = PureIceWhite,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Motion Direction",
                            style = MaterialTheme.typography.titleSmall,
                            color = PureIceWhite,
                        )
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onInspireMe)
                                .testTag("i2v_inspire_me_button"),
                            shape = RoundedCornerShape(50),
                            color = DeepVioletContainer,
                            border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.55f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "Motion prompt suggestion",
                                    tint = NeonPurple,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "Suggest Motion",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureIceWhite,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = draft.imagePrompt,
                        onValueChange = onMotionPromptChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp)
                            .testTag("i2v_prompt_input"),
                        placeholder = {
                            Text(
                                text = "Example: Slow cinematic camera push-in while mist drifts across the foreground...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedPeriwinkle.copy(alpha = 0.7f),
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonBlue,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = DeepNavy,
                            unfocusedContainerColor = DeepNavy,
                            focusedTextColor = PureIceWhite,
                            unfocusedTextColor = PureIceWhite,
                            cursorColor = NeonBlue,
                        ),
                    )
                }

                // Motion Presets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    i2vSuggestions.forEach { item ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onApplySuggestion(item) }
                                .testTag("i2v_suggestion_chip_${item.id}"),
                            shape = RoundedCornerShape(50),
                            color = DeepNavy,
                            border = BorderStroke(1.dp, GlassBorder),
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = PureIceWhite,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }
                }

                GlassStudioCard {
                    StyleQuickSelector(
                        selectedStyle = draft.selectedStyle,
                        onSelectStyle = onSelectStyle,
                        onBrowseAllStyles = onBrowseAllStyles,
                    )
                }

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

                NeonPrimaryButton(
                    text = "Animate Image (${draft.selectedDuration.label} • ${draft.selectedResolution.apiValue})",
                    onClick = onGenerate,
                    icon = Icons.Rounded.MovieFilter,
                    enabled = draft.selectedImageUri != null,
                    loading = draft.isSubmitting,
                    testTag = "i2v_generate_button",
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
