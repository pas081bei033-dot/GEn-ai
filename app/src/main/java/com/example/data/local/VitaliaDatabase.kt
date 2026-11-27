package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.DailyCheckInEntity
import com.example.data.model.LifeGoalEntity
import com.example.data.model.MealLogEntity

@Database(
    entities = [
        LifeGoalEntity::class,
        DailyCheckInEntity::class,
        MealLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VitaliaDatabase : RoomDatabase() {
    abstract fun vitaliaDao(): VitaliaDao

    companion object {
        @Volatile
        private var INSTANCE: VitaliaDatabase? = null

        fun getInstance(context: Context): VitaliaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VitaliaDatabase::class.java,
                    "vitalia_wellness.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
