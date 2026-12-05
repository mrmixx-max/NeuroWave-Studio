//! DIE 23 HARMONISCHEN SOLFEGGIO-SPHAEREN (Vol. 4).
//!
//! AUS EINER QUELLE ERZEUGT (tools/gen_v4.py). Nicht von Hand aendern -
//! die Android-Fassung wird aus derselben Tabelle erzeugt.

#[allow(non_camel_case_types)]
#[derive(Clone, Copy, PartialEq, Eq, Debug)]
pub enum SolfeggioSphereV4 {
    SAMT_174,
    BERNSTEIN_174,
    NEKTAR_285,
    PERLEN_285,
    ERDGOLD_396,
    ABENDROT_396,
    HORIZONT_417,
    SEIDE_417,
    ELYSIUM_432,
    SOLARIS_528,
    ENGELCHOR_528,
    KRISTALL_528,
    HERZKLANG_639,
    HARFE_639,
    AZUR_741,
    DIAMANT_741,
    STERNENTOR_852,
    TEMPEL_852,
    KRONENLICHT_963,
    NIRVANA_963,
    OM_KOSMOS_136,
    GAIA_125,
    PHI_GOLD_414,
}

#[allow(dead_code)]
impl SolfeggioSphereV4 {
    /// Alle 23 Sphären in Reihenfolge.
    pub const ALL: [SolfeggioSphereV4; 23] = [
        SolfeggioSphereV4::SAMT_174,
        SolfeggioSphereV4::BERNSTEIN_174,
        SolfeggioSphereV4::NEKTAR_285,
        SolfeggioSphereV4::PERLEN_285,
        SolfeggioSphereV4::ERDGOLD_396,
        SolfeggioSphereV4::ABENDROT_396,
        SolfeggioSphereV4::HORIZONT_417,
        SolfeggioSphereV4::SEIDE_417,
        SolfeggioSphereV4::ELYSIUM_432,
        SolfeggioSphereV4::SOLARIS_528,
        SolfeggioSphereV4::ENGELCHOR_528,
        SolfeggioSphereV4::KRISTALL_528,
        SolfeggioSphereV4::HERZKLANG_639,
        SolfeggioSphereV4::HARFE_639,
        SolfeggioSphereV4::AZUR_741,
        SolfeggioSphereV4::DIAMANT_741,
        SolfeggioSphereV4::STERNENTOR_852,
        SolfeggioSphereV4::TEMPEL_852,
        SolfeggioSphereV4::KRONENLICHT_963,
        SolfeggioSphereV4::NIRVANA_963,
        SolfeggioSphereV4::OM_KOSMOS_136,
        SolfeggioSphereV4::GAIA_125,
        SolfeggioSphereV4::PHI_GOLD_414,
    ];

    /// Referenzfrequenz in Hz.
    pub fn hz(self) -> f32 {
        match self {
            SolfeggioSphereV4::SAMT_174 => 174.0f32,
            SolfeggioSphereV4::BERNSTEIN_174 => 174.0f32,
            SolfeggioSphereV4::NEKTAR_285 => 285.0f32,
            SolfeggioSphereV4::PERLEN_285 => 285.0f32,
            SolfeggioSphereV4::ERDGOLD_396 => 396.0f32,
            SolfeggioSphereV4::ABENDROT_396 => 396.0f32,
            SolfeggioSphereV4::HORIZONT_417 => 417.0f32,
            SolfeggioSphereV4::SEIDE_417 => 417.0f32,
            SolfeggioSphereV4::ELYSIUM_432 => 432.0f32,
            SolfeggioSphereV4::SOLARIS_528 => 528.0f32,
            SolfeggioSphereV4::ENGELCHOR_528 => 528.0f32,
            SolfeggioSphereV4::KRISTALL_528 => 528.0f32,
            SolfeggioSphereV4::HERZKLANG_639 => 639.0f32,
            SolfeggioSphereV4::HARFE_639 => 639.0f32,
            SolfeggioSphereV4::AZUR_741 => 741.0f32,
            SolfeggioSphereV4::DIAMANT_741 => 741.0f32,
            SolfeggioSphereV4::STERNENTOR_852 => 852.0f32,
            SolfeggioSphereV4::TEMPEL_852 => 852.0f32,
            SolfeggioSphereV4::KRONENLICHT_963 => 963.0f32,
            SolfeggioSphereV4::NIRVANA_963 => 963.0f32,
            SolfeggioSphereV4::OM_KOSMOS_136 => 136.1f32,
            SolfeggioSphereV4::GAIA_125 => 125.28f32,
            SolfeggioSphereV4::PHI_GOLD_414 => 414.2f32,
        }
    }

    /// DSP-Topologie - welche der 23 harmonischen Algorithmen greift.
    pub fn topology(self) -> &'static str {
        match self {
            SolfeggioSphereV4::SAMT_174 => "warm_sub",
            SolfeggioSphereV4::BERNSTEIN_174 => "just_triad",
            SolfeggioSphereV4::NEKTAR_285 => "vowel_morph",
            SolfeggioSphereV4::PERLEN_285 => "glass_swell",
            SolfeggioSphereV4::ERDGOLD_396 => "tape_pad",
            SolfeggioSphereV4::ABENDROT_396 => "add9_wave",
            SolfeggioSphereV4::HORIZONT_417 => "filter_bloom",
            SolfeggioSphereV4::SEIDE_417 => "warm_fm",
            SolfeggioSphereV4::ELYSIUM_432 => "harmonic_ladder",
            SolfeggioSphereV4::SOLARIS_528 => "shimmer_gold",
            SolfeggioSphereV4::ENGELCHOR_528 => "soft_cluster",
            SolfeggioSphereV4::KRISTALL_528 => "bell_drops",
            SolfeggioSphereV4::HERZKLANG_639 => "bilateral_sway",
            SolfeggioSphereV4::HARFE_639 => "penta_pluck",
            SolfeggioSphereV4::AZUR_741 => "air_breath",
            SolfeggioSphereV4::DIAMANT_741 => "pure_halo",
            SolfeggioSphereV4::STERNENTOR_852 => "veil_formant",
            SolfeggioSphereV4::TEMPEL_852 => "bowl_harmonics",
            SolfeggioSphereV4::KRONENLICHT_963 => "crown_shimmer",
            SolfeggioSphereV4::NIRVANA_963 => "soft_veil",
            SolfeggioSphereV4::OM_KOSMOS_136 => "cosmic_fifth",
            SolfeggioSphereV4::GAIA_125 => "gaia_harmonics",
            SolfeggioSphereV4::PHI_GOLD_414 => "phi_float",
        }
    }

    /// Deutscher Anzeigename.
    pub fn name(self) -> &'static str {
        match self {
            SolfeggioSphereV4::SAMT_174 => "Samt-Fundament",
            SolfeggioSphereV4::BERNSTEIN_174 => "Bernstein-Kathedrale",
            SolfeggioSphereV4::NEKTAR_285 => "Zell-Nektar",
            SolfeggioSphereV4::PERLEN_285 => "Perlen-Harmonika",
            SolfeggioSphereV4::ERDGOLD_396 => "Erdgold-Pad",
            SolfeggioSphereV4::ABENDROT_396 => "Abendrot-Welle",
            SolfeggioSphereV4::HORIZONT_417 => "Wandel-Horizont",
            SolfeggioSphereV4::SEIDE_417 => "Seiden-Äther",
            SolfeggioSphereV4::ELYSIUM_432 => "Elysium-Kammerton",
            SolfeggioSphereV4::SOLARIS_528 => "Goldene Solaris",
            SolfeggioSphereV4::ENGELCHOR_528 => "Licht-Chor",
            SolfeggioSphereV4::KRISTALL_528 => "Kristall-Garten",
            SolfeggioSphereV4::HERZKLANG_639 => "Herz-Resonanz",
            SolfeggioSphereV4::HARFE_639 => "Äther-Harfe",
            SolfeggioSphereV4::AZUR_741 => "Azur-Klarheit",
            SolfeggioSphereV4::DIAMANT_741 => "Diamant-Fokus",
            SolfeggioSphereV4::STERNENTOR_852 => "Sternentor-Äther",
            SolfeggioSphereV4::TEMPEL_852 => "Goldene Klangschalen",
            SolfeggioSphereV4::KRONENLICHT_963 => "Kronen-Licht",
            SolfeggioSphereV4::NIRVANA_963 => "Platin-Stille",
            SolfeggioSphereV4::OM_KOSMOS_136 => "Om-Urklang",
            SolfeggioSphereV4::GAIA_125 => "Schumann-Sphäre",
            SolfeggioSphereV4::PHI_GOLD_414 => "Goldener Schnitt",
        }
    }

    /// Englischer Anzeigename.
    pub fn name_en(self) -> &'static str {
        match self {
            SolfeggioSphereV4::SAMT_174 => "Velvet Foundation",
            SolfeggioSphereV4::BERNSTEIN_174 => "Amber Cathedral",
            SolfeggioSphereV4::NEKTAR_285 => "Cell Nectar",
            SolfeggioSphereV4::PERLEN_285 => "Pearl Harmonica",
            SolfeggioSphereV4::ERDGOLD_396 => "Earth Gold Pad",
            SolfeggioSphereV4::ABENDROT_396 => "Sunset Wave",
            SolfeggioSphereV4::HORIZONT_417 => "Change Horizon",
            SolfeggioSphereV4::SEIDE_417 => "Silk Ether",
            SolfeggioSphereV4::ELYSIUM_432 => "Elysium Concert Pitch",
            SolfeggioSphereV4::SOLARIS_528 => "Golden Solaris",
            SolfeggioSphereV4::ENGELCHOR_528 => "Light Choir",
            SolfeggioSphereV4::KRISTALL_528 => "Crystal Garden",
            SolfeggioSphereV4::HERZKLANG_639 => "Heart Resonance",
            SolfeggioSphereV4::HARFE_639 => "Aether Harp",
            SolfeggioSphereV4::AZUR_741 => "Azure Clarity",
            SolfeggioSphereV4::DIAMANT_741 => "Diamond Focus",
            SolfeggioSphereV4::STERNENTOR_852 => "Stargate Ether",
            SolfeggioSphereV4::TEMPEL_852 => "Golden Singing Bowls",
            SolfeggioSphereV4::KRONENLICHT_963 => "Crown Light",
            SolfeggioSphereV4::NIRVANA_963 => "Platinum Silence",
            SolfeggioSphereV4::OM_KOSMOS_136 => "Om Primordial",
            SolfeggioSphereV4::GAIA_125 => "Schumann Sphere",
            SolfeggioSphereV4::PHI_GOLD_414 => "Golden Ratio",
        }
    }

    pub fn label(self, english: bool) -> &'static str {
        if english { self.name_en() } else { self.name() }
    }
}
