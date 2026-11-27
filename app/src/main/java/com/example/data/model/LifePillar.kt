package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.LocalVitaliaPalette

enum class LifePillar(
    val shortLabel: String,
    val defaultUnit: String,
    val defaultTarget: Float,
    val defaultStep: Float,
    @DrawableRes val imageRes: Int,
    val icon: ImageVector
) {
    MOVE(
        shortLabel = "Move",
        defaultUnit = "min",
        defaultTarget = 45f,
        defaultStep = 10f,
        imageRes = R.drawable.img_movement_card,
        icon = Icons.Rounded.DirectionsRun
    ),
    HYDRATE(
        shortLabel = "Hydrate",
        defaultUnit = "ml",
        defaultTarget = 2500f,
        defaultStep = 250f,
        imageRes = R.drawable.img_vitality_hero,
        icon = Icons.Rounded.WaterDrop
    ),
    NOURISH(
        shortLabel = "Nourish",
        defaultUnit = "bowls",
        defaultTarget = 4f,
        defaultStep = 1f,
        imageRes = R.drawable.img_nourish_card,
        icon = Icons.Rounded.Restaurant
    ),
    MIND(
        shortLabel = "Mind",
        defaultUnit = "min",
        defaultTarget = 15f,
        defaultStep = 5f,
        imageRes = R.drawable.img_mindful_card,
        icon = Icons.Rounded.SelfImprovement
    ),
    REST(
        shortLabel = "Rest",
        defaultUnit = "hrs",
        defaultTarget = 8f,
        defaultStep = 0.5f,
        imageRes = R.drawable.img_mindful_card,
        icon = Icons.Rounded.Bedtime
    );

    @Composable
    fun accentColor(): Color {
        val palette = LocalVitaliaPalette.current
        return when (this) {
            MOVE -> palette.move
            HYDRATE -> palette.hydrate
            NOURISH -> palette.nourish
            MIND -> palette.mind
            REST -> palette.rest
        }
    }

    @Composable
    fun softContainerColor(): Color {
        val palette = LocalVitaliaPalette.current
        return when (this) {
            MOVE -> palette.moveSoft
            HYDRATE -> palette.hydrateSoft
            NOURISH -> palette.nourishSoft
            MIND -> palette.mindSoft
            REST -> palette.restSoft
        }
    }

    companion object {
        fun fromName(raw: String): LifePillar =
            entries.firstOrNull { it.name == raw } ?: MOVE
    }
}
