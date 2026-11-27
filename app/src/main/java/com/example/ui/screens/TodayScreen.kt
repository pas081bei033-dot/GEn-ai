package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LifeGoalEntity
import com.example.data.model.LifePillar
import com.example.data.model.MoodType
import com.example.data.model.VitaliaCatalog
import com.example.ui.components.HydrationWaveVessel
import com.example.ui.components.MiniRingProgress
import com.example.ui.components.SleepMoonIllustration
import com.example.ui.components.VitalityScoreRing
import com.example.ui.theme.LocalVitaliaPalette
import com.example.ui.theme.RestAmber
import com.example.ui.viewmodel.VitaliaUiState
import kotlin.math.roundToInt

@Composable
fun TodayScreen(
    uiState: VitaliaUiState,
    onSelectDate: (String) -> Unit,
    onSetMood: (MoodType) -> Unit,
    onAddWater: (Int) -> Unit,
    onAddMoveMinutes: (Int) -> Unit,
    onAddMindfulMinutes: (Int) -> Unit,
    onQuickLogMeal: () -> Unit,
    onUpdateSleep: (Float, Int) -> Unit,
    onIncrementGoal: (LifeGoalEntity) -> Unit,
    onToggleGoal: (LifeGoalEntity) -> Unit,
    onOpenTargets: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenNourish: () -> Unit,
    onOpenGoals: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalVitaliaPalette.current
    val checkIn = uiState.activeCheckIn
    val targets = uiState.targets

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Hero Vitality Photo Banner
            item {
                HeroVitalityBanner(
                    score = uiState.activeVitalityScore,
                    streakDays = uiState.bestStreakDays,
                    isToday = uiState.selectedDateIso == uiState.todayIso,
                    onOpenTargets = onOpenTargets
                )
            }

            // 2. 7-Day Visual Rhythm Strip
            item {
                WeekRhythmStrip(
                    uiState = uiState,
                    onSelectDate = onSelectDate
                )
            }

            // 3. Visual Mood Check-In Row
            item {
                MoodCheckInRow(
                    selectedMood = MoodType.fromName(checkIn.moodName),
                    onSelectMood = onSetMood
                )
            }

            // 4. Interactive Hydration Wave Card
            item {
                HydrationWaveCard(
                    waterMl = checkIn.waterMl,
                    targetMl = targets.waterMl,
                    onAddWater = onAddWater
                )
            }

            // 5. 2x2 Visual Pillar Cards Grid (Image-Led)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PhotoPillarCard(
                            title = "Move",
                            valueText = "${checkIn.moveMinutes}/${targets.moveMinutes}m",
                            progress = checkIn.moveMinutes.toFloat() / targets.moveMinutes.coerceAtLeast(1),
                            imageRes = R.drawable.img_movement_card,
                            icon = Icons.Rounded.DirectionsRun,
                            accentColor = palette.move,
                            quickLabel = "+10m",
                            onQuickAction = { onAddMoveMinutes(10) },
                            onCardClick = onOpenStudio,
                            testTagPrefix = "move",
                            modifier = Modifier.weight(1f)
                        )
                        PhotoPillarCard(
                            title = "Nourish",
                            valueText = "${checkIn.nourishPlates}/${targets.nourishPlates}",
                            progress = checkIn.nourishPlates.toFloat() / targets.nourishPlates.coerceAtLeast(1),
                            imageRes = R.drawable.img_nourish_card,
                            icon = Icons.Rounded.Restaurant,
                            accentColor = palette.nourish,
                            quickLabel = "+Bowl",
                            onQuickAction = onQuickLogMeal,
                            onCardClick = onOpenNourish,
                            testTagPrefix = "nourish",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PhotoPillarCard(
                            title = "Mind",
                            valueText = "${checkIn.mindfulMinutes}/${targets.mindfulMinutes}m",
                            progress = checkIn.mindfulMinutes.toFloat() / targets.mindfulMinutes.coerceAtLeast(1),
                            imageRes = R.drawable.img_mindful_card,
                            icon = Icons.Rounded.SelfImprovement,
                            accentColor = palette.mind,
                            quickLabel = "+5m",
                            onQuickAction = { onAddMindfulMinutes(5) },
                            onCardClick = onOpenStudio,
                            testTagPrefix = "mind",
                            modifier = Modifier.weight(1f)
                        )
                        SleepVisualCard(
                            sleepHours = checkIn.sleepHours,
                            targetHours = targets.sleepHours,
                            accentColor = palette.rest,
                            softBg = palette.restSoft,
                            onAdjustSleep = { delta ->
                                val next = (checkIn.sleepHours + delta).coerceIn(0f, 14f)
                                onUpdateSleep(next, checkIn.sleepQuality)
                            },
                            onCardClick = onOpenNourish,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 6. Active Life Goals Quick-Tap Strip
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daily Rituals",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenGoals)
                    ) {
                        Text(
                            text = "${uiState.goals.count { it.isCompletedToday }}/${uiState.goals.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            items(uiState.goals, key = { it.id }) { goal ->
                CompactVisualGoalRow(
                    goal = goal,
                    onIncrement = { onIncrementGoal(goal) },
                    onToggleComplete = { onToggleGoal(goal) }
                )
            }
        }
    }
}

@Composable
private fun HeroVitalityBanner(
    score: Int,
    streakDays: Int,
    isToday: Boolean,
    onOpenTargets: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(28.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_vitality_hero),
            contentDescription = stringResource(R.string.cd_vitality_hero),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF0A1D15).copy(alpha = 0.86f),
                            Color(0xFF0A1D15).copy(alpha = 0.54f),
                            Color(0xFF0A1D15).copy(alpha = 0.35f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = RestAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${streakDays}d",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenTargets,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .testTag("open_targets_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.cd_open_targets),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = if (isToday) "Vitalia" else "Day Log",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
                Text(
                    text = when {
                        score >= 80 -> "Peak Balance"
                        score >= 50 -> "Rising Rhythm"
                        else -> "Fresh Start"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            VitalityScoreRing(
                score = score,
                ringSize = 132.dp,
                strokeWidth = 12.dp
            )
        }
    }
}

@Composable
private fun WeekRhythmStrip(
    uiState: VitaliaUiState,
    onSelectDate: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            uiState.weekDays.forEach { slot ->
                val isSelected = slot.dateIso == uiState.selectedDateIso
                val dayScore = uiState.weekCheckIns[slot.dateIso]?.vitalityScore ?: 0
                val bg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    label = "dayBg"
                )
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .clickable { onSelectDate(slot.dateIso) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = slot.dayInitial,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box(
                        modifier = Modifier.size(34.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        MiniRingProgress(
                            progress = dayScore / 100f,
                            accentColor = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            strokeWidth = 3.dp,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = slot.dayNumber,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoodCheckInRow(
    selectedMood: MoodType?,
    onSelectMood: (MoodType) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 2.dp)
    ) {
        items(MoodType.entries) { mood ->
            val selected = mood == selectedMood
            val scale by animateFloatAsState(
                targetValue = if (selected) 1.05f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "moodScale"
            )
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (selected) mood.tint.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) mood.tint else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                ),
                modifier = Modifier
                    .scale(scale)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onSelectMood(mood) }
                    .testTag("mood_${mood.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = mood.icon,
                        contentDescription = mood.label,
                        tint = mood.tint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = mood.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) mood.tint else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun HydrationWaveCard(
    waterMl: Int,
    targetMl: Int,
    onAddWater: (Int) -> Unit
) {
    val palette = LocalVitaliaPalette.current
    val progress = (waterMl.toFloat() / targetMl.coerceAtLeast(1)).coerceIn(0f, 1f)
    val percent = (progress * 100f).roundToInt()

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(width = 74.dp, height = 108.dp),
                contentAlignment = Alignment.Center
            ) {
                HydrationWaveVessel(
                    progress = progress,
                    waveColor = palette.hydrate,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (progress > 0.48f) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = palette.hydrate,
                            modifier = Modifier.size(20.dp)
                        )
                        Text("Hydration", style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        text = "$waterMl / $targetMl ml",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.hydrate
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WaterActionChip(
                        label = "-250",
                        accent = MaterialTheme.colorScheme.surfaceVariant,
                        textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = { onAddWater(-250) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("water_minus_250")
                    )
                    WaterActionChip(
                        label = "+250",
                        accent = palette.hydrateSoft,
                        textColor = palette.hydrate,
                        onClick = { onAddWater(250) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("water_plus_250")
                    )
                    WaterActionChip(
                        label = "+500",
                        accent = palette.hydrate,
                        textColor = Color.White,
                        onClick = { onAddWater(500) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("water_plus_500")
                    )
                }
            }
        }
    }
}

@Composable
private fun WaterActionChip(
    label: String,
    accent: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = textColor
            )
        }
    }
}

@Composable
private fun PhotoPillarCard(
    title: String,
    valueText: String,
    progress: Float,
    @DrawableRes imageRes: Int,
    icon: ImageVector,
    accentColor: Color,
    quickLabel: String,
    onQuickAction: () -> Unit,
    onCardClick: () -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = modifier
            .height(176.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onCardClick)
            .testTag("${testTagPrefix}_pillar_card")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0A1410).copy(alpha = 0.25f),
                                Color(0xFF0A1410).copy(alpha = 0.84f)
                            )
                        )
                    )
            )

            // Top row: icon + mini ring
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.92f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                MiniRingProgress(
                    progress = progress,
                    accentColor = accentColor,
                    trackColor = Color.White.copy(alpha = 0.25f),
                    strokeWidth = 4.dp,
                    modifier = Modifier.size(32.dp)
                )
            }

            // Bottom content: Title, metric, 1-tap quick add
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = valueText,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = accentColor,
                    modifier = Modifier
                        .height(38.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onQuickAction)
                        .testTag("${testTagPrefix}_quick_add")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = quickLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SleepVisualCard(
    sleepHours: Float,
    targetHours: Float,
    accentColor: Color,
    softBg: Color,
    onAdjustSleep: (Float) -> Unit,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = softBg,
        modifier = modifier
            .height(176.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onCardClick)
            .testTag("rest_pillar_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Rest",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(
                    text = String.format("%.1fh", sleepHours),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accentColor
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                SleepMoonIllustration(
                    progress = sleepHours / targetHours.coerceAtLeast(1f),
                    accentColor = accentColor,
                    modifier = Modifier.size(72.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = { onAdjustSleep(-0.5f) },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Less sleep", modifier = Modifier.size(18.dp))
                }
                Text(
                    text = "/ ${String.format("%.0fh", targetHours)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FilledTonalIconButton(
                    onClick = { onAdjustSleep(0.5f) },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = accentColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "More sleep", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun CompactVisualGoalRow(
    goal: LifeGoalEntity,
    onIncrement: () -> Unit,
    onToggleComplete: () -> Unit
) {
    val pillar = LifePillar.fromName(goal.pillar)
    val accent = pillar.accentColor()
    val progress = (goal.currentValue / goal.targetValue.coerceAtLeast(1f)).coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onToggleComplete)
            .testTag("today_goal_row_${goal.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Visual Image Thumbnail with Pillar Icon Badge
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                Image(
                    painter = painterResource(id = pillar.imageRes),
                    contentDescription = goal.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = pillar.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = goal.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (goal.streakDays > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = RestAmber,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${goal.streakDays}d",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { progress },
                    color = accent,
                    trackColor = accent.copy(alpha = 0.16f),
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                )

                val currentStr = if (goal.currentValue % 1f == 0f) goal.currentValue.roundToInt().toString()
                else String.format("%.1f", goal.currentValue)
                val targetStr = if (goal.targetValue % 1f == 0f) goal.targetValue.roundToInt().toString()
                else String.format("%.1f", goal.targetValue)
                Text(
                    text = "$currentStr / $targetStr ${goal.unit}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = if (goal.isCompletedToday) onToggleComplete else onIncrement,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (goal.isCompletedToday) accent else pillar.softContainerColor())
            ) {
                Icon(
                    imageVector = if (goal.isCompletedToday) Icons.Rounded.Check else Icons.Rounded.Add,
                    contentDescription = if (goal.isCompletedToday) "Completed" else "Increment",
                    tint = if (goal.isCompletedToday) Color.White else accent
                )
            }
        }
    }
}
