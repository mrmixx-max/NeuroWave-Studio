package com.example.ui.screens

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.DarkSpaceDroneV5
import com.example.audio.DivineSphereV6
import com.example.model.Lang
import com.example.model.Strings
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
import kotlin.math.roundToInt

/**
 * Accessible 48dp-minimum toolbar button used in the Program Editor header.
 */
@Composable
internal fun EditorToolbarIcon(
    icon: ImageVector,
    cd: String,
    enabled: Boolean = true,
    tint: Color = TextSecondary,
    onClick: () -> Unit,
    tag: String
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (enabled) ObsidianCard else ObsidianBase)
                .border(
                    1.dp,
                    if (enabled) ObsidianBorder else ObsidianBorder.copy(alpha = 0.4f),
                    RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = cd,
                tint = if (enabled) tint else TextMuted.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Accessible 48dp touch-target stage row icon button with compact visual chrome.
 */
@Composable
internal fun StageActionIcon(
    icon: ImageVector,
    cd: String,
    tint: Color = TextSecondary,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(ObsidianCard)
                .border(
                    1.dp,
                    if (enabled) ObsidianBorder else ObsidianBorder.copy(alpha = 0.35f),
                    RoundedCornerShape(9.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = cd,
                tint = if (enabled) tint else TextMuted.copy(alpha = 0.35f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Precision slider row with accessible +/- fine steppers and optional quick-preset chips.
 */
@Composable
internal fun PrecisionSliderControl(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    stepMinusCd: String,
    stepPlusCd: String,
    onStepMinus: () -> Unit,
    onStepPlus: () -> Unit,
    onChange: (Float) -> Unit,
    trailingAction: (@Composable () -> Unit)? = null,
    quickChips: List<Pair<String, Float>> = emptyList(),
    onQuickChipClick: ((Float) -> Unit)? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                modifier = Modifier.weight(1f)
            )
            if (trailingAction != null) {
                trailingAction()
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = valueText,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StepPillButton(
                icon = Icons.Filled.Remove,
                cd = stepMinusCd,
                accent = accent,
                enabled = value > range.start + 0.001f,
                onClick = onStepMinus
            )
            Slider(
                value = value.coerceIn(range.start, range.endInclusive),
                onValueChange = onChange,
                valueRange = range,
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent,
                    inactiveTrackColor = ObsidianBorder
                ),
                modifier = Modifier.weight(1f)
            )
            StepPillButton(
                icon = Icons.Filled.Add,
                cd = stepPlusCd,
                accent = accent,
                enabled = value < range.endInclusive - 0.001f,
                onClick = onStepPlus
            )
        }

        if (quickChips.isNotEmpty() && onQuickChipClick != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickChips.forEach { (chipLabel, chipVal) ->
                    val isNear = kotlin.math.abs(value - chipVal) < 0.15f
                    Box(
                        modifier = Modifier
                            .heightIn(min = 34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (isNear) accent.copy(alpha = 0.2f) else ObsidianBase)
                            .border(
                                1.dp,
                                if (isNear) accent else ObsidianBorder,
                                RoundedCornerShape(9.dp)
                            )
                            .clickable { onQuickChipClick(chipVal) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = chipLabel,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = if (isNear) FontWeight.Bold else FontWeight.Medium,
                            color = if (isNear) accent else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepPillButton(
    icon: ImageVector,
    cd: String,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (enabled) ObsidianBase else ObsidianBase.copy(alpha = 0.5f))
                .border(
                    1.dp,
                    if (enabled) accent.copy(alpha = 0.45f) else ObsidianBorder.copy(alpha = 0.4f),
                    RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = cd,
                tint = if (enabled) accent else TextMuted.copy(alpha = 0.4f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Compact selector card opening a scrollable modal picker for Vol. 6 Divine Spheres
 * or Vol. 5 Dark Space Drones.
 */
@Composable
internal fun SpherePickerRow(
    label: String,
    currentSelectionTitle: String,
    isActive: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTagName: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isActive) accent.copy(alpha = 0.14f) else ObsidianBase)
                .border(
                    1.dp,
                    if (isActive) accent else ObsidianBorder,
                    RoundedCornerShape(12.dp)
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag(testTagName),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = if (isActive) accent else TextMuted,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = currentSelectionTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isActive) TextPrimary else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Filled.UnfoldMore,
                contentDescription = label,
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
internal fun DivineSpherePickerDialog(
    lang: Lang,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val s = Strings.of(lang)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        title = { Text(s.editorDivineSphereLabel, color = TextPrimary) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    SphereOptionItem(
                        title = s.editorSphereNone,
                        subtitle = null,
                        selected = selectedIndex == 0,
                        accent = AccentPrimary,
                        onClick = { onSelect(0); onDismiss() }
                    )
                }
                itemsIndexed(DivineSphereV6.entries) { idx, sphere ->
                    val oneBased = idx + 1
                    SphereOptionItem(
                        title = "#$oneBased · ${if (lang.isEnglish) sphere.labelEn else sphere.labelDe}",
                        subtitle = "${s.divinePillarPrefix} ${sphere.pillar} · ${sphere.hz.roundToInt()} Hz",
                        selected = selectedIndex == oneBased,
                        accent = AccentSecondary,
                        onClick = { onSelect(oneBased); onDismiss() }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(s.editorClose, color = AccentPrimary)
            }
        }
    )
}

@Composable
internal fun DroneSpherePickerDialog(
    lang: Lang,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val s = Strings.of(lang)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        title = { Text(s.editorDroneSphereLabel, color = TextPrimary) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    SphereOptionItem(
                        title = s.editorSphereNone,
                        subtitle = null,
                        selected = selectedIndex == 0,
                        accent = AccentPrimary,
                        onClick = { onSelect(0); onDismiss() }
                    )
                }
                itemsIndexed(DarkSpaceDroneV5.ALL) { idx, drone ->
                    val oneBased = idx + 1
                    SphereOptionItem(
                        title = "#$oneBased · ${drone.label(lang.isEnglish)}",
                        subtitle = "${drone.hz} Hz",
                        selected = selectedIndex == oneBased,
                        accent = AccentPrimary,
                        onClick = { onSelect(oneBased); onDismiss() }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(s.editorClose, color = AccentPrimary)
            }
        }
    )
}

@Composable
private fun SphereOptionItem(
    title: String,
    subtitle: String?,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accent.copy(alpha = 0.16f) else ObsidianBase)
            .border(1.dp, if (selected) accent else ObsidianBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) accent else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }
        }
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
internal fun EditorImportJsonDialog(
    s: Strings,
    onChooseFile: () -> Unit,
    onImportText: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var importJsonInput by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        title = { Text(s.editorImportTitle, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onChooseFile,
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
                    onImportText(importJsonInput)
                    onDismiss()
                },
                modifier = Modifier.testTag("editor_import_confirm_button")
            ) {
                Text(s.editorImportAction, color = AccentPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.editorCancel, color = TextSecondary)
            }
        }
    )
}

@Composable
internal fun EditorExportJsonDialog(
    s: Strings,
    json: String,
    onSaveFile: () -> Unit,
    onShareFile: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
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
                    onClick = onSaveFile,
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
                    onClick = onShareFile,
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
            TextButton(onClick = onDismiss) {
                Text(s.editorClose, color = AccentPrimary)
            }
        }
    )
}

@Composable
internal fun EditorResetConfirmDialog(
    s: Strings,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        title = { Text(s.editorResetConfirmTitle, color = TextPrimary) },
        text = {
            Text(
                text = s.editorResetConfirmBody,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(); onDismiss() },
                modifier = Modifier.testTag("editor_reset_confirm_button")
            ) {
                Text(s.editorResetConfirmAction, color = DangerRed, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.editorCancel, color = TextSecondary)
            }
        }
    )
}

@Composable
internal fun editorFieldColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accent,
    unfocusedBorderColor = ObsidianBorder,
    focusedContainerColor = ObsidianBase,
    unfocusedContainerColor = ObsidianBase,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = accent,
    unfocusedLabelColor = TextMuted
)
