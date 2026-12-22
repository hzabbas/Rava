package com.rava.music.data.repository

import androidx.compose.ui.graphics.Color
import com.rava.music.data.local.CategoryDao
import com.rava.music.data.local.CategoryEntity
import com.rava.music.data.local.TrackCategoryEntity
import com.rava.music.domain.model.Category
import com.rava.music.domain.model.CategoryColors
import com.rava.music.domain.model.CategoryIcons
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class CategoryRepository(private val dao: CategoryDao) {

    val categories: Flow<List<Category>> = combine(
        dao.observeCategories(),
        dao.observeTrackCounts(),
    ) { entities, counts ->
        val countById = counts.associate { it.categoryId to it.count }
        entities.map { it.toDomain(countById[it.id] ?: 0) }
    }

    suspend fun ensureDefaults() {
        if (dao.getCategories().isNotEmpty()) return
        DefaultCategories.forEachIndexed { index, (name, color, icon) ->
            dao.insert(
                CategoryEntity(
                    name = name,
                    colorArgb = color.value.toLong(),
                    iconKey = icon,
                    position = index,
                ),
            )
        }
    }

    suspend fun addCategory(name: String, color: Color, iconKey: String): Long {
        val position = (dao.getCategories().maxOfOrNull { it.position } ?: -1) + 1
        return dao.insert(
            CategoryEntity(
                name = name,
                colorArgb = color.value.toLong(),
                iconKey = iconKey,
                position = position,
            ),
        )
    }

    suspend fun updateCategory(category: Category) {
        dao.update(
            CategoryEntity(
                id = category.id,
                name = category.name,
                colorArgb = category.color.value.toLong(),
                iconKey = category.iconKey,
                position = category.position,
            ),
        )
    }

    suspend fun deleteCategory(category: Category) {
        dao.delete(
            CategoryEntity(
                id = category.id,
                name = category.name,
                colorArgb = category.color.value.toLong(),
                iconKey = category.iconKey,
                position = category.position,
            ),
        )
    }

    suspend fun assignTrack(trackId: Long, categoryId: Long) {
        dao.assignTrack(
            TrackCategoryEntity(
                trackId = trackId,
                categoryId = categoryId,
                assignedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun unassignTrack(trackId: Long, categoryId: Long) =
        dao.unassignTrack(trackId, categoryId)

    suspend fun categoryIdsForTrack(trackId: Long): List<Long> =
        dao.categoryIdsForTrack(trackId)

    fun trackIdsIn(categoryId: Long): Flow<List<Long>> = dao.observeTrackIds(categoryId)

    suspend fun categoryById(id: Long): Category? =
        dao.getCategory(id)?.toDomain(0)

    private fun CategoryEntity.toDomain(trackCount: Int) = Category(
        id = id,
        name = name,
        color = Color(colorArgb.toULong()),
        iconKey = iconKey,
        position = position,
        trackCount = trackCount,
    )

    companion object {
        /** Default categories created on first launch. */
        val DefaultCategories: List<Triple<String, Color, String>> = listOf(
            Triple("Chill", CategoryColors.all[0], CategoryIcons.CHILL),
            Triple("Drive", CategoryColors.all[1], CategoryIcons.DRIVE),
            Triple("Workout", CategoryColors.all[2], CategoryIcons.WORKOUT),
            Triple("Focus", CategoryColors.all[3], CategoryIcons.FOCUS),
            Triple("Sad", CategoryColors.all[4], CategoryIcons.SAD),
            Triple("Party", CategoryColors.all[5], CategoryIcons.PARTY),
        )
    }
}
