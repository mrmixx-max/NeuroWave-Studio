package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OscilloscopeMode
import com.example.model.Strings
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.AccentSecondary
import com.example.ui.theme.BandAlphaColor
import com.example.ui.theme.BandGammaColor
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

private val ImperialGold = Color(0xFFF5C97B)

private data class GuideStepMeta(
    val accent: Color,
    val icon: ImageVector,
    val spotlightLiveArea: Boolean
)

private val guideStepSpecs = listOf(
    GuideStepMeta(accent = AccentPrimary, icon = Icons.Filled.GraphicEq, spotlightLiveArea = false),
    GuideStepMeta(accent = BandAlphaColor, icon = Icons.Filled.GraphicEq, spotlightLiveArea = true),
    GuideStepMeta(accent = AccentSecondary, icon = Icons.Filled.Tune, spotlightLiveArea = true),
    GuideStepMeta(accent = BandGammaColor, icon = Icons.Filled.SwapHoriz, spotlightLiveArea = true),
    GuideStepMeta(accent = ImperialGold, icon = Icons.Filled.AutoAwesome, spotlightLiveArea = false)
)

/**
 * Interaktiver Onboarding-Guide als halbtransparentes Overlay über der echten App-Oberfläche.
 *
 * Bei den Oszilloskop- und Mixer-Schritten bleibt der obere Live-Bereich durch ein
 * leuchtendes Spotlight-Fenster sichtbar, während Nutzer innerhalb der Guide-Karte
 * Oszilloskop-Modi, Hold, Spur-Stummschaltung und den Equal-Power-Crossfader direkt live testen.
 */
@Composable
fun OnboardingGuideOverlay(
    uiState: NeuroWaveUiState,
    viewModel: NeuroWaveViewModel,
    modifier: Modifier = Modifier
) {
    val visible = uiState.showOnboardingGuide
    val step = uiState.onboardingStep.coerceIn(0, NeuroWaveViewModel.ONBOARDING_STEP_COUNT - 1)
    val s = Strings.of(uiState.language)
    val spec = guideStepSpecs[step]

    BackHandler(enabled = visible) {
        if (step > 0) {
            viewModel.previousOnboardingStep()
        } else {
            viewModel.dismissOnboardingGuide(markCompleted = true)
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(240)),
        exit = fadeOut(tween(200)),
        modifier = modifier.fillMaxSize()
    ) {
        val pulseTransition = rememberInfiniteTransition(label = "guide_spotlight_pulse")
        val glowAlpha by pulseTransition.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.92f,
            animationSpec = infiniteRepeatable(
                animation = tween(1300, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "guide_glow_alpha"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { /* block unintended pass-through taps */ }
                )
                .testTag("onboarding_overlay")
        ) {
            // Layered spotlight backdrop: leaves the upper live Oscilloscope / Mixer visible!
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (spec.spotlightLiveArea) {
                    val topWindowBottom = size.height * 0.42f
                    // Soft top tint so live Oscilloscope or Mixer remains readable
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBase.copy(alpha = 0.34f),
                                ObsidianBase.copy(alpha = 0.14f),
                                ObsidianBase.copy(alpha = 0.84f),
                                ObsidianBase.copy(alpha = 0.94f)
                            ),
                            startY = 0f,
                            endY = size.height
                        )
                    )
                    // Animated glowing focus frame around live top area
                    val padH = 14.dp.toPx()
                    val padTop = 76.dp.toPx()
                    val frameHeight = (topWindowBottom - padTop).coerceAtLeast(120.dp.toPx())
                    drawRoundRect(
                        color = spec.accent.copy(alpha = glowAlpha),
                        topLeft = Offset(padH, padTop),
                        size = Size(size.width - padH * 2f, frameHeight),
                        cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), 0f)
                        )
                    )
                } else {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBase.copy(alpha = 0.82f),
                                ObsidianBase.copy(alpha = 0.92f)
                            )
                        )
                    )
                }
            }

            // Positioned Guide Card (centered for welcome/finish, bottom-docked for live spotlight steps)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                contentAlignment = if (spec.spotlightLiveArea) Alignment.BottomCenter else Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 540.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(ObsidianCardElevated.copy(alpha = 0.97f))
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    spec.accent.copy(alpha = 0.85f),
                                    ObsidianBorder,
                                    spec.accent.copy(alpha = 0.45f)
                                )
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header row: Badge, Step Counter, Close/Skip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(spec.accent.copy(alpha = 0.18f))
                                    .border(1.dp, spec.accent.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = spec.icon,
                                    contentDescription = null,
                                    tint = spec.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = s.guideBadge,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = spec.accent,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = s.guideStepCounter(step + 1, NeuroWaveViewModel.ONBOARDING_STEP_COUNT),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.dismissOnboardingGuide(markCompleted = true) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("onboarding_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = s.guideSkip,
                                tint = TextSecondary
                            )
                        }
                    }

                    // Animated step content
                    AnimatedContent(
                        targetState = step,
                        transitionSpec = {
                            if (targetState >= initialState) {
                                (fadeIn(tween(220)) + slideInHorizontally { it / 6 }) togetherWith
                                    (fadeOut(tween(160)) + slideOutHorizontally { -it / 6 })
                            } else {
                                (fadeIn(tween(220)) + slideInHorizontally { -it / 6 }) togetherWith
                                    (fadeOut(tween(160)) + slideOutHorizontally { it / 6 })
                            }
                        },
                        label = "onboarding_step_content"
                    ) { activeStep ->
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            when (activeStep) {
                                0 -> {
                                    Text(
                                        text = s.guideWelcomeTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = s.guideWelcomeBody,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                    GuideCalloutPill(
                                        text = s.guideWelcomeHighlight,
                                        accent = AccentPrimary
                                    )
                                }

                                1 -> {
                                    Text(
                                        text = s.guideScopeTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = s.guideScopeBody,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                    // Live Interactive Oscilloscope Sandbox
                                    InteractiveScopeTryPanel(
                                        uiState = uiState,
                                        viewModel = viewModel,
                                        s = s,
                                        accent = BandAlphaColor
                                    )
                                }

                                2 -> {
                                    Text(
                                        text = s.guideMixerTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = s.guideMixerBody,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                    // Live Interactive Track A / Track B Mute Sandbox
                                    InteractiveMixerTracksPanel(
                                        uiState = uiState,
                                        viewModel = viewModel,
                                        s = s,
                                        accent = AccentSecondary
                                    )
                                }

                                3 -> {
                                    Text(
                                        text = s.guideCrossfaderTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = s.guideCrossfaderBody,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                    // Live Interactive Equal-Power Crossfader Sandbox
                                    InteractiveCrossfaderPanel(
                                        uiState = uiState,
                                        viewModel = viewModel,
                                        s = s,
                                        accent = BandGammaColor
                                    )
                                }

                                else -> {
                                    Text(
                                        text = s.guideReadyTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = s.guideReadyBody,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                    GuideCalloutPill(
                                        text = s.guideReadyHighlight,
                                        accent = ImperialGold
                                    )
                                }
                            }
                        }
                    }

                    // Clickable Step Progress Indicators
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(NeuroWaveViewModel.ONBOARDING_STEP_COUNT) { idx ->
                            val isSelected = idx == step
                            val dotAccent = guideStepSpecs[idx].accent
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(
                                        width = if (isSelected) 28.dp else 10.dp,
                                        height = 10.dp
                                    )
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) dotAccent else ObsidianBorder
                                    )
                                    .clickable { viewModel.setOnboardingStep(idx) }
                                    .testTag("onboarding_step_dot_$idx")
                            )
                        }
                    }

                    // Bottom Action Controls (Skip / Back / Next / Finish) — min 48dp height
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (step == 0) {
                            TextButton(
                                onClick = { viewModel.dismissOnboardingGuide(markCompleted = true) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("onboarding_skip_button")
                            ) {
                                Text(s.guideSkip, color = TextMuted)
                            }
                        } else {
                            OutlinedButton(
                                onClick = viewModel::previousOnboardingStep,
                                border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianBorder),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("onboarding_prev_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    tint = TextPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.guideBack, color = TextPrimary)
                            }
                        }

                        val isLast = step == NeuroWaveViewModel.ONBOARDING_STEP_COUNT - 1
                        Button(
                            onClick = {
                                if (isLast) {
                                    viewModel.dismissOnboardingGuide(markCompleted = true)
                                } else {
                                    viewModel.nextOnboardingStep()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = spec.accent,
                                contentColor = ObsidianBase
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag(if (isLast) "onboarding_finish_button" else "onboarding_next_button")
                        ) {
                            Text(
                                text = if (isLast) s.guideFinish else s.guideNext,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (isLast) Icons.Filled.Check else Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideCalloutPill(text: String, accent: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.12f))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary
        )
    }
}

@Composable
private fun InteractiveScopeTryPanel(
    uiState: NeuroWaveUiState,
    viewModel: NeuroWaveViewModel,
    s: Strings,
    accent: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianCard)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "${s.guideTryInteractive} · ${s.guideScopeHint}",
            style = MaterialTheme.typography.labelSmall,
            color = accent
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OscilloscopeMode.entries.forEach { mode ->
                val selected = uiState.oscilloscopeConfig.mode == mode
                Box(
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) accent.copy(alpha = 0.22f) else ObsidianBase)
                        .border(
                            1.dp,
                            if (selected) accent else ObsidianBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { viewModel.setOscilloscopeMode(mode) }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("onboarding_scope_mode_${mode.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) accent else TextSecondary,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val zoomText = "${uiState.oscilloscopeConfig.timebaseZoom}×"
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianBase)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
                    .clickable { viewModel.cycleOscilloscopeZoom() }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("onboarding_scope_zoom"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${s.scopeTimebaseZoom}: $zoomText",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            val frozen = uiState.oscilloscopeConfig.frozen
            Row(
                modifier = Modifier
                    .heightIn(min = 42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (frozen) accent.copy(alpha = 0.22f) else ObsidianBase)
                    .border(1.dp, if (frozen) accent else ObsidianBorder, RoundedCornerShape(10.dp))
                    .clickable { viewModel.toggleScopeTrace("FREEZE") }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("onboarding_scope_freeze"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (frozen) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                    contentDescription = if (frozen) s.scopeResume else s.scopeFreeze,
                    tint = if (frozen) accent else TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (frozen) s.scopeHold else s.scopeLiveShort,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = if (frozen) accent else TextPrimary
                )
            }
        }
    }
}

@Composable
private fun InteractiveMixerTracksPanel(
    uiState: NeuroWaveUiState,
    viewModel: NeuroWaveViewModel,
    s: Strings,
    accent: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianCard)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "${s.guideTryInteractive} · ${s.guideMixerHint}",
            style = MaterialTheme.typography.labelSmall,
            color = accent
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TrackToggleChip(
                label = "A · ${(uiState.mixer.toneVolume * 100).roundToInt()}%",
                muted = uiState.mixer.toneMuted,
                muteText = s.mixerMute,
                accent = AccentPrimary,
                onClick = viewModel::toggleToneMute,
                modifier = Modifier
                    .weight(1f)
                    .testTag("onboarding_mute_track_a")
            )
            TrackToggleChip(
                label = "B · ${(uiState.mixer.ambientVolume * 100).roundToInt()}%",
                muted = uiState.mixer.ambientMuted,
                muteText = s.mixerMute,
                accent = accent,
                onClick = viewModel::toggleAmbientMute,
                modifier = Modifier
                    .weight(1f)
                    .testTag("onboarding_mute_track_b")
            )
        }
    }
}

@Composable
private fun TrackToggleChip(
    label: String,
    muted: Boolean,
    muteText: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (muted) ObsidianBase else accent.copy(alpha = 0.18f))
            .border(1.dp, if (muted) ObsidianBorder else accent, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = null,
            tint = if (muted) TextMuted else accent,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (muted) "$label ($muteText)" else label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = if (muted) TextMuted else TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun InteractiveCrossfaderPanel(
    uiState: NeuroWaveUiState,
    viewModel: NeuroWaveViewModel,
    s: Strings,
    accent: Color
) {
    val cf = uiState.mixer.crossfader
    val balanceLabel = when {
        cf < -0.08f -> "${s.editorMoreTone} (${(-cf * 100).roundToInt()}%)"
        cf > 0.08f -> "${s.editorMoreAmbient} (${(cf * 100).roundToInt()}%)"
        else -> s.mixerMidPosition
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianCard)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = s.guideTryInteractive,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
            Text(
                text = balanceLabel,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        }
        Slider(
            value = cf,
            onValueChange = viewModel::setCrossfader,
            valueRange = -1f..1f,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = ObsidianBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_crossfader_slider")
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "A · ${s.editorMoreTone}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(text = "50/50", style = MaterialTheme.typography.labelSmall, color = accent)
            Text(text = "B · ${s.editorMoreAmbient}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
    }
}
