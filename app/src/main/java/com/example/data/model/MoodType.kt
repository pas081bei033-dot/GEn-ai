package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.HydrateAqua
import com.example.ui.theme.MeadowMint
import com.example.ui.theme.MindLavender
import com.example.ui.theme.MoveCoral
import com.example.ui.theme.RestAmber

enum class MoodType(
    val label: String,
    val icon: ImageVector,
    val tint: Color
) {
    RADIANT("Radiant", Icons.Rounded.AutoAwesome, RestAmber),
    ENERGIZED("Energized", Icons.Rounded.Bolt, MoveCoral),
    CALM("Calm", Icons.Rounded.Spa, MeadowMint),
    BALANCED("Steady", Icons.Rounded.SentimentSatisfied, HydrateAqua),
    TIRED("Low", Icons.Rounded.Hotel, MindLavender);

    companion object {
        fun fromName(raw: String?): MoodType? =
            entries.firstOrNull { it.name == raw }
    }
}
