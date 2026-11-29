package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.VideoCreationDao
import com.example.data.local.VideoCreationEntity
import com.example.data.media.VideoMediaManager
import com.example.data.remote.JobDto
import com.example.data.remote.SagenApiClient
import com.example.data.remote.TextToVideoRequestDto
import com.example.domain.BackendHealthState
import com.example.domain.ConnectionState
import com.example.domain.GenerationMode
import com.example.domain.JobStatus
import com.example.domain.PromptSuggestionItem
import com.example.domain.StudioCatalog
import com.example.domain.VideoCreation
import com.example.domain.VideoDuration
import com.example.domain.VideoResolution
import com.example.domain.VideoStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

class SagenVideoRepository(
    private val context: Context,
    private val dao: VideoCreationDao,
    private val apiClient: SagenApiClient,
    private val mediaManager: VideoMediaManager,
) {
    val allHistoryFlow: Flow<List<VideoCreation>> =
        dao.observeAllHistory().map { list -> list.map { it.toDomain() } }

    val savedCreationsFlow: Flow<List<VideoCreation>> =
        dao.observeSavedCreations().map { list -> list.map { it.toDomain() } }

    fun observeCreation(jobId: String): Flow<VideoCreation?> =
        dao.observeById(jobId).map { it?.toDomain() }

    suspend fun checkBackendHealth(baseUrl: String): BackendHealthState = withContext(Dispatchers.IO) {
        try {
            val dto = apiClient.serviceFor(baseUrl).getHealth()
            val resolutions = dto.supportedResolutions
                .map { VideoResolution.fromApi(it) }
                .ifEmpty { listOf(VideoResolution.P480) }
            BackendHealthState(
                connectionState = if (dto.readyForGeneration) ConnectionState.READY else ConnectionState.DEGRADED,
                baseUrl = baseUrl,
                gpuAvailable = dto.gpuAvailable,
                gpuName = dto.gpuName,
                vramGb = dto.vramGb,
                ffmpegAvailable = dto.ffmpegAvailable,
                ffmpegVersion = dto.ffmpegVersion,
                diffusersAvailable = dto.diffusersAvailable,
                t2vModelId = dto.t2vModelId,
                i2vModelId = dto.i2vModelId,
                supportedResolutions = resolutions,
                readyForGeneration = dto.readyForGeneration,
                message = dto.message,
            )
        } catch (exc: Exception) {
            BackendHealthState(
                connectionState = ConnectionState.UNREACHABLE,
                baseUrl = baseUrl,
                gpuAvailable = false,
                ffmpegAvailable = false,
                diffusersAvailable = false,
                supportedResolutions = listOf(VideoResolution.P480, VideoResolution.P720, VideoResolution.P1080),
                readyForGeneration = false,
                message = "Cannot connect to $baseUrl (${exc.localizedMessage ?: "server offline"}). Start the SAGEN FastAPI Python backend or update the URL in Settings.",
            )
        }
    }

    suspend fun fetchPromptSuggestions(baseUrl: String): List<PromptSuggestionItem> = withContext(Dispatchers.IO) {
        try {
            val remote = apiClient.serviceFor(baseUrl).getPromptSuggestions()
            if (remote.isEmpty()) {
                StudioCatalog.defaultPromptSuggestions
            } else {
                remote.map { dto ->
                    PromptSuggestionItem(
                        id = dto.id,
                        title = dto.title,
                        prompt = dto.prompt,
                        style = VideoStyle.fromApi(dto.style),
                        mode = GenerationMode.fromApi(dto.mode),
                        recommendedDuration = VideoDuration.fromSeconds(dto.recommendedDuration),
                    )
                }
            }
        } catch (_: Exception) {
            StudioCatalog.defaultPromptSuggestions
        }
    }

    suspend fun submitTextToVideo(
        baseUrl: String,
        prompt: String,
        negativePrompt: String?,
        style: VideoStyle,
        duration: VideoDuration,
        resolution: VideoResolution,
        autoSave: Boolean,
    ): VideoCreation = withContext(Dispatchers.IO) {
        try {
            val dto = apiClient.serviceFor(baseUrl).submitTextToVideo(
                TextToVideoRequestDto(
                    prompt = prompt.trim(),
                    negativePrompt = negativePrompt?.trim()?.takeIf { it.isNotBlank() },
                    style = style.apiValue,
                    durationSeconds = duration.seconds,
                    resolution = resolution.apiValue,
                )
            )
            val entity = dto.toEntity(
                existing = null,
                sourceImageUri = null,
                defaultSaved = autoSave,
            )
            dao.upsert(entity)
            entity.toDomain()
        } catch (exc: Exception) {
            val failed = buildUnavailableLocalRecord(
                mode = GenerationMode.TEXT_TO_VIDEO,
                prompt = prompt.trim(),
                negativePrompt = negativePrompt?.trim()?.takeIf { it.isNotBlank() },
                style = style,
                duration = duration,
                resolution = resolution,
                sourceImageUri = null,
                errorCode = "BACKEND_UNREACHABLE",
                errorMessage = "Could not submit job to FastAPI backend ($baseUrl): ${exc.localizedMessage ?: "Connection refused"}. Verify the Python server & GPU are running. No fake video was generated.",
            )
            dao.upsert(VideoCreationEntity.fromDomain(failed))
            failed
        }
    }

    suspend fun submitImageToVideo(
        baseUrl: String,
        imageUri: Uri,
        prompt: String,
        negativePrompt: String?,
        style: VideoStyle,
        duration: VideoDuration,
        resolution: VideoResolution,
        autoSave: Boolean,
    ): VideoCreation = withContext(Dispatchers.IO) {
        val rawBytes = context.contentResolver.openInputStream(imageUri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Unable to read selected image from device.")
        val mimeType = context.contentResolver.getType(imageUri) ?: "image/jpeg"
        val filePart = MultipartBody.Part.createFormData(
            name = "image",
            filename = "source_${System.currentTimeMillis()}.jpg",
            body = rawBytes.toRequestBody(mimeType.toMediaTypeOrNull()),
        )
        val textPlain = "text/plain".toMediaTypeOrNull()

        try {
            val dto = apiClient.serviceFor(baseUrl).submitImageToVideo(
                image = filePart,
                prompt = prompt.trim().toRequestBody(textPlain),
                negativePrompt = negativePrompt?.trim()?.takeIf { it.isNotBlank() }?.toRequestBody(textPlain),
                style = style.apiValue.toRequestBody(textPlain),
                durationSeconds = duration.seconds.toString().toRequestBody(textPlain),
                resolution = resolution.apiValue.toRequestBody(textPlain),
            )
            val entity = dto.toEntity(
                existing = null,
                sourceImageUri = imageUri.toString(),
                defaultSaved = autoSave,
            )
            dao.upsert(entity)
            entity.toDomain()
        } catch (exc: Exception) {
            val failed = buildUnavailableLocalRecord(
                mode = GenerationMode.IMAGE_TO_VIDEO,
                prompt = prompt.trim(),
                negativePrompt = negativePrompt?.trim()?.takeIf { it.isNotBlank() },
                style = style,
                duration = duration,
                resolution = resolution,
                sourceImageUri = imageUri.toString(),
                errorCode = "BACKEND_UNREACHABLE",
                errorMessage = "Could not upload image to FastAPI backend ($baseUrl): ${exc.localizedMessage ?: "Connection refused"}. Start the Python GPU backend to animate photos. No fake video was generated.",
            )
            dao.upsert(VideoCreationEntity.fromDomain(failed))
            failed
        }
    }

    suspend fun refreshJob(baseUrl: String, jobId: String): VideoCreation? = withContext(Dispatchers.IO) {
        val existing = dao.getById(jobId)
        if (jobId.startsWith("local_err_")) {
            return@withContext existing?.toDomain()
        }
        try {
            val dto = apiClient.serviceFor(baseUrl).getJob(jobId)
            val updated = dto.toEntity(
                existing = existing,
                sourceImageUri = existing?.sourceImageUri,
                defaultSaved = existing?.isSavedToCreations ?: true,
            )
            dao.upsert(updated)
            updated.toDomain()
        } catch (_: Exception) {
            existing?.toDomain()
        }
    }

    suspend fun syncRemoteHistory(baseUrl: String, autoSave: Boolean): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val remoteJobs = apiClient.serviceFor(baseUrl).listJobs(limit = 100).jobs
            val entities = remoteJobs.map { dto ->
                val existing = dao.getById(dto.jobId)
                dto.toEntity(
                    existing = existing,
                    sourceImageUri = existing?.sourceImageUri,
                    defaultSaved = existing?.isSavedToCreations ?: autoSave,
                )
            }
            if (entities.isNotEmpty()) {
                dao.upsertAll(entities)
            }
            Result.success(entities.size)
        } catch (exc: Exception) {
            Result.failure(exc)
        }
    }

    suspend fun ensureVideoCachedLocally(
        baseUrl: String,
        creation: VideoCreation,
        onProgress: (Float) -> Unit = {},
    ): File = withContext(Dispatchers.IO) {
        creation.localVideoPath?.let { path ->
            val existing = File(path)
            if (existing.exists() && existing.length() > 0L) {
                onProgress(1f)
                return@withContext existing
            }
        }
        val remoteUrl = creation.resolveVideoUrl(baseUrl)
            ?: throw IllegalStateException("This generation has no rendered video file available.")
        val destFile = File(mediaManager.savedVideosDir(), "sagen_${creation.jobId.take(12)}.mp4")
        apiClient.downloadFile(remoteUrl, destFile, onProgress)
        dao.updateLocalVideoPath(creation.jobId, destFile.absolutePath)
        destFile
    }

    suspend fun downloadVideoToGallery(
        baseUrl: String,
        creation: VideoCreation,
        onProgress: (Float) -> Unit = {},
    ): String {
        val localFile = ensureVideoCachedLocally(baseUrl, creation, onProgress)
        return mediaManager.exportToDeviceGallery(localFile, "sagen_ai_${creation.jobId.take(8)}.mp4")
    }

    suspend fun toggleFavorite(jobId: String, currentValue: Boolean) {
        dao.updateFavorite(jobId, !currentValue)
    }

    suspend fun toggleSaved(jobId: String, currentValue: Boolean) {
        dao.updateSaved(jobId, !currentValue)
    }

    suspend fun deleteCreation(baseUrl: String, jobId: String) = withContext(Dispatchers.IO) {
        val existing = dao.getById(jobId)
        existing?.localVideoPath?.let { File(it).delete() }
        dao.deleteById(jobId)
        if (!jobId.startsWith("local_err_")) {
            runCatching { apiClient.serviceFor(baseUrl).deleteJob(jobId) }
        }
    }

    suspend fun clearAllHistory() = withContext(Dispatchers.IO) {
        dao.clearAll()
        mediaManager.clearLocalVideoCache()
    }

    private fun buildUnavailableLocalRecord(
        mode: GenerationMode,
        prompt: String,
        negativePrompt: String?,
        style: VideoStyle,
        duration: VideoDuration,
        resolution: VideoResolution,
        sourceImageUri: String?,
        errorCode: String,
        errorMessage: String,
    ): VideoCreation {
        val now = System.currentTimeMillis()
        return VideoCreation(
            jobId = "local_err_${UUID.randomUUID().toString().replace("-", "").take(12)}",
            mode = mode,
            prompt = prompt,
            negativePrompt = negativePrompt,
            style = style,
            durationSeconds = duration.seconds,
            resolution = resolution,
            clipCount = duration.estimatedClips,
            status = JobStatus.UNAVAILABLE,
            progress = 0,
            stageLabel = "Backend server unreachable",
            modelId = null,
            errorCode = errorCode,
            errorMessage = errorMessage,
            sourceImageUri = sourceImageUri,
            isSavedToCreations = false,
            isFavorite = false,
            createdAtMillis = now,
            updatedAtMillis = now,
        )
    }

    private fun JobDto.toEntity(
        existing: VideoCreationEntity?,
        sourceImageUri: String?,
        defaultSaved: Boolean,
    ): VideoCreationEntity = VideoCreationEntity(
        jobId = jobId,
        mode = mode,
        prompt = prompt,
        negativePrompt = negativePrompt,
        style = style,
        durationSeconds = durationSeconds,
        resolution = resolution,
        clipCount = clipCount,
        status = status,
        progress = progress,
        stageLabel = stageLabel,
        modelId = modelId,
        errorCode = errorCode,
        errorMessage = errorMessage,
        remoteVideoUrl = videoUrl,
        remoteThumbnailUrl = thumbnailUrl,
        localVideoPath = existing?.localVideoPath,
        sourceImageUri = sourceImageUri ?: existing?.sourceImageUri,
        isSavedToCreations = existing?.isSavedToCreations ?: defaultSaved,
        isFavorite = existing?.isFavorite ?: false,
        createdAtMillis = parseIsoTimestamp(createdAt) ?: existing?.createdAtMillis ?: System.currentTimeMillis(),
        updatedAtMillis = parseIsoTimestamp(updatedAt) ?: System.currentTimeMillis(),
    )

    private fun parseIsoTimestamp(iso: String): Long? {
        val formats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
        )
        for (pattern in formats) {
            runCatching {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                return sdf.parse(iso)?.time
            }
        }
        return null
    }
}
