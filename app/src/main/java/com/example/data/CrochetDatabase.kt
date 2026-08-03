package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CrochetProjectEntity::class,
        PatternSectionEntity::class,
        PatternRoundEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class CrochetDatabase : RoomDatabase() {
    abstract fun crochetDao(): CrochetDao

    companion object {
        @Volatile
        private var INSTANCE: CrochetDatabase? = null

        fun getDatabase(context: Context): CrochetDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CrochetDatabase::class.java,
                    "crochet_studio_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
