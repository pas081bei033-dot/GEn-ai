package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DailyTargets
import com.example.ui.theme.LocalVitaliaPalette
import com.example.ui.theme.ThemeMode
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TargetsSettingsSheet(
    currentTargets: DailyTargets,
    currentThemeMode: ThemeMode,
    onDismiss: () -> Unit,
    onSaveTargets: (DailyTargets) -> Unit,
    onChangeThemeMode: (ThemeMode) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val palette = LocalVitaliaPalette.current

    var waterMl by remember { mutableIntStateOf(currentTargets.waterMl) }
    var moveMin by remember { mutableIntStateOf(currentTargets.moveMinutes) }
    var nourishPlates by remember { mutableIntStateOf(currentTargets.nourishPlates) }
    var mindfulMin by remember { mutableIntStateOf(currentTargets.mindfulMinutes) }
    var sleepHours by remember { mutableFloatStateOf(currentTargets.sleepHours) }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daily Targets",
                    style = MaterialTheme.typography.headlineMedium
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            // Theme selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple(ThemeMode.SYSTEM, "Auto", Icons.Rounded.BrightnessAuto),
                    Triple(ThemeMode.LIGHT, "Light", Icons.Rounded.LightMode),
                    Triple(ThemeMode.DARK, "Dark", Icons.Rounded.DarkMode)
                ).forEach { (mode, label, icon) ->
                    FilterChip(
                        selected = currentThemeMode == mode,
                        onClick = { onChangeThemeMode(mode) },
                        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(label) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            TargetSliderRow(
                icon = Icons.Rounded.WaterDrop,
                label = "Hydration",
                valueLabel = "$waterMl ml",
                accent = palette.hydrate,
                value = waterMl.toFloat(),
                range = 1500f..4000f,
                steps = 9,
                onValueChange = { waterMl = ((it / 250f).roundToInt() * 250) }
            )

            TargetSliderRow(
                icon = Icons.Rounded.DirectionsRun,
                label = "Movement",
                valueLabel = "$moveMin min",
                accent = palette.move,
                value = moveMin.toFloat(),
                range = 15f..120f,
                steps = 20,
                onValueChange = { moveMin = ((it / 5f).roundToInt() * 5) }
            )

            TargetSliderRow(
                icon = Icons.Rounded.Restaurant,
                label = "Whole Bowls",
                valueLabel = "$nourishPlates bowls",
                accent = palette.nourish,
                value = nourishPlates.toFloat(),
                range = 2f..6f,
                steps = 3,
                onValueChange = { nourishPlates = it.roundToInt() }
            )

            TargetSliderRow(
                icon = Icons.Rounded.SelfImprovement,
                label = "Mindfulness",
                valueLabel = "$mindfulMin min",
                accent = palette.mind,
                value = mindfulMin.toFloat(),
                range = 5f..45f,
                steps = 7,
                onValueChange = { mindfulMin = ((it / 5f).roundToInt() * 5) }
            )

            TargetSliderRow(
                icon = Icons.Rounded.Bedtime,
                label = "Sleep",
                valueLabel = String.format("%.1f h", sleepHours),
                accent = palette.rest,
                value = sleepHours,
                range = 6.0f..10.0f,
                steps = 7,
                onValueChange = { sleepHours = ((it * 2f).roundToInt() / 2f) }
            )

            Button(
                onClick = {
                    onSaveTargets(
                        DailyTargets(
                            waterMl = waterMl,
                            moveMinutes = moveMin,
                            nourishPlates = nourishPlates,
                            mindfulMinutes = mindfulMin,
                            sleepHours = sleepHours
                        )
                    )
                    onDismiss()
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_targets_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Save Targets", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun TargetSliderRow(
    icon: ImageVector,
    label: String,
    valueLabel: String,
    accent: Color,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                    Text(label, style = MaterialTheme.typography.titleSmall)
                }
                Text(
                    text = valueLabel,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                )
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = range,
                steps = steps,
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent
                )
            )
        }
    }
}
