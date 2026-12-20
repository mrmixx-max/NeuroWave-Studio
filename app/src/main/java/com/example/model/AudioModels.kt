package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BandAlphaColor
import com.example.ui.theme.BandBetaColor
import com.example.ui.theme.BandDeltaColor
import com.example.ui.theme.BandEpsilonColor
import com.example.ui.theme.BandGammaColor
import com.example.ui.theme.BandThetaColor
import java.util.Locale

enum class BrainwaveBand(
    val displayName: String,
    val rangeLabel: String,
    val minHz: Float,
    val maxHz: Float,
    val defaultBeatHz: Float,
    val defaultCarrierHz: Float,
    val shortEffect: String,
    val color: Color,
    val rangeLabelEn: String = rangeLabel,
    val shortEffectEn: String = shortEffect
) {
    EPSILON(
        displayName = "Epsilon",
        rangeLabel = "0,1 – 0,5 Hz",
        minHz = 0.1f,
        maxHz = 0.5f,
        defaultBeatHz = 0.3f,
        defaultCarrierHz = 136.1f,
        shortEffect = "Tiefe Stille, ekstatische Meditation & Bewusstseinsweite",
        color = BandEpsilonColor,
        rangeLabelEn = "0.1 – 0.5 Hz",
        shortEffectEn = "Deep stillness, meditative immersion & spacious awareness"
    ),
    DELTA(
        displayName = "Delta",
        rangeLabel = "0,5 – 4,0 Hz",
        minHz = 0.5f,
        maxHz = 4.0f,
        defaultBeatHz = 2.5f,
        defaultCarrierHz = 174f,
        shortEffect = "Tiefschlaf, körperliche Regeneration & Tiefenentspannung",
        color = BandDeltaColor,
        rangeLabelEn = "0.5 – 4.0 Hz",
        shortEffectEn = "Deep sleep, physical recovery & profound rest"
    ),
    THETA(
        displayName = "Theta",
        rangeLabel = "4,0 – 8,0 Hz",
        minHz = 4.0f,
        maxHz = 8.0f,
        defaultBeatHz = 6.3f,
        defaultCarrierHz = 210f,
        shortEffect = "Tiefe Meditation, Intuition, Kreativität & Traumzustand",
        color = BandThetaColor,
        rangeLabelEn = "4.0 – 8.0 Hz",
        shortEffectEn = "Deep meditation, intuition, creativity & dreamlike calm"
    ),
    ALPHA(
        displayName = "Alpha",
        rangeLabel = "8,0 – 13,0 Hz",
        minHz = 8.0f,
        maxHz = 13.0f,
        defaultBeatHz = 10.0f,
        defaultCarrierHz = 256f,
        shortEffect = "Wache Entspannung, Stressabbau, Flow & Lernbereitschaft",
        color = BandAlphaColor,
        rangeLabelEn = "8.0 – 13.0 Hz",
        shortEffectEn = "Relaxed alertness, stress relief, flow & receptive learning"
    ),
    BETA(
        displayName = "Beta",
        rangeLabel = "13,0 – 30,0 Hz",
        minHz = 13.0f,
        maxHz = 30.0f,
        defaultBeatHz = 18.0f,
        defaultCarrierHz = 320f,
        shortEffect = "Analytischer Fokus, Wachheit, Konzentration & Energie",
        color = BandBetaColor,
        rangeLabelEn = "13.0 – 30.0 Hz",
        shortEffectEn = "Analytical focus, alertness, concentration & active drive"
    ),
    GAMMA(
        displayName = "Gamma",
        rangeLabel = "30,0 – 100 Hz",
        minHz = 30.0f,
        maxHz = 100.0f,
        defaultBeatHz = 40.0f,
        defaultCarrierHz = 432f,
        shortEffect = "Höchstleistung, kognitive Synthese & neuronale Kohärenz",
        color = BandGammaColor,
        rangeLabelEn = "30.0 – 100 Hz",
        shortEffectEn = "Peak clarity, cognitive synthesis & neural coherence"
    );

    fun range(lang: Lang): String = if (lang.isEnglish) rangeLabelEn else rangeLabel
    fun effect(lang: Lang): String = if (lang.isEnglish) shortEffectEn else shortEffect

    companion object {
        fun fromBeatHz(hz: Float): BrainwaveBand = when {
            hz < 0.5f -> EPSILON
            hz < 4.0f -> DELTA
            hz < 8.0f -> THETA
            hz < 13.0f -> ALPHA
            hz < 30.0f -> BETA
            else -> GAMMA
        }
    }
}

enum class EntrainmentMode(
    val displayName: String,
    val shortName: String,
    val description: String,
    val requiresHeadphones: Boolean,
    val displayNameEn: String = displayName,
    val shortNameEn: String = shortName,
    val descriptionEn: String = description
) {
    BINAURAL(
        displayName = "Binaurale Beats",
        shortName = "Binaural",
        description = "Zwei leicht versetzte Frequenzen (L & R) erzeugen eine sanfte mentale Schwebung im Gehirn.",
        requiresHeadphones = true,
        displayNameEn = "Binaural Beats",
        shortNameEn = "Binaural",
        descriptionEn = "Two slightly offset frequencies (L & R) create a gentle internal beat perception with headphones."
    ),
    ISOCHRONIC(
        displayName = "Isochrone Töne",
        shortName = "Isochron",
        description = "Präzise rhythmische Amplituden-Pulse in der Zielfrequenz — besonders stark und ohne Kopfhörer wirksam.",
        requiresHeadphones = false,
        displayNameEn = "Isochronic Tones",
        shortNameEn = "Isochronic",
        descriptionEn = "Crisp rhythmic amplitude pulses at the target frequency — clear and effective even without headphones."
    ),
    MONAURAL(
        displayName = "Monaurale Beats",
        shortName = "Monaural",
        description = "Beide Sinuswellen werden akustisch auf beiden Kanälen überlagert für eine klare physische Schwebung.",
        requiresHeadphones = false,
        displayNameEn = "Monaural Beats",
        shortNameEn = "Monaural",
        descriptionEn = "Both sine tones are summed acoustically on both channels for a warm physical beat without headphones."
    ),
    BILATERAL(
        displayName = "Bilateral 3D-Pan",
        shortName = "Bilateral",
        description = "Sanfte räumliche Links-Rechts-Bewegung im Rhythmus der Gehirnwellenfrequenz für tiefe Balance.",
        requiresHeadphones = true,
        displayNameEn = "Bilateral 3D Pan",
        shortNameEn = "Bilateral",
        descriptionEn = "Smooth spatial left-right panning in sync with the target frequency for soothing balance."
    ),
    HYBRID(
        displayName = "Kombiniert (Binaural + Isochron)",
        shortName = "Kombiniert",
        description = "Kombiniert binaurale Phasenverschiebung mit sanften isochronen Pulsen für maximale Tiefenwirkung.",
        requiresHeadphones = true,
        displayNameEn = "Combined (Binaural + Isochronic)",
        shortNameEn = "Combined",
        descriptionEn = "Blends binaural phase offset with soft isochronic pulses for deep, enveloping entrainment."
    );

    fun name(lang: Lang): String = if (lang.isEnglish) displayNameEn else displayName
    fun short(lang: Lang): String = if (lang.isEnglish) shortNameEn else shortName
    fun description(lang: Lang): String = if (lang.isEnglish) descriptionEn else description
}

enum class CarrierWaveform(
    val displayName: String,
    val description: String,
    val displayNameEn: String = displayName,
    val descriptionEn: String = description
) {
    SINE(
        displayName = "Reiner Sinus",
        description = "Kristallklar ohne Obertöne",
        displayNameEn = "Pure Sine",
        descriptionEn = "Crystal clear without overtones"
    ),
    WARM_SINE(
        displayName = "Warm-Sinus",
        description = "Sanfte analoge Oberton-Wärme",
        displayNameEn = "Warm Sine",
        descriptionEn = "Gentle analogue overtone warmth"
    ),
    TRIANGLE(
        displayName = "Weiches Dreieck",
        description = "Sanfte ungerade Harmonische",
        displayNameEn = "Soft Triangle",
        descriptionEn = "Soft odd harmonics"
    ),
    SINGING_BOWL(
        displayName = "Klangschale",
        description = "Tibetische Oberton-Teiltöne",
        displayNameEn = "Singing Bowl",
        descriptionEn = "Tibetan overtone partials"
    );

    fun name(lang: Lang): String = if (lang.isEnglish) displayNameEn else displayName
    fun description(lang: Lang): String = if (lang.isEnglish) descriptionEn else description
}

enum class OscilloscopeMode(
    val displayName: String,
    val shortLabel: String
) {
    SUPERPOSITION("Frequenz-Überlagerung", "Überlagerung"),
    DUAL_STEREO("Dual L/R Audio", "Dual L/R"),
    LISSAJOUS("Lissajous X-Y", "Lissajous"),
    SPECTRUM_AURA("Spektrum & Aura", "Spektrum"),
        /// Hüllkurve über rund eine Sekunde — macht Beat und isochrone Pulse sichtbar
        ENVELOPE("Hüllkurve 1 s", "Hüllkurve")
    }

enum class PresetCategory(val label: String) {
    ALL("Alle"),
    FAVORITES("Favoriten"),
    EPSILON("Epsilon"),
    DELTA("Delta"),
    THETA("Theta"),
    ALPHA("Alpha"),
    BETA("Beta"),
    GAMMA("Gamma"),
    SCHUMANN("Schumann"),
    SOLFEGGIO("Solfeggio"),
    CUSTOM("Eigene")
}

/**
 * Curated thematic categories for multi-stage BrainwavePreset programs.
 */
enum class ProgramCategory(
    val displayName: String,
    val shortLabel: String,
    val accentColor: Color,
    val displayNameEn: String = "",
    val shortLabelEn: String = ""
) {
    EXECUTIVE("Geschäftsleute & Executive Focus", "Executive", BandBetaColor,
        "Business & Executive Focus", "Executive"),
    COGNITION("Intelligenz, Lernen & Kognition", "Kognition", BandGammaColor,
        "Intelligence, Learning & Cognition", "Cognition"),
    ENERGY("Anregend, Energie & Tatkraft", "Energie", Color(0xFFFF8C42),
        "Stimulating, Energy & Drive", "Energy"),
    MEDITATION("Meditation & Bewusstsein", "Meditation", BandThetaColor,
        "Meditation & Consciousness", "Meditation"),
    SLEEP("Schlaf & Tiefenregeneration", "Schlaf", BandDeltaColor,
        "Sleep & Deep Regeneration", "Sleep"),
    MOOD("Stimmung & Balance", "Balance", BandAlphaColor,
        "Mood & Balance", "Balance"),
    HEALTH("Gesundheit & Regeneration", "Gesundheit", Color(0xFF22D3A6),
        "Health & Vitality", "Health"),
    DIGITAL_DETOX("Digital Detox & Reiz-Pause", "Digital Detox", Color(0xFF38BDF8),
        "Digital Detox & Unplug", "Digital Detox"),

    // --- Kategorien der Expansion Packs (identisch zur Windows-Fassung) ---
    LEADERSHIP("Führung & Verantwortung", "Führung", Color(0xFF9C6ADE),
        "Leadership & Responsibility", "Leadership"),
    SOVEREIGN("Souveränität & Wirkmacht", "Souverän", Color(0xFFD4AF37),
        "Sovereignty & Command", "Sovereign"),
    FOCUS("Fokus & Tiefe Arbeit", "Fokus", Color(0xFF4A90D9),
        "Focus & Deep Work", "Focus"),
    LEARNING("Lernen & Aufnahme", "Lernen", BandGammaColor,
        "Learning & Intake", "Learning"),
    DEPTH("Tiefe & Innenschau", "Tiefe", Color(0xFF6B7FD7),
        "Depth & Inner Work", "Depth"),
    CREATIVITY("Kreativität & Ideenfluss", "Kreativität", Color(0xFF00BFA5),
        "Creativity & Idea Flow", "Creativity"),
    EQUILIBRIUM("Ausgleich & Balance", "Ausgleich", BandAlphaColor,
        "Equilibrium & Balance", "Balance"),
    FLOW("Flow & mühelose Spitzenleistung", "Flow", Color(0xFF2ED47A),
        "Flow & Effortless Peak", "Flow"),
    GOETTLICH("Göttlich", "Göttlich", Color(0xFFF5C97B),
        "Divine", "Divine"),
    FRONTIER("Neuro-Lab & Frontier", "Frontier", Color(0xFF00E5FF),
        "Neuro-Lab & Frontier", "Frontier"),
    CHAKRA("Chakren & Kundalini", "Chakren", Color(0xFFE056FD),
        "Chakras & Kundalini", "Chakras"),
    ALCHEMIE("Bewusstseins-Alchemie & Emulation", "Alchemie", Color(0xFFC084FC),
        "Altered States & Emulation", "Altered"),
    THERAPIE("Psychotherapie & Innere Arbeit", "Therapie", Color(0xFF2DD4BF),
        "Psychotherapy & Inner Work", "Therapy");

    /** Anzeigename in der gewählten Sprache. */
    fun label(lang: Lang): String =
        if (lang.isEnglish && displayNameEn.isNotBlank()) displayNameEn else displayName

    /** Kurzform für Filterleisten. */
    fun short(lang: Lang): String =
        if (lang.isEnglish && shortLabelEn.isNotBlank()) shortLabelEn else shortLabel
}

/**
 * Default ambient masking sound option associated with a BrainwavePreset.
 */
enum class DefaultAmbientSound(val displayName: String) {
    NONE("Kein Ambient (Pur)"),
    OCEAN("Ozeanbrandung"),
    RAIN("Sommernacht-Regen"),
    WIND("Bergwind & Wald"),
    FIRE("Knisterndes Lagerfeuer"),
    PINK_NOISE("Rosa Rauschen"),
    BROWN_NOISE("Dunkles Braunrauschen"),
    CELESTIAL_PAD("Sphärenklang (Ambient-Pad)"),
    AETHER_HARP("Äther-Harfe"),
    TEMPLE_BOWLS("Tempel-Klangschalen"),
    HARMONIC_DRONE("Generativer Tiefen-Drone"),
    // --- Zusätzliche Drone-Klangwelten ---
    SPACE_DRONE("Weltraum-Drohne"),
    MONOCHORD("Tibetisches Monochord"),
    CATHEDRAL_ORGAN("Kathedralen-Orgel"),
    DEEP_GONG("Tiefer Gong"),
    CHOIR_DRONE("Chor-Drone"),
    CRYSTAL("Kristall-Klang"),
    CYBERPUNK("Blade-Runner-Fläche");

    /** Englische Bezeichnung (für die englische App-Variante). */
    val displayNameEn: String
        get() = when (this) {
            NONE -> "No ambience (pure)"
            OCEAN -> "Ocean surf"
            RAIN -> "Summer night rain"
            WIND -> "Mountain wind & forest"
            FIRE -> "Crackling campfire"
            PINK_NOISE -> "Pink noise"
            BROWN_NOISE -> "Dark brown noise"
            CELESTIAL_PAD -> "Celestial pad"
            AETHER_HARP -> "Aether harp"
            TEMPLE_BOWLS -> "Temple singing bowls"
            HARMONIC_DRONE -> "Generative deep drone"
            SPACE_DRONE -> "Deep space drone"
            MONOCHORD -> "Tibetan monochord"
            CATHEDRAL_ORGAN -> "Cathedral organ"
            DEEP_GONG -> "Deep gong"
            CHOIR_DRONE -> "Choir drone"
            CRYSTAL -> "Crystal shimmer"
            CYBERPUNK -> "Blade Runner pad"
        }

    fun toAmbientLayers(): AmbientLayers = when (this) {
        NONE -> AmbientLayers(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)
        OCEAN -> AmbientLayers(ocean = 0.62f, celestialPad = 0.25f, templeBowls = 0.10f)
        RAIN -> AmbientLayers(rain = 0.65f, brownNoise = 0.18f, celestialPad = 0.15f, ocean = 0f, templeBowls = 0f)
        WIND -> AmbientLayers(wind = 0.58f, templeBowls = 0.22f, ocean = 0f, celestialPad = 0.18f)
        FIRE -> AmbientLayers(fire = 0.64f, harmonicDrone = 0.26f, ocean = 0f, celestialPad = 0f, templeBowls = 0f)
        PINK_NOISE -> AmbientLayers(pinkNoise = 0.52f, celestialPad = 0.22f, ocean = 0f, templeBowls = 0f)
        BROWN_NOISE -> AmbientLayers(brownNoise = 0.68f, harmonicDrone = 0.18f, ocean = 0f, celestialPad = 0f, templeBowls = 0f)
        CELESTIAL_PAD -> AmbientLayers(celestialPad = 0.65f, aetherHarp = 0.22f, ocean = 0.12f, templeBowls = 0f)
        AETHER_HARP -> AmbientLayers(aetherHarp = 0.58f, celestialPad = 0.32f, ocean = 0f, templeBowls = 0.12f)
        TEMPLE_BOWLS -> AmbientLayers(templeBowls = 0.62f, harmonicDrone = 0.32f, wind = 0.18f, ocean = 0f, celestialPad = 0f)
        HARMONIC_DRONE -> AmbientLayers(harmonicDrone = 0.62f, celestialPad = 0.28f, brownNoise = 0.16f, ocean = 0f, templeBowls = 0f)
        // --- Zusätzliche Drone-Klangwelten ---
        SPACE_DRONE -> AmbientLayers(spaceDrone = 0.72f, harmonicDrone = 0.30f, crystal = 0.10f, ocean = 0f, celestialPad = 0f, templeBowls = 0f)
        MONOCHORD -> AmbientLayers(monochord = 0.68f, harmonicDrone = 0.24f, deepGong = 0.14f, ocean = 0f, celestialPad = 0f, templeBowls = 0f)
        CATHEDRAL_ORGAN -> AmbientLayers(cathedralOrgan = 0.66f, choirDrone = 0.24f, crystal = 0.12f, ocean = 0f, celestialPad = 0f, templeBowls = 0f)
        DEEP_GONG -> AmbientLayers(deepGong = 0.64f, harmonicDrone = 0.28f, spaceDrone = 0.22f, ocean = 0f, celestialPad = 0f, templeBowls = 0f)
        CHOIR_DRONE -> AmbientLayers(choirDrone = 0.64f, celestialPad = 0.30f, crystal = 0.16f, ocean = 0f, templeBowls = 0f)
        CRYSTAL -> AmbientLayers(crystal = 0.58f, choirDrone = 0.26f, celestialPad = 0.24f, ocean = 0f, templeBowls = 0f)
        CYBERPUNK -> AmbientLayers(cyberpunk = 0.80f, rain = 0.20f, harmonicDrone = 0.22f, ocean = 0f, celestialPad = 0f, templeBowls = 0f)
    }
}

/**
 * Single stage within a multi-stage BrainwavePreset program.
 * Supports smooth linear frequency ramping from startBeatHz -> endBeatHz across durationMinutes.
 */
data class FrequencyStage(
    val id: String,
    val label: String,
    val durationMinutes: Int,
    val startBeatHz: Float,
    val endBeatHz: Float,
    val carrierHz: Float = 200f,
    val isochronicDutyCycle: Float = 0.50f,
    val gammaPulseOverlay: Boolean = false
) {
    val averageBeatHz: Float get() = (startBeatHz + endBeatHz) * 0.5f
    val primaryBand: BrainwaveBand get() = BrainwaveBand.fromBeatHz(averageBeatHz)
    val isRamp: Boolean get() = kotlin.math.abs(startBeatHz - endBeatHz) >= 0.05f

    fun formattedRange(): String = if (isRamp) {
        String.format(Locale.GERMANY, "%.1f → %.1f Hz", startBeatHz, endBeatHz)
    } else {
        String.format(Locale.GERMANY, "%.2f Hz", startBeatHz)
    }
}

/**
 * Complete multi-stage Brainwave Program Preset (built-in or user-created in Programm-Studio).
 */
data class BrainwavePreset(
    val id: String,
    val name: String,
    val category: ProgramCategory,
    val description: String,
    val isCustom: Boolean = false,
    val mode: EntrainmentMode = EntrainmentMode.BINAURAL,
    val stages: List<FrequencyStage>,
    val defaultAmbientSound: DefaultAmbientSound = DefaultAmbientSound.CELESTIAL_PAD,
    val defaultCrossfade: Float = 0.0f,
    /** Englischer Name. Leer bedeutet: [name] gilt für beide Sprachen. */
    val nameEn: String = "",
    /** Englische Beschreibung. Leer bedeutet: [description] gilt für beide Sprachen. */
    val descriptionEn: String = "",
    /** Vol. 6: 1-basierter Index der gekoppelten DivineSphereV6 (0 = keine). */
    val divineSphereIndex: Int = 0,
    /** Vol. 5 Dark Space Drone (1-basiert, 0 = aus, 1..23). */
    val droneSphereIndex: Int = 0
) {
    /** Anzeigename in der gewählten Sprache, mit Rückfall auf Deutsch. */
    fun name(lang: Lang): String =
        if (lang.isEnglish && nameEn.isNotBlank()) nameEn else name

    /** Beschreibung in der gewählten Sprache, mit Rückfall auf Deutsch. */
    fun description(lang: Lang): String =
        if (lang.isEnglish && descriptionEn.isNotBlank()) descriptionEn else description

    val totalDurationMinutes: Int
        get() = stages.sumOf { it.durationMinutes }.coerceAtLeast(1)

    val primaryBand: BrainwaveBand
        get() {
            val longest = stages.maxByOrNull { it.durationMinutes } ?: stages.firstOrNull()
            return longest?.primaryBand ?: BrainwaveBand.ALPHA
        }

    val frequencySummary: String
        get() {
            if (stages.isEmpty()) return "–"
            val first = stages.first().startBeatHz
            val last = stages.last().endBeatHz
            val minF = stages.minOf { minOf(it.startBeatHz, it.endBeatHz) }
            val maxF = stages.maxOf { maxOf(it.startBeatHz, it.endBeatHz) }
            return when {
                stages.size == 1 && !stages.first().isRamp ->
                    String.format(Locale.GERMANY, "%.2f Hz", first)
                stages.size >= 2 && kotlin.math.abs(first - last) >= 0.5f ->
                    String.format(Locale.GERMANY, "%.1f → %.1f Hz", first, last)
                else ->
                    String.format(Locale.GERMANY, "%.1f–%.1f Hz", minF, maxF)
            }
        }
}

data class AmbientLayers(
    // Naturgeräusche (Natural Soundscapes)
    val ocean: Float = 0.25f,
    val rain: Float = 0.0f,
    val wind: Float = 0.0f,
    val fire: Float = 0.0f,
    val pinkNoise: Float = 0.0f,
    val brownNoise: Float = 0.0f,
    // Selbstkomponierte Ambient-Musik (Original Composed Ambient Music)
    val celestialPad: Float = 0.35f,
    val aetherHarp: Float = 0.0f,
    val templeBowls: Float = 0.15f,
    val harmonicDrone: Float = 0.0f,
    // Zusätzliche Drone-Klangwelten
    val spaceDrone: Float = 0.0f,
    val monochord: Float = 0.0f,
    val cathedralOrgan: Float = 0.0f,
    val deepGong: Float = 0.0f,
    val choirDrone: Float = 0.0f,
    val crystal: Float = 0.0f,
    /** Blade-Runner-/Cyberpunk-Fläche (Analog-Pad, Filter-Sweep, Sub, Glocken) */
    val cyberpunk: Float = 0.0f,
    /** Vol. 6: 1-basierter Index einer aktiven Göttlichen Klangsphäre (0 = Aus, 1..36). */
    val divineSphereIndex: Int = 0,
    /** Vol. 5 Dark Space Drone (1-basiert, 0 = aus, 1..23). */
    val droneSphereIndex: Int = 0
) {
    val hasActiveSound: Boolean
        get() = ocean > 0.005f || rain > 0.005f || wind > 0.005f || fire > 0.005f ||
            pinkNoise > 0.005f || brownNoise > 0.005f || celestialPad > 0.005f ||
            aetherHarp > 0.005f || templeBowls > 0.005f || harmonicDrone > 0.005f ||
            spaceDrone > 0.005f || monochord > 0.005f || cathedralOrgan > 0.005f ||
            deepGong > 0.005f || choirDrone > 0.005f || crystal > 0.005f ||
            cyberpunk > 0.005f || divineSphereIndex > 0 || droneSphereIndex > 0
}

data class MixerState(
    val toneVolume: Float = 0.72f,
    val ambientVolume: Float = 0.68f,
    /**
     * Harmonic Equal-Power Crossfader:
     * -1.0f = 100% Spur A (Frequenz-Generator)
     *  0.0f = 50/50 Harmonische Equal-Power Balance
     * +1.0f = 100% Spur B (Ambient & Natur)
     */
    val crossfader: Float = 0.0f,
    val masterVolume: Float = 0.85f,
    val stereoBalance: Float = 0.0f,
    val toneMuted: Boolean = false,
    val ambientMuted: Boolean = false
)

data class SessionTimerConfig(
    val durationMinutes: Int = 30,
    val isInfinite: Boolean = false,
    val fadeInSeconds: Int = 5,
    val fadeOutSeconds: Int = 10,
    val endBellEnabled: Boolean = true,
    val rampEnabled: Boolean = false,
    val rampTargetBeatHz: Float = 4.5f,
    val keepScreenOn: Boolean = true
)

data class FrequencyPreset(
    val id: String,
    val name: String,
    val beatHz: Float,
    val recommendedCarrierHz: Float,
    val band: BrainwaveBand,
    val category: PresetCategory,
    val recommendedMode: EntrainmentMode = EntrainmentMode.BINAURAL,
    val shortTag: String,
    val description: String,
    val sourceRef: String = "LunarSight",
    val isCustom: Boolean = false
)

data class AmbientScenePreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val layers: AmbientLayers,
    val crossfader: Float = 0.0f
)

data class OscilloscopeConfig(
    val mode: OscilloscopeMode = OscilloscopeMode.SUPERPOSITION,
    val timebaseZoom: Float = 1.0f,
    val showLeftWave: Boolean = true,
    val showRightWave: Boolean = true,
    val showSumWave: Boolean = true,
    val showEnvelope: Boolean = true,
    val frozen: Boolean = false
)

data class OscilloscopeSnapshot(
    val leftSamples: FloatArray = FloatArray(256),
    val rightSamples: FloatArray = FloatArray(256),
    val spectrumBins: FloatArray = FloatArray(28),
    /** Hüllkurve über rund eine Sekunde (Spitzenwert je Block) */
    val envelope: FloatArray = FloatArray(256),
    val envelopeIdx: Int = 0,
    val toneRmsL: Float = 0f,
    val toneRmsR: Float = 0f,
    val ambientRmsL: Float = 0f,
    val ambientRmsR: Float = 0f,
    val activeBeatHz: Float = 7.83f,
    val activeCarrierHz: Float = 200f,
    val phaseTimeSec: Double = 0.0,
    val beatEnvelope: Float = 0.5f,
    val isPlaying: Boolean = false
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is OscilloscopeSnapshot) return false
        return phaseTimeSec == other.phaseTimeSec &&
            isPlaying == other.isPlaying &&
            toneRmsL == other.toneRmsL &&
            ambientRmsL == other.ambientRmsL
    }

    override fun hashCode(): Int = phaseTimeSec.hashCode() * 31 + isPlaying.hashCode()
}
