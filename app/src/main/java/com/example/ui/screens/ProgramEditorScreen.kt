package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.audio.DarkSpaceDroneV5
import com.example.audio.DivineSphereV6
import com.example.audio.EnginePlaybackStatus
import com.example.model.BrainwaveBand
import com.example.model.DefaultAmbientSound
import com.example.model.EntrainmentMode
import com.example.model.OscilloscopeSnapshot
import com.example.model.ProgramCategory
import com.example.model.Strings
import com.example.ui.components.OscilloscopeDeck
import com.example.ui.components.ProgramCurveCanvas
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.AccentSecondary
import com.example.ui.theme.BandGammaColor
import com.example.ui.theme.DangerRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.EditorTemplate
import com.example.viewmodel.NeuroWaveUiState
import com.example.viewmodel.NeuroWaveViewModel
import kotlin.math.roundToInt

private val BEAT_QUICK_CHIPS = listOf(
    "ε 0.3" to 0.3f,
    "Δ 2.5" to 2.5f,
    "θ 6.0" to 6.0f,
    "7.83" to 7.83f,
    "α 10" to 10.0f,
    "SMR 14" to 14.0f,
    "β 18" to 18.0f,
    "γ 40" to 40.0f
)

private val CARRIER_QUICK_CHIPS = listOf(
    "136.1" to 136.1f,
    "174" to 174f,
    "256" to 256f,
    "396" to 396f,
    "432" to 432f,
    "528" to 528f,
    "639" to 639f,
    "741" to 741f,
    "852" to 852f,
    "963" to 963f
)

private val DURATION_QUICK_CHIPS = listOf(
    "5m" to 5f,
    "10m" to 10f,
    "15m" to 15f,
    "20m" to 20f,
    "30m" to 30f
)

private fun beatStepFor(hz: Float): Float = when {
    hz < 4.0f -> 0.1f
    hz < 30.0f -> 0.5f
    else -> 1.0f
}

private fun roundBeat(hz: Float): Float = (hz.coerceIn(0.1f, 100f) * 10f).roundToInt() / 10f
private fun roundCarrier(hz: Float): Float = (hz.coerceIn(40f, 963f) * 10f).roundToInt() / 10f

/**
 * Interactive „Programm-Studio“ Editor Screen:
 * Visual multi-stage BrainwavePreset builder with full 0.1–100 Hz beat & 40–963 Hz carrier ranges,
 * tappable frequency curve canvas, undo history, quick-start templates, smooth stage linking,
 * stage duplication, Vol. 5/6 sphere pickers, real-time live preview (incl. 40 Hz gamma overlay),
 * JSON file/clipboard transfer, and Save / Save as Copy / Save & Start.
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
    val isPreviewPlaying = uiState.isEditorPreviewActive && playbackStatus.isPlaying
    val isEditingExisting = draft.editingId != null
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var showImportDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf<String?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showDivineSphereDialog by remember { mutableStateOf(false) }
    var showDroneSphereDialog by remember { mutableStateOf(false) }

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

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Header with Draft Status Badge + Undo / Import / Export / Reset
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = s.editorKicker,
                                style = MaterialTheme.typography.labelMedium,
                                color = AccentPrimary
                            )
                            val badgeColor = if (isEditingExisting) AccentSecondary else AccentPrimary
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(badgeColor.copy(alpha = 0.16f))
                                    .border(1.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isEditingExisting) s.editorEditingBadge else s.editorNewDraftBadge,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeColor
                                )
                            }
                        }
                        Text(
                            text = if (isEditingExisting) s.editorEditingExisting else s.editorNewProgram,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        EditorToolbarIcon(
                            icon = Icons.AutoMirrored.Filled.Undo,
                            cd = s.editorUndo,
                            enabled = uiState.editorCanUndo,
                            tint = AccentPrimary,
                            onClick = { viewModel.undoEditorChange() },
                            tag = "editor_undo_button"
                        )
                        EditorToolbarIcon(
                            icon = Icons.Filled.FileOpen,
                            cd = s.editorImportJson,
                            onClick = { showImportDialog = true },
                            tag = "editor_import_json_button"
                        )
                        EditorToolbarIcon(
                            icon = Icons.Filled.Share,
                            cd = s.editorExportJson,
                            onClick = {
                                val json = viewModel.exportCurrentDraftJson()
                                clipboard.setText(AnnotatedString(json))
                                showExportDialog = json
                            },
                            tag = "editor_export_json_button"
                        )
                        EditorToolbarIcon(
                            icon = Icons.Filled.Refresh,
                            cd = s.editorResetDraft,
                            onClick = { showResetDialog = true },
                            tag = "editor_reset_button"
                        )
                    }
                }
            }

            // 2. Quick-Start Templates Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = s.editorTemplatesKicker,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EditorTemplate.entries.forEach { tpl ->
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianCard)
                                    .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                                    .clickable { viewModel.applyEditorTemplate(tpl) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("editor_template_${tpl.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tpl.label(uiState.language),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 3. Interactive Tappable Frequency Curve Canvas
            item {
                ProgramCurveCanvas(
                    lang = uiState.language,
                    stages = draft.stages,
                    selectedStageIndex = draft.selectedStageIndex,
                    height = 160.dp,
                    showLegend = true,
                    onSelectStage = { idx ->
                        viewModel.updateEditorDraft { it.copy(selectedStageIndex = idx) }
                    }
                )
            }

            // 4. Stage Timeline Card (Add / Smooth-Link / Duplicate / Move / Delete)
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
                                text = s.editorTimeline,
                                style = MaterialTheme.typography.labelMedium,
                                color = AccentPrimary
                            )
                            Text(
                                text = s.stageCount(draft.totalMinutes, draft.stages.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (draft.stages.size >= 2) {
                                Row(
                                    modifier = Modifier
                                        .heightIn(min = 42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AccentSecondary.copy(alpha = 0.14f))
                                        .border(1.dp, AccentSecondary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                        .clickable { viewModel.smoothLinkEditorStages() }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                        .testTag("editor_smooth_link_button"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.AutoFixHigh,
                                        contentDescription = s.editorSmoothLink,
                                        tint = AccentSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = s.editorSmoothLink,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AccentSecondary
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AccentPrimary.copy(alpha = 0.16f))
                                    .border(1.dp, AccentPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .clickable { viewModel.addEditorStage() }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("editor_add_stage_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Add,
                                    contentDescription = s.editorAddPhase,
                                    tint = AccentPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = s.editorPhase,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentPrimary
                                )
                            }
                        }
                    }

                    draft.stages.forEachIndexed { idx, stage ->
                        val isSelected = idx == draft.selectedStageIndex
                        val band = stage.primaryBand
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) band.color.copy(alpha = 0.14f) else ObsidianBase
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) band.color else ObsidianBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    viewModel.updateEditorDraft { it.copy(selectedStageIndex = idx) }
                                }
                                .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
                                .testTag("editor_stage_item_$idx"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(band.color.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = band.color
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = stage.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (stage.gammaPulseOverlay) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(BandGammaColor.copy(alpha = 0.2f))
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "+40γ",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BandGammaColor
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = s.stageRow(
                                        minutes = stage.durationMinutes,
                                        range = stage.formattedRange(),
                                        carrier = stage.carrierHz.roundToInt()
                                    ),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = TextSecondary
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                                StageActionIcon(
                                    icon = Icons.Filled.ContentCopy,
                                    cd = s.editorDuplicatePhase,
                                    tint = AccentPrimary,
                                    onClick = { viewModel.duplicateEditorStage(idx) }
                                )
                                StageActionIcon(
                                    icon = Icons.Filled.ArrowUpward,
                                    cd = s.editorMoveUp,
                                    enabled = idx > 0,
                                    onClick = { viewModel.moveEditorStage(idx, -1) }
                                )
                                StageActionIcon(
                                    icon = Icons.Filled.ArrowDownward,
                                    cd = s.editorMoveDown,
                                    enabled = idx < draft.stages.lastIndex,
                                    onClick = { viewModel.moveEditorStage(idx, 1) }
                                )
                                if (draft.stages.size > 1) {
                                    StageActionIcon(
                                        icon = Icons.Filled.Delete,
                                        cd = s.editorDeletePhase,
                                        tint = DangerRed,
                                        onClick = { viewModel.deleteEditorStage(idx) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Selected Stage Inspector Card
            if (selectedStage != null) {
                item {
                    val idx = draft.selectedStageIndex
                    val isoRelevant = draft.mode == EntrainmentMode.ISOCHRONIC || draft.mode == EntrainmentMode.HYBRID
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(ObsidianCard)
                            .border(1.dp, stageBand.color.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${s.editorPhase.uppercase()} ${idx + 1} ${s.editorEditPhase}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = stageBand.color
                                )
                                Text(
                                    text = "${stageBand.displayName} · ${selectedStage.formattedRange()}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    color = TextPrimary
                                )
                            }
                            val previewBg = if (isPreviewPlaying) DangerRed.copy(alpha = 0.18f) else stageBand.color.copy(alpha = 0.2f)
                            val previewFg = if (isPreviewPlaying) DangerRed else stageBand.color
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(previewBg)
                                    .border(1.dp, previewFg, RoundedCornerShape(12.dp))
                                    .clickable { viewModel.previewSelectedEditorStage() }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("editor_live_preview_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPreviewPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                    contentDescription = if (isPreviewPlaying) s.editorStopPreview else s.editorPreviewPhase,
                                    tint = previewFg,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isPreviewPlaying) s.editorStopPreview else s.editorLivePreview,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = previewFg
                                )
                            }
                        }

                        OutlinedTextField(
                            value = selectedStage.label,
                            onValueChange = { txt ->
                                viewModel.updateEditorStage(idx) { it.copy(label = txt) }
                            },
                            label = { Text(s.editorPhaseName) },
                            singleLine = true,
                            colors = editorFieldColors(stageBand.color),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Duration 1..60 min + quick chips
                        PrecisionSliderControl(
                            label = s.editorDuration,
                            valueText = "${selectedStage.durationMinutes} ${s.unitMinutesLong}",
                            value = selectedStage.durationMinutes.toFloat(),
                            range = 1f..60f,
                            accent = AccentPrimary,
                            stepMinusCd = s.editorStepMinus,
                            stepPlusCd = s.editorStepPlus,
                            onStepMinus = {
                                viewModel.updateEditorStage(idx, recordUndo = true) {
                                    it.copy(durationMinutes = (it.durationMinutes - 1).coerceIn(1, 60))
                                }
                            },
                            onStepPlus = {
                                viewModel.updateEditorStage(idx, recordUndo = true) {
                                    it.copy(durationMinutes = (it.durationMinutes + 1).coerceIn(1, 60))
                                }
                            },
                            onChange = { v ->
                                viewModel.updateEditorStage(idx) { it.copy(durationMinutes = v.roundToInt().coerceIn(1, 60)) }
                            },
                            quickChips = DURATION_QUICK_CHIPS,
                            onQuickChipClick = { v ->
                                viewModel.updateEditorStage(idx, recordUndo = true) {
                                    it.copy(durationMinutes = v.roundToInt().coerceIn(1, 60))
                                }
                            }
                        )

                        // Start Beat Hz (full 0.1 .. 100.0 Hz) + Brainwave Quick-Presets
                        val startBand = BrainwaveBand.fromBeatHz(selectedStage.startBeatHz)
                        PrecisionSliderControl(
                            label = s.editorStartFreq,
                            valueText = "${String.format(s.locale, "%.1f", selectedStage.startBeatHz)} ${s.unitHz} (${startBand.displayName})",
                            value = selectedStage.startBeatHz,
                            range = 0.1f..100f,
                            accent = startBand.color,
                            stepMinusCd = s.editorStepMinus,
                            stepPlusCd = s.editorStepPlus,
                            onStepMinus = {
                                val step = beatStepFor(selectedStage.startBeatHz)
                                viewModel.updateEditorStage(idx, recordUndo = true) {
                                    it.copy(startBeatHz = roundBeat(it.startBeatHz - step))
                                }
                            },
                            onStepPlus = {
                                val step = beatStepFor(selectedStage.startBeatHz)
                                viewModel.updateEditorStage(idx, recordUndo = true) {
                                    it.copy(startBeatHz = roundBeat(it.startBeatHz + step))
                                }
                            },
                            onChange = { v ->
                                viewModel.updateEditorStage(idx) { it.copy(startBeatHz = roundBeat(v)) }
                            },
                            quickChips = BEAT_QUICK_CHIPS,
                            onQuickChipClick = { v ->
                                viewModel.updateEditorStage(idx, recordUndo = true) {
                                    it.copy(startBeatHz = v)
                                }
                            }
                        )

                        // Target Beat Hz (full 0.1 .. 100.0 Hz) + "= Start (Hold)" action
                        val endBand = BrainwaveBand.fromBeatHz(selectedStage.endBeatHz)
                        PrecisionSliderControl(
                            label = s.editorTargetFreq,
                            valueText = "${String.format(s.locale, "%.1f", selectedStage.endBeatHz)} ${s.unitHz} (${endBand.displayName})",
                            value = selectedStage.endBeatHz,
                            range = 0.1f..100f,
                            accent = endBand.color,
                            stepMinusCd = s.editorStepMinus,
                            stepPlusCd = s.editorStepPlus,
                            onStepMinus = {
                                val step = beatStepFor(selectedStage.endBeatHz)
                                viewModel.updateEditorStage(idx, recordUndo = true) {
                                    it.copy(endBeatHz = roundBeat(it.endBeatHz - step))
                                }
                            },
                            onStepPlus = {
                                val step = beatStepFor(selectedStage.endBeatHz)
                                viewModel.updateEditorStage(idx, recordUndo = true) {
                                    it.copy(endBeatHz = roundBeat(it.endBeatHz + step))
                                }
                            },
                            onChange = { v ->
                                viewModel.updateEditorStage(idx) { it.copy(endBeatHz = roundBeat(v)) }
                            },
                            trailingAction = {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ObsidianBase)
                                        .border(1.dp, ObsidianBorder, RoundedCornerShape(8.dp))
                                        .clickable {
                                            viewModel.updateEditorStage(idx, recordUndo = true) {
                                                it.copy(endBeatHz = it.startBeatHz)
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("editor_hold_flat_button")
                                ) {
                                    Text(
                                        text = s.editorHoldFlat,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = AccentPrimary
                                    )
                                }
                            },
                            quickChips = BEAT_QUICK_CHIPS,
                            onQuickChipClick = { v ->
                                viewModel.updateEditorStage(idx, recordUndo = true) {
                                    it.copy(endBeatHz = v)
                                }
                            }
                        )

                        // Carrier Hz (full 40 .. 963 Hz) + Solfeggio/OM Quick Chips
                        PrecisionSliderControl(
                            label = s.editorCarrierFreq,
                            valueText = "${String.format(s.locale, "%.1f", selectedStage.carrierHz)} ${s.unitHz}",
                            value = selectedStage.carrierHz,
                            range = 40f..963f,
                            accent = AccentSecondary,
                            stepMinusCd = s.editorStepMinus,
                            stepPlusCd = s.editorStepPlus,
                            onStepMinus = {
                                viewModel.updateEditorStage(idx, recordUndo = true) {
                                    it.copy(carrierHz = roundCarrier(it.carrierHz - 5f))
                                }
                            },
                            onStepPlus = {
                                viewModel.updateEditorStage(idx, recordUndo = true) {
                                    it.copy(carrierHz = roundCarrier(it.carrierHz + 5f))
                                }
                            },
                            onChange = { v ->
                                viewModel.updateEditorStage(idx) { it.copy(carrierHz = v.roundToInt().toFloat().coerceIn(40f, 963f)) }
                            },
                            quickChips = CARRIER_QUICK_CHIPS,
                            onQuickChipClick = { v ->
                                viewModel.updateEditorStage(idx, recordUndo = true) {
                                    it.copy(carrierHz = v)
                                }
                            }
                        )

                        // Isochronic Duty Cycle (20% .. 80%)
                        PrecisionSliderControl(
                            label = if (isoRelevant) s.editorDutyCycle else "${s.editorDutyCycle} · ${s.editorIsoOnlyHint}",
                            valueText = "${(selectedStage.isochronicDutyCycle * 100).roundToInt()}%",
                            value = selectedStage.isochronicDutyCycle,
                            range = 0.2f..0.8f,
                            accent = if (isoRelevant) AccentPrimary else TextMuted,
                            stepMinusCd = s.editorStepMinus,
                            stepPlusCd = s.editorStepPlus,
                            onStepMinus = {
                                viewModel.updateEditorStage(idx, recordUndo = true) {
                                    it.copy(isochronicDutyCycle = (it.isochronicDutyCycle - 0.05f).coerceIn(0.2f, 0.8f))
                                }
                            },
                            onStepPlus = {
                                viewModel.updateEditorStage(idx, recordUndo = true) {
                                    it.copy(isochronicDutyCycle = (it.isochronicDutyCycle + 0.05f).coerceIn(0.2f, 0.8f))
                                }
                            },
                            onChange = { v ->
                                viewModel.updateEditorStage(idx) { it.copy(isochronicDutyCycle = v.coerceIn(0.2f, 0.8f)) }
                            }
                        )

                        // Optional 40 Hz Gamma Overlay Switch
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianBase)
                                .border(
                                    1.dp,
                                    if (selectedStage.gammaPulseOverlay) BandGammaColor.copy(alpha = 0.5f) else ObsidianBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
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
                                    viewModel.updateEditorStage(idx, recordUndo = true) {
                                        it.copy(gammaPulseOverlay = checked)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBase,
                                    checkedTrackColor = BandGammaColor
                                )
                            )
                        }
                    }
                }
            }

            // 6. Embedded Live Oscilloscope Preview
            item {
                OscilloscopeDeck(
                    lang = uiState.language,
                    snapshot = oscilloscope,
                    config = uiState.oscilloscopeConfig,
                    band = stageBand,
                    entrainmentMode = draft.mode,
                    carrierHz = selectedStage?.carrierHz ?: uiState.carrierHz,
                    beatHz = selectedStage?.startBeatHz ?: uiState.beatHz,
                    isochronicSoftness = uiState.isochronicSoftness,
                    isochronicDuty = selectedStage?.isochronicDutyCycle ?: uiState.isochronicDutyCycle,
                    isPlaying = playbackStatus.isPlaying,
                    onSelectMode = viewModel::setOscilloscopeMode,
                    onCycleZoom = viewModel::cycleOscilloscopeZoom,
                    onToggleTrace = viewModel::toggleScopeTrace
                )
            }

            // 7. Program Details, Localized Ambient, Vol. 5/6 Spheres & Crossfade
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(ObsidianCard)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp))
                        .padding(16.dp),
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
                        colors = editorFieldColors(AccentPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_program_name_input")
                    )

                    OutlinedTextField(
                        value = draft.description,
                        onValueChange = { txt -> viewModel.updateEditorDraft { it.copy(description = txt) } },
                        label = { Text(s.editorShortDescription) },
                        minLines = 2,
                        maxLines = 3,
                        colors = editorFieldColors(AccentPrimary),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Category selector (all 19 categories, localized)
                    Text(s.editorCategory, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProgramCategory.entries.forEach { cat ->
                            val selected = draft.category == cat
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) cat.accentColor.copy(alpha = 0.2f) else ObsidianBase)
                                    .border(1.dp, if (selected) cat.accentColor else ObsidianBorder, RoundedCornerShape(10.dp))
                                    .clickable {
                                        viewModel.updateEditorDraft(recordUndo = true) { it.copy(category = cat) }
                                    }
                                    .padding(horizontal = 11.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cat.short(uiState.language),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) cat.accentColor else TextSecondary
                                )
                            }
                        }
                    }

                    // Entrainment Mode selector (all 5 modes, localized)
                    Text(s.editorMode, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EntrainmentMode.entries.forEach { mode ->
                            val selected = draft.mode == mode
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) AccentPrimary.copy(alpha = 0.18f) else ObsidianBase)
                                    .border(1.dp, if (selected) AccentPrimary else ObsidianBorder, RoundedCornerShape(10.dp))
                                    .clickable {
                                        viewModel.updateEditorDraft(recordUndo = true) { it.copy(mode = mode) }
                                    }
                                    .padding(horizontal = 11.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.short(uiState.language),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) AccentPrimary else TextSecondary
                                )
                            }
                        }
                    }

                    // Default Ambient Sound selector (all 18, localized DE/EN!)
                    Text(s.editorDefaultAmbient, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DefaultAmbientSound.entries.forEach { amb ->
                            val selected = draft.divineSphereIndex == 0 &&
                                draft.droneSphereIndex == 0 &&
                                draft.defaultAmbientSound == amb
                            val ambLabel = if (uiState.language.isEnglish) amb.displayNameEn else amb.displayName
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) AccentSecondary.copy(alpha = 0.2f) else ObsidianBase)
                                    .border(1.dp, if (selected) AccentSecondary else ObsidianBorder, RoundedCornerShape(10.dp))
                                    .clickable {
                                        viewModel.updateEditorDraft(recordUndo = true) {
                                            it.copy(
                                                defaultAmbientSound = amb,
                                                divineSphereIndex = 0,
                                                droneSphereIndex = 0
                                            )
                                        }
                                    }
                                    .padding(horizontal = 11.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ambLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) AccentSecondary else TextSecondary
                                )
                            }
                        }
                    }

                    // Optional Vol. 6 Divine Sphere (40 spheres)
                    val activeDivine = DivineSphereV6.fromOneBased(draft.divineSphereIndex)
                    SpherePickerRow(
                        label = s.editorDivineSphereLabel,
                        currentSelectionTitle = if (activeDivine != null) {
                            "#${draft.divineSphereIndex} · ${if (uiState.language.isEnglish) activeDivine.labelEn else activeDivine.labelDe}"
                        } else {
                            s.editorSphereNone
                        },
                        isActive = activeDivine != null,
                        accent = AccentSecondary,
                        onClick = { showDivineSphereDialog = true },
                        testTagName = "editor_divine_sphere_picker"
                    )

                    // Optional Vol. 5 Dark Space Drone (23 spheres)
                    val activeDrone = DarkSpaceDroneV5.fromOneBased(draft.droneSphereIndex)
                    SpherePickerRow(
                        label = s.editorDroneSphereLabel,
                        currentSelectionTitle = if (activeDrone != null) {
                            "#${draft.droneSphereIndex} · ${activeDrone.label(uiState.language.isEnglish)}"
                        } else {
                            s.editorSphereNone
                        },
                        isActive = activeDrone != null,
                        accent = AccentPrimary,
                        onClick = { showDroneSphereDialog = true },
                        testTagName = "editor_drone_sphere_picker"
                    )

                    // Default Crossfade slider (-1 .. +1)
                    val cfPct = (draft.defaultCrossfade * 100f).roundToInt()
                    val cfLabel = when {
                        cfPct < -10 -> "${s.editorMoreTone} ($cfPct%)"
                        cfPct > 10 -> "${s.editorMoreAmbient} (+$cfPct%)"
                        else -> s.editorBalance5050
                    }
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(s.editorDefaultCrossfade, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Text(
                                text = cfLabel,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AccentPrimary
                            )
                        }
                        Slider(
                            value = draft.defaultCrossfade,
                            onValueChange = { v -> viewModel.updateEditorDraft { it.copy(defaultCrossfade = v) } },
                            valueRange = -1f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = AccentPrimary,
                                activeTrackColor = AccentPrimary,
                                inactiveTrackColor = ObsidianBorder
                            )
                        )
                    }
                }
            }

            // 8. Primary Save / Save as Copy / Save & Start Action Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.saveEditorProgram(andPlay = false) },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("editor_save_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, tint = AccentPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.editorSave, color = TextPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }

                        if (isEditingExisting) {
                            OutlinedButton(
                                onClick = { viewModel.saveEditorProgram(andPlay = false, asNewCopy = true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag("editor_save_copy_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = AccentSecondary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.editorSaveAsCopy, color = TextPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                        }
                    }

                    Button(
                        onClick = { viewModel.saveEditorProgram(andPlay = true) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = ObsidianBase
                        ),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(listOf(AccentPrimary, AccentSecondary)))
                            .testTag("editor_save_and_play_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = s.editorSaveAndStart,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showImportDialog) {
        EditorImportJsonDialog(
            s = s,
            onChooseFile = {
                importDraftFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            },
            onImportText = { viewModel.importProgramFromJson(it) },
            onDismiss = { showImportDialog = false }
        )
    }

    showExportDialog?.let { json ->
        EditorExportJsonDialog(
            s = s,
            json = json,
            onSaveFile = {
                showExportDialog = null
                saveDraftFileLauncher.launch(viewModel.suggestedDraftJsonFileName())
            },
            onShareFile = {
                showExportDialog = null
                shareDraftJsonFile()
            },
            onDismiss = { showExportDialog = null }
        )
    }

    if (showResetDialog) {
        EditorResetConfirmDialog(
            s = s,
            onConfirm = { viewModel.resetEditorDraft() },
            onDismiss = { showResetDialog = false }
        )
    }

    if (showDivineSphereDialog) {
        DivineSpherePickerDialog(
            lang = uiState.language,
            selectedIndex = draft.divineSphereIndex,
            onSelect = { idx ->
                viewModel.updateEditorDraft(recordUndo = true) {
                    it.copy(
                        divineSphereIndex = idx,
                        droneSphereIndex = if (idx > 0) 0 else it.droneSphereIndex
                    )
                }
            },
            onDismiss = { showDivineSphereDialog = false }
        )
    }

    if (showDroneSphereDialog) {
        DroneSpherePickerDialog(
            lang = uiState.language,
            selectedIndex = draft.droneSphereIndex,
            onSelect = { idx ->
                viewModel.updateEditorDraft(recordUndo = true) {
                    it.copy(
                        droneSphereIndex = idx,
                        divineSphereIndex = if (idx > 0) 0 else it.divineSphereIndex
                    )
                }
            },
            onDismiss = { showDroneSphereDialog = false }
        )
    }
}
