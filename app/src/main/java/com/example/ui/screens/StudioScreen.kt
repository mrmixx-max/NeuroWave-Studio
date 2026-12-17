package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.EnginePlaybackStatus
import com.example.model.BrainwaveBand
import com.example.model.CarrierWaveform
import com.example.model.EntrainmentMode
import com.example.model.LunarSightCatalog
import com.example.model.OscilloscopeSnapshot
import com.example.ui.components.OscilloscopeDeck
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
import kotlin.math.roundToInt
import com.example.model.Lang
import com.example.model.Strings

@Composable
fun StudioScreen(
    uiState: NeuroWaveUiState,
    playbackStatus: EnginePlaybackStatus,
    oscilloscope: OscilloscopeSnapshot,
    viewModel: NeuroWaveViewModel,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val s = Strings.of(uiState.language)
    val showPlaybackTelemetry = playbackStatus.isPlaying || (uiState.activeProgram != null && playbackStatus.elapsedSeconds > 0L)
    val activeBeatHz = if (showPlaybackTelemetry) playbackStatus.activeBeatHz else uiState.beatHz
    val activeCarrierHz = if (showPlaybackTelemetry) playbackStatus.activeCarrierHz else uiState.carrierHz
    val activeBand = BrainwaveBand.fromBeatHz(activeBeatHz)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Header Bar with Brand & Active Headphone / Speaker Advice
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NEUROWAVE STUDIO",
                        style = MaterialTheme.typography.labelMedium,
                        color = activeBand.color,
                        letterSpacing = 1.4.sp
                    )
                    Text(
                        text = uiState.activeProgram?.name(uiState.language) ?: uiState.activePresetName,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianCard)
                        .border(1.dp, activeBand.color.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (uiState.mode.requiresHeadphones) Icons.Filled.Headphones else Icons.Filled.Speaker,
                        contentDescription = if (uiState.mode.requiresHeadphones) {
                            stringResource(R.string.headphones_recommended)
                        } else {
                            stringResource(R.string.no_headphones_required)
                        },
                        tint = activeBand.color,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (uiState.mode.requiresHeadphones) s.studioHeadphones else s.studioNoHeadphones,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = TextPrimary
                    )
                }
            }
        }

        // 2. PROMINENT TOP ENTRAINMENT MODE SWITCHER (Binaural / Isochron / Monaural / Bilateral / Kombiniert)
        item {
            ProminentModeSwitcherCard(
                lang = uiState.language,
                selectedMode = uiState.mode,
                programDefaultMode = uiState.activeProgram?.mode,
                lockUserMode = uiState.lockUserMode,
                accentColor = activeBand.color,
                isochronicSoftness = uiState.isochronicSoftness,
                isochronicDutyCycle = uiState.isochronicDutyCycle,
                onSelectMode = viewModel::setEntrainmentMode,
                onToggleLockMode = viewModel::toggleLockUserMode,
                onResetModeDefault = viewModel::resetModeToProgramDefault,
                onSoftnessChange = viewModel::setIsochronicSoftness,
                onDutyChange = viewModel::setIsochronicDutyCycle
            )
        }

        // 3. Flagship Real-Time Oscilloscope Deck
        item {
            OscilloscopeDeck(
                lang = uiState.language,
                snapshot = oscilloscope,
                config = uiState.oscilloscopeConfig,
                band = activeBand,
                entrainmentMode = uiState.mode,
                carrierHz = activeCarrierHz,
                beatHz = activeBeatHz,
                isochronicSoftness = uiState.isochronicSoftness,
                isochronicDuty = uiState.isochronicDutyCycle,
                isPlaying = playbackStatus.isPlaying,
                onSelectMode = viewModel::setOscilloscopeMode,
                onCycleZoom = viewModel::cycleOscilloscopeZoom,
                onToggleTrace = viewModel::toggleScopeTrace
            )
        }

        // 4. Primary Transport Hero Card (Play/Pause + Live Hz Readout + Timer)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(ObsidianCardElevated, ObsidianCard)
                        )
                    )
                    .border(
                        1.dp,
                        if (playbackStatus.isPlaying) activeBand.color.copy(alpha = 0.65f) else ObsidianBorder,
                        RoundedCornerShape(22.dp)
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(activeBand.color, activeBand.color.copy(alpha = 0.68f))
                                )
                            )
                            .clickable { viewModel.togglePlayback() }
                            .testTag("studio_play_pause_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (playbackStatus.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (playbackStatus.isPlaying) {
                                stringResource(R.string.pause_action)
                            } else {
                                stringResource(R.string.play_action)
                            },
                            tint = ObsidianBase,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Column {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = String.format(s.locale, "%.2f", activeBeatHz),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Hz",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 14.sp,
                                color = activeBand.color,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        Text(
                            text = "${activeBand.displayName} · ${uiState.mode.short(uiState.language)} · ${if (s.isEnglish) "carrier" else "Träger"} ${String.format(s.locale, "%.0f Hz", activeCarrierHz)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val timerStr = if (playbackStatus.isInfinite) {
                        "∞"
                    } else {
                        val m = playbackStatus.remainingSeconds / 60
                        val sek = playbackStatus.remainingSeconds % 60
                        String.format(s.locale, "%02d:%02d", m, sek)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = timerStr,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (playbackStatus.isPlaying) activeBand.color else TextPrimary
                        )
                        Text(
                            text = if (playbackStatus.isInfinite) s.studioEndless else s.studioTimerLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }

                    if (playbackStatus.isPlaying || playbackStatus.elapsedSeconds > 0L) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(ObsidianBase)
                                .border(1.dp, ObsidianBorder, CircleShape)
                                .clickable { viewModel.stopAndResetSession() }
                                .testTag("studio_stop_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stop,
                                contentDescription = stringResource(R.string.stop_action),
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5. Active Multi-Stage Program Progress Banner (when a BrainwavePreset is active)
        if (uiState.activeProgram != null) {
            item {
                val prog = uiState.activeProgram
                val totalSec = playbackStatus.totalDurationSeconds.coerceAtLeast(1L)
                val progress = (playbackStatus.elapsedSeconds.toFloat() / totalSec.toFloat()).coerceIn(0f, 1f)
                val stageIdx = playbackStatus.activeStageIndex.coerceIn(0, (prog.stages.size - 1).coerceAtLeast(0))
                val currentStage = prog.stages.getOrNull(stageIdx)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(ObsidianCardElevated)
                        .border(1.dp, activeBand.color.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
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
                                text = "${s.studioActiveProgram} ${stageIdx + 1}/${prog.stages.size}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = activeBand.color,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "${currentStage?.label ?: prog.name} – ${String.format(s.locale, "%.2f Hz", activeBeatHz)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(ObsidianBase)
                                .border(1.dp, ObsidianBorder, CircleShape)
                                .clickable { viewModel.clearActiveProgram() }
                                .testTag("clear_active_program_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = s.studioExitProgramMode,
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    ProgramCurveCanvas(
                        lang = uiState.language,
                        stages = prog.stages,
                        selectedStageIndex = stageIdx,
                        playbackProgress = if (playbackStatus.isPlaying || playbackStatus.elapsedSeconds > 0) progress else null,
                        height = 88.dp,
                        showLegend = false
                    )
                }
            }
        }

        // 6. Brainwave Band Selector (Epsilon -> Gamma)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.studioBandSection,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BrainwaveBand.entries.forEach { band ->
                        val selected = activeBand == band
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) band.color.copy(alpha = 0.20f) else ObsidianCard
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) band.color else ObsidianBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { viewModel.selectBand(band) }
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                .testTag("band_chip_${band.name.lowercase()}")
                        ) {
                            Text(
                                text = band.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) band.color else TextPrimary
                            )
                            Text(
                                text = band.range(uiState.language),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = if (selected) TextPrimary else TextMuted
                            )
                        }
                    }
                }
                Text(
                    text = activeBand.effect(uiState.language),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // 7. Precision Beat Frequency Control Card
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
                    Text(
                        text = s.studioBeatSection,
                        style = MaterialTheme.typography.labelMedium,
                        color = activeBand.color
                    )
                    Text(
                        text = String.format(s.locale, "%.2f Hz", uiState.beatHz),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Slider(
                    value = uiState.beatHz.coerceIn(0.1f, 100f),
                    onValueChange = { viewModel.setBeatHz(it) },
                    valueRange = 0.1f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = activeBand.color,
                        activeTrackColor = activeBand.color,
                        inactiveTrackColor = ObsidianBorder
                    ),
                    modifier = Modifier.testTag("beat_hz_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val sep = if (s.isEnglish) "." else ","
                    listOf(-1.0f to "-1", -0.1f to "-0${sep}1", -0.01f to "-0${sep}01", 0.01f to "+0${sep}01", 0.1f to "+0${sep}1", 1.0f to "+1")
                        .forEach { (delta, label) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ObsidianBase)
                                    .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
                                    .clickable { viewModel.nudgeBeatHz(delta) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = TextPrimary
                                )
                            }
                        }
                }
            }
        }

        // 8. Carrier Frequency & Solfeggio Harmonic Quick-Selector Card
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
                    Text(
                        text = s.studioCarrierSection,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = String.format(s.locale, "%.1f Hz", uiState.carrierHz),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Slider(
                    value = uiState.carrierHz.coerceIn(40f, 963f),
                    onValueChange = { viewModel.setCarrierHz(it) },
                    valueRange = 40f..963f,
                    colors = SliderDefaults.colors(
                        thumbColor = TextPrimary,
                        activeTrackColor = activeBand.color.copy(alpha = 0.78f),
                        inactiveTrackColor = ObsidianBorder
                    ),
                    modifier = Modifier.testTag("carrier_hz_slider")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LunarSightCatalog.solfeggioCarriers.forEach { (hz, label) ->
                        val isMatch = kotlin.math.abs(uiState.carrierHz - hz) < 0.6f
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isMatch) activeBand.color.copy(alpha = 0.2f) else ObsidianBase)
                                .border(
                                    1.dp,
                                    if (isMatch) activeBand.color else ObsidianBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { viewModel.setCarrierHz(hz) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = if (isMatch) activeBand.color else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // 9. Carrier Waveform Selector Card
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
                    Text(
                        text = s.studioWaveSection,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = uiState.waveform.description(uiState.language),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CarrierWaveform.entries.forEach { wf ->
                        val selected = uiState.waveform == wf
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) activeBand.color.copy(alpha = 0.18f) else ObsidianBase)
                                .border(
                                    1.dp,
                                    if (selected) activeBand.color else ObsidianBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.setCarrierWaveform(wf) }
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                .testTag("waveform_chip_${wf.name.lowercase()}")
                        ) {
                            Text(
                                text = wf.name(uiState.language),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) activeBand.color else TextSecondary,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * High-visibility top-level switcher for Binaural, Isochronic, Monaural, Bilateral & Combined modes,
 * with distinct hardware icons, luminous active highlight, and inline Isochronic pulse shaping.
 */
@Composable
private fun ProminentModeSwitcherCard(
    lang: Lang,
    selectedMode: EntrainmentMode,
    programDefaultMode: EntrainmentMode?,
    lockUserMode: Boolean,
    accentColor: Color,
    isochronicSoftness: Float,
    isochronicDutyCycle: Float,
    onSelectMode: (EntrainmentMode) -> Unit,
    onToggleLockMode: () -> Unit,
    onResetModeDefault: () -> Unit,
    onSoftnessChange: (Float) -> Unit,
    onDutyChange: (Float) -> Unit
) {
    val s = Strings.of(lang)
    val isLiveOverride = programDefaultMode != null && programDefaultMode != selectedMode
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(ObsidianCardElevated, ObsidianCard)
                )
            )
            .border(1.2.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = s.studioModeSection,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    letterSpacing = 1.1.sp
                )
                Text(
                    text = selectedMode.name(lang),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Lock/Keep Mode Toggle Chip (keeps Binaural/Isochronic/etc. across preset switches)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (lockUserMode) accentColor.copy(alpha = 0.22f) else ObsidianBase)
                    .border(
                        1.dp,
                        if (lockUserMode) accentColor else ObsidianBorder,
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { onToggleLockMode() }
                    .padding(horizontal = 9.dp, vertical = 6.dp)
                    .testTag("mode_lock_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (lockUserMode) Icons.Filled.Lock else Icons.Filled.LockOpen,
                    contentDescription = s.modeKeepLabel,
                    tint = if (lockUserMode) accentColor else TextSecondary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = s.modeKeepLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (lockUserMode) accentColor else TextSecondary,
                    fontWeight = if (lockUserMode) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }

        // 5-Way Tactile Mode Switcher Grid (always visible & live-switchable anytime!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ObsidianBase)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            EntrainmentMode.entries.forEach { mode ->
                val isSelected = mode == selectedMode
                val icon = modeIcon(mode)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) {
                                Brush.verticalGradient(
                                    listOf(accentColor, accentColor.copy(alpha = 0.78f))
                                )
                            } else {
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Transparent)
                                )
                            }
                        )
                        .clickable { onSelectMode(mode) }
                        .padding(vertical = 8.dp, horizontal = 2.dp)
                        .testTag("mode_switcher_${mode.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = mode.name(lang),
                        tint = if (isSelected) ObsidianBase else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = when (mode) {
                            EntrainmentMode.HYBRID -> s.studioCombo
                            else -> mode.short(lang)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) ObsidianBase else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Text(
            text = selectedMode.description(lang),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        if (isLiveOverride && programDefaultMode != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianBase.copy(alpha = 0.7f))
                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${s.modeLiveOverride} · ${s.modeResetDefault}: ${programDefaultMode.short(lang)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.16f))
                        .clickable { onResetModeDefault() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("mode_reset_preset_default"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = s.modeResetDefault,
                        tint = accentColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = programDefaultMode.short(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Expandable Isochronic Pulse-Shaping controls right inside switcher when Isochron / Kombiniert is selected
        AnimatedVisibility(
            visible = selectedMode == EntrainmentMode.ISOCHRONIC || selectedMode == EntrainmentMode.HYBRID
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianBase.copy(alpha = 0.78f))
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(s.studioIsoSoftness, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(
                        "${(isochronicSoftness * 100).roundToInt()}%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = accentColor
                    )
                }
                Slider(
                    value = isochronicSoftness,
                    onValueChange = onSoftnessChange,
                    colors = SliderDefaults.colors(
                        thumbColor = accentColor,
                        activeTrackColor = accentColor,
                        inactiveTrackColor = ObsidianBorder
                    ),
                    modifier = Modifier.height(28.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(s.studioDutyCycle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(
                        "${(isochronicDutyCycle * 100).roundToInt()}%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = accentColor
                    )
                }
                Slider(
                    value = isochronicDutyCycle,
                    onValueChange = onDutyChange,
                    valueRange = 0.2f..0.8f,
                    colors = SliderDefaults.colors(
                        thumbColor = accentColor,
                        activeTrackColor = accentColor,
                        inactiveTrackColor = ObsidianBorder
                    ),
                    modifier = Modifier.height(28.dp)
                )
            }
        }
    }
}

private fun modeIcon(mode: EntrainmentMode): ImageVector = when (mode) {
    EntrainmentMode.BINAURAL -> Icons.Filled.Headphones
    EntrainmentMode.ISOCHRONIC -> Icons.Filled.Bolt
    EntrainmentMode.MONAURAL -> Icons.Filled.Waves
    EntrainmentMode.BILATERAL -> Icons.AutoMirrored.Filled.CompareArrows
    EntrainmentMode.HYBRID -> Icons.Filled.AutoAwesome
}
