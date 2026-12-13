package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.DarkSpaceDroneV5
import com.example.audio.DivineSphereV6
import com.example.model.EntrainmentMode
import com.example.model.LunarSightCatalog
import com.example.model.OscilloscopeSnapshot
import com.example.ui.components.DualTrackMixingConsole
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.AccentSecondary
import com.example.ui.theme.BandDeltaColor
import com.example.ui.theme.BandThetaColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.NeuroWaveUiState
import com.example.viewmodel.NeuroWaveViewModel
import kotlin.math.roundToInt
import com.example.model.Strings

@Composable
fun MixerAmbientScreen(
    uiState: NeuroWaveUiState,
    oscilloscope: OscilloscopeSnapshot,
    viewModel: NeuroWaveViewModel,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val s = Strings.of(uiState.language)
    val bandColor = uiState.activeBand.color
    val layers = uiState.ambientLayers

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
        // 1. Atmospheric Ambient Sanctuary Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_ambient_sanctuary_1796373465878),
                    contentDescription = stringResource(R.string.ambient_artwork_cd),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    ObsidianBase.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = s.ambientKicker,
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentPrimary,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = s.ambientSubtitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
            }
        }

        // 1b. Quick Live Entrainment Mode Switcher (switchable anytime directly from Mixer)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(ObsidianCard)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.mixerQuickModeLabel,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = bandColor,
                        letterSpacing = 0.9.sp
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (uiState.lockUserMode) bandColor.copy(alpha = 0.2f) else ObsidianBase)
                            .border(
                                1.dp,
                                if (uiState.lockUserMode) bandColor else ObsidianBorder,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { viewModel.toggleLockUserMode() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("mixer_mode_lock_toggle"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.lockUserMode) Icons.Filled.Lock else Icons.Filled.LockOpen,
                            contentDescription = s.modeKeepLabel,
                            tint = if (uiState.lockUserMode) bandColor else TextSecondary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = s.modeKeepLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (uiState.lockUserMode) bandColor else TextSecondary
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EntrainmentMode.entries.forEach { mode ->
                        val selected = uiState.mode == mode
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) bandColor.copy(alpha = 0.22f) else ObsidianBase)
                                .border(
                                    1.dp,
                                    if (selected) bandColor else ObsidianBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { viewModel.setEntrainmentMode(mode) }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("mixer_mode_pill_${mode.name.lowercase()}")
                        ) {
                            Text(
                                text = when (mode) {
                                    EntrainmentMode.HYBRID -> s.studioCombo
                                    else -> mode.short(uiState.language)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) bandColor else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // 2. Dual-Track Master Audio Mixing Console (Track A, Track B, Equal-Power Crossfader)
        item {
            DualTrackMixingConsole(
                lang = uiState.language,
                mixer = uiState.mixer,
                snapshot = oscilloscope,
                bandAccent = bandColor,
                onToneVolumeChange = viewModel::setToneVolume,
                onAmbientVolumeChange = viewModel::setAmbientVolume,
                onCrossfaderChange = viewModel::setCrossfader,
                onMasterVolumeChange = viewModel::setMasterVolume,
                onStereoBalanceChange = viewModel::setStereoBalance,
                onToggleToneMute = viewModel::toggleToneMute,
                onToggleAmbientMute = viewModel::toggleAmbientMute
            )
        }

        // 3. Curated Instant Soundscape Scenes
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.ambientScenes,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LunarSightCatalog.ambientScenes.forEach { scene ->
                        val active = uiState.activeSceneId == scene.id
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (active) AccentSecondary.copy(alpha = 0.22f) else ObsidianCard
                                )
                                .border(
                                    width = if (active) 1.5.dp else 1.dp,
                                    color = if (active) AccentSecondary else ObsidianBorder,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { viewModel.applyAmbientScene(scene) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("ambient_scene_${scene.id}")
                        ) {
                            Text(
                                text = scene.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (active) Color.White else TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = scene.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (active) Color(0xFFD6CCFF) else TextMuted
                            )
                        }
                    }
                }
            }
        }

        // 3b. Vol. 6 — Göttliche Klangsphären (Imperial Gold #F5C97B)
        item {
            val imperialGold = Color(0xFFF5C97B)
            val activeDivine = DivineSphereV6.fromOneBased(layers.divineSphereIndex)
            var selectedPillar by remember(layers.divineSphereIndex) {
                mutableIntStateOf(activeDivine?.pillar ?: 0)
            }
            val visibleSpheres = remember(selectedPillar) {
                if (selectedPillar == 0) DivineSphereV6.ALL
                else DivineSphereV6.ALL.filter { it.pillar == selectedPillar }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(ObsidianCard)
                    .border(
                        width = if (activeDivine != null) 1.5.dp else 1.dp,
                        color = if (activeDivine != null) imperialGold.copy(alpha = 0.72f) else imperialGold.copy(alpha = 0.32f),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = imperialGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = s.divineSpheresKicker,
                            style = MaterialTheme.typography.labelMedium,
                            color = imperialGold,
                            letterSpacing = 1.sp
                        )
                    }
                    if (activeDivine != null) {
                        Text(
                            text = "${activeDivine.hz} Hz",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = imperialGold
                        )
                    }
                }
                Text(
                    text = activeDivine?.character(uiState.language) ?: s.divineSpheresSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (activeDivine != null) TextPrimary else TextSecondary
                )
                // Pillar quick filter (Alle + ★ Säule VII + Säule I..VI)
                val auroraCyan = Color(0xFF7CE8FF)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val pillars = listOf(
                        0 to s.filterAll,
                        7 to "\u2605 VII",
                        1 to "I",
                        2 to "II",
                        3 to "III",
                        4 to "IV",
                        5 to "V",
                        6 to "VI"
                    )
                    pillars.forEach { (pillarIdx, roman) ->
                        val active = selectedPillar == pillarIdx
                        val chipAccent = if (pillarIdx == 7) auroraCyan else imperialGold
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (active) chipAccent.copy(alpha = 0.22f)
                                    else if (pillarIdx == 7) auroraCyan.copy(alpha = 0.08f)
                                    else ObsidianBase.copy(alpha = 0.6f)
                                )
                                .border(
                                    1.dp,
                                    if (active) chipAccent
                                    else if (pillarIdx == 7) auroraCyan.copy(alpha = 0.42f)
                                    else ObsidianBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedPillar = pillarIdx }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("divine_pillar_filter_$pillarIdx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (pillarIdx == 0) roman else "${s.divinePillarPrefix} $roman",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) chipAccent else if (pillarIdx == 7) auroraCyan.copy(alpha = 0.9f) else TextSecondary,
                                fontWeight = if (active || pillarIdx == 7) FontWeight.SemiBold else FontWeight.Medium
                            )
                        }
                    }
                }
                // Horizontal Sphere Picker (Off + 52 Divine & Fantastical Spheres)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isOff = layers.divineSphereIndex == 0
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isOff) ObsidianBase else ObsidianBase.copy(alpha = 0.45f))
                            .border(
                                width = if (isOff) 1.5.dp else 1.dp,
                                color = if (isOff) TextSecondary else ObsidianBorder,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { viewModel.setDivineSphere(0) }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("divine_sphere_picker_0")
                    ) {
                        Text(
                            text = s.divineSphereOff,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isOff) TextPrimary else TextMuted,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "0 / ${DivineSphereV6.COUNT}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                    visibleSpheres.forEach { sphere ->
                        val oneBased = sphere.ordinal + 1
                        val active = layers.divineSphereIndex == oneBased
                        val cardAccent = if (sphere.pillar == 7) auroraCyan else imperialGold
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (active) cardAccent.copy(alpha = 0.22f)
                                    else if (sphere.pillar == 7) auroraCyan.copy(alpha = 0.06f)
                                    else ObsidianBase.copy(alpha = 0.55f)
                                )
                                .border(
                                    width = if (active) 1.5.dp else 1.dp,
                                    color = if (active) cardAccent
                                    else if (sphere.pillar == 7) auroraCyan.copy(alpha = 0.32f)
                                    else ObsidianBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { viewModel.setDivineSphere(oneBased) }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("divine_sphere_picker_$oneBased")
                        ) {
                            Text(
                                text = "$oneBased. ${sphere.label(uiState.language)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (active) Color.White else TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${sphere.hz} Hz \u00B7 ${s.divinePillarPrefix} ${sphere.pillar}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = if (active) cardAccent else TextMuted
                            )
                        }
                    }
                }
            }
        }

        // 3c. Vol. 5 — Dark Space Drones (23 Klangsphären)
        item {
            val droneAccent = Color(0xFF9FD4FF)
            val activeDrone = DarkSpaceDroneV5.fromOneBased(layers.droneSphereIndex)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(ObsidianCard)
                    .border(
                        width = if (activeDrone != null) 1.5.dp else 1.dp,
                        color = if (activeDrone != null) droneAccent.copy(alpha = 0.72f) else droneAccent.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = droneAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "VOL. 5 \u2014 DARK SPACE DRONES",
                            style = MaterialTheme.typography.labelMedium,
                            color = droneAccent,
                            letterSpacing = 1.sp
                        )
                    }
                    if (activeDrone != null) {
                        Text(
                            text = "${activeDrone.hz} Hz",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = droneAccent
                        )
                    }
                }
                Text(
                    text = activeDrone?.label(s.isEnglish)
                        ?: if (s.isEnglish) "Twenty-three dark drones from 125 to 852 Hz."
                        else "Dreiundzwanzig dunkle Sphären von 125 bis 852 Hz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (activeDrone != null) TextPrimary else TextSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isOff = layers.droneSphereIndex == 0
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isOff) ObsidianBase else ObsidianBase.copy(alpha = 0.45f))
                            .border(
                                width = if (isOff) 1.5.dp else 1.dp,
                                color = if (isOff) TextSecondary else ObsidianBorder,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { viewModel.setDroneSphere(0) }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("drone_sphere_picker_0")
                    ) {
                        Text(
                            text = s.divineSphereOff,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isOff) TextPrimary else TextMuted,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "0 / 23",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                    DarkSpaceDroneV5.ALL.forEach { sphere ->
                        val oneBased = sphere.ordinal + 1
                        val active = layers.droneSphereIndex == oneBased
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (active) droneAccent.copy(alpha = 0.22f) else ObsidianBase.copy(alpha = 0.55f)
                                )
                                .border(
                                    width = if (active) 1.5.dp else 1.dp,
                                    color = if (active) droneAccent else ObsidianBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { viewModel.setDroneSphere(oneBased) }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("drone_sphere_picker_$oneBased")
                        ) {
                            Text(
                                text = "$oneBased. ${sphere.label(s.isEnglish)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (active) Color.White else TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${sphere.hz} Hz",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = if (active) droneAccent else TextMuted
                            )
                        }
                    }
                }
            }
        }

        // 4. Naturgeräusche (6 Procedural Stereo Nature Soundscapes)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(ObsidianCard)
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = s.ambientNoise,
                    style = MaterialTheme.typography.labelMedium,
                    color = BandThetaColor,
                    letterSpacing = 0.8.sp
                )

                AmbientLayerFader(
                    title = s.oceanName,
                    subtitle = s.oceanDesc,
                    icon = Icons.Filled.Waves,
                    accent = BandThetaColor,
                    value = layers.ocean,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(ocean = v) } },
                    tag = "ambient_slider_ocean"
                )
                AmbientLayerFader(
                    title = s.rainName,
                    subtitle = s.rainDesc,
                    icon = Icons.Filled.WaterDrop,
                    accent = BandDeltaColor,
                    value = layers.rain,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(rain = v) } },
                    tag = "ambient_slider_rain"
                )
                AmbientLayerFader(
                    title = s.windName,
                    subtitle = s.windDesc,
                    icon = Icons.Filled.Air,
                    accent = Color(0xFF7BE8D6),
                    value = layers.wind,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(wind = v) } },
                    tag = "ambient_slider_wind"
                )
                AmbientLayerFader(
                    title = s.fireName,
                    subtitle = s.fireDesc,
                    icon = Icons.Filled.LocalFireDepartment,
                    accent = Color(0xFFFF9654),
                    value = layers.fire,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(fire = v) } },
                    tag = "ambient_slider_fire"
                )
                AmbientLayerFader(
                    title = s.pinkName,
                    subtitle = s.pinkDesc,
                    icon = Icons.Filled.GraphicEq,
                    accent = Color(0xFFFF7AA2),
                    value = layers.pinkNoise,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(pinkNoise = v) } },
                    tag = "ambient_slider_pink"
                )
                AmbientLayerFader(
                    title = s.brownName,
                    subtitle = s.brownDesc,
                    icon = Icons.Filled.GraphicEq,
                    accent = Color(0xFFB38B6D),
                    value = layers.brownNoise,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(brownNoise = v) } },
                    tag = "ambient_slider_brown"
                )
            }
        }

        // 5. Selbstkomponierte Generative Ambient-Musik (4 Original Composed Engines)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(ObsidianCard)
                    .border(1.dp, AccentSecondary.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = s.ambientMusicKicker,
                    style = MaterialTheme.typography.labelMedium,
                    color = AccentSecondary,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "Live-komponierte harmonische Klangteppiche mit Stereo-Raumhall zur sanften Maskierung.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                AmbientLayerFader(
                    title = s.padName,
                    subtitle = s.padDesc,
                    icon = Icons.Filled.AutoAwesome,
                    accent = AccentSecondary,
                    value = layers.celestialPad,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(celestialPad = v) } },
                    tag = "ambient_slider_pad"
                )
                AmbientLayerFader(
                    title = s.harpName,
                    subtitle = s.harpDesc,
                    icon = Icons.Filled.MusicNote,
                    accent = Color(0xFF64E8FF),
                    value = layers.aetherHarp,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(aetherHarp = v) } },
                    tag = "ambient_slider_harp"
                )
                AmbientLayerFader(
                    title = s.bowlsName,
                    subtitle = s.bowlsDesc,
                    icon = Icons.Filled.NotificationsActive,
                    accent = Color(0xFFFFD166),
                    value = layers.templeBowls,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(templeBowls = v) } },
                    tag = "ambient_slider_bowls"
                )
                AmbientLayerFader(
                    title = s.droneName,
                    subtitle = s.droneDesc,
                    icon = Icons.Filled.Waves,
                    accent = Color(0xFF9D7BFF),
                    value = layers.harmonicDrone,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(harmonicDrone = v) } },
                    tag = "ambient_slider_drone"
                )
            }
        }

        // 6. Zusätzliche Drone-Klangwelten (6 durchgehende Engines)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(ObsidianCard)
                    .border(1.dp, AccentSecondary.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = s.ambientDronesKicker,
                    style = MaterialTheme.typography.labelMedium,
                    color = AccentSecondary,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "Sechs zusätzliche durchgehende Drone-Klangwelten mit langem Nachhall - ideal als tragende Klangfläche unter den Wirksounds.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                AmbientLayerFader(
                    title = s.spaceName,
                    subtitle = s.spaceDesc,
                    icon = Icons.Filled.Air,
                    accent = Color(0xFF5B8DEF),
                    value = layers.spaceDrone,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(spaceDrone = v) } },
                    tag = "ambient_slider_space"
                )
                AmbientLayerFader(
                    title = s.monochordName,
                    subtitle = s.monochordDesc,
                    icon = Icons.Filled.GraphicEq,
                    accent = Color(0xFFE8B84B),
                    value = layers.monochord,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(monochord = v) } },
                    tag = "ambient_slider_monochord"
                )
                AmbientLayerFader(
                    title = s.organName,
                    subtitle = s.organDesc,
                    icon = Icons.Filled.NotificationsActive,
                    accent = Color(0xFFB08CFF),
                    value = layers.cathedralOrgan,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(cathedralOrgan = v) } },
                    tag = "ambient_slider_organ"
                )
                AmbientLayerFader(
                    title = s.gongName,
                    subtitle = s.gongDesc,
                    icon = Icons.Filled.Waves,
                    accent = Color(0xFFD98F4B),
                    value = layers.deepGong,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(deepGong = v) } },
                    tag = "ambient_slider_gong"
                )
                AmbientLayerFader(
                    title = s.choirName,
                    subtitle = s.choirDesc,
                    icon = Icons.Filled.MusicNote,
                    accent = Color(0xFF7BD8B0),
                    value = layers.choirDrone,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(choirDrone = v) } },
                    tag = "ambient_slider_choir"
                )
                AmbientLayerFader(
                    title = s.crystalName,
                    subtitle = s.crystalDesc,
                    icon = Icons.Filled.AutoAwesome,
                    accent = Color(0xFF64E8FF),
                    value = layers.crystal,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(crystal = v) } },
                    tag = "ambient_slider_crystal"
                )
                AmbientLayerFader(
                    title = s.bladeName,
                    subtitle = s.bladeDesc,
                    icon = Icons.Filled.Waves,
                    accent = Color(0xFFFF6B9D),
                    value = layers.cyberpunk,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(cyberpunk = v) } },
                    tag = "ambient_slider_cyberpunk"
                )
            }
        }
    }
}

@Composable
private fun AmbientLayerFader(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    value: Float,
    onChange: (Float) -> Unit,
    tag: String
) {
    val active = value > 0.01f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianBase.copy(alpha = if (active) 0.78f else 0.45f))
            .border(
                1.dp,
                if (active) accent.copy(alpha = 0.45f) else ObsidianBorder.copy(alpha = 0.6f),
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (active) accent else TextMuted,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (active) TextPrimary else TextSecondary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
            Text(
                text = "${(value * 100).roundToInt()}%",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (active) accent else TextMuted
            )
        }
        Slider(
            value = value,
            onValueChange = onChange,
            colors = SliderDefaults.colors(
                thumbColor = if (active) accent else TextMuted,
                activeTrackColor = accent,
                inactiveTrackColor = ObsidianBorder
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
