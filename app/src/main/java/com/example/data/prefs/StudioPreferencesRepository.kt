package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.BackendHealthState
import com.example.domain.StudioSettings
import com.example.domain.UserProfile
import com.example.domain.VideoDuration
import com.example.domain.VideoResolution
import com.example.domain.VideoStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sagen_studio_prefs"
)

class StudioPreferencesRepository(private val context: Context) {

    private object Keys {
        val BACKEND_URL = stringPreferencesKey("backend_base_url")
        val DEFAULT_STYLE = stringPreferencesKey("default_style")
        val DEFAULT_DURATION = intPreferencesKey("default_duration")
        val DEFAULT_RESOLUTION = stringPreferencesKey("default_resolution")
        val AUTO_SAVE = booleanPreferencesKey("auto_save_creations")
        val LOOP_PREVIEW = booleanPreferencesKey("loop_video_preview")

        val PROFILE_NAME = stringPreferencesKey("profile_display_name")
        val PROFILE_HANDLE = stringPreferencesKey("profile_handle")
        val PROFILE_BIO = stringPreferencesKey("profile_bio")
    }

    val settingsFlow: Flow<StudioSettings> = context.studioDataStore.data.map { prefs ->
        StudioSettings(
            backendBaseUrl = prefs[Keys.BACKEND_URL]?.takeIf { it.isNotBlank() }
                ?: BackendHealthState.DEFAULT_BACKEND_URL,
            defaultStyle = VideoStyle.fromApi(prefs[Keys.DEFAULT_STYLE]),
            defaultDuration = VideoDuration.fromSeconds(prefs[Keys.DEFAULT_DURATION] ?: 5),
            defaultResolution = VideoResolution.fromApi(prefs[Keys.DEFAULT_RESOLUTION]),
            autoSaveToCreations = prefs[Keys.AUTO_SAVE] ?: true,
            loopVideoPreview = prefs[Keys.LOOP_PREVIEW] ?: true,
        )
    }

    val profileFlow: Flow<UserProfile> = context.studioDataStore.data.map { prefs ->
        UserProfile(
            displayName = prefs[Keys.PROFILE_NAME]?.takeIf { it.isNotBlank() } ?: "Sagen Creator",
            handle = prefs[Keys.PROFILE_HANDLE]?.takeIf { it.isNotBlank() } ?: "@sagenstudio",
            bio = prefs[Keys.PROFILE_BIO]?.takeIf { it.isNotBlank() }
                ?: "Visual storyteller crafting scenes with open-source AI video models.",
        )
    }

    suspend fun updateBackendUrl(url: String) {
        val cleaned = url.trim().trimEnd('/')
        if (cleaned.isNotBlank()) {
            context.studioDataStore.edit { it[Keys.BACKEND_URL] = cleaned }
        }
    }

    suspend fun updateDefaultStyle(style: VideoStyle) {
        context.studioDataStore.edit { it[Keys.DEFAULT_STYLE] = style.apiValue }
    }

    suspend fun updateDefaultDuration(duration: VideoDuration) {
        context.studioDataStore.edit { it[Keys.DEFAULT_DURATION] = duration.seconds }
    }

    suspend fun updateDefaultResolution(resolution: VideoResolution) {
        context.studioDataStore.edit { it[Keys.DEFAULT_RESOLUTION] = resolution.apiValue }
    }

    suspend fun updateAutoSave(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.AUTO_SAVE] = enabled }
    }

    suspend fun updateLoopPreview(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.LOOP_PREVIEW] = enabled }
    }

    suspend fun updateProfile(profile: UserProfile) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.PROFILE_NAME] = profile.displayName.trim().ifBlank { "Sagen Creator" }
            prefs[Keys.PROFILE_HANDLE] = profile.handle.trim().ifBlank { "@sagenstudio" }
            prefs[Keys.PROFILE_BIO] = profile.bio.trim()
        }
    }
}
