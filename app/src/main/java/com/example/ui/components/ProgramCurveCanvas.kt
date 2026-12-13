package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FrequencyStage
import com.example.model.Lang
import com.example.model.Strings
import com.example.ui.theme.BandAlphaColor
import com.example.ui.theme.BandBetaColor
import com.example.ui.theme.BandDeltaColor
import com.example.ui.theme.BandEpsilonColor
import com.example.ui.theme.BandGammaColor
import com.example.ui.theme.BandThetaColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlin.math.ln

/**
 * Interactive Canvas Frequency Curve Preview for multi-stage BrainwavePresets.
 * Displays color-coded Epsilon/Delta/Theta/Alpha/Beta/Gamma bands on a full 0.1–100 Hz
 * logarithmic Y-axis, glowing ramp trajectory across time, stage dividers, tap-to-select
 * stage picking, and optional live playback cursor.
 */
@Composable
fun ProgramCurveCanvas(
    lang: Lang,
    stages: List<FrequencyStage>,
    selectedStageIndex: Int = -1,
    playbackProgress: Float? = null,
    height: Dp = 148.dp,
    showLegend: Boolean = true,
    onSelectStage: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = Strings.of(lang)
    val totalMin = stages.sumOf { it.durationMinutes.coerceAtLeast(1) }.coerceAtLeast(1)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF040812))
            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (showLegend) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (s.isEnglish)
                        "FREQUENCY CURVE · ${stages.size} STAGES · $totalMin MIN"
                    else
                        "FREQUENZVERLAUF · ${stages.size} PHASEN · $totalMin MIN",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    BandMiniTag("ε", BandEpsilonColor)
                    BandMiniTag("Δ", BandDeltaColor)
                    BandMiniTag("θ", BandThetaColor)
                    BandMiniTag("α", BandAlphaColor)
                    BandMiniTag("β", BandBetaColor)
                    BandMiniTag("γ", BandGammaColor)
                }
            }
        }

        val interactiveModifier = if (onSelectStage != null && stages.isNotEmpty()) {
            Modifier.pointerInput(stages, totalMin) {
                detectTapGestures { offset ->
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    val tapMin = (offset.x / w).coerceIn(0f, 1f) * totalMin
                    var cursor = 0f
                    var hitIndex = stages.lastIndex
                    for (idx in stages.indices) {
                        val dur = stages[idx].durationMinutes.coerceAtLeast(1).toFloat()
                        if (tapMin <= cursor + dur) {
                            hitIndex = idx
                            break
                        }
                        cursor += dur
                    }
                    onSelectStage(hitIndex)
                }
            }
        } else {
            Modifier
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .then(interactiveModifier)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (stages.isEmpty()) return@Canvas
                val w = size.width
                val h = size.height
                val topPad = 10.dp.toPx()
                val botPad = 12.dp.toPx()
                val usableH = (h - topPad - botPad).coerceAtLeast(1f)

                // Full logarithmic mapping: 0.1 Hz (Epsilon) .. 100 Hz (Hyper-Gamma)
                val minLog = ln(0.1f)
                val maxLog = ln(100.0f)
                fun hzToY(hz: Float): Float {
                    val clamped = hz.coerceIn(0.1f, 100.0f)
                    val norm = ((ln(clamped) - minLog) / (maxLog - minLog)).coerceIn(0f, 1f)
                    return topPad + usableH * (1f - norm)
                }

                // 1. Color-coded Brainwave Band Horizontal Zones (full ε..γ spectrum)
                val zones = listOf(
                    Triple(0.1f, 0.5f, BandEpsilonColor),
                    Triple(0.5f, 4.0f, BandDeltaColor),
                    Triple(4.0f, 8.0f, BandThetaColor),
                    Triple(8.0f, 13.0f, BandAlphaColor),
                    Triple(13.0f, 30.0f, BandBetaColor),
                    Triple(30.0f, 100.0f, BandGammaColor)
                )
                zones.forEach { (low, high, color) ->
                    val yTop = hzToY(high)
                    val yBot = hzToY(low)
                    drawRect(
                        color = color.copy(alpha = 0.065f),
                        topLeft = Offset(0f, yTop),
                        size = Size(w, (yBot - yTop).coerceAtLeast(1f))
                    )
                    drawLine(
                        color = color.copy(alpha = 0.18f),
                        start = Offset(0f, yTop),
                        end = Offset(w, yTop),
                        strokeWidth = 0.8f
                    )
                }

                // 2. Highlight currently selected stage column in Editor
                var cursorMin = 0f
                stages.forEachIndexed { idx, stage ->
                    val dur = stage.durationMinutes.coerceAtLeast(1).toFloat()
                    val x0 = (cursorMin / totalMin) * w
                    val x1 = ((cursorMin + dur) / totalMin) * w
                    if (idx == selectedStageIndex) {
                        drawRect(
                            color = stage.primaryBand.color.copy(alpha = 0.16f),
                            topLeft = Offset(x0, 0f),
                            size = Size((x1 - x0).coerceAtLeast(2f), h)
                        )
                        // Top accent bar for active selection
                        drawLine(
                            color = stage.primaryBand.color,
                            start = Offset(x0, 1.5.dp.toPx()),
                            end = Offset(x1, 1.5.dp.toPx()),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    if (idx > 0) {
                        drawLine(
                            color = Color(0xFF283A5A),
                            start = Offset(x0, 0f),
                            end = Offset(x0, h),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )
                    }
                    cursorMin += dur
                }

                // 3. Draw glowing multi-stage trajectory curve + filled gradient area
                val linePath = Path()
                val fillPath = Path()
                cursorMin = 0f
                stages.forEachIndexed { idx, stage ->
                    val dur = stage.durationMinutes.coerceAtLeast(1).toFloat()
                    val x0 = (cursorMin / totalMin) * w
                    val x1 = ((cursorMin + dur) / totalMin) * w
                    val y0 = hzToY(stage.startBeatHz)
                    val y1 = hzToY(stage.endBeatHz)

                    if (idx == 0) {
                        linePath.moveTo(x0, y0)
                        fillPath.moveTo(x0, h - botPad)
                        fillPath.lineTo(x0, y0)
                    } else {
                        linePath.lineTo(x0, y0)
                        fillPath.lineTo(x0, y0)
                    }
                    linePath.lineTo(x1, y1)
                    fillPath.lineTo(x1, y1)

                    // Draw glowing segment colored by stage's dominant brainwave band
                    val segColor = stage.primaryBand.color
                    val isSelected = idx == selectedStageIndex
                    drawLine(
                        color = segColor.copy(alpha = if (isSelected) 0.36f else 0.24f),
                        start = Offset(x0, y0),
                        end = Offset(x1, y1),
                        strokeWidth = if (isSelected) 11.dp.toPx() else 8.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = segColor,
                        start = Offset(x0, y0),
                        end = Offset(x1, y1),
                        strokeWidth = if (isSelected) 3.5.dp.toPx() else 2.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Optional subtle 40 Hz gamma shimmer line if gammaPulseOverlay is enabled
                    if (stage.gammaPulseOverlay) {
                        val yGamma = hzToY(40.0f)
                        drawLine(
                            color = BandGammaColor.copy(alpha = 0.55f),
                            start = Offset(x0 + 2.dp.toPx(), yGamma),
                            end = Offset((x1 - 2.dp.toPx()).coerceAtLeast(x0 + 2.dp.toPx()), yGamma),
                            strokeWidth = 1.6.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
                        )
                    }

                    // Node markers
                    drawCircle(color = ObsidianBase, radius = 4.5.dp.toPx(), center = Offset(x0, y0))
                    drawCircle(color = segColor, radius = 3.dp.toPx(), center = Offset(x0, y0))
                    if (idx == stages.lastIndex) {
                        drawCircle(color = ObsidianBase, radius = 4.5.dp.toPx(), center = Offset(x1, y1))
                        drawCircle(color = segColor, radius = 3.dp.toPx(), center = Offset(x1, y1))
                    }
                    cursorMin += dur
                }

                fillPath.lineTo(w, h - botPad)
                fillPath.close()
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            stages.first().primaryBand.color.copy(alpha = 0.16f),
                            Color.Transparent
                        )
                    )
                )

                // White-hot inner core stroke along full trajectory
                drawPath(
                    path = linePath,
                    color = Color.White.copy(alpha = 0.65f),
                    style = Stroke(
                        width = 1.1.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // 4. Optional Live Playback Playhead
                if (playbackProgress != null) {
                    val px = (playbackProgress.coerceIn(0f, 1f)) * w
                    drawLine(
                        color = Color.White.copy(alpha = 0.85f),
                        start = Offset(px, 0f),
                        end = Offset(px, h),
                        strokeWidth = 1.6.dp.toPx()
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 4.dp.toPx(),
                        center = Offset(px, topPad)
                    )
                }
            }
        }

        // Bottom Timeline Axis Markers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("0 ${s.curveMinutes}", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextMuted)
            Text(
                text = if (onSelectStage != null) s.editorCurveTapHint else "${totalMin / 2} ${s.curveMinutes}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = if (onSelectStage != null) TextSecondary else TextMuted,
                maxLines = 1
            )
            Text("$totalMin ${s.curveMinutes}", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextMuted)
        }
    }
}

@Composable
private fun BandMiniTag(symbol: String, color: Color) {
    Text(
        text = symbol,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 10.sp,
        color = color
    )
}
