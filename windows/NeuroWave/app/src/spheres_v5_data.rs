//! DIE 23 HARMONISCHEN SOLFEGGIO DARK SPACE DRONES (Vol. 5).
//! AUS EINER QUELLE ERZEUGT (tools/gen_v5.py).

#[allow(non_camel_case_types)]
#[derive(Clone, Copy, PartialEq, Eq, Debug)]
pub enum DarkSpaceDroneV5 {
    OBSIDIAN_NEBEL_174,
    EREBUS_SAMT_174,
    QUASAR_285,
    PULSAR_285,
    EVENT_HORIZON_396,
    NACHTNEBEL_396,
    HYPERRAUM_417,
    STERNENSTAUB_417,
    ANDROMEDA_432,
    HELIOS_NACHT_528,
    CHOR_DER_TIEFE_528,
    KOMET_528,
    VENUS_ORBIT_639,
    LYRA_639,
    NEPTUN_741,
    VAKUUM_STILLE_741,
    ORION_852,
    MONOLITH_852,
    SINGULARITAET_963,
    DEEP_VOID_963,
    OM_ABYSS_136,
    GAIA_NACHT_125,
    PHI_KOSMOS_414,
}

#[allow(dead_code)]
impl DarkSpaceDroneV5 {
    pub const ALL: [DarkSpaceDroneV5; 23] = [
        DarkSpaceDroneV5::OBSIDIAN_NEBEL_174,
        DarkSpaceDroneV5::EREBUS_SAMT_174,
        DarkSpaceDroneV5::QUASAR_285,
        DarkSpaceDroneV5::PULSAR_285,
        DarkSpaceDroneV5::EVENT_HORIZON_396,
        DarkSpaceDroneV5::NACHTNEBEL_396,
        DarkSpaceDroneV5::HYPERRAUM_417,
        DarkSpaceDroneV5::STERNENSTAUB_417,
        DarkSpaceDroneV5::ANDROMEDA_432,
        DarkSpaceDroneV5::HELIOS_NACHT_528,
        DarkSpaceDroneV5::CHOR_DER_TIEFE_528,
        DarkSpaceDroneV5::KOMET_528,
        DarkSpaceDroneV5::VENUS_ORBIT_639,
        DarkSpaceDroneV5::LYRA_639,
        DarkSpaceDroneV5::NEPTUN_741,
        DarkSpaceDroneV5::VAKUUM_STILLE_741,
        DarkSpaceDroneV5::ORION_852,
        DarkSpaceDroneV5::MONOLITH_852,
        DarkSpaceDroneV5::SINGULARITAET_963,
        DarkSpaceDroneV5::DEEP_VOID_963,
        DarkSpaceDroneV5::OM_ABYSS_136,
        DarkSpaceDroneV5::GAIA_NACHT_125,
        DarkSpaceDroneV5::PHI_KOSMOS_414,
    ];

    pub fn hz(self) -> f32 {
        match self {
            DarkSpaceDroneV5::OBSIDIAN_NEBEL_174 => 174.0f32,
            DarkSpaceDroneV5::EREBUS_SAMT_174 => 174.0f32,
            DarkSpaceDroneV5::QUASAR_285 => 285.0f32,
            DarkSpaceDroneV5::PULSAR_285 => 285.0f32,
            DarkSpaceDroneV5::EVENT_HORIZON_396 => 396.0f32,
            DarkSpaceDroneV5::NACHTNEBEL_396 => 396.0f32,
            DarkSpaceDroneV5::HYPERRAUM_417 => 417.0f32,
            DarkSpaceDroneV5::STERNENSTAUB_417 => 417.0f32,
            DarkSpaceDroneV5::ANDROMEDA_432 => 432.0f32,
            DarkSpaceDroneV5::HELIOS_NACHT_528 => 528.0f32,
            DarkSpaceDroneV5::CHOR_DER_TIEFE_528 => 528.0f32,
            DarkSpaceDroneV5::KOMET_528 => 528.0f32,
            DarkSpaceDroneV5::VENUS_ORBIT_639 => 639.0f32,
            DarkSpaceDroneV5::LYRA_639 => 639.0f32,
            DarkSpaceDroneV5::NEPTUN_741 => 741.0f32,
            DarkSpaceDroneV5::VAKUUM_STILLE_741 => 741.0f32,
            DarkSpaceDroneV5::ORION_852 => 852.0f32,
            DarkSpaceDroneV5::MONOLITH_852 => 852.0f32,
            DarkSpaceDroneV5::SINGULARITAET_963 => 963.0f32,
            DarkSpaceDroneV5::DEEP_VOID_963 => 963.0f32,
            DarkSpaceDroneV5::OM_ABYSS_136 => 136.1f32,
            DarkSpaceDroneV5::GAIA_NACHT_125 => 125.28f32,
            DarkSpaceDroneV5::PHI_KOSMOS_414 => 414.2f32,
        }
    }

    pub fn topology(self) -> &'static str {
        match self {
            DarkSpaceDroneV5::OBSIDIAN_NEBEL_174 => "gravity_sub",
            DarkSpaceDroneV5::EREBUS_SAMT_174 => "dark_triad",
            DarkSpaceDroneV5::QUASAR_285 => "dark_vowel",
            DarkSpaceDroneV5::PULSAR_285 => "deep_glass",
            DarkSpaceDroneV5::EVENT_HORIZON_396 => "dark_tape",
            DarkSpaceDroneV5::NACHTNEBEL_396 => "dark_add9",
            DarkSpaceDroneV5::HYPERRAUM_417 => "deep_shepard",
            DarkSpaceDroneV5::STERNENSTAUB_417 => "dark_fm",
            DarkSpaceDroneV5::ANDROMEDA_432 => "deep_ladder",
            DarkSpaceDroneV5::HELIOS_NACHT_528 => "dark_shimmer",
            DarkSpaceDroneV5::CHOR_DER_TIEFE_528 => "deep_cluster",
            DarkSpaceDroneV5::KOMET_528 => "deep_drops",
            DarkSpaceDroneV5::VENUS_ORBIT_639 => "deep_sway",
            DarkSpaceDroneV5::LYRA_639 => "deep_pluck",
            DarkSpaceDroneV5::NEPTUN_741 => "cool_breath",
            DarkSpaceDroneV5::VAKUUM_STILLE_741 => "deep_halo",
            DarkSpaceDroneV5::ORION_852 => "deep_veil",
            DarkSpaceDroneV5::MONOLITH_852 => "deep_bells",
            DarkSpaceDroneV5::SINGULARITAET_963 => "deep_crown",
            DarkSpaceDroneV5::DEEP_VOID_963 => "deep_void",
            DarkSpaceDroneV5::OM_ABYSS_136 => "deep_cosmic",
            DarkSpaceDroneV5::GAIA_NACHT_125 => "deep_gaia",
            DarkSpaceDroneV5::PHI_KOSMOS_414 => "deep_phi",
        }
    }

    pub fn name(self) -> &'static str {
        match self {
            DarkSpaceDroneV5::OBSIDIAN_NEBEL_174 => "Obsidian-Nebel",
            DarkSpaceDroneV5::EREBUS_SAMT_174 => "Erebus-Samt",
            DarkSpaceDroneV5::QUASAR_285 => "Quasar-Tiefenlicht",
            DarkSpaceDroneV5::PULSAR_285 => "Pulsar-Wiege",
            DarkSpaceDroneV5::EVENT_HORIZON_396 => "Ereignishorizont",
            DarkSpaceDroneV5::NACHTNEBEL_396 => "Nachtnebel-Add9",
            DarkSpaceDroneV5::HYPERRAUM_417 => "Hyperraum-Drift",
            DarkSpaceDroneV5::STERNENSTAUB_417 => "Sternenstaub-FM",
            DarkSpaceDroneV5::ANDROMEDA_432 => "Andromeda-Kammerton",
            DarkSpaceDroneV5::HELIOS_NACHT_528 => "Dunkle Solaris",
            DarkSpaceDroneV5::CHOR_DER_TIEFE_528 => "Kosmischer Chor",
            DarkSpaceDroneV5::KOMET_528 => "Kometen-Schweif",
            DarkSpaceDroneV5::VENUS_ORBIT_639 => "Venus-Orbit",
            DarkSpaceDroneV5::LYRA_639 => "Dunkle Äther-Harfe",
            DarkSpaceDroneV5::NEPTUN_741 => "Neptun-Klarheit",
            DarkSpaceDroneV5::VAKUUM_STILLE_741 => "Vakuum-Stille",
            DarkSpaceDroneV5::ORION_852 => "Orion-Äther",
            DarkSpaceDroneV5::MONOLITH_852 => "Monolith-Glocken",
            DarkSpaceDroneV5::SINGULARITAET_963 => "Kronen-Singularität",
            DarkSpaceDroneV5::DEEP_VOID_963 => "Samt-Vakuum",
            DarkSpaceDroneV5::OM_ABYSS_136 => "Om-Urklang",
            DarkSpaceDroneV5::GAIA_NACHT_125 => "Schumann-Nacht",
            DarkSpaceDroneV5::PHI_KOSMOS_414 => "Goldener Kosmos",
        }
    }

    pub fn name_en(self) -> &'static str {
        match self {
            DarkSpaceDroneV5::OBSIDIAN_NEBEL_174 => "Obsidian Nebula",
            DarkSpaceDroneV5::EREBUS_SAMT_174 => "Erebus Velvet",
            DarkSpaceDroneV5::QUASAR_285 => "Quasar Deep Light",
            DarkSpaceDroneV5::PULSAR_285 => "Pulsar Cradle",
            DarkSpaceDroneV5::EVENT_HORIZON_396 => "Event Horizon",
            DarkSpaceDroneV5::NACHTNEBEL_396 => "Night Nebula Add9",
            DarkSpaceDroneV5::HYPERRAUM_417 => "Hyperspace Drift",
            DarkSpaceDroneV5::STERNENSTAUB_417 => "Stardust FM",
            DarkSpaceDroneV5::ANDROMEDA_432 => "Andromeda Concert Pitch",
            DarkSpaceDroneV5::HELIOS_NACHT_528 => "Dark Solaris",
            DarkSpaceDroneV5::CHOR_DER_TIEFE_528 => "Cosmic Choir",
            DarkSpaceDroneV5::KOMET_528 => "Comet Tail",
            DarkSpaceDroneV5::VENUS_ORBIT_639 => "Venus Orbit",
            DarkSpaceDroneV5::LYRA_639 => "Dark Aether Harp",
            DarkSpaceDroneV5::NEPTUN_741 => "Neptune Clarity",
            DarkSpaceDroneV5::VAKUUM_STILLE_741 => "Vacuum Silence",
            DarkSpaceDroneV5::ORION_852 => "Orion Ether",
            DarkSpaceDroneV5::MONOLITH_852 => "Monolith Bells",
            DarkSpaceDroneV5::SINGULARITAET_963 => "Crown Singularity",
            DarkSpaceDroneV5::DEEP_VOID_963 => "Velvet Void",
            DarkSpaceDroneV5::OM_ABYSS_136 => "Om Primordial",
            DarkSpaceDroneV5::GAIA_NACHT_125 => "Schumann Night",
            DarkSpaceDroneV5::PHI_KOSMOS_414 => "Golden Cosmos",
        }
    }

    pub fn label(self, english: bool) -> &'static str {
        if english { self.name_en() } else { self.name() }
    }
}
