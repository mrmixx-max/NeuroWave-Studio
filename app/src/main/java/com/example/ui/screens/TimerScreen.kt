package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import com.example.audio.RecordFormat
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.EnginePlaybackStatus
import com.example.model.BrainwaveBand
import com.example.ui.components.ProgramCurveCanvas
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.NeuroWaveUiState
import com.example.viewmodel.NeuroWaveViewModel
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun TimerScreen(
    uiState: NeuroWaveUiState,
    playbackStatus: EnginePlaybackStatus,
    viewModel: NeuroWaveViewModel,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val cfg = uiState.timerConfig
    val activeBeat = if (playbackStatus.isPlaying) playbackStatus.activeBeatHz else uiState.beatHz
    val band = BrainwaveBand.fromBeatHz(activeBeat)
    val totalSec = playbackStatus.totalDurationSeconds.coerceAtLeast(1L)
    val progress = if (playbackStatus.isInfinite) {
        if (playbackStatus.isPlaying) 1f else 0.25f
    } else {
        (playbackStatus.elapsedSeconds.toFloat() / totalSec.toFloat()).coerceIn(0f, 1f)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Column {
                Text(
                    text = "MEDITATIONS-TIMER",
                    style = MaterialTheme.typography.labelMedium,
                    color = band.color,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = uiState.activeProgram?.name ?: "Längere Sessions & Sanftes Ausblenden",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }
        }

        // Luminous Radial Countdown Ring + Active Stage Display
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(listOf(ObsidianCardElevated, ObsidianCard))
                    )
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(24.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.size(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 12.dp.toPx()
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        val topLeft = Offset(stroke * 0.5f, stroke * 0.5f)

                        // Background Track
                        drawArc(
                            color = Color(0xFF152138),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        // Outer Glow Arc
                        drawArc(
                            color = band.color.copy(alpha = 0.22f),
                            startAngle = -90f,
                            sweepAngle = 360f * (1f - progress).coerceAtLeast(0.02f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke + 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                        // Luminous Remaining Progress Arc
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(band.color, Color.White.copy(alpha = 0.9f), band.color)
                            ),
                            startAngle = -90f,
                            sweepAngle = 360f * (1f - progress).coerceAtLeast(0.02f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val mainTime = if (playbackStatus.isInfinite) {
                            "∞"
                        } else {
                            val m = playbackStatus.remainingSeconds / 60
                            val s = playbackStatus.remainingSeconds % 60
                            String.format(Locale.GERMANY, "%02d:%02d", m, s)
                        }
                        Text(
                            text = mainTime,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        if (playbackStatus.totalStages > 0) {
                            Text(
                                text = "Phase ${playbackStatus.activeStageIndex + 1}/${playbackStatus.totalStages}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = band.color,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${playbackStatus.activeStageLabel} · ${String.format(Locale.GERMANY, "%.1f Hz", activeBeat)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            Text(
                                text = String.format(Locale.GERMANY, "%.2f Hz · %s", activeBeat, band.displayName),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = band.color
                            )
                            if (playbackStatus.sessionCompleted) {
                                Text(
                                    text = "Session abgeschlossen",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = band.color
                                )
                            }
                        }
                    }
                }

                // Play / Pause & Reset Transport Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(ObsidianBase)
                            .border(1.dp, ObsidianBorder, CircleShape)
                            .clickable { viewModel.resetTimerOnly() }
                            .testTag("timer_reset_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Replay,
                            contentDescription = "Timer zurücksetzen",
                            tint = TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(28.dp))
                            .background(band.color)
                            .clickable { viewModel.togglePlayback() }
                            .padding(horizontal = 26.dp, vertical = 14.dp)
                            .testTag("timer_play_pause_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (playbackStatus.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = ObsidianBase,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = if (playbackStatus.isPlaying) "Pausieren" else "Session starten",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianBase
                        )
                    }
                }
            }
        }

        // Active Multi-Stage Program Timeline Preview OR Manual Duration Picker
        if (uiState.activeProgram != null) {
            item {
                val prog = uiState.activeProgram
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ObsidianCard)
                        .border(1.dp, band.color.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "AKTIVER PROGRAMM-ABLAUF (${prog.totalDurationMinutes} MIN)",
                        style = MaterialTheme.typography.labelMedium,
                        color = band.color
                    )
                    ProgramCurveCanvas(
                        stages = prog.stages,
                        selectedStageIndex = playbackStatus.activeStageIndex,
                        playbackProgress = progress,
                        height = 110.dp
                    )
                    prog.stages.forEachIndexed { idx, st ->
                        val active = idx == playbackStatus.activeStageIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) st.primaryBand.color.copy(alpha = 0.16f) else ObsidianBase)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Phase ${idx + 1}: ${st.label}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                color = if (active) TextPrimary else TextSecondary
                            )
                            Text(
                                text = "${st.durationMinutes} Min · ${st.formattedRange()}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = if (active) st.primaryBand.color else TextMuted
                            )
                        }
                    }
                }
            }
        } else {
            // Manual Session Duration Presets + Custom Slider (up to 180 min)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ObsidianCard)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("SESSION-DAUER", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Text(
                            text = if (cfg.isInfinite) "Endlos ∞" else "${cfg.durationMinutes} Minuten",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = band.color
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 15, 20, 30, 45, 60, 90, 120).forEach { mins ->
                            val selected = !cfg.isInfinite && cfg.durationMinutes == mins
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) band.color.copy(alpha = 0.22f) else ObsidianBase)
                                    .border(1.dp, if (selected) band.color else ObsidianBorder, RoundedCornerShape(10.dp))
                                    .clickable { viewModel.setTimerDuration(mins, false) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("timer_preset_${mins}m")
                            ) {
                                Text(
                                    text = "$mins Min",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    color = if (selected) band.color else TextSecondary
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (cfg.isInfinite) band.color.copy(alpha = 0.22f) else ObsidianBase)
                                .border(1.dp, if (cfg.isInfinite) band.color else ObsidianBorder, RoundedCornerShape(10.dp))
                                .clickable { viewModel.setTimerDuration(cfg.durationMinutes, true) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("timer_preset_infinite")
                        ) {
                            Text(
                                text = "∞ Endlos",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = if (cfg.isInfinite) band.color else TextSecondary
                            )
                        }
                    }

                    if (!cfg.isInfinite) {
                        Slider(
                            value = cfg.durationMinutes.toFloat(),
                            onValueChange = { viewModel.setTimerDuration(it.roundToInt(), false) },
                            valueRange = 1f..180f,
                            colors = SliderDefaults.colors(
                                thumbColor = band.color,
                                activeTrackColor = band.color,
                                inactiveTrackColor = ObsidianBorder
                            ),
                            modifier = Modifier.testTag("timer_duration_slider")
                        )
                    }
                }
            }

            // Manual Single-Session Frequency Ramp Option
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ObsidianCard)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Frequenz-Reise (Session-Rampe)",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "Gleitet sanft von Start-Hz zur Ziel-Hz über die gesamte Timer-Dauer",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        Switch(
                            checked = cfg.rampEnabled,
                            onCheckedChange = viewModel::toggleFrequencyRamp,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBase,
                                checkedTrackColor = band.color
                            )
                        )
                    }

                    AnimatedVisibility(visible = cfg.rampEnabled) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            val targetBand = BrainwaveBand.fromBeatHz(cfg.rampTargetBeatHz)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = String.format(Locale.GERMANY, "Start: %.1f Hz", uiState.beatHz),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                                Text(
                                    text = String.format(Locale.GERMANY, "Ziel: %.1f Hz (%s)", cfg.rampTargetBeatHz, targetBand.displayName),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = targetBand.color
                                )
                            }
                            Slider(
                                value = cfg.rampTargetBeatHz.coerceIn(0.5f, 45f),
                                onValueChange = viewModel::setRampTargetBeatHz,
                                valueRange = 0.5f..45f,
                                colors = SliderDefaults.colors(
                                    thumbColor = targetBand.color,
                                    activeTrackColor = targetBand.color,
                                    inactiveTrackColor = ObsidianBorder
                                )
                            )
                        }
                    }
                }
            }
        }

        // Fade-In, Fade-Out, End Gong & Keep Screen On Settings
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(ObsidianCard)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "ÜBERGÄNGE & MEDITATIONS-KOMFORT",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )

                // Fade-In Chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Sanftes Einblenden (Fade-In)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 5, 10, 20, 30).forEach { sec ->
                            val sel = cfg.fadeInSeconds == sec
                            FadeChip("${sec}s", sel, band.color) { viewModel.setFadeInSeconds(sec) }
                        }
                    }
                }

                // Fade-Out Chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Sanftes Ausblenden (Fade-Out)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 20, 30, 60).forEach { sec ->
                            val sel = cfg.fadeOutSeconds == sec
                            FadeChip("${sec}s", sel, band.color) { viewModel.setFadeOutSeconds(sec) }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Abschluss-Klangschale", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("Sanfter Gong am Ende der Session (für Schlaf deaktivieren)", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                    Switch(
                        checked = cfg.endBellEnabled,
                        onCheckedChange = viewModel::toggleEndBell,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBase,
                            checkedTrackColor = band.color
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Bildschirm aktiv halten", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("Oszilloskop bleibt sichtbar (Audio läuft auch bei gesperrtem Display weiter)", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                    Switch(
                        checked = cfg.keepScreenOn,
                        onCheckedChange = viewModel::toggleKeepScreenOn,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBase,
                            checkedTrackColor = band.color
                        )
                    )
                }
            }
        }

        // ---------------- Aufnahme / Export der Ausgabe ----------------
        item {
            val recording by viewModel.recording.collectAsState()
            val lastExport by viewModel.lastExport.collectAsState()
            val exportError by viewModel.exportError.collectAsState()
            var format by remember { mutableStateOf(RecordFormat.WAV) }

            // Halbsekundentakt fuer die Laufzeitanzeige
            var tick by remember { mutableIntStateOf(0) }
            LaunchedEffect(recording != null) {
                while (recording != null) {
                    kotlinx.coroutines.delay(500)
                    tick++
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(ObsidianCard)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "AUFNAHME / EXPORT",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Text(
                    text = "Die Aufnahme erfasst exakt das, was du hörst - inklusive Ambient und Lautstärke. WAV ist verlustfrei (16 Bit), M4A spart Platz (AAC 192 kbit/s).",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RecordFormat.values().forEach { f ->
                        FadeChip(f.label(), format == f, band.color) { format = f }
                    }
                }

                Button(
                    onClick = {
                        if (recording == null) viewModel.startExport(format)
                        else viewModel.stopExport()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (recording == null) band.color else Color(0xFFE5484D),
                        contentColor = ObsidianBase
                    )
                ) {
                    Text(
                        text = if (recording == null) "Aufnahme starten" else "Aufnahme stoppen",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                recording?.let { rec ->
                    // tick erzwingt die Neuberechnung der Laufzeit
                    val secs = rec.elapsedSeconds() + tick * 0L
                    Text(
                        text = String.format(
                            java.util.Locale.GERMANY,
                            "\u25CF Aufnahme läuft   %02d:%02d",
                            secs / 60,
                            secs % 60
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE5484D),
                        fontFamily = JetBrainsMonoFontFamily
                    )
                }

                lastExport?.let { path ->
                    Text(
                        text = "Gespeichert in: $path",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF3DD68C)
                    )
                }

                exportError?.let { err ->
                    Text(
                        text = "Fehler: $err",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE5484D)
                    )
                }
            }
        }

        // ---------------- Sicherheitshinweis ----------------
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(ObsidianCard)
                    .border(1.dp, Color(0xFFFFC14D).copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "\u26A0  SICHERHEITSHINWEIS",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFFFC14D),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "Nicht anwenden bei Epilepsie oder anderen Anfallsleiden, " +
                        "bei implantiertem Herzschrittmacher oder Defibrillator, " +
                        "in der Schwangerschaft sowie bei akuten psychiatrischen Erkrankungen.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = "Delta-, Theta- und Epsilon-Programme niemals im Straßenverkehr " +
                        "oder beim Bedienen von Maschinen hören.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = "Leise hören – 60 % Lautstärke genügen. " +
                        "Bei Unwohlsein, Schwindel oder Kopfschmerzen sofort abbrechen.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun FadeChip(label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else ObsidianBase)
            .border(1.dp, if (selected) accent else ObsidianBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = if (selected) accent else TextSecondary
        )
    }
}
