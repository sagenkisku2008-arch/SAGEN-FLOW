package com.example

import com.example.data.remote.SagenApiClient
import com.example.domain.GenerationMode
import com.example.domain.JobStatus
import com.example.domain.StudioCatalog
import com.example.domain.VideoCreation
import com.example.domain.VideoDuration
import com.example.domain.VideoResolution
import com.example.domain.VideoStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SagenUnitTests {

    @Test
    fun `duration clip count matches 5s FFmpeg segmentation`() {
        assertEquals(1, VideoDuration.SEC_5.estimatedClips)
        assertEquals(2, VideoDuration.SEC_10.estimatedClips)
        assertEquals(3, VideoDuration.SEC_15.estimatedClips)
        assertEquals(6, VideoDuration.SEC_30.estimatedClips)
        assertEquals(12, VideoDuration.SEC_60.estimatedClips)
    }

    @Test
    fun `all six requested AI video styles exist with metadata`() {
        val titles = VideoStyle.entries.map { it.title }
        assertEquals(
            listOf("Realistic", "Cinematic", "Anime", "3D Cartoon", "Fantasy", "Nature"),
            titles,
        )
        assertTrue(VideoStyle.entries.all { it.promptKeywords.isNotBlank() && it.licenseNote.isNotBlank() })
    }

    @Test
    fun `all requested resolutions are supported`() {
        assertEquals(
            listOf("480p", "720p", "1080p"),
            VideoResolution.entries.map { it.apiValue },
        )
    }

    @Test
    fun `api client normalizes and validates backend URLs`() {
        val client = SagenApiClient()
        assertEquals("http://10.0.2.2:8000/", client.normalizeBaseUrl("http://10.0.2.2:8000"))
        assertEquals("https://gpu.example.com/", client.normalizeBaseUrl("https://gpu.example.com/"))
        assertTrue(runCatching { client.normalizeBaseUrl("ftp://bad.host") }.isFailure)
    }

    @Test
    fun `video creation resolves relative backend URLs and local paths accurately`() {
        val remoteOnly = VideoCreation(
            jobId = "abc123def456",
            mode = GenerationMode.TEXT_TO_VIDEO,
            prompt = "Aurora mountains",
            style = VideoStyle.NATURE,
            durationSeconds = 15,
            resolution = VideoResolution.P720,
            clipCount = 3,
            status = JobStatus.COMPLETED,
            progress = 100,
            stageLabel = "Video ready",
            remoteVideoUrl = "/api/v1/jobs/abc123def456/video",
            remoteThumbnailUrl = "/api/v1/jobs/abc123def456/thumbnail",
        )
        assertEquals(
            "http://10.0.2.2:8000/api/v1/jobs/abc123def456/video",
            remoteOnly.resolveVideoUrl("http://10.0.2.2:8000/"),
        )
        assertEquals(
            "http://10.0.2.2:8000/api/v1/jobs/abc123def456/thumbnail",
            remoteOnly.resolveThumbnailUrl("http://10.0.2.2:8000"),
        )
        assertTrue(remoteOnly.status.isTerminal)
        assertFalse(remoteOnly.status.isActive)
    }

    @Test
    fun `prompt catalog includes both Text-to-Video and Image-to-Video suggestions`() {
        val suggestions = StudioCatalog.defaultPromptSuggestions
        assertTrue(suggestions.any { it.mode == GenerationMode.TEXT_TO_VIDEO })
        assertTrue(suggestions.any { it.mode == GenerationMode.IMAGE_TO_VIDEO })
    }
}
