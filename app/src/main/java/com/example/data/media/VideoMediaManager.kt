package com.example.data.media

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class VideoMediaManager(private val context: Context) {

    fun savedVideosDir(): File = File(context.filesDir, "videos").apply { mkdirs() }

    fun sharedVideosDir(): File = File(context.cacheDir, "shared_videos").apply { mkdirs() }

    suspend fun exportToDeviceGallery(sourceFile: File, displayName: String): String =
        withContext(Dispatchers.IO) {
            val safeName = displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val fileName = if (safeName.endsWith(".mp4")) safeName else "$safeName.mp4"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/SagenAIVideo")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("Could not create MediaStore entry for video download.")

                resolver.openOutputStream(uri)?.use { out ->
                    sourceFile.inputStream().use { input -> input.copyTo(out) }
                } ?: throw IllegalStateException("Could not write video bytes to MediaStore.")

                val completeValues = ContentValues().apply {
                    put(MediaStore.Video.Media.IS_PENDING, 0)
                }
                resolver.update(uri, completeValues, null, null)
                "Movies/SagenAIVideo/$fileName"
            } else {
                val moviesDir = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)
                    ?: savedVideosDir()
                val dest = File(moviesDir, fileName)
                sourceFile.copyTo(dest, overwrite = true)
                dest.absolutePath
            }
        }

    fun buildShareVideoIntent(videoFile: File, promptTitle: String): Intent {
        val shareTarget = if (videoFile.parentFile == savedVideosDir() || videoFile.parentFile == sharedVideosDir()) {
            videoFile
        } else {
            val copy = File(sharedVideosDir(), videoFile.name)
            videoFile.copyTo(copy, overwrite = true)
            copy
        }

        val authority = "${context.packageName}.fileprovider"
        val contentUri: Uri = FileProvider.getUriForFile(context, authority, shareTarget)
        return Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            putExtra(Intent.EXTRA_TEXT, "Created with SAGEN AI VIDEO — $promptTitle")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    suspend fun computeCacheBytes(): Long = withContext(Dispatchers.IO) {
        val savedSize = savedVideosDir().walkTopDown().filter { it.isFile }.sumOf { it.length() }
        val sharedSize = sharedVideosDir().walkTopDown().filter { it.isFile }.sumOf { it.length() }
        savedSize + sharedSize
    }

    suspend fun clearLocalVideoCache() = withContext(Dispatchers.IO) {
        savedVideosDir().listFiles()?.forEach { it.delete() }
        sharedVideosDir().listFiles()?.forEach { it.delete() }
    }
}
