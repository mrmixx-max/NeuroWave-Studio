#!/usr/bin/env python3
"""Erzeugt die eingebauten Presets „Hermetische Sechs“ für Android und Windows aus einer Quelle.

Quelle: app/src/test/resources/hermetic_presets_v1.json (Import-Bundle, Format neurowave_presets v1).
Ziele:  app/src/main/java/com/example/model/HermeticPresetsV1.kt
        windows/NeuroWave/app/src/presets_hermetic_v1.rs

Aufruf (Repo-Wurzel):  python tools/gen_hermetic_v1.py
Nach dem Lauf ist `git status` nur dann geändert, wenn sich die Quelle geändert hat.
"""
import json
import pathlib

# Repo-Wurzel = zwei Ebenen über tools/ (funktioniert auf jedem Klon).
ROOT = pathlib.Path(__file__).resolve().parents[1]
SRC = ROOT / "app" / "src" / "test" / "resources" / "hermetic_presets_v1.json"
KT_OUT = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "model" / "HermeticPresetsV1.kt"
RS_OUT = ROOT / "windows" / "NeuroWave" / "app" / "src" / "presets_hermetic_v1.rs"

# Englische Phasen-Labels (Windows speichert sie; Android-Modell kennt nur das deutsche Label).
# Reihenfolge: Preset 1..6, Phase 1..n, wie im Bundle.
EN_LABELS = [
    "Stimulus reduction & bridge into the subconscious",
    "Decoupling from everyday awareness",
    "Deep Akasha stillness without falling asleep",
    "Gentle Schumann grounding & return",
    "Hemisphere synchronisation & entry into meditation",
    "Inner guidance, intuition & Qabbalistic sound imagery",
    "Neural coherence between cortex and thalamus to seal the creative intention",
    "Centring, mental stability & structure (earth)",
    "Deep grounding & balancing polar tensions (water/fire)",
    "Heart coherence, relaxation & integration of body and mind (air)",
    "Gently letting go of the physical body sense & entry into the projection threshold",
    "Centre for mental and astral projection and vivid inner imagery",
    "Deep decoupling (enkephalin range) with a clear mind",
    "Gentle return & re-integration of the matrices",
    "Slow descent from focused low beta into the deep theta state",
    "Symbolic focus & inner charging",
    "Peak of synchronisation (coherence lock / gnosis)",
    "Grounding & integration of the experience",
    "Stabilisation in the here and now",
    "Maximum suggestibility for visualising the desired state",
    "Relaxed optimism & anchoring",
]

CAT_RS = {"DEPTH": "Depth", "MEDITATION": "Meditation", "EQUILIBRIUM": "Equilibrium", "MOOD": "Mood"}
MODE_RS = {"BINAURAL": "Binaural", "HYBRID": "Hybrid", "BILATERAL": "Bilateral", "MONAURAL": "Monaural"}
AMB_RS = {
    "MONOCHORD": "Monochord",
    "CRYSTAL": "Crystal",
    "HARMONIC_DRONE": "HarmonicDrone",
    "SPACE_DRONE": "SpaceDrone",
    "CATHEDRAL_ORGAN": "CathedralOrgan",
    "CELESTIAL_PAD": "CelestialPad",
}


def kt_str(s):
    return '"' + s.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$") + '"'


def rs_str(s):
    return '"' + s.replace("\\", "\\\\").replace('"', '\\"') + '"'


def fl(x):
    return repr(float(x))


bundle = json.loads(SRC.read_text(encoding="utf-8"))
programs = bundle["programs"]
assert len(programs) == 6, len(programs)
assert sum(len(p["stages"]) for p in programs) == len(EN_LABELS), "EN-Label-Anzahl passt nicht"
for p in programs:
    assert p["category"] in CAT_RS, p["category"]
    assert p["mode"] in MODE_RS, p["mode"]
    assert p["defaultAmbientSound"] in AMB_RS, p["defaultAmbientSound"]

# ---------------- Kotlin ----------------
kt = [
    "package com.example.model",
    "",
    "/**",
    " * Sechs hermetische Presets als eingebaute Bibliotheksprogramme (Spezifikation „Hermetische Sechs“).",
    " * Generiert aus NeuroWave-Hermetische-Presets-v1.json. Die Rust-Fassung presets_hermetic_v1.rs",
    " * wird aus derselben Quelle erzeugt und ist wertgleich.",
    " */",
    "object HermeticPresetsV1 {",
    "    val all: List<BrainwavePreset> = listOf(",
]
for idx, p in enumerate(programs):
    key = p["id"].removeprefix("hermetic_v1_")
    kt.append("        BrainwavePreset(")
    kt.append(f"            id = {kt_str('hermetic_' + key)},")
    kt.append(f"            name = {kt_str(p['name'])},")
    kt.append(f"            category = ProgramCategory.{p['category']},")
    kt.append(f"            description = {kt_str(p['description'])},")
    kt.append(f"            nameEn = {kt_str(p['nameEn'])},")
    kt.append(f"            descriptionEn = {kt_str(p['descriptionEn'])},")
    kt.append(f"            mode = EntrainmentMode.{p['mode']},")
    kt.append("            stages = listOf(")
    for i, st in enumerate(p["stages"], start=1):
        sep = "," if i < len(p["stages"]) else ""
        kt.append(
            f"                FrequencyStage({kt_str(key + '_' + str(i))}, {kt_str(st['label'])}, "
            f"{st['durationMinutes']}, {fl(st['startBeatHz'])}f, {fl(st['endBeatHz'])}f, "
            f"{fl(st['carrierHz'])}f, {fl(st['isochronicDutyCycle'])}f){sep}"
        )
    kt.append("            ),")
    kt.append(f"            defaultAmbientSound = DefaultAmbientSound.{p['defaultAmbientSound']},")
    kt.append("            defaultCrossfade = 0.0f,")
    kt.append(f"            divineSphereIndex = {p['divineSphereIndex']}")
    kt.append("        )" + ("," if idx < len(programs) - 1 else ""))
kt += ["    )", "}", ""]

# ---------------- Rust ----------------
rs = [
    "//! Sechs hermetische Presets als eingebaute Bibliotheksprogramme (Spezifikation „Hermetische Sechs“).",
    "//! Generiert aus NeuroWave-Hermetische-Presets-v1.json; wertgleich zur Android-Fassung",
    "//! (HermeticPresetsV1.kt). Nicht von Hand ändern, sondern aus der Quelle neu erzeugen.",
    "",
    "use crate::model::{",
    "    AmbientScene as A, BrainwavePreset, EntrainmentMode as M, FrequencyStage, ProgramCategory as C,",
    "};",
    "",
    "/// Die sechs hermetischen Presets in der Reihenfolge der Spezifikation.",
    "pub fn hermetic_presets_v1() -> Vec<BrainwavePreset> {",
    "    vec![",
]
label_index = 0
for p in programs:
    key = p["id"].removeprefix("hermetic_v1_")
    rs.append("        BrainwavePreset {")
    rs.append(f"            id: {rs_str('hermetic_' + key)}.to_string(),")
    rs.append(f"            name: {rs_str(p['name'])}.to_string(),")
    rs.append(f"            name_en: {rs_str(p['nameEn'])}.to_string(),")
    rs.append(f"            category: C::{CAT_RS[p['category']]},")
    rs.append(f"            description: {rs_str(p['description'])}.to_string(),")
    rs.append(f"            description_en: {rs_str(p['descriptionEn'])}.to_string(),")
    rs.append(f"            mode: M::{MODE_RS[p['mode']]},")
    rs.append("            stages: vec![")
    for st in p["stages"]:
        rs.append(
            f"                FrequencyStage::new({rs_str(st['label'])}, {st['durationMinutes']}, "
            f"{fl(st['startBeatHz'])}, {fl(st['endBeatHz'])}, {fl(st['carrierHz'])}, "
            f"{fl(st['isochronicDutyCycle'])}).en({rs_str(EN_LABELS[label_index])}),"
        )
        label_index += 1
    rs.append("            ],")
    rs.append(f"            ambient: A::{AMB_RS[p['defaultAmbientSound']]},")
    rs.append("            sphere_v5: 0,")
    rs.append(f"            sphere_v6: {p['divineSphereIndex']},")
    rs.append("        },")
rs += ["    ]", "}", ""]

KT_OUT.write_bytes("\n".join(kt).encode("utf-8"))
RS_OUT.write_bytes("\n".join(rs).encode("utf-8"))
print("Kotlin:", KT_OUT, len(kt), "Zeilen")
print("Rust:  ", RS_OUT, len(rs), "Zeilen")
print("Phasen-Labels verwendet:", label_index, "von", len(EN_LABELS))
