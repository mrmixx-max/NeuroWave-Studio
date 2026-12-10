package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.core.content.FileProvider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.EnginePlaybackStatus
import com.example.model.BrainwaveBand
import com.example.model.DefaultAmbientSound
import com.example.model.EntrainmentMode
import com.example.model.OscilloscopeSnapshot
import com.example.model.ProgramCategory
import com.example.ui.components.OscilloscopeDeck
import com.example.ui.components.ProgramCurveCanvas
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.AccentSecondary
import com.example.ui.theme.DangerRed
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
import com.example.model.Strings

/**
 * Interactive „Programm-Studio“ Editor Screen:
 * Visual multi-stage BrainwavePreset builder with real-time Canvas frequency trajectory curve,
 * embedded live oscilloscope preview, stage timeline (add/reorder/delete/edit ramps),
 * ambient & crossfade configuration, JSON import/export, and one-tap Save & Play.
 */
@Composable
fun ProgramEditorScreen(
    uiState: NeuroWaveUiState,
    playbackStatus: EnginePlaybackStatus,
    oscilloscope: OscilloscopeSnapshot,
    viewModel: NeuroWaveViewModel,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val s = Strings.of(uiState.language)
    val draft = uiState.editorDraft
    val selectedStage = draft.selectedStage ?: draft.stages.firstOrNull()
    val stageBand = selectedStage?.primaryBand ?: BrainwaveBand.ALPHA
    val context = LocalContext.current

    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonInput by remember { mutableStateOf("") }
    var showExportDialog by remember { mutableStateOf<String?>(null) }

    val importDraftFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importProgramsFromUri(uri, loadSingleIntoEditor = true)
            showImportDialog = false
        }
    }

    val saveDraftFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportCurrentDraftToUri(uri)
        }
    }

    fun shareDraftJsonFile() {
        val file = viewModel.createShareableCurrentDraftJsonFile().getOrNull() ?: return
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, s.jsonShareChooserTitle))
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header with Import / Export / Reset buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.editorKicker,
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentPrimary,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = s.editorNewProgram,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EditorToolbarIcon(
                        icon = Icons.Filled.Download,
                        cd = s.editorImportJson,
                        onClick = { showImportDialog = true },
                        tag = "editor_import_json_button"
                    )
                    EditorToolbarIcon(
                        icon = Icons.Filled.Upload,
                        cd = s.editorExportJson,
                        onClick = {
                            val json = viewModel.exportCurrentDraftJson()
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText(draft.name, json))
                            showExportDialog = json
                        },
                        tag = "editor_export_json_button"
                    )
                    EditorToolbarIcon(
                        icon = Icons.Filled.RestartAlt,
                        cd = s.editorResetDraft,
                        onClick = { viewModel.resetEditorDraft() },
                        tag = "editor_reset_button"
                    )
                }
            }
        }

        // 2. Live Frequency Trajectory Curve Preview (Canvas)
        item {
            ProgramCurveCanvas(
                lang = uiState.language,
                stages = draft.stages,
                selectedStageIndex = draft.selectedStageIndex,
                height = 148.dp,
                showLegend = true
            )
        }

        // 3. Stage Timeline Card (Add, Reorder, Select, Delete Phases)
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
                    Column {
                        Text(
                            text = s.editorTimeline,
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentPrimary
                        )
                        Text(
                            text = "${s.stageCount(draft.totalMinutes, draft.stages.size)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(AccentPrimary.copy(alpha = 0.18f))
                            .border(1.dp, AccentPrimary, RoundedCornerShape(10.dp))
                            .clickable { viewModel.addEditorStage() }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                            .testTag("editor_add_stage_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = s.editorAddPhase,
                            tint = AccentPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = s.editorPhase,
                            style = MaterialTheme.typography.labelLarge,
                            color = AccentPrimary
                        )
                    }
                }

                draft.stages.forEachIndexed { idx, stage ->
                    val isSelected = idx == draft.selectedStageIndex
                    val color = stage.primaryBand.color
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) color.copy(alpha = 0.14f) else ObsidianBase)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) color else ObsidianBorder,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                viewModel.updateEditorDraft { it.copy(selectedStageIndex = idx) }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("editor_stage_item_$idx"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(color.copy(alpha = 0.22f))
                                    .border(1.dp, color, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = color
                                )
                            }
                            Column {
                                Text(
                                    text = stage.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = s.stageRow(stage.durationMinutes, stage.formattedRange(), stage.carrierHz.toInt()),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = if (isSelected) color else TextSecondary
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (idx > 0) {
                                TinyStageBtn(Icons.Filled.ArrowUpward, s.editorMoveUp) {
                                    viewModel.moveEditorStage(idx, -1)
                                }
                            }
                            if (idx < draft.stages.lastIndex) {
                                TinyStageBtn(Icons.Filled.ArrowDownward, s.editorMoveDown) {
                                    viewModel.moveEditorStage(idx, 1)
                                }
                            }
                            if (draft.stages.size > 1) {
                                TinyStageBtn(Icons.Filled.DeleteOutline, s.editorDeletePhase, tint = DangerRed) {
                                    viewModel.deleteEditorStage(idx)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Selected Stage Parameter Editor + Live Preview Button
        if (selectedStage != null) {
            item {
                val idx = draft.selectedStageIndex
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ObsidianCardElevated)
                        .border(1.dp, stageBand.color.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${s.editorPhase.uppercase()} ${idx + 1} ${s.editorEditPhase}",
                                style = MaterialTheme.typography.labelMedium,
                                color = stageBand.color
                            )
                            Text(
                                text = "${selectedStage.formattedRange()} · ${stageBand.displayName}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = TextPrimary
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(stageBand.color)
                                .clickable { viewModel.previewSelectedEditorStage() }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                                .testTag("editor_live_preview_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = s.editorPreviewPhase,
                                tint = ObsidianBase,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = s.editorLivePreview,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = ObsidianBase
                            )
                        }
                    }

                    OutlinedTextField(
                        value = selectedStage.label,
                        onValueChange = { txt -> viewModel.updateEditorStage(idx) { it.copy(label = txt) } },
                        label = { Text(s.editorPhaseName) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = editorFieldColors(stageBand.color),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Duration slider
                    EditorSliderRow(
                        label = s.editorDuration,
                        valueText = "${selectedStage.durationMinutes} ${s.curveMinutes}",
                        value = selectedStage.durationMinutes.toFloat(),
                        range = 1f..60f,
                        accent = stageBand.color,
                        onChange = { v ->
                            viewModel.updateEditorStage(idx) { it.copy(durationMinutes = v.roundToInt().coerceIn(1, 60)) }
                        }
                    )

                    // Start Beat Hz slider
                    EditorSliderRow(
                        label = s.editorStartFreq,
                        valueText = String.format(s.locale, "%.1f Hz (%s)", selectedStage.startBeatHz, BrainwaveBand.fromBeatHz(selectedStage.startBeatHz).displayName),
                        value = selectedStage.startBeatHz.coerceIn(0.5f, 50f),
                        range = 0.5f..50f,
                        accent = BrainwaveBand.fromBeatHz(selectedStage.startBeatHz).color,
                        onChange = { v ->
                            val rounded = (v * 10f).roundToInt() / 10f
                            viewModel.updateEditorStage(idx) { it.copy(startBeatHz = rounded) }
                        }
                    )

                    // End Beat Hz slider (for smooth frequency ramp!)
                    EditorSliderRow(
                        label = s.editorTargetFreq,
                        valueText = String.format(s.locale, "%.1f Hz (%s)", selectedStage.endBeatHz, BrainwaveBand.fromBeatHz(selectedStage.endBeatHz).displayName),
                        value = selectedStage.endBeatHz.coerceIn(0.5f, 50f),
                        range = 0.5f..50f,
                        accent = BrainwaveBand.fromBeatHz(selectedStage.endBeatHz).color,
                        onChange = { v ->
                            val rounded = (v * 10f).roundToInt() / 10f
                            viewModel.updateEditorStage(idx) { it.copy(endBeatHz = rounded) }
                        }
                    )

                    // Carrier Hz slider
                    EditorSliderRow(
                        label = s.editorCarrierFreq,
                        valueText = "${selectedStage.carrierHz.roundToInt()} Hz",
                        value = selectedStage.carrierHz.coerceIn(80f, 528f),
                        range = 80f..528f,
                        accent = AccentPrimary,
                        onChange = { v ->
                            viewModel.updateEditorStage(idx) { it.copy(carrierHz = v.roundToInt().toFloat()) }
                        }
                    )

                    // Duty Cycle slider (relevant for Isochronic / Hybrid)
                    EditorSliderRow(
                        label = s.editorDutyCycle,
                        valueText = "${(selectedStage.isochronicDutyCycle * 100).roundToInt()}%",
                        value = selectedStage.isochronicDutyCycle.coerceIn(0.2f, 0.8f),
                        range = 0.2f..0.8f,
                        accent = AccentSecondary,
                        onChange = { v ->
                            viewModel.updateEditorStage(idx) { it.copy(isochronicDutyCycle = v) }
                        }
                    )

                    // Optional 40 Hz Gamma lucidity pulse toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.editorGammaOverlay,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = s.editorGammaHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        Switch(
                            checked = selectedStage.gammaPulseOverlay,
                            onCheckedChange = { checked ->
                                viewModel.updateEditorStage(idx) { it.copy(gammaPulseOverlay = checked) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBase,
                                checkedTrackColor = stageBand.color
                            )
                        )
                    }
                }
            }

            // 5. Embedded Live Oscilloscope Preview for Selected Stage
            item {
                OscilloscopeDeck(
                    lang = uiState.language,
                    snapshot = oscilloscope,
                    config = uiState.oscilloscopeConfig,
                    band = stageBand,
                    entrainmentMode = draft.mode,
                    carrierHz = selectedStage.carrierHz,
                    beatHz = selectedStage.startBeatHz,
                    isochronicSoftness = uiState.isochronicSoftness,
                    isochronicDuty = selectedStage.isochronicDutyCycle,
                    isPlaying = playbackStatus.isPlaying,
                    onSelectMode = viewModel::setOscilloscopeMode,
                    onCycleZoom = viewModel::cycleOscilloscopeZoom,
                    onToggleTrace = viewModel::toggleScopeTrace
                )
            }
        }

        // 6. Program Metadata, Mode, Ambient & Crossfade Card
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
                    text = s.editorDetails,
                    style = MaterialTheme.typography.labelMedium,
                    color = AccentPrimary
                )

                OutlinedTextField(
                    value = draft.name,
                    onValueChange = { txt -> viewModel.updateEditorDraft { it.copy(name = txt) } },
                    label = { Text(s.editorProgramName) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = editorFieldColors(AccentPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_program_name_input")
                )

                OutlinedTextField(
                    value = draft.description,
                    onValueChange = { txt -> viewModel.updateEditorDraft { it.copy(description = txt) } },
                    label = { Text(s.editorShortDescription) },
                    maxLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    colors = editorFieldColors(AccentPrimary),
                    modifier = Modifier.fillMaxWidth()
                )

                // Category Chips
                Text(s.editorCategory, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProgramCategory.entries.forEach { cat ->
                        val selected = draft.category == cat
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) cat.accentColor.copy(alpha = 0.22f) else ObsidianBase)
                                .border(1.dp, if (selected) cat.accentColor else ObsidianBorder, RoundedCornerShape(10.dp))
                                .clickable { viewModel.updateEditorDraft { it.copy(category = cat) } }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = cat.short(uiState.language),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) cat.accentColor else TextSecondary
                            )
                        }
                    }
                }

                // Entrainment Mode Chips
                Text(s.editorMode, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EntrainmentMode.entries.forEach { mode ->
                        val selected = draft.mode == mode
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) AccentPrimary.copy(alpha = 0.22f) else ObsidianBase)
                                .border(1.dp, if (selected) AccentPrimary else ObsidianBorder, RoundedCornerShape(10.dp))
                                .clickable { viewModel.updateEditorDraft { it.copy(mode = mode) } }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = mode.short(uiState.language),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) AccentPrimary else TextSecondary
                            )
                        }
                    }
                }

                // Default Ambient Sound Chips
                Text(s.editorDefaultAmbient, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DefaultAmbientSound.entries.forEach { amb ->
                        val selected = draft.defaultAmbientSound == amb
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) AccentSecondary.copy(alpha = 0.24f) else ObsidianBase)
                                .border(1.dp, if (selected) AccentSecondary else ObsidianBorder, RoundedCornerShape(10.dp))
                                .clickable { viewModel.updateEditorDraft { it.copy(defaultAmbientSound = amb) } }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = amb.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selected) Color.White else TextSecondary
                            )
                        }
                    }
                }

                // Default Crossfade Slider
                val cfLabel = when {
                    draft.defaultCrossfade < -0.15f -> "${s.editorMoreTone} (${((-draft.defaultCrossfade) * 100).roundToInt()}%)"
                    draft.defaultCrossfade > 0.15f -> "${s.editorMoreAmbient} (${(draft.defaultCrossfade * 100).roundToInt()}%)"
                    else -> s.editorBalance5050
                }
                EditorSliderRow(
                    label = s.editorDefaultCrossfade,
                    valueText = cfLabel,
                    value = draft.defaultCrossfade,
                    range = -1f..1f,
                    accent = AccentSecondary,
                    onChange = { v ->
                        val snapped = if (kotlin.math.abs(v) < 0.05f) 0f else v
                        viewModel.updateEditorDraft { it.copy(defaultCrossfade = snapped) }
                    }
                )
            }
        }

        // 7. Save & Save+Play Action Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.saveEditorProgram(andPlay = false) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("editor_save_button")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.editorSave, style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = { viewModel.saveEditorProgram(andPlay = true) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentPrimary,
                        contentColor = ObsidianBase
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(52.dp)
                        .testTag("editor_save_and_play_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = s.editorSaveAndStart,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // Import JSON Dialog
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = ObsidianCardElevated,
            title = { Text(s.editorImportTitle, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            importDraftFileLauncher.launch(
                                arrayOf("application/json", "text/plain", "*/*")
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentPrimary,
                            contentColor = ObsidianBase
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("editor_import_file_button")
                    ) {
                        Icon(Icons.Filled.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.jsonImportChooseFile, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = s.jsonImportOrPaste,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = importJsonInput,
                        onValueChange = { importJsonInput = it },
                        placeholder = { Text(s.editorPasteJson, color = TextMuted) },
                        minLines = 4,
                        maxLines = 8,
                        colors = editorFieldColors(AccentPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_import_json_input")
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.importProgramFromJson(importJsonInput)
                        importJsonInput = ""
                        showImportDialog = false
                    },
                    modifier = Modifier.testTag("editor_import_confirm_button")
                ) {
                    Text(s.editorImportAction, color = AccentPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text(s.editorCancel, color = TextSecondary)
                }
            }
        )
    }

    // Export JSON Dialog (Save .json via File Manager, Share .json via FileProvider, + Clipboard Preview)
    showExportDialog?.let { json ->
        AlertDialog(
            onDismissRequest = { showExportDialog = null },
            containerColor = ObsidianCardElevated,
            title = { Text(s.jsonExportDialogTitle, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = s.jsonExportDialogHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Button(
                        onClick = {
                            showExportDialog = null
                            saveDraftFileLauncher.launch(viewModel.suggestedDraftJsonFileName())
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentPrimary,
                            contentColor = ObsidianBase
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("editor_save_json_file_button")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.jsonSaveFileAction, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            showExportDialog = null
                            shareDraftJsonFile()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("editor_share_json_file_button")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, tint = AccentSecondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.jsonShareFileAction, color = TextPrimary)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianBase)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = json.take(320) + if (json.length > 320) "\n…" else "",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = AccentPrimary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showExportDialog = null }
                ) {
                    Text(s.editorClose, color = AccentPrimary)
                }
            }
        )
    }
}

@Composable
private fun EditorToolbarIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    cd: String,
    onClick: () -> Unit,
    tag: String
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianCard)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = cd, tint = TextSecondary, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun TinyStageBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    cd: String,
    tint: Color = TextSecondary,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(ObsidianCard)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = cd, tint = tint, modifier = Modifier.size(15.dp))
    }
}

@Composable
private fun EditorSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Text(
                text = valueText,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = accent
            )
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = ObsidianBorder
            )
        )
    }
}

@Composable
private fun editorFieldColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accent,
    unfocusedBorderColor = ObsidianBorder,
    focusedContainerColor = ObsidianBase,
    unfocusedContainerColor = ObsidianBase,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = accent,
    unfocusedLabelColor = TextMuted
)
