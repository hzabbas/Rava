package com.rava.music.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CategoryEntity::class, TrackCategoryEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class RavaDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao

    companion object {
        fun build(context: Context): RavaDatabase =
            Room.databaseBuilder(context, RavaDatabase::class.java, "rava.db")
                .build()
    }
}
