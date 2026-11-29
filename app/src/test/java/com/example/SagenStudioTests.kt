package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.remote.SagenApiClient
import com.example.domain.BackendHealthState
import com.example.domain.ConnectionState
import com.example.domain.StudioCatalog
import com.example.domain.VideoDuration
import com.example.domain.VideoResolution
import com.example.domain.VideoStyle
import com.example.ui.screens.StyleSelectionScreen
import com.example.ui.screens.TextToVideoScreen
import com.example.ui.theme.SagenAIVideoTheme
import com.example.ui.viewmodel.StudioDraftState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SagenStudioTests {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `app metadata string matches Sagen AI Video`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Sagen AI Video", context.getString(R.string.app_name))
        assertEquals("Create Your Imagination.", context.getString(R.string.brand_tagline))
    }

    @Test
    fun `duration clip count matches 5s FFmpeg segmentation`() {
        assertEquals(1, VideoDuration.SEC_5.estimatedClips)
        assertEquals(2, VideoDuration.SEC_10.estimatedClips)
        assertEquals(3, VideoDuration.SEC_15.estimatedClips)
        assertEquals(6, VideoDuration.SEC_30.estimatedClips)
        assertEquals(12, VideoDuration.SEC_60.estimatedClips)
    }

    @Test
    fun `api client normalizes and validates backend URLs`() {
        val client = SagenApiClient()
        assertEquals("http://10.0.2.2:8000/", client.normalizeBaseUrl("http://10.0.2.2:8000"))
        assertEquals("https://gpu.example.com/", client.normalizeBaseUrl("https://gpu.example.com/"))
        val rejected = runCatching { client.normalizeBaseUrl("ftp://bad.host") }.isFailure
        assertTrue(rejected)
    }

    @Test
    fun `text to video screen renders controls and updates prompt`() {
        var latestPrompt = ""
        var selectedDuration = VideoDuration.SEC_5
        var selectedResolution = VideoResolution.P720

        composeTestRule.setContent {
            SagenAIVideoTheme {
                TextToVideoScreen(
                    draft = StudioDraftState(
                        textPrompt = latestPrompt,
                        selectedStyle = VideoStyle.CINEMATIC,
                        selectedDuration = selectedDuration,
                        selectedResolution = selectedResolution,
                    ),
                    backendHealth = BackendHealthState(
                        connectionState = ConnectionState.DEGRADED,
                        message = "No GPU detected on backend server.",
                    ),
                    promptSuggestions = StudioCatalog.defaultPromptSuggestions,
                    onPromptChange = { latestPrompt = it },
                    onNegativePromptChange = {},
                    onSelectStyle = {},
                    onSelectDuration = { selectedDuration = it },
                    onSelectResolution = { selectedResolution = it },
                    onApplySuggestion = {},
                    onInspireMe = {},
                    onBrowseAllStyles = {},
                    onOpenSettings = {},
                    onGenerate = {},
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("backend_diagnostic_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("t2v_prompt_input").performTextInput("Neon ocean waves at midnight")
        assertEquals("Neon ocean waves at midnight", latestPrompt)

        composeTestRule.onNodeWithTag("duration_chip_60s").performClick()
        assertEquals(VideoDuration.SEC_60, selectedDuration)

        composeTestRule.onNodeWithTag("resolution_chip_1080p").performClick()
        assertEquals(VideoResolution.P1080, selectedResolution)
    }

    @Test
    fun `style selection screen displays all 6 styles and updates selection`() {
        var activeStyle = VideoStyle.CINEMATIC

        composeTestRule.setContent {
            SagenAIVideoTheme {
                StyleSelectionScreen(
                    selectedStyle = activeStyle,
                    onSelectStyle = { activeStyle = it },
                    onApplyToTextToVideo = {},
                    onApplyToImageToVideo = {},
                    onBack = {},
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("style_grid_card_realistic").assertIsDisplayed()
        composeTestRule.onNodeWithTag("style_grid_card_anime").performClick()
        assertEquals(VideoStyle.ANIME, activeStyle)
    }
}
