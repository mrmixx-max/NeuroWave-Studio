package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MixerState
import com.example.model.OscilloscopeSnapshot
import com.example.ui.theme.AccentSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TraceLeftCyan
import com.example.ui.theme.VuAmber
import com.example.ui.theme.VuGreen
import com.example.ui.theme.VuPeakRed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import com.example.model.Lang
import com.example.model.Strings

/**
 * Dual-Track Studio Audio Mixing Console:
 * - Track A: Brainwave Frequency Generator (Volume + Live Stereo VU Meter + Mute)
 * - Track B: Ambient & Nature Soundscapes (Volume + Live Stereo VU Meter + Mute)
 * - Harmonic Equal-Power Crossfader (A <-> B) with tactile console handle & center detent
 */
@Composable
fun DualTrackMixingConsole(
    lang: Lang,
    mixer: MixerState,
    snapshot: OscilloscopeSnapshot,
    bandAccent: Color,
    onToneVolumeChange: (Float) -> Unit,
    onAmbientVolumeChange: (Float) -> Unit,
    onCrossfaderChange: (Float) -> Unit,
    onMasterVolumeChange: (Float) -> Unit,
    onStereoBalanceChange: (Float) -> Unit,
    onToggleToneMute: () -> Unit,
    onToggleAmbientMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = Strings.of(lang)
    // Calculate real Equal-Power Crossfader mix percentages for live readout
    val normCross = ((mixer.crossfader + 1f) * 0.5f).coerceIn(0f, 1f)
    val angle = normCross * (PI.toFloat() * 0.5f)
    val gainA = (cos(angle) * 1.4142f).coerceAtMost(1f)
    val gainB = (sin(angle) * 1.4142f).coerceAtMost(1f)
    val pctA = (gainA * 100f).roundToInt()
    val pctB = (gainB * 100f).roundToInt()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(ObsidianCardElevated.copy(alpha = 0.92f), ObsidianCard)
                )
            )
            .border(1.dp, ObsidianBorder, RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Console Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = s.mixerKicker,
                    style = MaterialTheme.typography.labelMedium,
                    color = bandAccent,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = s.mixerSubtitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianBase)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = s.mixerEqualPower,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = TextSecondary
                )
            }
        }

        // Spur A: Brainwave Generator Channel Strip
        TrackVolumeChannelStrip(
            lang = lang,
            trackBadge = "A",
            title = s.mixerTrackA,
            subtitle = "Binaural / Isochron / Monaural",
            icon = Icons.Filled.GraphicEq,
            accentColor = bandAccent,
            volume = mixer.toneVolume,
            muted = mixer.toneMuted,
            rmsL = if (mixer.toneMuted) 0f else snapshot.toneRmsL,
            rmsR = if (mixer.toneMuted) 0f else snapshot.toneRmsR,
            onVolumeChange = onToneVolumeChange,
            onToggleMute = onToggleToneMute,
            sliderTag = "mixer_tone_volume_slider",
            muteTag = "mixer_tone_mute_button"
        )

        // Spur B: Ambient & Nature Soundscape Channel Strip
        TrackVolumeChannelStrip(
            lang = lang,
            trackBadge = "B",
            title = s.mixerTrackB,
            subtitle = s.mixerTrackBSub,
            icon = Icons.Filled.Waves,
            accentColor = AccentSecondary,
            volume = mixer.ambientVolume,
            muted = mixer.ambientMuted,
            rmsL = if (mixer.ambientMuted) 0f else snapshot.ambientRmsL,
            rmsR = if (mixer.ambientMuted) 0f else snapshot.ambientRmsR,
            onVolumeChange = onAmbientVolumeChange,
            onToggleMute = onToggleAmbientMute,
            sliderTag = "mixer_ambient_volume_slider",
            muteTag = "mixer_ambient_mute_button"
        )

        // Studio Harmonic Crossfader Deck (A <-> B)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianBase.copy(alpha = 0.85f))
                .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.mixerCrossfader,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    letterSpacing = 0.8.sp
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (mixer.crossfader == 0f) bandAccent.copy(alpha = 0.18f)
                            else ObsidianCard
                        )
                        .border(
                            1.dp,
                            if (mixer.crossfader == 0f) bandAccent.copy(alpha = 0.7f) else ObsidianBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onCrossfaderChange(0f) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("crossfader_center_button")
                ) {
                    Text(
                        text = s.mixerMidPosition,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = if (mixer.crossfader == 0f) bandAccent else TextSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "A · Frequenz $pctA%",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = bandAccent
                )
                Text(
                    text = "Ambient $pctB% · B",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AccentSecondary
                )
            }

            StudioCrossfaderBar(
                lang = lang,
                value = mixer.crossfader,
                colorA = bandAccent,
                colorB = AccentSecondary,
                onValueChange = onCrossfaderChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("mixer_crossfader")
            )
        }

        // Master Volume & Stereo Balance Compact Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(s.mixerMaster, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Text(
                        "${(mixer.masterVolume * 100).roundToInt()}%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = TextPrimary
                    )
                }
                Slider(
                    value = mixer.masterVolume,
                    onValueChange = onMasterVolumeChange,
                    colors = SliderDefaults.colors(
                        thumbColor = TextPrimary,
                        activeTrackColor = TraceLeftCyan,
                        inactiveTrackColor = ObsidianBorder
                    ),
                    modifier = Modifier.testTag("mixer_master_slider")
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                val balLabel = when {
                    mixer.stereoBalance < -0.05f -> "L ${(-mixer.stereoBalance * 100).roundToInt()}%"
                    mixer.stereoBalance > 0.05f -> "R ${(mixer.stereoBalance * 100).roundToInt()}%"
                    else -> s.mixerMidPosition
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(s.mixerBalance, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Text(
                        balLabel,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = TextPrimary
                    )
                }
                Slider(
                    value = mixer.stereoBalance,
                    onValueChange = onStereoBalanceChange,
                    valueRange = -1f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = TextPrimary,
                        activeTrackColor = bandAccent.copy(alpha = 0.7f),
                        inactiveTrackColor = ObsidianBorder
                    ),
                    modifier = Modifier.testTag("mixer_balance_slider")
                )
            }
        }
    }
}

@Composable
private fun TrackVolumeChannelStrip(
    lang: Lang,
    trackBadge: String,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    volume: Float,
    muted: Boolean,
    rmsL: Float,
    rmsR: Float,
    onVolumeChange: (Float) -> Unit,
    onToggleMute: () -> Unit,
    sliderTag: String,
    muteTag: String
) {
    val s = Strings.of(lang)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianBase.copy(alpha = 0.65f))
            .border(
                width = 1.dp,
                color = if (muted) ObsidianBorder else accentColor.copy(alpha = 0.35f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = if (muted) 0.08f else 0.18f))
                        .border(1.dp, accentColor.copy(alpha = if (muted) 0.25f else 0.7f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = trackBadge,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (muted) TextMuted else accentColor
                    )
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (muted) TextMuted else accentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (muted) TextMuted else TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (muted) "STUMM" else "${(volume * 100).roundToInt()}%",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (muted) VuPeakRed else accentColor
                )

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (muted) VuPeakRed.copy(alpha = 0.2f) else ObsidianCard)
                        .border(
                            1.dp,
                            if (muted) VuPeakRed else ObsidianBorder,
                            CircleShape
                        )
                        .clickable { onToggleMute() }
                        .testTag(muteTag),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (muted) "$title ${s.mixerEnable}" else "$title ${s.mixerSilence}",
                        tint = if (muted) VuPeakRed else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Live Stereo LED VU Meter Bar (L & R)
        StereoVuMeterBar(
            rmsL = rmsL,
            rmsR = rmsR,
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
        )

        Slider(
            value = volume,
            onValueChange = onVolumeChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = if (muted) TextMuted else accentColor,
                activeTrackColor = if (muted) TextMuted.copy(alpha = 0.4f) else accentColor,
                inactiveTrackColor = ObsidianBorder
            ),
            modifier = Modifier.testTag(sliderTag)
        )
    }
}

@Composable
fun StereoVuMeterBar(
    rmsL: Float,
    rmsR: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val segments = 24
        val gap = 2.dp.toPx()
        val segW = (size.width - gap * (segments - 1)) / segments
        val barH = (size.height - 2.dp.toPx()) * 0.5f

        for (i in 0 until segments) {
            val threshold = (i + 1).toFloat() / segments
            val segColor = when {
                threshold > 0.85f -> VuPeakRed
                threshold > 0.65f -> VuAmber
                else -> VuGreen
            }
            val x = i * (segW + gap)

            // Left channel (top row)
            drawRoundRect(
                color = if (rmsL >= threshold) segColor else Color(0xFF152036),
                topLeft = Offset(x, 0f),
                size = Size(segW, barH),
                cornerRadius = CornerRadius(1.5.dp.toPx())
            )
            // Right channel (bottom row)
            drawRoundRect(
                color = if (rmsR >= threshold) segColor else Color(0xFF152036),
                topLeft = Offset(x, barH + 2.dp.toPx()),
                size = Size(segW, barH),
                cornerRadius = CornerRadius(1.5.dp.toPx())
            )
        }
    }
}

/**
 * Tactile Hardware-Style Equal-Power Crossfader Bar (-1.0f to +1.0f).
 */
@Composable
fun StudioCrossfaderBar(
    lang: Lang,
    value: Float,
    colorA: Color,
    colorB: Color,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = Strings.of(lang)
    var widthPx by remember { mutableFloatStateOf(1f) }

    Box(
        modifier = modifier
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val norm = ((offset.x / widthPx) * 2f - 1f).coerceIn(-1f, 1f)
                    onValueChange(norm)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val norm = ((change.position.x / widthPx) * 2f - 1f).coerceIn(-1f, 1f)
                    onValueChange(norm)
                }
            }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val padX = 20.dp.toPx()
            val trackW = (size.width - padX * 2f).coerceAtLeast(1f)
            val centerY = size.height * 0.5f
            val centerX = padX + trackW * 0.5f

            // Calibrated scale ticks above & below track
            val tickCount = 10
            for (i in 0..tickCount) {
                val tx = padX + trackW * (i.toFloat() / tickCount)
                val isCenter = i == tickCount / 2
                val tickH = if (isCenter) 9.dp.toPx() else 4.dp.toPx()
                val tickColor = when {
                    isCenter -> Color.White.copy(alpha = 0.7f)
                    i < tickCount / 2 -> colorA.copy(alpha = 0.45f)
                    else -> colorB.copy(alpha = 0.45f)
                }
                drawLine(
                    color = tickColor,
                    start = Offset(tx, centerY - 12.dp.toPx() - tickH),
                    end = Offset(tx, centerY - 12.dp.toPx()),
                    strokeWidth = if (isCenter) 2f else 1.2f
                )
            }

            // Track Groove
            val grooveH = 8.dp.toPx()
            drawRoundRect(
                color = Color(0xFF10192B),
                topLeft = Offset(padX, centerY - grooveH * 0.5f),
                size = Size(trackW, grooveH),
                cornerRadius = CornerRadius(4.dp.toPx())
            )

            // Energy glow from center toward handle
            val handleX = padX + ((value + 1f) * 0.5f) * trackW
            if (handleX < centerX) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(colorA, colorA.copy(alpha = 0.35f)),
                        startX = handleX,
                        endX = centerX
                    ),
                    topLeft = Offset(handleX, centerY - grooveH * 0.5f),
                    size = Size(centerX - handleX, grooveH),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
            } else if (handleX > centerX) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(colorB.copy(alpha = 0.35f), colorB),
                        startX = centerX,
                        endX = handleX
                    ),
                    topLeft = Offset(centerX, centerY - grooveH * 0.5f),
                    size = Size(handleX - centerX, grooveH),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
            }

            // Center Detent Dot
            drawCircle(
                color = Color.White.copy(alpha = 0.65f),
                radius = 2.5.dp.toPx(),
                center = Offset(centerX, centerY)
            )

            // Knurled Hardware Fader Cap
            val capW = 28.dp.toPx()
            val capH = 32.dp.toPx()
            val capLeft = handleX - capW * 0.5f
            val capTop = centerY - capH * 0.5f
            val activeAccent = if (value < 0f) colorA else if (value > 0f) colorB else Color.White

            // Outer glow behind handle
            drawRoundRect(
                color = activeAccent.copy(alpha = 0.25f),
                topLeft = Offset(capLeft - 3.dp.toPx(), capTop - 3.dp.toPx()),
                size = Size(capW + 6.dp.toPx(), capH + 6.dp.toPx()),
                cornerRadius = CornerRadius(9.dp.toPx())
            )
            // Metallic dark handle body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF2B3B5C), Color(0xFF151F34)),
                    startY = capTop,
                    endY = capTop + capH
                ),
                topLeft = Offset(capLeft, capTop),
                size = Size(capW, capH),
                cornerRadius = CornerRadius(7.dp.toPx())
            )
            // Center luminous indicator slit on fader cap
            drawLine(
                color = activeAccent,
                start = Offset(handleX, capTop + 6.dp.toPx()),
                end = Offset(handleX, capTop + capH - 6.dp.toPx()),
                strokeWidth = 2.5.dp.toPx()
            )
        }
    }
}
