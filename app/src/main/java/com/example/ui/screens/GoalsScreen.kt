package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.LifeGoalEntity
import com.example.data.model.LifePillar
import com.example.ui.components.MiniRingProgress
import com.example.ui.theme.HydrateAqua
import com.example.ui.theme.MeadowMint
import com.example.ui.theme.MindLavender
import com.example.ui.theme.MoveCoral
import com.example.ui.theme.RestAmber
import com.example.ui.viewmodel.VitaliaUiState
import kotlin.math.roundToInt

private data class MilestoneBadge(
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val unlocked: Boolean
)

@Composable
fun GoalsScreen(
    uiState: VitaliaUiState,
    onSelectFilter: (LifePillar?) -> Unit,
    onIncrementGoal: (LifeGoalEntity) -> Unit,
    onToggleGoal: (LifeGoalEntity) -> Unit,
    onEditGoal: (LifeGoalEntity) -> Unit,
    onAddNewGoal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badges = listOf(
        MilestoneBadge("First Step", Icons.Rounded.AutoAwesome, MeadowMint, uiState.goals.any { it.isCompletedToday }),
        MilestoneBadge("Hydrated", Icons.Rounded.WaterDrop, HydrateAqua, uiState.activeCheckIn.waterMl >= uiState.targets.waterMl),
        MilestoneBadge("5d Flame", Icons.Rounded.LocalFireDepartment, MoveCoral, uiState.bestStreakDays >= 5),
        MilestoneBadge("7d Rhythm", Icons.Rounded.EmojiEvents, RestAmber, uiState.bestStreakDays >= 7),
        MilestoneBadge("Balanced", Icons.Rounded.WorkspacePremium, MindLavender, uiState.activeVitalityScore >= 80)
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Life Goals", style = MaterialTheme.typography.headlineLarge)
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .height(44.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onAddNewGoal)
                            .testTag("add_goal_header_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "New",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }

            // Milestone Medallions Strip
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(badges) { badge ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (badge.unlocked) badge.color.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.width(96.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (badge.unlocked) badge.color
                                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = badge.icon,
                                        contentDescription = badge.title,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = badge.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (badge.unlocked) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Pillar Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedPillarFilter == null,
                            onClick = { onSelectFilter(null) },
                            label = { Text("All") }
                        )
                    }
                    items(LifePillar.entries) { pillar ->
                        FilterChip(
                            selected = uiState.selectedPillarFilter == pillar,
                            onClick = { onSelectFilter(pillar) },
                            leadingIcon = {
                                Icon(
                                    imageVector = pillar.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(pillar.shortLabel) }
                        )
                    }
                }
            }

            if (uiState.filteredGoals.isEmpty()) {
                item {
                    EmptyGoalsVisualCard(onAddNewGoal = onAddNewGoal)
                }
            } else {
                items(uiState.filteredGoals, key = { it.id }) { goal ->
                    VisualGoalCard(
                        goal = goal,
                        onIncrement = { onIncrementGoal(goal) },
                        onToggleComplete = { onToggleGoal(goal) },
                        onClick = { onEditGoal(goal) }
                    )
                }
            }
        }
    }
}

@Composable
private fun VisualGoalCard(
    goal: LifeGoalEntity,
    onIncrement: () -> Unit,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit
) {
    val pillar = LifePillar.fromName(goal.pillar)
    val accent = pillar.accentColor()
    val progress = (goal.currentValue / goal.targetValue.coerceAtLeast(1f)).coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("goal_card_${goal.id}")
    ) {
        Column {
            // Photo Header Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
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
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.15f),
                                    Color.Black.copy(alpha = 0.72f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accent
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(pillar.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Text(
                                text = pillar.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                                color = Color.White
                            )
                        }
                    }
                }

                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            // Bottom Interactive Progress Bar & Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier.size(46.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        MiniRingProgress(
                            progress = progress,
                            accentColor = accent,
                            trackColor = accent.copy(alpha = 0.16f),
                            strokeWidth = 4.5.dp,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = "${(progress * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Column {
                        val currentStr = if (goal.currentValue % 1f == 0f) goal.currentValue.roundToInt().toString()
                        else String.format("%.1f", goal.currentValue)
                        val targetStr = if (goal.targetValue % 1f == 0f) goal.targetValue.roundToInt().toString()
                        else String.format("%.1f", goal.targetValue)
                        Text(
                            text = "$currentStr / $targetStr ${goal.unit}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        val stepStr = if (goal.stepValue % 1f == 0f) goal.stepValue.roundToInt().toString()
                        else String.format("%.1f", goal.stepValue)
                        Text(
                            text = "Step +$stepStr ${goal.unit}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onIncrement,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(pillar.softContainerColor())
                            .testTag("increment_goal_${goal.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Increment goal",
                            tint = accent
                        )
                    }

                    IconButton(
                        onClick = onToggleComplete,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (goal.isCompletedToday) accent else MaterialTheme.colorScheme.surfaceVariant)
                            .testTag("toggle_goal_${goal.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Toggle completion",
                            tint = if (goal.isCompletedToday) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyGoalsVisualCard(onAddNewGoal: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAddNewGoal)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(42.dp)
            )
            Text("No goals in this pillar", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Tap + to add",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}
