package com.example.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SagenDatabase
import com.example.data.media.VideoMediaManager
import com.example.data.prefs.StudioPreferencesRepository
import com.example.data.remote.SagenApiClient
import com.example.data.repository.SagenVideoRepository
import com.example.domain.BackendHealthState
import com.example.domain.ConnectionState
import com.example.domain.GenerationMode
import com.example.domain.PromptSuggestionItem
import com.example.domain.StudioCatalog
import com.example.domain.StudioSettings
import com.example.domain.UserProfile
import com.example.domain.VideoCreation
import com.example.domain.VideoDuration
import com.example.domain.VideoResolution
import com.example.domain.VideoStyle
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class StudioDraftState(
    val textPrompt: String = "",
    val imagePrompt: String = "",
    val negativePrompt: String = "",
    val selectedStyle: VideoStyle = VideoStyle.CINEMATIC,
    val selectedDuration: VideoDuration = VideoDuration.SEC_5,
    val selectedResolution: VideoResolution = VideoResolution.P720,
    val selectedImageUri: Uri? = null,
    val isSubmitting: Boolean = false,
)

data class MediaTransferState(
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val isPreparingShare: Boolean = false,
)

class SagenStudioViewModel(
    private val repository: SagenVideoRepository,
    private val prefsRepository: StudioPreferencesRepository,
    private val mediaManager: VideoMediaManager,
) : ViewModel() {

    val settings: StateFlow<StudioSettings> = prefsRepository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudioSettings(),
    )

    val profile: StateFlow<UserProfile> = prefsRepository.profileFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserProfile(),
    )

    val allHistory: StateFlow<List<VideoCreation>> = repository.allHistoryFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val savedCreations: StateFlow<List<VideoCreation>> = repository.savedCreationsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    private val _backendHealth = MutableStateFlow(BackendHealthState())
    val backendHealth: StateFlow<BackendHealthState> = _backendHealth.asStateFlow()

    private val _promptSuggestions = MutableStateFlow(StudioCatalog.defaultPromptSuggestions)
    val promptSuggestions: StateFlow<List<PromptSuggestionItem>> = _promptSuggestions.asStateFlow()

    private val _draft = MutableStateFlow(StudioDraftState())
    val draft: StateFlow<StudioDraftState> = _draft.asStateFlow()

    private val _mediaTransfer = MutableStateFlow(MediaTransferState())
    val mediaTransfer: StateFlow<MediaTransferState> = _mediaTransfer.asStateFlow()

    private val _cacheSizeBytes = MutableStateFlow(0L)
    val cacheSizeBytes: StateFlow<Long> = _cacheSizeBytes.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    private var pollingJob: Job? = null

    init {
        viewModelScope.launch {
            val initialSettings = prefsRepository.settingsFlow.first()
            _draft.update {
                it.copy(
                    selectedStyle = initialSettings.defaultStyle,
                    selectedDuration = initialSettings.defaultDuration,
                    selectedResolution = initialSettings.defaultResolution,
                )
            }
            refreshBackendStatus(initialSettings.backendBaseUrl)
            refreshCacheSize()
        }
    }

    fun observeCreation(jobId: String): Flow<VideoCreation?> = repository.observeCreation(jobId)

    fun refreshBackendStatus(customUrl: String? = null) {
        viewModelScope.launch {
            val targetUrl = customUrl ?: settings.value.backendBaseUrl
            _backendHealth.update {
                it.copy(
                    connectionState = ConnectionState.CHECKING,
                    baseUrl = targetUrl,
                    message = "Connecting to $targetUrl...",
                )
            }
            val health = repository.checkBackendHealth(targetUrl)
            _backendHealth.value = health
            if (health.connectionState == ConnectionState.READY || health.connectionState == ConnectionState.DEGRADED) {
                _promptSuggestions.value = repository.fetchPromptSuggestions(targetUrl)
            }
        }
    }

    fun syncHistoryFromBackend() {
        viewModelScope.launch {
            _isSyncing.value = true
            val currentSettings = settings.value
            val result = repository.syncRemoteHistory(
                baseUrl = currentSettings.backendBaseUrl,
                autoSave = currentSettings.autoSaveToCreations,
            )
            _isSyncing.value = false
            result.fold(
                onSuccess = { count ->
                    _snackbarMessages.tryEmit("Synced $count render job(s) from FastAPI backend.")
                },
                onFailure = {
                    _snackbarMessages.tryEmit("Backend offline — showing local device history.")
                },
            )
        }
    }

    // --- Draft mutations ---
    fun updateTextPrompt(value: String) {
        _draft.update { it.copy(textPrompt = value.take(1000)) }
    }

    fun updateImagePrompt(value: String) {
        _draft.update { it.copy(imagePrompt = value.take(1000)) }
    }

    fun updateNegativePrompt(value: String) {
        _draft.update { it.copy(negativePrompt = value.take(500)) }
    }

    fun selectStyle(style: VideoStyle) {
        _draft.update { it.copy(selectedStyle = style) }
    }

    fun selectDuration(duration: VideoDuration) {
        _draft.update { it.copy(selectedDuration = duration) }
    }

    fun selectResolution(resolution: VideoResolution) {
        _draft.update { it.copy(selectedResolution = resolution) }
    }

    fun selectSourceImage(uri: Uri?) {
        _draft.update { it.copy(selectedImageUri = uri) }
    }

    fun applyPromptSuggestion(item: PromptSuggestionItem) {
        _draft.update { current ->
            if (item.mode == GenerationMode.IMAGE_TO_VIDEO) {
                current.copy(
                    imagePrompt = item.prompt,
                    selectedStyle = item.style,
                    selectedDuration = item.recommendedDuration,
                )
            } else {
                current.copy(
                    textPrompt = item.prompt,
                    selectedStyle = item.style,
                    selectedDuration = item.recommendedDuration,
                )
            }
        }
    }

    fun inspirePrompt(mode: GenerationMode) {
        val candidates = _promptSuggestions.value.filter { it.mode == mode }
            .ifEmpty { StudioCatalog.defaultPromptSuggestions }
        val currentPrompt = if (mode == GenerationMode.IMAGE_TO_VIDEO) {
            _draft.value.imagePrompt
        } else {
            _draft.value.textPrompt
        }
        val next = candidates.firstOrNull { it.prompt != currentPrompt } ?: candidates.first()
        applyPromptSuggestion(next)
    }

    // --- Generation Actions ---
    fun startTextToVideoGeneration(onJobCreated: (String) -> Unit) {
        val state = _draft.value
        if (state.textPrompt.trim().length < 3) {
            _snackbarMessages.tryEmit("Please enter a prompt (at least 3 characters).")
            return
        }
        if (state.isSubmitting) return

        viewModelScope.launch {
            _draft.update { it.copy(isSubmitting = true) }
            val currentSettings = settings.value
            val created = repository.submitTextToVideo(
                baseUrl = currentSettings.backendBaseUrl,
                prompt = state.textPrompt,
                negativePrompt = state.negativePrompt,
                style = state.selectedStyle,
                duration = state.selectedDuration,
                resolution = state.selectedResolution,
                autoSave = currentSettings.autoSaveToCreations,
            )
            _draft.update { it.copy(isSubmitting = false) }
            startPollingJob(created.jobId)
            onJobCreated(created.jobId)
        }
    }

    fun startImageToVideoGeneration(onJobCreated: (String) -> Unit) {
        val state = _draft.value
        val imageUri = state.selectedImageUri
        if (imageUri == null) {
            _snackbarMessages.tryEmit("Select a source photo first to animate.")
            return
        }
        val effectivePrompt = state.imagePrompt.trim().ifBlank {
            "Smooth cinematic motion bringing the scene to life with natural depth and lighting"
        }
        if (state.isSubmitting) return

        viewModelScope.launch {
            _draft.update { it.copy(isSubmitting = true) }
            val currentSettings = settings.value
            val created = runCatching {
                repository.submitImageToVideo(
                    baseUrl = currentSettings.backendBaseUrl,
                    imageUri = imageUri,
                    prompt = effectivePrompt,
                    negativePrompt = state.negativePrompt,
                    style = state.selectedStyle,
                    duration = state.selectedDuration,
                    resolution = state.selectedResolution,
                    autoSave = currentSettings.autoSaveToCreations,
                )
            }.onFailure { exc ->
                _snackbarMessages.tryEmit("Image read error: ${exc.localizedMessage ?: "Unsupported file"}")
            }.getOrNull()
            _draft.update { it.copy(isSubmitting = false) }
            if (created != null) {
                startPollingJob(created.jobId)
                onJobCreated(created.jobId)
            }
        }
    }

    fun retryCreation(creation: VideoCreation, onNewJobCreated: (String) -> Unit) {
        viewModelScope.launch {
            val currentSettings = settings.value
            val duration = VideoDuration.fromSeconds(creation.durationSeconds)
            val created = if (creation.mode == GenerationMode.IMAGE_TO_VIDEO && !creation.sourceImageUri.isNullOrBlank()) {
                runCatching {
                    repository.submitImageToVideo(
                        baseUrl = currentSettings.backendBaseUrl,
                        imageUri = Uri.parse(creation.sourceImageUri),
                        prompt = creation.prompt,
                        negativePrompt = creation.negativePrompt,
                        style = creation.style,
                        duration = duration,
                        resolution = creation.resolution,
                        autoSave = currentSettings.autoSaveToCreations,
                    )
                }.getOrElse {
                    _snackbarMessages.tryEmit("Source image permission expired. Re-select photo in Image to Video.")
                    return@launch
                }
            } else {
                repository.submitTextToVideo(
                    baseUrl = currentSettings.backendBaseUrl,
                    prompt = creation.prompt,
                    negativePrompt = creation.negativePrompt,
                    style = creation.style,
                    duration = duration,
                    resolution = creation.resolution,
                    autoSave = currentSettings.autoSaveToCreations,
                )
            }
            startPollingJob(created.jobId)
            onNewJobCreated(created.jobId)
        }
    }

    fun startPollingJob(jobId: String) {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            val baseUrl = settings.value.backendBaseUrl
            while (isActive) {
                val updated = repository.refreshJob(baseUrl, jobId)
                if (updated == null || updated.status.isTerminal) {
                    break
                }
                delay(1500L)
            }
        }
    }

    fun stopPolling() {
        pollingJob?.cancel()
    }

    // --- Video Actions (Download, Share, Save, Delete) ---
    fun downloadVideo(creation: VideoCreation) {
        if (_mediaTransfer.value.isDownloading) return
        viewModelScope.launch {
            _mediaTransfer.update { it.copy(isDownloading = true, downloadProgress = 0.05f) }
            runCatching {
                val savedLocation = repository.downloadVideoToGallery(
                    baseUrl = settings.value.backendBaseUrl,
                    creation = creation,
                ) { progress ->
                    _mediaTransfer.update { it.copy(downloadProgress = progress) }
                }
                refreshCacheSize()
                _snackbarMessages.tryEmit("Video saved to $savedLocation")
            }.onFailure { exc ->
                _snackbarMessages.tryEmit("Download failed: ${exc.localizedMessage ?: "Video unavailable"}")
            }
            _mediaTransfer.update { it.copy(isDownloading = false, downloadProgress = 0f) }
        }
    }

    fun prepareShareIntent(creation: VideoCreation, onReady: (Intent) -> Unit) {
        if (_mediaTransfer.value.isPreparingShare) return
        viewModelScope.launch {
            _mediaTransfer.update { it.copy(isPreparingShare = true) }
            runCatching {
                val localFile = repository.ensureVideoCachedLocally(
                    baseUrl = settings.value.backendBaseUrl,
                    creation = creation,
                )
                refreshCacheSize()
                mediaManager.buildShareVideoIntent(localFile, creation.prompt.take(80))
            }.onSuccess { intent ->
                onReady(intent)
            }.onFailure { exc ->
                _snackbarMessages.tryEmit("Unable to share video: ${exc.localizedMessage ?: "File unavailable"}")
            }
            _mediaTransfer.update { it.copy(isPreparingShare = false) }
        }
    }

    fun toggleFavorite(creation: VideoCreation) {
        viewModelScope.launch {
            repository.toggleFavorite(creation.jobId, creation.isFavorite)
        }
    }

    fun toggleSavedToCreations(creation: VideoCreation) {
        viewModelScope.launch {
            repository.toggleSaved(creation.jobId, creation.isSavedToCreations)
            val msg = if (creation.isSavedToCreations) "Removed from My Creations" else "Saved to My Creations"
            _snackbarMessages.tryEmit(msg)
        }
    }

    fun deleteCreation(creation: VideoCreation) {
        viewModelScope.launch {
            repository.deleteCreation(settings.value.backendBaseUrl, creation.jobId)
            refreshCacheSize()
            _snackbarMessages.tryEmit("Deleted video job.")
        }
    }

    // --- Profile & Settings ---
    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            prefsRepository.updateProfile(profile)
            _snackbarMessages.tryEmit("Creator profile saved.")
        }
    }

    fun updateBackendUrl(url: String) {
        val cleaned = url.trim().trimEnd('/')
        if (!cleaned.startsWith("http://") && !cleaned.startsWith("https://")) {
            _snackbarMessages.tryEmit("Server URL must start with http:// or https://")
            return
        }
        viewModelScope.launch {
            prefsRepository.updateBackendUrl(cleaned)
            refreshBackendStatus(cleaned)
            _snackbarMessages.tryEmit("Backend URL updated.")
        }
    }

    fun updateDefaultStyle(style: VideoStyle) {
        viewModelScope.launch {
            prefsRepository.updateDefaultStyle(style)
            _draft.update { it.copy(selectedStyle = style) }
        }
    }

    fun updateDefaultDuration(duration: VideoDuration) {
        viewModelScope.launch {
            prefsRepository.updateDefaultDuration(duration)
            _draft.update { it.copy(selectedDuration = duration) }
        }
    }

    fun updateDefaultResolution(resolution: VideoResolution) {
        viewModelScope.launch {
            prefsRepository.updateDefaultResolution(resolution)
            _draft.update { it.copy(selectedResolution = resolution) }
        }
    }

    fun updateAutoSave(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.updateAutoSave(enabled) }
    }

    fun updateLoopPreview(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.updateLoopPreview(enabled) }
    }

    fun refreshCacheSize() {
        viewModelScope.launch {
            _cacheSizeBytes.value = mediaManager.computeCacheBytes()
        }
    }

    fun clearVideoCache() {
        viewModelScope.launch {
            mediaManager.clearLocalVideoCache()
            refreshCacheSize()
            _snackbarMessages.tryEmit("Cleared local cached video previews.")
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAllHistory()
            refreshCacheSize()
            _snackbarMessages.tryEmit("Cleared local generation history.")
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val appContext = context.applicationContext
            val db = SagenDatabase.getInstance(appContext)
            val apiClient = SagenApiClient()
            val mediaManager = VideoMediaManager(appContext)
            val repository = SagenVideoRepository(
                context = appContext,
                dao = db.videoCreationDao(),
                apiClient = apiClient,
                mediaManager = mediaManager,
            )
            val prefs = StudioPreferencesRepository(appContext)
            return SagenStudioViewModel(repository, prefs, mediaManager) as T
        }
    }
}
