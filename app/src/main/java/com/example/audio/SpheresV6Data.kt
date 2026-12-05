package com.example.audio

import com.example.model.DefaultAmbientSound
import com.example.model.Lang

/**
 * Vol. 6 — Die 36 Göttlichen Klangsphären (`DivineSphereV6`).
 *
 * Generiert aus `tools/gen_v6.py` — 100 % Parität mit Rust `spheres_v6_data.rs`.
 */
enum class DivineSphereV6(
    val pillar: Int,
    val hz: Float,
    val labelDe: String,
    val labelEn: String,
    val topology: String,
    val characterDe: String,
    val characterEn: String,
    val fallbackAmbient: DefaultAmbientSound
) {
    ASTRAL_SCHACHBRETT_432(1, 432.0f, "Astral-Schachbrett 432", "Astral Chessboard 432", "just_intonation_5_harmonics_cathedral_fdn", "Reine Naturton-Sphäre (54/108/216/432/648 Hz) im kristallklaren Kathedral-FDN-Hall.", "Pure just-intonation sphere (54/108/216/432/648 Hz) inside a crystal-clear cathedral FDN.", DefaultAmbientSound.HARMONIC_DRONE),
    OMNISCIENCE_HALO_741(1, 741.0f, "Omniscience-Halo 741", "Omniscience Halo 741", "ultra_pure_halo_741_sub_anchor_92", "Ultra-reiner 741-Hz-Licht-Halo über tiefem 92,625-Hz-Sub-Anker für maximalen Gamma-Headroom.", "Ultra-pure 741 Hz light halo above a deep 92.625 Hz sub-anchor for maximum gamma headroom.", DefaultAmbientSound.CELESTIAL_PAD),
    DIAMANT_LOGOS_741(1, 741.0f, "Diamant-Logos 741", "Diamond Logos 741", "precision_bandpass_breath_002hz_741", "185,25 / 370,5 / 741 Hz mit kühlem, präzisem Bandpass-Atmen bei 0,02 Hz.", "185.25 / 370.5 / 741 Hz with crisp, precision bandpass breathing at 0.02 Hz.", DefaultAmbientSound.CRYSTAL),
    AKASHA_ARCHIV_528(1, 528.0f, "Akasha-Archiv 528", "Akasha Archive 528", "glass_harmonica_6s_swell_528", "132 / 264 / 528 Hz getragen von seidigen, zeitlosen Glasharmonika-Wellen mit 6-Sekunden-Swell.", "132 / 264 / 528 Hz carried by silky, timeless glass harmonica waves with a 6-second swell.", DefaultAmbientSound.CRYSTAL),
    PARADOX_AETHER_417(1, 417.0f, "Paradox-Äther 417", "Paradox Aether 417", "serene_shepard_octave_drift_fdn_417", "104,25 / 208,5 / 417 Hz mit schwebendem, ruhigem Shepard-Oktav-Drift im Kathedral-FDN.", "104.25 / 208.5 / 417 Hz with a serene, levitating Shepard octave drift inside the FDN hall.", DefaultAmbientSound.SPACE_DRONE),
    ORAKEL_STERN_852(1, 852.0f, "Orakel-Stern 852", "Oracle Star 852", "ethereal_formant_veil_u_to_o_852", "106,5 / 213 / 426 / 852 Hz durch einen ätherischen Vokal-Formant-Schleier (U → O).", "106.5 / 213 / 426 / 852 Hz filtered through an ethereal vowel-formant veil (U to O).", DefaultAmbientSound.CHOIR_DRONE),
    EISERNER_THRON_174(2, 174.0f, "Eiserner Thron 174", "Iron Throne 174", "monumental_sub_drone_700hz_analog_lp_174", "Monumentaler Sub-Drone (43,5 / 87 / 174 / 261 Hz) mit warmem 700-Hz-Analog-Lowpass.", "Monumental sub-drone (43.5 / 87 / 174 / 261 Hz) sculpted by a warm 700 Hz analog lowpass.", DefaultAmbientSound.DEEP_GONG),
    DIAMANT_BASTION_174(2, 174.0f, "Diamant-Bastion 174", "Diamond Bastion 174", "major_third_bastion_cosmic_brown_150hz_174", "87 / 174 / 217,5 Hz (reine große Terz) über tiefem kosmischem Braunrauschen (< 150 Hz).", "87 / 174 / 217.5 Hz (just major third) grounded by deep cosmic brown noise (< 150 Hz).", DefaultAmbientSound.BROWN_NOISE),
    NULLPUNKT_STILLE_963(2, 963.0f, "Nullpunkt-Stille 963", "Zero-Point Stillness 963", "minimal_star_veil_963_sub_60", "Minimalistischer 963-Hz-Sternen-Schleier über einem geborgenen 60,18-Hz-Sub-Fundament.", "Minimalist 963 Hz starlight veil resting upon a sheltering 60.18 Hz sub-foundation.", DefaultAmbientSound.SPACE_DRONE),
    MAJESTAET_FEUER_396(2, 396.0f, "Majestät-Feuer 396", "Majesty Fire 396", "analog_tape_saturation_wow_022hz_396", "99 / 198 / 396 Hz Analog-Tape-Drone mit samtiger Sättigung und langsamem 0,22-Hz-Wow.", "99 / 198 / 396 Hz analog tape drone with velvety saturation and slow 0.22 Hz tape wow.", DefaultAmbientSound.HARMONIC_DRONE),
    KRONE_DER_EINSAMKEIT_136(2, 136.1f, "Krone der Einsamkeit 136", "Crown of Solitude 136", "om_urklang_breath_0018hz_136", "68,05 / 136,1 / 204,15 / 272,2 Hz tiefer Om-Urklang mit majestätischer 0,018-Hz-Atmung.", "68.05 / 136.1 / 204.15 / 272.2 Hz primordial Om resonance with majestic 0.018 Hz breathing.", DefaultAmbientSound.MONOCHORD),
    SCHWERT_DER_KLARHEIT_528(2, 528.0f, "Schwert der Klarheit 528", "Sword of Clarity 528", "pure_sine_carpet_bell_1056_glints_528", "264 / 528 Hz reiner Sinus-Teppich veredelt durch seltene, glockenklare 1056-Hz-Licht-Tupfer.", "264 / 528 Hz pure sine carpet adorned with rare, bell-clear 1056 Hz light glints.", DefaultAmbientSound.CRYSTAL),
    IMPERIAL_SAMT_174(3, 174.0f, "Imperial-Samt 174", "Imperial Velvet 174", "gravitas_major_add9_wide_stereo_174", "Gravitätischer 87 / 174 / 261-Hz-Dur-Add9-Teppich mit weit gespannter Stereo-Präsenz.", "Gravitas-rich 87 / 174 / 261 Hz major-add9 tapestry with commanding wide stereo presence.", DefaultAmbientSound.CATHEDRAL_ORGAN),
    GOLDENER_CHOR_528(3, 528.0f, "Goldener Chor 528", "Golden Choir 528", "detuned_cluster_sacred_choir_a_o_u_528", "Sanft verstimmter 264/528-Hz-Cluster (±0,20 Hz) durch majestätische Chor-Formanten (A → O → U).", "Softly detuned 264/528 Hz cluster (±0.20 Hz) flowing through majestic choir formants (A-O-U).", DefaultAmbientSound.CHOIR_DRONE),
    SEELEN_SPIEGEL_852(3, 852.0f, "Seelen-Spiegel 852", "Soul Mirror 852", "transparent_stereo_resonance_breath_852", "213 / 426 / 852 Hz mit feinem, kristalltransparentem Stereo-Resonanz-Atmen.", "213 / 426 / 852 Hz with delicate, crystal-transparent stereo resonance breathing.", DefaultAmbientSound.CELESTIAL_PAD),
    VENUS_DIPLOMATIE_639(3, 639.0f, "Venus-Diplomatie 639", "Venus Diplomacy 639", "bilateral_stereo_cradle_006hz_639", "159,75 / 319,5 / 639 Hz im sanften bilateralen 0,06-Hz-Stereo-Wiegen der Herz-Resonanz.", "159.75 / 319.5 / 639 Hz in a gentle 0.06 Hz bilateral stereo cradle of heart resonance.", DefaultAmbientSound.CELESTIAL_PAD),
    SZEPTER_MACHT_396(3, 396.0f, "Szepter-Macht 396", "Scepter Power 396", "unshakable_analog_pad_fifth_297_396", "Tiefes 198-Hz-Analog-Pad gekrönt von der reinen Quinte 297 Hz — unerschütterlich stabil.", "Deep 198 Hz analog pad crowned by a pure 297 Hz fifth — unshakably steady.", DefaultAmbientSound.CATHEDRAL_ORGAN),
    AURA_SOLARIS_528(3, 528.0f, "Aura Solaris 528", "Aura Solaris 528", "golden_shimmer_fdn_harmonic_quartet_528", "132 / 264 / 528 / 792 Hz durchflutet von leuchtendem goldenem Shimmer-FDN-Hall.", "132 / 264 / 528 / 792 Hz bathed in luminous golden shimmer FDN reverberation.", DefaultAmbientSound.CELESTIAL_PAD),
    GOETTLICHE_BERUFUNG_963(4, 963.0f, "Göttliche Berufung 963", "Divine Calling 963", "cathedral_light_shimmer_octave_stack_963", "120,375 / 240,75 / 481,5 / 963 Hz erhoben durch kathedralen Licht-Shimmer.", "120.375 / 240.75 / 481.5 / 963 Hz elevated by cathedral light shimmer.", DefaultAmbientSound.CATHEDRAL_ORGAN),
    SCHOEPFER_LICHT_528(4, 528.0f, "Schöpfer-Licht 528", "Creator Light 528", "just_major_chord_002hz_bloom_528", "264 / 330 / 396 / 528 Hz (reiner Dur-Akkord) mit langsamem 0,02-Hz-Aufblühen.", "264 / 330 / 396 / 528 Hz (pure just major chord) with a slow 0.02 Hz harmonic bloom.", DefaultAmbientSound.CELESTIAL_PAD),
    MATERIE_VERDICHTUNG_417(4, 417.0f, "Materie-Verdichtung 417", "Matter Condensation 417", "velvet_warm_fm_pad_idx018_417", "Samtiges Warm-FM-Pad (Träger 208,5 Hz, Modulator 104,25 Hz, Index 0,18) von physischer Dichte.", "Velvety warm FM pad (carrier 208.5 Hz, modulator 104.25 Hz, index 0.18) with tactile density.", DefaultAmbientSound.HARMONIC_DRONE),
    PHI_SYNCHRONIZITAET_414(4, 414.2f, "Phi-Synchronizität 414", "Phi Synchronicity 414", "golden_ratio_phi_weightless_flow_414", "Goldener-Schnitt-Sphäre (128 / 256 / 414,2 / 670,2 Hz) für schwerelosen Synchronizitäts-Flow.", "Golden-ratio sphere (128 / 256 / 414.2 / 670.2 Hz) tuned for weightless synchronicity flow.", DefaultAmbientSound.CELESTIAL_PAD),
    FUELLE_TEMPEL_528(4, 528.0f, "Fülle-Tempel 528", "Temple of Abundance 528", "pentatonic_golden_light_glints_endless_hall_528", "264 / 528 Hz durchwoben von weichen, goldenen pentatonischen Licht-Tupfern im endlosen Hall.", "264 / 528 Hz woven with soft golden pentatonic light glints inside an endless hall.", DefaultAmbientSound.AETHER_HARP),
    GENESIS_HARFE_639(4, 639.0f, "Genesis-Harfe 639", "Genesis Harp 639", "celestial_pluck_aether_harp_clouds_639", "Prozedurale, samtige Äther-Harfen-Wolken (CelestialPluck) auf harmonischer 319,5-Hz-Basis.", "Procedural, velvety aether-harp clouds (CelestialPluck) built on a harmonic 319.5 Hz base.", DefaultAmbientSound.AETHER_HARP),
    ZELL_NEKTAR_285(5, 285.0f, "Zell-Nektar 285", "Cellular Nectar 285", "vowel_formant_morph_u_o_mild_shimmer_285", "71,25 / 142,5 / 285 Hz durch samtiges Vokal-Formant-Morphing (U → O) und milden Shimmer.", "71.25 / 142.5 / 285 Hz through velvety vowel-formant morphing (U to O) and mild shimmer.", DefaultAmbientSound.CHOIR_DRONE),
    URKRAFT_VITAL_174(5, 174.0f, "Urkraft-Vital 174", "Primal Vitality 174", "vital_sub_carpet_004hz_life_pulse_174", "Kraftvoller, warmer 87 / 174 / 261-Hz-Sub-Teppich mit vitalem 0,04-Hz-Lebens-Puls.", "Potent, warm 87 / 174 / 261 Hz sub-carpet driven by a vital 0.04 Hz life pulse.", DefaultAmbientSound.DEEP_GONG),
    KOENIGSNACHT_DELTA_136(5, 136.1f, "Königsnacht-Delta 136", "Royal Night Delta 136", "velvet_cocoon_450hz_lp_hgh_delta_136", "Tiefpassgefilterter (< 450 Hz) 68,05 / 136,1-Hz-Samt-Kokon für regenerativen HGH-Tiefschlaf.", "Lowpass-sculpted (< 450 Hz) 68.05 / 136.1 Hz velvet cocoon for regenerative HGH deep sleep.", DefaultAmbientSound.BROWN_NOISE),
    GAIA_VAGUS_125(5, 125.28f, "Gaia-Vagus 125", "Gaia Vagus 125", "schumann_harmonics_gentle_surf_125", "62,64 / 125,28 / 250,56 Hz (Schumann-Harmonische) gebettet in sanfte Natur-Brandung.", "62.64 / 125.28 / 250.56 Hz (Schumann harmonics) cradled in gentle natural surf.", DefaultAmbientSound.OCEAN),
    PULSAR_REGENERATION_285(5, 285.0f, "Pulsar-Regeneration 285", "Pulsar Regeneration 285", "levitating_glass_harmonica_8s_swell_285", "142,5 / 285 / 427,5 Hz schwebende Glasharmonika mit langsamem 8-Sekunden-Swelling.", "142.5 / 285 / 427.5 Hz levitating glass harmonica with a slow 8-second restorative swell.", DefaultAmbientSound.CELESTIAL_PAD),
    EWIGE_JUGEND_528(5, 528.0f, "Ewige Jugend 528", "Eternal Youth 528", "crystalline_pad_6khz_air_halo_longevity_528", "Kristallines 264 / 528-Hz-Pad mit seidigem 6-kHz-Air-Halo für klare 40-Hz-Longevity.", "Crystalline 264 / 528 Hz pad with a silky 6 kHz air halo crafted for 40 Hz longevity.", DefaultAmbientSound.CRYSTAL),
    KRONEN_SINGULARITAET_963(6, 963.0f, "Kronen-Singularität 963", "Crown Singularity 963", "infinite_cathedral_shimmer_crown_963", "120,375 / 240,75 / 481,5 / 963 Hz im unendlichen Kathedral-Shimmer der Kronen-Kohärenz.", "120.375 / 240.75 / 481.5 / 963 Hz suspended in infinite cathedral shimmer for crown coherence.", DefaultAmbientSound.CATHEDRAL_ORGAN),
    HERMETISCHE_LEERE_963(6, 963.0f, "Hermetische Leere 963", "Hermetic Void 963", "gossamer_aether_963_sub_stillness_60", "Hauchzarter 963-Hz-Äther schwebend über dem tiefsten 60,18-Hz-Sub-Ruhepol.", "Gossamer 963 Hz aether hovering over the deepest 60.18 Hz sub-stillness anchor.", DefaultAmbientSound.SPACE_DRONE),
    KUNDALINI_STROM_963(6, 963.0f, "Kundalini-Strom 963", "Kundalini Current 963", "ascending_overtone_spectrum_136_to_963", "Aufsteigendes Naturton-Spektrum (136,1 → 272,2 → 481,5 → 963 Hz) im weiten FDN-Raum.", "Ascending natural overtone spectrum (136.1 to 272.2 to 481.5 to 963 Hz) in the FDN space.", DefaultAmbientSound.HARMONIC_DRONE),
    MONOLITH_GLOCKEN_852(6, 852.0f, "Monolith-Glocken 852", "Monolith Bells 852", "tibetan_singing_bowl_modal_12s_decay_852", "Prozedurale tibetische Klangschalen (SingingBowlModal auf 213/426/852 Hz) mit 12 s Ausklang.", "Procedural Tibetan singing bowls (SingingBowlModal on 213/426/852 Hz) with a 12 s decay.", DefaultAmbientSound.TEMPLE_BOWLS),
    ASTRAL_TEMPEL_852(6, 852.0f, "Astral-Tempel 852", "Astral Temple 852", "ultra_slow_stereo_phase_mist_852", "106,5 / 213 / 426 / 852 Hz umhüllt von extrem langsamem Stereo-Phasen-Nebel.", "106.5 / 213 / 426 / 852 Hz enveloped in an ultra-slow stereo phase mist.", DefaultAmbientSound.SPACE_DRONE),
    EWIGE_ACHSE_136(6, 136.1f, "Ewige Achse 136", "Eternal Axis 136", "cosmic_deep_axis_epsilon_infinity_136", "34,025 / 68,05 / 136,1 Hz kosmische Tiefen-Achse für die Stille der Epsilon-Unendlichkeit.", "34.025 / 68.05 / 136.1 Hz cosmic deep axis built for Epsilon infinity stillness.", DefaultAmbientSound.DEEP_GONG),
    SCHOPFER_KANAL_741(6, 741.0f, "Schöpfer-Kanal 741", "Creator Channel 741", "precision_bandpass_breath_002hz_741_pillar6", "185,25 / 370,5 / 741 Hz mit kühlem, präzisem Bandpass-Atmen bei 0,02 Hz in Säule VI.", "185.25 / 370.5 / 741 Hz with crisp, precision bandpass breathing at 0.02 Hz in Pillar VI.", DefaultAmbientSound.CRYSTAL),
    FULLE_RESONANZ_528(6, 528.0f, "Fülle-Resonanz 528", "Abundance Resonance 528", "glass_harmonica_6s_swell_528_pillar6", "132 / 264 / 528 Hz getragen von seidigen Glasharmonika-Wellen mit 6-Sekunden-Swell für Säule VI.", "132 / 264 / 528 Hz carried by silky glass harmonica waves with a 6-second swell for Pillar VI.", DefaultAmbientSound.CRYSTAL),
    HEMISPHAEREN_KLANG_432(6, 432.0f, "Hemisphären-Klang 432", "Hemispheric Sound 432", "just_intonation_5_harmonics_cathedral_fdn_432_pillar6", "54 / 108 / 216 / 432 / 648 Hz im kristallklaren Kathedral-FDN-Hall für Säule VI.", "Pure just-intonation sphere (54/108/216/432/648 Hz) inside a crystal-clear cathedral FDN for Pillar VI.", DefaultAmbientSound.HARMONIC_DRONE),
    EREBUS_SCHATTEN_174(6, 174.0f, "Erebus-Schatten 174", "Erebus Shadow 174", "monumental_sub_drone_700hz_analog_lp_174_pillar6", "Monumentaler Sub-Drone (43,5 / 87 / 174 / 261 Hz) mit warmem 700-Hz-Analog-Lowpass für Säule VI.", "Monumental sub-drone (43.5 / 87 / 174 / 261 Hz) sculpted by a warm 700 Hz analog lowpass for Pillar VI.", DefaultAmbientSound.DEEP_GONG);

    fun label(lang: Lang): String = if (lang.isEnglish) labelEn else labelDe
    fun character(lang: Lang): String = if (lang.isEnglish) characterEn else characterDe

    companion object {
        const val COUNT: Int = 40
        val ALL: List<DivineSphereV6> = entries

        fun fromIndex(index: Int): DivineSphereV6? =
            entries.getOrNull(index)

        fun fromOneBased(id: Int): DivineSphereV6? =
            if (id in 1..COUNT) entries[id - 1] else null
    }
}
