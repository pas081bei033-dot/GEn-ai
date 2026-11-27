package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HydrateAqua
import com.example.ui.theme.LuminousMint
import com.example.ui.theme.MeadowMint
import com.example.ui.theme.MindLavender
import com.example.ui.theme.MoveCoral
import com.example.ui.theme.RestAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VitalityScoreRing(
    score: Int,
    modifier: Modifier = Modifier,
    ringSize: Dp = 128.dp,
    strokeWidth: Dp = 12.dp,
    trackColor: Color = Color.White.copy(alpha = 0.22f),
    textColor: Color = Color.White
) {
    val targetFraction = (score / 100f).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "vitalityRing"
    )

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)

            // Outer soft glow track
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Inner delicate guide ring
            drawCircle(
                color = trackColor.copy(alpha = 0.45f),
                radius = (size.minDimension / 2f) - strokePx * 1.45f,
                style = Stroke(width = 1.5.dp.toPx())
            )

            if (animatedFraction > 0.005f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(LuminousMint, HydrateAqua, RestAmber, LuminousMint)
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedFraction,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score%",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    fontSize = 30.sp
                )
            )
            Text(
                text = "VITALITY",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = textColor.copy(alpha = 0.85f),
                    letterSpacing = 1.4.sp
                )
            )
        }
    }
}

@Composable
fun MiniRingProgress(
    progress: Float,
    accentColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 4.dp
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "miniRing"
    )
    Canvas(modifier = modifier) {
        val strokePx = strokeWidth.toPx()
        val inset = strokePx / 2f
        val arcSize = Size(size.width - strokePx, size.height - strokePx)
        drawArc(
            color = trackColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )
        if (animated > 0.005f) {
            drawArc(
                color = accentColor,
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun HydrationWaveVessel(
    progress: Float,
    modifier: Modifier = Modifier,
    waveColor: Color = HydrateAqua,
    vesselBorderColor: Color = HydrateAqua.copy(alpha = 0.35f),
    backgroundTint: Color = HydrateAqua.copy(alpha = 0.08f)
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0.04f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "waterLevel"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "waterWaves")
    val phase1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase1"
    )
    val phase2 by infiniteTransition.animateFloat(
        initialValue = (2f * PI).toFloat(),
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase2"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val corner = w * 0.34f
        val containerPath = Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = 2.dp.toPx(),
                    top = 2.dp.toPx(),
                    right = w - 2.dp.toPx(),
                    bottom = h - 2.dp.toPx(),
                    cornerRadius = CornerRadius(corner, corner)
                )
            )
        }

        drawPath(path = containerPath, color = backgroundTint)

        clipPath(containerPath) {
            val baseWaterY = h * (1f - animatedProgress)
            val amplitude = 5.dp.toPx()

            // Back wave
            val backPath = Path().apply {
                moveTo(0f, h)
                lineTo(0f, baseWaterY)
                var x = 0f
                while (x <= w) {
                    val y = baseWaterY + sin((x / w) * 2.2 * PI + phase2).toFloat() * (amplitude * 0.85f)
                    lineTo(x, y)
                    x += 4f
                }
                lineTo(w, h)
                close()
            }
            drawPath(
                path = backPath,
                color = waveColor.copy(alpha = 0.38f)
            )

            // Front gradient wave
            val frontPath = Path().apply {
                moveTo(0f, h)
                lineTo(0f, baseWaterY)
                var x = 0f
                while (x <= w) {
                    val y = baseWaterY + sin((x / w) * 2.0 * PI + phase1).toFloat() * amplitude
                    lineTo(x, y)
                    x += 4f
                }
                lineTo(w, h)
                close()
            }
            drawPath(
                path = frontPath,
                brush = Brush.verticalGradient(
                    colors = listOf(waveColor.copy(alpha = 0.85f), waveColor),
                    startY = baseWaterY,
                    endY = h
                )
            )

            // Subtle rising bubbles
            val bubbleY1 = h - ((phase1 / (2f * PI).toFloat()) * h * animatedProgress)
            val bubbleY2 = h - (((phase2 / (2f * PI).toFloat()) + 0.4f) % 1f) * h * animatedProgress
            if (animatedProgress > 0.15f) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.35f),
                    radius = 3.dp.toPx(),
                    center = Offset(w * 0.32f, bubbleY1.coerceIn(baseWaterY + 8f, h - 8f))
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.25f),
                    radius = 2.dp.toPx(),
                    center = Offset(w * 0.68f, bubbleY2.coerceIn(baseWaterY + 8f, h - 8f))
                )
            }
        }

        // Level measurement ticks on right edge
        for (i in 1..3) {
            val tickY = h * (i / 4f)
            drawLine(
                color = vesselBorderColor.copy(alpha = 0.6f),
                start = Offset(w - 11.dp.toPx(), tickY),
                end = Offset(w - 5.dp.toPx(), tickY),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        drawPath(
            path = containerPath,
            color = vesselBorderColor,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

@Composable
fun BreathingLotusOrb(
    scaleFraction: Float,
    accentColor: Color,
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    val smoothScale by animateFloatAsState(
        targetValue = scaleFraction.coerceIn(0.45f, 1.0f),
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "breathScale"
    )
    val infiniteRotation = rememberInfiniteTransition(label = "lotusSpin")
    val angle by infiniteRotation.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lotusAngle"
    )
    val rotationDeg = if (isRunning) angle else 0f

    Canvas(modifier = modifier) {
        val maxRadius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Outer ambient aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.28f),
                    accentColor.copy(alpha = 0.05f),
                    Color.Transparent
                ),
                center = center,
                radius = maxRadius * smoothScale * 1.05f
            ),
            radius = maxRadius * smoothScale,
            center = center
        )

        // Concentric botanical petals
        val petalCount = 8
        val petalOrbit = maxRadius * 0.30f * smoothScale
        val petalRadius = maxRadius * 0.34f * smoothScale
        for (i in 0 until petalCount) {
            val rad = Math.toRadians((i * (360.0 / petalCount)) + rotationDeg)
            val px = center.x + (cos(rad) * petalOrbit).toFloat()
            val py = center.y + (sin(rad) * petalOrbit).toFloat()
            drawCircle(
                color = accentColor.copy(alpha = 0.16f),
                radius = petalRadius,
                center = Offset(px, py)
            )
        }

        // Core luminous sphere
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.45f),
                    accentColor.copy(alpha = 0.88f),
                    accentColor
                ),
                center = Offset(center.x - maxRadius * 0.1f, center.y - maxRadius * 0.1f),
                radius = maxRadius * 0.48f * smoothScale
            ),
            radius = maxRadius * 0.44f * smoothScale,
            center = center
        )
    }
}

@Composable
fun SleepMoonIllustration(
    progress: Float,
    accentColor: Color = RestAmber,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "sleepArc"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2f, h / 2f)
        val radius = size.minDimension * 0.34f

        // Soft starlight dots
        drawCircle(accentColor.copy(alpha = 0.7f), radius = 2.dp.toPx(), center = Offset(w * 0.22f, h * 0.24f))
        drawCircle(accentColor.copy(alpha = 0.5f), radius = 1.5.dp.toPx(), center = Offset(w * 0.78f, h * 0.28f))
        drawCircle(accentColor.copy(alpha = 0.6f), radius = 2.dp.toPx(), center = Offset(w * 0.74f, h * 0.76f))

        // Outer track & progress arc
        val stroke = 4.dp.toPx()
        drawCircle(
            color = accentColor.copy(alpha = 0.18f),
            radius = radius * 1.28f,
            center = center,
            style = Stroke(width = stroke)
        )
        if (animatedProgress > 0.01f) {
            drawArc(
                color = accentColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = Offset(center.x - radius * 1.28f, center.y - radius * 1.28f),
                size = Size(radius * 2.56f, radius * 2.56f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }

        // Crescent moon inside
        drawCircle(
            color = accentColor,
            radius = radius * 0.68f,
            center = center
        )
        drawCircle(
            color = Color(0xFF1F1B12).copy(alpha = 0.14f),
            radius = radius * 0.55f,
            center = Offset(center.x + radius * 0.32f, center.y - radius * 0.22f)
        )
    }
}

@Composable
fun VitalityAreaChart(
    values: List<Float>,
    labels: List<String>,
    lineColor: Color = MeadowMint,
    gridColor: Color = Color.Gray.copy(alpha = 0.16f),
    modifier: Modifier = Modifier
) {
    if (values.isEmpty()) return

    val animatedReveal by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "areaReveal"
    )

    Canvas(modifier = modifier) {
        val padH = 14.dp.toPx()
        val padTop = 14.dp.toPx()
        val padBottom = 14.dp.toPx()
        val chartW = (size.width - padH * 2f).coerceAtLeast(1f)
        val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)

        // Subtle horizontal guide lines
        for (i in 0..2) {
            val y = padTop + chartH * (i / 2f)
            drawLine(
                color = gridColor,
                start = Offset(padH, y),
                end = Offset(size.width - padH, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
            )
        }

        val count = values.size
        val stepX = if (count > 1) chartW / (count - 1) else chartW
        val points = values.mapIndexed { idx, value ->
            val clamped = (value / 100f).coerceIn(0f, 1f) * animatedReveal
            val x = padH + idx * stepX
            val y = padTop + chartH * (1f - clamped)
            Offset(x, y)
        }

        if (points.size >= 2) {
            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val prev = points[i - 1]
                    val curr = points[i]
                    val midX = (prev.x + curr.x) / 2f
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, padTop + chartH)
                lineTo(points.first().x, padTop + chartH)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.34f), lineColor.copy(alpha = 0.02f)),
                    startY = padTop,
                    endY = padTop + chartH
                )
            )

            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        points.forEachIndexed { index, pt ->
            val isLast = index == points.lastIndex
            drawCircle(
                color = Color.White,
                radius = if (isLast) 6.dp.toPx() else 4.5.dp.toPx(),
                center = pt
            )
            drawCircle(
                color = lineColor,
                radius = if (isLast) 4.dp.toPx() else 3.dp.toPx(),
                center = pt
            )
        }
    }
}

@Composable
fun MetricBarChart(
    values: List<Float>,
    targetValue: Float,
    barColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    if (values.isEmpty()) return
    val maxVal = maxOf(targetValue * 1.15f, values.maxOrNull() ?: 1f, 1f)
    val animatedScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "barReveal"
    )

    Canvas(modifier = modifier) {
        val padH = 8.dp.toPx()
        val padV = 8.dp.toPx()
        val usableW = (size.width - padH * 2f).coerceAtLeast(1f)
        val usableH = (size.height - padV * 2f).coerceAtLeast(1f)
        val slotW = usableW / values.size
        val barW = (slotW * 0.44f).coerceIn(8.dp.toPx(), 24.dp.toPx())

        // Target threshold dashed line
        val targetFraction = (targetValue / maxVal).coerceIn(0f, 1f)
        val targetY = padV + usableH * (1f - targetFraction)
        drawLine(
            color = barColor.copy(alpha = 0.45f),
            start = Offset(padH, targetY),
            end = Offset(size.width - padH, targetY),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
        )

        values.forEachIndexed { idx, value ->
            val left = padH + idx * slotW + (slotW - barW) / 2f
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(left, padV),
                size = Size(barW, usableH),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
            val fillFrac = (value / maxVal).coerceIn(0f, 1f) * animatedScale
            val fillH = (usableH * fillFrac).coerceAtLeast(if (value > 0f) 6.dp.toPx() else 0f)
            if (fillH > 0f) {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(barColor, barColor.copy(alpha = 0.72f))
                    ),
                    topLeft = Offset(left, padV + usableH - fillH),
                    size = Size(barW, fillH),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                )
            }
        }
    }
}
