package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.GenerationMode
import com.example.domain.JobStatus
import com.example.domain.VideoCreation
import com.example.domain.VideoResolution
import com.example.domain.VideoStyle

@Entity(tableName = "video_creations")
data class VideoCreationEntity(
    @PrimaryKey val jobId: String,
    val mode: String,
    val prompt: String,
    val negativePrompt: String?,
    val style: String,
    val durationSeconds: Int,
    val resolution: String,
    val clipCount: Int,
    val status: String,
    val progress: Int,
    val stageLabel: String,
    val modelId: String?,
    val errorCode: String?,
    val errorMessage: String?,
    val remoteVideoUrl: String?,
    val remoteThumbnailUrl: String?,
    val localVideoPath: String?,
    val sourceImageUri: String?,
    val isSavedToCreations: Boolean,
    val isFavorite: Boolean,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
) {
    fun toDomain(): VideoCreation = VideoCreation(
        jobId = jobId,
        mode = GenerationMode.fromApi(mode),
        prompt = prompt,
        negativePrompt = negativePrompt,
        style = VideoStyle.fromApi(style),
        durationSeconds = durationSeconds,
        resolution = VideoResolution.fromApi(resolution),
        clipCount = clipCount,
        status = JobStatus.fromApi(status),
        progress = progress,
        stageLabel = stageLabel,
        modelId = modelId,
        errorCode = errorCode,
        errorMessage = errorMessage,
        remoteVideoUrl = remoteVideoUrl,
        remoteThumbnailUrl = remoteThumbnailUrl,
        localVideoPath = localVideoPath,
        sourceImageUri = sourceImageUri,
        isSavedToCreations = isSavedToCreations,
        isFavorite = isFavorite,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis,
    )

    companion object {
        fun fromDomain(item: VideoCreation): VideoCreationEntity = VideoCreationEntity(
            jobId = item.jobId,
            mode = item.mode.apiValue,
            prompt = item.prompt,
            negativePrompt = item.negativePrompt,
            style = item.style.apiValue,
            durationSeconds = item.durationSeconds,
            resolution = item.resolution.apiValue,
            clipCount = item.clipCount,
            status = item.status.apiValue,
            progress = item.progress,
            stageLabel = item.stageLabel,
            modelId = item.modelId,
            errorCode = item.errorCode,
            errorMessage = item.errorMessage,
            remoteVideoUrl = item.remoteVideoUrl,
            remoteThumbnailUrl = item.remoteThumbnailUrl,
            localVideoPath = item.localVideoPath,
            sourceImageUri = item.sourceImageUri,
            isSavedToCreations = item.isSavedToCreations,
            isFavorite = item.isFavorite,
            createdAtMillis = item.createdAtMillis,
            updatedAtMillis = item.updatedAtMillis,
        )
    }
}
