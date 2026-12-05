package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.example.audio.BrainwavePresetsV2
import com.example.audio.ExecutiveLeadershipPresets
import com.example.model.Lang
import com.example.model.LunarSightCatalog
import com.example.model.BrainwavePreset
import com.example.model.FrequencyPreset
import com.example.model.PresetCategory
import com.example.model.ProgramCategory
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
import com.example.viewmodel.AppTab
import com.example.viewmodel.LibrarySubMode
import com.example.viewmodel.NeuroWaveUiState
import com.example.viewmodel.NeuroWaveViewModel
import com.example.model.Strings

@Composable
fun PresetsLibraryScreen(
    uiState: NeuroWaveUiState,
    viewModel: NeuroWaveViewModel,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val s = Strings.of(uiState.language)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var exportedProgram by remember { mutableStateOf<Pair<BrainwavePreset, String>?>(null) }
    var showExportOwnDialog by remember { mutableStateOf(false) }
    var pendingSaveProgram by remember { mutableStateOf<BrainwavePreset?>(null) }
    var pendingSaveCustomBundle by remember { mutableStateOf(false) }

    val importJsonFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importProgramsFromUri(uri, loadSingleIntoEditor = false)
        }
    }

    val saveJsonFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val target = pendingSaveProgram
            if (pendingSaveCustomBundle) {
                viewModel.exportCustomProgramsToUri(uri)
            } else if (target != null) {
                viewModel.exportProgramToUri(target, uri)
            }
        }
        pendingSaveProgram = null
        pendingSaveCustomBundle = false
    }

    fun shareJsonFile(file: java.io.File) {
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
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Sub-Mode Switcher (Programme vs LunarSight Explorer)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "PRESET-BIBLIOTHEK",
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentPrimary,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = when (uiState.librarySubMode) {
                                LibrarySubMode.PROGRAMS ->
                                    "${uiState.allPrograms.size} ${s.programsSuffix}"
                                LibrarySubMode.EXPLORER ->
                                    "${LunarSightCatalog.presets.size} ${if (s.isEnglish) "single frequencies" else "Einzelfrequenzen"}"
                                LibrarySubMode.PACKS ->
                                    "${BrainwavePresetsV2.ALL.size + ExecutiveLeadershipPresets.ALL.size} ${s.packsTitleSuffix}"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }

                    // Quick s.newProgramAction Button
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(AccentSecondary.copy(alpha = 0.22f))
                            .border(1.dp, AccentSecondary, RoundedCornerShape(12.dp))
                            .clickable {
                                viewModel.resetEditorDraft()
                                viewModel.selectTab(AppTab.EDITOR)
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("presets_create_new_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = s.newProgramTitle,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = s.newProgramShort,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                                    }

                    // Datei-Transfer-Leiste: JSON importieren, Eigene als JSON & ZIP Batch-Export
                    val customCountHeader = uiState.allPrograms.count { it.isCustom }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LibraryTransferChip(
                            icon = Icons.Filled.FileOpen,
                            label = s.jsonImportFileAction,
                            accent = AccentPrimary,
                            onClick = {
                                importJsonFileLauncher.launch(
                                    arrayOf("application/json", "text/plain", "*/*")
                                )
                            },
                            tag = "presets_import_json_button"
                        )
                        LibraryTransferChip(
                            icon = Icons.Filled.SaveAlt,
                            label = if (customCountHeader > 0) "${s.jsonExportOwnAction} ($customCountHeader)" else s.jsonExportOwnAction,
                            accent = AccentSecondary,
                            onClick = { showExportOwnDialog = true },
                            tag = "presets_export_custom_json_button"
                        )
                        LibraryTransferChip(
                            icon = Icons.Filled.Share,
                            label = if (customCountHeader > 0) "${s.zipExportOwnAction} ($customCountHeader)" else s.zipExportOwnAction,
                            accent = TextSecondary,
                            onClick = {
                                scope.launch {
                                    viewModel.exportOwnProgramsAsZip()
                                        .onSuccess { file ->
                                            val uri = FileProvider.getUriForFile(
                                                context,
                                                "${context.packageName}.fileprovider",
                                                file
                                            )
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "application/zip"
                                                putExtra(Intent.EXTRA_STREAM, uri)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(Intent.createChooser(intent, s.zipExportOwnAction))
                                        }
                                        .onFailure {
                                            Toast.makeText(context, s.jsonNoOwnToExport, Toast.LENGTH_LONG).show()
                                        }
                                }
                            },
                            tag = "presets_export_zip_button"
                        )
                    }

                                    // Segmented Sub-Tab Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianCard)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SubModeButton(
                                            label = s.tabPrograms,
                                            selected = uiState.librarySubMode == LibrarySubMode.PROGRAMS,
                                            onClick = { viewModel.setLibrarySubMode(LibrarySubMode.PROGRAMS) },
                                            modifier = Modifier.weight(1f).testTag("library_tab_programs")
                                        )
                                        SubModeButton(
                                            label = s.tabLunarSight,
                                            selected = uiState.librarySubMode == LibrarySubMode.EXPLORER,
                                            onClick = { viewModel.setLibrarySubMode(LibrarySubMode.EXPLORER) },
                                            modifier = Modifier.weight(1f).testTag("library_tab_explorer")
                                        )
                                        SubModeButton(
                                            label = s.tabPacks,
                                            selected = uiState.librarySubMode == LibrarySubMode.PACKS,
                                            onClick = { viewModel.setLibrarySubMode(LibrarySubMode.PACKS) },
                                            modifier = Modifier.weight(1f).testTag("library_tab_packs")
                                        )
                                    }
            }
        }

        if (uiState.librarySubMode == LibrarySubMode.PACKS) {
                    item { PresetPacksContent(viewModel) }
                } else if (uiState.librarySubMode == LibrarySubMode.PROGRAMS) {
                            // Search & 6 Category Chips for BrainwavePresets
                            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = uiState.programSearchQuery,
                        onValueChange = viewModel::setProgramSearchQuery,
                        placeholder = { Text(s.searchProgramsHint, color = TextMuted) },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentPrimary,
                            unfocusedBorderColor = ObsidianBorder,
                            focusedContainerColor = ObsidianCard,
                            unfocusedContainerColor = ObsidianCard,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("program_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryFilterPill(
                            label = "${s.filterAll} (${uiState.allPrograms.size})",
                            selected = uiState.selectedProgramCategory == null && !uiState.showOnlyCustomPrograms,
                            accent = AccentPrimary,
                            onClick = { viewModel.selectProgramCategory(null, false) },
                            tag = "prog_cat_all"
                        )
                        val customCount = uiState.allPrograms.count { it.isCustom }
                        CategoryFilterPill(
                            label = "${s.filterOwn} ($customCount)",
                            selected = uiState.showOnlyCustomPrograms,
                            accent = AccentSecondary,
                            onClick = { viewModel.selectProgramCategory(null, true) },
                            tag = "prog_cat_custom"
                        )
                        ProgramCategory.entries.forEach { cat ->
                            CategoryFilterPill(
                                label = cat.short(uiState.language),
                                selected = uiState.selectedProgramCategory == cat && !uiState.showOnlyCustomPrograms,
                                accent = cat.accentColor,
                                onClick = { viewModel.selectProgramCategory(cat, false) },
                                tag = "prog_cat_${cat.name.lowercase()}"
                            )
                        }
                    }
                }
            }

            if (uiState.filteredPrograms.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(ObsidianCard)
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (uiState.showOnlyCustomPrograms) {
                                s.noOwnPrograms
                            } else {
                                s.noSearchResults
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                items(uiState.filteredPrograms, key = { it.id }) { program ->
                    BrainwaveProgramCard(
                        program = program,
                        lang = uiState.language,
                        isActive = uiState.activeProgram?.id == program.id,
                        onPlay = { viewModel.applyBrainwaveProgram(program, autoPlay = true) },
                        onEdit = { viewModel.loadProgramIntoEditor(program) },
                        onDuplicate = { viewModel.duplicateProgramIntoEditor(program) },
                        onExport = {
                            val json = viewModel.exportProgramJson(program)
                            exportedProgram = program to json
                        },
                        onDelete = if (program.isCustom) {
                            { viewModel.deleteCustomProgram(program.id) }
                        } else null
                    )
                }
            }

            // Direct Explorer Card at the bottom of Mood/All (per spec)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(ObsidianCardElevated)
                        .border(1.dp, AccentPrimary.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                        .clickable { viewModel.setLibrarySubMode(LibrarySubMode.EXPLORER) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FREQUENZ-EXPLORER (LUNARSIGHT)",
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentPrimary
                        )
                        Text(
                            text = "Direktzugriff auf 35+ Einzelfrequenzen (Delta bis Gamma, Schumann & Solfeggio)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = s.explorerOpen,
                        style = MaterialTheme.typography.labelLarge,
                        color = AccentPrimary
                    )
                }
            }
        } else {
            // --- LUNARSIGHT FREQUENCY EXPLORER SUB-MODE ---
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = uiState.explorerSearchQuery,
                        onValueChange = viewModel::setExplorerSearchQuery,
                        placeholder = { Text(s.searchExplorerHint, color = TextMuted) },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentPrimary,
                            unfocusedBorderColor = ObsidianBorder,
                            focusedContainerColor = ObsidianCard,
                            unfocusedContainerColor = ObsidianCard,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("explorer_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PresetCategory.entries.forEach { cat ->
                            CategoryFilterPill(
                                label = cat.label,
                                selected = uiState.selectedExplorerCategory == cat,
                                accent = AccentPrimary,
                                onClick = { viewModel.setExplorerCategory(cat) },
                                tag = "explorer_cat_${cat.name.lowercase()}"
                            )
                        }
                    }
                }
            }

            items(uiState.filteredExplorerPresets, key = { it.id }) { freq ->
                SingleFrequencyCard(
                    lang = uiState.language,
                    preset = freq,
                    isFavorite = freq.id in uiState.favoriteIds,
                    onApply = { viewModel.applySingleFrequencyPreset(freq, autoPlay = true) },
                    onToggleFavorite = { viewModel.toggleFavorite(freq.id) }
                )
            }
        }
    }

    // Per-Program JSON Export Dialog (Save .json via File Manager, Share .json via FileProvider, or Copy)
    exportedProgram?.let { (program, json) ->
        AlertDialog(
            onDismissRequest = { exportedProgram = null },
            containerColor = ObsidianCardElevated,
            title = {
                Text(
                    text = "${s.jsonExportDialogTitle}: ${program.name(uiState.language)}",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = s.jsonExportDialogHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Button(
                        onClick = {
                            pendingSaveCustomBundle = false
                            pendingSaveProgram = program
                            exportedProgram = null
                            saveJsonFileLauncher.launch(viewModel.suggestedJsonFileName(program))
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentPrimary,
                            contentColor = ObsidianBase
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("preset_save_json_file_button")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.jsonSaveFileAction, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            val file = viewModel.createShareableJsonFile(program).getOrNull()
                            exportedProgram = null
                            if (file != null) shareJsonFile(file)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("preset_share_json_file_button")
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
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText(program.name, json))
                        exportedProgram = null
                    },
                    modifier = Modifier.testTag("preset_copy_json_button")
                ) {
                    Text(s.jsonCopyClipboardAction, color = AccentPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { exportedProgram = null }) {
                    Text(s.done, color = TextSecondary)
                }
            }
        )
    }

    // Export All Custom Presets as JSON File Dialog
    if (showExportOwnDialog) {
        val customPresets = uiState.allPrograms.filter { it.isCustom }
        AlertDialog(
            onDismissRequest = { showExportOwnDialog = false },
            containerColor = ObsidianCardElevated,
            title = { Text(s.jsonExportOwnTitle, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (customPresets.isEmpty()) {
                        Text(
                            text = s.jsonNoOwnToExport,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    } else {
                        Text(
                            text = "${s.jsonExportOwnMessage} (${customPresets.size})",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Button(
                            onClick = {
                                pendingSaveProgram = null
                                pendingSaveCustomBundle = true
                                showExportOwnDialog = false
                                saveJsonFileLauncher.launch(viewModel.suggestedJsonFileName(null))
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentPrimary,
                                contentColor = ObsidianBase
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("custom_save_json_file_button")
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.jsonSaveFileAction, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val file = viewModel.createShareableCustomPresetsJsonFile().getOrNull()
                                showExportOwnDialog = false
                                if (file != null) shareJsonFile(file)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("custom_share_json_file_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, tint = AccentSecondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.jsonShareFileAction, color = TextPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExportOwnDialog = false }) {
                    Text(s.done, color = AccentPrimary)
                }
            }
        )
    }
}

@Composable
private fun LibraryTransferChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianCard)
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun SubModeButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) AccentPrimary.copy(alpha = 0.22f) else Color.Transparent)
            .border(
                1.dp,
                if (selected) AccentPrimary.copy(alpha = 0.7f) else Color.Transparent,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) AccentPrimary else TextSecondary,
            maxLines = 2,
            softWrap = true,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CategoryFilterPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    tag: String
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else ObsidianCard)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else ObsidianBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(tag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) accent else TextSecondary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun BrainwaveProgramCard(
    program: BrainwavePreset,
    lang: Lang,
    isActive: Boolean,
    onPlay: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onExport: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val s = Strings.of(lang)
    val accent = program.category.accentColor
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(if (isActive) ObsidianCardElevated else ObsidianCard)
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) accent else ObsidianBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(accent.copy(alpha = 0.18f))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = program.category.short(lang).uppercase(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accent
                        )
                    }
                    if (program.isCustom) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AccentSecondary.copy(alpha = 0.25f))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "EIGENES",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                                color = Color.White
                            )
                        }
                    }
                    Text(
                        text = "${program.totalDurationMinutes} Min · ${program.stages.size} Phasen",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }

                Text(
                    text = program.name(lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = program.description(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Instant Play Button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent)
                    .clickable(onClick = onPlay)
                    .testTag("play_program_${program.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "${program.name} starten",
                    tint = ObsidianBase,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        // Compact Frequency Trajectory Curve Preview
        ProgramCurveCanvas(
            lang = lang,
            stages = program.stages,
            height = 66.dp,
            showLegend = false
        )

        // Footer Telemetry & Action Icons (Edit, Duplicate, Export, Delete)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${program.frequencySummary} · ${program.mode.shortName} · ${program.defaultAmbientSound.displayName}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                MiniActionIcon(Icons.Filled.Edit, s.actionEdit, onEdit)
                MiniActionIcon(Icons.Filled.ContentCopy, s.actionDuplicate, onDuplicate)
                MiniActionIcon(Icons.Filled.Share, s.actionExportJson, onExport)
                if (onDelete != null) {
                    MiniActionIcon(Icons.Filled.DeleteOutline, s.actionDelete, onDelete, tint = DangerRed)
                }
            }
        }
    }
}

@Composable
private fun MiniActionIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    cd: String,
    onClick: () -> Unit,
    tint: Color = TextSecondary
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(ObsidianBase)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = cd,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun SingleFrequencyCard(
    lang: Lang,
    preset: FrequencyPreset,
    isFavorite: Boolean,
    onApply: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val s = Strings.of(lang)
    val accent = preset.band.color
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianCard)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onApply)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hz Badge
        Column(
            modifier = Modifier
                .width(74.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accent.copy(alpha = 0.14f))
                .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = String.format(s.locale, "%.2f", preset.beatHz),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Text(
                text = "Hz ${preset.band.displayName}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = TextPrimary
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = preset.name,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = preset.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${preset.sourceRef} · Träger ${preset.recommendedCarrierHz.toInt()} Hz · ${preset.recommendedMode.shortName}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                color = TextMuted
            )
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(onClick = onToggleFavorite),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = if (isFavorite) s.favoriteRemove else s.favoriteAdd,
                tint = if (isFavorite) Color(0xFFFF5E99) else TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
