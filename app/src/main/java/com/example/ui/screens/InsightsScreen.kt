package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MealLogEntity
import com.example.data.model.MealPreset
import com.example.data.model.VitaliaCatalog
import com.example.ui.components.MetricBarChart
import com.example.ui.components.SleepMoonIllustration
import com.example.ui.components.VitalityAreaChart
import com.example.ui.theme.LocalVitaliaPalette
import com.example.ui.viewmodel.VitaliaUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InsightsScreen(
    uiState: VitaliaUiState,
    onLogMeal: (MealPreset) -> Unit,
    onDeleteMeal: (Long) -> Unit,
    onUpdateSleep: (Float, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalVitaliaPalette.current
    val checkIn = uiState.activeCheckIn
    val weekOrdered = uiState.weekDays.map { slot ->
        uiState.weekCheckIns[slot.dateIso]
    }
    val vitalitySeries = weekOrdered.map { (it?.vitalityScore ?: 0).toFloat() }
    val waterSeries = weekOrdered.map { (it?.waterMl ?: 0).toFloat() }
    val moveSeries = weekOrdered.map { (it?.moveMinutes ?: 0).toFloat() }
    val dayLabels = uiState.weekDays.map { it.dayInitial }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Photo-Led Nourish Plate Header
            item {
                NourishPhotoBanner(
                    platesLogged = checkIn.nourishPlates,
                    platesTarget = uiState.targets.nourishPlates
                )
            }

            // 2. 1-Tap Visual Meal Plate Grid
            item {
                val rows = VitaliaCatalog.mealPresets.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { rowPresets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowPresets.forEach { preset ->
                                VisualMealTile(
                                    preset = preset,
                                    onClick = { onLogMeal(preset) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Today's Logged Meals Chips
            if (uiState.mealsForSelectedDate.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FlowRow(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.mealsForSelectedDate.forEach { meal ->
                                LoggedMealChip(
                                    meal = meal,
                                    onRemove = { onDeleteMeal(meal.id) }
                                )
                            }
                        }
                    }
                }
            }

            // 3. Sleep & Recovery Visual Slider Card
            item {
                SleepTrackerCard(
                    sleepHours = checkIn.sleepHours,
                    sleepQuality = checkIn.sleepQuality,
                    targetHours = uiState.targets.sleepHours,
                    onUpdateSleep = onUpdateSleep
                )
            }

            // 4. 7-Day Vitality Curve Chart
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TrendingUp,
                                    contentDescription = null,
                                    tint = palette.nourish
                                )
                                Text("7-Day Vitality", style = MaterialTheme.typography.titleLarge)
                            }
                            val avgScore = vitalitySeries.average().let { if (it.isNaN()) 0 else it.roundToInt() }
                            Text(
                                text = "Avg $avgScore%",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.nourish
                            )
                        }

                        VitalityAreaChart(
                            values = vitalitySeries,
                            labels = dayLabels,
                            lineColor = palette.nourish,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            dayLabels.forEach { label ->
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 5. Hydration & Movement Weekly Bar Charts Side-by-Side
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WeeklyBarCard(
                        title = "Water",
                        avgText = "${waterSeries.average().let { if (it.isNaN()) 0 else it.roundToInt() }}ml",
                        icon = Icons.Rounded.WaterDrop,
                        accent = palette.hydrate,
                        values = waterSeries,
                        targetValue = uiState.targets.waterMl.toFloat(),
                        dayLabels = dayLabels,
                        modifier = Modifier.weight(1f)
                    )
                    WeeklyBarCard(
                        title = "Move",
                        avgText = "${moveSeries.average().let { if (it.isNaN()) 0 else it.roundToInt() }}m",
                        icon = Icons.Rounded.DirectionsRun,
                        accent = palette.move,
                        values = moveSeries,
                        targetValue = uiState.targets.moveMinutes.toFloat(),
                        dayLabels = dayLabels,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun NourishPhotoBanner(
    platesLogged: Int,
    platesTarget: Int
) {
    val palette = LocalVitaliaPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(26.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_nourish_card),
            contentDescription = stringResource(R.string.cd_nourish_card),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF0A1D15).copy(alpha = 0.85f),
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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restaurant,
                        contentDescription = null,
                        tint = palette.nourish,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "NOURISH",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
                Text(
                    text = "Whole Bowls",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
            }

            Surface(
                shape = CircleShape,
                color = palette.nourish
            ) {
                Text(
                    text = "$platesLogged / $platesTarget",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun VisualMealTile(
    preset: MealPreset,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = modifier
            .height(104.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("meal_tile_${preset.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(preset.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = preset.icon,
                    contentDescription = preset.title,
                    tint = preset.accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = preset.title,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = preset.accent,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = preset.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = preset.accent
                    )
                }
            }
        }
    }
}

@Composable
private fun LoggedMealChip(
    meal: MealLogEntity,
    onRemove: () -> Unit
) {
    val preset = VitaliaCatalog.mealPresets.firstOrNull { it.id == meal.presetId }
    val tint = preset?.accent ?: LocalVitaliaPalette.current.nourish
    Surface(
        shape = CircleShape,
        color = tint.copy(alpha = 0.14f)
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (preset != null) {
                Icon(preset.icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
            }
            Text(
                text = meal.title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove ${meal.title}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun SleepTrackerCard(
    sleepHours: Float,
    sleepQuality: Int,
    targetHours: Float,
    onUpdateSleep: (Float, Int) -> Unit
) {
    val palette = LocalVitaliaPalette.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SleepMoonIllustration(
                        progress = sleepHours / targetHours.coerceAtLeast(1f),
                        accentColor = palette.rest,
                        modifier = Modifier.size(46.dp)
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = palette.rest, modifier = Modifier.size(16.dp))
                            Text("Sleep", style = MaterialTheme.typography.titleLarge)
                        }
                        Text(
                            text = "${String.format("%.1f", sleepHours)} / ${String.format("%.0f", targetHours)} hrs",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.rest
                        )
                    }
                }

                // Visual 5-Star Quality Selector
                Row {
                    for (star in 1..5) {
                        IconButton(
                            onClick = { onUpdateSleep(sleepHours, star) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (star <= sleepQuality) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = "Quality $star",
                                tint = palette.rest,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Slider(
                value = sleepHours,
                onValueChange = { raw ->
                    val snapped = ((raw * 2f).roundToInt() / 2f).coerceIn(3.0f, 12.0f)
                    onUpdateSleep(snapped, sleepQuality)
                },
                valueRange = 3.0f..12.0f,
                steps = 17,
                colors = SliderDefaults.colors(
                    thumbColor = palette.rest,
                    activeTrackColor = palette.rest
                )
            )
        }
    }
}

@Composable
private fun WeeklyBarCard(
    title: String,
    avgText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    values: List<Float>,
    targetValue: Float,
    dayLabels: List<String>,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                    Text(title, style = MaterialTheme.typography.titleSmall)
                }
                Text(
                    text = avgText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
            }

            MetricBarChart(
                values = values,
                targetValue = targetValue,
                barColor = accent,
                trackColor = accent.copy(alpha = 0.12f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                dayLabels.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
