package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SymptomRecord::class, FoodRecord::class, MedicationRecord::class],
    version = 1,
    exportSchema = false
)
abstract class GerdDatabase : RoomDatabase() {
    abstract fun gerdDao(): GerdDao

    companion object {
        @Volatile
        private var INSTANCE: GerdDatabase? = null

        fun getDatabase(context: Context): GerdDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GerdDatabase::class.java,
                    "gerd_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
