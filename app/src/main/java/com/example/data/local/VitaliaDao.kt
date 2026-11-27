package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.DailyCheckInEntity
import com.example.data.model.LifeGoalEntity
import com.example.data.model.MealLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VitaliaDao {
    @Query("SELECT * FROM life_goals ORDER BY isCompletedToday ASC, createdAt ASC")
    fun observeAllGoals(): Flow<List<LifeGoalEntity>>

    @Query("SELECT * FROM life_goals")
    suspend fun getAllGoalsOnce(): List<LifeGoalEntity>

    @Query("SELECT COUNT(*) FROM life_goals")
    suspend fun getGoalCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: LifeGoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<LifeGoalEntity>)

    @Update
    suspend fun updateGoal(goal: LifeGoalEntity)

    @Update
    suspend fun updateGoals(goals: List<LifeGoalEntity>)

    @Query("DELETE FROM life_goals WHERE id = :goalId")
    suspend fun deleteGoalById(goalId: Long)

    @Query("SELECT * FROM daily_checkins WHERE dateIso = :dateIso LIMIT 1")
    fun observeCheckIn(dateIso: String): Flow<DailyCheckInEntity?>

    @Query("SELECT * FROM daily_checkins WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getCheckInOnce(dateIso: String): DailyCheckInEntity?

    @Query("SELECT * FROM daily_checkins WHERE dateIso IN (:dateIsos) ORDER BY dateIso ASC")
    fun observeCheckInsForDates(dateIsos: List<String>): Flow<List<DailyCheckInEntity>>

    @Query("SELECT * FROM daily_checkins ORDER BY dateIso DESC LIMIT 30")
    fun observeRecentCheckIns(): Flow<List<DailyCheckInEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCheckIn(checkIn: DailyCheckInEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCheckIns(checkIns: List<DailyCheckInEntity>)

    @Query("SELECT * FROM meal_logs WHERE dateIso = :dateIso ORDER BY loggedAt DESC")
    fun observeMealsForDate(dateIso: String): Flow<List<MealLogEntity>>

    @Query("SELECT COUNT(*) FROM meal_logs WHERE dateIso = :dateIso")
    suspend fun getMealCountForDate(dateIso: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeals(meals: List<MealLogEntity>)

    @Query("DELETE FROM meal_logs WHERE id = :mealId")
    suspend fun deleteMealById(mealId: Long)
}
