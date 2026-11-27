package com.example.data.repository

import com.example.data.local.DailyTargets
import com.example.data.local.PreferencesManager
import com.example.data.local.VitaliaDao
import com.example.data.model.DailyCheckInEntity
import com.example.data.model.LifeGoalEntity
import com.example.data.model.LifePillar
import com.example.data.model.MealLogEntity
import com.example.data.model.MealPreset
import com.example.data.model.MoodType
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

data class DaySlot(
    val dateIso: String,
    val dayInitial: String,
    val dayNumber: String,
    val isToday: Boolean
)

class VitaliaRepository(
    private val dao: VitaliaDao,
    private val prefs: PreferencesManager
) {
    val allGoals: Flow<List<LifeGoalEntity>> = dao.observeAllGoals()
    val targets: Flow<DailyTargets> = prefs.targetsFlow
    val themeMode: Flow<ThemeMode> = prefs.themeModeFlow
    val recentCheckIns: Flow<List<DailyCheckInEntity>> = dao.observeRecentCheckIns()

    fun observeCheckIn(dateIso: String): Flow<DailyCheckInEntity?> = dao.observeCheckIn(dateIso)

    fun observeCheckInsForDates(dateIsos: List<String>): Flow<List<DailyCheckInEntity>> =
        dao.observeCheckInsForDates(dateIsos)

    fun observeMealsForDate(dateIso: String): Flow<List<MealLogEntity>> =
        dao.observeMealsForDate(dateIso)

    fun todayIso(): String = offsetIso(0)

    fun last7Days(): List<DaySlot> {
        val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val initialFormat = SimpleDateFormat("EEEEE", Locale.US)
        val numFormat = SimpleDateFormat("d", Locale.US)
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        return (0..6).map { offset ->
            val date = cal.time
            val slot = DaySlot(
                dateIso = isoFormat.format(date),
                dayInitial = initialFormat.format(date),
                dayNumber = numFormat.format(date),
                isToday = offset == 6
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
            slot
        }
    }

    private fun offsetIso(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    suspend fun ensureInitialized() {
        val seeded = prefs.isSeededFlow.first()
        val today = todayIso()
        val yesterday = offsetIso(1)

        if (!seeded && dao.getGoalCount() == 0) {
            val initialGoals = listOf(
                LifeGoalEntity(
                    title = "Morning Hydration",
                    pillar = LifePillar.HYDRATE.name,
                    targetValue = 2500f,
                    currentValue = 750f,
                    unit = "ml",
                    stepValue = 250f,
                    streakDays = 5,
                    isCompletedToday = false,
                    lastUpdatedDate = today
                ),
                LifeGoalEntity(
                    title = "Outdoor Move",
                    pillar = LifePillar.MOVE.name,
                    targetValue = 45f,
                    currentValue = 20f,
                    unit = "min",
                    stepValue = 10f,
                    streakDays = 4,
                    isCompletedToday = false,
                    lastUpdatedDate = today
                ),
                LifeGoalEntity(
                    title = "Rainbow Bowls",
                    pillar = LifePillar.NOURISH.name,
                    targetValue = 4f,
                    currentValue = 1f,
                    unit = "bowls",
                    stepValue = 1f,
                    streakDays = 6,
                    isCompletedToday = false,
                    lastUpdatedDate = today
                ),
                LifeGoalEntity(
                    title = "Calm Breath",
                    pillar = LifePillar.MIND.name,
                    targetValue = 15f,
                    currentValue = 5f,
                    unit = "min",
                    stepValue = 5f,
                    streakDays = 3,
                    isCompletedToday = false,
                    lastUpdatedDate = today
                ),
                LifeGoalEntity(
                    title = "Deep Sleep",
                    pillar = LifePillar.REST.name,
                    targetValue = 8f,
                    currentValue = 7.5f,
                    unit = "hrs",
                    stepValue = 0.5f,
                    streakDays = 7,
                    isCompletedToday = false,
                    lastUpdatedDate = today
                )
            )
            dao.insertGoals(initialGoals)

            val defaultTargets = DailyTargets()
            val sampleHistory = listOf(
                buildSampleCheckIn(offsetIso(6), 2000, 35, 3, 10, 7.5f, 4, MoodType.CALM.name, 3, defaultTargets),
                buildSampleCheckIn(offsetIso(5), 2250, 45, 4, 15, 8.0f, 5, MoodType.ENERGIZED.name, 4, defaultTargets),
                buildSampleCheckIn(offsetIso(4), 1750, 30, 3, 10, 7.0f, 3, MoodType.BALANCED.name, 3, defaultTargets),
                buildSampleCheckIn(offsetIso(3), 2500, 50, 4, 15, 8.0f, 5, MoodType.RADIANT.name, 5, defaultTargets),
                buildSampleCheckIn(offsetIso(2), 2250, 40, 3, 20, 7.5f, 4, MoodType.CALM.name, 4, defaultTargets),
                buildSampleCheckIn(offsetIso(1), 2500, 55, 4, 15, 8.5f, 5, MoodType.RADIANT.name, 5, defaultTargets),
                buildSampleCheckIn(today, 750, 20, 1, 5, 7.5f, 4, MoodType.CALM.name, 0, defaultTargets)
            )
            dao.upsertCheckIns(sampleHistory)
            dao.insertMeal(
                MealLogEntity(
                    dateIso = today,
                    presetId = "berry_oats",
                    title = "Berry Oats",
                    category = "Morning",
                    vitalityPoints = 1
                )
            )
            prefs.markSeeded()
        } else {
            rolloverGoalsIfNewDay(today, yesterday)
        }
    }

    private suspend fun rolloverGoalsIfNewDay(today: String, yesterday: String) {
        val goals = dao.getAllGoalsOnce()
        val updated = goals.mapNotNull { goal ->
            if (goal.lastUpdatedDate == today) {
                null
            } else {
                val keptStreak = when {
                    goal.lastUpdatedDate == yesterday && goal.isCompletedToday -> goal.streakDays
                    goal.lastUpdatedDate.isBlank() -> goal.streakDays
                    else -> 0
                }
                goal.copy(
                    currentValue = 0f,
                    isCompletedToday = false,
                    streakDays = keptStreak,
                    lastUpdatedDate = today
                )
            }
        }
        if (updated.isNotEmpty()) {
            dao.updateGoals(updated)
        }
    }

    private fun buildSampleCheckIn(
        dateIso: String,
        waterMl: Int,
        moveMinutes: Int,
        nourishPlates: Int,
        mindfulMinutes: Int,
        sleepHours: Float,
        sleepQuality: Int,
        moodName: String?,
        goalsCompleted: Int,
        targets: DailyTargets
    ): DailyCheckInEntity {
        val draft = DailyCheckInEntity(
            dateIso = dateIso,
            waterMl = waterMl,
            moveMinutes = moveMinutes,
            nourishPlates = nourishPlates,
            mindfulMinutes = mindfulMinutes,
            sleepHours = sleepHours,
            sleepQuality = sleepQuality,
            moodName = moodName,
            goalsCompletedCount = goalsCompleted
        )
        return draft.copy(vitalityScore = calculateVitalityScore(draft, targets))
    }

    suspend fun addWater(dateIso: String, deltaMl: Int) {
        val targets = prefs.targetsFlow.first()
        val current = dao.getCheckInOnce(dateIso) ?: DailyCheckInEntity(dateIso = dateIso)
        val nextWater = (current.waterMl + deltaMl).coerceIn(0, 6000)
        val updated = current.copy(waterMl = nextWater)
        dao.upsertCheckIn(updated.copy(vitalityScore = calculateVitalityScore(updated, targets)))
        if (dateIso == todayIso()) {
            syncPillarGoal(LifePillar.HYDRATE, nextWater.toFloat())
        }
    }

    suspend fun addMoveMinutes(dateIso: String, deltaMin: Int) {
        val targets = prefs.targetsFlow.first()
        val current = dao.getCheckInOnce(dateIso) ?: DailyCheckInEntity(dateIso = dateIso)
        val nextMove = (current.moveMinutes + deltaMin).coerceIn(0, 360)
        val updated = current.copy(moveMinutes = nextMove)
        dao.upsertCheckIn(updated.copy(vitalityScore = calculateVitalityScore(updated, targets)))
        if (dateIso == todayIso()) {
            syncPillarGoal(LifePillar.MOVE, nextMove.toFloat())
        }
    }

    suspend fun addMindfulMinutes(dateIso: String, deltaMin: Int) {
        val targets = prefs.targetsFlow.first()
        val current = dao.getCheckInOnce(dateIso) ?: DailyCheckInEntity(dateIso = dateIso)
        val nextMind = (current.mindfulMinutes + deltaMin).coerceIn(0, 180)
        val updated = current.copy(mindfulMinutes = nextMind)
        dao.upsertCheckIn(updated.copy(vitalityScore = calculateVitalityScore(updated, targets)))
        if (dateIso == todayIso()) {
            syncPillarGoal(LifePillar.MIND, nextMind.toFloat())
        }
    }

    suspend fun updateSleep(dateIso: String, hours: Float, quality: Int) {
        val targets = prefs.targetsFlow.first()
        val current = dao.getCheckInOnce(dateIso) ?: DailyCheckInEntity(dateIso = dateIso)
        val clampedHours = hours.coerceIn(0f, 14f)
        val updated = current.copy(
            sleepHours = clampedHours,
            sleepQuality = quality.coerceIn(1, 5)
        )
        dao.upsertCheckIn(updated.copy(vitalityScore = calculateVitalityScore(updated, targets)))
        if (dateIso == todayIso()) {
            syncPillarGoal(LifePillar.REST, clampedHours)
        }
    }

    suspend fun setMood(dateIso: String, mood: MoodType) {
        val targets = prefs.targetsFlow.first()
        val current = dao.getCheckInOnce(dateIso) ?: DailyCheckInEntity(dateIso = dateIso)
        val updated = current.copy(moodName = mood.name)
        dao.upsertCheckIn(updated.copy(vitalityScore = calculateVitalityScore(updated, targets)))
    }

    suspend fun logMealPreset(dateIso: String, preset: MealPreset) {
        dao.insertMeal(
            MealLogEntity(
                dateIso = dateIso,
                presetId = preset.id,
                title = preset.title,
                category = preset.category,
                vitalityPoints = 1
            )
        )
        syncMealCount(dateIso)
    }

    suspend fun deleteMealLog(dateIso: String, mealId: Long) {
        dao.deleteMealById(mealId)
        syncMealCount(dateIso)
    }

    private suspend fun syncMealCount(dateIso: String) {
        val targets = prefs.targetsFlow.first()
        val count = dao.getMealCountForDate(dateIso)
        val current = dao.getCheckInOnce(dateIso) ?: DailyCheckInEntity(dateIso = dateIso)
        val updated = current.copy(nourishPlates = count)
        dao.upsertCheckIn(updated.copy(vitalityScore = calculateVitalityScore(updated, targets)))
        if (dateIso == todayIso()) {
            syncPillarGoal(LifePillar.NOURISH, count.toFloat())
        }
    }

    private suspend fun syncPillarGoal(pillar: LifePillar, newValue: Float) {
        val goals = dao.getAllGoalsOnce().filter { it.pillar == pillar.name }
        val today = todayIso()
        val updated = goals.map { goal ->
            val wasDone = goal.isCompletedToday
            val nowDone = newValue >= goal.targetValue
            val nextStreak = when {
                !wasDone && nowDone -> goal.streakDays + 1
                wasDone && !nowDone -> (goal.streakDays - 1).coerceAtLeast(0)
                else -> goal.streakDays
            }
            goal.copy(
                currentValue = newValue.coerceAtMost(goal.targetValue * 1.5f),
                isCompletedToday = nowDone,
                streakDays = nextStreak,
                lastUpdatedDate = today
            )
        }
        if (updated.isNotEmpty()) {
            dao.updateGoals(updated)
            refreshGoalsCompletedCount(today)
        }
    }

    suspend fun incrementGoal(goal: LifeGoalEntity) {
        val today = todayIso()
        val nextVal = (goal.currentValue + goal.stepValue).coerceAtMost(goal.targetValue * 2f)
        val nowDone = nextVal >= goal.targetValue
        val nextStreak = if (!goal.isCompletedToday && nowDone) goal.streakDays + 1 else goal.streakDays
        dao.updateGoal(
            goal.copy(
                currentValue = nextVal,
                isCompletedToday = nowDone,
                streakDays = nextStreak,
                lastUpdatedDate = today
            )
        )
        refreshGoalsCompletedCount(today)
    }

    suspend fun toggleGoalComplete(goal: LifeGoalEntity) {
        val today = todayIso()
        val nowDone = !goal.isCompletedToday
        val nextVal = if (nowDone) maxOf(goal.currentValue, goal.targetValue) else 0f
        val nextStreak = if (nowDone) goal.streakDays + 1 else (goal.streakDays - 1).coerceAtLeast(0)
        dao.updateGoal(
            goal.copy(
                currentValue = nextVal,
                isCompletedToday = nowDone,
                streakDays = nextStreak,
                lastUpdatedDate = today
            )
        )
        refreshGoalsCompletedCount(today)
    }

    suspend fun saveGoal(goal: LifeGoalEntity) {
        val today = todayIso()
        val nowDone = goal.currentValue >= goal.targetValue
        dao.insertGoal(
            goal.copy(
                isCompletedToday = nowDone,
                lastUpdatedDate = today
            )
        )
        refreshGoalsCompletedCount(today)
    }

    suspend fun deleteGoal(goalId: Long) {
        dao.deleteGoalById(goalId)
        refreshGoalsCompletedCount(todayIso())
    }

    private suspend fun refreshGoalsCompletedCount(today: String) {
        val count = dao.getAllGoalsOnce().count { it.isCompletedToday }
        val targets = prefs.targetsFlow.first()
        val current = dao.getCheckInOnce(today) ?: DailyCheckInEntity(dateIso = today)
        val updated = current.copy(goalsCompletedCount = count)
        dao.upsertCheckIn(updated.copy(vitalityScore = calculateVitalityScore(updated, targets)))
    }

    suspend fun updateTargets(targets: DailyTargets) {
        prefs.updateTargets(targets)
        val today = todayIso()
        val current = dao.getCheckInOnce(today) ?: DailyCheckInEntity(dateIso = today)
        dao.upsertCheckIn(current.copy(vitalityScore = calculateVitalityScore(current, targets)))
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        prefs.setThemeMode(mode)
    }

    fun calculateVitalityScore(checkIn: DailyCheckInEntity, targets: DailyTargets): Int {
        val waterRatio = (checkIn.waterMl.toFloat() / targets.waterMl.coerceAtLeast(1)).coerceIn(0f, 1f)
        val moveRatio = (checkIn.moveMinutes.toFloat() / targets.moveMinutes.coerceAtLeast(1)).coerceIn(0f, 1f)
        val nourishRatio = (checkIn.nourishPlates.toFloat() / targets.nourishPlates.coerceAtLeast(1)).coerceIn(0f, 1f)
        val mindRatio = (checkIn.mindfulMinutes.toFloat() / targets.mindfulMinutes.coerceAtLeast(1)).coerceIn(0f, 1f)
        val sleepRatio = (checkIn.sleepHours / targets.sleepHours.coerceAtLeast(1f)).coerceIn(0f, 1f)
        val weighted = (waterRatio * 0.22f) +
            (moveRatio * 0.24f) +
            (nourishRatio * 0.20f) +
            (mindRatio * 0.16f) +
            (sleepRatio * 0.18f)
        return (weighted * 100f).roundToInt().coerceIn(0, 100)
    }
}
