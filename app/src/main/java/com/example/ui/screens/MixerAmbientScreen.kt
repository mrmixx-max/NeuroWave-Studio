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

@Composable
fun MixerAmbientScreen(
    uiState: NeuroWaveUiState,
    oscilloscope: OscilloscopeSnapshot,
    viewModel: NeuroWaveViewModel,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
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
                        text = "KLANGWELTEN & MISCHPULT",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentPrimary,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = "Naturgeräusche & Komponierte Ambient-Musik",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
            }
        }

        // 2. Dual-Track Master Audio Mixing Console (Track A, Track B, Equal-Power Crossfader)
        item {
            DualTrackMixingConsole(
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
                    text = "KLANG-SZENEN (SOFORT-MIX)",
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
                    text = "NATURGERÄUSCHE & RAUSCHEN (ECHTZEIT-SYNTHESE)",
                    style = MaterialTheme.typography.labelMedium,
                    color = BandThetaColor,
                    letterSpacing = 0.8.sp
                )

                AmbientLayerFader(
                    title = "Ozeanbrandung",
                    subtitle = "Sanft rollende Stereo-Wellen im Atemrhythmus",
                    icon = Icons.Filled.Waves,
                    accent = BandThetaColor,
                    value = layers.ocean,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(ocean = v) } },
                    tag = "ambient_slider_ocean"
                )
                AmbientLayerFader(
                    title = "Sommernacht-Regen",
                    subtitle = "Feiner Regenfall mit räumlichen Regentropfen",
                    icon = Icons.Filled.WaterDrop,
                    accent = BandDeltaColor,
                    value = layers.rain,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(rain = v) } },
                    tag = "ambient_slider_rain"
                )
                AmbientLayerFader(
                    title = "Bergwind & Wald",
                    subtitle = "Weiche resonante Windböen durch Nadelbäume",
                    icon = Icons.Filled.Air,
                    accent = Color(0xFF7BE8D6),
                    value = layers.wind,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(wind = v) } },
                    tag = "ambient_slider_wind"
                )
                AmbientLayerFader(
                    title = "Knisterndes Lagerfeuer",
                    subtitle = "Warme Kamin-Tiefe mit feinem Holzknistern",
                    icon = Icons.Filled.LocalFireDepartment,
                    accent = Color(0xFFFF9654),
                    value = layers.fire,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(fire = v) } },
                    tag = "ambient_slider_fire"
                )
                AmbientLayerFader(
                    title = "Rosa Rauschen (Pink Noise)",
                    subtitle = "Samtige akustische Maskierung für Fokus & Ruhe",
                    icon = Icons.Filled.GraphicEq,
                    accent = Color(0xFFFF7AA2),
                    value = layers.pinkNoise,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(pinkNoise = v) } },
                    tag = "ambient_slider_pink"
                )
                AmbientLayerFader(
                    title = "Dunkles Braunrauschen",
                    subtitle = "Tieffrequentes, geborgenes Tiefschlaf-Rauschen",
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
                    text = "SELBSTKOMPONIERTE AMBIENT-MUSIK",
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
                    title = "Sphärenklang (Lydian Pad)",
                    subtitle = "Schwebende 5-stimmige Akkordfolge mit sanftem Übergang",
                    icon = Icons.Filled.AutoAwesome,
                    accent = AccentSecondary,
                    value = layers.celestialPad,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(celestialPad = v) } },
                    tag = "ambient_slider_pad"
                )
                AmbientLayerFader(
                    title = "Äther-Harfe (Pentatonik)",
                    subtitle = "Sanfte meditative Melodietropfen mit Ping-Pong-Echo",
                    icon = Icons.Filled.MusicNote,
                    accent = Color(0xFF64E8FF),
                    value = layers.aetherHarp,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(aetherHarp = v) } },
                    tag = "ambient_slider_harp"
                )
                AmbientLayerFader(
                    title = "Tempel-Klangschalen",
                    subtitle = "Tibetische Oberton-Schalen mit 9-Sekunden-Nachklang",
                    icon = Icons.Filled.NotificationsActive,
                    accent = Color(0xFFFFD166),
                    value = layers.templeBowls,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(templeBowls = v) } },
                    tag = "ambient_slider_bowls"
                )
                AmbientLayerFader(
                    title = "Tiefen-Drone (Harmonisch)",
                    subtitle = "Stimmt sich automatisch auf deine aktive Trägerfrequenz ein",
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
                    text = "DRONE-KLANGWELTEN",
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
                    title = "Weltraum-Drohne",
                    subtitle = "Subbass-Sphäre mit langsamem Rausch-Sweep",
                    icon = Icons.Filled.Air,
                    accent = Color(0xFF5B8DEF),
                    value = layers.spaceDrone,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(spaceDrone = v) } },
                    tag = "ambient_slider_space"
                )
                AmbientLayerFader(
                    title = "Tibetisches Monochord",
                    subtitle = "Gestrichene Saite mit Grundton und Obertönen",
                    icon = Icons.Filled.GraphicEq,
                    accent = Color(0xFFE8B84B),
                    value = layers.monochord,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(monochord = v) } },
                    tag = "ambient_slider_monochord"
                )
                AmbientLayerFader(
                    title = "Kathedralen-Orgel",
                    subtitle = "Sechs Register mit langsamem Tremolo",
                    icon = Icons.Filled.NotificationsActive,
                    accent = Color(0xFFB08CFF),
                    value = layers.cathedralOrgan,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(cathedralOrgan = v) } },
                    tag = "ambient_slider_organ"
                )
                AmbientLayerFader(
                    title = "Tiefer Gong",
                    subtitle = "Inharmonischer Langnachhall, rund 9 Sekunden",
                    icon = Icons.Filled.Waves,
                    accent = Color(0xFFD98F4B),
                    value = layers.deepGong,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(deepGong = v) } },
                    tag = "ambient_slider_gong"
                )
                AmbientLayerFader(
                    title = "Chor-Drone",
                    subtitle = "Vokalartige Klangfläche mit sanftem Vibrato",
                    icon = Icons.Filled.MusicNote,
                    accent = Color(0xFF7BD8B0),
                    value = layers.choirDrone,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(choirDrone = v) } },
                    tag = "ambient_slider_choir"
                )
                AmbientLayerFader(
                    title = "Kristall-Klang",
                    subtitle = "Hohe Teiltonen mit zufälligem Schimmern",
                    icon = Icons.Filled.AutoAwesome,
                    accent = Color(0xFF64E8FF),
                    value = layers.crystal,
                    onChange = { v -> viewModel.updateAmbientLayers { it.copy(crystal = v) } },
                    tag = "ambient_slider_crystal"
                )
                AmbientLayerFader(
                    title = "Blade-Runner-Fläche",
                    subtitle = "Detunetes Analog-Pad mit Filter-Sweep, Subbass, Glocken und Regen",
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
