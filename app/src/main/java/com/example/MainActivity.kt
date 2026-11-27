package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.GuidedSession
import com.example.data.model.LifeGoalEntity
import com.example.data.model.LifePillar
import com.example.data.model.VitaliaCatalog
import com.example.ui.components.SessionTimerSheet
import com.example.ui.components.TargetsSettingsSheet
import com.example.ui.components.VisualGoalSheet
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.VitaliaTheme
import com.example.ui.viewmodel.VitaliaViewModel
import kotlinx.coroutines.launch

private enum class VitaliaDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TODAY("today", R.string.nav_today, Icons.Rounded.Home, Icons.Outlined.Home),
    GOALS("goals", R.string.nav_goals, Icons.Rounded.Flag, Icons.Outlined.Flag),
    STUDIO("studio", R.string.nav_studio, Icons.Rounded.SelfImprovement, Icons.Outlined.SelfImprovement),
    INSIGHTS("insights", R.string.nav_insights, Icons.Rounded.AutoGraph, Icons.Outlined.AutoGraph)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: VitaliaViewModel = viewModel(factory = VitaliaViewModel.Factory)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            VitaliaTheme(themeMode = uiState.themeMode) {
                VitaliaAppShell(
                    viewModel = viewModel,
                    uiState = uiState
                )
            }
        }
    }
}

@Composable
private fun VitaliaAppShell(
    viewModel: VitaliaViewModel,
    uiState: com.example.ui.viewmodel.VitaliaUiState
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: VitaliaDestination.TODAY.route
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showGoalSheet by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<LifeGoalEntity?>(null) }
    var showTargetsSheet by remember { mutableStateOf(false) }
    var activeSession by remember { mutableStateOf<GuidedSession?>(null) }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun showToast(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (currentRoute == VitaliaDestination.GOALS.route) {
                    FloatingActionButton(
                        onClick = {
                            editingGoal = null
                            showGoalSheet = true
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .navigationBarsPadding()
                            .testTag("fab_add_goal")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.cd_add_goal)
                        )
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        VitaliaDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        Spacer(Modifier.weight(1f))
                        VitaliaDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = VitaliaDestination.TODAY.route,
                    enterTransition = { fadeIn(animationSpec = tween(200)) },
                    exitTransition = { fadeOut(animationSpec = tween(160)) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .statusBarsPadding()
                ) {
                    composable(VitaliaDestination.TODAY.route) {
                        TodayScreen(
                            uiState = uiState,
                            onSelectDate = viewModel::selectDate,
                            onSetMood = viewModel::setMood,
                            onAddWater = { ml -> viewModel.addWater(ml) },
                            onAddMoveMinutes = { mins -> viewModel.addMoveMinutes(mins) },
                            onAddMindfulMinutes = { mins -> viewModel.addMindfulMinutes(mins) },
                            onQuickLogMeal = {
                                viewModel.logMealPreset(VitaliaCatalog.mealPresets.first())
                                showToast("+1 Whole Bowl logged")
                            },
                            onUpdateSleep = viewModel::updateSleep,
                            onIncrementGoal = viewModel::incrementGoal,
                            onToggleGoal = viewModel::toggleGoalComplete,
                            onOpenTargets = { showTargetsSheet = true },
                            onOpenStudio = { navigateTo(VitaliaDestination.STUDIO.route) },
                            onOpenNourish = { navigateTo(VitaliaDestination.INSIGHTS.route) },
                            onOpenGoals = { navigateTo(VitaliaDestination.GOALS.route) }
                        )
                    }

                    composable(VitaliaDestination.GOALS.route) {
                        GoalsScreen(
                            uiState = uiState,
                            onSelectFilter = viewModel::setPillarFilter,
                            onIncrementGoal = viewModel::incrementGoal,
                            onToggleGoal = viewModel::toggleGoalComplete,
                            onEditGoal = { goal ->
                                editingGoal = goal
                                showGoalSheet = true
                            },
                            onAddNewGoal = {
                                editingGoal = null
                                showGoalSheet = true
                            }
                        )
                    }

                    composable(VitaliaDestination.STUDIO.route) {
                        StudioScreen(
                            mindfulMinutesToday = uiState.activeCheckIn.mindfulMinutes,
                            moveMinutesToday = uiState.activeCheckIn.moveMinutes,
                            onLogBreathingMinutes = { mins ->
                                viewModel.addMindfulMinutes(mins)
                                showToast("+$mins min calm breath logged")
                            },
                            onStartGuidedSession = { session ->
                                activeSession = session
                            }
                        )
                    }

                    composable(VitaliaDestination.INSIGHTS.route) {
                        InsightsScreen(
                            uiState = uiState,
                            onLogMeal = { preset ->
                                viewModel.logMealPreset(preset)
                                showToast("+ ${preset.title}")
                            },
                            onDeleteMeal = viewModel::deleteMealLog,
                            onUpdateSleep = viewModel::updateSleep
                        )
                    }
                }
            }
        }
    }

    if (showGoalSheet) {
        VisualGoalSheet(
            editingGoal = editingGoal,
            onDismiss = { showGoalSheet = false },
            onSave = { goal ->
                viewModel.saveGoal(goal)
                showToast("Goal saved")
            },
            onDelete = { goalId ->
                viewModel.deleteGoal(goalId)
                showToast("Goal removed")
            }
        )
    }

    if (showTargetsSheet) {
        TargetsSettingsSheet(
            currentTargets = uiState.targets,
            currentThemeMode = uiState.themeMode,
            onDismiss = { showTargetsSheet = false },
            onSaveTargets = { targets ->
                viewModel.updateTargets(targets)
                showToast("Daily targets updated")
            },
            onChangeThemeMode = viewModel::setThemeMode
        )
    }

    activeSession?.let { session ->
        SessionTimerSheet(
            session = session,
            onDismiss = { activeSession = null },
            onCompleteSession = { completed, mins ->
                if (completed.pillar == LifePillar.MIND || completed.pillar == LifePillar.REST) {
                    viewModel.addMindfulMinutes(mins)
                } else {
                    viewModel.addMoveMinutes(mins)
                }
                showToast("+$mins min ${completed.title} logged")
            }
        )
    }
}
