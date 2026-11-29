package com.example.domain

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class GenerationMode(val apiValue: String, val label: String) {
    TEXT_TO_VIDEO("text_to_video", "Text to Video"),
    IMAGE_TO_VIDEO("image_to_video", "Image to Video");

    companion object {
        fun fromApi(value: String?): GenerationMode =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: TEXT_TO_VIDEO
    }
}

enum class VideoStyle(
    val apiValue: String,
    val title: String,
    val tagline: String,
    val promptKeywords: String,
    @DrawableRes val previewDrawable: Int,
    val accentStart: Color,
    val accentEnd: Color,
    val licenseNote: String,
) {
    REALISTIC(
        apiValue = "realistic",
        title = "Realistic",
        tagline = "35mm natural optics & lifelike motion",
        promptKeywords = "photorealistic 35mm film, natural light, authentic physics",
        previewDrawable = R.drawable.img_style_cinematic,
        accentStart = Color(0xFF38BDF8),
        accentEnd = Color(0xFF2563EB),
        licenseNote = "Wan2.1 / CogVideoX (Apache-2.0)",
    ),
    CINEMATIC(
        apiValue = "cinematic",
        title = "Cinematic",
        tagline = "Anamorphic depth, dramatic grading & sweeps",
        promptKeywords = "cinematic anamorphic lens, volumetric lighting, film grade",
        previewDrawable = R.drawable.img_style_cinematic,
        accentStart = Color(0xFFA855F7),
        accentEnd = Color(0xFF38BDF8),
        licenseNote = "Wan2.1 / CogVideoX (Apache-2.0)",
    ),
    ANIME(
        apiValue = "anime",
        title = "Anime",
        tagline = "Theatrical cel-shaded frames & glowing aura",
        promptKeywords = "high-budget Japanese anime, crisp cel shading, fluid motion",
        previewDrawable = R.drawable.img_style_anime,
        accentStart = Color(0xFFD946EF),
        accentEnd = Color(0xFF7C3AED),
        licenseNote = "Wan2.1 / AnimateDiff (Apache-2.0)",
    ),
    CARTOON_3D(
        apiValue = "cartoon_3d",
        title = "3D Cartoon",
        tagline = "Feature-film 3D shading & expressive physics",
        promptKeywords = "stylized 3D feature animation, soft rim lighting, vibrant",
        previewDrawable = R.drawable.img_style_anime,
        accentStart = Color(0xFF60A5FA),
        accentEnd = Color(0xFFA855F7),
        licenseNote = "Wan2.1 / CogVideoX (Apache-2.0)",
    ),
    FANTASY(
        apiValue = "fantasy",
        title = "Fantasy",
        tagline = "Bioluminescent worlds & arcane atmosphere",
        promptKeywords = "epic fantasy canyon, bioluminescent particles, aerial shot",
        previewDrawable = R.drawable.img_style_fantasy,
        accentStart = Color(0xFF9333EA),
        accentEnd = Color(0xFF22D3EE),
        licenseNote = "Wan2.1 / CogVideoX (Apache-2.0)",
    ),
    NATURE(
        apiValue = "nature",
        title = "Nature",
        tagline = "Documentary landscapes & golden-hour motion",
        promptKeywords = "nature documentary cinematography, sweeping landscape, crisp",
        previewDrawable = R.drawable.img_style_fantasy,
        accentStart = Color(0xFF22C55E),
        accentEnd = Color(0xFF38BDF8),
        licenseNote = "Wan2.1 / CogVideoX (Apache-2.0)",
    );

    companion object {
        fun fromApi(value: String?): VideoStyle =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: CINEMATIC
    }
}

enum class VideoResolution(
    val apiValue: String,
    val dimensionsLabel: String,
    val vramHint: String,
) {
    P480("480p", "854 × 480", "8GB+ VRAM"),
    P720("720p", "1280 × 720", "12GB+ VRAM"),
    P1080("1080p", "1920 × 1080", "20GB+ VRAM");

    companion object {
        fun fromApi(value: String?): VideoResolution =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: P720
    }
}

enum class VideoDuration(val seconds: Int, val label: String) {
    SEC_5(5, "5s"),
    SEC_10(10, "10s"),
    SEC_15(15, "15s"),
    SEC_30(30, "30s"),
    SEC_60(60, "60s");

    val estimatedClips: Int
        get() = ((seconds + 4) / 5).coerceAtLeast(1)

    companion object {
        fun fromSeconds(seconds: Int): VideoDuration =
            entries.firstOrNull { it.seconds == seconds } ?: SEC_5
    }
}

enum class JobStatus(val apiValue: String, val displayLabel: String) {
    QUEUED("queued", "Queued"),
    PROCESSING("processing", "Rendering"),
    STITCHING("stitching", "FFmpeg Stitching"),
    COMPLETED("completed", "Completed"),
    FAILED("failed", "Failed"),
    UNAVAILABLE("unavailable", "Hardware Unavailable");

    val isTerminal: Boolean
        get() = this == COMPLETED || this == FAILED || this == UNAVAILABLE

    val isActive: Boolean
        get() = this == QUEUED || this == PROCESSING || this == STITCHING

    companion object {
        fun fromApi(value: String?): JobStatus =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: QUEUED
    }
}

data class PromptSuggestionItem(
    val id: String,
    val title: String,
    val prompt: String,
    val style: VideoStyle,
    val mode: GenerationMode,
    val recommendedDuration: VideoDuration,
)

enum class ConnectionState {
    CHECKING,
    READY,
    DEGRADED,
    UNREACHABLE,
}

data class BackendHealthState(
    val connectionState: ConnectionState = ConnectionState.CHECKING,
    val baseUrl: String = DEFAULT_BACKEND_URL,
    val gpuAvailable: Boolean = false,
    val gpuName: String? = null,
    val vramGb: Double? = null,
    val ffmpegAvailable: Boolean = false,
    val ffmpegVersion: String? = null,
    val diffusersAvailable: Boolean = false,
    val t2vModelId: String = "Wan-AI/Wan2.1-T2V-1.3B-Diffusers",
    val i2vModelId: String = "Wan-AI/Wan2.1-I2V-14B-480P-Diffusers",
    val supportedResolutions: List<VideoResolution> = listOf(VideoResolution.P480, VideoResolution.P720),
    val readyForGeneration: Boolean = false,
    val message: String = "Checking FastAPI open-source video backend...",
) {
    companion object {
        const val DEFAULT_BACKEND_URL = "http://10.0.2.2:8000"
    }
}

data class UserProfile(
    val displayName: String = "Sagen Creator",
    val handle: String = "@sagenstudio",
    val bio: String = "Visual storyteller crafting scenes with open-source AI video models.",
)

data class StudioSettings(
    val backendBaseUrl: String = BackendHealthState.DEFAULT_BACKEND_URL,
    val defaultStyle: VideoStyle = VideoStyle.CINEMATIC,
    val defaultDuration: VideoDuration = VideoDuration.SEC_5,
    val defaultResolution: VideoResolution = VideoResolution.P720,
    val autoSaveToCreations: Boolean = true,
    val loopVideoPreview: Boolean = true,
)

data class VideoCreation(
    val jobId: String,
    val mode: GenerationMode,
    val prompt: String,
    val negativePrompt: String? = null,
    val style: VideoStyle,
    val durationSeconds: Int,
    val resolution: VideoResolution,
    val clipCount: Int,
    val status: JobStatus,
    val progress: Int,
    val stageLabel: String,
    val modelId: String? = null,
    val errorCode: String? = null,
    val errorMessage: String? = null,
    val remoteVideoUrl: String? = null,
    val remoteThumbnailUrl: String? = null,
    val localVideoPath: String? = null,
    val sourceImageUri: String? = null,
    val isSavedToCreations: Boolean = true,
    val isFavorite: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis(),
) {
    fun resolveVideoUrl(baseUrl: String): String? {
        if (!localVideoPath.isNullOrBlank()) return localVideoPath
        val rel = remoteVideoUrl ?: return null
        return if (rel.startsWith("http://") || rel.startsWith("https://")) {
            rel
        } else {
            baseUrl.trimEnd('/') + "/" + rel.trimStart('/')
        }
    }

    fun resolveThumbnailUrl(baseUrl: String): String? {
        val rel = remoteThumbnailUrl ?: return null
        return if (rel.startsWith("http://") || rel.startsWith("https://")) {
            rel
        } else {
            baseUrl.trimEnd('/') + "/" + rel.trimStart('/')
        }
    }
}
