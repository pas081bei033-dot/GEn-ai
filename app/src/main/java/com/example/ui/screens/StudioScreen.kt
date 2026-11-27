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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.sp
import com.example.data.model.BreathingPattern
import com.example.data.model.GuidedSession
import com.example.data.model.VitaliaCatalog
import com.example.ui.components.BreathingLotusOrb
import kotlinx.coroutines.delay

@Composable
fun StudioScreen(
    mindfulMinutesToday: Int,
    moveMinutesToday: Int,
    onLogBreathingMinutes: (Int) -> Unit,
    onStartGuidedSession: (GuidedSession) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPattern by remember { mutableStateOf(BreathingPattern.CALM) }
    var isBreathing by remember { mutableStateOf(false) }
    var elapsedCycleTicks by remember { mutableIntStateOf(0) }
    var phaseName by remember { mutableStateOf("Ready") }
    var phaseCountdown by remember { mutableIntStateOf(selectedPattern.inhaleSec) }
    var orbScale by remember { mutableFloatStateOf(0.58f) }

    val totalCycleSec = remember(selectedPattern) {
        selectedPattern.inhaleSec + selectedPattern.holdSec + selectedPattern.exhaleSec + selectedPattern.holdOutSec
    }

    LaunchedEffect(isBreathing, selectedPattern) {
        if (!isBreathing) {
            phaseName = "Ready"
            phaseCountdown = selectedPattern.inhaleSec
            orbScale = 0.58f
            return@LaunchedEffect
        }
        val tickMs = 100L
        var msInCycle = 0L
        while (isBreathing) {
            val cycleMs = totalCycleSec * 1000L
            val inhaleMs = selectedPattern.inhaleSec * 1000L
            val holdMs = selectedPattern.holdSec * 1000L
            val exhaleMs = selectedPattern.exhaleSec * 1000L

            when {
                msInCycle < inhaleMs -> {
                    phaseName = "Inhale"
                    val t = msInCycle.toFloat() / inhaleMs.coerceAtLeast(1L)
                    orbScale = 0.52f + 0.46f * t
                    phaseCountdown = ((inhaleMs - msInCycle) / 1000L).toInt() + 1
                }
                msInCycle < inhaleMs + holdMs -> {
                    phaseName = "Hold"
                    orbScale = 0.98f
                    phaseCountdown = ((inhaleMs + holdMs - msInCycle) / 1000L).toInt() + 1
                }
                msInCycle < inhaleMs + holdMs + exhaleMs -> {
                    phaseName = "Exhale"
                    val t = (msInCycle - inhaleMs - holdMs).toFloat() / exhaleMs.coerceAtLeast(1L)
                    orbScale = 0.98f - 0.46f * t
                    phaseCountdown = ((inhaleMs + holdMs + exhaleMs - msInCycle) / 1000L).toInt() + 1
                }
                else -> {
                    phaseName = "Rest"
                    orbScale = 0.52f
                    phaseCountdown = ((cycleMs - msInCycle) / 1000L).toInt() + 1
                }
            }

            delay(tickMs)
            msInCycle += tickMs
            if (msInCycle >= cycleMs) {
                msInCycle = 0L
                elapsedCycleTicks += 1
            }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Wellness Studio", style = MaterialTheme.typography.headlineLarge)
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${mindfulMinutesToday}m mind • ${moveMinutesToday}m move",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Interactive Breathing Lotus Pacer Card
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                    imageVector = Icons.Rounded.Air,
                                    contentDescription = null,
                                    tint = selectedPattern.accent
                                )
                                Text("Breathe", style = MaterialTheme.typography.titleLarge)
                            }
                            Text(
                                text = selectedPattern.ratioLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = selectedPattern.accent
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BreathingPattern.entries.forEach { pattern ->
                                FilterChip(
                                    selected = selectedPattern == pattern,
                                    onClick = {
                                        selectedPattern = pattern
                                        isBreathing = false
                                    },
                                    label = { Text(pattern.title) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier.size(210.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            BreathingLotusOrb(
                                scaleFraction = orbScale,
                                accentColor = selectedPattern.accent,
                                isRunning = isBreathing,
                                modifier = Modifier.fillMaxSize()
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (isBreathing) "$phaseCountdown" else "Tap",
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (isBreathing) 38.sp else 24.sp
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = phaseName.uppercase(),
                                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp),
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    isBreathing = false
                                    elapsedCycleTicks = 0
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Icon(Icons.Rounded.Replay, contentDescription = "Reset breathing")
                            }

                            Button(
                                onClick = { isBreathing = !isBreathing },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = selectedPattern.accent,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("breathe_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (isBreathing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (isBreathing) "Pause" else "Start")
                            }

                            Button(
                                onClick = {
                                    isBreathing = false
                                    val minsToLog = (elapsedCycleTicks.coerceAtLeast(1) * 1).coerceAtLeast(5)
                                    elapsedCycleTicks = 0
                                    onLogBreathingMinutes(minsToLog)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("log_breathe_button")
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("+5m")
                            }
                        }
                    }
                }
            }

            // Guided Visual Sessions Section
            item {
                Text("Guided Sessions", style = MaterialTheme.typography.titleLarge)
            }

            val chunked = VitaliaCatalog.guidedSessions.chunked(2)
            items(chunked.size) { rowIdx ->
                val pair = chunked[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { session ->
                        GuidedSessionPhotoCard(
                            session = session,
                            onClick = { onStartGuidedSession(session) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun GuidedSessionPhotoCard(
    session: GuidedSession,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = session.pillar.accentColor()
    Surface(
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .height(170.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("guided_session_${session.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = session.imageRes),
                contentDescription = session.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0A1410).copy(alpha = 0.22f),
                                Color(0xFF0A1410).copy(alpha = 0.86f)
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
                    color = Color.Black.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = "${session.durationMinutes}m",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Start ${session.title}",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = session.intensityLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}
