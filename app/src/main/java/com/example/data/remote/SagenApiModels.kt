package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class HardwareStatusDto(
    @Json(name = "status") val status: String,
    @Json(name = "gpu_available") val gpuAvailable: Boolean,
    @Json(name = "gpu_name") val gpuName: String? = null,
    @Json(name = "vram_gb") val vramGb: Double? = null,
    @Json(name = "ffmpeg_available") val ffmpegAvailable: Boolean,
    @Json(name = "ffmpeg_version") val ffmpegVersion: String? = null,
    @Json(name = "diffusers_available") val diffusersAvailable: Boolean,
    @Json(name = "t2v_model_id") val t2vModelId: String,
    @Json(name = "i2v_model_id") val i2vModelId: String,
    @Json(name = "supported_resolutions") val supportedResolutions: List<String> = emptyList(),
    @Json(name = "supported_durations") val supportedDurations: List<Int> = emptyList(),
    @Json(name = "ready_for_generation") val readyForGeneration: Boolean,
    @Json(name = "message") val message: String,
)

@JsonClass(generateAdapter = true)
data class TextToVideoRequestDto(
    @Json(name = "prompt") val prompt: String,
    @Json(name = "negative_prompt") val negativePrompt: String? = null,
    @Json(name = "style") val style: String,
    @Json(name = "duration_seconds") val durationSeconds: Int,
    @Json(name = "resolution") val resolution: String,
    @Json(name = "seed") val seed: Int? = null,
)

@JsonClass(generateAdapter = true)
data class JobDto(
    @Json(name = "job_id") val jobId: String,
    @Json(name = "mode") val mode: String,
    @Json(name = "prompt") val prompt: String,
    @Json(name = "negative_prompt") val negativePrompt: String? = null,
    @Json(name = "style") val style: String,
    @Json(name = "duration_seconds") val durationSeconds: Int,
    @Json(name = "resolution") val resolution: String,
    @Json(name = "clip_count") val clipCount: Int,
    @Json(name = "status") val status: String,
    @Json(name = "progress") val progress: Int,
    @Json(name = "stage_label") val stageLabel: String,
    @Json(name = "model_id") val modelId: String? = null,
    @Json(name = "error_code") val errorCode: String? = null,
    @Json(name = "error_message") val errorMessage: String? = null,
    @Json(name = "video_url") val videoUrl: String? = null,
    @Json(name = "thumbnail_url") val thumbnailUrl: String? = null,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String,
)

@JsonClass(generateAdapter = true)
data class JobListDto(
    @Json(name = "jobs") val jobs: List<JobDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class PromptSuggestionDto(
    @Json(name = "id") val id: String,
    @Json(name = "title") val title: String,
    @Json(name = "prompt") val prompt: String,
    @Json(name = "style") val style: String,
    @Json(name = "mode") val mode: String,
    @Json(name = "recommended_duration") val recommendedDuration: Int,
)
