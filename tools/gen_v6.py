#!/usr/bin/env python3
"""
Single-source parity generator for NeuroWave Studio Vol. 6 "Göttlich" / "Divine".
Generates identical, mathematically synchronized data modules for:
  - Rust:   windows/NeuroWave/app/src/spheres_v6_data.rs
  - Rust:   windows/NeuroWave/app/src/presets_divine_v6.rs
  - Kotlin: app/src/main/java/com/example/audio/SpheresV6Data.kt
  - Kotlin: app/src/main/java/com/example/audio/PresetsDivineV6.kt
"""
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parent.parent
RUST_SRC = ROOT / "windows" / "NeuroWave" / "app" / "src"
KT_AUDIO = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "audio"

# ---------------------------------------------------------------------------
# 36 GÖTTLICHE KLANGSPHÄREN (DivineSphereV6) — 6 Säulen x 6 Sphären
# Tuple:
# (id, pillar, hz, label_de, label_en, topo, char_de, char_en, kt_ambient, rs_ambient)
# ---------------------------------------------------------------------------
SPHERES = [
    # Säule I — Sphären der Allwissenheit (1–6)
    (
        "ASTRAL_SCHACHBRETT_432", 1, 432.0,
        "Astral-Schachbrett 432", "Astral Chessboard 432",
        "just_intonation_5_harmonics_cathedral_fdn",
        "Reine Naturton-Sphäre (54/108/216/432/648 Hz) im kristallklaren Kathedral-FDN-Hall.",
        "Pure just-intonation sphere (54/108/216/432/648 Hz) inside a crystal-clear cathedral FDN.",
        "HARMONIC_DRONE", "HarmonicDrone",
    ),
    (
        "OMNISCIENCE_HALO_741", 1, 741.0,
        "Omniscience-Halo 741", "Omniscience Halo 741",
        "ultra_pure_halo_741_sub_anchor_92",
        "Ultra-reiner 741-Hz-Licht-Halo über tiefem 92,625-Hz-Sub-Anker für maximalen Gamma-Headroom.",
        "Ultra-pure 741 Hz light halo above a deep 92.625 Hz sub-anchor for maximum gamma headroom.",
        "CELESTIAL_PAD", "CelestialPad",
    ),
    (
        "DIAMANT_LOGOS_741", 1, 741.0,
        "Diamant-Logos 741", "Diamond Logos 741",
        "precision_bandpass_breath_002hz_741",
        "185,25 / 370,5 / 741 Hz mit kühlem, präzisem Bandpass-Atmen bei 0,02 Hz.",
        "185.25 / 370.5 / 741 Hz with crisp, precision bandpass breathing at 0.02 Hz.",
        "CRYSTAL", "Crystal",
    ),
    (
        "AKASHA_ARCHIV_528", 1, 528.0,
        "Akasha-Archiv 528", "Akasha Archive 528",
        "glass_harmonica_6s_swell_528",
        "132 / 264 / 528 Hz getragen von seidigen, zeitlosen Glasharmonika-Wellen mit 6-Sekunden-Swell.",
        "132 / 264 / 528 Hz carried by silky, timeless glass harmonica waves with a 6-second swell.",
        "CRYSTAL", "Crystal",
    ),
    (
        "PARADOX_AETHER_417", 1, 417.0,
        "Paradox-Äther 417", "Paradox Aether 417",
        "serene_shepard_octave_drift_fdn_417",
        "104,25 / 208,5 / 417 Hz mit schwebendem, ruhigem Shepard-Oktav-Drift im Kathedral-FDN.",
        "104.25 / 208.5 / 417 Hz with a serene, levitating Shepard octave drift inside the FDN hall.",
        "SPACE_DRONE", "SpaceDrone",
    ),
    (
        "ORAKEL_STERN_852", 1, 852.0,
        "Orakel-Stern 852", "Oracle Star 852",
        "ethereal_formant_veil_u_to_o_852",
        "106,5 / 213 / 426 / 852 Hz durch einen ätherischen Vokal-Formant-Schleier (U → O).",
        "106.5 / 213 / 426 / 852 Hz filtered through an ethereal vowel-formant veil (U to O).",
        "CHOIR_DRONE", "Choir",
    ),

    # Säule II — Sphären der Eisernen Souveränität (7–12)
    (
        "EISERNER_THRON_174", 2, 174.0,
        "Eiserner Thron 174", "Iron Throne 174",
        "monumental_sub_drone_700hz_analog_lp_174",
        "Monumentaler Sub-Drone (43,5 / 87 / 174 / 261 Hz) mit warmem 700-Hz-Analog-Lowpass.",
        "Monumental sub-drone (43.5 / 87 / 174 / 261 Hz) sculpted by a warm 700 Hz analog lowpass.",
        "DEEP_GONG", "DeepGong",
    ),
    (
        "DIAMANT_BASTION_174", 2, 174.0,
        "Diamant-Bastion 174", "Diamond Bastion 174",
        "major_third_bastion_cosmic_brown_150hz_174",
        "87 / 174 / 217,5 Hz (reine große Terz) über tiefem kosmischem Braunrauschen (< 150 Hz).",
        "87 / 174 / 217.5 Hz (just major third) grounded by deep cosmic brown noise (< 150 Hz).",
        "BROWN_NOISE", "BrownNoise",
    ),
    (
        "NULLPUNKT_STILLE_963", 2, 963.0,
        "Nullpunkt-Stille 963", "Zero-Point Stillness 963",
        "minimal_star_veil_963_sub_60",
        "Minimalistischer 963-Hz-Sternen-Schleier über einem geborgenen 60,18-Hz-Sub-Fundament.",
        "Minimalist 963 Hz starlight veil resting upon a sheltering 60.18 Hz sub-foundation.",
        "SPACE_DRONE", "SpaceDrone",
    ),
    (
        "MAJESTAET_FEUER_396", 2, 396.0,
        "Majestät-Feuer 396", "Majesty Fire 396",
        "analog_tape_saturation_wow_022hz_396",
        "99 / 198 / 396 Hz Analog-Tape-Drone mit samtiger Sättigung und langsamem 0,22-Hz-Wow.",
        "99 / 198 / 396 Hz analog tape drone with velvety saturation and slow 0.22 Hz tape wow.",
        "HARMONIC_DRONE", "HarmonicDrone",
    ),
    (
        "KRONE_DER_EINSAMKEIT_136", 2, 136.1,
        "Krone der Einsamkeit 136", "Crown of Solitude 136",
        "om_urklang_breath_0018hz_136",
        "68,05 / 136,1 / 204,15 / 272,2 Hz tiefer Om-Urklang mit majestätischer 0,018-Hz-Atmung.",
        "68.05 / 136.1 / 204.15 / 272.2 Hz primordial Om resonance with majestic 0.018 Hz breathing.",
        "MONOCHORD", "Monochord",
    ),
    (
        "SCHWERT_DER_KLARHEIT_528", 2, 528.0,
        "Schwert der Klarheit 528", "Sword of Clarity 528",
        "pure_sine_carpet_bell_1056_glints_528",
        "264 / 528 Hz reiner Sinus-Teppich veredelt durch seltene, glockenklare 1056-Hz-Licht-Tupfer.",
        "264 / 528 Hz pure sine carpet adorned with rare, bell-clear 1056 Hz light glints.",
        "CRYSTAL", "Crystal",
    ),

    # Säule III — Sphären des Göttlichen Charismas (13–18)
    (
        "IMPERIAL_SAMT_174", 3, 174.0,
        "Imperial-Samt 174", "Imperial Velvet 174",
        "gravitas_major_add9_wide_stereo_174",
        "Gravitätischer 87 / 174 / 261-Hz-Dur-Add9-Teppich mit weit gespannter Stereo-Präsenz.",
        "Gravitas-rich 87 / 174 / 261 Hz major-add9 tapestry with commanding wide stereo presence.",
        "CATHEDRAL_ORGAN", "CathedralOrgan",
    ),
    (
        "GOLDENER_CHOR_528", 3, 528.0,
        "Goldener Chor 528", "Golden Choir 528",
        "detuned_cluster_sacred_choir_a_o_u_528",
        "Sanft verstimmter 264/528-Hz-Cluster (±0,20 Hz) durch majestätische Chor-Formanten (A → O → U).",
        "Softly detuned 264/528 Hz cluster (±0.20 Hz) flowing through majestic choir formants (A-O-U).",
        "CHOIR_DRONE", "Choir",
    ),
    (
        "SEELEN_SPIEGEL_852", 3, 852.0,
        "Seelen-Spiegel 852", "Soul Mirror 852",
        "transparent_stereo_resonance_breath_852",
        "213 / 426 / 852 Hz mit feinem, kristalltransparentem Stereo-Resonanz-Atmen.",
        "213 / 426 / 852 Hz with delicate, crystal-transparent stereo resonance breathing.",
        "CELESTIAL_PAD", "CelestialPad",
    ),
    (
        "VENUS_DIPLOMATIE_639", 3, 639.0,
        "Venus-Diplomatie 639", "Venus Diplomacy 639",
        "bilateral_stereo_cradle_006hz_639",
        "159,75 / 319,5 / 639 Hz im sanften bilateralen 0,06-Hz-Stereo-Wiegen der Herz-Resonanz.",
        "159.75 / 319.5 / 639 Hz in a gentle 0.06 Hz bilateral stereo cradle of heart resonance.",
        "CELESTIAL_PAD", "CelestialPad",
    ),
    (
        "SZEPTER_MACHT_396", 3, 396.0,
        "Szepter-Macht 396", "Scepter Power 396",
        "unshakable_analog_pad_fifth_297_396",
        "Tiefes 198-Hz-Analog-Pad gekrönt von der reinen Quinte 297 Hz — unerschütterlich stabil.",
        "Deep 198 Hz analog pad crowned by a pure 297 Hz fifth — unshakably steady.",
        "CATHEDRAL_ORGAN", "CathedralOrgan",
    ),
    (
        "AURA_SOLARIS_528", 3, 528.0,
        "Aura Solaris 528", "Aura Solaris 528",
        "golden_shimmer_fdn_harmonic_quartet_528",
        "132 / 264 / 528 / 792 Hz durchflutet von leuchtendem goldenem Shimmer-FDN-Hall.",
        "132 / 264 / 528 / 792 Hz bathed in luminous golden shimmer FDN reverberation.",
        "CELESTIAL_PAD", "CelestialPad",
    ),

    # Säule IV — Sphären der Realitäts-Architektur (19–24)
    (
        "GOETTLICHE_BERUFUNG_963", 4, 963.0,
        "Göttliche Berufung 963", "Divine Calling 963",
        "cathedral_light_shimmer_octave_stack_963",
        "120,375 / 240,75 / 481,5 / 963 Hz erhoben durch kathedralen Licht-Shimmer.",
        "120.375 / 240.75 / 481.5 / 963 Hz elevated by cathedral light shimmer.",
        "CATHEDRAL_ORGAN", "CathedralOrgan",
    ),
    (
        "SCHOEPFER_LICHT_528", 4, 528.0,
        "Schöpfer-Licht 528", "Creator Light 528",
        "just_major_chord_002hz_bloom_528",
        "264 / 330 / 396 / 528 Hz (reiner Dur-Akkord) mit langsamem 0,02-Hz-Aufblühen.",
        "264 / 330 / 396 / 528 Hz (pure just major chord) with a slow 0.02 Hz harmonic bloom.",
        "CELESTIAL_PAD", "CelestialPad",
    ),
    (
        "MATERIE_VERDICHTUNG_417", 4, 417.0,
        "Materie-Verdichtung 417", "Matter Condensation 417",
        "velvet_warm_fm_pad_idx018_417",
        "Samtiges Warm-FM-Pad (Träger 208,5 Hz, Modulator 104,25 Hz, Index 0,18) von physischer Dichte.",
        "Velvety warm FM pad (carrier 208.5 Hz, modulator 104.25 Hz, index 0.18) with tactile density.",
        "HARMONIC_DRONE", "HarmonicDrone",
    ),
    (
        "PHI_SYNCHRONIZITAET_414", 4, 414.2,
        "Phi-Synchronizität 414", "Phi Synchronicity 414",
        "golden_ratio_phi_weightless_flow_414",
        "Goldener-Schnitt-Sphäre (128 / 256 / 414,2 / 670,2 Hz) für schwerelosen Synchronizitäts-Flow.",
        "Golden-ratio sphere (128 / 256 / 414.2 / 670.2 Hz) tuned for weightless synchronicity flow.",
        "CELESTIAL_PAD", "CelestialPad",
    ),
    (
        "FUELLE_TEMPEL_528", 4, 528.0,
        "Fülle-Tempel 528", "Temple of Abundance 528",
        "pentatonic_golden_light_glints_endless_hall_528",
        "264 / 528 Hz durchwoben von weichen, goldenen pentatonischen Licht-Tupfern im endlosen Hall.",
        "264 / 528 Hz woven with soft golden pentatonic light glints inside an endless hall.",
        "AETHER_HARP", "AetherHarp",
    ),
    (
        "GENESIS_HARFE_639", 4, 639.0,
        "Genesis-Harfe 639", "Genesis Harp 639",
        "celestial_pluck_aether_harp_clouds_639",
        "Prozedurale, samtige Äther-Harfen-Wolken (CelestialPluck) auf harmonischer 319,5-Hz-Basis.",
        "Procedural, velvety aether-harp clouds (CelestialPluck) built on a harmonic 319.5 Hz base.",
        "AETHER_HARP", "AetherHarp",
    ),

    # Säule V — Sphären der Biologischen Unsterblichkeit (25–30)
    (
        "ZELL_NEKTAR_285", 5, 285.0,
        "Zell-Nektar 285", "Cellular Nectar 285",
        "vowel_formant_morph_u_o_mild_shimmer_285",
        "71,25 / 142,5 / 285 Hz durch samtiges Vokal-Formant-Morphing (U → O) und milden Shimmer.",
        "71.25 / 142.5 / 285 Hz through velvety vowel-formant morphing (U to O) and mild shimmer.",
        "CHOIR_DRONE", "Choir",
    ),
    (
        "URKRAFT_VITAL_174", 5, 174.0,
        "Urkraft-Vital 174", "Primal Vitality 174",
        "vital_sub_carpet_004hz_life_pulse_174",
        "Kraftvoller, warmer 87 / 174 / 261-Hz-Sub-Teppich mit vitalem 0,04-Hz-Lebens-Puls.",
        "Potent, warm 87 / 174 / 261 Hz sub-carpet driven by a vital 0.04 Hz life pulse.",
        "DEEP_GONG", "DeepGong",
    ),
    (
        "KOENIGSNACHT_DELTA_136", 5, 136.1,
        "Königsnacht-Delta 136", "Royal Night Delta 136",
        "velvet_cocoon_450hz_lp_hgh_delta_136",
        "Tiefpassgefilterter (< 450 Hz) 68,05 / 136,1-Hz-Samt-Kokon für regenerativen HGH-Tiefschlaf.",
        "Lowpass-sculpted (< 450 Hz) 68.05 / 136.1 Hz velvet cocoon for regenerative HGH deep sleep.",
        "BROWN_NOISE", "BrownNoise",
    ),
    (
        "GAIA_VAGUS_125", 5, 125.28,
        "Gaia-Vagus 125", "Gaia Vagus 125",
        "schumann_harmonics_gentle_surf_125",
        "62,64 / 125,28 / 250,56 Hz (Schumann-Harmonische) gebettet in sanfte Natur-Brandung.",
        "62.64 / 125.28 / 250.56 Hz (Schumann harmonics) cradled in gentle natural surf.",
        "OCEAN", "Ocean",
    ),
    (
        "PULSAR_REGENERATION_285", 5, 285.0,
        "Pulsar-Regeneration 285", "Pulsar Regeneration 285",
        "levitating_glass_harmonica_8s_swell_285",
        "142,5 / 285 / 427,5 Hz schwebende Glasharmonika mit langsamem 8-Sekunden-Swelling.",
        "142.5 / 285 / 427.5 Hz levitating glass harmonica with a slow 8-second restorative swell.",
        "CELESTIAL_PAD", "CelestialPad",
    ),
    (
        "EWIGE_JUGEND_528", 5, 528.0,
        "Ewige Jugend 528", "Eternal Youth 528",
        "crystalline_pad_6khz_air_halo_longevity_528",
        "Kristallines 264 / 528-Hz-Pad mit seidigem 6-kHz-Air-Halo für klare 40-Hz-Longevity.",
        "Crystalline 264 / 528 Hz pad with a silky 6 kHz air halo crafted for 40 Hz longevity.",
        "CRYSTAL", "Crystal",
    ),

    # Säule VI — Sphären der Transzendenz & Hermetik (31–36)
    (
        "KRONEN_SINGULARITAET_963", 6, 963.0,
        "Kronen-Singularität 963", "Crown Singularity 963",
        "infinite_cathedral_shimmer_crown_963",
        "120,375 / 240,75 / 481,5 / 963 Hz im unendlichen Kathedral-Shimmer der Kronen-Kohärenz.",
        "120.375 / 240.75 / 481.5 / 963 Hz suspended in infinite cathedral shimmer for crown coherence.",
        "CATHEDRAL_ORGAN", "CathedralOrgan",
    ),
    (
        "HERMETISCHE_LEERE_963", 6, 963.0,
        "Hermetische Leere 963", "Hermetic Void 963",
        "gossamer_aether_963_sub_stillness_60",
        "Hauchzarter 963-Hz-Äther schwebend über dem tiefsten 60,18-Hz-Sub-Ruhepol.",
        "Gossamer 963 Hz aether hovering over the deepest 60.18 Hz sub-stillness anchor.",
        "SPACE_DRONE", "SpaceDrone",
    ),
    (
        "KUNDALINI_STROM_963", 6, 963.0,
        "Kundalini-Strom 963", "Kundalini Current 963",
        "ascending_overtone_spectrum_136_to_963",
        "Aufsteigendes Naturton-Spektrum (136,1 → 272,2 → 481,5 → 963 Hz) im weiten FDN-Raum.",
        "Ascending natural overtone spectrum (136.1 to 272.2 to 481.5 to 963 Hz) in the FDN space.",
        "HARMONIC_DRONE", "HarmonicDrone",
    ),
    (
        "MONOLITH_GLOCKEN_852", 6, 852.0,
        "Monolith-Glocken 852", "Monolith Bells 852",
        "tibetan_singing_bowl_modal_12s_decay_852",
        "Prozedurale tibetische Klangschalen (SingingBowlModal auf 213/426/852 Hz) mit 12 s Ausklang.",
        "Procedural Tibetan singing bowls (SingingBowlModal on 213/426/852 Hz) with a 12 s decay.",
        "TEMPLE_BOWLS", "TempleBowls",
    ),
    (
        "ASTRAL_TEMPEL_852", 6, 852.0,
        "Astral-Tempel 852", "Astral Temple 852",
        "ultra_slow_stereo_phase_mist_852",
        "106,5 / 213 / 426 / 852 Hz umhüllt von extrem langsamem Stereo-Phasen-Nebel.",
        "106.5 / 213 / 426 / 852 Hz enveloped in an ultra-slow stereo phase mist.",
        "SPACE_DRONE", "SpaceDrone",
    ),
    (
        "EWIGE_ACHSE_136", 6, 136.1,
        "Ewige Achse 136", "Eternal Axis 136",
        "cosmic_deep_axis_epsilon_infinity_136",
        "34,025 / 68,05 / 136,1 Hz kosmische Tiefen-Achse für die Stille der Epsilon-Unendlichkeit.",
        "34.025 / 68.05 / 136.1 Hz cosmic deep axis built for Epsilon infinity stillness.",
        "DEEP_GONG", "DeepGong",
    ),
]

assert len(SPHERES) == 36
assert len({s[0] for s in SPHERES}) == 36
assert len({s[5] for s in SPHERES}) == 36

# ---------------------------------------------------------------------------
# 36 GÖTTLICHE MEHRPHASEN-PRESETS (PresetsDivineV6) — 1:1 gepaart mit SPHERES
# Dict fields:
#   id, pillar, title_de, title_en, tag_de (<=60), tag_en (<=60),
#   desc_de, desc_en, method, wave, sphere, ambient_db,
#   stages: list of (label_de, label_en, minutes, start_hz, end_hz, carrier_hz, duty, gamma)
# ---------------------------------------------------------------------------
PRESETS = [
    # === SÄULE I: Geistige Allmacht & Strategische Allwissenheit (1–6) ===
    {
        "id": "goettliche_grossstrategie", "pillar": 1,
        "title_de": "Göttliche Großstrategie / 10-Züge-Weitblick",
        "title_en": "Divine Grand Strategy / Ten-Move Foresight",
        "tag_de": "Theta-Weitblick in 40-Hz-Gamma-Synthese und SMR-Klarheit",
        "tag_en": "Theta foresight into 40 Hz gamma synthesis and SMR clarity",
        "desc_de": "Entkoppelt den Geist vom taktischen Rauschen, öffnet im Alpha-Theta-Korridor den zehn Züge tiefen Horizont, verdichtet komplexe Kausalketten bei 40 Hz Gamma und verankert den Masterplan in ruhiger SMR-Souveränität.",
        "desc_en": "Detaches the mind from tactical noise, opens a ten-move horizon in the alpha-theta corridor, crystallizes causal chains at 40 Hz gamma, and anchors the grand design in calm SMR sovereignty.",
        "method": "Hybrid", "wave": "HarmonicWarm", "sphere": "ASTRAL_SCHACHBRETT_432", "ambient_db": -14.0,
        "stages": [
            ("Horizont-Öffnung", "Horizon Opening", 10, 11.0, 7.5, 256.0, 0.50, False),
            ("40-Hz-Strategie-Synthese", "40 Hz Strategic Synthesis", 20, 40.0, 40.0, 256.0, 0.50, False),
            ("SMR-Verankerung", "SMR Anchoring", 15, 14.5, 14.5, 256.0, 0.50, False),
        ],
    },
    {
        "id": "allwissende_mustersynthese", "pillar": 1,
        "title_de": "Allwissende Muster-Synthese / Omniscience",
        "title_en": "Omniscient Pattern Synthesis / Omniscience",
        "tag_de": "Tiefe Theta-Aufnahme trifft 42-Hz-Hoch-Gamma-Integration",
        "tag_en": "Deep theta reception meets 42 Hz high-gamma integration",
        "desc_de": "Führt das Bewusstsein sanft auf 6,5 Hz herab, um entfernte Wissensinseln frei zu verbinden, zündet dann einen kristallklaren 42-Hz-Gamma-Fokus über dem 741-Hz-Halo und schließt in geordneter Alpha-Übersicht.",
        "desc_en": "Guides awareness softly down to 6.5 Hz to bridge distant domains of knowledge, ignites a crystal-clear 42 Hz gamma peak above the 741 Hz halo, and settles into ordered alpha overview.",
        "method": "Hybrid", "wave": "Sine", "sphere": "OMNISCIENCE_HALO_741", "ambient_db": -15.0,
        "stages": [
            ("Theta-Muster-Feld", "Theta Pattern Field", 12, 10.0, 6.5, 240.0, 0.50, False),
            ("42-Hz-Omniscience-Peak", "42 Hz Omniscience Peak", 18, 42.0, 42.0, 240.0, 0.50, False),
            ("Alpha-Kristallisation", "Alpha Crystallization", 10, 12.0, 12.0, 240.0, 0.50, False),
        ],
    },
    {
        "id": "hyper_logik_durchdringen", "pillar": 1,
        "title_de": "Hyper-Logik & Absolutes Durchdringen",
        "title_en": "Hyper-Logic & Absolute Penetration",
        "tag_de": "Isochrone Beta-Präzision mit 40-Hz-Durchbruchs-Kern",
        "tag_en": "Isochronic beta precision with a 40 Hz breakthrough core",
        "desc_de": "Schärft analytische Trennschärfe ohne Hektik: ein sauberer isochroner Anstieg auf 16,5 Hz trägt tiefes strukturelles Denken, ein 40-Hz-Gamma-Gipfel durchschlägt den Knoten, 14 Hz sichern kühle Präzision.",
        "desc_en": "Sharpens analytical clarity without agitation: a clean isochronic ascent to 16.5 Hz powers structural reasoning, a 40 Hz gamma crest slices through complexity, and 14 Hz locks in cool precision.",
        "method": "Isochronic", "wave": "Triangle", "sphere": "DIAMANT_LOGOS_741", "ambient_db": -15.0,
        "stages": [
            ("Analytischer Aufstieg", "Analytical Ascent", 22, 12.0, 16.5, 240.0, 0.48, False),
            ("40-Hz-Logos-Schnitt", "40 Hz Logos Cut", 8, 40.0, 40.0, 240.0, 0.46, False),
            ("Diamant-Stabilisierung", "Diamond Stabilization", 5, 14.0, 14.0, 240.0, 0.50, False),
        ],
    },
    {
        "id": "eidetisches_imperiums_gedaechtnis", "pillar": 1,
        "title_de": "Eidetisches Imperiums-Gedächtnis / Total Recall",
        "title_en": "Eidetic Empire Memory / Total Recall",
        "tag_de": "Schumann-Aufnahme, 40-Hz-Konsolidierung, SMR-Abruf",
        "tag_en": "Schumann encoding, 40 Hz consolidation, SMR recall",
        "desc_de": "Verbindet die aufnahmebereite 7,83-Hz-Schumann-Brücke mit einer 15-minütigen 40-Hz-Gamma-Konsolidierung für hochauflösende Gedächtnisspuren und stabilisiert den klaren Abruf bei 13,5 Hz.",
        "desc_en": "Pairs the receptive 7.83 Hz Schumann bridge with a 15-minute 40 Hz gamma consolidation phase for high-resolution memory traces, then stabilizes crisp recall at 13.5 Hz.",
        "method": "Hybrid", "wave": "Sine", "sphere": "AKASHA_ARCHIV_528", "ambient_db": -15.0,
        "stages": [
            ("Schumann-Aufnahme", "Schumann Encoding", 12, 10.0, 7.83, 256.0, 0.50, False),
            ("40-Hz-Konsolidierung", "40 Hz Consolidation", 15, 40.0, 40.0, 256.0, 0.50, False),
            ("SMR-Abruf-Anker", "SMR Recall Anchor", 8, 13.5, 13.5, 256.0, 0.50, False),
        ],
    },
    {
        "id": "paradox_aufloesung", "pillar": 1,
        "title_de": "Paradox-Auflösung / Jenseits der Dualität",
        "title_en": "Paradox Resolution / Beyond Duality",
        "tag_de": "Tiefes 6-Hz-Theta trifft 38-Hz-Synthese auf 417 Hz",
        "tag_en": "Deep 6 Hz theta meets 38 Hz synthesis on 417 Hz",
        "desc_de": "Löst festgefahrene Entweder-Oder-Konflikte auf: 15 Minuten gleiten in weites 6-Hz-Theta jenseits starrer Denkmuster, 38 Hz binden Gegensätze zur höheren Synthese, 10 Hz Alpha tragen die Lösung heim.",
        "desc_en": "Dissolves rigid either-or deadlocks: 15 minutes glide into spacious 6 Hz theta beyond fixed habits, 38 Hz binds opposites into a higher synthesis, and 10 Hz alpha brings the insight home.",
        "method": "Binaural", "wave": "HarmonicWarm", "sphere": "PARADOX_AETHER_417", "ambient_db": -13.0,
        "stages": [
            ("Dualitäts-Lösung", "Dissolving Duality", 15, 11.0, 6.0, 208.5, 0.50, False),
            ("38-Hz-Synthese-Funke", "38 Hz Synthesis Spark", 8, 38.0, 38.0, 208.5, 0.50, False),
            ("Alpha-Integration", "Alpha Integration", 7, 10.0, 10.0, 208.5, 0.50, False),
        ],
    },
    {
        "id": "prophetische_voraussicht", "pillar": 1,
        "title_de": "Prophetische Voraussicht / Zeitlinien-Radar",
        "title_en": "Prophetic Foresight / Timeline Radar",
        "tag_de": "Tiefes 5,8-Hz-Orakel-Theta mit klarem Alpha-Aufstieg",
        "tag_en": "Deep 5.8 Hz oracle theta with a clear alpha ascent",
        "desc_de": "Schult das subtile Gespür für kommende Wendepunkte und schwache Signale: zwanzig ruhige Minuten bis 5,8 Hz Theta öffnen das innere Radar, 8,5 Hz und 12 Hz übersetzen Ahnungen in glasklare Urteilskraft.",
        "desc_en": "Attunes subtle perception to emerging turning points and weak signals: twenty serene minutes down to 5.8 Hz theta open the inner radar, while 8.5 Hz and 12 Hz translate intuition into clear judgment.",
        "method": "Binaural", "wave": "Sine", "sphere": "ORAKEL_STERN_852", "ambient_db": -13.0,
        "stages": [
            ("Zeitlinien-Abstieg", "Timeline Descent", 20, 10.0, 5.8, 213.0, 0.50, False),
            ("Alpha-Übersetzung", "Alpha Translation", 10, 8.5, 8.5, 213.0, 0.50, False),
            ("Klare Rückkehr", "Clear Return", 5, 12.0, 12.0, 213.0, 0.50, False),
        ],
    },

    # === SÄULE II: Unerschütterlicher Wille & Eiserne Souveränität (7–12) ===
    {
        "id": "absoluter_wille", "pillar": 2,
        "title_de": "Absoluter Wille / Unbeugsame Entschlusskraft",
        "title_en": "Absolute Will / Unyielding Resolve",
        "tag_de": "Isochrone 19,5-Hz-Entschlusskraft über dem 174-Hz-Thron",
        "tag_en": "Isochronic 19.5 Hz resolve atop the 174 Hz Iron Throne",
        "desc_de": "Zentriert zerstreute Energie in einen einzigen, unbeugsamen Vektor: nach kurzem 14-Hz-Sammeln treibt ein kraftvoller 19,5-Hz-Beta-Puls auf 220 Hz SoftSaw volle Tatkraft an und schließt bei 15 Hz ruhig ab.",
        "desc_en": "Focuses scattered energy into one unyielding vector: after brief 14 Hz alignment, a decisive 19.5 Hz beta pulse on 220 Hz SoftSaw ignites pure execution and seals cleanly at 15 Hz.",
        "method": "Isochronic", "wave": "SoftSaw", "sphere": "EISERNER_THRON_174", "ambient_db": -15.0,
        "stages": [
            ("Sammlung der Kraft", "Gathering Force", 5, 14.0, 14.0, 220.0, 0.48, False),
            ("Unbeugsamer Beta-Vektor", "Unyielding Beta Vector", 14, 19.5, 19.5, 220.0, 0.46, False),
            ("Souveräne Haltung", "Sovereign Poise", 6, 15.0, 15.0, 220.0, 0.50, False),
        ],
    },
    {
        "id": "unzerstoerbare_resilienz", "pillar": 2,
        "title_de": "Unzerstörbare Resilienz / Diamant-Geist",
        "title_en": "Indestructible Resilience / Diamond Mind",
        "tag_de": "Monaurale Krisenfestigkeit: 12,5 Hz → 7,83 Hz → 13,5 Hz",
        "tag_en": "Monaural crisis fortitude: 12.5 Hz to 7.83 Hz to 13.5 Hz",
        "desc_de": "Schmiedet unerschütterliche Nervenstärke unter höchstem Druck: monaurale Entspannung führt aus 16 Hz in 12,5 Hz Kontrolle, erdet das Nervensystem tief bei 7,83 Hz und richtet den Diamant-Geist bei 13,5 Hz neu auf.",
        "desc_en": "Forges unshakable poise under maximum pressure: monaural regulation glides from 16 Hz to 12.5 Hz composure, grounds the nervous system at 7.83 Hz, and restores diamond readiness at 13.5 Hz.",
        "method": "Monaural", "wave": "HarmonicWarm", "sphere": "DIAMANT_BASTION_174", "ambient_db": -13.0,
        "stages": [
            ("Druck-Neutralisation", "Pressure Neutralization", 16, 16.0, 12.5, 180.0, 0.50, False),
            ("Schumann-Bastion", "Schumann Bastion", 8, 7.83, 7.83, 180.0, 0.50, False),
            ("Diamant-Aufrichtung", "Diamond Restoration", 6, 13.5, 13.5, 180.0, 0.50, False),
        ],
    },
    {
        "id": "emotionaler_nullpunkt", "pillar": 2,
        "title_de": "Emotionaler Nullpunkt / Stoische Unantastbarkeit",
        "title_en": "Emotional Zero Point / Stoic Invulnerability",
        "tag_de": "Monaurale 8,5-Hz-Ruhe im 963-Hz-Sternen-Schleier",
        "tag_en": "Monaural 8.5 Hz stillness beneath the 963 Hz star veil",
        "desc_de": "Löst reaktive Hitze in Sekunden auf und verankert stoische Gelassenheit: über 10 Hz gleitet der Geist in den kristallinen 8,5-Hz-Nullpunkt, aus dem jede Antwort mit kühler Würde bei 12 Hz entsteht.",
        "desc_en": "Dissolves reactive heat and anchors stoic composure: descending through 10 Hz into the crystalline 8.5 Hz zero point, every response emerges with cool dignity at 12 Hz.",
        "method": "Monaural", "wave": "Sine", "sphere": "NULLPUNKT_STILLE_963", "ambient_db": -14.0,
        "stages": [
            ("Reiz-Entkopplung", "Stimulus Detachment", 8, 15.0, 10.0, 174.0, 0.50, False),
            ("Stoischer Nullpunkt", "Stoic Zero Point", 12, 8.5, 8.5, 174.0, 0.50, False),
            ("Würdevolle Klarheit", "Dignified Clarity", 5, 12.0, 12.0, 174.0, 0.50, False),
        ],
    },
    {
        "id": "furcht_vernichtung", "pillar": 2,
        "title_de": "Furcht-Vernichtung / Furchtlose Majestät",
        "title_en": "Fear Annihilation / Fearless Majesty",
        "tag_de": "Bilaterale 3D-Lösung (9 Hz) in 16-Hz-Mut und Souveränität",
        "tag_en": "Bilateral 3D release (9 Hz) into 16 Hz courage and poise",
        "desc_de": "Nutzt bilaterale 3D-Hemisphären-Balance auf warmem 198-Hz-Träger: löst Blockaden bei 9 Hz Alpha, wandelt Spannung im 16-Hz-Beta-Feuer in furchtlose Entschlossenheit und versiegelt ruhige Stärke bei 14 Hz.",
        "desc_en": "Uses bilateral 3D hemispheric balance on a warm 198 Hz carrier: releases hesitation at 9 Hz alpha, transforms tension into fearless resolve at 16 Hz beta, and seals steady strength at 14 Hz.",
        "method": "Bilateral3D", "wave": "HarmonicWarm", "sphere": "MAJESTAET_FEUER_396", "ambient_db": -14.0,
        "stages": [
            ("Blockaden-Schmelze", "Dissolving Hesitation", 8, 14.0, 9.0, 198.0, 0.50, False),
            ("Majestätischer Mut", "Majestic Courage", 8, 16.0, 16.0, 198.0, 0.50, False),
            ("Ruhige Herrschaft", "Calm Mastery", 4, 14.0, 14.0, 198.0, 0.50, False),
        ],
    },
    {
        "id": "einsamkeit_der_krone", "pillar": 2,
        "title_de": "Einsamkeit der Krone / Autarke Vollkommenheit",
        "title_en": "Solitude of the Crown / Sovereign Self-Sufficiency",
        "tag_de": "Tiefer 136,1-Hz-Om-Urklang für innere Unabhängigkeit",
        "tag_en": "Deep 136.1 Hz Om resonance for unshakable self-sufficiency",
        "desc_de": "Für Entscheider an der Spitze, die Verantwortung allein tragen: sanfte binaurale Vertiefung auf 8,2 Hz und 6,5 Hz Theta löst äußeren Bestätigungsdruck und weckt stille, vollkommen autarke Stärke bei 11 Hz.",
        "desc_en": "Crafted for leaders who carry ultimate responsibility: gentle binaural descent through 8.2 Hz to 6.5 Hz theta dissolves external validation pressure and awakens quiet, self-sufficient strength at 11 Hz.",
        "method": "Binaural", "wave": "Sine", "sphere": "KRONE_DER_EINSAMKEIT_136", "ambient_db": -12.0,
        "stages": [
            ("Rückkehr zur Mitte", "Return to Center", 16, 12.0, 8.2, 136.1, 0.50, False),
            ("Autarke Tiefe", "Self-Sufficient Depth", 9, 6.5, 6.5, 136.1, 0.50, False),
            ("Stille Souveränität", "Quiet Sovereignty", 5, 11.0, 11.0, 136.1, 0.50, False),
        ],
    },
    {
        "id": "blitz_entscheidung", "pillar": 2,
        "title_de": "Blitz-Entscheidung / Souveräner Schnitt",
        "title_en": "Lightning Decision / Sovereign Cut",
        "tag_de": "15-Minuten-Sprint: 15 Hz → 40 Hz Gamma → 14 Hz Schnitt",
        "tag_en": "15-minute sprint: 15 Hz to 40 Hz gamma to 14 Hz clarity",
        "desc_de": "Wenn Sekunden zählen: in nur 15 Minuten hebt der isochrone 220-Hz-Dreieckspuls den Geist über 15 Hz in einen 6-minütigen 40-Hz-Gamma-Blitz für den kompromisslos klaren Entschluss, gefolgt von ruhiger Exekution.",
        "desc_en": "When every second counts: in 15 minutes the isochronic 220 Hz triangle pulse lifts the mind through 15 Hz into a 6-minute 40 Hz gamma strike for an unmistakable cut, ending in calm execution.",
        "method": "Isochronic", "wave": "Triangle", "sphere": "SCHWERT_DER_KLARHEIT_528", "ambient_db": -15.0,
        "stages": [
            ("Fokus-Zündung", "Focus Ignition", 5, 12.0, 15.0, 220.0, 0.48, False),
            ("40-Hz-Entscheidungs-Blitz", "40 Hz Decision Strike", 6, 40.0, 40.0, 220.0, 0.46, False),
            ("Klare Ausführung", "Clear Execution", 4, 14.0, 14.0, 220.0, 0.50, False),
        ],
    },

    # === SÄULE III: Göttliches Charisma, Rhetorik & Massen-Resonanz (13–18) ===
    {
        "id": "imperiale_praesenz", "pillar": 3,
        "title_de": "Imperiale Präsenz / Raum-Dominanz",
        "title_en": "Imperial Presence / Room Dominance",
        "tag_de": "Von 10,5-Hz-Gravitas über 14,5 Hz in magnetische 17 Hz",
        "tag_en": "From 10.5 Hz gravitas via 14.5 Hz to magnetic 17 Hz",
        "desc_de": "Erzeugt spürbare, ruhige Gravitas noch vor dem ersten Wort: bilaterale 3D-Weite auf 210 Hz senkt Nervosität auf 10,5 Hz, baut souveräne SMR-Präsenz auf und hebt die Ausstrahlung in wache 17-Hz-Führungsenergie.",
        "desc_en": "Cultivates unmistakable calm gravitas before a single word is spoken: bilateral 3D width on 210 Hz eases tension to 10.5 Hz, builds steady SMR presence, and elevates radiance into alert 17 Hz command.",
        "method": "Bilateral3D", "wave": "HarmonicWarm", "sphere": "IMPERIAL_SAMT_174", "ambient_db": -14.0,
        "stages": [
            ("Gravitas-Erdung", "Gravitas Grounding", 6, 12.0, 10.5, 210.0, 0.50, False),
            ("Raum-Präsenz", "Room Presence", 10, 14.5, 14.5, 210.0, 0.50, False),
            ("Magnetische Ausstrahlung", "Magnetic Radiance", 4, 17.0, 17.0, 210.0, 0.50, False),
        ],
    },
    {
        "id": "hypnotische_rhetorik", "pillar": 3,
        "title_de": "Hypnotische Rhetorik / Stimme des Schicksals",
        "title_en": "Hypnotic Rhetoric / Voice of Destiny",
        "tag_de": "16-Hz-Sprachfluss + 38-Hz-Gamma-Funke im Goldenen Chor",
        "tag_en": "16 Hz verbal flow + 38 Hz gamma spark in the Golden Choir",
        "desc_de": "Synchronisiert Sprachmelodie, Timing und geistige Schlagfertigkeit: 10 Hz lösen Stimmdruck, die Kernphase kombiniert 16 Hz Beta mit feinen Hoch-Gamma-Impulsen (38–40 Hz) für zwingende Eloquenz, 13 Hz verankern Souveränität.",
        "desc_en": "Synchronizes cadence, timing, and verbal agility: 10 Hz frees vocal tension, the core merges 16 Hz beta with subtle high-gamma sparks (38-40 Hz) for compelling eloquence, and 13 Hz seals poise.",
        "method": "Bilateral3D", "wave": "Triangle", "sphere": "GOLDENER_CHOR_528", "ambient_db": -15.0,
        "stages": [
            ("Stimm-Freiheit", "Vocal Freedom", 6, 14.0, 10.0, 216.0, 0.50, False),
            ("Eloquenz 16 Hz + 38 Hz", "Eloquence 16 Hz + 38 Hz", 10, 16.0, 16.0, 216.0, 0.50, True),
            ("Klangvolle Haltung", "Resonant Poise", 4, 13.0, 13.0, 216.0, 0.50, False),
        ],
    },
    {
        "id": "seelen_roentgen", "pillar": 3,
        "title_de": "Seelen-Röntgen / Menschenkenntnis & Durchschauen",
        "title_en": "Soul X-Ray / Human Insight & Discernment",
        "tag_de": "7-Hz-Empathie-Resonanz trifft 11,5-Hz-Beobachtungs-Schärfe",
        "tag_en": "7 Hz empathic resonance meets 11.5 Hz observational acuity",
        "desc_de": "Verfeinert das Lesen von Mikroausdrücken, Zwischentönen und wahren Motiven: 14 Minuten binaurales Gleiten bis 7 Hz öffnen spiegelnde Wahrnehmung, elf Minuten bei 11,5 Hz Alpha übersetzen Eindrücke in kühle Menschenkenntnis.",
        "desc_en": "Refines perception of micro-expressions, subtext, and true motives: 14 minutes of binaural descent to 7 Hz open mirroring awareness, while 11 minutes at 11.5 Hz alpha crystallize keen discernment.",
        "method": "Binaural", "wave": "Sine", "sphere": "SEELEN_SPIEGEL_852", "ambient_db": -13.0,
        "stages": [
            ("Spiegel-Wahrnehmung", "Mirror Perception", 14, 11.0, 7.0, 213.0, 0.50, False),
            ("Klare Menschenkenntnis", "Keen Discernment", 11, 11.5, 11.5, 213.0, 0.50, False),
        ],
    },
    {
        "id": "diplomatische_alchemie", "pillar": 3,
        "title_de": "Diplomatische Alchemie / Gegner zu Verbündeten",
        "title_en": "Diplomatic Alchemy / Rivals into Allies",
        "tag_de": "639-Hz-Herzresonanz mit 9,5-Hz-Ruhe und 12,5-Hz-Verhandlung",
        "tag_en": "639 Hz heart resonance with 9.5 Hz calm and 12.5 Hz poise",
        "desc_de": "Verwandelt Konfrontation in konstruktive Allianz: die warme 319,5/639-Hz-Venus-Sphäre beruhigt Verteidigungsreflexe bei 9,5 Hz Alpha und öffnet in 12,5 Hz jene ruhige Verbindlichkeit, die Brücken baut.",
        "desc_en": "Transforms friction into strategic alliance: the warm 319.5/639 Hz Venus sphere quiets defensive reflexes at 9.5 Hz alpha and unlocks the composed warmth at 12.5 Hz that wins trust.",
        "method": "Binaural", "wave": "HarmonicWarm", "sphere": "VENUS_DIPLOMATIE_639", "ambient_db": -14.0,
        "stages": [
            ("Entspannung & Offenheit", "De-escalation & Openness", 12, 13.0, 9.5, 319.5, 0.50, False),
            ("Allianz-Präsenz", "Alliance Presence", 8, 12.5, 12.5, 319.5, 0.50, False),
        ],
    },
    {
        "id": "befehls_autoritaet", "pillar": 3,
        "title_de": "Befehls-Autorität / Unwidersprochene Führung",
        "title_en": "Command Authority / Unquestioned Leadership",
        "tag_de": "15-Minuten-Aktivierung: 13 Hz → 18 Hz Beta → 14 Hz",
        "tag_en": "15-minute activation: 13 Hz to 18 Hz beta to 14 Hz",
        "desc_de": "Kompakte 15-Minuten-Fokussierung vor wegweisenden Ansprachen und Entscheidungen: isochrone 18-Hz-Beta-Schärfe über dem unerschütterlichen 198/297-Hz-Szepter-Pad verleiht natürliche, ruhige Befehlsautorität.",
        "desc_en": "Compact 15-minute priming before pivotal briefings and commands: isochronic 18 Hz beta clarity over the unshakable 198/297 Hz Scepter pad instills natural, composed authority.",
        "method": "Isochronic", "wave": "SoftSaw", "sphere": "SZEPTER_MACHT_396", "ambient_db": -15.0,
        "stages": [
            ("Zentrierung", "Centering", 4, 13.0, 13.0, 220.0, 0.48, False),
            ("Führungs-Impuls", "Command Impulse", 8, 18.0, 18.0, 220.0, 0.46, False),
            ("Ruhige Autorität", "Calm Authority", 3, 14.0, 14.0, 220.0, 0.50, False),
        ],
    },
    {
        "id": "aura_der_unausweichlichkeit", "pillar": 3,
        "title_de": "Aura der Unausweichlichkeit / Magnetischer Erfolg",
        "title_en": "Aura of Inevitability / Magnetic Success",
        "tag_de": "7,83-Hz-Kohärenz in 14-Hz-Ruhe und 40-Hz-Strahlkraft",
        "tag_en": "7.83 Hz coherence into 14 Hz poise and 40 Hz radiance",
        "desc_de": "Verbindet innere Selbstverständlichkeit mit leuchtender Tatkraft: zehn Minuten Schumann-Erdung lösen Zweifel, zehn Minuten 14 Hz SMR festigen souveräne Ruhe, fünf Minuten 40 Hz Gamma krönen die Aura Solaris.",
        "desc_en": "Unites quiet inevitability with luminous momentum: ten minutes of Schumann grounding clear doubt, ten minutes of 14 Hz SMR anchor poise, and five minutes of 40 Hz gamma crown Aura Solaris.",
        "method": "Hybrid", "wave": "HarmonicWarm", "sphere": "AURA_SOLARIS_528", "ambient_db": -13.0,
        "stages": [
            ("Schumann-Selbstverständnis", "Schumann Conviction", 10, 10.0, 7.83, 264.0, 0.50, False),
            ("SMR-Magnetismus", "SMR Magnetism", 10, 14.0, 14.0, 264.0, 0.50, False),
            ("40-Hz-Solaris-Krone", "40 Hz Solaris Crown", 5, 40.0, 40.0, 264.0, 0.50, False),
        ],
    },

    # === SÄULE IV: Realitäts-Architektur, Manifestation & Schöpfungskraft (19–24) ===
    {
        "id": "goettliche_mission", "pillar": 4,
        "title_de": "Göttliche Mission / Bestimmung & Berufung",
        "title_en": "Divine Mission / Purpose & Calling",
        "tag_de": "6,5-Hz-Berufungs-Theta, 40-Hz-Vision, 12-Hz-Ausrichtung",
        "tag_en": "6.5 Hz calling theta, 40 Hz vision, 12 Hz alignment",
        "desc_de": "Bringt Lebenswerk und innere Berufung auf eine einzige Achse: im 963-Hz-Kathedral-Shimmer vertieft sich die Frage bei 6,5 Hz Theta, 40 Hz Gamma erhellen das Lebensziel, 12 Hz richten den Alltag danach aus.",
        "desc_en": "Aligns life's work and deepest calling on a single axis: within 963 Hz cathedral shimmer, 6.5 Hz theta deepens inquiry, 40 Hz gamma illuminates purpose, and 12 Hz orders daily direction.",
        "method": "Hybrid", "wave": "HarmonicWarm", "sphere": "GOETTLICHE_BERUFUNG_963", "ambient_db": -13.0,
        "stages": [
            ("Ruf der Tiefe", "Call of the Deep", 15, 10.0, 6.5, 240.75, 0.50, False),
            ("40-Hz-Lebens-Vision", "40 Hz Life Vision", 10, 40.0, 40.0, 240.75, 0.50, False),
            ("Souveräne Ausrichtung", "Sovereign Alignment", 10, 12.0, 12.0, 240.75, 0.50, False),
        ],
    },
    {
        "id": "realitaets_architektur", "pillar": 4,
        "title_de": "Realitäts-Architektur / Souveräne Manifestation",
        "title_en": "Reality Architecture / Sovereign Manifestation",
        "tag_de": "Schumann → 5,2-Hz-Blaupause → 40-Hz-Schöpfungs-Siegel",
        "tag_en": "Schumann to 5.2 Hz blueprint to 40 Hz creation seal",
        "desc_de": "Das dreistufige Architektur-Protokoll im 528-Hz-Dur-Licht: 7,83 Hz öffnen das Feld, siebzehn Minuten tiefes 5,2-Hz-Theta zeichnen die innere Blaupause mit sinnlicher Klarheit, 40 Hz Gamma versiegeln die Absicht.",
        "desc_en": "The three-stage architecture protocol in 528 Hz major light: 7.83 Hz opens the field, seventeen minutes of deep 5.2 Hz theta draft the inner blueprint in vivid detail, and 40 Hz gamma seals intent.",
        "method": "Hybrid", "wave": "Sine", "sphere": "SCHOEPFER_LICHT_528", "ambient_db": -13.0,
        "stages": [
            ("Feld-Öffnung", "Opening the Field", 10, 10.0, 7.83, 264.0, 0.50, False),
            ("5,2-Hz-Blaupause", "5.2 Hz Blueprint", 17, 5.2, 5.2, 264.0, 0.50, False),
            ("40-Hz-Siegel", "40 Hz Seal", 8, 40.0, 40.0, 264.0, 0.50, False),
        ],
    },
    {
        "id": "materialisierungs_engine", "pillar": 4,
        "title_de": "Materialisierungs-Engine / Vom Geist in Materie",
        "title_en": "Materialization Engine / From Spirit to Matter",
        "tag_de": "6,3-Hz-Idee über 14 Hz Struktur in 18,5-Hz-Umsetzung",
        "tag_en": "6.3 Hz concept via 14 Hz structure into 18.5 Hz execution",
        "desc_de": "Überbrückt die Kluft zwischen Vision und greifbarem Ergebnis: 6,3 Hz formen das innere Bild, 14 Hz SMR übersetzen es in belastbare Schritte, 18,5 Hz Beta zünden unmittelbare, kraftvolle Umsetzung.",
        "desc_en": "Bridges the gap between vision and tangible form: 6.3 Hz shapes the inner model, 14 Hz SMR translates it into actionable steps, and 18.5 Hz beta ignites immediate, decisive execution.",
        "method": "Bilateral3D", "wave": "HarmonicWarm", "sphere": "MATERIE_VERDICHTUNG_417", "ambient_db": -14.0,
        "stages": [
            ("Geistige Formung", "Mental Shaping", 12, 11.0, 6.3, 208.5, 0.50, False),
            ("Struktur-Verdichtung", "Structural Condensation", 10, 14.0, 14.0, 208.5, 0.50, False),
            ("18,5-Hz-Umsetzung", "18.5 Hz Execution", 8, 18.5, 18.5, 208.5, 0.50, False),
        ],
    },
    {
        "id": "synchronizitaets_magnet", "pillar": 4,
        "title_de": "Synchronizitäts-Magnet / Kosmisches Timing",
        "title_en": "Synchronicity Magnet / Cosmic Timing",
        "tag_de": "Goldener-Schnitt-Sphäre mit 7,83 Hz → 10,5 Hz Flow",
        "tag_en": "Golden-ratio sphere with 7.83 Hz to 10.5 Hz flow",
        "desc_de": "Stimmt innere Taktung und äußere Gelegenheiten harmonisch aufeinander ab: achtzehn Minuten binaurales Einschwingen auf 7,83 Hz im Phi-Spektrum lösen Erzwingen, 10,5 Hz Alpha schärfen das Gespür für den rechten Moment.",
        "desc_en": "Tunes inner cadence to outer opportunity: eighteen minutes of binaural settling to 7.83 Hz within the Phi spectrum dissolve forcing, while 10.5 Hz alpha heightens awareness of exact timing.",
        "method": "Binaural", "wave": "Sine", "sphere": "PHI_SYNCHRONIZITAET_414", "ambient_db": -13.0,
        "stages": [
            ("Phi-Einschwingen", "Phi Attunement", 18, 10.0, 7.83, 256.0, 0.50, False),
            ("Timing-Kohärenz", "Timing Coherence", 12, 10.5, 10.5, 256.0, 0.50, False),
        ],
    },
    {
        "id": "imperiums_wohlstand", "pillar": 4,
        "title_de": "Imperiums-Wohlstand / Grenzenlose Fülle",
        "title_en": "Empire Prosperity / Boundless Abundance",
        "tag_de": "6,8-Hz-Fülle-Bewusstsein → 14 Hz Strategie → 40 Hz",
        "tag_en": "6.8 Hz abundance mindset to 14 Hz strategy to 40 Hz",
        "desc_de": "Ersetzt Mangel-Reflexe durch ruhiges Wertschöpfungs-Denken: 6,8 Hz Theta weiten den inneren Maßstab im goldenen 528-Hz-Tempel, 14 Hz klären wirtschaftliche Architektur, 40 Hz verbinden Chancen zu realem Wachstum.",
        "desc_en": "Replaces scarcity reflexes with calm value-creation thinking: 6.8 Hz theta expands inner scale in the golden 528 Hz temple, 14 Hz clarifies economic design, and 40 Hz links opportunities into real growth.",
        "method": "Hybrid", "wave": "HarmonicWarm", "sphere": "FUELLE_TEMPEL_528", "ambient_db": -13.0,
        "stages": [
            ("Weite der Fülle", "Expanse of Abundance", 14, 10.0, 6.8, 264.0, 0.50, False),
            ("Wertschöpfungs-Klarheit", "Value-Creation Clarity", 10, 14.0, 14.0, 264.0, 0.50, False),
            ("40-Hz-Chancen-Synthese", "40 Hz Opportunity Synthesis", 6, 40.0, 40.0, 264.0, 0.50, False),
        ],
    },
    {
        "id": "schoepfer_genesis", "pillar": 4,
        "title_de": "Schöpfer-Genesis / Erschaffung neuer Welten",
        "title_en": "Creator Genesis / Forging New Worlds",
        "tag_de": "22 Min 7,5-Hz-Schöpfungs-Flow + 40-Hz-Inspiration auf 639 Hz",
        "tag_en": "22 min 7.5 Hz creative flow + 40 Hz spark on 639 Hz",
        "desc_de": "Für Künstler, Gründer und Architekten bahnbrechender Werke: 22 Minuten schwebender 7,5-Hz-Flow getragen von der prozeduralen Genesis-Harfe, gekrönt von zehn Minuten 40-Hz-Durchbruch und acht Minuten 11-Hz-Formgebung.",
        "desc_en": "For creators, founders, and architects of original worlds: 22 minutes of levitating 7.5 Hz flow on the procedural Genesis Harp, crowned by ten minutes of 40 Hz breakthrough and eight minutes of 11 Hz shaping.",
        "method": "Bilateral3D", "wave": "Sine", "sphere": "GENESIS_HARFE_639", "ambient_db": -13.0,
        "stages": [
            ("Genesis-Flow", "Genesis Flow", 22, 11.0, 7.5, 319.5, 0.50, False),
            ("40-Hz-Schöpfungs-Funke", "40 Hz Genesis Spark", 10, 40.0, 40.0, 319.5, 0.50, False),
            ("Formgebung", "Shaping the Form", 8, 11.0, 11.0, 319.5, 0.50, False),
        ],
    },

    # === SÄULE V: Biologische Unsterblichkeit, Vitalität & Physische Dominanz (25–30) ===
    {
        "id": "zellulaere_verjuengung", "pillar": 5,
        "title_de": "Zelluläre Verjüngung / Biologischer Reset",
        "title_en": "Cellular Rejuvenation / Biological Reset",
        "tag_de": "285-Hz-Nektar-Sphäre mit 25 Min 1,8-Hz-Delta-Tiefenruhe",
        "tag_en": "285 Hz nectar sphere with 25 min 1.8 Hz delta restoration",
        "desc_de": "Schenkt dem Organismus tiefste parasympathische Regeneration im Wach-Ruhezustand: sanfter Abstieg bis 4,5 Hz Theta, 25 Minuten heilsame 1,8-Hz-Delta-Stille über 285-Hz-Vokal-Formanten und sanftes Auftauchen bei 7,83 Hz.",
        "desc_en": "Grants the body profound parasympathetic restoration: gentle descent to 4.5 Hz theta, 25 minutes of restorative 1.8 Hz delta stillness over 285 Hz vocal formants, and a serene rise to 7.83 Hz.",
        "method": "Binaural", "wave": "Sine", "sphere": "ZELL_NEKTAR_285", "ambient_db": -11.0,
        "stages": [
            ("Tiefen-Entlastung", "Deep Release", 15, 10.0, 4.5, 142.5, 0.50, False),
            ("1,8-Hz-Delta-Nektar", "1.8 Hz Delta Nectar", 25, 1.8, 1.8, 142.5, 0.50, False),
            ("Schumann-Erwachen", "Schumann Awakening", 5, 7.83, 7.83, 142.5, 0.50, False),
        ],
    },
    {
        "id": "imperiale_vitalitaet", "pillar": 5,
        "title_de": "Imperiale Vitalität / Testosteron & Ur-Antrieb",
        "title_en": "Imperial Vitality / Primal Drive & Vigor",
        "tag_de": "Isochrone 20,5-Hz-Kraftwelle auf 174-Hz-Urkraft-Teppich",
        "tag_en": "Isochronic 20.5 Hz vitality wave on 174 Hz primal drone",
        "desc_de": "Weckt kompromisslose körperliche Präsenz und Trainings- oder Tages-Antrieb: der 198-Hz-SoftSaw-Puls steigt zügig auf 16 Hz, entfesselt dreizehn Minuten energiegeladene 20,5 Hz Beta und erdet die Kraft bei 14,5 Hz.",
        "desc_en": "Awakens commanding physical vigor and training drive: the 198 Hz SoftSaw pulse climbs swiftly to 16 Hz, unleashes thirteen minutes of charged 20.5 Hz beta vigor, and grounds power at 14.5 Hz.",
        "method": "Isochronic", "wave": "SoftSaw", "sphere": "URKRAFT_VITAL_174", "ambient_db": -14.0,
        "stages": [
            ("Vital-Aktivierung", "Vital Activation", 7, 12.0, 16.0, 198.0, 0.48, False),
            ("20,5-Hz-Urkraft-Peak", "20.5 Hz Primal Peak", 13, 20.5, 20.5, 198.0, 0.46, False),
            ("Kontrollierte Stärke", "Controlled Strength", 5, 14.5, 14.5, 198.0, 0.50, False),
        ],
    },
    {
        "id": "hgh_tiefschlaf", "pillar": 5,
        "title_de": "HGH-Tiefschlaf / Königliche Nacht-Regeneration",
        "title_en": "HGH Deep Sleep / Royal Night Regeneration",
        "tag_de": "60 Min 4-Stufen-Abstieg bis 1,05 Hz im 136,1-Hz-Samt-Kokon",
        "tag_en": "60 min 4-stage descent to 1.05 Hz in a 136.1 Hz cocoon",
        "desc_de": "Geleitet den Geist behutsam in tiefsten, traumlosen Erholungsschlaf: von 10 Hz Alpha über 5 Hz Theta und 2 Hz Delta bis in dreißig Minuten samtige 1,05-Hz-Tiefstfrequenz unter warmem 450-Hz-Tiefpass.",
        "desc_en": "Escorts the mind smoothly into profound, restorative deep sleep: descending from 10 Hz alpha via 5 Hz theta and 2 Hz delta into thirty minutes of velvety 1.05 Hz slow-wave stillness under a warm 450 Hz lowpass.",
        "method": "Binaural", "wave": "Sine", "sphere": "KOENIGSNACHT_DELTA_136", "ambient_db": -10.0,
        "stages": [
            ("Abend-Ruhe", "Evening Calm", 5, 10.0, 10.0, 136.1, 0.50, False),
            ("Theta-Übergang", "Theta Transition", 10, 5.0, 5.0, 136.1, 0.50, False),
            ("Delta-Tor", "Delta Gateway", 15, 2.0, 2.0, 136.1, 0.50, False),
            ("Königsnacht 1,05 Hz", "Royal Night 1.05 Hz", 30, 1.05, 1.05, 136.1, 0.50, False),
        ],
    },
    {
        "id": "nervensystem_meisterschaft", "pillar": 5,
        "title_de": "Nervensystem-Meisterschaft / Vagus-Souveränität",
        "title_en": "Nervous System Mastery / Vagal Sovereignty",
        "tag_de": "Bilaterale 3D-Regulation auf 125,28-Hz-Schumann-Brandung",
        "tag_en": "Bilateral 3D regulation over 125.28 Hz Schumann surf",
        "desc_de": "Schaltet ein überdrehtes Nervensystem sanft in souveräne Vagus-Ruhe um: bilaterale 3D-Schwebungen gleiten auf 8,5 Hz und 6,2 Hz über Gaia-Brandung und schließen in balancierter 10-Hz-Kohärenz.",
        "desc_en": "Smoothly shifts an overtaxed nervous system into sovereign vagal calm: bilateral 3D modulation glides to 8.5 Hz and 6.2 Hz over Gaia surf and closes in balanced 10 Hz coherence.",
        "method": "Bilateral3D", "wave": "Sine", "sphere": "GAIA_VAGUS_125", "ambient_db": -12.0,
        "stages": [
            ("Vagus-Entspannung", "Vagal Downshift", 12, 14.0, 8.5, 174.0, 0.50, False),
            ("Parasympathische Tiefe", "Parasympathetic Depth", 8, 6.2, 6.2, 174.0, 0.50, False),
            ("Kohärente Balance", "Coherent Balance", 5, 10.0, 10.0, 174.0, 0.50, False),
        ],
    },
    {
        "id": "schmerz_muedigkeits_transzendenz", "pillar": 5,
        "title_de": "Schmerz- & Müdigkeits-Transzendenz",
        "title_en": "Pain & Fatigue Transcendence",
        "tag_de": "Monaurale 4-Hz-Entlastung gefolgt von 14-Hz-Erfrischung",
        "tag_en": "Monaural 4 Hz deep relief followed by 14 Hz renewal",
        "desc_de": "Entlastet erschöpfte Sinne und angespannte Wahrnehmung: achtzehn Minuten monaurales Absinken auf 4 Hz im schwebenden 285-Hz-Pulsar-Swell schaffen Abstand, zwölf Minuten 14 Hz SMR schenken frische Wachheit.",
        "desc_en": "Relieves exhausted senses and physical strain: eighteen minutes of monaural descent to 4 Hz inside the levitating 285 Hz Pulsar swell create restorative distance, followed by twelve minutes of crisp 14 Hz renewal.",
        "method": "Monaural", "wave": "HarmonicWarm", "sphere": "PULSAR_REGENERATION_285", "ambient_db": -12.0,
        "stages": [
            ("Tiefen-Entlastung 4 Hz", "4 Hz Deep Relief", 18, 12.0, 4.0, 174.0, 0.50, False),
            ("14-Hz-Erfrischung", "14 Hz Renewal", 12, 14.0, 14.0, 174.0, 0.50, False),
        ],
    },
    {
        "id": "zeitlose_klarheit_longevity", "pillar": 5,
        "title_de": "Zeitlose Klarheit / Neuro-Longevity 40 Hz",
        "title_en": "Timeless Clarity / Neuro-Longevity 40 Hz",
        "tag_de": "20 Min reine 40-Hz-Gamma-Pflege im kristallinen 528-Hz-Halo",
        "tag_en": "20 min pure 40 Hz gamma care in a crystalline 528 Hz halo",
        "desc_de": "Das tägliche 30-Minuten-Pflegeprotokoll für geistige Frische und neuronale Kohärenz: sanftes Aufwärmen auf 14 Hz, zwanzig Minuten reine 40-Hz-Gamma-Synchronisation über 256 Hz und erholsames Ausklingen bei 10 Hz Alpha.",
        "desc_en": "The daily 30-minute ritual for enduring mental clarity and neural coherence: gentle warm-up to 14 Hz, twenty minutes of pure 40 Hz gamma synchronization on 256 Hz, and graceful alpha integration at 10 Hz.",
        "method": "Hybrid", "wave": "Sine", "sphere": "EWIGE_JUGEND_528", "ambient_db": -15.0,
        "stages": [
            ("Sanfte Einstimmung", "Gentle Priming", 5, 10.0, 14.0, 256.0, 0.50, False),
            ("40-Hz-Longevity-Kern", "40 Hz Longevity Core", 20, 40.0, 40.0, 256.0, 0.50, False),
            ("Alpha-Ausklingen", "Alpha Integration", 5, 10.0, 10.0, 256.0, 0.50, False),
        ],
    },

    # === SÄULE VI: Transzendenz, Hermetische Meisterschaft & Kosmische Verbindung (31–36) ===
    {
        "id": "kronen_kohaerenz", "pillar": 6,
        "title_de": "Kronen-Kohärenz / Göttlicher Kanal",
        "title_en": "Crown Coherence / Divine Channel",
        "tag_de": "6-Hz-Stille in 40-Hz-Kronen-Licht über 963-Hz-Shimmer",
        "tag_en": "6 Hz stillness into 40 Hz crown light over 963 Hz shimmer",
        "desc_de": "Öffnet den weiten kathedralen Raum kontemplativer Klarheit: zwölf Minuten Sinken auf 6 Hz Theta, fünfzehn Minuten leuchtende 40-Hz-Gamma-Kohärenz in der Kronen-Singularität und geerdete Rückkehr auf 7,83 Hz.",
        "desc_en": "Opens the vast cathedral space of contemplative clarity: twelve minutes descending to 6 Hz theta, fifteen minutes of luminous 40 Hz gamma coherence in Crown Singularity, and grounded return at 7.83 Hz.",
        "method": "Hybrid", "wave": "HarmonicWarm", "sphere": "KRONEN_SINGULARITAET_963", "ambient_db": -13.0,
        "stages": [
            ("Öffnung zur Stille", "Opening to Stillness", 12, 10.0, 6.0, 240.75, 0.50, False),
            ("40-Hz-Kronen-Licht", "40 Hz Crown Light", 15, 40.0, 40.0, 240.75, 0.50, False),
            ("Schumann-Erdung", "Schumann Grounding", 8, 7.83, 7.83, 240.75, 0.50, False),
        ],
    },
    {
        "id": "hermetische_stille", "pillar": 6,
        "title_de": "Hermetische Stille / Absoluter Gedanken-Stopp",
        "title_en": "Hermetic Stillness / Absolute Thought Cessation",
        "tag_de": "Monaurale 4-Hz-Leere über dem 60,18/963-Hz-Ruhepol",
        "tag_en": "Monaural 4 Hz void above the 60.18/963 Hz stillness pole",
        "desc_de": "Bringt den inneren Monolog zu glasklarer Stille: monaurale Wellen auf 136,1 Hz führen über 6 Hz in achtzehn Minuten schwerelose 4-Hz-Theta-Grenze, getragen vom hauchzarten Äther der Hermetischen Leere.",
        "desc_en": "Quiets the inner monologue into mirror-like stillness: monaural waves on 136.1 Hz descend through 6 Hz into eighteen minutes of weightless 4 Hz theta threshold, held by the gossamer Hermetic Void.",
        "method": "Monaural", "wave": "Sine", "sphere": "HERMETISCHE_LEERE_963", "ambient_db": -12.0,
        "stages": [
            ("Verstummen", "Quieting the Mind", 12, 11.0, 6.0, 136.1, 0.50, False),
            ("4-Hz-Hermetische-Leere", "4 Hz Hermetic Void", 18, 4.0, 4.0, 136.1, 0.50, False),
            ("Sanfte Wiederkehr", "Gentle Return", 5, 8.0, 8.0, 136.1, 0.50, False),
        ],
    },
    {
        "id": "kundalini_souveraenitaet", "pillar": 6,
        "title_de": "Kundalini-Souveränität / Aufsteigende Macht",
        "title_en": "Kundalini Sovereignty / Ascending Power",
        "tag_de": "5-Stufen-Aufstieg: 7,83 → 6 → 10,5 → 40 → 10 Hz",
        "tag_en": "5-stage ascent: 7.83 to 6 to 10.5 to 40 to 10 Hz",
        "desc_de": "Fünfstufige Aufstiegs-Architektur entlang des aufsteigenden Naturton-Spektrums (136,1 bis 963 Hz): von der Erdung bei 7,83 Hz über 6 Hz Tiefe und 10,5 Hz Herz-Öffnung in den 40-Hz-Gipfel, harmonisch integriert bei 10 Hz.",
        "desc_en": "Five-stage ascent along the rising natural overtone spectrum (136.1 to 963 Hz): from 7.83 Hz grounding through 6 Hz depth and 10.5 Hz expansion to the 40 Hz summit, gracefully integrated at 10 Hz.",
        "method": "Hybrid", "wave": "HarmonicWarm", "sphere": "KUNDALINI_STROM_963", "ambient_db": -13.0,
        "stages": [
            ("Wurzel-Erdung", "Root Grounding", 8, 7.83, 7.83, 136.1, 0.50, False),
            ("Sakral-Tiefe", "Sacral Depth", 8, 6.0, 6.0, 136.1, 0.50, False),
            ("Herz-Weitung", "Heart Expansion", 8, 10.5, 10.5, 136.1, 0.50, False),
            ("40-Hz-Kronen-Strom", "40 Hz Crown Current", 10, 40.0, 40.0, 136.1, 0.50, False),
            ("Goldene Integration", "Golden Integration", 6, 10.0, 10.0, 136.1, 0.50, False),
        ],
    },
    {
        "id": "akasha_intuition", "pillar": 6,
        "title_de": "Akasha-Intuition / Wissen ohne Umweg",
        "title_en": "Akasha Intuition / Direct Knowing",
        "tag_de": "5,5-Hz-Theta im 12-Sekunden-Klang der Monolith-Glocken",
        "tag_en": "5.5 Hz theta in the 12-second resonance of Monolith Bells",
        "desc_de": "Eröffnet unmittelbares, ganzheitliches Begreifen jenseits linearer Grübelei: zweiundzwanzig Minuten binaurale Vertiefung auf 5,5 Hz Theta, begleitet von prozeduralen tibetischen Klangschalen, münden in wache 8,5-Hz-Klarheit.",
        "desc_en": "Opens immediate, holistic comprehension beyond linear rumination: twenty-two minutes of binaural descent to 5.5 Hz theta accompanied by procedural Tibetan singing bowls flow into lucid 8.5 Hz clarity.",
        "method": "Binaural", "wave": "Sine", "sphere": "MONOLITH_GLOCKEN_852", "ambient_db": -13.0,
        "stages": [
            ("Glocken-Versenkung", "Bell Immersion", 22, 10.0, 5.5, 213.0, 0.50, False),
            ("Intuitive Klarheit", "Intuitive Clarity", 13, 8.5, 8.5, 213.0, 0.50, False),
        ],
    },
    {
        "id": "astrale_architektur", "pillar": 6,
        "title_de": "Astrale Architektur / Luzide Steuerung",
        "title_en": "Astral Architecture / Lucid Navigation",
        "tag_de": "45 Min luzide Reise: 5,2 → 3,6 → 6,8 Hz im Astral-Tempel",
        "tag_en": "45 min lucid journey: 5.2 Hz to 3.6 Hz to 6.8 Hz temple",
        "desc_de": "Führt das wache Bewusstsein tief an die Traumgrenze ohne Schlafverlust: über 5,2 Hz gleitet die Sitzung zwanzig Minuten in die plastische 3,6-Hz-Tiefe des Astral-Tempels und hält luzide Erinnerung bei 6,8 Hz fest.",
        "desc_en": "Guides lucid awareness to the threshold of dreaming without losing witness clarity: through 5.2 Hz into twenty minutes of vivid 3.6 Hz depth in the Astral Temple, sealing lucid recall at 6.8 Hz.",
        "method": "Binaural", "wave": "HarmonicWarm", "sphere": "ASTRAL_TEMPEL_852", "ambient_db": -13.0,
        "stages": [
            ("Schwelle des Tempels", "Temple Threshold", 15, 10.0, 5.2, 180.0, 0.50, False),
            ("3,6-Hz-Astral-Tiefe", "3.6 Hz Astral Depth", 20, 3.6, 3.6, 180.0, 0.50, False),
            ("Luzide Bewahrung", "Lucid Retention", 10, 6.8, 6.8, 180.0, 0.50, False),
        ],
    },
    {
        "id": "die_ewige_achse", "pillar": 6,
        "title_de": "Die Ewige Achse / Epsilon-Einheit",
        "title_en": "The Eternal Axis / Epsilon Unity",
        "tag_de": "50 Min Kontemplation bis 0,5 Hz Epsilon auf 136,1 Hz",
        "tag_en": "50 min contemplation to 0.5 Hz Epsilon on 136.1 Hz",
        "desc_de": "Die Krönung von Vol. 6: fünfzehn Minuten monauraler Abstieg auf 3 Hz Delta öffnen das Tor zu dreißig Minuten zeitloser 0,5-Hz-Epsilon-Einheit auf der kosmischen Tiefen-Achse, sanft abgeschlossen bei 7,83 Hz.",
        "desc_en": "The crown jewel of Vol. 6: fifteen minutes of monaural descent to 3 Hz delta unlock thirty minutes of timeless 0.5 Hz Epsilon unity on the cosmic deep axis, closing serenely at 7.83 Hz.",
        "method": "Monaural", "wave": "Sine", "sphere": "EWIGE_ACHSE_136", "ambient_db": -11.0,
        "stages": [
            ("Tor der Ewigkeit", "Gate of Eternity", 15, 8.0, 3.0, 120.375, 0.50, False),
            ("0,5-Hz-Epsilon-Einheit", "0.5 Hz Epsilon Unity", 30, 0.5, 0.5, 120.375, 0.50, False),
            ("Rückkehr zur Erde", "Return to Earth", 5, 7.83, 7.83, 120.375, 0.50, False),
        ],
    },
]

# ---------------------------------------------------------------------------
# Strict Validation Before Code Generation
# ---------------------------------------------------------------------------
assert len(PRESETS) == 36, f"Expected 36 presets, got {len(PRESETS)}"
assert len({p["id"] for p in PRESETS}) == 36, "Duplicate preset IDs!"
sphere_ids = [s[0] for s in SPHERES]
preset_spheres = [p["sphere"] for p in PRESETS]
assert preset_spheres == sphere_ids, "1:1 pairing between Presets 1..36 and Spheres 1..36 violated!"

for idx, p in enumerate(PRESETS, 1):
    assert len(p["tag_de"]) <= 60, f"Preset #{idx} DE tagline > 60 chars ({len(p['tag_de'])}): {p['tag_de']}"
    assert len(p["tag_en"]) <= 60, f"Preset #{idx} EN tagline > 60 chars ({len(p['tag_en'])}): {p['tag_en']}"
    assert p["title_de"] != p["title_en"], f"Preset #{idx} title not translated"
    assert p["desc_de"] != p["desc_en"], f"Preset #{idx} desc not translated"
    assert len(p["stages"]) >= 2, f"Preset #{idx} must have >= 2 stages"

EXPECTED_MINUTES = [
    45, 40, 35, 35, 30, 35,
    25, 30, 25, 20, 30, 15,
    20, 20, 25, 20, 15, 25,
    35, 35, 30, 30, 30, 40,
    45, 25, 60, 25, 30, 30,
    35, 35, 40, 35, 45, 50,
]
for idx, (p, exp_m) in enumerate(zip(PRESETS, EXPECTED_MINUTES), 1):
    tot = sum(st[2] for st in p["stages"])
    assert tot == exp_m, f"Preset #{idx} ({p['id']}) total minutes {tot} != expected {exp_m}"

TOTAL_STAGES = sum(len(p["stages"]) for p in PRESETS)

def esc_rs(s: str) -> str:
    return s.replace("\\", "\\\\").replace('"', '\\"')

def esc_kt(s: str) -> str:
    return s.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$")

def fmt_f32_rs(v: float) -> str:
    s = f"{v:.4f}".rstrip("0").rstrip(".")
    if "." not in s:
        s += ".0"
    return s

def fmt_f32_kt(v: float) -> str:
    s = f"{v:.4f}".rstrip("0").rstrip(".")
    if "." not in s:
        s += ".0"
    return s + "f"

METHOD_RS = {
    "Binaural": "EntrainmentMode::Binaural",
    "Isochronic": "EntrainmentMode::Isochronic",
    "Monaural": "EntrainmentMode::Monaural",
    "Bilateral3D": "EntrainmentMode::Bilateral",
    "Hybrid": "EntrainmentMode::Hybrid",
}

METHOD_KT = {
    "Binaural": "EntrainmentMethodV2.BINAURAL",
    "Isochronic": "EntrainmentMethodV2.ISOCHRONIC",
    "Monaural": "EntrainmentMethodV2.MONAURAL",
    "Bilateral3D": "EntrainmentMethodV2.BILATERAL_3D",
    "Hybrid": "EntrainmentMethodV2.HYBRID",
}

WAVE_RS = {
    "Sine": "DivineCarrierWaveV6::Sine",
    "Triangle": "DivineCarrierWaveV6::Triangle",
    "SoftSaw": "DivineCarrierWaveV6::SoftSaw",
    "HarmonicWarm": "DivineCarrierWaveV6::HarmonicWarm",
}

WAVE_KT = {
    "Sine": "CarrierWaveV2.SINE",
    "Triangle": "CarrierWaveV2.TRIANGLE",
    "SoftSaw": "CarrierWaveV2.SOFT_SAW",
    "HarmonicWarm": "CarrierWaveV2.HARMONIC_WARM",
}

PILLAR_DE = {
    1: "Säule I — Geistige Allmacht & Strategische Allwissenheit",
    2: "Säule II — Unerschütterlicher Wille & Eiserne Souveränität",
    3: "Säule III — Göttliches Charisma, Rhetorik & Massen-Resonanz",
    4: "Säule IV — Realitäts-Architektur, Manifestation & Schöpfungskraft",
    5: "Säule V — Biologische Unsterblichkeit, Vitalität & Physische Dominanz",
    6: "Säule VI — Transzendenz, Hermetische Meisterschaft & Kosmische Verbindung",
}

PILLAR_EN = {
    1: "Pillar I — Mental Omnipotence & Strategic Omniscience",
    2: "Pillar II — Unyielding Will & Iron Sovereignty",
    3: "Pillar III — Divine Charisma, Rhetoric & Mass Resonance",
    4: "Pillar IV — Reality Architecture, Manifestation & Creative Power",
    5: "Pillar V — Biological Longevity, Vitality & Physical Dominance",
    6: "Pillar VI — Transcendence, Hermetic Mastery & Cosmic Connection",
}

# ---------------------------------------------------------------------------
# 1. Generate Rust spheres_v6_data.rs
# ---------------------------------------------------------------------------
def gen_rust_spheres() -> str:
    lines = [
        "//! Vol. 6 — Die 36 Göttlichen Klangsphären (`DivineSphereV6`).",
        "//!",
        "//! Generiert aus einer gemeinsamen Quelle (`tools/gen_v6.py`) für 100 %",
        "//! mathematische, strukturelle und zweisprachige Parität mit Kotlin/Android.",
        "",
        "#[allow(non_camel_case_types)]",
        "#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash)]",
        "#[repr(u8)]",
        "pub enum DivineSphereV6 {",
    ]
    for i, s in enumerate(SPHERES):
        lines.append(f"    {s[0]} = {i},")
    lines += [
        "}",
        "",
        "impl DivineSphereV6 {",
        "    pub const COUNT: usize = 36;",
        "",
        "    pub const ALL: [DivineSphereV6; 36] = [",
    ]
    for s in SPHERES:
        lines.append(f"        Self::{s[0]},")
    lines += [
        "    ];",
        "",
        "    pub const fn index(self) -> usize {",
        "        self as usize",
        "    }",
        "",
        "    pub const fn from_index(idx: usize) -> Option<Self> {",
        "        if idx < Self::ALL.len() {",
        "            Some(Self::ALL[idx])",
        "        } else {",
        "            None",
        "        }",
        "    }",
        "",
        "    pub const fn pillar(self) -> u8 {",
        "        match self {",
    ]
    for s in SPHERES:
        lines.append(f"            Self::{s[0]} => {s[1]},")
    lines += [
        "        }",
        "    }",
        "",
        "    pub const fn hz(self) -> f32 {",
        "        match self {",
    ]
    for s in SPHERES:
        lines.append(f"            Self::{s[0]} => {fmt_f32_rs(s[2])},")
    lines += [
        "        }",
        "    }",
        "",
        "    pub const fn label_de(self) -> &'static str {",
        "        match self {",
    ]
    for s in SPHERES:
        lines.append(f'            Self::{s[0]} => "{esc_rs(s[3])}",')
    lines += [
        "        }",
        "    }",
        "",
        "    pub const fn label_en(self) -> &'static str {",
        "        match self {",
    ]
    for s in SPHERES:
        lines.append(f'            Self::{s[0]} => "{esc_rs(s[4])}",')
    lines += [
        "        }",
        "    }",
        "",
        "    pub const fn label(self, english: bool) -> &'static str {",
        "        if english { self.label_en() } else { self.label_de() }",
        "    }",
        "",
        "    pub const fn topology(self) -> &'static str {",
        "        match self {",
    ]
    for s in SPHERES:
        lines.append(f'            Self::{s[0]} => "{esc_rs(s[5])}",')
    lines += [
        "        }",
        "    }",
        "",
        "    pub const fn character_de(self) -> &'static str {",
        "        match self {",
    ]
    for s in SPHERES:
        lines.append(f'            Self::{s[0]} => "{esc_rs(s[6])}",')
    lines += [
        "        }",
        "    }",
        "",
        "    pub const fn character_en(self) -> &'static str {",
        "        match self {",
    ]
    for s in SPHERES:
        lines.append(f'            Self::{s[0]} => "{esc_rs(s[7])}",')
    lines += [
        "        }",
        "    }",
        "",
        "    pub const fn character(self, english: bool) -> &'static str {",
        "        if english { self.character_en() } else { self.character_de() }",
        "    }",
        "}",
        "",
    ]
    return "\n".join(lines)

# ---------------------------------------------------------------------------
# 2. Generate Rust presets_divine_v6.rs
# ---------------------------------------------------------------------------
def gen_rust_presets() -> str:
    lines = [
        "//! Vol. 6 — Die 36 Göttlichen Mehrphasen-Presets (`PresetsDivineV6`).",
        "//!",
        "//! 6 Säulen à 6 Programme, 1:1 gekoppelt mit den 36 Göttlichen Klangsphären",
        "//! (`DivineSphereV6`). Generiert aus `tools/gen_v6.py` für 100 % Parität mit Kotlin.",
        "",
        "use crate::model::{EntrainmentMode, FrequencyStage, ProgramCategory, RampCurve};",
        "use crate::spheres_v6_data::DivineSphereV6;",
        "",
        "#[derive(Debug, Clone, Copy, PartialEq, Eq)]",
        "pub enum DivineCarrierWaveV6 {",
        "    Sine,",
        "    Triangle,",
        "    SoftSaw,",
        "    HarmonicWarm,",
        "}",
        "",
        "#[derive(Debug, Clone, Copy)]",
        "pub struct PhaseEvaluationV6 {",
        "    pub phase_index: usize,",
        "    pub beat_hz: f32,",
        "    pub carrier_hz: f32,",
        "    pub progress: f32,",
        "}",
        "",
        "#[allow(dead_code)]",
        "#[derive(Debug, Clone)]",
        "pub struct DivinePresetV6 {",
        "    pub id: &'static str,",
        "    pub pillar: u8,",
        "    pub title: &'static str,",
        "    pub title_en: &'static str,",
        "    pub tagline: &'static str,",
        "    pub tagline_en: &'static str,",
        "    pub category: ProgramCategory,",
        "    pub description: &'static str,",
        "    pub description_en: &'static str,",
        "    pub method: EntrainmentMode,",
        "    pub carrier_wave: DivineCarrierWaveV6,",
        "    pub sphere: DivineSphereV6,",
        "    pub ambient_db: f32,",
        "    pub stages: Vec<FrequencyStage>,",
        "}",
        "",
        "#[allow(dead_code)]",
        "impl DivinePresetV6 {",
        "    pub fn total_minutes(&self) -> u32 {",
        "        self.stages.iter().map(|s| s.minutes).sum()",
        "    }",
        "",
        "    pub fn total_seconds(&self) -> f32 {",
        "        self.total_minutes() as f32 * 60.0",
        "    }",
        "",
        "    pub fn evaluate_phase(&self, elapsed_sec: f32) -> PhaseEvaluationV6 {",
        "        let clamped = elapsed_sec.max(0.0);",
        "        let mut cursor = 0.0f32;",
        "        for (idx, st) in self.stages.iter().enumerate() {",
        "            let dur = (st.minutes.max(1) as f32) * 60.0;",
        "            if clamped < cursor + dur || idx + 1 == self.stages.len() {",
        "                let local = (clamped - cursor).clamp(0.0, dur);",
        "                let t = (local / dur).clamp(0.0, 1.0);",
        "                let smooth = t * t * (3.0 - 2.0 * t);",
        "                let beat = st.start_hz + (st.end_hz - st.start_hz) * smooth;",
        "                return PhaseEvaluationV6 {",
        "                    phase_index: idx,",
        "                    beat_hz: beat,",
        "                    carrier_hz: st.carrier_hz,",
        "                    progress: t,",
        "                };",
        "            }",
        "            cursor += dur;",
        "        }",
        "        let last = self.stages.last().expect(\"DivinePresetV6 has at least one stage\");",
        "        PhaseEvaluationV6 {",
        "            phase_index: self.stages.len().saturating_sub(1),",
        "            beat_hz: last.end_hz,",
        "            carrier_hz: last.carrier_hz,",
        "            progress: 1.0,",
        "        }",
        "    }",
        "}",
        "",
        "#[allow(clippy::too_many_arguments)]",
        "fn st(",
        "    label: &str,",
        "    label_en: &str,",
        "    minutes: u32,",
        "    start_hz: f32,",
        "    end_hz: f32,",
        "    carrier_hz: f32,",
        "    duty: f32,",
        "    gamma: bool,",
        ") -> FrequencyStage {",
        "    let s = FrequencyStage::new(label, minutes, start_hz, end_hz, carrier_hz, duty)",
        "        .en(label_en)",
        "        .curve(RampCurve::SmoothStep);",
        "    if gamma { s.with_gamma() } else { s }",
        "}",
        "",
        "pub fn divine_presets_v6() -> Vec<DivinePresetV6> {",
        "    vec![",
    ]
    for p in PRESETS:
        lines.append("        DivinePresetV6 {")
        lines.append(f'            id: "{esc_rs(p["id"])}",')
        lines.append(f'            pillar: {p["pillar"]},')
        lines.append(f'            title: "{esc_rs(p["title_de"])}",')
        lines.append(f'            title_en: "{esc_rs(p["title_en"])}",')
        lines.append(f'            tagline: "{esc_rs(p["tag_de"])}",')
        lines.append(f'            tagline_en: "{esc_rs(p["tag_en"])}",')
        lines.append("            category: ProgramCategory::Goettlich,")
        lines.append(f'            description: "{esc_rs(p["desc_de"])}",')
        lines.append(f'            description_en: "{esc_rs(p["desc_en"])}",')
        lines.append(f'            method: {METHOD_RS[p["method"]]},')
        lines.append(f'            carrier_wave: {WAVE_RS[p["wave"]]},')
        lines.append(f'            sphere: DivineSphereV6::{p["sphere"]},')
        lines.append(f'            ambient_db: {fmt_f32_rs(p["ambient_db"])},')
        lines.append("            stages: vec![")
        for s in p["stages"]:
            g = "true" if s[7] else "false"
            lines.append(
                f'                st("{esc_rs(s[0])}", "{esc_rs(s[1])}", {s[2]}, '
                f'{fmt_f32_rs(s[3])}, {fmt_f32_rs(s[4])}, {fmt_f32_rs(s[5])}, {fmt_f32_rs(s[6])}, {g}),'
            )
        lines.append("            ],")
        lines.append("        },")
    lines += [
        "    ]",
        "}",
        "",
        "#[cfg(test)]",
        "mod tests {",
        "    use super::*;",
        "    use std::collections::HashSet;",
        "",
        "    #[test]",
        "    fn genau_36_goettliche_presets_und_1_zu_1_sphaeren() {",
        "        let all = divine_presets_v6();",
        "        assert_eq!(all.len(), 36);",
        "        let ids: HashSet<_> = all.iter().map(|p| p.id).collect();",
        "        assert_eq!(ids.len(), 36);",
        "        for (idx, p) in all.iter().enumerate() {",
        "            assert_eq!(p.sphere, DivineSphereV6::ALL[idx]);",
        "            assert_eq!(p.category, ProgramCategory::Goettlich);",
        "            assert!(!p.title.is_empty() && !p.title_en.is_empty());",
        "            assert!(p.tagline.chars().count() <= 60, \"{}: DE tagline > 60\", p.id);",
        "            assert!(p.tagline_en.chars().count() <= 60, \"{}: EN tagline > 60\", p.id);",
        "            assert!(!p.description.is_empty() && !p.description_en.is_empty());",
        "            assert!(p.total_minutes() >= 15);",
        "            let e0 = p.evaluate_phase(0.0);",
        "            let em = p.evaluate_phase(p.total_seconds() * 0.5);",
        "            let e1 = p.evaluate_phase(p.total_seconds());",
        "            assert!(e0.beat_hz.is_finite() && em.beat_hz.is_finite() && e1.beat_hz.is_finite());",
        "            assert!(e0.carrier_hz >= 80.0 && e1.carrier_hz >= 80.0);",
        "        }",
        "    }",
        "}",
        "",
    ]
    return "\n".join(lines)

# ---------------------------------------------------------------------------
# 3. Generate Kotlin SpheresV6Data.kt
# ---------------------------------------------------------------------------
def gen_kotlin_spheres() -> str:
    lines = [
        "package com.example.audio",
        "",
        "import com.example.model.DefaultAmbientSound",
        "import com.example.model.Lang",
        "",
        "/**",
        " * Vol. 6 — Die 36 Göttlichen Klangsphären (`DivineSphereV6`).",
        " *",
        " * Generiert aus `tools/gen_v6.py` — 100 % Parität mit Rust `spheres_v6_data.rs`.",
        " */",
        "enum class DivineSphereV6(",
        "    val pillar: Int,",
        "    val hz: Float,",
        "    val labelDe: String,",
        "    val labelEn: String,",
        "    val topology: String,",
        "    val characterDe: String,",
        "    val characterEn: String,",
        "    val fallbackAmbient: DefaultAmbientSound",
        ") {",
    ]
    for idx, s in enumerate(SPHERES):
        sep = ";" if idx == len(SPHERES) - 1 else ","
        lines.append(
            f'    {s[0]}('
            f'{s[1]}, {fmt_f32_kt(s[2])}, '
            f'"{esc_kt(s[3])}", "{esc_kt(s[4])}", '
            f'"{esc_kt(s[5])}", '
            f'"{esc_kt(s[6])}", "{esc_kt(s[7])}", '
            f'DefaultAmbientSound.{s[8]}){sep}'
        )
    lines += [
        "",
        "    fun label(lang: Lang): String = if (lang.isEnglish) labelEn else labelDe",
        "    fun character(lang: Lang): String = if (lang.isEnglish) characterEn else characterDe",
        "",
        "    companion object {",
        "        const val COUNT: Int = 36",
        "        val ALL: List<DivineSphereV6> = entries",
        "",
        "        fun fromIndex(index: Int): DivineSphereV6? =",
        "            entries.getOrNull(index)",
        "",
        "        fun fromOneBased(id: Int): DivineSphereV6? =",
        "            if (id in 1..COUNT) entries[id - 1] else null",
        "    }",
        "}",
        "",
    ]
    return "\n".join(lines)

# ---------------------------------------------------------------------------
# 4. Generate Kotlin PresetsDivineV6.kt
# ---------------------------------------------------------------------------
def gen_kotlin_presets() -> str:
    lines = [
        "package com.example.audio",
        "",
        "import com.example.model.Lang",
        "",
        "data class DivineStageV6(",
        "    val labelDe: String,",
        "    val labelEn: String,",
        "    val durationMinutes: Int,",
        "    val startBeatHz: Float,",
        "    val endBeatHz: Float,",
        "    val carrierHz: Float,",
        "    val dutyCycle: Float = 0.50f,",
        "    val gammaOverlay: Boolean = false",
        ") {",
        "    fun label(lang: Lang): String = if (lang.isEnglish) labelEn else labelDe",
        "}",
        "",
        "data class DivinePhaseEvaluationV6(",
        "    val phaseIndex: Int,",
        "    val beatHz: Float,",
        "    val carrierHz: Float,",
        "    val progress: Float",
        ")",
        "",
        "data class DivinePresetV6(",
        "    val id: String,",
        "    val pillar: Int,",
        "    val titleDe: String,",
        "    val titleEn: String,",
        "    val taglineDe: String,",
        "    val taglineEn: String,",
        "    val descriptionDe: String,",
        "    val descriptionEn: String,",
        "    val method: EntrainmentMethodV2,",
        "    val carrierWave: CarrierWaveV2,",
        "    val sphere: DivineSphereV6,",
        "    val ambientDb: Float,",
        "    val stages: List<DivineStageV6>",
        ") {",
        "    val totalMinutes: Int get() = stages.sumOf { it.durationMinutes }",
        "    val totalSeconds: Float get() = totalMinutes * 60f",
        "",
        "    fun title(lang: Lang): String = if (lang.isEnglish) titleEn else titleDe",
        "    fun tagline(lang: Lang): String = if (lang.isEnglish) taglineEn else taglineDe",
        "    fun description(lang: Lang): String = if (lang.isEnglish) descriptionEn else descriptionDe",
        "",
        "    fun evaluatePhase(elapsedSec: Float): DivinePhaseEvaluationV6 {",
        "        val clamped = elapsedSec.coerceAtLeast(0f)",
        "        var cursor = 0f",
        "        for (idx in stages.indices) {",
        "            val st = stages[idx]",
        "            val dur = st.durationMinutes.coerceAtLeast(1) * 60f",
        "            if (clamped < cursor + dur || idx == stages.lastIndex) {",
        "                val local = (clamped - cursor).coerceIn(0f, dur)",
        "                val t = (local / dur).coerceIn(0f, 1f)",
        "                val smooth = t * t * (3f - 2f * t)",
        "                val beat = st.startBeatHz + (st.endBeatHz - st.startBeatHz) * smooth",
        "                return DivinePhaseEvaluationV6(",
        "                    phaseIndex = idx,",
        "                    beatHz = beat,",
        "                    carrierHz = st.carrierHz,",
        "                    progress = t",
        "                )",
        "            }",
        "            cursor += dur",
        "        }",
        "        val last = stages.last()",
        "        return DivinePhaseEvaluationV6(",
        "            phaseIndex = stages.lastIndex,",
        "            beatHz = last.endBeatHz,",
        "            carrierHz = last.carrierHz,",
        "            progress = 1f",
        "        )",
        "    }",
        "}",
        "",
        "/**",
        " * Vol. 6 — Die 36 Göttlichen Mehrphasen-Presets (6 Säulen à 6 Programme).",
        " * Generiert aus `tools/gen_v6.py` — 100 % Parität mit Rust `presets_divine_v6.rs`.",
        " */",
        "object PresetsDivineV6 {",
        "    const val CATEGORY_DE = \"Göttlich\"",
        "    const val CATEGORY_EN = \"Divine\"",
        "    const val ACCENT_HEX = 0xFFF5C97BL",
        f"    const val TOTAL_STAGES = {TOTAL_STAGES}",
        "",
        "    val ALL: List<DivinePresetV6> = listOf(",
    ]
    for idx, p in enumerate(PRESETS):
        comma = "" if idx == len(PRESETS) - 1 else ","
        lines.append("        DivinePresetV6(")
        lines.append(f'            id = "{esc_kt(p["id"])}",')
        lines.append(f'            pillar = {p["pillar"]},')
        lines.append(f'            titleDe = "{esc_kt(p["title_de"])}",')
        lines.append(f'            titleEn = "{esc_kt(p["title_en"])}",')
        lines.append(f'            taglineDe = "{esc_kt(p["tag_de"])}",')
        lines.append(f'            taglineEn = "{esc_kt(p["tag_en"])}",')
        lines.append(f'            descriptionDe = "{esc_kt(p["desc_de"])}",')
        lines.append(f'            descriptionEn = "{esc_kt(p["desc_en"])}",')
        lines.append(f'            method = {METHOD_KT[p["method"]]},')
        lines.append(f'            carrierWave = {WAVE_KT[p["wave"]]},')
        lines.append(f'            sphere = DivineSphereV6.{p["sphere"]},')
        lines.append(f'            ambientDb = {fmt_f32_kt(p["ambient_db"])},')
        lines.append("            stages = listOf(")
        for sidx, s in enumerate(p["stages"]):
            sc = "" if sidx == len(p["stages"]) - 1 else ","
            g = "true" if s[7] else "false"
            lines.append(
                f'                DivineStageV6("{esc_kt(s[0])}", "{esc_kt(s[1])}", {s[2]}, '
                f'{fmt_f32_kt(s[3])}, {fmt_f32_kt(s[4])}, {fmt_f32_kt(s[5])}, {fmt_f32_kt(s[6])}, {g}){sc}'
            )
        lines.append("            )")
        lines.append(f"        ){comma}")
    lines += [
        "    )",
        "",
        "    fun byId(id: String): DivinePresetV6? = ALL.firstOrNull { it.id == id }",
        "}",
        "",
    ]
    return "\n".join(lines)

def main() -> int:
    (RUST_SRC / "spheres_v6_data.rs").write_text(gen_rust_spheres(), encoding="utf-8")
    (RUST_SRC / "presets_divine_v6.rs").write_text(gen_rust_presets(), encoding="utf-8")
    (KT_AUDIO / "SpheresV6Data.kt").write_text(gen_kotlin_spheres(), encoding="utf-8")
    (KT_AUDIO / "PresetsDivineV6.kt").write_text(gen_kotlin_presets(), encoding="utf-8")
    print(f"Generated Vol. 6 parity files successfully: 36 spheres, 36 presets, {TOTAL_STAGES} stages.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
