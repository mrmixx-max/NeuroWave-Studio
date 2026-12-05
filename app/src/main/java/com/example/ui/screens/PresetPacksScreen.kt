package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.audio.AmbientWorldV2
import com.example.audio.BrainwavePreset as V2Preset
import com.example.audio.BrainwavePresetsV2
import com.example.audio.CarrierWaveV2
import com.example.audio.EntrainmentMethodV2
import com.example.audio.ExecutiveLeadershipPresets
import com.example.audio.PresetPhase
import com.example.audio.RampCurveV2
import com.example.audio.descriptionFor
import com.example.audio.labelFor
import com.example.audio.taglineFor
import com.example.audio.titleFor
import com.example.model.BrainwaveBand
import com.example.model.Lang
import com.example.model.PackPrograms
import com.example.model.CarrierWaveform
import com.example.model.EntrainmentMode
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianBorderGlow
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AppTab
import com.example.viewmodel.NeuroWaveViewModel
import kotlin.math.pow
import com.example.model.Strings
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// ===========================================================================
// Expansion Packs — kuratierte Mehrphasen-Presets (Vol. 2 + Executive Pack)
// ===========================================================================

/**
 * Content fuer den Untermodus [com.example.viewmodel.LibrarySubMode.PACKS].
 *
 * Zeigt alle 38 kuratierten Presets (15 aus Vol. 2, 23 aus dem
 * Executive-/Leadership-/Sovereign-Pack) als Kategorie-gefilterte Karten.
 * Ein Tippen oeffnet die Detailansicht mit allen Phasen, dem Frequenzverlauf
 * und einer direkten Uebernahme in den Studio-Modus.
 */
@Composable
fun PresetPacksContent(viewModel: NeuroWaveViewModel) {
    // Sprache aus dem Zustand: wirkt auf Titel, Kurztext, Beschreibung, Methode,
    // Traegerwelle und Klangwelt. Ohne diesen Wert blieben die Karten deutsch,
    // auch wenn der Umschalter auf Englisch steht.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lang = uiState.language
    val s = Strings.of(lang)
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var detailPreset by remember { mutableStateOf<V2Preset?>(null) }

    val all = remember { BrainwavePresetsV2.ALL + ExecutiveLeadershipPresets.ALL }
    val categories = remember { all.map { it.category }.distinct() }
    val visible = remember(selectedCategory) {
        if (selectedCategory == null) all else all.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // --- Kopf ---
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "EXPANSION PACKS",
                color = TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Text(
                text = if (lang.isEnglish)
                    "${all.size} curated multi-phase presets — ${categories.size} categories"
                else
                    "${all.size} kuratierte Mehrphasen-Presets — ${categories.size} Kategorien",
                color = TextMuted,
                fontSize = 11.sp
            )
        }

        // --- Kategorie-Chips ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PackChip(
                label = "Alle (${all.size})",
                selected = selectedCategory == null,
                accent = TextSecondary,
                onClick = { selectedCategory = null }
            )
            categories.forEach { cat ->
                val count = all.count { it.category == cat }
                PackChip(
                    label = "$cat ($count)",
                    selected = selectedCategory == cat,
                    accent = categoryAccent(cat),
                    onClick = {
                        selectedCategory = if (selectedCategory == cat) null else cat
                    }
                )
            }
        }

        // --- Karten ---
        visible.forEach { preset ->
            PresetPackCard(
                preset = preset,
                lang = lang,
                onClick = { detailPreset = preset }
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = s.packsHint,
            color = TextMuted,
            fontSize = 10.sp
        )
        Spacer(Modifier.height(4.dp))
    }

    detailPreset?.let { preset ->
        PresetPackDetailDialog(
            preset = preset,
            lang = lang,
            onDismiss = { detailPreset = null },
            onApply = {
                applyPresetToStudio(viewModel, preset)
                detailPreset = null
            }
        )
    }
}

// ===========================================================================
// Karte
// ===========================================================================

@Composable
private fun PresetPackCard(preset: V2Preset, lang: Lang, onClick: () -> Unit) {
    val s = Strings.of(lang)
    val accent = categoryAccent(preset.category)
    val lo = preset.phases.minOf { minOf(it.startBeatHz, it.endBeatHz) }
    val hi = preset.phases.maxOf { maxOf(it.startBeatHz, it.endBeatHz) }

    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ObsidianCard)
            .border(1.dp, ObsidianBorder, shape)
            .clickable(onClick = onClick)
    ) {
        // Farbstreifen links — Kategorie
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(118.dp)
                .background(accent)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Zeile 1: Kategorie · Dauer · Methode
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = preset.category.uppercase(),
                    color = accent,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
                Spacer(Modifier.weight(1f))
                Pill(
                    text = "${preset.totalMinutes.toInt()} MIN",
                    color = TextSecondary,
                    background = ObsidianCardElevated
                )
                Pill(
                    text = preset.method.labelFor(lang).uppercase(),
                    color = TextMuted,
                    background = ObsidianCardElevated
                )
            }

            // Zeile 2: Titel
            Text(
                text = preset.titleFor(lang),
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Zeile 3: Tagline
            Text(
                text = preset.taglineFor(lang),
                color = TextSecondary,
                fontSize = 11.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Zeile 4: Phasen-Zeitleiste
            PhaseTimeline(preset.phases, Modifier.fillMaxWidth())

            // Zeile 5: Kennzahlen
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${fmtHz(lo)}–${fmtHz(hi)} Hz",
                    color = accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
                Text("·", color = TextMuted, fontSize = 10.sp)
                Text(
                    text = "Träger ${fmtHz(preset.phases.first().carrierHz)} Hz",
                    color = TextMuted,
                    fontSize = 10.sp
                )
                Text("·", color = TextMuted, fontSize = 10.sp)
                Text(
                    text = preset.carrierWave.labelFor(lang),
                    color = TextMuted,
                    fontSize = 10.sp
                )
            }

            Text(
                text = "${preset.recommendedAmbient.labelFor(lang)}  ·  ${fmtDb(preset.defaultAmbientDb)} dB",
                color = TextMuted,
                fontSize = 9.5.sp
            )
        }
    }
}

/**
 * Segmentierte Zeitleiste: jedes Segment ist so breit wie seine Phasendauer
 * und traegt die Farbe des Frequenzbandes, in dem die Phase liegt.
 */
@Composable
private fun PhaseTimeline(phases: List<PresetPhase>, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(3.dp)
    Row(
        modifier = modifier
            .height(6.dp)
            .clip(shape),
        horizontalArrangement = Arrangement.spacedBy(1.5.dp)
    ) {
        phases.forEach { phase ->
            val mean = (phase.startBeatHz + phase.endBeatHz) / 2f
            Box(
                modifier = Modifier
                    .weight(phase.durationMinutes.coerceAtLeast(0.1f))
                    .height(6.dp)
                    .clip(shape)
                    .background(bandColor(mean).copy(alpha = 0.85f))
            )
        }
    }
}

// ===========================================================================
// Detaildialog
// ===========================================================================

@Composable
private fun PresetPackDetailDialog(
    preset: V2Preset,
    lang: Lang,
    onDismiss: () -> Unit,
    onApply: () -> Unit
) {
    val s = Strings.of(lang)
    val accent = categoryAccent(preset.category)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ObsidianCard,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ObsidianBorderGlow, RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Kopf
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = preset.category.uppercase(),
                        color = accent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = preset.titleFor(lang),
                        color = TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = preset.taglineFor(lang),
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }

                Text(
                    text = preset.descriptionFor(lang),
                    color = TextMuted,
                    fontSize = 11.sp
                )

                // Kennzahlen-Gitter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBox(if (lang.isEnglish) "Duration" else if (lang.isEnglish) "Duration" else s.packDuration, "${preset.totalMinutes.toInt()} Min", Modifier.weight(1f))
                    MetricBox(if (lang.isEnglish) "Method" else if (lang.isEnglish) "Method" else s.packMethod, preset.method.labelFor(lang), Modifier.weight(1f))
                    MetricBox(if (lang.isEnglish) "Carrier" else if (lang.isEnglish) "Carrier" else s.packCarrier, "${fmtHz(preset.phases.first().carrierHz)} Hz", Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBox(if (lang.isEnglish) "Wave" else if (lang.isEnglish) "Wave" else s.packWave, preset.carrierWave.labelFor(lang), Modifier.weight(1f))
                    MetricBox("Ambient", preset.recommendedAmbient.labelFor(lang), Modifier.weight(1.2f))
                    MetricBox(if (lang.isEnglish) "Level" else if (lang.isEnglish) "Level" else s.packLevel, "${fmtDb(preset.defaultAmbientDb)} dB", Modifier.weight(0.8f))
                }

                // Frequenzverlauf
                Text(
                    text = "FREQUENZVERLAUF",
                    color = TextMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
                FrequencyCurve(preset, accent, Modifier.fillMaxWidth().height(74.dp))

                // Phasenliste
                Text(
                    text = "${s.packPhases} (${preset.phases.size})",
                    color = TextMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    preset.phases.forEachIndexed { i, phase ->
                        PhaseRow(i + 1, phase)
                    }
                }

                // Aktionen
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(if (lang.isEnglish) "Close" else s.packClose, color = TextSecondary, fontSize = 12.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = onApply,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = Color(0xFF060912)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (lang.isEnglish) "Apply in Studio" else s.packApply,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianCardElevated)
            .padding(horizontal = 9.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(label.uppercase(), color = TextMuted, fontSize = 8.sp, letterSpacing = 0.8.sp)
        Text(
            value,
            color = TextPrimary,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PhaseRow(index: Int, phase: PresetPhase) {
    val accent = bandColor((phase.startBeatHz + phase.endBeatHz) / 2f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(ObsidianCardElevated)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(accent)
        )
        Text(
            text = "$index",
            color = TextMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = phase.name,
            color = TextPrimary,
            fontSize = 11.sp,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${fmtHz(phase.startBeatHz)}→${fmtHz(phase.endBeatHz)} Hz",
            color = accent,
            fontSize = 10.sp
        )
        Text(
            text = "${fmtMin(phase.durationMinutes)}",
            color = TextMuted,
            fontSize = 9.5.sp
        )
        Text(
            text = curveLabel(phase.rampCurve),
            color = TextMuted,
            fontSize = 8.5.sp,
            modifier = Modifier.wrapContentWidth()
        )
    }
}

/**
 * Zeichnet den tatsaechlichen Frequenzverlauf ueber die gesamte Laufzeit.
 * Nutzt den echten [V2Preset.evaluatePhase]-Evaluator, nicht eine Schaetzung.
 */
@Composable
private fun FrequencyCurve(preset: V2Preset, accent: Color, modifier: Modifier = Modifier) {
    val lo = preset.phases.minOf { minOf(it.startBeatHz, it.endBeatHz) }
    val hi = preset.phases.maxOf { maxOf(it.startBeatHz, it.endBeatHz) }
    val span = (hi - lo).coerceAtLeast(0.1f)
    val total = preset.totalSeconds

    Canvas(modifier = modifier) {
        val pad = 6f
        val w = size.width
        val h = size.height

        // Phasengrenzen als dezente Linien
        var acc = 0f
        for (phase in preset.phases.dropLast(1)) {
            acc += phase.durationSeconds
            val x = pad + (w - 2 * pad) * (acc / total)
            drawLine(
                color = ObsidianBorder,
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = 1f
            )
        }

        // Kurve
        val steps = 160
        val path = Path()
        for (i in 0..steps) {
            val t = total * i / steps
            val beat = preset.evaluatePhase(t).beatHz
            val x = pad + (w - 2 * pad) * (i.toFloat() / steps)
            val y = h - pad - (h - 2 * pad) * ((beat - lo) / span)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = accent,
            style = Stroke(width = 2.4f, cap = StrokeCap.Round)
        )
    }
}

// ===========================================================================
// Bausteine
// ===========================================================================

@Composable
private fun PackChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(11.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) accent.copy(alpha = 0.16f) else ObsidianCard)
            .border(1.dp, if (selected) accent else ObsidianBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = if (selected) accent else TextSecondary,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
private fun Pill(text: String, color: Color, background: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(background)
            .padding(horizontal = 6.dp, vertical = 2.5.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp
        )
    }
}

// ===========================================================================
// Abbildung auf den Studio-Zustand
// ===========================================================================

/**
 * Uebernimmt ein Pack-Preset in den Studio-Modus und startet die Wiedergabe.
 *
 * Der Weg fuehrt ueber [PackPrograms.byId] und
 * [NeuroWaveViewModel.applyBrainwaveProgram]: nur so kommen alle Phasen, ihre
 * Dauern und der Programmtimer in die Engine.
 *
 * Ein Umsetzen der Einzelwerte (Methode, Traeger, Startschwebung) setzt allein
 * die erste Phase — die Mehrphasen-Rampe ginge verloren. Und weil in jenem Weg
 * niemand den Start ausloest, blieb die Wiedergabe nach dem Tippen stehen: die
 * Karte uebernahm Werte, aber es war nichts zu hoeren.
 *
 * Der Pegel wird vorher gesetzt: [NeuroWaveViewModel.applyBrainwaveProgram]
 * behaelt ambientVolume bei, uebernimmt aber Klangwelt, Sphaere und Crossfader
 * aus dem Programm.
 */
private fun applyPresetToStudio(viewModel: NeuroWaveViewModel, preset: V2Preset) {
    viewModel.setAmbientVolume(10f.pow(preset.defaultAmbientDb / 20f).coerceIn(0f, 1f))

    val program = PackPrograms.byId(preset.id)
    if (program != null) {
        // autoPlay = true: der Knopf traegt ein Abspielsymbol und heisst
        // "Im Studio starten" — also muss er auch starten.
        viewModel.applyBrainwaveProgram(program, autoPlay = true, navigateToStudio = true)
        return
    }

    // Rueckfall fuer ein Pack ohne Bibliothekseintrag: Einzelwerte setzen und
    // wenigstens den Start ausloesen, damit der Knopf nie wirkungslos bleibt.
    viewModel.setEntrainmentMode(mapMethod(preset.method))
    viewModel.setCarrierWaveform(mapWaveform(preset.carrierWave))
    viewModel.setCarrierHz(preset.phases.first().carrierHz)
    viewModel.setBeatHz(preset.phases.first().startBeatHz)
    viewModel.selectTab(AppTab.STUDIO)
    viewModel.startPlaybackIfStopped()
}

private fun mapMethod(method: EntrainmentMethodV2): EntrainmentMode = when (method) {
    EntrainmentMethodV2.BINAURAL -> EntrainmentMode.BINAURAL
    EntrainmentMethodV2.ISOCHRONIC -> EntrainmentMode.ISOCHRONIC
    EntrainmentMethodV2.MONAURAL -> EntrainmentMode.MONAURAL
    EntrainmentMethodV2.BILATERAL_3D -> EntrainmentMode.BILATERAL
    EntrainmentMethodV2.HYBRID -> EntrainmentMode.HYBRID
}

private fun mapWaveform(wave: CarrierWaveV2): CarrierWaveform = when (wave) {
    CarrierWaveV2.SINE -> CarrierWaveform.SINE
    CarrierWaveV2.TRIANGLE -> CarrierWaveform.TRIANGLE
    CarrierWaveV2.SOFT_SAW -> CarrierWaveform.TRIANGLE
    CarrierWaveV2.HARMONIC_WARM -> CarrierWaveform.WARM_SINE
}

// ===========================================================================
// Darstellungs-Helfer
// ===========================================================================

private fun bandColor(beatHz: Float): Color = BrainwaveBand.fromBeatHz(beatHz).color

private fun categoryAccent(category: String): Color = when (category) {
    "Executive" -> Color(0xFFFFB84D)
    "Leadership" -> Color(0xFF3EF08B)
    "Sovereign" -> Color(0xFFA970FF)
    "Fokus" -> Color(0xFFFF5E99)
    "Lernen" -> Color(0xFF5E8BFF)
    "Tiefe" -> Color(0xFF1EE3CF)
    "Schlaf" -> Color(0xFF5E8BFF)
    "Kreativitaet" -> Color(0xFFFF8C42)
    "Ausgleich" -> Color(0xFF3EF08B)
    else -> Color(0xFF9EB0CC)
}

private fun curveLabel(curve: RampCurveV2): String = when (curve) {
    RampCurveV2.LINEAR -> "linear"
    RampCurveV2.SMOOTH_STEP -> "weich"
    RampCurveV2.EXPONENTIAL -> "exp"
}

private fun fmtHz(hz: Float): String =
    if (hz == hz.toInt().toFloat()) hz.toInt().toString()
    else String.format("%.1f", hz).replace('.', ',')

private fun fmtMin(min: Float): String =
    if (min == min.toInt().toFloat()) "${min.toInt()} Min"
    else "${String.format("%.1f", min).replace('.', ',')} Min"

private fun fmtDb(db: Float): String {
    val v = kotlin.math.abs(db)
    val rounded = if (v == v.toInt().toFloat()) v.toInt().toString()
    else String.format("%.1f", v).replace('.', ',')
    return if (db > 0f) "+$rounded" else "−$rounded"
}