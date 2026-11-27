package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EggAlt
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.HydrateAqua
import com.example.ui.theme.MeadowMint
import com.example.ui.theme.MindLavender
import com.example.ui.theme.MoveCoral
import com.example.ui.theme.NourishEmerald
import com.example.ui.theme.RestAmber

data class GoalPreset(
    val id: String,
    val title: String,
    val pillar: LifePillar,
    val targetValue: Float,
    val unit: String,
    val stepValue: Float
)

data class MealPreset(
    val id: String,
    val title: String,
    val category: String,
    val tag: String,
    val icon: ImageVector,
    val accent: Color
)

data class GuidedSession(
    val id: String,
    val title: String,
    val durationMinutes: Int,
    val intensityLabel: String,
    val pillar: LifePillar,
    @DrawableRes val imageRes: Int,
    val icon: ImageVector
)

enum class BreathingPattern(
    val title: String,
    val ratioLabel: String,
    val inhaleSec: Int,
    val holdSec: Int,
    val exhaleSec: Int,
    val holdOutSec: Int,
    val accent: Color
) {
    CALM(
        title = "Calm",
        ratioLabel = "4 • 4 • 6",
        inhaleSec = 4,
        holdSec = 4,
        exhaleSec = 6,
        holdOutSec = 0,
        accent = MeadowMint
    ),
    BOX(
        title = "Box",
        ratioLabel = "4 • 4 • 4 • 4",
        inhaleSec = 4,
        holdSec = 4,
        exhaleSec = 4,
        holdOutSec = 4,
        accent = MindLavender
    ),
    ENERGIZE(
        title = "Energize",
        ratioLabel = "4 • 2 • 4",
        inhaleSec = 4,
        holdSec = 2,
        exhaleSec = 4,
        holdOutSec = 0,
        accent = MoveCoral
    )
}

object VitaliaCatalog {
    val goalPresets = listOf(
        GoalPreset("walk_10k", "10k Steps", LifePillar.MOVE, 10000f, "steps", 1000f),
        GoalPreset("morning_run", "Morning Run", LifePillar.MOVE, 30f, "min", 10f),
        GoalPreset("pure_water", "Pure Water", LifePillar.HYDRATE, 2500f, "ml", 250f),
        GoalPreset("green_bowls", "Whole Bowls", LifePillar.NOURISH, 3f, "bowls", 1f),
        GoalPreset("zero_sugar", "Sugar-Free", LifePillar.NOURISH, 1f, "day", 1f),
        GoalPreset("mindful_breath", "Calm Breath", LifePillar.MIND, 15f, "min", 5f),
        GoalPreset("deep_sleep", "Deep Rest", LifePillar.REST, 8f, "hrs", 0.5f),
        GoalPreset("sunset_stretch", "Mobility Flow", LifePillar.MOVE, 15f, "min", 5f)
    )

    val mealPresets = listOf(
        MealPreset("green_bowl", "Green Bowl", "Greens", "Fiber + Greens", Icons.Rounded.Eco, NourishEmerald),
        MealPreset("protein_plate", "Protein Plate", "Protein", "Clean Fuel", Icons.Rounded.SetMeal, MoveCoral),
        MealPreset("berry_oats", "Berry Oats", "Morning", "Slow Energy", Icons.Rounded.BakeryDining, MindLavender),
        MealPreset("fresh_fruit", "Fresh Fruit", "Vitamins", "Antioxidants", Icons.Rounded.EggAlt, RestAmber),
        MealPreset("herbal_tea", "Matcha / Tea", "Elixir", "Calm Boost", Icons.Rounded.LocalCafe, HydrateAqua),
        MealPreset("smoothie", "Green Shake", "Hydrating", "Electrolytes", Icons.Rounded.LocalDrink, MeadowMint)
    )

    val guidedSessions = listOf(
        GuidedSession(
            id = "sunrise_flow",
            title = "Sunrise Mobility",
            durationMinutes = 10,
            intensityLabel = "Gentle",
            pillar = LifePillar.MOVE,
            imageRes = R.drawable.img_vitality_hero,
            icon = Icons.Rounded.SelfImprovement
        ),
        GuidedSession(
            id = "forest_stride",
            title = "Brisk Walk",
            durationMinutes = 20,
            intensityLabel = "Moderate",
            pillar = LifePillar.MOVE,
            imageRes = R.drawable.img_movement_card,
            icon = Icons.Rounded.DirectionsWalk
        ),
        GuidedSession(
            id = "core_pulse",
            title = "Vital Core",
            durationMinutes = 15,
            intensityLabel = "Active",
            pillar = LifePillar.MOVE,
            imageRes = R.drawable.img_movement_card,
            icon = Icons.Rounded.FitnessCenter
        ),
        GuidedSession(
            id = "cycle_sprint",
            title = "Cardio Ride",
            durationMinutes = 25,
            intensityLabel = "High",
            pillar = LifePillar.MOVE,
            imageRes = R.drawable.img_movement_card,
            icon = Icons.Rounded.DirectionsBike
        ),
        GuidedSession(
            id = "evening_unwind",
            title = "Evening Unwind",
            durationMinutes = 10,
            intensityLabel = "Restore",
            pillar = LifePillar.MIND,
            imageRes = R.drawable.img_mindful_card,
            icon = Icons.Rounded.Spa
        ),
        GuidedSession(
            id = "sleep_prep",
            title = "Deep Rest Prep",
            durationMinutes = 8,
            intensityLabel = "Sleep",
            pillar = LifePillar.REST,
            imageRes = R.drawable.img_mindful_card,
            icon = Icons.Rounded.NightsStay
        )
    )
}
