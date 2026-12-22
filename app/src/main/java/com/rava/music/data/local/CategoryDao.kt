package com.rava.music.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class CategoryTrackCount(
    val categoryId: Long,
    val count: Int,
)

@Dao
interface CategoryDao {

    @Query("SELECT * FROM categories ORDER BY position ASC, id ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY position ASC, id ASC")
    suspend fun getCategories(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategory(id: Long): CategoryEntity?

    @Query(
        "SELECT categoryId, COUNT(*) AS count FROM track_categories GROUP BY categoryId",
    )
    fun observeTrackCounts(): Flow<List<CategoryTrackCount>>

    @Insert
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)

    @Delete
    suspend fun delete(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun assignTrack(link: TrackCategoryEntity)

    @Query("DELETE FROM track_categories WHERE trackId = :trackId AND categoryId = :categoryId")
    suspend fun unassignTrack(trackId: Long, categoryId: Long)

    @Query("SELECT categoryId FROM track_categories WHERE trackId = :trackId")
    suspend fun categoryIdsForTrack(trackId: Long): List<Long>

    @Query("SELECT trackId FROM track_categories WHERE categoryId = :categoryId")
    fun observeTrackIds(categoryId: Long): Flow<List<Long>>
}
