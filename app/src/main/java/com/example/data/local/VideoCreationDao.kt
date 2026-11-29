package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoCreationDao {
    @Query("SELECT * FROM video_creations ORDER BY createdAtMillis DESC")
    fun observeAllHistory(): Flow<List<VideoCreationEntity>>

    @Query("SELECT * FROM video_creations WHERE status = 'completed' AND isSavedToCreations = 1 ORDER BY createdAtMillis DESC")
    fun observeSavedCreations(): Flow<List<VideoCreationEntity>>

    @Query("SELECT * FROM video_creations WHERE jobId = :jobId LIMIT 1")
    fun observeById(jobId: String): Flow<VideoCreationEntity?>

    @Query("SELECT * FROM video_creations WHERE jobId = :jobId LIMIT 1")
    suspend fun getById(jobId: String): VideoCreationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: VideoCreationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<VideoCreationEntity>)

    @Query("UPDATE video_creations SET isFavorite = :favorite WHERE jobId = :jobId")
    suspend fun updateFavorite(jobId: String, favorite: Boolean)

    @Query("UPDATE video_creations SET isSavedToCreations = :saved WHERE jobId = :jobId")
    suspend fun updateSaved(jobId: String, saved: Boolean)

    @Query("UPDATE video_creations SET localVideoPath = :localPath WHERE jobId = :jobId")
    suspend fun updateLocalVideoPath(jobId: String, localPath: String)

    @Query("DELETE FROM video_creations WHERE jobId = :jobId")
    suspend fun deleteById(jobId: String)

    @Query("DELETE FROM video_creations")
    suspend fun clearAll()
}
