package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.EnginePlaybackStatus
import com.example.model.BrainwaveBand
import com.example.model.Lang
import com.example.model.Strings
import com.example.ui.components.OnboardingGuideOverlay
import com.example.ui.screens.MixerAmbientScreen
import com.example.ui.screens.PresetsLibraryScreen
import com.example.ui.screens.ProgramEditorScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.TimerScreen
import com.example.ui.theme.AccentPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeuroWaveTheme
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AppTab
import com.example.viewmodel.NeuroWaveViewModel

private data class NavItemSpec(
    val tab: AppTab,
    val label: String,
    val icon: ImageVector,
    val tag: String
)

private val navItems = listOf(
    NavItemSpec(AppTab.STUDIO, "Studio", Icons.Filled.GraphicEq, "nav_studio"),
    NavItemSpec(AppTab.MIXER, "Mixer", Icons.Filled.Tune, "nav_mixer"),
    NavItemSpec(AppTab.PRESETS, "Presets", Icons.Filled.LibraryMusic, "nav_presets"),
    NavItemSpec(AppTab.EDITOR, "Editor", Icons.Filled.EditNote, "nav_editor"),
    NavItemSpec(AppTab.TIMER, "Timer", Icons.Filled.Timer, "nav_timer")
)

@Composable
fun NeuroWaveApp(
    initialProgramId: String? = null,
    viewModel: NeuroWaveViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackStatus by viewModel.playbackStatus.collectAsStateWithLifecycle()
    val oscilloscope by viewModel.oscilloscopeSnapshot.collectAsStateWithLifecycle()

    // Widget-Deep-Link: startet die angetippte Sitzung direkt.
    LaunchedEffect(initialProgramId) {
        initialProgramId?.let { viewModel.launchProgramById(it) }
    }

    val activeBeat = if (playbackStatus.isPlaying || (uiState.activeProgram != null && playbackStatus.elapsedSeconds > 0L)) playbackStatus.activeBeatHz else uiState.beatHz
    val activeBand = BrainwaveBand.fromBeatHz(activeBeat)
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Gracefully request POST_NOTIFICATIONS on Android 13+ when playback begins
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* playback works regardless; notification displays if granted */ }

    LaunchedEffect(playbackStatus.isPlaying) {
        if (playbackStatus.isPlaying && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Keep screen on when enabled and actively meditating
    val keepOn = uiState.timerConfig.keepScreenOn && playbackStatus.isPlaying
    DisposableEffect(keepOn, context) {
        val window = (context as? Activity)?.window
        if (keepOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Snackbar feedback messages
    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Back gesture from secondary tabs returns smoothly to Studio (when onboarding overlay is not active)
    BackHandler(enabled = !uiState.showOnboardingGuide && uiState.selectedTab != AppTab.STUDIO) {
        viewModel.selectTab(AppTab.STUDIO)
    }

    NeuroWaveTheme(accentColor = activeBand.color) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBase)
        ) {
            val isExpanded = maxWidth >= 720.dp

            if (isExpanded) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        navItems.forEach { item ->
                            NavigationRailItem(
                                selected = uiState.selectedTab == item.tab,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = activeBand.color,
                                    selectedTextColor = activeBand.color,
                                    indicatorColor = activeBand.color.copy(alpha = 0.16f),
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }

                    Scaffold(
                        containerColor = ObsidianBase,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            NeuroWaveTopBar(
                                language = uiState.language,
                                onToggleLanguage = viewModel::toggleLanguage,
                                onOpenGuide = viewModel::openOnboardingGuide
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            TabScreenHost(
                                uiState = uiState,
                                playbackStatus = playbackStatus,
                                oscilloscope = oscilloscope,
                                viewModel = viewModel,
                                contentPadding = innerPadding,
                                modifier = Modifier.widthIn(max = 760.dp)
                            )
                        }
                    }
                }
            } else {
                Scaffold(
                    containerColor = ObsidianBase,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        NeuroWaveTopBar(
                            language = uiState.language,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onOpenGuide = viewModel::openOnboardingGuide
                        )
                    },
                    bottomBar = {
                        Column {
                            // Persistent Compact Mini-Player on non-Studio tabs
                            AnimatedVisibility(
                                visible = uiState.selectedTab != AppTab.STUDIO && playbackStatus.isPlaying
                            ) {
                                LiveMiniPlayerBar(
                                    status = playbackStatus,
                                    lang = uiState.language,
                                    title = uiState.activeProgram?.name ?: uiState.activePresetName,
                                    band = activeBand,
                                    onTogglePlay = viewModel::togglePlayback,
                                    onOpenStudio = { viewModel.selectTab(AppTab.STUDIO) }
                                )
                            }

                            NavigationBar(
                                containerColor = ObsidianSurface,
                                tonalElevation = 0.dp
                            ) {
                                navItems.forEach { item ->
                                    NavigationBarItem(
                                        selected = uiState.selectedTab == item.tab,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = { Icon(item.icon, contentDescription = item.label) },
                                        label = {
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = activeBand.color,
                                            selectedTextColor = activeBand.color,
                                            indicatorColor = activeBand.color.copy(alpha = 0.16f),
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted
                                        ),
                                        modifier = Modifier.testTag(item.tag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    TabScreenHost(
                        uiState = uiState,
                        playbackStatus = playbackStatus,
                        oscilloscope = oscilloscope,
                        viewModel = viewModel,
                        contentPadding = innerPadding
                    )
                }
            }

            // Interaktiver Onboarding-Guide für Oszilloskop & Audio-Mixer als Overlay
            OnboardingGuideOverlay(
                uiState = uiState,
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun TabScreenHost(
    uiState: com.example.viewmodel.NeuroWaveUiState,
    playbackStatus: EnginePlaybackStatus,
    oscilloscope: com.example.model.OscilloscopeSnapshot,
    viewModel: NeuroWaveViewModel,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    when (uiState.selectedTab) {
        AppTab.STUDIO -> StudioScreen(
            uiState = uiState,
            playbackStatus = playbackStatus,
            oscilloscope = oscilloscope,
            viewModel = viewModel,
            contentPadding = contentPadding,
            modifier = modifier
        )
        AppTab.MIXER -> MixerAmbientScreen(
            uiState = uiState,
            oscilloscope = oscilloscope,
            viewModel = viewModel,
            contentPadding = contentPadding,
            modifier = modifier
        )
        AppTab.PRESETS -> PresetsLibraryScreen(
            uiState = uiState,
            viewModel = viewModel,
            contentPadding = contentPadding,
            modifier = modifier
        )
        AppTab.EDITOR -> ProgramEditorScreen(
            uiState = uiState,
            playbackStatus = playbackStatus,
            oscilloscope = oscilloscope,
            viewModel = viewModel,
            contentPadding = contentPadding,
            modifier = modifier
        )
        AppTab.TIMER -> TimerScreen(
            uiState = uiState,
            playbackStatus = playbackStatus,
            viewModel = viewModel,
            contentPadding = contentPadding,
            modifier = modifier
        )
    }
}

@Composable
private fun LiveMiniPlayerBar(
    status: EnginePlaybackStatus,
    lang: Lang,
    title: String,
    band: BrainwaveBand,
    onTogglePlay: () -> Unit,
    onOpenStudio: () -> Unit
) {
    val s = Strings.of(lang)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianCardElevated)
            .border(1.dp, band.color.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenStudio)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val stageStr = if (status.totalStages > 0) {
                "${Strings.of(lang).statusPhase} ${status.activeStageIndex + 1}/${status.totalStages} · "
            } else ""
            val timeStr = if (status.isInfinite) "∞" else {
                String.format(s.locale, "%02d:%02d", status.remainingSeconds / 60, status.remainingSeconds % 60)
            }
            Text(
                text = String.format(s.locale, "%s%.2f Hz · %s", stageStr, status.activeBeatHz, timeStr),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = band.color
            )
        }

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(band.color)
                .clickable(onClick = onTogglePlay)
                .testTag("mini_player_play_pause"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (status.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (status.isPlaying) s.playbackPause else s.playbackStart,
                tint = ObsidianBase,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Kopfleiste mit App-Name und Sprachumschalter.
 *
 * Die App hatte bisher keine obere Leiste. Der Umschalter sitzt hier, weil er
 * global wirkt — auf Oberflächentexte und auf Inhaltsdaten (Programmnamen,
 * Pack-Titel, Kategorien, Klangwelten) — und aus jedem Bereich erreichbar
 * sein muss. Der Sprachwechsel läuft über [NeuroWaveViewModel.toggleLanguage]
 * und wird in den Einstellungen gespeichert.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NeuroWaveTopBar(
    language: Lang,
    onToggleLanguage: () -> Unit,
    onOpenGuide: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = Strings.of(language)
    TopAppBar(
        title = {
            Column {
                Text(
                    text = "NEUROWAVE STUDIO",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = s.appSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        },
        actions = {
            IconButton(
                onClick = onOpenGuide,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("onboarding_help_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                    contentDescription = s.guideOpenDescription,
                    tint = TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
            LanguageSwitch(language = language, onToggle = onToggleLanguage)
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = ObsidianSurface,
            titleContentColor = TextPrimary
        ),
        modifier = modifier.testTag("top_bar")
    )
}

/**
 * Kompakter DE/EN-Umschalter: beide Sprachen stehen nebeneinander, die aktive
 * ist hervorgehoben, ein Tipp wechselt. Bewusst kein Aufklappmenü — bei zwei
 * Optionen ist der direkte Tipp schneller und der Zustand sofort ablesbar.
 *
 * Der Test-Tag "language_switch" erlaubt es dem UI-Test, den Umschalter zu
 * finden und zu betätigen.
 */
@Composable
internal fun LanguageSwitch(
    language: Lang,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .padding(end = 12.dp)
            .clip(RoundedCornerShape(50))
            .background(ObsidianBase)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(50))
            .clickable(onClick = onToggle)
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .semantics { contentDescription = "Sprache wechseln / Switch language" }
            .testTag("language_switch"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Lang.ALL.forEach { lang ->
            val aktiv = lang == language
            Text(
                text = lang.code,
                style = MaterialTheme.typography.labelMedium,
                color = if (aktiv) ObsidianBase else TextMuted,
                fontWeight = if (aktiv) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (aktiv) AccentPrimary else Color.Transparent)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
