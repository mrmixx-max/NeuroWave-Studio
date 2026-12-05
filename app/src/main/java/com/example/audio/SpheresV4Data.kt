package com.example.audio

/**
 * DIE 23 HARMONISCHEN SOLFEGGIO-SPHAEREN (Vol. 4).
 *
 * AUS EINER QUELLE ERZEUGT (tools/gen_v4.py). Nicht von Hand aendern -
 * die Rust-Fassung wird aus derselben Tabelle erzeugt.
 */
enum class SolfeggioSphereV4(
    val id: String,
    val displayName: String,
    val displayNameEn: String,
    val hz: Float,
    val topology: String
) {
    SAMT_174("SAMT_174", "Samt-Fundament", "Velvet Foundation", 174.0f, "warm_sub"),
    BERNSTEIN_174("BERNSTEIN_174", "Bernstein-Kathedrale", "Amber Cathedral", 174.0f, "just_triad"),
    NEKTAR_285("NEKTAR_285", "Zell-Nektar", "Cell Nectar", 285.0f, "vowel_morph"),
    PERLEN_285("PERLEN_285", "Perlen-Harmonika", "Pearl Harmonica", 285.0f, "glass_swell"),
    ERDGOLD_396("ERDGOLD_396", "Erdgold-Pad", "Earth Gold Pad", 396.0f, "tape_pad"),
    ABENDROT_396("ABENDROT_396", "Abendrot-Welle", "Sunset Wave", 396.0f, "add9_wave"),
    HORIZONT_417("HORIZONT_417", "Wandel-Horizont", "Change Horizon", 417.0f, "filter_bloom"),
    SEIDE_417("SEIDE_417", "Seiden-Äther", "Silk Ether", 417.0f, "warm_fm"),
    ELYSIUM_432("ELYSIUM_432", "Elysium-Kammerton", "Elysium Concert Pitch", 432.0f, "harmonic_ladder"),
    SOLARIS_528("SOLARIS_528", "Goldene Solaris", "Golden Solaris", 528.0f, "shimmer_gold"),
    ENGELCHOR_528("ENGELCHOR_528", "Licht-Chor", "Light Choir", 528.0f, "soft_cluster"),
    KRISTALL_528("KRISTALL_528", "Kristall-Garten", "Crystal Garden", 528.0f, "bell_drops"),
    HERZKLANG_639("HERZKLANG_639", "Herz-Resonanz", "Heart Resonance", 639.0f, "bilateral_sway"),
    HARFE_639("HARFE_639", "Äther-Harfe", "Aether Harp", 639.0f, "penta_pluck"),
    AZUR_741("AZUR_741", "Azur-Klarheit", "Azure Clarity", 741.0f, "air_breath"),
    DIAMANT_741("DIAMANT_741", "Diamant-Fokus", "Diamond Focus", 741.0f, "pure_halo"),
    STERNENTOR_852("STERNENTOR_852", "Sternentor-Äther", "Stargate Ether", 852.0f, "veil_formant"),
    TEMPEL_852("TEMPEL_852", "Goldene Klangschalen", "Golden Singing Bowls", 852.0f, "bowl_harmonics"),
    KRONENLICHT_963("KRONENLICHT_963", "Kronen-Licht", "Crown Light", 963.0f, "crown_shimmer"),
    NIRVANA_963("NIRVANA_963", "Platin-Stille", "Platinum Silence", 963.0f, "soft_veil"),
    OM_KOSMOS_136("OM_KOSMOS_136", "Om-Urklang", "Om Primordial", 136.1f, "cosmic_fifth"),
    GAIA_125("GAIA_125", "Schumann-Sphäre", "Schumann Sphere", 125.28f, "gaia_harmonics"),
    PHI_GOLD_414("PHI_GOLD_414", "Goldener Schnitt", "Golden Ratio", 414.2f, "phi_float"),
    ;

    fun label(useEnglish: Boolean): String = if (useEnglish) displayNameEn else displayName

    companion object {
        val ALL: List<SolfeggioSphereV4> = entries.toList()

        fun fromId(id: String): SolfeggioSphereV4? =
            ALL.firstOrNull { it.id == id || it.name == id }
    }
}
