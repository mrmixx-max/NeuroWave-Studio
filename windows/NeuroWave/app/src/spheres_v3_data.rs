//! DIE 23 SOLFEGGIO AMBIENT DRONE SPHAEREN (Vol. 3).
//!
//! AUS EINER QUELLE ERZEUGT (tools/gen_v3.py). Nicht von Hand aendern -
//! die Android-Fassung wird aus derselben Tabelle erzeugt, damit beide
//! Plattformen garantiert identische Daten fahren.

#[allow(non_camel_case_types)]
#[derive(Clone, Copy, PartialEq, Eq, Debug)]
pub enum SolfeggioSphereV3 {
    OBSIDIAN_174,
    BASALT_174,
    ZELLMATRIX_285,
    QUARZ_285,
    ERDBEFREIUNG_396,
    KATHARSIS_396,
    WANDEL_417,
    KINETIK_417,
    KOSMOS_432,
    SOLARIS_528,
    SMARAGD_528,
    LICHTVEKTOR_528,
    RESONANZ_639,
    HARMONIE_639,
    PRISMA_741,
    VAKUUM_741,
    AETHER_852,
    ASTRAL_852,
    SINGULARITAET_963,
    PLATIN_963,
    OM_136,
    SCHUMANN_125,
    PHI_414,
}

#[allow(dead_code)]
impl SolfeggioSphereV3 {
    /// Alle 23 Sphären in Reihenfolge.
    pub const ALL: [SolfeggioSphereV3; 23] = [
        SolfeggioSphereV3::OBSIDIAN_174,
        SolfeggioSphereV3::BASALT_174,
        SolfeggioSphereV3::ZELLMATRIX_285,
        SolfeggioSphereV3::QUARZ_285,
        SolfeggioSphereV3::ERDBEFREIUNG_396,
        SolfeggioSphereV3::KATHARSIS_396,
        SolfeggioSphereV3::WANDEL_417,
        SolfeggioSphereV3::KINETIK_417,
        SolfeggioSphereV3::KOSMOS_432,
        SolfeggioSphereV3::SOLARIS_528,
        SolfeggioSphereV3::SMARAGD_528,
        SolfeggioSphereV3::LICHTVEKTOR_528,
        SolfeggioSphereV3::RESONANZ_639,
        SolfeggioSphereV3::HARMONIE_639,
        SolfeggioSphereV3::PRISMA_741,
        SolfeggioSphereV3::VAKUUM_741,
        SolfeggioSphereV3::AETHER_852,
        SolfeggioSphereV3::ASTRAL_852,
        SolfeggioSphereV3::SINGULARITAET_963,
        SolfeggioSphereV3::PLATIN_963,
        SolfeggioSphereV3::OM_136,
        SolfeggioSphereV3::SCHUMANN_125,
        SolfeggioSphereV3::PHI_414,
    ];

    /// Referenzfrequenz in Hz.
    pub fn hz(self) -> f32 {
        match self {
            SolfeggioSphereV3::OBSIDIAN_174 => 174.0f32,
            SolfeggioSphereV3::BASALT_174 => 174.0f32,
            SolfeggioSphereV3::ZELLMATRIX_285 => 285.0f32,
            SolfeggioSphereV3::QUARZ_285 => 285.0f32,
            SolfeggioSphereV3::ERDBEFREIUNG_396 => 396.0f32,
            SolfeggioSphereV3::KATHARSIS_396 => 396.0f32,
            SolfeggioSphereV3::WANDEL_417 => 417.0f32,
            SolfeggioSphereV3::KINETIK_417 => 417.0f32,
            SolfeggioSphereV3::KOSMOS_432 => 432.0f32,
            SolfeggioSphereV3::SOLARIS_528 => 528.0f32,
            SolfeggioSphereV3::SMARAGD_528 => 528.0f32,
            SolfeggioSphereV3::LICHTVEKTOR_528 => 528.0f32,
            SolfeggioSphereV3::RESONANZ_639 => 639.0f32,
            SolfeggioSphereV3::HARMONIE_639 => 639.0f32,
            SolfeggioSphereV3::PRISMA_741 => 741.0f32,
            SolfeggioSphereV3::VAKUUM_741 => 741.0f32,
            SolfeggioSphereV3::AETHER_852 => 852.0f32,
            SolfeggioSphereV3::ASTRAL_852 => 852.0f32,
            SolfeggioSphereV3::SINGULARITAET_963 => 963.0f32,
            SolfeggioSphereV3::PLATIN_963 => 963.0f32,
            SolfeggioSphereV3::OM_136 => 136.1f32,
            SolfeggioSphereV3::SCHUMANN_125 => 125.28f32,
            SolfeggioSphereV3::PHI_414 => 414.2f32,
        }
    }

    /// DSP-Topologie - welche der 23 Klangalgorithmen greift.
    pub fn topology(self) -> &'static str {
        match self {
            SolfeggioSphereV3::OBSIDIAN_174 => "sub_harmonic",
            SolfeggioSphereV3::BASALT_174 => "comb_brown",
            SolfeggioSphereV3::ZELLMATRIX_285 => "formant_morph",
            SolfeggioSphereV3::QUARZ_285 => "glass_harmonica",
            SolfeggioSphereV3::ERDBEFREIUNG_396 => "tape_drone",
            SolfeggioSphereV3::KATHARSIS_396 => "resonant_noise",
            SolfeggioSphereV3::WANDEL_417 => "shepard_drift",
            SolfeggioSphereV3::KINETIK_417 => "fm_pad",
            SolfeggioSphereV3::KOSMOS_432 => "harmonic_series",
            SolfeggioSphereV3::SOLARIS_528 => "shimmer_fdn",
            SolfeggioSphereV3::SMARAGD_528 => "detune_cluster",
            SolfeggioSphereV3::LICHTVEKTOR_528 => "stereo_detune",
            SolfeggioSphereV3::RESONANZ_639 => "bilateral_pendulum",
            SolfeggioSphereV3::HARMONIE_639 => "karplus_cloud",
            SolfeggioSphereV3::PRISMA_741 => "resonant_sweep",
            SolfeggioSphereV3::VAKUUM_741 => "pure_sine",
            SolfeggioSphereV3::AETHER_852 => "formant_breath",
            SolfeggioSphereV3::ASTRAL_852 => "singing_bowl",
            SolfeggioSphereV3::SINGULARITAET_963 => "cathedral_shimmer",
            SolfeggioSphereV3::PLATIN_963 => "sub_halo",
            SolfeggioSphereV3::OM_136 => "cosmic_sub",
            SolfeggioSphereV3::SCHUMANN_125 => "schumann_harmonics",
            SolfeggioSphereV3::PHI_414 => "phi_cloud",
        }
    }

    /// Deutscher Anzeigename.
    pub fn name(self) -> &'static str {
        match self {
            SolfeggioSphereV3::OBSIDIAN_174 => "Obsidian-Fundament",
            SolfeggioSphereV3::BASALT_174 => "Basalt-Kathedrale",
            SolfeggioSphereV3::ZELLMATRIX_285 => "Zell-Matrix-Äther",
            SolfeggioSphereV3::QUARZ_285 => "Quarz-Regeneration",
            SolfeggioSphereV3::ERDBEFREIUNG_396 => "Erd-Befreiung",
            SolfeggioSphereV3::KATHARSIS_396 => "Tiefen-Katharsis",
            SolfeggioSphereV3::WANDEL_417 => "Wandel-Horizont",
            SolfeggioSphereV3::KINETIK_417 => "Kinetik-Nebel",
            SolfeggioSphereV3::KOSMOS_432 => "Kosmischer Kammerton",
            SolfeggioSphereV3::SOLARIS_528 => "DNA-Solaris",
            SolfeggioSphereV3::SMARAGD_528 => "Smaragd-Chor",
            SolfeggioSphereV3::LICHTVEKTOR_528 => "Licht-Vektor",
            SolfeggioSphereV3::RESONANZ_639 => "Resonanz-Brücke",
            SolfeggioSphereV3::HARMONIE_639 => "Harmonie-Dom",
            SolfeggioSphereV3::PRISMA_741 => "Intuition-Prisma",
            SolfeggioSphereV3::VAKUUM_741 => "Klarheits-Vakuum",
            SolfeggioSphereV3::AETHER_852 => "Drittes-Auge-Äther",
            SolfeggioSphereV3::ASTRAL_852 => "Astral-Glocken",
            SolfeggioSphereV3::SINGULARITAET_963 => "Kronen-Singularität",
            SolfeggioSphereV3::PLATIN_963 => "Platin-Stille",
            SolfeggioSphereV3::OM_136 => "Om-Planeten-Kern",
            SolfeggioSphereV3::SCHUMANN_125 => "Schumann-Kathedrale",
            SolfeggioSphereV3::PHI_414 => "Goldener-Schnitt-Sphäre",
        }
    }

    /// Englischer Anzeigename.
    pub fn name_en(self) -> &'static str {
        match self {
            SolfeggioSphereV3::OBSIDIAN_174 => "Obsidian Foundation",
            SolfeggioSphereV3::BASALT_174 => "Basalt Cathedral",
            SolfeggioSphereV3::ZELLMATRIX_285 => "Cell Matrix Ether",
            SolfeggioSphereV3::QUARZ_285 => "Quartz Regeneration",
            SolfeggioSphereV3::ERDBEFREIUNG_396 => "Earth Liberation",
            SolfeggioSphereV3::KATHARSIS_396 => "Deep Catharsis",
            SolfeggioSphereV3::WANDEL_417 => "Change Horizon",
            SolfeggioSphereV3::KINETIK_417 => "Kinetic Mist",
            SolfeggioSphereV3::KOSMOS_432 => "Cosmic Concert Pitch",
            SolfeggioSphereV3::SOLARIS_528 => "DNA Solaris",
            SolfeggioSphereV3::SMARAGD_528 => "Emerald Choir",
            SolfeggioSphereV3::LICHTVEKTOR_528 => "Light Vector",
            SolfeggioSphereV3::RESONANZ_639 => "Resonance Bridge",
            SolfeggioSphereV3::HARMONIE_639 => "Harmony Dome",
            SolfeggioSphereV3::PRISMA_741 => "Intuition Prism",
            SolfeggioSphereV3::VAKUUM_741 => "Clarity Vacuum",
            SolfeggioSphereV3::AETHER_852 => "Third Eye Ether",
            SolfeggioSphereV3::ASTRAL_852 => "Astral Bells",
            SolfeggioSphereV3::SINGULARITAET_963 => "Crown Singularity",
            SolfeggioSphereV3::PLATIN_963 => "Platinum Silence",
            SolfeggioSphereV3::OM_136 => "Om Planetary Core",
            SolfeggioSphereV3::SCHUMANN_125 => "Schumann Cathedral",
            SolfeggioSphereV3::PHI_414 => "Golden Ratio Sphere",
        }
    }

    pub fn label(self, english: bool) -> &'static str {
        if english { self.name_en() } else { self.name() }
    }
}

