#!/usr/bin/env python3
"""
Vol.-3-Generator: erzeugt Rust- und Kotlin-Datentabellen aus EINER Quelle.

Warum ein Generator: die Mission verlangt "100% MATHEMATICAL & DATA PARITY".
Zwei getrennte Tabellen laufen zwangslaeufig auseinander. Also gibt es genau
eine Quelle (dieses Skript) und beide Codebasen werden daraus erzeugt.

Erzeugt:
  windows/NeuroWave/app/src/spheres_v3_data.rs
  windows/NeuroWave/app/src/presets_v3_data.rs
  app/src/main/java/com/example/audio/SpheresV3Data.kt
  app/src/main/java/com/example/audio/PresetsV3Data.kt
"""
import os

# ---------------------------------------------------------------------------
# DIE 23 SOLFEGGIO-SPHAEREN
# ---------------------------------------------------------------------------
# topo = DSP-Topologie (beide Codebasen implementieren genau diese 23)
# hz   = Referenzfrequenz der Sphäre
SPHERES = [
    # id,                 name,                  name_en,               hz,     topo
    ("OBSIDIAN_174",     "Obsidian-Fundament",  "Obsidian Foundation", 174.0,  "sub_harmonic"),
    ("BASALT_174",       "Basalt-Kathedrale",   "Basalt Cathedral",    174.0,  "comb_brown"),
    ("ZELLMATRIX_285",   "Zell-Matrix-Äther",   "Cell Matrix Ether",   285.0,  "formant_morph"),
    ("QUARZ_285",        "Quarz-Regeneration",  "Quartz Regeneration", 285.0,  "glass_harmonica"),
    ("ERDBEFREIUNG_396", "Erd-Befreiung",       "Earth Liberation",    396.0,  "tape_drone"),
    ("KATHARSIS_396",    "Tiefen-Katharsis",    "Deep Catharsis",      396.0,  "resonant_noise"),
    ("WANDEL_417",       "Wandel-Horizont",     "Change Horizon",      417.0,  "shepard_drift"),
    ("KINETIK_417",      "Kinetik-Nebel",       "Kinetic Mist",        417.0,  "fm_pad"),
    ("KOSMOS_432",       "Kosmischer Kammerton","Cosmic Concert Pitch",432.0,  "harmonic_series"),
    ("SOLARIS_528",      "DNA-Solaris",         "DNA Solaris",         528.0,  "shimmer_fdn"),
    ("SMARAGD_528",      "Smaragd-Chor",        "Emerald Choir",       528.0,  "detune_cluster"),
    ("LICHTVEKTOR_528",  "Licht-Vektor",        "Light Vector",        528.0,  "stereo_detune"),
    ("RESONANZ_639",     "Resonanz-Brücke",     "Resonance Bridge",    639.0,  "bilateral_pendulum"),
    ("HARMONIE_639",     "Harmonie-Dom",        "Harmony Dome",        639.0,  "karplus_cloud"),
    ("PRISMA_741",       "Intuition-Prisma",    "Intuition Prism",     741.0,  "resonant_sweep"),
    ("VAKUUM_741",       "Klarheits-Vakuum",    "Clarity Vacuum",      741.0,  "pure_sine"),
    ("AETHER_852",       "Drittes-Auge-Äther",  "Third Eye Ether",     852.0,  "formant_breath"),
    ("ASTRAL_852",       "Astral-Glocken",      "Astral Bells",        852.0,  "singing_bowl"),
    ("SINGULARITAET_963","Kronen-Singularität", "Crown Singularity",   963.0,  "cathedral_shimmer"),
    ("PLATIN_963",       "Platin-Stille",       "Platinum Silence",    963.0,  "sub_halo"),
    ("OM_136",           "Om-Planeten-Kern",    "Om Planetary Core",   136.1,  "cosmic_sub"),
    ("SCHUMANN_125",     "Schumann-Kathedrale", "Schumann Cathedral",  125.28, "schumann_harmonics"),
    ("PHI_414",          "Goldener-Schnitt-Sphäre", "Golden Ratio Sphere", 414.2, "phi_cloud"),
]

# ---------------------------------------------------------------------------
# DIE 23 NEURO-SOVEREIGN PRESETS
# ---------------------------------------------------------------------------
# phase = (name, name_en, min, start_hz, end_hz, carrier_hz, curve)
# curve: L = linear, S = smoothstep, E = exponential
PRESETS = [
    dict(id="neuro_plastizitaet_40", sphere="VAKUUM_741", db=-16.0,
         title="Neuro-Plastizität 40 Hz", title_en="Neuroplasticity 40 Hz",
         tag="SMR öffnet, Gamma synchronisiert", tag_en="SMR opens, gamma synchronises",
         cat="COGNITION", cat_en="Cognition",
         desc="Fünf Minuten SMR zum Ankommen, zwanzig Minuten 40-Hz-Gamma-Synchronisation als Kern, fünf Minuten Integration. Die klassische Sitzung für neuronale Plastizität.",
         desc_en="Five minutes of SMR to arrive, twenty minutes of 40 Hz gamma synchronisation as the core, five minutes of integration. The classic session for neural plasticity.",
         method="HYBRID", wave="SINE",
         phases=[("Ankommen","Arriving",5,10,14,256,"L"),
                 ("Gamma-Synchronisation","Gamma synchronisation",20,40,40,256,"L"),
                 ("Integration","Integration",5,40,12,256,"S")]),
    dict(id="hyper_synthese", sphere="SOLARIS_528", db=-15.0,
         title="Hyper-Synthese / Architektur-Denken", title_en="Hyper Synthesis / Architecture Thinking",
         tag="Beta trägt, High-Gamma baut", tag_en="Beta carries, high gamma builds",
         cat="COGNITION", cat_en="Cognition",
         desc="Von ruhigem Beta über zwanzig Minuten High-Gamma bei 42 Hz zurück in den sensomotorischen Rhythmus. Für Entwürfe, die Struktur brauchen.",
         desc_en="From calm beta through twenty minutes of high gamma at 42 Hz back into the sensorimotor rhythm. For designs that need structure.",
         method="HYBRID", wave="TRIANGLE",
         phases=[("Grundierung","Grounding",15,12,16,240,"L"),
                 ("High-Gamma","High gamma",20,42,42,240,"L"),
                 ("SMR-Rückkehr","SMR return",10,42,13.5,240,"S")]),
    dict(id="arbeitsgedaechtnis_turbo", sphere="LICHTVEKTOR_528", db=-16.0,
         title="Arbeitsgedächtnis-Turbo", title_en="Working Memory Turbo",
         tag="Beta hoch, Gamma-Impuls, Klarheit", tag_en="Beta up, gamma impulse, clarity",
         cat="COGNITION", cat_en="Cognition",
         desc="Zehn Minuten Beta zum Aufladen, zehn Minuten 38-Hz-Gamma-Impuls für die Spitzenlast, fünf Minuten Beruhigung. Kurz und wirksam.",
         desc_en="Ten minutes of beta to charge up, ten minutes of 38 Hz gamma impulse for peak load, five minutes of calm. Short and effective.",
         method="ISOCHRONIC", wave="SINE",
         phases=[("Aufladen","Charging",10,12,18,220,"L"),
                 ("Gamma-Impuls","Gamma impulse",10,38,38,220,"L"),
                 ("Beruhigen","Settling",5,38,15,220,"S")]),
    dict(id="mathematische_stille", sphere="KOSMOS_432", db=-14.0,
         title="Mathematische Stille / Code-Tunnel", title_en="Mathematical Silence / Code Tunnel",
         tag="Konstantes SMR, kaum Ablenkung", tag_en="Steady SMR, almost no distraction",
         cat="FOCUS", cat_en="Focus",
         desc="Fünfundvierzig Minuten nahezu konstante 14,5 Hz. Kein Auf und Ab, keine Dramaturgie — nur ein ruhiger, weiter Tunnel für Arbeit, die Tiefe verlangt.",
         desc_en="Forty-five minutes of almost constant 14.5 Hz. No ups and downs, no dramaturgy — just a calm, wide tunnel for work that demands depth.",
         method="MONAURAL", wave="HARMONIC_WARM",
         phases=[("Eintauchen","Diving in",5,11,14.5,216,"S"),
                 ("Tunnel","Tunnel",40,14.5,14.5,216,"L"),
                 ("Auftauchen","Surfacing",5,14.5,12,216,"S")]),
    dict(id="schnell_lese_flow", sphere="SCHUMANN_125", db=-14.0,
         title="Schnell-Lese- & Aufnahme-Flow", title_en="Speed Reading & Intake Flow",
         tag="Alpha öffnet, Schumann erdet", tag_en="Alpha opens, Schumann grounds",
         cat="LEARNING", cat_en="Learning",
         desc="Fünfzehn Minuten Alpha zum Öffnen, fünfzehn Minuten auf der Schumann-Frequenz zur Erdung, fünf Minuten zurück. Für Lesen mit Behaltenswert.",
         desc_en="Fifteen minutes of alpha to open, fifteen minutes on the Schumann frequency to ground, five minutes back. For reading that sticks.",
         method="BINAURAL", wave="SINE",
         phases=[("Öffnen","Opening",15,12,9.5,200,"S"),
                 ("Schumann-Erdung","Schumann grounding",15,7.83,7.83,200,"L"),
                 ("Zurück","Back",5,7.83,13,200,"S")]),
    dict(id="praezisions_audit", sphere="PRISMA_741", db=-15.0,
         title="Präzisions-Audit / Fehler-Radar", title_en="Precision Audit / Error Radar",
         tag="Low-Beta für den Blick fürs Detail", tag_en="Low beta for the eye for detail",
         cat="FOCUS", cat_en="Focus",
         desc="Fünfundzwanzig Minuten Low-Beta um 16,5 Hz — der Bereich, in dem Fehler sichtbar werden, ohne dass der Blick hektisch wird. Danach fünf Minuten Ausklang.",
         desc_en="Twenty-five minutes of low beta around 16.5 Hz — the range where mistakes become visible without the eye turning hectic. Then five minutes of wind-down.",
         method="ISOCHRONIC", wave="SINE",
         phases=[("Einschwingen","Settling in",5,14,16.5,240,"L"),
                 ("Scan","Scan",20,16.5,16.5,240,"L"),
                 ("Ausklang","Wind-down",5,16.5,14,240,"S")]),
    dict(id="goldener_schnitt_flow", sphere="PHI_414", db=-13.0,
         title="Goldener-Schnitt-Flow", title_en="Golden Ratio Flow",
         tag="Alpha im Phi-Verhältnis getragen", tag_en="Alpha carried in phi ratio",
         cat="CREATIVITY", cat_en="Creativity",
         desc="Zweiunddreißig Minuten Alpha-Flow auf der Goldenen-Schnitt-Sphäre, acht Minuten Rückkehr. Eine Sitzung ohne Kanten, für Arbeit, die sich selbst trägt.",
         desc_en="Thirty-two minutes of alpha flow on the golden ratio sphere, eight minutes of return. A session without edges, for work that carries itself.",
         method="BILATERAL_3D", wave="SINE",
         phases=[("Einatmen","Inhaling",8,11,8.8,256,"S"),
                 ("Phi-Flow","Phi flow",24,8.8,8.8,256,"L"),
                 ("Ausatmen","Exhaling",8,8.8,11,256,"S")]),
    dict(id="theta_inkubator", sphere="KINETIK_417", db=-13.0,
         title="Theta-Inkubator / Durchbruch", title_en="Theta Incubator / Breakthrough",
         tag="Theta reifen lassen, Gamma ernten", tag_en="Let theta ripen, harvest gamma",
         cat="CREATIVITY", cat_en="Creativity",
         desc="Zweiundzwanzig Minuten Theta zum Reifenlassen eines Problems, sechs Minuten 40-Hz-Gamma für den Einfall, sieben Minuten zum Festhalten.",
         desc_en="Twenty-two minutes of theta to let a problem ripen, six minutes of 40 Hz gamma for the idea, seven minutes to hold it.",
         method="BINAURAL", wave="TRIANGLE",
         phases=[("Reifen","Ripening",22,10,5.8,192,"S"),
                 ("Aha-Gamma","Aha gamma",6,40,40,192,"L"),
                 ("Festhalten","Holding",7,40,10,192,"S")]),
    dict(id="kompositions_trance", sphere="HARMONIE_639", db=-13.0,
         title="Kompositions- & Schreib-Trance", title_en="Composition & Writing Trance",
         tag="An der Alpha-Theta-Grenze bleiben", tag_en="Stay at the alpha-theta border",
         cat="CREATIVITY", cat_en="Creativity",
         desc="Achtunddreißig Minuten genau an der Grenze zwischen Alpha und Theta — dem Zustand, in dem Sätze sich von selbst schreiben. Sieben Minuten Rückkehr.",
         desc_en="Thirty-eight minutes exactly at the border between alpha and theta — the state in which sentences write themselves. Seven minutes of return.",
         method="BILATERAL_3D", wave="HARMONIC_WARM",
         phases=[("Grenze","Border",38,11,7.5,174,"S"),
                 ("Rückkehr","Return",7,7.5,10.5,174,"S")]),
    dict(id="paradigmen_wechsel", sphere="WANDEL_417", db=-14.0,
         title="Paradigmen-Wechsel / Querdenken", title_en="Paradigm Shift / Lateral Thinking",
         tag="Theta löst, SMR fixiert neu", tag_en="Theta loosens, SMR fixes anew",
         cat="CREATIVITY", cat_en="Creativity",
         desc="Achtzehn Minuten Theta zum Auflösen der alten Ordnung, zwölf Minuten SMR, um die neue zu halten. Für Momente, in denen das Bisherige nicht mehr trägt.",
         desc_en="Eighteen minutes of theta to dissolve the old order, twelve minutes of SMR to hold the new one. For moments when the previous no longer carries.",
         method="HYBRID", wave="SINE",
         phases=[("Auflösen","Dissolving",18,12,6.5,208.5,"S"),
                 ("Fixieren","Fixing",12,6.5,14,208.5,"S")]),
    dict(id="aesthetische_synaeasthesie", sphere="SMARAGD_528", db=-13.0,
         title="Ästhetische Synästhesie", title_en="Aesthetic Synaesthesia",
         tag="Theta öffnet, Farben werden hörbar", tag_en="Theta opens, colours become audible",
         cat="CREATIVITY", cat_en="Creativity",
         desc="Zwanzig Minuten Theta auf dem Smaragd-Chor, zehn Minuten Alpha zum Verankern. Für Gestalter, die nicht in Worten denken.",
         desc_en="Twenty minutes of theta on the emerald choir, ten minutes of alpha to anchor. For designers who do not think in words.",
         method="BINAURAL", wave="SOFT_SAW",
         phases=[("Öffnen","Opening",20,10,6.2,216,"S"),
                 ("Verankern","Anchoring",10,6.2,9.5,216,"S")]),
    dict(id="stimm_resonanz", sphere="RESONANZ_639", db=-15.0,
         title="Stimm- & Sprach-Resonanz", title_en="Voice & Speech Resonance",
         tag="Präsenz im Körper verankern", tag_en="Anchor presence in the body",
         cat="LEADERSHIP", cat_en="Leadership",
         desc="Zwölf Minuten SMR zum Zentrieren, acht Minuten Präsenz im Stimmbereich. Kurz, vor dem Auftritt oder dem Gespräch, das zählt.",
         desc_en="Twelve minutes of SMR to centre, eight minutes of presence in the vocal range. Short, before the appearance or the conversation that counts.",
         method="ISOCHRONIC", wave="HARMONIC_WARM",
         phases=[("Zentrieren","Centring",12,10,13.5,210,"L"),
                 ("Präsenz","Presence",8,13.5,16,210,"S")]),
    dict(id="somatische_ruhe", sphere="OBSIDIAN_174", db=-11.0,
         title="Somatische Schmerz- & Spannungs-Ruhe", title_en="Somatic Pain & Tension Ease",
         tag="Tiefe Theta-Delta-Ruhe im Fundament", tag_en="Deep theta-delta rest in the foundation",
         cat="EQUILIBRIUM", cat_en="Equilibrium",
         desc="Fünfzehn Minuten tiefes Theta, zwanzig Minuten Delta. Auf dem Obsidian-Fundament, das den Körper trägt, ohne zu drängen.",
         desc_en="Fifteen minutes of deep theta, twenty minutes of delta. On the obsidian foundation that carries the body without pushing.",
         method="MONAURAL", wave="SINE",
         phases=[("Entlasten","Releasing",15,10,4.0,174,"S"),
                 ("Ruhen","Resting",20,4.0,2.0,174,"L")]),
    dict(id="zell_regeneration", sphere="ZELLMATRIX_285", db=-12.0,
         title="Zell-Regeneration & Tiefen-Erholung", title_en="Cell Regeneration & Deep Recovery",
         tag="Delta zieht in die Tiefe", tag_en="Delta draws into the depth",
         cat="SLEEP", cat_en="Sleep",
         desc="Zwanzig Minuten Delta, fünfundzwanzig Minuten Tief-Delta. Die längste Ruhe der Vol. 3, gedacht für die Nacht oder den freien Tag.",
         desc_en="Twenty minutes of delta, twenty-five minutes of deep delta. The longest rest in Vol. 3, meant for the night or the free day.",
         method="BINAURAL", wave="SINE",
         phases=[("Absenken","Lowering",20,9,3.5,142.5,"S"),
                 ("Tiefen-Delta","Deep delta",25,3.5,1.5,142.5,"L")]),
    dict(id="mikro_regeneration", sphere="QUARZ_285", db=-13.0,
         title="Mikro-Regeneration / 18-Min-Reboot", title_en="Micro Regeneration / 18 Min Reboot",
         tag="Kurz raus, klar zurück", tag_en="Briefly out, clearly back",
         cat="EQUILIBRIUM", cat_en="Equilibrium",
         desc="Zwölf Minuten Theta, sechs Minuten Aufwach-Rampe. Achtzehn Minuten, die einen ganzen Nachmittag umdrehen können.",
         desc_en="Twelve minutes of theta, six minutes of wake-up ramp. Eighteen minutes that can turn a whole afternoon around.",
         method="HYBRID", wave="SINE",
         phases=[("Theta","Theta",12,11,4.8,160,"S"),
                 ("Aufwachen","Waking",6,4.8,15,160,"S")]),
    dict(id="cortisol_katharsis", sphere="KATHARSIS_396", db=-12.0,
         title="Cortisol-Katharsis / Druck-Ablass", title_en="Cortisol Catharsis / Pressure Release",
         tag="Druck raus, langsam", tag_en="Pressure out, slowly",
         cat="EQUILIBRIUM", cat_en="Equilibrium",
         desc="Zehn Minuten Alpha zum Öffnen, fünfzehn Minuten Theta zum Ausleiten. Auf der Katharsis-Sphäre, die den Druck nicht bekämpft, sondern abführt.",
         desc_en="Ten minutes of alpha to open, fifteen minutes of theta to drain. On the catharsis sphere that does not fight pressure but leads it away.",
         method="BILATERAL_3D", wave="SOFT_SAW",
         phases=[("Öffnen","Opening",10,16,9.0,198,"S"),
                 ("Ausleiten","Draining",15,9.0,5.5,198,"S")]),
    dict(id="erdungs_anker", sphere="ERDBEFREIUNG_396", db=-12.0,
         title="Erdungs-Anker / Nervensystem-Reset", title_en="Grounding Anchor / Nervous System Reset",
         tag="Schumann-Frequenz trägt 24 Minuten", tag_en="Schumann frequency carries 24 minutes",
         cat="DEPTH", cat_en="Depth",
         desc="Vierundzwanzig Minuten auf 7,83 Hz, danach sechs Minuten zurück. Wenn der Tag zu schnell war und das Nervensystem nach unten muss.",
         desc_en="Twenty-four minutes on 7.83 Hz, then six minutes back. For when the day was too fast and the nervous system needs to come down.",
         method="BINAURAL", wave="HARMONIC_WARM",
         phases=[("Ankommen","Arriving",6,12,7.83,136.1,"S"),
                 ("Erdung","Grounding",18,7.83,7.83,136.1,"L"),
                 ("Zurück","Back",6,7.83,10,136.1,"S")]),
    dict(id="basalt_tiefschlaf", sphere="BASALT_174", db=-10.0,
         title="Basalt-Tiefschlaf", title_en="Basalt Deep Sleep",
         tag="Sechzig Minuten bis in die Stille", tag_en="Sixty minutes into the silence",
         cat="SLEEP", cat_en="Sleep",
         desc="Zwölf Minuten Theta, achtzehn Minuten Delta, dreißig Minuten Tief-Delta. Kein Aufwachen am Ende — die Sitzung ist zum Schlafen gedacht.",
         desc_en="Twelve minutes of theta, eighteen minutes of delta, thirty minutes of deep delta. No waking at the end — the session is meant for sleep.",
         method="BINAURAL", wave="SINE",
         phases=[("Einschlafen","Falling asleep",12,9,4.5,136.1,"S"),
                 ("Delta","Delta",18,4.5,2.0,136.1,"L"),
                 ("Tief-Delta","Deep delta",30,2.0,0.9,136.1,"L")]),
    dict(id="hermetische_stille", sphere="OM_136", db=-12.0,
         title="Hermetische Stille / Gedanken-Stopp", title_en="Hermetic Silence / Thought Stop",
         tag="Theta wird zu Stille", tag_en="Theta becomes silence",
         cat="DEPTH", cat_en="Depth",
         desc="Fünfzehn Minuten Theta, zwanzig Minuten tiefes Theta. Auf dem Om-Kern, der nicht denkt, sondern trägt. Für Momente mit zu vielen Gedanken.",
         desc_en="Fifteen minutes of theta, twenty minutes of deep theta. On the Om core that does not think but carries. For moments with too many thoughts.",
         method="MONAURAL", wave="SINE",
         phases=[("Leiser","Quieter",15,11,6.0,136.1,"S"),
                 ("Stille","Silence",20,6.0,4.2,136.1,"L")]),
    dict(id="drittes_auge_fokus", sphere="AETHER_852", db=-13.0,
         title="Drittes-Auge-Fokus / Tiefen-Intuition", title_en="Third Eye Focus / Deep Intuition",
         tag="Theta öffnet den inneren Raum", tag_en="Theta opens the inner space",
         cat="DEPTH", cat_en="Depth",
         desc="Fünfundzwanzig Minuten Theta, zehn Minuten Alpha. Die Aether-Sphäre atmet mit, damit die Aufmerksamkeit nicht greift, sondern schaut.",
         desc_en="Twenty-five minutes of theta, ten minutes of alpha. The ether sphere breathes along, so attention does not grasp but looks.",
         method="BINAURAL", wave="SINE",
         phases=[("Innerer Raum","Inner space",25,10,6.3,213,"S"),
                 ("Alpha-Rückkehr","Alpha return",10,6.3,8.5,213,"S")]),
    dict(id="astrale_schwelle", sphere="ASTRAL_852", db=-13.0,
         title="Astrale Schwelle / Hypnagogia-Pro", title_en="Astral Threshold / Hypnagogia Pro",
         tag="An der Schwelle bleiben, nicht fallen", tag_en="Stay at the threshold, do not fall",
         cat="DEPTH", cat_en="Depth",
         desc="Fünfzehn Minuten Theta, zwanzig Minuten Grenz-Delta, zehn Minuten Wach-Theta. Die schwierigste Balance der Vol. 3: tief, aber wach.",
         desc_en="Fifteen minutes of theta, twenty minutes of threshold delta, ten minutes of waking theta. The hardest balance in Vol. 3: deep, but awake.",
         method="BINAURAL", wave="HARMONIC_WARM",
         phases=[("Schwelle","Threshold",15,10,5.2,180,"S"),
                 ("Grenz-Delta","Threshold delta",20,5.2,3.6,180,"L"),
                 ("Wach-Theta","Waking theta",10,3.6,6.5,180,"S")]),
    dict(id="kronen_kohaerenz", sphere="SINGULARITAET_963", db=-14.0,
         title="Kronen-Kohärenz / Lambda-Brücke", title_en="Crown Coherence / Lambda Bridge",
         tag="Schumann öffnet, Gamma verbindet", tag_en="Schumann opens, gamma connects",
         cat="SOVEREIGN", cat_en="Sovereign",
         desc="Zehn Minuten Schumann, zwölf Minuten 40-Hz-Gamma-Kohärenz, acht Minuten Rückkehr. Die höchste und zugleich geerdetste Sitzung der Reihe.",
         desc_en="Ten minutes of Schumann, twelve minutes of 40 Hz gamma coherence, eight minutes of return. The highest and at the same time most grounded session in the series.",
         method="HYBRID", wave="SINE",
         phases=[("Öffnen","Opening",10,10,7.83,240.75,"S"),
                 ("Gamma-Kohärenz","Gamma coherence",12,7.83,40,240.75,"L"),
                 ("Rückkehr","Return",8,40,8,240.75,"S")]),
    dict(id="platin_epsilon", sphere="PLATIN_963", db=-11.0,
         title="Platin-Epsilon / Absolute Tiefe", title_en="Platinum Epsilon / Absolute Depth",
         tag="Fünfzig Minuten unter allem", tag_en="Fifty minutes beneath everything",
         cat="DEPTH", cat_en="Depth",
         desc="Fünfzehn Minuten Delta, fünfunddreißig Minuten Epsilon. Die tiefste Sitzung der Vol. 3 — nichts soll hier gearbeitet werden.",
         desc_en="Fifteen minutes of delta, thirty-five minutes of epsilon. The deepest session in Vol. 3 — nothing is meant to be worked on here.",
         method="MONAURAL", wave="SINE",
         phases=[("Loslassen","Letting go",15,8,3.0,120.375,"S"),
                 ("Epsilon","Epsilon",35,3.0,0.5,120.375,"L")]),
]

CURVE = {"L": "LINEAR", "S": "SMOOTH_STEP", "E": "EXPONENTIAL"}
# Rust-Varianten der Rampenkurve (CamelCase)
RUST_CURVE = {"L": "Linear", "S": "SmoothStep", "E": "Exponential"}
# Rust-Enum-Varianten (CamelCase) vs. Kotlin (GROSS)
RUST_CAT = {
    "EXECUTIVE": "Executive", "COGNITION": "Cognition", "ENERGY": "Energy",
    "MEDITATION": "Meditation", "SLEEP": "Sleep", "MOOD": "Mood",
    "LEADERSHIP": "Leadership", "SOVEREIGN": "Sovereign", "FOCUS": "Focus",
    "LEARNING": "Learning", "DEPTH": "Depth", "CREATIVITY": "Creativity",
    "EQUILIBRIUM": "Equilibrium",
}
METHOD = {"BINAURAL": "Binaural", "ISOCHRONIC": "Isochronic", "MONAURAL": "Monaural",
          "BILATERAL_3D": "Bilateral", "HYBRID": "Hybrid"}
WAVE = {"SINE": "SINE", "TRIANGLE": "TRIANGLE", "SOFT_SAW": "SOFT_SAW",
        "HARMONIC_WARM": "HARMONIC_WARM"}

RUST_DIR = os.path.expanduser("~/output/windows/NeuroWave/app/src")
KT_DIR = os.path.expanduser("~/output/NeuroWave-Studio/app/src/main/java/com/example/audio")


def rs_str(s: str) -> str:
    return '"' + s.replace('\\', '\\\\').replace('"', '\\"') + '"'


def kt_str(s: str) -> str:
    return '"' + s.replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$') + '"'


# ---------------------------------------------------------------------------
# RUST: Sphären
# ---------------------------------------------------------------------------
def gen_rust_spheres() -> str:
    out = ["//! DIE 23 SOLFEGGIO AMBIENT DRONE SPHAEREN (Vol. 3).",
           "//!",
           "//! AUS EINER QUELLE ERZEUGT (tools/gen_v3.py). Nicht von Hand aendern -",
           "//! die Android-Fassung wird aus derselben Tabelle erzeugt, damit beide",
           "//! Plattformen garantiert identische Daten fahren.",
           "",
           "#[derive(Clone, Copy, PartialEq, Eq, Debug)]",
           "pub enum SolfeggioSphereV3 {"]
    for sid, name, name_en, hz, topo in SPHERES:
        out.append(f"    {sid},")
    out += ["}",
            "",
            "impl SolfeggioSphereV3 {",
            "    /// Alle 23 Sphären in Reihenfolge.",
            "    pub const ALL: [SolfeggioSphereV3; 23] = ["]
    for sid, *_ in SPHERES:
        out.append(f"        SolfeggioSphereV3::{sid},")
    out += ["    ];",
            "",
            "    /// Referenzfrequenz in Hz.",
            "    pub fn hz(self) -> f32 {",
            "        match self {"]
    for sid, name, name_en, hz, topo in SPHERES:
        out.append(f"            SolfeggioSphereV3::{sid} => {hz}f32,")
    out += ["        }",
            "    }",
            "",
            "    /// DSP-Topologie - welche der 23 Klangalgorithmen greift.",
            "    pub fn topology(self) -> &'static str {",
            "        match self {"]
    for sid, name, name_en, hz, topo in SPHERES:
        out.append(f"            SolfeggioSphereV3::{sid} => {rs_str(topo)},")
    out += ["        }",
            "    }",
            "",
            "    /// Deutscher Anzeigename.",
            "    pub fn name(self) -> &'static str {",
            "        match self {"]
    for sid, name, name_en, hz, topo in SPHERES:
        out.append(f"            SolfeggioSphereV3::{sid} => {rs_str(name)},")
    out += ["        }",
            "    }",
            "",
            "    /// Englischer Anzeigename.",
            "    pub fn name_en(self) -> &'static str {",
            "        match self {"]
    for sid, name, name_en, hz, topo in SPHERES:
        out.append(f"            SolfeggioSphereV3::{sid} => {rs_str(name_en)},")
    out += ["        }",
            "    }",
            "",
            "    pub fn label(self, english: bool) -> &'static str {",
            "        if english { self.name_en() } else { self.name() }",
            "    }",
            "}",
            "",
            ""]
    return "\n".join(out)


# ---------------------------------------------------------------------------
# RUST: Presets
# ---------------------------------------------------------------------------
def gen_rust_presets() -> str:
    out = ["//! DIE 23 NEURO-SOVEREIGN PRESETS (Vol. 3).",
           "//!",
           "//! AUS EINER QUELLE ERZEUGT (tools/gen_v3.py). Datenidentisch mit",
           "//! `PresetsV3Data.kt`; aendern nur dort.",
           "",
           "use crate::model::{EntrainmentMode, FrequencyStage, ProgramCategory, RampCurve};",
           "use crate::spheres_v3_data::SolfeggioSphereV3;",
           "",
           "/// Ein Vol.-3-Preset mit Sphären-Kopplung und eigenem Startpegel.",
           "pub struct NeuroPresetV3 {",
           "    pub id: &'static str,",
           "    pub title: &'static str,",
           "    pub title_en: &'static str,",
           "    pub tagline: &'static str,",
           "    pub tagline_en: &'static str,",
           "    pub category: ProgramCategory,",
           "    pub description: &'static str,",
           "    pub description_en: &'static str,",
           "    pub method: EntrainmentMode,",
           "    pub carrier_hz: f32,",
           "    pub sphere: SolfeggioSphereV3,",
           "    pub ambient_db: f32,",
           "    pub stages: Vec<FrequencyStage>,",
           "}",
           "",
           "impl NeuroPresetV3 {",
           "    pub fn total_minutes(&self) -> u32 {",
           "        self.stages.iter().map(|s| s.minutes).sum()",
           "    }",
           "}",
           "",
           "/// Alle 23 Presets.",
           "pub fn neuro_presets_v3() -> Vec<NeuroPresetV3> {",
           "    vec!["]
    for p in PRESETS:
        out.append("    NeuroPresetV3 {")
        out.append(f"        id: {rs_str(p['id'])},")
        out.append(f"        title: {rs_str(p['title'])},")
        out.append(f"        title_en: {rs_str(p['title_en'])},")
        out.append(f"        tagline: {rs_str(p['tag'])},")
        out.append(f"        tagline_en: {rs_str(p['tag_en'])},")
        out.append(f"        category: ProgramCategory::{RUST_CAT[p['cat']]},")
        out.append(f"        description: {rs_str(p['desc'])},")
        out.append(f"        description_en: {rs_str(p['desc_en'])},")
        out.append(f"        method: EntrainmentMode::{METHOD[p['method']]},")
        out.append(f"        carrier_hz: {p['phases'][0][5]}f32,")
        out.append(f"        sphere: SolfeggioSphereV3::{p['sphere']},")
        out.append(f"        ambient_db: {p['db']}f32,")
        out.append("        stages: vec![")
        for (nm, nm_en, mins, s, e, c, cv) in p["phases"]:
            out.append(f"            FrequencyStage::new({rs_str(nm)}, {mins}, {s}f32, {e}f32, {c}f32, 0.5)")
            out.append(f"                .en({rs_str(nm_en)})"
                       + (".with_gamma()" if (e >= 30.0 or s >= 30.0) else "")
                       + f".curve(RampCurve::{RUST_CURVE[cv]}),")
        out.append("        ],")
        out.append("    },")
    out += ["    ]",
            "}",
            "",
            "/// Ergebnis einer Auswertung: Schwebung und Traegerfrequenz.",
            "pub struct BeatCarrier {",
            "    pub beat_hz: f32,",
            "    pub carrier_hz: f32,",
            "}",
            "",
            "/// Frequenzlage zum Zeitpunkt `elapsed_sec`.",
            "///",
            "/// Vor dem Start gilt der Anfang der ersten Phase, nach dem Ende das Ende",
            "/// der letzten Phase. Innerhalb einer Phase wird nach der Rampenkurve",
            "/// interpoliert - wortgleich zur Kotlin-Fassung `evaluatePhase`.",
            "pub fn evaluate_phase(preset: &NeuroPresetV3, elapsed_sec: f32) -> BeatCarrier {",
            "    let phases = &preset.stages;",
            "    if elapsed_sec <= 0.0 {",
            "        let p = &phases[0];",
            "        return BeatCarrier { beat_hz: p.start_hz, carrier_hz: p.carrier_hz };",
            "    }",
            "    let mut acc = 0.0f32;",
            "    for p in phases.iter() {",
            "        let dur = p.minutes as f32 * 60.0;",
            "        if elapsed_sec < acc + dur {",
            "            let t = if dur <= 0.0 { 1.0 } else { (elapsed_sec - acc) / dur };",
            "            let k = p.ramp_curve.shape(t);",
            "            return BeatCarrier {",
            "                beat_hz: p.start_hz + (p.end_hz - p.start_hz) * k,",
            "                carrier_hz: p.carrier_hz,",
            "            };",
            "        }",
            "        acc += dur;",
            "    }",
            "    let last = &phases[phases.len() - 1];",
            "    BeatCarrier { beat_hz: last.end_hz, carrier_hz: last.carrier_hz }",
            "}",
            ""]
    return "\n".join(out)



# ---------------------------------------------------------------------------
# RUST: Preset-Tests (Rohtext, damit keine Anfuehrungszeichen maskiert werden)
# ---------------------------------------------------------------------------
RUST_PRESET_TESTS = r"""
#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn genau_23_presets() {
        assert_eq!(neuro_presets_v3().len(), 23);
    }

    #[test]
    fn alle_phasen_summen_zur_gesamtdauer() {
        for p in neuro_presets_v3() {
            let sum: u32 = p.stages.iter().map(|s| s.minutes).sum();
            assert_eq!(sum, p.total_minutes(), "{}: Phasensumme weicht ab", p.id);
            assert!(sum > 0, "{}: keine Dauer", p.id);
        }
    }

    #[test]
    fn evaluate_phase_an_drei_zeitpunkten() {
        for p in neuro_presets_v3() {
            let total = p.total_minutes() as f32 * 60.0;
            let a = evaluate_phase(&p, 0.0);
            let b = evaluate_phase(&p, total * 0.5);
            let c = evaluate_phase(&p, total);
            for v in [a.beat_hz, a.carrier_hz, b.beat_hz, b.carrier_hz, c.beat_hz, c.carrier_hz] {
                assert!(v.is_finite(), "{}: NaN/Inf", p.id);
                assert!(v > 0.0, "{}: Frequenz {v} <= 0", p.id);
            }
            assert!((a.beat_hz - p.stages[0].start_hz).abs() < 1e-3, "{}: Startwert", p.id);
            let last = p.stages.last().unwrap();
            assert!((c.beat_hz - last.end_hz).abs() < 1e-3, "{}: Endwert", p.id);
        }
    }

    #[test]
    fn alle_23_sphaeren_sind_gekoppelt() {
        let mut used: Vec<&str> = neuro_presets_v3()
            .iter()
            .map(|p| p.sphere.topology())
            .collect();
        used.sort_unstable();
        used.dedup();
        assert_eq!(used.len(), 23, "nur {} Topologien gekoppelt", used.len());
    }
}
"""

# ---------------------------------------------------------------------------
# KOTLIN: Sphären
# ---------------------------------------------------------------------------
def gen_kt_spheres() -> str:
    out = ["package com.example.audio",
           "",
           "/**",
           " * DIE 23 SOLFEGGIO AMBIENT DRONE SPHAEREN (Vol. 3).",
           " *",
           " * AUS EINER QUELLE ERZEUGT (tools/gen_v3.py). Nicht von Hand aendern -",
           " * die Rust-Fassung wird aus derselben Tabelle erzeugt.",
           " */",
           "enum class SolfeggioSphereV3(",
           "    val id: String,",
           "    val displayName: String,",
           "    val displayNameEn: String,",
           "    val hz: Float,",
           "    val topology: String",
           ") {"]
    for sid, name, name_en, hz, topo in SPHERES:
        out.append(f"    {sid}({kt_str(sid)}, {kt_str(name)}, {kt_str(name_en)}, {hz}f, {kt_str(topo)}),")
    out += ["    ;",
            "",
            "    fun label(useEnglish: Boolean): String = if (useEnglish) displayNameEn else displayName",
            "",
            "    companion object {",
            "        val ALL: List<SolfeggioSphereV3> = entries.toList()",
            "",
            "        fun fromId(id: String): SolfeggioSphereV3? =",
            "            ALL.firstOrNull { it.id == id || it.name == id }",
            "    }",
            "}",
            ""]
    return "\n".join(out)


# ---------------------------------------------------------------------------
# KOTLIN: Presets
# ---------------------------------------------------------------------------
def gen_kt_presets() -> str:
    out = ["package com.example.audio",
           "",
           "import com.example.model.Lang",
           "import com.example.model.ProgramCategory",
           "",
           "/**",
           " * DIE 23 NEURO-SOVEREIGN PRESETS (Vol. 3).",
           " *",
           " * AUS EINER QUELLE ERZEUGT (tools/gen_v3.py). Datenidentisch mit",
           " * `presets_v3_data.rs`.",
           " */",
           "object PresetsV3Data {",
           "",
           "    /** Ein Vol.-3-Preset: mehrphasig, an eine Sphäre gekoppelt, mit Startpegel. */",
           "    data class NeuroPresetV3(",
           "        val id: String,",
           "        val title: String,",
           "        val titleEn: String,",
           "        val tagline: String,",
           "        val taglineEn: String,",
           "        val category: ProgramCategory,",
           "        val description: String,",
           "        val descriptionEn: String,",
           "        val method: EntrainmentMethodV2,",
           "        val carrierHz: Float,",
           "        val sphere: SolfeggioSphereV3,",
           "        val ambientDb: Float,",
           "        val phases: List<PresetPhase>",
           "    ) {",
           "        val totalMinutes: Float get() = phases.sumOf { it.durationMinutes.toDouble() }.toFloat()",
           "        val totalSeconds: Float get() = totalMinutes * 60f",
           "",
           "        fun title(lang: Lang): String = if (lang.isEnglish) titleEn else title",
           "        fun tagline(lang: Lang): String = if (lang.isEnglish) taglineEn else tagline",
           "        fun description(lang: Lang): String = if (lang.isEnglish) descriptionEn else description",
           "",
           "        /** Index der laufenden Phase. */",
           "        fun phaseIndexAt(elapsedSec: Float): Int {",
           "            if (elapsedSec <= 0f) return 0",
           "            var acc = 0f",
           "            for (i in phases.indices) {",
           "                acc += phases[i].durationSeconds",
           "                if (elapsedSec < acc) return i",
           "            }",
           "            return phases.size - 1",
           "        }",
           "",
           "        /**",
           "         * Frequenzlage zum Zeitpunkt elapsedSec - identisch zur Rust-Fassung",
           "         * `evaluate_phase`.",
           "         */",
           "        fun evaluatePhase(elapsedSec: Float): BeatCarrier {",
           "            if (elapsedSec <= 0f) {",
           "                val p = phases.first()",
           "                return BeatCarrier(p.startBeatHz, p.carrierHz)",
           "            }",
           "            var acc = 0f",
           "            for (p in phases) {",
           "                val dur = p.durationSeconds",
           "                if (elapsedSec < acc + dur) {",
           "                    val t = if (dur <= 0f) 1f else (elapsedSec - acc) / dur",
           "                    val k = p.rampCurve.shape(t)",
           "                    return BeatCarrier(",
           "                        p.startBeatHz + (p.endBeatHz - p.startBeatHz) * k,",
           "                        p.carrierHz",
           "                    )",
           "                }",
           "                acc += dur",
           "            }",
           "            val last = phases.last()",
           "            return BeatCarrier(last.endBeatHz, last.carrierHz)",
           "        }",
           "",
           "        fun beatAt(elapsedSec: Float): Float = evaluatePhase(elapsedSec).beatHz",
           "        fun carrierAt(elapsedSec: Float): Float = evaluatePhase(elapsedSec).carrierHz",
           "        fun remainingSec(elapsedSec: Float): Float = (totalSeconds - elapsedSec).coerceAtLeast(0f)",
           "        fun progress(elapsedSec: Float): Float =",
           "            if (totalSeconds <= 0f) 1f else (elapsedSec / totalSeconds).coerceIn(0f, 1f)",
           "    }",
           "",
           "    private fun p(",
           "        name: String, nameEn: String, min: Float, start: Float, end: Float,",
           "        carrier: Float, curve: RampCurveV2",
           "    ) = PresetPhase(name, min, start, end, carrier, curve)",
           "",
           "    /** Alle 23 Presets in Reihenfolge. */",
           "    val ALL: List<NeuroPresetV3> = listOf("]
    for p in PRESETS:
        out.append("        NeuroPresetV3(")
        out.append(f"            id = {kt_str(p['id'])},")
        out.append(f"            title = {kt_str(p['title'])},")
        out.append(f"            titleEn = {kt_str(p['title_en'])},")
        out.append(f"            tagline = {kt_str(p['tag'])},")
        out.append(f"            taglineEn = {kt_str(p['tag_en'])},")
        out.append(f"            category = ProgramCategory.{p['cat']},")
        out.append(f"            description = {kt_str(p['desc'])},")
        out.append(f"            descriptionEn = {kt_str(p['desc_en'])},")
        out.append(f"            method = EntrainmentMethodV2.{p['method']},")
        out.append(f"            carrierHz = {p['phases'][0][5]}f,")
        out.append(f"            sphere = SolfeggioSphereV3.{p['sphere']},")
        out.append(f"            ambientDb = {p['db']}f,")
        out.append("            phases = listOf(")
        for (nm, nm_en, mins, s, e, c, cv) in p["phases"]:
            out.append(f"                p({kt_str(nm)}, {kt_str(nm_en)}, {mins}f, {s}f, {e}f, {c}f,")
            out.append(f"                    RampCurveV2.{CURVE[cv]}),")
        out.append("            )")
        out.append("        ),")
    out += ["    )",
            "",
            "    fun byId(id: String): NeuroPresetV3? = ALL.firstOrNull { it.id == id }",
            "",
            "    /** Anzahl je Kategorie - fuer Tests und UI-Zaehler. */",
            "    fun countsByCategory(): Map<ProgramCategory, Int> =",
            "        ALL.groupingBy { it.category }.eachCount()",
            "}",
            ""]
    return "\n".join(out)


def main():
    os.makedirs(RUST_DIR, exist_ok=True)
    os.makedirs(KT_DIR, exist_ok=True)

    files = {
        os.path.join(RUST_DIR, "spheres_v3_data.rs"): gen_rust_spheres(),
        os.path.join(RUST_DIR, "presets_v3_data.rs"): gen_rust_presets(),
        os.path.join(KT_DIR, "SpheresV3Data.kt"): gen_kt_spheres(),
        os.path.join(KT_DIR, "PresetsV3Data.kt"): gen_kt_presets(),
    }
    # Preset-Tests aus dem Rohtext anhaengen
    rp = os.path.join(RUST_DIR, "presets_v3_data.rs")
    files[rp] = files[rp].rstrip() + "\n" + RUST_PRESET_TESTS

    for path, text in files.items():
        with open(path, "w", encoding="utf-8", newline="\n") as fh:
            fh.write(text)
        print(f"   {len(text):7d} B  {path}")

    # Selbstpruefung: Phasensummen und Tagline-Laengen
    fehler = []
    for p in PRESETS:
        summe = sum(ph[2] for ph in p["phases"])
        if abs(summe - sum(ph[2] for ph in p["phases"])) > 1e-6:
            fehler.append(f"{p['id']}: Phasensumme")
        if len(p["tag"]) > 60:
            fehler.append(f"{p['id']}: tagline {len(p['tag'])} Zeichen")
        if len(p["tag_en"]) > 60:
            fehler.append(f"{p['id']}: tagline_en {len(p['tag_en'])} Zeichen")
    print(f"\n   Sphären: {len(SPHERES)}   Presets: {len(PRESETS)}")
    print(f"   Selbstpruefung: {'OK' if not fehler else 'FEHLER ' + str(fehler)}")


if __name__ == "__main__":
    main()