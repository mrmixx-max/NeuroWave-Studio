package com.example.audio

/** DIE 23 HARMONISCHEN SOLFEGGIO DARK SPACE DRONES (Vol. 5).
 *  AUS EINER QUELLE ERZEUGT (tools/gen_v5.py). */
enum class DarkSpaceDroneV5(
    val id: String,
    val displayName: String,
    val displayNameEn: String,
    val hz: Float,
    val topology: String
) {
    OBSIDIAN_NEBEL_174("OBSIDIAN_NEBEL_174", "Obsidian-Nebel", "Obsidian Nebula", 174.0f, "gravity_sub"),
    EREBUS_SAMT_174("EREBUS_SAMT_174", "Erebus-Samt", "Erebus Velvet", 174.0f, "dark_triad"),
    QUASAR_285("QUASAR_285", "Quasar-Tiefenlicht", "Quasar Deep Light", 285.0f, "dark_vowel"),
    PULSAR_285("PULSAR_285", "Pulsar-Wiege", "Pulsar Cradle", 285.0f, "deep_glass"),
    EVENT_HORIZON_396("EVENT_HORIZON_396", "Ereignishorizont", "Event Horizon", 396.0f, "dark_tape"),
    NACHTNEBEL_396("NACHTNEBEL_396", "Nachtnebel-Add9", "Night Nebula Add9", 396.0f, "dark_add9"),
    HYPERRAUM_417("HYPERRAUM_417", "Hyperraum-Drift", "Hyperspace Drift", 417.0f, "deep_shepard"),
    STERNENSTAUB_417("STERNENSTAUB_417", "Sternenstaub-FM", "Stardust FM", 417.0f, "dark_fm"),
    ANDROMEDA_432("ANDROMEDA_432", "Andromeda-Kammerton", "Andromeda Concert Pitch", 432.0f, "deep_ladder"),
    HELIOS_NACHT_528("HELIOS_NACHT_528", "Dunkle Solaris", "Dark Solaris", 528.0f, "dark_shimmer"),
    CHOR_DER_TIEFE_528("CHOR_DER_TIEFE_528", "Kosmischer Chor", "Cosmic Choir", 528.0f, "deep_cluster"),
    KOMET_528("KOMET_528", "Kometen-Schweif", "Comet Tail", 528.0f, "deep_drops"),
    VENUS_ORBIT_639("VENUS_ORBIT_639", "Venus-Orbit", "Venus Orbit", 639.0f, "deep_sway"),
    LYRA_639("LYRA_639", "Dunkle Äther-Harfe", "Dark Aether Harp", 639.0f, "deep_pluck"),
    NEPTUN_741("NEPTUN_741", "Neptun-Klarheit", "Neptune Clarity", 741.0f, "cool_breath"),
    VAKUUM_STILLE_741("VAKUUM_STILLE_741", "Vakuum-Stille", "Vacuum Silence", 741.0f, "deep_halo"),
    ORION_852("ORION_852", "Orion-Äther", "Orion Ether", 852.0f, "deep_veil"),
    MONOLITH_852("MONOLITH_852", "Monolith-Glocken", "Monolith Bells", 852.0f, "deep_bells"),
    SINGULARITAET_963("SINGULARITAET_963", "Kronen-Singularität", "Crown Singularity", 963.0f, "deep_crown"),
    DEEP_VOID_963("DEEP_VOID_963", "Samt-Vakuum", "Velvet Void", 963.0f, "deep_void"),
    OM_ABYSS_136("OM_ABYSS_136", "Om-Urklang", "Om Primordial", 136.1f, "deep_cosmic"),
    GAIA_NACHT_125("GAIA_NACHT_125", "Schumann-Nacht", "Schumann Night", 125.28f, "deep_gaia"),
    PHI_KOSMOS_414("PHI_KOSMOS_414", "Goldener Kosmos", "Golden Cosmos", 414.2f, "deep_phi"),
    ;

    fun label(useEnglish: Boolean): String = if (useEnglish) displayNameEn else displayName

    companion object {
        val ALL: List<DarkSpaceDroneV5> = entries.toList()

        fun fromId(id: String): DarkSpaceDroneV5? =
            ALL.firstOrNull { it.id == id || it.name == id }

        /** 1-basierter Zugriff wie bei Vol. 6: 0 = aus, 1..23 = Sphäre. */
        fun fromOneBased(id: Int): DarkSpaceDroneV5? =
            if (id in 1..ALL.size) ALL[id - 1] else null
    }
}
