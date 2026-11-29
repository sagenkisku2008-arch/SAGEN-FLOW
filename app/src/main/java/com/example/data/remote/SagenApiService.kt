package com.example.data.remote

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface SagenApiService {
    @GET("api/v1/health")
    suspend fun getHealth(): HardwareStatusDto

    @GET("api/v1/prompts/suggestions")
    suspend fun getPromptSuggestions(
        @Query("style") style: String? = null,
        @Query("mode") mode: String? = null,
    ): List<PromptSuggestionDto>

    @POST("api/v1/jobs/text-to-video")
    suspend fun submitTextToVideo(@Body request: TextToVideoRequestDto): JobDto

    @Multipart
    @POST("api/v1/jobs/image-to-video")
    suspend fun submitImageToVideo(
        @Part image: MultipartBody.Part,
        @Part("prompt") prompt: RequestBody,
        @Part("negative_prompt") negativePrompt: RequestBody?,
        @Part("style") style: RequestBody,
        @Part("duration_seconds") durationSeconds: RequestBody,
        @Part("resolution") resolution: RequestBody,
    ): JobDto

    @GET("api/v1/jobs")
    suspend fun listJobs(@Query("limit") limit: Int = 50): JobListDto

    @GET("api/v1/jobs/{jobId}")
    suspend fun getJob(@Path("jobId") jobId: String): JobDto

    @DELETE("api/v1/jobs/{jobId}")
    suspend fun deleteJob(@Path("jobId") jobId: String)
}
