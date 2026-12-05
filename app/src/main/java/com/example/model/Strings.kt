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
data class Strings(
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
    val statusPhase: String
) {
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
            packsHint = "Tippe eine Karte an, um Phasen, Frequenzverlauf und Übernahme in den Studio-Modus zu sehen.",
            packDuration = "Dauer", packMethod = "Methode", packCarrier = "Träger",
            packWave = "Welle", packAmbient = "Ambient", packLevel = "Pegel",
            packPhases = "PHASEN", packClose = "Schließen", packApply = "Im Studio anwenden",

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
            divineSpheresKicker = "GÖTTLICHE KLANGSPHÄREN (VOL. 6)",
            divineSpheresSubtitle = "36 reine Naturton-Sphären mit Kathedral-Shimmer-Hall und 1,5 s Equal-Power-Überblendung.",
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
            unitHz = "Hz", statusPhase = "Phase"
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
            packsHint = "Tap a card to see its phases, frequency curve and how to transfer it to the Studio.",
            packDuration = "Duration", packMethod = "Method", packCarrier = "Carrier",
            packWave = "Wave", packAmbient = "Ambient", packLevel = "Level",
            packPhases = "PHASES", packClose = "Close", packApply = "Apply in Studio",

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
            divineSpheresKicker = "DIVINE SOUND SPHERES (VOL. 6)",
            divineSpheresSubtitle = "36 pure just-intonation spheres with cathedral shimmer reverb and 1.5 s equal-power crossfade.",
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
            unitHz = "Hz", statusPhase = "Phase"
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
}
