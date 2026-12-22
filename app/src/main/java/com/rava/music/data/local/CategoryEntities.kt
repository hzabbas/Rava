package com.rava.music.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorArgb: Long,
    val iconKey: String,
    val position: Int,
)

/**
 * Many-to-many link between a MediaStore track id and a category. Track ids
 * live in MediaStore, not in this database, so only the category side is a
 * real foreign key (with cascade delete).
 */
@Entity(
    tableName = "track_categories",
    primaryKeys = ["trackId", "categoryId"],
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("categoryId")],
)
data class TrackCategoryEntity(
    val trackId: Long,
    val categoryId: Long,
    val assignedAt: Long,
)
