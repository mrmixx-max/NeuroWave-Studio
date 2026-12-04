package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BrainwaveBand
import com.example.model.EntrainmentMode
import com.example.model.OscilloscopeConfig
import com.example.model.OscilloscopeMode
import com.example.model.OscilloscopeSnapshot
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TraceEnvelopeGold
import com.example.ui.theme.TraceLeftCyan
import com.example.ui.theme.TraceRightViolet
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import com.example.model.Lang
import com.example.model.Strings

/**
 * High-precision real-time Canvas Oscilloscope component visualizing:
 * 1. Dual-Sine Frequency Superposition (Wave L, Wave R, Resulting Interference Wave & Beat Envelope)
 * 2. Live Stereo Audio PCM Waveform (Dual L/R zero-crossing triggered)
 * 3. Live Parametric Lissajous X-Y Phase Figure
 * 4. Real-Time Spectrum Analyzer & Polar Audio Aura
 */
@Composable
fun OscilloscopeDeck(
    lang: Lang,
    snapshot: OscilloscopeSnapshot,
    config: OscilloscopeConfig,
    band: BrainwaveBand,
    entrainmentMode: EntrainmentMode,
    carrierHz: Float,
    beatHz: Float,
    isochronicSoftness: Float,
    isochronicDuty: Float,
    isPlaying: Boolean,
    onSelectMode: (OscilloscopeMode) -> Unit,
    onCycleZoom: () -> Unit,
    onToggleTrace: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = Strings.of(lang)
    // 60fps smooth animation clock for real-time wave superposition & phase flow
    var animTimeSec by remember { mutableDoubleStateOf(0.0) }
    LaunchedEffect(config.frozen, isPlaying) {
        var lastNanos = 0L
        while (!config.frozen) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000.0
                    val speedMultiplier = if (isPlaying) 1.0 else 0.35
                    animTimeSec += dt.coerceAtMost(0.05) * speedMultiplier
                }
                lastNanos = frameNanos
            }
        }
    }

    val leftFreq = (carrierHz - beatHz * 0.5f).coerceAtLeast(20f)
    val rightFreq = (carrierHz + beatHz * 0.5f).coerceAtLeast(20f)
    val scopeDescription = stringResource(R.string.oscilloscope_cd)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A101E), Color(0xFF050811))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        band.color.copy(alpha = 0.48f),
                        ObsidianBorder,
                        TraceLeftCyan.copy(alpha = 0.28f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(12.dp)
    ) {
        // Top Mode Selector Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OscilloscopeMode.entries.forEach { mode ->
                val selected = config.mode == mode
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (selected) band.color.copy(alpha = 0.22f)
                            else ObsidianCard.copy(alpha = 0.6f)
                        )
                        .border(
                            width = 1.dp,
                            color = if (selected) band.color.copy(alpha = 0.7f) else ObsidianBorder,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectMode(mode) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("scope_mode_${mode.name.lowercase()}")
                ) {
                    Text(
                        text = mode.shortLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) band.color else TextSecondary,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Main Phosphor CRT Oscilloscope Display Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF03060D))
                .border(1.dp, Color(0xFF1A2842), RoundedCornerShape(16.dp))
                .semantics { contentDescription = scopeDescription }
                .testTag("oscilloscope_canvas")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawOscilloscopeGrid(band.color)

                when (config.mode) {
                    OscilloscopeMode.SUPERPOSITION -> {
                        drawSuperpositionMode(
                            animTime = animTimeSec,
                            carrierHz = carrierHz,
                            beatHz = beatHz,
                            mode = entrainmentMode,
                            isoSoftness = isochronicSoftness,
                            isoDuty = isochronicDuty,
                            bandColor = band.color,
                            config = config,
                            amplitudeBoost = if (isPlaying) 0.92f else 0.58f
                        )
                    }

                    OscilloscopeMode.DUAL_STEREO -> {
                        drawDualStereoAudioMode(
                            snapshot = snapshot,
                            animTime = animTimeSec,
                            carrierHz = carrierHz,
                            beatHz = beatHz,
                            bandColor = band.color,
                            config = config
                        )
                    }

                    OscilloscopeMode.LISSAJOUS -> {
                        drawLissajousMode(
                            snapshot = snapshot,
                            animTime = animTimeSec,
                            carrierHz = carrierHz,
                            beatHz = beatHz,
                            bandColor = band.color,
                            zoom = config.timebaseZoom
                        )
                    }

                    OscilloscopeMode.SPECTRUM_AURA -> {
                                            drawSpectrumAndAuraMode(
                                                snapshot = snapshot,
                                                animTime = animTimeSec,
                                                beatHz = beatHz,
                                                bandColor = band.color
                                            )
                                        }

                                        OscilloscopeMode.ENVELOPE -> {
                                            drawEnvelopeMode(
                                                snapshot = snapshot,
                                                bandColor = band.color
                                            )
                                        }
                                    }
            }

            // Live Telemetry HUD Overlay (Top Left & Top Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Pulsing live beat LED
                    val pulseAlpha = if (isPlaying) (0.35f + 0.65f * snapshot.beatEnvelope) else 0.35f
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(band.color.copy(alpha = pulseAlpha))
                    )
                    Text(
                        text = if (isPlaying) s.scopeLive else s.scopeReady,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = if (isPlaying) band.color else TextMuted
                    )
                }

                Text(
                    text = String.format(
                        Locale.GERMANY,
                        "L %.1f Hz  |  R %.1f Hz",
                        leftFreq,
                        rightFreq
                    ),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = TextSecondary
                )
            }

            // Bottom HUD Overlay: Delta Beat & Mode Label
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = String.format(
                        Locale.GERMANY,
                        "Δ %.2f Hz · %s",
                        beatHz,
                        band.displayName.uppercase()
                    ),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = band.color
                )
                Text(
                    text = "${entrainmentMode.shortName} · ${config.timebaseZoom}×",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Trace & Timebase Control Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (config.mode == OscilloscopeMode.SUPERPOSITION || config.mode == OscilloscopeMode.DUAL_STEREO) {
                    TraceToggleChip(
                        label = "L",
                        active = config.showLeftWave,
                        accent = TraceLeftCyan,
                        onClick = { onToggleTrace("L") },
                        tag = "scope_toggle_l"
                    )
                    TraceToggleChip(
                        label = "R",
                        active = config.showRightWave,
                        accent = TraceRightViolet,
                        onClick = { onToggleTrace("R") },
                        tag = "scope_toggle_r"
                    )
                }
                if (config.mode == OscilloscopeMode.SUPERPOSITION) {
                    TraceToggleChip(
                        label = s.scopeSum,
                        active = config.showSumWave,
                        accent = band.color,
                        onClick = { onToggleTrace("SUM") },
                        tag = "scope_toggle_sum"
                    )
                    TraceToggleChip(
                        label = s.scopeEnvelope,
                        active = config.showEnvelope,
                        accent = TraceEnvelopeGold,
                        onClick = { onToggleTrace("ENV") },
                        tag = "scope_toggle_env"
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Timebase Zoom
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ObsidianCard)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(8.dp))
                        .clickable { onCycleZoom() }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("scope_zoom_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ZoomIn,
                        contentDescription = s.scopeTimebaseZoom,
                        tint = TextSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${config.timebaseZoom}×",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = TextPrimary
                    )
                }

                // Freeze / Live button
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (config.frozen) band.color.copy(alpha = 0.22f) else ObsidianCard)
                        .border(
                            1.dp,
                            if (config.frozen) band.color else ObsidianBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onToggleTrace("FREEZE") }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("scope_freeze_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = if (config.frozen) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = if (config.frozen) s.scopeResume else s.scopeFreeze,
                        tint = if (config.frozen) band.color else TextSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (config.frozen) s.scopeHold else s.scopeLiveShort,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = if (config.frozen) band.color else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun TraceToggleChip(
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) accent.copy(alpha = 0.16f) else ObsidianSurface)
            .border(
                width = 1.dp,
                color = if (active) accent.copy(alpha = 0.65f) else ObsidianBorder,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (active) accent else TextMuted.copy(alpha = 0.4f))
        )
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = if (active) TextPrimary else TextMuted
        )
    }
}

private fun DrawScope.drawOscilloscopeGrid(bandColor: Color) {
    val w = size.width
    val h = size.height
    val midY = h * 0.5f

    // Subtle phosphor ambient backlight vignette
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                bandColor.copy(alpha = 0.08f),
                Color.Transparent
            ),
            center = Offset(w * 0.5f, h * 0.5f),
            radius = w * 0.65f
        )
    )

    val gridColor = Color(0xFF152238)
    val axisColor = Color(0xFF233758)

    // Vertical divisions (10 cols)
    val cols = 10
    for (i in 1 until cols) {
        val x = w * i / cols
        drawLine(
            color = if (i == cols / 2) axisColor else gridColor,
            start = Offset(x, 0f),
            end = Offset(x, h),
            strokeWidth = if (i == cols / 2) 1.2f else 0.7f
        )
    }
    // Horizontal divisions (6 rows)
    val rows = 6
    for (j in 1 until rows) {
        val y = h * j / rows
        drawLine(
            color = if (j == rows / 2) axisColor else gridColor,
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = if (j == rows / 2) 1.3f else 0.7f
        )
    }

    // Center axis precision calibration ticks
    val tickCount = 40
    for (t in 1 until tickCount) {
        val x = w * t / tickCount
        drawLine(
            color = axisColor.copy(alpha = 0.75f),
            start = Offset(x, midY - 3.dp.toPx()),
            end = Offset(x, midY + 3.dp.toPx()),
            strokeWidth = 1f
        )
    }
}

/**
 * Flagship real-time dual-sine superposition renderer:
 * Shows Wave L (f_L), Wave R (f_R), Resulting Interference Curve (y_L + y_R)/2 with 3-pass phosphor bloom,
 * and the glowing constructive/destructive Beat Envelope.
 */
private fun DrawScope.drawSuperpositionMode(
    animTime: Double,
    carrierHz: Float,
    beatHz: Float,
    mode: EntrainmentMode,
    isoSoftness: Float,
    isoDuty: Float,
    bandColor: Color,
    config: OscilloscopeConfig,
    amplitudeBoost: Float
) {
    val w = size.width
    val h = size.height
    val midY = h * 0.5f
    val maxAmp = h * 0.34f * amplitudeBoost

    val steps = 320
    val pathLeft = Path()
    val pathRight = Path()
    val pathSum = Path()
    val pathEnvTop = Path()
    val pathEnvBot = Path()

    // Scale visual carrier & beat cycles cleanly onto screen so beating nodes & interference fringes are unmistakable!
    // Visual carrier cycles scale gently with carrierHz, beat cycles scale directly with beatHz & zoom
    val zoom = config.timebaseZoom.toDouble()
    val beatCyclesOnScreen = (1.1 + (beatHz.toDouble() / 12.0).coerceIn(0.15, 3.5)) * zoom
    val carrierCyclesOnScreen = (10.0 + (carrierHz.toDouble() / 65.0).coerceIn(2.0, 14.0)) * zoom
    val twoPi = 2.0 * PI

    // Real-time phase advance synced smoothly to beat frequency
    val beatPhaseOffset = animTime * twoPi * (beatHz.toDouble().coerceIn(0.3, 12.0) * 0.35)
    val carrierPhaseOffset = animTime * twoPi * 2.4

    for (i in 0..steps) {
        val u = i.toDouble() / steps
        val x = (u * w).toFloat()

        val carrierAngle = u * twoPi * carrierCyclesOnScreen - carrierPhaseOffset
        val beatAngle = u * twoPi * beatCyclesOnScreen - beatPhaseOffset

        val yL: Double
        val yR: Double
        val ySum: Double
        val env: Double

        when (mode) {
            EntrainmentMode.ISOCHRONIC -> {
                val normPhase = ((beatAngle / twoPi) % 1.0 + 1.0) % 1.0
                val duty = isoDuty.toDouble().coerceIn(0.2, 0.8)
                val ramp = (0.04 + isoSoftness * 0.40).coerceAtMost(min(duty, 1.0 - duty) * 0.9)
                env = when {
                    normPhase < ramp -> 0.5 - 0.5 * cos(PI * normPhase / ramp)
                    normPhase < duty - ramp -> 1.0
                    normPhase < duty -> 0.5 - 0.5 * cos(PI * (duty - normPhase) / ramp)
                    else -> 0.0
                }
                val baseCarrier = sin(carrierAngle)
                yL = baseCarrier * 0.45
                yR = (env * 2.0 - 1.0) * 0.55
                ySum = baseCarrier * env
            }

            EntrainmentMode.BILATERAL -> {
                val pan = 0.5 + 0.48 * sin(beatAngle)
                val wave = sin(carrierAngle)
                yL = wave * (1.0 - pan)
                yR = wave * pan
                ySum = (yL + yR) * 0.65 + 0.35 * sin(beatAngle)
                env = abs(sin(beatAngle))
            }

            else -> {
                // True Mathematical Superposition of Two Sine Waves:
                // y_L(t) = sin((omega_c - delta/2) * t)
                // y_R(t) = sin((omega_c + delta/2) * t)
                // y_sum(t) = 0.5 * (y_L + y_R) = sin(omega_c * t) * cos(delta/2 * t)
                val angleL = carrierAngle - beatAngle * 0.5
                val angleR = carrierAngle + beatAngle * 0.5
                yL = sin(angleL)
                yR = sin(angleR)
                val isoMod = if (mode == EntrainmentMode.HYBRID) {
                    0.45 + 0.55 * (0.5 + 0.5 * cos(beatAngle))
                } else 1.0
                ySum = 0.5 * (yL + yR) * isoMod
                env = abs(cos(beatAngle * 0.5)) * isoMod
            }
        }

        val pyL = midY - (yL * maxAmp * 0.68).toFloat()
        val pyR = midY - (yR * maxAmp * 0.68).toFloat()
        val pySum = midY - (ySum * maxAmp).toFloat()
        val pyEnvT = midY - (env * maxAmp).toFloat()
        val pyEnvB = midY + (env * maxAmp).toFloat()

        if (i == 0) {
            pathLeft.moveTo(x, pyL)
            pathRight.moveTo(x, pyR)
            pathSum.moveTo(x, pySum)
            pathEnvTop.moveTo(x, pyEnvT)
            pathEnvBot.moveTo(x, pyEnvB)
        } else {
            pathLeft.lineTo(x, pyL)
            pathRight.lineTo(x, pyR)
            pathSum.lineTo(x, pySum)
            pathEnvTop.lineTo(x, pyEnvT)
            pathEnvBot.lineTo(x, pyEnvB)
        }
    }

    // 1. Beat Envelope (Constructive/Destructive Schwebungs-Hüllkurve)
    if (config.showEnvelope) {
        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        drawPath(
            path = pathEnvTop,
            color = TraceEnvelopeGold.copy(alpha = 0.52f),
            style = Stroke(width = 1.6.dp.toPx(), pathEffect = dashEffect, cap = StrokeCap.Round)
        )
        drawPath(
            path = pathEnvBot,
            color = TraceEnvelopeGold.copy(alpha = 0.52f),
            style = Stroke(width = 1.6.dp.toPx(), pathEffect = dashEffect, cap = StrokeCap.Round)
        )
    }

    // 2. Left Sine Wave (f_L)
    if (config.showLeftWave) {
        drawPath(
            path = pathLeft,
            color = TraceLeftCyan.copy(alpha = 0.20f),
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = pathLeft,
            color = TraceLeftCyan.copy(alpha = 0.62f),
            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }

    // 3. Right Sine Wave (f_R)
    if (config.showRightWave) {
        drawPath(
            path = pathRight,
            color = TraceRightViolet.copy(alpha = 0.20f),
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = pathRight,
            color = TraceRightViolet.copy(alpha = 0.62f),
            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }

    // 4. Resulting Superposition Interference Curve — 3-Pass Phosphor CRT Bloom!
    if (config.showSumWave) {
        // Outer wide phosphor bloom
        drawPath(
            path = pathSum,
            color = bandColor.copy(alpha = 0.18f),
            style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Mid luminous glow
        drawPath(
            path = pathSum,
            color = bandColor.copy(alpha = 0.72f),
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Bright white-hot CRT electron beam core
        drawPath(
            path = pathSum,
            color = Color.White.copy(alpha = 0.92f),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Renders live Stereo PCM audio buffer from BrainwaveDspEngine (zero-crossing stabilized).
 */
private fun DrawScope.drawDualStereoAudioMode(
    snapshot: OscilloscopeSnapshot,
    animTime: Double,
    carrierHz: Float,
    beatHz: Float,
    bandColor: Color,
    config: OscilloscopeConfig
) {
    val w = size.width
    val h = size.height
    val midY = h * 0.5f
    val amp = h * 0.36f
    val count = (snapshot.leftSamples.size / config.timebaseZoom).toInt().coerceIn(48, snapshot.leftSamples.size)

    val pathL = Path()
    val pathR = Path()

    for (i in 0 until count) {
        val x = (i.toFloat() / (count - 1)) * w
        val sampleL: Float
        val sampleR: Float
        if (snapshot.isPlaying) {
            sampleL = snapshot.leftSamples[i]
            sampleR = snapshot.rightSamples[i]
        } else {
            val u = i.toDouble() / count
            sampleL = (sin(u * 2.0 * PI * 4.0 - animTime * 4.0) * 0.45).toFloat()
            sampleR = (sin(u * 2.0 * PI * (4.0 + beatHz * 0.04) - animTime * 4.0) * 0.45).toFloat()
        }
        val yL = midY - sampleL * amp
        val yR = midY - sampleR * amp
        if (i == 0) {
            pathL.moveTo(x, yL)
            pathR.moveTo(x, yR)
        } else {
            pathL.lineTo(x, yL)
            pathR.lineTo(x, yR)
        }
    }

    if (config.showLeftWave) {
        drawPath(pathL, TraceLeftCyan.copy(alpha = 0.22f), style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
        drawPath(pathL, TraceLeftCyan, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
    }
    if (config.showRightWave) {
        drawPath(pathR, bandColor.copy(alpha = 0.22f), style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
        drawPath(pathR, bandColor, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
    }
}

/**
 * Real-Time Lissajous X-Y Stereo Phase Oscilloscope!
 * Visually reveals phase rotation caused by the binaural frequency difference Δf.
 */
private fun DrawScope.drawLissajousMode(
    snapshot: OscilloscopeSnapshot,
    animTime: Double,
    carrierHz: Float,
    beatHz: Float,
    bandColor: Color,
    zoom: Float
) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val radius = min(size.width, size.height) * 0.37f

    // Subtle concentric phase target rings
    drawCircle(
        color = Color(0xFF1A2B48),
        radius = radius,
        center = Offset(cx, cy),
        style = Stroke(1.dp.toPx())
    )
    drawCircle(
        color = Color(0xFF132036),
        radius = radius * 0.5f,
        center = Offset(cx, cy),
        style = Stroke(1.dp.toPx())
    )

    val path = Path()
    val points = 240
    val phaseDrift = animTime * 2.0 * PI * (beatHz.toDouble().coerceIn(0.25, 10.0) * 0.45)
    val ratio = 1.0 + (beatHz.toDouble() / carrierHz.toDouble().coerceAtLeast(40.0)) * zoom

    var headOffset = Offset(cx, cy)
    for (i in 0..points) {
        val px: Float
        val py: Float
        if (snapshot.isPlaying && i < snapshot.leftSamples.size) {
            // Blend real audio buffer with phase-continuous stereo Lissajous curve for silky readability
            val t = i.toDouble() / points * 2.0 * PI * 2.0
            val mathX = sin(t)
            val mathY = sin(t * ratio + phaseDrift)
            val audioBlend = 0.45f
            val xVal = snapshot.leftSamples[i] * audioBlend + mathX.toFloat() * (1f - audioBlend) * 0.85f
            val yVal = snapshot.rightSamples[i] * audioBlend + mathY.toFloat() * (1f - audioBlend) * 0.85f
            px = cx + xVal * radius
            py = cy - yVal * radius
        } else {
            val t = i.toDouble() / points * 2.0 * PI * 2.0
            px = cx + (sin(t) * radius * 0.82).toFloat()
            py = cy - (sin(t * ratio + phaseDrift) * radius * 0.82).toFloat()
        }
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        if (i == points) headOffset = Offset(px, py)
    }

    drawPath(path, bandColor.copy(alpha = 0.22f), style = Stroke(9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, bandColor.copy(alpha = 0.85f), style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, Color.White.copy(alpha = 0.78f), style = Stroke(1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Glowing CRT beam head
    drawCircle(bandColor.copy(alpha = 0.45f), radius = 8.dp.toPx(), center = headOffset)
    drawCircle(Color.White, radius = 2.8.dp.toPx(), center = headOffset)
}

/**
 * Real-Time Harmonic Spectrum Bars + Central Breathing Polar Waveform Aura.
 */
private fun DrawScope.drawEnvelopeMode(
    snapshot: OscilloscopeSnapshot,
    bandColor: Color
) {
    val env = snapshot.envelope
    val n = env.size
    if (n < 2) return

    val idx = snapshot.envelopeIdx
    val baseY = size.height - 8.dp.toPx()
    val maxH = size.height * 0.86f

    var px = 0f
    var py = baseY - env[idx % n].coerceIn(0f, 1f) * maxH
    for (i in 1 until n) {
        val v = env[(idx + i) % n].coerceIn(0f, 1f)
        val x = size.width * (i.toFloat() / (n - 1).toFloat())
        val y = baseY - v * maxH
        drawLine(
            color = bandColor,
            start = Offset(px, py),
            end = Offset(x, y),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        px = x
        py = y
    }

    drawLine(
        color = Color.White.copy(alpha = 0.15f),
        start = Offset(0f, baseY),
        end = Offset(size.width, baseY),
        strokeWidth = 1.dp.toPx()
    )
}

private fun DrawScope.drawSpectrumAndAuraMode(
    snapshot: OscilloscopeSnapshot,
    animTime: Double,
    beatHz: Float,
    bandColor: Color
) {
    val w = size.width
    val h = size.height
    val bins = snapshot.spectrumBins
    val barCount = bins.size
    val gap = 4.dp.toPx()
    val totalPadding = 24.dp.toPx()
    val barWidth = ((w - totalPadding - gap * (barCount - 1)) / barCount).coerceAtLeast(3f)
    val baseY = h - 22.dp.toPx()
    val maxBarH = h * 0.56f

    for (i in 0 until barCount) {
        val raw = if (snapshot.isPlaying) {
            bins[i]
        } else {
            (0.18f + 0.22f * abs(sin(animTime * 2.0 + i * 0.35)).toFloat())
        }
        val barH = (raw * maxBarH).coerceAtLeast(4.dp.toPx())
        val left = totalPadding * 0.5f + i * (barWidth + gap)
        val top = baseY - barH

        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White, bandColor, TraceLeftCyan.copy(alpha = 0.35f)),
                startY = top,
                endY = baseY
            ),
            topLeft = Offset(left, top),
            size = Size(barWidth, barH),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )
    }

    // Central Polar Meditative Aura Ring synced to Beat Frequency
    val cx = w * 0.5f
    val cy = h * 0.40f
    val baseR = min(w, h) * 0.19f
    val pulse = if (snapshot.isPlaying) snapshot.beatEnvelope else (0.5f + 0.5f * sin(animTime * beatHz.coerceAtMost(6f)).toFloat())
    val auraPath = Path()
    val ringPts = 96
    for (i in 0..ringPts) {
        val angle = (i.toDouble() / ringPts) * 2.0 * PI
        val sampleIdx = (i * 2) % snapshot.leftSamples.size
        val audioMod = if (snapshot.isPlaying) snapshot.leftSamples[sampleIdx] * 14.dp.toPx() else 0f
        val r = baseR * (0.85f + 0.22f * pulse) + audioMod + (sin(angle * 6.0 + animTime * 3.0) * 3.dp.toPx()).toFloat()
        val px = cx + (cos(angle) * r).toFloat()
        val py = cy + (sin(angle) * r).toFloat()
        if (i == 0) auraPath.moveTo(px, py) else auraPath.lineTo(px, py)
    }
    auraPath.close()
    drawPath(auraPath, bandColor.copy(alpha = 0.22f), style = Stroke(7.dp.toPx()))
    drawPath(auraPath, bandColor, style = Stroke(1.8.dp.toPx()))
}
