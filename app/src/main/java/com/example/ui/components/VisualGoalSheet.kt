package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.LifeGoalEntity
import com.example.data.model.LifePillar
import com.example.data.model.VitaliaCatalog
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VisualGoalSheet(
    editingGoal: LifeGoalEntity? = null,
    onDismiss: () -> Unit,
    onSave: (LifeGoalEntity) -> Unit,
    onDelete: ((Long) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedPillar by remember {
        mutableStateOf(editingGoal?.let { LifePillar.fromName(it.pillar) } ?: LifePillar.MOVE)
    }
    var title by remember { mutableStateOf(editingGoal?.title ?: "") }
    var targetValue by remember { mutableFloatStateOf(editingGoal?.targetValue ?: selectedPillar.defaultTarget) }
    var unit by remember { mutableStateOf(editingGoal?.unit ?: selectedPillar.defaultUnit) }
    var stepValue by remember { mutableFloatStateOf(editingGoal?.stepValue ?: selectedPillar.defaultStep) }

    val availableUnits = remember { listOf("min", "ml", "bowls", "hrs", "steps", "km", "x") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editingGoal == null) "New Life Goal" else "Edit Goal",
                    style = MaterialTheme.typography.headlineMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (editingGoal != null && onDelete != null) {
                        IconButton(
                            onClick = {
                                onDelete(editingGoal.id)
                                onDismiss()
                            },
                            modifier = Modifier.testTag("delete_goal_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete goal",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
            }

            // Visual Photo-Backed Pillar Cards
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(LifePillar.entries) { pillar ->
                    val selected = pillar == selectedPillar
                    val accent = pillar.accentColor()
                    val borderColor by animateColorAsState(
                        targetValue = if (selected) accent else Color.Transparent,
                        label = "pillarBorder"
                    )
                    Surface(
                        modifier = Modifier
                            .size(width = 108.dp, height = 88.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                selectedPillar = pillar
                                if (editingGoal == null) {
                                    targetValue = pillar.defaultTarget
                                    unit = pillar.defaultUnit
                                    stepValue = pillar.defaultStep
                                }
                            }
                            .testTag("pillar_card_${pillar.name.lowercase()}"),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(if (selected) 2.5.dp else 0.dp, borderColor)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = pillar.imageRes),
                                contentDescription = pillar.shortLabel,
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
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = pillar.icon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = pillar.shortLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // 1-Tap Visual Presets (when creating)
            if (editingGoal == null) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(VitaliaCatalog.goalPresets) { preset ->
                        val isMatch = title == preset.title
                        FilterChip(
                            selected = isMatch,
                            onClick = {
                                selectedPillar = preset.pillar
                                title = preset.title
                                targetValue = preset.targetValue
                                unit = preset.unit
                                stepValue = preset.stepValue
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = preset.pillar.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(preset.title) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 32) title = it },
                label = { Text("Goal Name") },
                placeholder = { Text(selectedPillar.shortLabel + " Ritual") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_title_input")
            )

            // Visual Numeric Target Stepper
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = selectedPillar.softContainerColor(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "DAILY TARGET",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val displayTarget = if (targetValue % 1f == 0f) {
                            targetValue.roundToInt().toString()
                        } else {
                            String.format("%.1f", targetValue)
                        }
                        Text(
                            text = "$displayTarget $unit",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = selectedPillar.accentColor()
                            )
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = {
                                targetValue = (targetValue - stepValue).coerceAtLeast(stepValue)
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease target")
                        }
                        IconButton(
                            onClick = {
                                targetValue = (targetValue + stepValue).coerceAtMost(20000f)
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(selectedPillar.accentColor())
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase target", tint = Color.White)
                        }
                    }
                }
            }

            // Unit selector chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableUnits.forEach { u ->
                    FilterChip(
                        selected = unit == u,
                        onClick = {
                            unit = u
                            when (u) {
                                "ml" -> {
                                    stepValue = 250f
                                    if (targetValue < 500f) targetValue = 2000f
                                }
                                "steps" -> {
                                    stepValue = 1000f
                                    if (targetValue < 1000f) targetValue = 8000f
                                }
                                "hrs" -> {
                                    stepValue = 0.5f
                                    if (targetValue > 16f) targetValue = 8f
                                }
                                "min" -> {
                                    stepValue = 5f
                                    if (targetValue > 240f) targetValue = 30f
                                }
                                else -> {
                                    stepValue = 1f
                                    if (targetValue > 20f) targetValue = 3f
                                }
                            }
                        },
                        label = { Text(u) }
                    )
                }
            }

            Button(
                onClick = {
                    val cleanTitle = title.trim().ifEmpty { "${selectedPillar.shortLabel} Ritual" }
                    val entity = if (editingGoal != null) {
                        editingGoal.copy(
                            title = cleanTitle,
                            pillar = selectedPillar.name,
                            targetValue = targetValue,
                            unit = unit,
                            stepValue = stepValue
                        )
                    } else {
                        LifeGoalEntity(
                            title = cleanTitle,
                            pillar = selectedPillar.name,
                            targetValue = targetValue,
                            unit = unit,
                            stepValue = stepValue
                        )
                    }
                    onSave(entity)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = selectedPillar.accentColor(),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_goal_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (editingGoal == null) "Add Goal" else "Save Changes",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
