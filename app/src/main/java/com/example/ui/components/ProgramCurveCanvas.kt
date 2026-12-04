package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BrainwaveBand
import com.example.model.FrequencyStage
import com.example.ui.theme.BandAlphaColor
import com.example.ui.theme.BandBetaColor
import com.example.ui.theme.BandDeltaColor
import com.example.ui.theme.BandGammaColor
import com.example.ui.theme.BandThetaColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlin.math.ln
import com.example.model.Lang
import com.example.model.Strings

/**
 * Interactive Canvas Frequency Curve Preview for multi-stage BrainwavePresets.
 * Displays color-coded Delta/Theta/Alpha/Beta/Gamma bands on a smooth logarithmic Y-axis,
 * glowing ramp trajectory across time, stage dividers, and optional live playback cursor.
 */
@Composable
fun ProgramCurveCanvas(
    lang: Lang,
    stages: List<FrequencyStage>,
    selectedStageIndex: Int = -1,
    playbackProgress: Float? = null,
    height: Dp = 148.dp,
    showLegend: Boolean = true,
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
                        "FREQUENCY CURVE · ${stages.size} PHASES · $totalMin MIN"
                    else
                        "FREQUENZVERLAUF · ${stages.size} PHASEN · $totalMin MIN",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BandMiniTag("Δ", BandDeltaColor)
                    BandMiniTag("θ", BandThetaColor)
                    BandMiniTag("α", BandAlphaColor)
                    BandMiniTag("β", BandBetaColor)
                    BandMiniTag("γ", BandGammaColor)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (stages.isEmpty()) return@Canvas
                val w = size.width
                val h = size.height
                val topPad = 10.dp.toPx()
                val botPad = 12.dp.toPx()
                val usableH = (h - topPad - botPad).coerceAtLeast(1f)

                // Logarithmic mapping: 0.4 Hz (bottom) .. 50 Hz (top) so Delta/Theta/Alpha/Beta/Gamma all stay legible!
                val minLog = ln(0.4f)
                val maxLog = ln(55.0f)
                fun hzToY(hz: Float): Float {
                    val clamped = hz.coerceIn(0.4f, 55.0f)
                    val norm = ((ln(clamped) - minLog) / (maxLog - minLog)).coerceIn(0f, 1f)
                    return topPad + usableH * (1f - norm)
                }

                // 1. Color-coded Brainwave Band Horizontal Zones
                val zones = listOf(
                    Triple(0.4f, 4.0f, BandDeltaColor),
                    Triple(4.0f, 8.0f, BandThetaColor),
                    Triple(8.0f, 13.0f, BandAlphaColor),
                    Triple(13.0f, 30.0f, BandBetaColor),
                    Triple(30.0f, 55.0f, BandGammaColor)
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
                    val x0 = (cursorMin / totalMin) * w
                    val x1 = ((cursorMin + stage.durationMinutes) / totalMin) * w
                    if (idx == selectedStageIndex) {
                        drawRect(
                            color = stage.primaryBand.color.copy(alpha = 0.14f),
                            topLeft = Offset(x0, 0f),
                            size = Size((x1 - x0).coerceAtLeast(2f), h)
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
                    cursorMin += stage.durationMinutes
                }

                // 3. Draw glowing multi-stage trajectory curve + filled gradient area
                val linePath = Path()
                val fillPath = Path()
                cursorMin = 0f
                stages.forEachIndexed { idx, stage ->
                    val x0 = (cursorMin / totalMin) * w
                    val x1 = ((cursorMin + stage.durationMinutes) / totalMin) * w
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
                    drawLine(
                        color = segColor.copy(alpha = 0.25f),
                        start = Offset(x0, y0),
                        end = Offset(x1, y1),
                        strokeWidth = 9.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = segColor,
                        start = Offset(x0, y0),
                        end = Offset(x1, y1),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Node markers
                    drawCircle(color = ObsidianBase, radius = 4.5.dp.toPx(), center = Offset(x0, y0))
                    drawCircle(color = segColor, radius = 3.dp.toPx(), center = Offset(x0, y0))
                    if (idx == stages.lastIndex) {
                        drawCircle(color = ObsidianBase, radius = 4.5.dp.toPx(), center = Offset(x1, y1))
                        drawCircle(color = segColor, radius = 3.dp.toPx(), center = Offset(x1, y1))
                    }
                    cursorMin += stage.durationMinutes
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
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("0 ${s.curveMinutes}", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextMuted)
            Text("${totalMin / 2} ${s.curveMinutes}", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = TextMuted)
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
