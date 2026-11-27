package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "life_goals")
data class LifeGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val pillar: String,
    val targetValue: Float,
    val currentValue: Float = 0f,
    val unit: String,
    val stepValue: Float = 1f,
    val streakDays: Int = 0,
    val isCompletedToday: Boolean = false,
    val lastUpdatedDate: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_checkins")
data class DailyCheckInEntity(
    @PrimaryKey val dateIso: String,
    val waterMl: Int = 0,
    val moveMinutes: Int = 0,
    val nourishPlates: Int = 0,
    val mindfulMinutes: Int = 0,
    val sleepHours: Float = 0f,
    val sleepQuality: Int = 4,
    val moodName: String? = null,
    val goalsCompletedCount: Int = 0,
    val vitalityScore: Int = 0
)

@Entity(tableName = "meal_logs")
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateIso: String,
    val presetId: String,
    val title: String,
    val category: String,
    val vitalityPoints: Int = 1,
    val loggedAt: Long = System.currentTimeMillis()
)
