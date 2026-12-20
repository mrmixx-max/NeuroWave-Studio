package com.example.model

/**
 * Alle sichtbaren Oberflächentexte in Deutsch und Englisch.
 *
 * Aufbau bewusst als Datenklasse mit benannten Feldern statt als Schlüssel-Wert-
 * Tabelle: So findet der Compiler jeden Tippfehler und jede vergessene
 * Übersetzung, und die Aufrufstellen lesen sich wie normaler Code.
 *
 * **Zahlen und Einheiten** bleiben in den Templates der Screens (z. B.
 * `"${count} ${s.programsSuffix}"`), weil Zahl und Einheit in beiden Sprachen
 * gleich stehen. Ganze Sätze mit variablen Teilen sind als Funktion am Ende
 * der Klasse abgelegt — dort unterscheidet sich die Wortstellung.
 *
 * Verwendung: `val s = Strings.of(uiState.language)`
 */
class Strings(
    /** True fuer Englisch — steuert die Satzvorlagen weiter unten. */
    val isEnglish: Boolean,

    /** Zahlenformat: deutsches Komma bzw. englischer Dezimalpunkt. */
    val locale: java.util.Locale,

    // ------------------------------------------------------------------
    // Navigation und Rahmen
    // ------------------------------------------------------------------
    val navStudio: String,
    val navMixer: String,
    val navPresets: String,
    val navEditor: String,
    val navTimer: String,
    val appSubtitle: String,
    val playbackStart: String,
    val playbackPause: String,
    val languageSwitchDescription: String,

    // ------------------------------------------------------------------
    // Bibliothek (Presets)
    // ------------------------------------------------------------------
    val libraryKicker: String,
    val programsSuffix: String,
    val lunarSightExplorerTitle: String,
    val packsTitleSuffix: String,
    val newProgramAction: String,
    val newProgramTitle: String,
    val newProgramShort: String,
    val tabPrograms: String,
    val tabLunarSight: String,
    val tabPacks: String,
    val searchProgramsHint: String,
    val filterAll: String,
    val filterOwn: String,
    val noOwnPrograms: String,
    val noSearchResults: String,
    val explorerKicker: String,
    val explorerSubtitle: String,
    val explorerOpen: String,
    val searchExplorerHint: String,
    val jsonCopiedTitle: String,
    val jsonCopiedMessage: String,
    val done: String,
    val programStart: String,
    val actionEdit: String,
    val actionDuplicate: String,
    val actionExportJson: String,
    val actionDelete: String,
    val favoriteAdd: String,
    val favoriteRemove: String,

    // ------------------------------------------------------------------
    // Expansion Packs
    // ------------------------------------------------------------------
    val packsKicker: String,
    val packsHint: String,
    val packDuration: String,
    val packMethod: String,
    val packCarrier: String,
    val packWave: String,
    val packAmbient: String,
    val packLevel: String,
    val packPhases: String,
    val packClose: String,
    val packApply: String,

    // ------------------------------------------------------------------
    // Studio
    // ------------------------------------------------------------------
    val studioHeadphones: String,
    val studioNoHeadphones: String,
    val studioEndless: String,
    val studioTimerLabel: String,
    val studioActiveProgram: String,
    val studioExitProgramMode: String,
    val studioBandSection: String,
    val studioBeatSection: String,
    val studioCarrierSection: String,
    val studioWaveSection: String,
    val studioModeSection: String,
    val studioCombo: String,
    val studioIsoSoftness: String,
    val studioDutyCycle: String,

    // ------------------------------------------------------------------
    // Mixer
    // ------------------------------------------------------------------
    val mixerKicker: String,
    val mixerSubtitle: String,
    val mixerEqualPower: String,
    val mixerTrackA: String,
    val mixerTrackASub: String,
    val mixerTrackB: String,
    val mixerTrackBSub: String,
    val mixerCrossfader: String,
    val mixerMidPosition: String,
    val mixerMaster: String,
    val mixerBalance: String,
    val mixerMute: String,
    val mixerEnable: String,
    val mixerSilence: String,

    // ------------------------------------------------------------------
    // Klangwelten / Ambient
    // ------------------------------------------------------------------
    val ambientKicker: String,
    val ambientSubtitle: String,
    val ambientScenes: String,
    val ambientNoise: String,
    val oceanName: String, val oceanDesc: String,
    val rainName: String, val rainDesc: String,
    val windName: String, val windDesc: String,
    val fireName: String, val fireDesc: String,
    val pinkName: String, val pinkDesc: String,
    val brownName: String, val brownDesc: String,
    val ambientMusicKicker: String,
    val ambientMusicSubtitle: String,
    val padName: String, val padDesc: String,
    val harpName: String, val harpDesc: String,
    val bowlsName: String, val bowlsDesc: String,
    val droneName: String, val droneDesc: String,
    val ambientDronesKicker: String,
    val ambientDronesSubtitle: String,
    val spaceName: String, val spaceDesc: String,
    val monochordName: String, val monochordDesc: String,
    val organName: String, val organDesc: String,
    val gongName: String, val gongDesc: String,
    val choirName: String, val choirDesc: String,
    val crystalName: String, val crystalDesc: String,
    val bladeName: String, val bladeDesc: String,
    val divineSpheresKicker: String,
    val divineSpheresSubtitle: String,
    val divineSphereOff: String,
    val divinePillarPrefix: String,

    // ------------------------------------------------------------------
    // Programm-Editor
    // ------------------------------------------------------------------
    val editorKicker: String,
    val editorNewProgram: String,
    val editorImportJson: String,
    val editorExportJson: String,
    val editorResetDraft: String,
    val editorTimeline: String,
    val editorAddPhase: String,
    val editorPhase: String,
    val editorMoveUp: String,
    val editorMoveDown: String,
    val editorDeletePhase: String,
    val editorEditPhase: String,
    val editorPreviewPhase: String,
    val editorLivePreview: String,
    val editorPhaseName: String,
    val editorDuration: String,
    val editorStartFreq: String,
    val editorTargetFreq: String,
    val editorCarrierFreq: String,
    val editorDutyCycle: String,
    val editorGammaOverlay: String,
    val editorGammaHint: String,
    val editorDetails: String,
    val editorProgramName: String,
    val editorShortDescription: String,
    val editorCategory: String,
    val editorMode: String,
    val editorDefaultAmbient: String,
    val editorMoreTone: String,
    val editorMoreAmbient: String,
    val editorBalance5050: String,
    val editorDefaultCrossfade: String,
    val editorSave: String,
    val editorSaveAndStart: String,
    val editorImportTitle: String,
    val editorPasteJson: String,
    val editorImportAction: String,
    val editorCancel: String,
    val editorJsonCopied: String,
    val editorClose: String,

    // ------------------------------------------------------------------
    // Timer
    // ------------------------------------------------------------------
    val timerKicker: String,
    val timerSubtitle: String,
    val timerSessionComplete: String,
    val timerReset: String,
    val timerStartSession: String,
    val timerActiveSequence: String,
    val timerDuration: String,
    val timerEndless: String,
    val timerMinutesUnit: String,
    val timerFrequencyJourney: String,
    val timerFrequencyJourneyHint: String,
    val timerTransitions: String,
    val timerFadeIn: String,
    val timerFadeOut: String,
    val timerClosingBowl: String,
    val timerClosingBowlHint: String,
    val timerKeepScreenOn: String,
    val timerKeepScreenOnHint: String,
    val timerRecordingKicker: String,
    val timerRecordingHint: String,
    val timerRecordStart: String,
    val timerRecordStop: String,
    val timerSavedIn: String,
    val timerError: String,
    val safetyKicker: String,
    val safetyLine1: String,
    val safetyLine2: String,
    val safetyLine3: String,
    val safetyLine4: String,
    val safetyLine5: String,
    val safetyVolumeHint: String,

    // ------------------------------------------------------------------
    // Oszilloskop
    // ------------------------------------------------------------------
    val scopeLive: String,
    val scopeReady: String,
    val scopeSum: String,
    val scopeEnvelope: String,
    val scopeTimebaseZoom: String,
    val scopeFreeze: String,
    val scopeResume: String,
    val scopeHold: String,
    val scopeLiveShort: String,
    val curvePhases: String,
    val curveMinutes: String,

    // ------------------------------------------------------------------
    // Einheiten
    // ------------------------------------------------------------------
    val silence: String,
    val ambientLabel: String,
    val unitMinutesShort: String,
    val unitMinutesLong: String,
    val unitHz: String,
    val statusPhase: String,

    private val extra: GuideAndTransferStrings
) {
    // Interaktiver Onboarding-Guide (als echte String-Felder für StringsCompletenessTest)
    val guideOpenDescription: String = extra.guideOpenDescription
    val guideBadge: String = extra.guideBadge
    val guideSkip: String = extra.guideSkip
    val guideBack: String = extra.guideBack
    val guideNext: String = extra.guideNext
    val guideFinish: String = extra.guideFinish
    val guideTryInteractive: String = extra.guideTryInteractive
    val guideWelcomeTitle: String = extra.guideWelcomeTitle
    val guideWelcomeBody: String = extra.guideWelcomeBody
    val guideWelcomeHighlight: String = extra.guideWelcomeHighlight
    val guideScopeTitle: String = extra.guideScopeTitle
    val guideScopeBody: String = extra.guideScopeBody
    val guideScopeHint: String = extra.guideScopeHint
    val guideMixerTitle: String = extra.guideMixerTitle
    val guideMixerBody: String = extra.guideMixerBody
    val guideMixerHint: String = extra.guideMixerHint
    val guideCrossfaderTitle: String = extra.guideCrossfaderTitle
    val guideCrossfaderBody: String = extra.guideCrossfaderBody
    val guideCrossfaderHint: String = extra.guideCrossfaderHint
    val guideReadyTitle: String = extra.guideReadyTitle
    val guideReadyBody: String = extra.guideReadyBody
    val guideReadyHighlight: String = extra.guideReadyHighlight

    // JSON Datei-Export & -Import (Dateimanager)
    val jsonImportFileAction: String = extra.jsonImportFileAction
    val jsonExportOwnAction: String = extra.jsonExportOwnAction
    val jsonSaveFileAction: String = extra.jsonSaveFileAction
    val jsonShareFileAction: String = extra.jsonShareFileAction
    val jsonCopyClipboardAction: String = extra.jsonCopyClipboardAction
    val jsonExportOwnTitle: String = extra.jsonExportOwnTitle
    val jsonExportOwnMessage: String = extra.jsonExportOwnMessage
    val jsonNoOwnToExport: String = extra.jsonNoOwnToExport
    val jsonExportDialogTitle: String = extra.jsonExportDialogTitle
    val jsonExportDialogHint: String = extra.jsonExportDialogHint
    val jsonImportChooseFile: String = extra.jsonImportChooseFile
    val jsonImportOrPaste: String = extra.jsonImportOrPaste
    val jsonSavedFileSuccess: String = extra.jsonSavedFileSuccess
    val jsonFileErrorPrefix: String = extra.jsonFileErrorPrefix
    val jsonShareChooserTitle: String = extra.jsonShareChooserTitle
    val zipExportOwnAction: String = extra.zipExportOwnAction
    val modeKeepLabel: String = extra.modeKeepLabel
    val modeKeepHint: String = extra.modeKeepHint
    val modeLiveOverride: String = extra.modeLiveOverride
    val modeResetDefault: String = extra.modeResetDefault
    val mixerQuickModeLabel: String = extra.mixerQuickModeLabel
    val editorEditingExisting: String = extra.editorEditingExisting
    val editorNewDraftBadge: String = extra.editorNewDraftBadge
    val editorEditingBadge: String = extra.editorEditingBadge
    val editorUndo: String = extra.editorUndo
    val editorDuplicatePhase: String = extra.editorDuplicatePhase
    val editorSmoothLink: String = extra.editorSmoothLink
    val editorTemplatesKicker: String = extra.editorTemplatesKicker
    val editorHoldFlat: String = extra.editorHoldFlat
    val editorStopPreview: String = extra.editorStopPreview
    val editorSaveAsCopy: String = extra.editorSaveAsCopy
    val editorResetConfirmTitle: String = extra.editorResetConfirmTitle
    val editorResetConfirmBody: String = extra.editorResetConfirmBody
    val editorResetConfirmAction: String = extra.editorResetConfirmAction
    val editorDivineSphereLabel: String = extra.editorDivineSphereLabel
    val editorDroneSphereLabel: String = extra.editorDroneSphereLabel
    val editorSphereNone: String = extra.editorSphereNone
    val editorCurveTapHint: String = extra.editorCurveTapHint
    val editorIsoOnlyHint: String = extra.editorIsoOnlyHint
    val editorStepMinus: String = extra.editorStepMinus
    val editorStepPlus: String = extra.editorStepPlus

    companion object {
        /** Wählt die passende Fassung. */
        fun of(lang: Lang): Strings = if (lang.isEnglish) EN else DE

        val DE = Strings(
            isEnglish = false,
            locale = java.util.Locale.GERMANY,
            navStudio = "Studio", navMixer = "Mixer", navPresets = "Presets",
            navEditor = "Editor", navTimer = "Timer",
            appSubtitle = "Gehirnwellen-Studio",
            playbackStart = "Starten", playbackPause = "Pausieren",
            languageSwitchDescription = "Sprache wechseln / Switch language",

            libraryKicker = "PRESET-BIBLIOTHEK",
            programsSuffix = "Mehrstufen-Programme",
            lunarSightExplorerTitle = "LunarSight Frequenz-Explorer",
            packsTitleSuffix = "Expansion Packs",
            newProgramAction = "+ Eigenes Programm",
            newProgramTitle = "Neues Programm erstellen",
            newProgramShort = "Neu",
            tabPrograms = "Programme", tabLunarSight = "LunarSight", tabPacks = "Packs (38)",
            searchProgramsHint = "Programme suchen (z.B. Deep Work, Schlaf, 40 Hz…)",
            filterAll = "Alle", filterOwn = "Eigene",
            noOwnPrograms = "Noch keine eigenen Programme gespeichert. Erstelle dein erstes Programm im Editor!",
            noSearchResults = "Keine Programme für diese Suche gefunden.",
            explorerKicker = "FREQUENZ-EXPLORER (LUNARSIGHT)",
            explorerSubtitle = "Direktzugriff auf 35+ Einzelfrequenzen (Delta bis Gamma, Schumann & Solfeggio)",
            explorerOpen = "Öffnen →",
            searchExplorerHint = "LunarSight durchsuchen (z.B. 7.83, 528, Schlaf…)",
            jsonCopiedTitle = "JSON kopiert",
            jsonCopiedMessage = "Das Programm-JSON wurde in die Zwischenablage kopiert und kann im Editor über „Import“ wieder geladen oder geteilt werden.",
            done = "Fertig", programStart = "starten",
            actionEdit = "Bearbeiten", actionDuplicate = "Duplizieren",
            actionExportJson = "JSON Export", actionDelete = "Löschen",
            favoriteAdd = "Als Favorit merken", favoriteRemove = "Aus Favoriten entfernen",

            packsKicker = "EXPANSION PACKS",
            packsHint = "Tippe eine Karte an: Phasen und Frequenzverlauf erscheinen, „Im Studio starten“ übernimmt alle Phasen und beginnt sofort.",
            packDuration = "Dauer", packMethod = "Methode", packCarrier = "Träger",
            packWave = "Welle", packAmbient = "Ambient", packLevel = "Pegel",
            packPhases = "PHASEN", packClose = "Schließen", packApply = "Im Studio starten",

            studioHeadphones = "Kopfhörer", studioNoHeadphones = "Ohne Kopfhörer",
            studioEndless = "Endlos", studioTimerLabel = "Timer",
            studioActiveProgram = "AKTIVES PROGRAMM · PHASE",
            studioExitProgramMode = "Programmmodus beenden",
            studioBandSection = "GEHIRNWELLEN-BEREICH",
            studioBeatSection = "SCHWEBUNGS- / ZIELFREQUENZ (Δ)",
            studioCarrierSection = "TRÄGERFREQUENZ (CARRIER)",
            studioWaveSection = "KLANGFARBE / WELLENFORM",
            studioModeSection = "MODUS-UMSCHALTER",
            studioCombo = "Kombi",
            studioIsoSoftness = "Isochron Puls-Weichheit",
            studioDutyCycle = "Tastverhältnis (Duty Cycle)",

            mixerKicker = "AUDIO-MISCHKONSOLE",
            mixerSubtitle = "Spur A (Frequenzen) & Spur B (Ambient)",
            mixerEqualPower = "EQUAL-POWER",
            mixerTrackA = "Gehirnwellen-Spur", mixerTrackASub = "Binaural / Isochron / Monaural",
            mixerTrackB = "Ambient & Natur-Spur", mixerTrackBSub = "Naturgeräusche & Komponierte Musik",
            mixerCrossfader = "HARMONISCHER CROSSFADER",
            mixerMidPosition = "50/50 Mitte",
            mixerMaster = "Master", mixerBalance = "L/R Balance",
            mixerMute = "Stumm", mixerEnable = "einschalten", mixerSilence = "stummschalten",

            ambientKicker = "KLANGWELTEN & MISCHPULT",
            ambientSubtitle = "Naturgeräusche & Komponierte Ambient-Musik",
            ambientScenes = "KLANG-SZENEN (SOFORT-MIX)",
            ambientNoise = "NATURGERÄUSCHE & RAUSCHEN (ECHTZEIT-SYNTHESE)",
            oceanName = "Ozeanbrandung", oceanDesc = "Sanft rollende Stereo-Wellen im Atemrhythmus",
            rainName = "Sommernacht-Regen", rainDesc = "Feiner Regenfall mit räumlichen Regentropfen",
            windName = "Bergwind & Wald", windDesc = "Weiche resonante Windböen durch Nadelbäume",
            fireName = "Knisterndes Lagerfeuer", fireDesc = "Warme Kamin-Tiefe mit feinem Holzknistern",
            pinkName = "Rosa Rauschen (Pink Noise)", pinkDesc = "Samtige akustische Maskierung für Fokus & Ruhe",
            brownName = "Dunkles Braunrauschen", brownDesc = "Tieffrequentes, geborgenes Tiefschlaf-Rauschen",
            ambientMusicKicker = "SELBSTKOMPONIERTE AMBIENT-MUSIK",
            ambientMusicSubtitle = "Live-komponierte harmonische Klangteppiche mit Stereo-Raumhall zur sanften Maskierung.",
            padName = "Sphärenklang (Lydian Pad)", padDesc = "Schwebende 5-stimmige Akkordfolge mit sanftem Übergang",
            harpName = "Äther-Harfe (Pentatonik)", harpDesc = "Sanfte meditative Melodietropfen mit Ping-Pong-Echo",
            bowlsName = "Tempel-Klangschalen", bowlsDesc = "Tibetische Oberton-Schalen mit 9-Sekunden-Nachklang",
            droneName = "Tiefen-Drone (Harmonisch)", droneDesc = "Stimmt sich automatisch auf deine aktive Trägerfrequenz ein",
            ambientDronesKicker = "DRONE-KLANGWELTEN",
            ambientDronesSubtitle = "Sechs zusätzliche durchgehende Drone-Klangwelten mit langem Nachhall – ideal als tragende Klangfläche unter den Wirksounds.",
            spaceName = "Weltraum-Drohne", spaceDesc = "Subbass-Sphäre mit langsamem Rausch-Sweep",
            monochordName = "Tibetisches Monochord", monochordDesc = "Gestrichene Saite mit Grundton und Obertönen",
            organName = "Kathedralen-Orgel", organDesc = "Sechs Register mit langsamem Tremolo",
            gongName = "Tiefer Gong", gongDesc = "Inharmonischer Langnachhall, rund 9 Sekunden",
            choirName = "Chor-Drone", choirDesc = "Vokalartige Klangfläche mit sanftem Vibrato",
            crystalName = "Kristall-Klang", crystalDesc = "Hohe Teiltonen mit zufälligem Schimmern",
            bladeName = "Blade-Runner-Fläche", bladeDesc = "Detunetes Analog-Pad mit Filter-Sweep, Subbass, Glocken und Regen",
            divineSpheresKicker = "GÖTTLICHE & FANTASTISCHE SPHÄREN (52)",
            divineSpheresSubtitle = "52 reine Naturton-Sphären inkl. 12 neuer Fantastischer Klangwelten (Säule VII) mit Kathedral-Shimmer-Hall und 1,5 s Equal-Power-Überblendung.",
            divineSphereOff = "Aus",
            divinePillarPrefix = "Säule",

            editorKicker = "PROGRAMM-STUDIO",
            editorNewProgram = "Eigenes Programm erstellen",
            editorImportJson = "JSON importieren", editorExportJson = "JSON exportieren",
            editorResetDraft = "Entwurf zurücksetzen",
            editorTimeline = "STUFEN-TIMELINE",
            editorAddPhase = "Phase hinzufügen", editorPhase = "Phase",
            editorMoveUp = "Nach oben", editorMoveDown = "Nach unten",
            editorDeletePhase = "Phase löschen", editorEditPhase = "BEARBEITEN",
            editorPreviewPhase = "Phase live anhören", editorLivePreview = "Live-Vorschau",
            editorPhaseName = "Phasen-Name", editorDuration = "Dauer",
            editorStartFreq = "Start-Frequenz", editorTargetFreq = "Ziel-Frequenz (Rampe)",
            editorCarrierFreq = "Trägerfrequenz (Carrier)",
            editorDutyCycle = "Isochron Tastverhältnis",
            editorGammaOverlay = "Sanfte 40-Hz Gamma-Impulse",
            editorGammaHint = "Ideal für luzide Traum- oder Klarheitsphasen",
            editorDetails = "PROGRAMM-DETAILS & KLANGMISCHUNG",
            editorProgramName = "Programmname", editorShortDescription = "Kurzbeschreibung",
            editorCategory = "Kategorie", editorMode = "Stimulations-Modus",
            editorDefaultAmbient = "Standard Ambient-Klang",
            editorMoreTone = "Mehr Frequenz", editorMoreAmbient = "Mehr Ambient",
            editorBalance5050 = "50/50 Harmonische Balance",
            editorDefaultCrossfade = "Standard-Crossfade (Ton ⟷ Ambient)",
            editorSave = "Speichern", editorSaveAndStart = "Speichern & Starten",
            editorImportTitle = "Programm-JSON importieren", editorPasteJson = "JSON hier einfügen…",
            editorImportAction = "Importieren", editorCancel = "Abbrechen",
            editorJsonCopied = "JSON in Zwischenablage kopiert", editorClose = "Schließen",

            timerKicker = "MEDITATIONS-TIMER",
            timerSubtitle = "Längere Sessions & Sanftes Ausblenden",
            timerSessionComplete = "Session abgeschlossen",
            timerReset = "Timer zurücksetzen", timerStartSession = "Session starten",
            timerActiveSequence = "AKTIVER PROGRAMM-ABLAUF",
            timerDuration = "SESSION-DAUER", timerEndless = "Endlos ∞",
            timerMinutesUnit = "Minuten",
            timerFrequencyJourney = "Frequenz-Reise (Session-Rampe)",
            timerFrequencyJourneyHint = "Gleitet sanft von Start-Hz zur Ziel-Hz über die gesamte Timer-Dauer",
            timerTransitions = "ÜBERGÄNGE & MEDITATIONS-KOMFORT",
            timerFadeIn = "Sanftes Einblenden (Fade-In)",
            timerFadeOut = "Sanftes Ausblenden (Fade-Out)",
            timerClosingBowl = "Abschluss-Klangschale",
            timerClosingBowlHint = "Sanfter Gong am Ende der Session (für Schlaf deaktivieren)",
            timerKeepScreenOn = "Bildschirm aktiv halten",
            timerKeepScreenOnHint = "Oszilloskop bleibt sichtbar (Audio läuft auch bei gesperrtem Display weiter)",
            timerRecordingKicker = "AUFNAHME / EXPORT",
            timerRecordingHint = "Die Aufnahme erfasst exakt das, was du hörst – inklusive Ambient und Lautstärke. WAV ist verlustfrei (16 Bit), M4A spart Platz (AAC 192 kbit/s).",
            timerRecordStart = "Aufnahme starten", timerRecordStop = "Aufnahme stoppen",
            timerSavedIn = "Gespeichert in", timerError = "Fehler",
            safetyKicker = "SICHERHEITSHINWEIS",
            safetyLine1 = "Nicht anwenden bei Epilepsie oder anderen Anfallsleiden,",
            safetyLine2 = "bei implantiertem Herzschrittmacher oder Defibrillator,",
            safetyLine3 = "in der Schwangerschaft sowie bei akuten psychiatrischen Erkrankungen.",
            safetyLine4 = "Delta-, Theta- und Epsilon-Programme niemals im Straßenverkehr",
            safetyLine5 = "oder beim Bedienen von Maschinen hören.",
            safetyVolumeHint = "Leise hören – 60 % Lautstärke genügen. Bei Unwohlsein, Schwindel oder Kopfschmerzen sofort abbrechen.",

            scopeLive = "LIVE · 44.1kHz", scopeReady = "BEREIT · PREVIEW",
            scopeSum = "Summe", scopeEnvelope = "Hülle",
            scopeTimebaseZoom = "Zeitbasis Zoom",
            scopeFreeze = "Oszilloskop einfrieren", scopeResume = "Oszilloskop fortsetzen",
            scopeHold = "Hold", scopeLiveShort = "Live",
            curvePhases = "PHASEN", curveMinutes = "Min",

            silence = "STILLE", ambientLabel = "AMBIENT",
            unitMinutesShort = "Min", unitMinutesLong = "Minuten",
            unitHz = "Hz", statusPhase = "Phase",
            extra = GuideAndTransferStrings.DE
        )

        val EN = Strings(
            isEnglish = true,
            locale = java.util.Locale.US,
            navStudio = "Studio", navMixer = "Mixer", navPresets = "Presets",
            navEditor = "Editor", navTimer = "Timer",
            appSubtitle = "Brainwave Studio",
            playbackStart = "Start", playbackPause = "Pause",
            languageSwitchDescription = "Sprache wechseln / Switch language",

            libraryKicker = "PRESET LIBRARY",
            programsSuffix = "multi-stage programs",
            lunarSightExplorerTitle = "LunarSight Frequency Explorer",
            packsTitleSuffix = "Expansion Packs",
            newProgramAction = "+ Own program",
            newProgramTitle = "Create new program",
            newProgramShort = "New",
            tabPrograms = "Programs", tabLunarSight = "LunarSight", tabPacks = "Packs (38)",
            searchProgramsHint = "Search programs (e.g. deep work, sleep, 40 Hz…)",
            filterAll = "All", filterOwn = "Own",
            noOwnPrograms = "No custom programs saved yet. Create your first program in the editor!",
            noSearchResults = "No programs match this search.",
            explorerKicker = "FREQUENCY EXPLORER (LUNARSIGHT)",
            explorerSubtitle = "Direct access to 35+ single frequencies (delta to gamma, Schumann & Solfeggio)",
            explorerOpen = "Open →",
            searchExplorerHint = "Search LunarSight (e.g. 7.83, 528, sleep…)",
            jsonCopiedTitle = "JSON copied",
            jsonCopiedMessage = "The program JSON is on the clipboard — reload it in the editor via “Import” or share it.",
            done = "Done", programStart = "Start",
            actionEdit = "Edit", actionDuplicate = "Duplicate",
            actionExportJson = "Export JSON", actionDelete = "Delete",
            favoriteAdd = "Add to favourites", favoriteRemove = "Remove from favourites",

            packsKicker = "EXPANSION PACKS",
            packsHint = "Tap a card to see its phases and frequency curve — \u201cStart in Studio\u201d transfers every phase and begins at once.",
            packDuration = "Duration", packMethod = "Method", packCarrier = "Carrier",
            packWave = "Wave", packAmbient = "Ambient", packLevel = "Level",
            packPhases = "PHASES", packClose = "Close", packApply = "Start in Studio",

            studioHeadphones = "Headphones", studioNoHeadphones = "Without headphones",
            studioEndless = "Endless", studioTimerLabel = "Timer",
            studioActiveProgram = "ACTIVE PROGRAM · PHASE",
            studioExitProgramMode = "Exit program mode",
            studioBandSection = "BRAINWAVE RANGE",
            studioBeatSection = "BEAT / TARGET FREQUENCY (Δ)",
            studioCarrierSection = "CARRIER FREQUENCY",
            studioWaveSection = "TONE / WAVEFORM",
            studioModeSection = "MODE SWITCHER",
            studioCombo = "Combo",
            studioIsoSoftness = "Isochronic pulse softness",
            studioDutyCycle = "Duty cycle",

            mixerKicker = "AUDIO MIXING CONSOLE",
            mixerSubtitle = "Channel A (frequencies) & channel B (ambient)",
            mixerEqualPower = "EQUAL-POWER",
            mixerTrackA = "Brainwave channel", mixerTrackASub = "Binaural / Isochronic / Monaural",
            mixerTrackB = "Ambient & nature channel", mixerTrackBSub = "Nature sounds & composed music",
            mixerCrossfader = "HARMONIC CROSSFADER",
            mixerMidPosition = "50/50 centre",
            mixerMaster = "Master", mixerBalance = "L/R balance",
            mixerMute = "Muted", mixerEnable = "enable", mixerSilence = "mute",

            ambientKicker = "SOUND WORLDS & MIXER",
            ambientSubtitle = "Nature sounds & composed ambient music",
            ambientScenes = "SOUND SCENES (INSTANT MIX)",
            ambientNoise = "NATURE SOUNDS & NOISE (REAL-TIME SYNTHESIS)",
            oceanName = "Ocean surf", oceanDesc = "Gently rolling stereo waves in the rhythm of your breath",
            rainName = "Summer night rain", rainDesc = "Fine rainfall with spatial droplets",
            windName = "Mountain wind & forest", windDesc = "Soft resonant gusts through conifers",
            fireName = "Crackling campfire", fireDesc = "Warm hearth depth with fine wood crackle",
            pinkName = "Pink noise", pinkDesc = "Velvety acoustic masking for focus and calm",
            brownName = "Dark brown noise", brownDesc = "Low-frequency, sheltered deep-sleep rumble",
            ambientMusicKicker = "SELF-COMPOSED AMBIENT MUSIC",
            ambientMusicSubtitle = "Live-composed harmonic soundscapes with stereo reverb for gentle masking.",
            padName = "Celestial pad (Lydian)", padDesc = "Floating five-voice chord progression with soft transitions",
            harpName = "Aether harp (pentatonic)", harpDesc = "Gentle meditative melody drops with ping-pong echo",
            bowlsName = "Temple singing bowls", bowlsDesc = "Tibetan overtone bowls with a nine-second tail",
            droneName = "Deep drone (harmonic)", droneDesc = "Tunes itself automatically to your active carrier frequency",
            ambientDronesKicker = "DRONE SOUND WORLDS",
            ambientDronesSubtitle = "Six additional continuous drone worlds with long reverb — ideal as a sustaining bed beneath the active sounds.",
            spaceName = "Deep space drone", spaceDesc = "Sub-bass sphere with a slow noise sweep",
            monochordName = "Tibetan monochord", monochordDesc = "Bowed string with fundamental and overtones",
            organName = "Cathedral organ", organDesc = "Six stops with slow tremolo",
            gongName = "Deep gong", gongDesc = "Inharmonic long tail, around nine seconds",
            choirName = "Choir drone", choirDesc = "Vocal-like pad with gentle vibrato",
            crystalName = "Crystal sound", crystalDesc = "High partials with random shimmer",
            bladeName = "Blade Runner pad", bladeDesc = "Detuned analogue pad with filter sweep, sub-bass, bells and rain",
            divineSpheresKicker = "DIVINE & FANTASTICAL SPHERES (52)",
            divineSpheresSubtitle = "52 pure just-intonation spheres including 12 new Fantastical Soundscapes (Pillar VII) with cathedral shimmer reverb and 1.5 s equal-power crossfade.",
            divineSphereOff = "Off",
            divinePillarPrefix = "Pillar",

            editorKicker = "PROGRAM STUDIO",
            editorNewProgram = "Create your own program",
            editorImportJson = "Import JSON", editorExportJson = "Export JSON",
            editorResetDraft = "Reset draft",
            editorTimeline = "STAGE TIMELINE",
            editorAddPhase = "Add stage", editorPhase = "Stage",
            editorMoveUp = "Move up", editorMoveDown = "Move down",
            editorDeletePhase = "Delete stage", editorEditPhase = "EDIT",
            editorPreviewPhase = "Preview stage live", editorLivePreview = "Live preview",
            editorPhaseName = "Stage name", editorDuration = "Duration",
            editorStartFreq = "Start frequency", editorTargetFreq = "Target frequency (ramp)",
            editorCarrierFreq = "Carrier frequency",
            editorDutyCycle = "Isochronic duty cycle",
            editorGammaOverlay = "Gentle 40 Hz gamma pulses",
            editorGammaHint = "Ideal for lucid dreaming or clarity phases",
            editorDetails = "PROGRAM DETAILS & SOUND MIX",
            editorProgramName = "Program name", editorShortDescription = "Short description",
            editorCategory = "Category", editorMode = "Entrainment mode",
            editorDefaultAmbient = "Default ambient sound",
            editorMoreTone = "More tone", editorMoreAmbient = "More ambient",
            editorBalance5050 = "50/50 harmonic balance",
            editorDefaultCrossfade = "Default crossfade (tone ⟷ ambient)",
            editorSave = "Save", editorSaveAndStart = "Save & start",
            editorImportTitle = "Import program JSON", editorPasteJson = "Paste JSON here…",
            editorImportAction = "Import", editorCancel = "Cancel",
            editorJsonCopied = "JSON copied to clipboard", editorClose = "Close",

            timerKicker = "MEDITATION TIMER",
            timerSubtitle = "Longer sessions & gentle fade-out",
            timerSessionComplete = "Session complete",
            timerReset = "Reset timer", timerStartSession = "Start session",
            timerActiveSequence = "ACTIVE PROGRAM SEQUENCE",
            timerDuration = "SESSION LENGTH", timerEndless = "Endless ∞",
            timerMinutesUnit = "minutes",
            timerFrequencyJourney = "Frequency journey (session ramp)",
            timerFrequencyJourneyHint = "Glides gently from the start to the target frequency across the whole timer",
            timerTransitions = "TRANSITIONS & MEDITATION COMFORT",
            timerFadeIn = "Gentle fade-in",
            timerFadeOut = "Gentle fade-out",
            timerClosingBowl = "Closing singing bowl",
            timerClosingBowlHint = "Soft gong at the end of the session (disable for sleep)",
            timerKeepScreenOn = "Keep screen awake",
            timerKeepScreenOnHint = "Oscilloscope stays visible (audio keeps playing with the display locked)",
            timerRecordingKicker = "RECORDING / EXPORT",
            timerRecordingHint = "The recording captures exactly what you hear — including ambient and volume. WAV is lossless (16-bit), M4A saves space (AAC 192 kbit/s).",
            timerRecordStart = "Start recording", timerRecordStop = "Stop recording",
            timerSavedIn = "Saved in", timerError = "Error",
            safetyKicker = "SAFETY NOTICE",
            safetyLine1 = "Do not use if you have epilepsy or any other seizure disorder,",
            safetyLine2 = "an implanted pacemaker or defibrillator,",
            safetyLine3 = "are pregnant, or have an acute psychiatric condition.",
            safetyLine4 = "Never listen to delta, theta or epsilon programs in road traffic",
            safetyLine5 = "or while operating machinery.",
            safetyVolumeHint = "Listen quietly — 60 % volume is plenty. Stop immediately if you feel unwell, dizzy or get a headache.",

            scopeLive = "LIVE · 44.1kHz", scopeReady = "READY · PREVIEW",
            scopeSum = "Sum", scopeEnvelope = "Envelope",
            scopeTimebaseZoom = "Timebase zoom",
            scopeFreeze = "Freeze oscilloscope", scopeResume = "Resume oscilloscope",
            scopeHold = "Hold", scopeLiveShort = "Live",
            curvePhases = "PHASES", curveMinutes = "min",

            silence = "SILENT", ambientLabel = "AMBIENT",
            unitMinutesShort = "min", unitMinutesLong = "minutes",
            unitHz = "Hz", statusPhase = "Phase",
            extra = GuideAndTransferStrings.EN
        )
    }

    // ------------------------------------------------------------------
    // Sätze mit variablen Teilen (Wortstellung unterscheidet sich)
    // ------------------------------------------------------------------

    /** Kopfzeile der Pack-Übersicht, z. B. „38 kuratierte Mehrphasen-Presets — 9 Kategorien". */
    fun packsHeader(presets: Int, categories: Int): String =
        if (isEnglish)
            "$presets curated multi-phase presets — $categories categories"
        else
            "$presets kuratierte Mehrphasen-Presets — $categories Kategorien"

    /** Anzahl Phasen und Gesamtdauer, z. B. „4 Phasen · Gesamt 40 Min". */
    fun stageCount(total: Int, stages: Int): String =
        if (isEnglish)
            "$stages stages · $total min total"
        else
            "$stages Phasen · Gesamt $total Min"

    /** Detailzeile einer Phase im Editor. */
    fun stageRow(minutes: Int, range: String, carrier: Int): String =
        if (isEnglish)
            "$minutes min · $range · carrier $carrier Hz"
        else
            "$minutes Min · $range · Träger $carrier Hz"

    /** Laufzeitanzeige eines Programms, z. B. „40 Min · 4 Phasen". */
    fun programRuntime(minutes: Int, stages: Int): String =
        if (isEnglish)
            "$minutes min · $stages stages"
        else
            "$minutes Min · $stages Phasen"

    /** Schrittanzeige im Onboarding-Guide, z. B. „Schritt 2 von 5". */
    fun guideStepCounter(stepOneBased: Int, total: Int): String =
        if (isEnglish)
            "Step $stepOneBased of $total"
        else
            "Schritt $stepOneBased von $total"

    /** Bestätigung beim Import aus einer JSON-Datei. */
    fun jsonImportedSummary(count: Int, firstName: String): String =
        if (isEnglish) {
            if (count == 1) "Program \"$firstName\" imported"
            else "$count programs imported from JSON"
        } else {
            if (count == 1) "Programm „$firstName“ importiert"
            else "$count Programme aus JSON importiert"
        }

    fun editorPreviewLabel(stageLabel: String): String =
        if (isEnglish) "Preview: $stageLabel" else "Vorschau: $stageLabel"

    fun editorSavedNotice(name: String): String =
        if (isEnglish) "Program \"$name\" saved" else "Programm „$name“ gespeichert"

    fun editorDefaultProgramName(minutes: Int): String =
        if (isEnglish) "Custom Program ($minutes min)" else "Eigenes Programm ($minutes Min)"

    fun editorDefaultProgramDesc(stages: Int, minutes: Int): String =
        if (isEnglish) "Custom $stages-stage program ($minutes min)."
        else "Selbst erstelltes $stages-Phasen-Programm ($minutes Min)."

    fun editorCustomVersionName(baseName: String): String =
        if (isEnglish) "$baseName (Custom)" else "$baseName (Eigene Version)"

    fun editorSmoothedNotice(): String =
        if (isEnglish) "Stage transitions smoothly linked" else "Übergänge nahtlos verbunden"

    fun editorUndoneNotice(): String =
        if (isEnglish) "Undid last change" else "Letzte Änderung rückgängig gemacht"

    fun editorTemplateAppliedNotice(templateName: String): String =
        if (isEnglish) "Template \"$templateName\" loaded" else "Vorlage „$templateName“ geladen"
}

/**
 * Ausgelagerte Textgruppe für Onboarding-Guide & JSON-Datei-Transfer,
 * damit der Primärkonstruktor von [Strings] sicher unter dem JVM-Limit von 255 Parametern bleibt.
 */
data class GuideAndTransferStrings(
    val guideOpenDescription: String,
    val guideBadge: String,
    val guideSkip: String,
    val guideBack: String,
    val guideNext: String,
    val guideFinish: String,
    val guideTryInteractive: String,
    val guideWelcomeTitle: String,
    val guideWelcomeBody: String,
    val guideWelcomeHighlight: String,
    val guideScopeTitle: String,
    val guideScopeBody: String,
    val guideScopeHint: String,
    val guideMixerTitle: String,
    val guideMixerBody: String,
    val guideMixerHint: String,
    val guideCrossfaderTitle: String,
    val guideCrossfaderBody: String,
    val guideCrossfaderHint: String,
    val guideReadyTitle: String,
    val guideReadyBody: String,
    val guideReadyHighlight: String,
    val jsonImportFileAction: String,
    val jsonExportOwnAction: String,
    val jsonSaveFileAction: String,
    val jsonShareFileAction: String,
    val jsonCopyClipboardAction: String,
    val jsonExportOwnTitle: String,
    val jsonExportOwnMessage: String,
    val jsonNoOwnToExport: String,
    val jsonExportDialogTitle: String,
    val jsonExportDialogHint: String,
    val jsonImportChooseFile: String,
    val jsonImportOrPaste: String,
    val jsonSavedFileSuccess: String,
    val jsonFileErrorPrefix: String,
    val jsonShareChooserTitle: String,
    val zipExportOwnAction: String,
    val modeKeepLabel: String,
    val modeKeepHint: String,
    val modeLiveOverride: String,
    val modeResetDefault: String,
    val mixerQuickModeLabel: String,
    val editorEditingExisting: String,
    val editorNewDraftBadge: String,
    val editorEditingBadge: String,
    val editorUndo: String,
    val editorDuplicatePhase: String,
    val editorSmoothLink: String,
    val editorTemplatesKicker: String,
    val editorHoldFlat: String,
    val editorStopPreview: String,
    val editorSaveAsCopy: String,
    val editorResetConfirmTitle: String,
    val editorResetConfirmBody: String,
    val editorResetConfirmAction: String,
    val editorDivineSphereLabel: String,
    val editorDroneSphereLabel: String,
    val editorSphereNone: String,
    val editorCurveTapHint: String,
    val editorIsoOnlyHint: String,
    val editorStepMinus: String,
    val editorStepPlus: String
) {
    companion object {
        val DE = GuideAndTransferStrings(
            guideOpenDescription = "Interaktiven Guide öffnen",
            guideBadge = "INTERAKTIVER GUIDE",
            guideSkip = "Überspringen",
            guideBack = "Zurück",
            guideNext = "Weiter",
            guideFinish = "Loslegen",
            guideTryInteractive = "LIVE AUSPROBIEREN",
            guideWelcomeTitle = "Willkommen im NeuroWave Studio",
            guideWelcomeBody = "Hier erzeugst du präzise Gehirnwellen-Frequenzen in Echtzeit — kombiniert mit räumlichen Klangwelten und einem Live-Oszilloskop. Diese kurze Tour zeigt dir Oszilloskop und Audio-Mixer direkt an der echten Oberfläche.",
            guideWelcomeHighlight = "Kopfhörer empfohlen für Binaural-Beats · Alle Regler sind jederzeit live bedienbar.",
            guideScopeTitle = "Das Live-Oszilloskop verstehen",
            guideScopeBody = "Oben im Studio siehst du die echte Stereo-Wellenform in Echtzeit. Wechsle zwischen 5 Ansichten (Überlagerung, Dual L/R, Lissajous, Spektrum, 1s-Hüllkurve), zoome in die Zeitbasis oder friere das Signal mit Hold ein.",
            guideScopeHint = "Tippe unten auf einen Modus oder Hold — das Oszilloskop oben reagiert sofort!",
            guideMixerTitle = "Audio-Mixer: Spur A & Spur B",
            guideMixerBody = "Im Mixer-Tab steuerst du beide Klang-Ebenen getrennt: Spur A regelt deine Gehirnwellen-Frequenzen, Spur B deine Naturgeräusche, Musik-Pads und Göttlichen Sphären. Mit den Stumm-Tasten hörst du jede Spur isoliert.",
            guideMixerHint = "Teste hier direkt das Stummschalten von Spur A oder Spur B — Master & L/R-Balance findest du direkt darunter.",
            guideCrossfaderTitle = "Harmonischer Equal-Power-Crossfader",
            guideCrossfaderBody = "Der Crossfader blendet stufenlos zwischen reiner Gehirnwellen-Spur (-100 %) und reiner Ambient-Spur (+100 %) über — dank Equal-Power-Kurve ohne Lautstärkeloch in der 50/50-Mitte.",
            guideCrossfaderHint = "Ziehe den Regler direkt hier, um die Balance zwischen Frequenz und Klangwelt live zu spüren.",
            guideReadyTitle = "Klangsphären & eigene Presets teilen",
            guideReadyBody = "Kombiniere Naturklänge, 52 Göttliche & Fantastische Klangsphären (Säule I–VII) und 800 fertige Programme inkl. Jubiläums-Edition (Akustische Architektur & Naturwunder), Vergessene Werkstätten & Himmelsmechanik, Akustische Mythen & Phänomene, Ungehörte Welten & Zeit-Instrumente, Einzigartige Klang-Expeditionen, Elite-Operations & Kontemplation, Präzisions- & Souveränitäts-Suites, Studio- & Spezialisten-Suites, Professional Suites, Bewusstseins-Alchemie & Emulation, Psychotherapie & Innere Arbeit, Gute Laune & Premium-Suites, Schreiben & Programmieren, Schule & Studium, Chakren & Kundalini, Intelligenz & neue Gedanken, Neuro-Lab & Frontier, Göttlich, Executive, Digital Detox, Gesundheit, Kreativität & Schlaf — oder erstelle eigene Mehrphasen-Sessions im Editor und teile sie als .json-Datei über den Dateimanager.",
            guideReadyHighlight = "Du kannst diesen Guide jederzeit über das Fragezeichen (?) oben rechts erneut öffnen.",
            jsonImportFileAction = "JSON importieren",
            jsonExportOwnAction = "Eigene als JSON",
            jsonSaveFileAction = "Als .json speichern",
            jsonShareFileAction = ".json-Datei teilen",
            jsonCopyClipboardAction = "Text kopieren",
            jsonExportOwnTitle = "Eigene Presets exportieren",
            jsonExportOwnMessage = "Speichere alle selbst erstellten Programme als .json-Datei im Dateimanager oder teile sie direkt mit anderen.",
            jsonNoOwnToExport = "Noch keine eigenen Programme vorhanden. Erstelle zuerst ein Programm im Editor.",
            jsonExportDialogTitle = "Programm als JSON exportieren",
            jsonExportDialogHint = "Speichere das Programm als .json-Datei über den Dateimanager, teile es direkt oder kopiere das JSON.",
            jsonImportChooseFile = "JSON-Datei aus Dateimanager wählen",
            jsonImportOrPaste = "Oder JSON-Text direkt einfügen:",
            jsonSavedFileSuccess = "JSON-Datei erfolgreich gespeichert",
            jsonFileErrorPrefix = "Datei-Fehler",
            jsonShareChooserTitle = "Brainwave-Preset (.json) teilen",
            zipExportOwnAction = "Eigene als ZIP",
            modeKeepLabel = "Modus behalten",
            modeKeepHint = "Behält deine Wahl (z. B. Isochron ohne Kopfhörer) auch beim Laden neuer Presets",
            modeLiveOverride = "Live angepasst",
            modeResetDefault = "Preset-Standard",
            mixerQuickModeLabel = "LIVE-MODUS (JEDERZEIT UMSCHALTBAR)",
            editorEditingExisting = "Eigenes Programm bearbeiten",
            editorNewDraftBadge = "NEUER ENTWURF",
            editorEditingBadge = "BEARBEITUNG",
            editorUndo = "Rückgängig",
            editorDuplicatePhase = "Phase duplizieren",
            editorSmoothLink = "Übergänge glätten",
            editorTemplatesKicker = "SCHNELLSTART-VORLAGEN",
            editorHoldFlat = "= Start (Halten)",
            editorStopPreview = "Vorschau stoppen",
            editorSaveAsCopy = "Als Kopie",
            editorResetConfirmTitle = "Entwurf zurücksetzen?",
            editorResetConfirmBody = "Alle ungespeicherten Änderungen im aktuellen Entwurf werden verworfen.",
            editorResetConfirmAction = "Zurücksetzen",
            editorDivineSphereLabel = "Göttliche Sphäre (Vol. 6, optional)",
            editorDroneSphereLabel = "Dark-Space-Drohne (Vol. 5, optional)",
            editorSphereNone = "Keine (Standard-Ambient)",
            editorCurveTapHint = "Tippe eine Phase in der Kurve an, um sie direkt zu bearbeiten",
            editorIsoOnlyHint = "Wirksam bei Isochron & Kombi",
            editorStepMinus = "Verringern",
            editorStepPlus = "Erhöhen"
        )

        val EN = GuideAndTransferStrings(
            guideOpenDescription = "Open interactive guide",
            guideBadge = "INTERACTIVE GUIDE",
            guideSkip = "Skip",
            guideBack = "Back",
            guideNext = "Next",
            guideFinish = "Get started",
            guideTryInteractive = "TRY IT LIVE",
            guideWelcomeTitle = "Welcome to NeuroWave Studio",
            guideWelcomeBody = "Synthesize precise brainwave frequencies in real time — blended with spatial soundscapes and a live oscilloscope. This short tour walks you through the oscilloscope and audio mixer right on the live interface.",
            guideWelcomeHighlight = "Headphones recommended for binaural beats · Every control works live at any time.",
            guideScopeTitle = "Reading the Live Oscilloscope",
            guideScopeBody = "At the top of the Studio tab you see the real stereo waveform in real time. Switch between 5 views (Superposition, Dual L/R, Lissajous, Spectrum, 1s Envelope), zoom the timebase, or freeze the trace with Hold.",
            guideScopeHint = "Tap a mode or Hold below — the oscilloscope above reacts immediately!",
            guideMixerTitle = "Audio Mixer: Channel A & Channel B",
            guideMixerBody = "In the Mixer tab you control both layers independently: Channel A drives your brainwave frequencies, while Channel B controls nature sounds, composed music, and Divine Spheres. Use mute buttons to audition either track solo.",
            guideMixerHint = "Try muting Channel A or Channel B right here — Master volume and L/R balance sit directly below.",
            guideCrossfaderTitle = "Harmonic Equal-Power Crossfader",
            guideCrossfaderBody = "The crossfader blends smoothly between pure brainwave tone (-100%) and pure ambient soundscape (+100%) — using an equal-power curve so the 50/50 center never drops in volume.",
            guideCrossfaderHint = "Drag the slider right here to feel the balance between frequency and soundscape live.",
            guideReadyTitle = "Sound Spheres & Preset Sharing",
            guideReadyBody = "Combine nature layers, 52 Divine & Fantastical Sound Spheres (Pillars I–VII), and 800 built-in programs including Jubilee Edition (Acoustic Architecture & Natural Wonders), Forgotten Workshops & Celestial Mechanics, Acoustic Myths & Phenomena, Unheard Worlds & Time Instruments, Unique Sonic Expeditions, Elite Operations & Contemplation, Precision Craft & Sovereignty Suites, Studio & Specialist Suites, Professional Suites, Altered States & Emulation, Psychotherapy & Inner Work, Good Mood & Premium Suites, Writing & Coding, School & Study, Chakras & Kundalini, Intelligence & New Ideas, Neuro-Lab & Frontier, Divine, Executive, Digital Detox, Health, Creativity & Sleep — or craft your own multi-stage sessions in the Editor and share them as .json files through your file manager.",
            guideReadyHighlight = "You can reopen this guide anytime via the question mark (?) button in the top bar.",
            jsonImportFileAction = "Import JSON",
            jsonExportOwnAction = "Own as JSON",
            jsonSaveFileAction = "Save as .json",
            jsonShareFileAction = "Share .json file",
            jsonCopyClipboardAction = "Copy text",
            jsonExportOwnTitle = "Export custom presets",
            jsonExportOwnMessage = "Save all your custom programs as a .json file in the file manager or share them directly with others.",
            jsonNoOwnToExport = "No custom programs yet. Create a program in the Editor first.",
            jsonExportDialogTitle = "Export program as JSON",
            jsonExportDialogHint = "Save the program as a .json file via the file manager, share it directly, or copy the JSON.",
            jsonImportChooseFile = "Choose .json file from file manager",
            jsonImportOrPaste = "Or paste JSON text directly:",
            jsonSavedFileSuccess = "JSON file saved successfully",
            jsonFileErrorPrefix = "File error",
            jsonShareChooserTitle = "Share brainwave preset (.json)",
            zipExportOwnAction = "Own as ZIP",
            modeKeepLabel = "Keep my mode",
            modeKeepHint = "Keeps your chosen mode (e.g. Isochronic without headphones) even when loading new presets",
            modeLiveOverride = "Live override",
            modeResetDefault = "Preset default",
            mixerQuickModeLabel = "LIVE MODE (SWITCHABLE ANYTIME)",
            editorEditingExisting = "Edit custom program",
            editorNewDraftBadge = "NEW DRAFT",
            editorEditingBadge = "EDITING",
            editorUndo = "Undo",
            editorDuplicatePhase = "Duplicate stage",
            editorSmoothLink = "Smooth transitions",
            editorTemplatesKicker = "QUICK-START TEMPLATES",
            editorHoldFlat = "= Start (Hold)",
            editorStopPreview = "Stop preview",
            editorSaveAsCopy = "Save as copy",
            editorResetConfirmTitle = "Reset draft?",
            editorResetConfirmBody = "All unsaved changes in the current draft will be discarded.",
            editorResetConfirmAction = "Reset",
            editorDivineSphereLabel = "Divine Sphere (Vol. 6, optional)",
            editorDroneSphereLabel = "Dark Space Drone (Vol. 5, optional)",
            editorSphereNone = "None (default ambient)",
            editorCurveTapHint = "Tap any stage on the curve to edit it directly",
            editorIsoOnlyHint = "Active in Isochronic & Hybrid",
            editorStepMinus = "Decrease",
            editorStepPlus = "Increase"
        )
    }
}
