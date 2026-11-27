package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.data.local.DailyTargets
import com.example.data.local.PreferencesManager
import com.example.data.local.VitaliaDatabase
import com.example.data.model.DailyCheckInEntity
import com.example.data.model.LifeGoalEntity
import com.example.data.model.LifePillar
import com.example.data.model.MealLogEntity
import com.example.data.model.MealPreset
import com.example.data.model.MoodType
import com.example.data.repository.DaySlot
import com.example.data.repository.VitaliaRepository
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class VitaliaUiState(
    val isReady: Boolean = false,
    val todayIso: String = "",
    val selectedDateIso: String = "",
    val weekDays: List<DaySlot> = emptyList(),
    val weekCheckIns: Map<String, DailyCheckInEntity> = emptyMap(),
    val activeCheckIn: DailyCheckInEntity = DailyCheckInEntity(dateIso = ""),
    val mealsForSelectedDate: List<MealLogEntity> = emptyList(),
    val goals: List<LifeGoalEntity> = emptyList(),
    val targets: DailyTargets = DailyTargets(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val selectedPillarFilter: LifePillar? = null
) {
    val activeVitalityScore: Int
        get() {
            val waterRatio = (activeCheckIn.waterMl.toFloat() / targets.waterMl.coerceAtLeast(1)).coerceIn(0f, 1f)
            val moveRatio = (activeCheckIn.moveMinutes.toFloat() / targets.moveMinutes.coerceAtLeast(1)).coerceIn(0f, 1f)
            val nourishRatio = (activeCheckIn.nourishPlates.toFloat() / targets.nourishPlates.coerceAtLeast(1)).coerceIn(0f, 1f)
            val mindRatio = (activeCheckIn.mindfulMinutes.toFloat() / targets.mindfulMinutes.coerceAtLeast(1)).coerceIn(0f, 1f)
            val sleepRatio = (activeCheckIn.sleepHours / targets.sleepHours.coerceAtLeast(1f)).coerceIn(0f, 1f)
            return ((waterRatio * 0.22f + moveRatio * 0.24f + nourishRatio * 0.20f + mindRatio * 0.16f + sleepRatio * 0.18f) * 100f)
                .let { kotlin.math.round(it).toInt() }
                .coerceIn(0, 100)
        }

    val bestStreakDays: Int
        get() = goals.maxOfOrNull { it.streakDays } ?: 0

    val filteredGoals: List<LifeGoalEntity>
        get() = if (selectedPillarFilter == null) goals
        else goals.filter { it.pillar == selectedPillarFilter.name }
}

@OptIn(ExperimentalCoroutinesApi::class)
class VitaliaViewModel(
    private val repository: VitaliaRepository
) : ViewModel() {

    private val weekDays = repository.last7Days()
    private val today = repository.todayIso()
    private val selectedDateFlow = MutableStateFlow(today)
    private val pillarFilterFlow = MutableStateFlow<LifePillar?>(null)
    private val isInitializedFlow = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            isInitializedFlow.value = true
        }
    }

    private val activeCheckInFlow = selectedDateFlow.flatMapLatest { date ->
        repository.observeCheckIn(date)
    }

    private val activeMealsFlow = selectedDateFlow.flatMapLatest { date ->
        repository.observeMealsForDate(date)
    }

    private val weekCheckInsFlow = repository.observeCheckInsForDates(weekDays.map { it.dateIso })

    private val coreDataFlow = combine(
        isInitializedFlow,
        selectedDateFlow,
        activeCheckInFlow,
        activeMealsFlow,
        weekCheckInsFlow
    ) { ready, selectedDate, checkIn, meals, weekList ->
        CoreSnapshot(
            ready = ready,
            selectedDate = selectedDate,
            checkIn = checkIn ?: DailyCheckInEntity(dateIso = selectedDate),
            meals = meals,
            weekMap = weekList.associateBy { it.dateIso }
        )
    }

    val uiState: StateFlow<VitaliaUiState> = combine(
        coreDataFlow,
        repository.allGoals,
        repository.targets,
        repository.themeMode,
        pillarFilterFlow
    ) { core, goals, targets, themeMode, filter ->
        VitaliaUiState(
            isReady = core.ready,
            todayIso = today,
            selectedDateIso = core.selectedDate,
            weekDays = weekDays,
            weekCheckIns = core.weekMap,
            activeCheckIn = core.checkIn,
            mealsForSelectedDate = core.meals,
            goals = goals,
            targets = targets,
            themeMode = themeMode,
            selectedPillarFilter = filter
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = VitaliaUiState(
            todayIso = today,
            selectedDateIso = today,
            weekDays = weekDays
        )
    )

    fun selectDate(dateIso: String) {
        selectedDateFlow.value = dateIso
    }

    fun setPillarFilter(pillar: LifePillar?) {
        pillarFilterFlow.value = pillar
    }

    fun addWater(deltaMl: Int) {
        val date = selectedDateFlow.value
        viewModelScope.launch { repository.addWater(date, deltaMl) }
    }

    fun addMoveMinutes(deltaMin: Int) {
        val date = selectedDateFlow.value
        viewModelScope.launch { repository.addMoveMinutes(date, deltaMin) }
    }

    fun addMindfulMinutes(deltaMin: Int) {
        val date = selectedDateFlow.value
        viewModelScope.launch { repository.addMindfulMinutes(date, deltaMin) }
    }

    fun updateSleep(hours: Float, quality: Int) {
        val date = selectedDateFlow.value
        viewModelScope.launch { repository.updateSleep(date, hours, quality) }
    }

    fun setMood(mood: MoodType) {
        val date = selectedDateFlow.value
        viewModelScope.launch { repository.setMood(date, mood) }
    }

    fun logMealPreset(preset: MealPreset) {
        val date = selectedDateFlow.value
        viewModelScope.launch { repository.logMealPreset(date, preset) }
    }

    fun deleteMealLog(mealId: Long) {
        val date = selectedDateFlow.value
        viewModelScope.launch { repository.deleteMealLog(date, mealId) }
    }

    fun incrementGoal(goal: LifeGoalEntity) {
        viewModelScope.launch { repository.incrementGoal(goal) }
    }

    fun toggleGoalComplete(goal: LifeGoalEntity) {
        viewModelScope.launch { repository.toggleGoalComplete(goal) }
    }

    fun saveGoal(goal: LifeGoalEntity) {
        viewModelScope.launch { repository.saveGoal(goal) }
    }

    fun deleteGoal(goalId: Long) {
        viewModelScope.launch { repository.deleteGoal(goalId) }
    }

    fun updateTargets(targets: DailyTargets) {
        viewModelScope.launch { repository.updateTargets(targets) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    private data class CoreSnapshot(
        val ready: Boolean,
        val selectedDate: String,
        val checkIn: DailyCheckInEntity,
        val meals: List<MealLogEntity>,
        val weekMap: Map<String, DailyCheckInEntity>
    )

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val app = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as Application
                val db = VitaliaDatabase.getInstance(app)
                val prefs = PreferencesManager(app)
                val repo = VitaliaRepository(db.vitaliaDao(), prefs)
                return VitaliaViewModel(repo) as T
            }
        }
    }
}
