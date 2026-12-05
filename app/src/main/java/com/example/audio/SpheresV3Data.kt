package com.example.audio

/**
 * DIE 23 SOLFEGGIO AMBIENT DRONE SPHAEREN (Vol. 3).
 *
 * AUS EINER QUELLE ERZEUGT (tools/gen_v3.py). Nicht von Hand aendern -
 * die Rust-Fassung wird aus derselben Tabelle erzeugt.
 */
enum class SolfeggioSphereV3(
    val id: String,
    val displayName: String,
    val displayNameEn: String,
    val hz: Float,
    val topology: String
) {
    OBSIDIAN_174("OBSIDIAN_174", "Obsidian-Fundament", "Obsidian Foundation", 174.0f, "sub_harmonic"),
    BASALT_174("BASALT_174", "Basalt-Kathedrale", "Basalt Cathedral", 174.0f, "comb_brown"),
    ZELLMATRIX_285("ZELLMATRIX_285", "Zell-Matrix-Äther", "Cell Matrix Ether", 285.0f, "formant_morph"),
    QUARZ_285("QUARZ_285", "Quarz-Regeneration", "Quartz Regeneration", 285.0f, "glass_harmonica"),
    ERDBEFREIUNG_396("ERDBEFREIUNG_396", "Erd-Befreiung", "Earth Liberation", 396.0f, "tape_drone"),
    KATHARSIS_396("KATHARSIS_396", "Tiefen-Katharsis", "Deep Catharsis", 396.0f, "resonant_noise"),
    WANDEL_417("WANDEL_417", "Wandel-Horizont", "Change Horizon", 417.0f, "shepard_drift"),
    KINETIK_417("KINETIK_417", "Kinetik-Nebel", "Kinetic Mist", 417.0f, "fm_pad"),
    KOSMOS_432("KOSMOS_432", "Kosmischer Kammerton", "Cosmic Concert Pitch", 432.0f, "harmonic_series"),
    SOLARIS_528("SOLARIS_528", "DNA-Solaris", "DNA Solaris", 528.0f, "shimmer_fdn"),
    SMARAGD_528("SMARAGD_528", "Smaragd-Chor", "Emerald Choir", 528.0f, "detune_cluster"),
    LICHTVEKTOR_528("LICHTVEKTOR_528", "Licht-Vektor", "Light Vector", 528.0f, "stereo_detune"),
    RESONANZ_639("RESONANZ_639", "Resonanz-Brücke", "Resonance Bridge", 639.0f, "bilateral_pendulum"),
    HARMONIE_639("HARMONIE_639", "Harmonie-Dom", "Harmony Dome", 639.0f, "karplus_cloud"),
    PRISMA_741("PRISMA_741", "Intuition-Prisma", "Intuition Prism", 741.0f, "resonant_sweep"),
    VAKUUM_741("VAKUUM_741", "Klarheits-Vakuum", "Clarity Vacuum", 741.0f, "pure_sine"),
    AETHER_852("AETHER_852", "Drittes-Auge-Äther", "Third Eye Ether", 852.0f, "formant_breath"),
    ASTRAL_852("ASTRAL_852", "Astral-Glocken", "Astral Bells", 852.0f, "singing_bowl"),
    SINGULARITAET_963("SINGULARITAET_963", "Kronen-Singularität", "Crown Singularity", 963.0f, "cathedral_shimmer"),
    PLATIN_963("PLATIN_963", "Platin-Stille", "Platinum Silence", 963.0f, "sub_halo"),
    OM_136("OM_136", "Om-Planeten-Kern", "Om Planetary Core", 136.1f, "cosmic_sub"),
    SCHUMANN_125("SCHUMANN_125", "Schumann-Kathedrale", "Schumann Cathedral", 125.28f, "schumann_harmonics"),
    PHI_414("PHI_414", "Goldener-Schnitt-Sphäre", "Golden Ratio Sphere", 414.2f, "phi_cloud"),
    ;

    fun label(useEnglish: Boolean): String = if (useEnglish) displayNameEn else displayName

    companion object {
        val ALL: List<SolfeggioSphereV3> = entries.toList()

        fun fromId(id: String): SolfeggioSphereV3? =
            ALL.firstOrNull { it.id == id || it.name == id }
    }
}
