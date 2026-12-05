#!/usr/bin/env python3
"""
Vol.-4-Generator: erzeugt Rust- und Kotlin-Datentabellen aus EINER Quelle.

Warum ein Generator: die Mission verlangt "100% MATHEMATICAL & DATA PARITY".
Zwei getrennte Tabellen laufen zwangslaeufig auseinander. Also gibt es genau
eine Quelle und beide Codebasen werden daraus erzeugt.

Erzeugt:
  windows/NeuroWave/app/src/spheres_v4_data.rs
  windows/NeuroWave/app/src/presets_v4_data.rs
  app/src/main/java/com/example/audio/SpheresV4Data.kt
  app/src/main/java/com/example/audio/PresetsV4Data.kt

Gegenstueck zu tools/gen_v3.py (Vol. 3).
"""
import os

# ---------------------------------------------------------------------------
# DIE 23 HARMONISCHEN SOLFEGGIO-SPHAEREN
# ---------------------------------------------------------------------------
# topo = DSP-Topologie (beide Codebasen implementieren genau diese 23)
SPHERES = [
    # id,                    name,                     name_en,                  hz,     topo
    ("SAMT_174",            "Samt-Fundament",         "Velvet Foundation",      174.0,  "warm_sub"),
    ("BERNSTEIN_174",       "Bernstein-Kathedrale",   "Amber Cathedral",        174.0,  "just_triad"),
    ("NEKTAR_285",          "Zell-Nektar",            "Cell Nectar",            285.0,  "vowel_morph"),
    ("PERLEN_285",          "Perlen-Harmonika",       "Pearl Harmonica",        285.0,  "glass_swell"),
    ("ERDGOLD_396",         "Erdgold-Pad",            "Earth Gold Pad",         396.0,  "tape_pad"),
    ("ABENDROT_396",        "Abendrot-Welle",         "Sunset Wave",            396.0,  "add9_wave"),
    ("HORIZONT_417",        "Wandel-Horizont",        "Change Horizon",         417.0,  "filter_bloom"),
    ("SEIDE_417",           "Seiden-Äther",           "Silk Ether",             417.0,  "warm_fm"),
    ("ELYSIUM_432",         "Elysium-Kammerton",      "Elysium Concert Pitch",  432.0,  "harmonic_ladder"),
    ("SOLARIS_528",         "Goldene Solaris",        "Golden Solaris",         528.0,  "shimmer_gold"),
    ("ENGELCHOR_528",       "Licht-Chor",             "Light Choir",            528.0,  "soft_cluster"),
    ("KRISTALL_528",        "Kristall-Garten",        "Crystal Garden",         528.0,  "bell_drops"),
    ("HERZKLANG_639",       "Herz-Resonanz",          "Heart Resonance",        639.0,  "bilateral_sway"),
    ("HARFE_639",           "Äther-Harfe",            "Aether Harp",            639.0,  "penta_pluck"),
    ("AZUR_741",            "Azur-Klarheit",          "Azure Clarity",          741.0,  "air_breath"),
    ("DIAMANT_741",         "Diamant-Fokus",          "Diamond Focus",          741.0,  "pure_halo"),
    ("STERNENTOR_852",      "Sternentor-Äther",       "Stargate Ether",         852.0,  "veil_formant"),
    ("TEMPEL_852",          "Goldene Klangschalen",   "Golden Singing Bowls",   852.0,  "bowl_harmonics"),
    ("KRONENLICHT_963",     "Kronen-Licht",           "Crown Light",            963.0,  "crown_shimmer"),
    ("NIRVANA_963",         "Platin-Stille",          "Platinum Silence",       963.0,  "soft_veil"),
    ("OM_KOSMOS_136",       "Om-Urklang",             "Om Primordial",          136.1,  "cosmic_fifth"),
    ("GAIA_125",            "Schumann-Sphäre",        "Schumann Sphere",        125.28, "gaia_harmonics"),
    ("PHI_GOLD_414",        "Goldener Schnitt",       "Golden Ratio",           414.2,  "phi_float"),
]

# ---------------------------------------------------------------------------
# DIE 30 PRESETS
# ---------------------------------------------------------------------------
# phase = (name, name_en, min, start_hz, end_hz, carrier_hz, curve)
# curve: L = linear, S = smoothstep, E = exponential
P = []

def add(**kw):
    P.append(kw)

# --- Kategorie 1: Genialitaet, Intelligenz & Denkkraft (1-6) ---
add(id="induktive_intelligenz", sphere="DIAMANT_741", db=-15.0,
    title="Induktive Intelligenz / Muster-Synthese", title_en="Inductive Intelligence / Pattern Synthesis",
    tag="Muster offen, Gamma synthetisiert", tag_en="Patterns open, gamma synthesises",
    cat="COGNITION",
    desc="Zehn Minuten auf der Schumann-Frequenz öffnen den Blick für Muster, fünfzehn Minuten 40-Hz-Gamma bauen die Synthese, zehn Minuten SMR verankern sie. Für Denken, das Verbindungen sieht.",
    desc_en="Ten minutes on the Schumann frequency open the eye for patterns, fifteen minutes of 40 Hz gamma build the synthesis, ten minutes of SMR anchor it. For thinking that sees connections.",
    method="HYBRID", wave="SINE",
    phases=[("Muster-Öffnung","Pattern opening",10,10,7.83,256,"S"),
            ("Gamma-Synthese","Gamma synthesis",15,40,40,256,"L"),
            ("SMR-Anker","SMR anchor",10,40,14,256,"S")])

add(id="deduktive_logik", sphere="AZUR_741", db=-15.0,
    title="Deduktive Logik / Messerscharfe Analyse", title_en="Deductive Logic / Razor-Sharp Analysis",
    tag="Low-Beta hält die Klinge scharf", tag_en="Low beta keeps the blade sharp",
    cat="COGNITION",
    desc="Fünfundzwanzig Minuten konstantes Low-Beta um 16,5 Hz — der Bereich ruhiger, stetiger Analyse. Fünf Minuten 19 Hz schärfen nach, fünf Minuten 14 Hz lassen die Klinge ruhen.",
    desc_en="Twenty-five minutes of constant low beta around 16.5 Hz — the range of calm, steady analysis. Five minutes of 19 Hz sharpen, five minutes of 14 Hz let the blade rest.",
    method="ISOCHRONIC", wave="TRIANGLE",
    phases=[("Low-Beta-Konstante","Constant low beta",25,12,16.5,240,"L"),
            ("Präzisions-Spitze","Precision peak",5,16.5,19,240,"L"),
            ("Ausklang","Wind-down",5,19,14,240,"S")])

add(id="kombinationstalent", sphere="ELYSIUM_432", db=-14.0,
    title="Kombinationstalent / Vernetztes Denken", title_en="Combination Talent / Networked Thinking",
    tag="Alpha-Brücke, Gamma verbindet", tag_en="Alpha bridge, gamma connects",
    cat="COGNITION",
    desc="Zehn Minuten Alpha als Brücke, vierzehn Minuten 40-Hz-Gamma für die Vernetzung beider Hemisphären, sechs Minuten SMR zum Festhalten. Für Denken in Netzen statt in Reihen.",
    desc_en="Ten minutes of alpha as a bridge, fourteen minutes of 40 Hz gamma to network both hemispheres, six minutes of SMR to hold it. For thinking in nets rather than rows.",
    method="BILATERAL_3D", wave="SINE",
    phases=[("Alpha-Brücke","Alpha bridge",10,11,8.5,216,"S"),
            ("Cross-Gamma","Cross gamma",14,40,40,216,"L"),
            ("Festhalten","Holding",6,40,12,216,"S")])

add(id="lateral_durchbruch", sphere="HORIZONT_417", db=-13.0,
    title="Thinking Out of the Box / Lateral-Durchbruch", title_en="Thinking Out of the Box / Lateral Breakthrough",
    tag="Theta assoziiert, Gamma öffnet", tag_en="Theta associates, gamma opens",
    cat="CREATIVITY",
    desc="Sechzehn Minuten Theta zum freien Assoziieren, sieben Minuten 38-Hz-Aha-Gamma, sieben Minuten Rückkehr. Wenn die gewohnte Ordnung nicht mehr weiterhilft.",
    desc_en="Sixteen minutes of theta for free association, seven minutes of 38 Hz aha-gamma, seven minutes of return. For when the familiar order no longer helps.",
    method="BINAURAL", wave="TRIANGLE",
    phases=[("Theta-Assoziation","Theta association",16,10,6.0,208.5,"S"),
            ("Aha-Gamma","Aha gamma",7,38,38,208.5,"L"),
            ("Rückkehr","Return",7,38,10,208.5,"S")])

add(id="brainstorming_explosion", sphere="SEIDE_417", db=-14.0,
    title="Brainstorming-Explosion", title_en="Brainstorming Explosion",
    tag="Ideen-Flut, dann Struktur", tag_en="Flood of ideas, then structure",
    cat="CREATIVITY",
    desc="Zwölf Minuten 7,5 Hz Ideen-Flut, acht Minuten Beta zur Strukturierung, fünf Minuten 40-Hz-Peak. Die Reihenfolge ist wichtig: erst sammeln, dann ordnen.",
    desc_en="Twelve minutes of 7.5 Hz flood of ideas, eight minutes of beta to structure, five minutes of 40 Hz peak. The order matters: collect first, then order.",
    method="HYBRID", wave="SOFT_SAW",
    phases=[("Ideen-Flut","Idea flood",12,11,7.5,220,"S"),
            ("Strukturierung","Structuring",8,7.5,16,220,"L"),
            ("Peak","Peak",5,16,40,220,"L")])

add(id="genialitaets_peak", sphere="SOLARIS_528", db=-15.0,
    title="Genialitäts-Peak / 40-Hz-Kohärenz", title_en="Genius Peak / 40 Hz Coherence",
    tag="SMR öffnet, Gamma trägt 20 Min", tag_en="SMR opens, gamma carries 20 min",
    cat="COGNITION",
    desc="Fünf Minuten SMR, zwanzig Minuten volle 40-Hz-Gamma-Kohärenz, fünf Minuten Integration. Die klarste Gamma-Sitzung der Reihe — kurz und verdichtet.",
    desc_en="Five minutes of SMR, twenty minutes of full 40 Hz gamma coherence, five minutes of integration. The clearest gamma session in the series — short and condensed.",
    method="HYBRID", wave="SINE",
    phases=[("SMR-Öffnung","SMR opening",5,12,14,256,"L"),
            ("Voll-Gamma","Full gamma",20,40,40,256,"L"),
            ("Integration","Integration",5,40,12,256,"S")])

# --- Kategorie 2: Flow, Fokus, Aktivitaet & Gedaechtnis (7-12) ---
add(id="ultra_gedaechtnis", sphere="GAIA_125", db=-14.0,
    title="Ultra-Gedächtnis & Langzeit-Anker", title_en="Ultra Memory & Long-Term Anchor",
    tag="Hippocampus-Theta, dann festigen", tag_en="Hippocampal theta, then consolidate",
    cat="LEARNING",
    desc="Achtzehn Minuten 7,83 Hz Hippocampus-Theta, zwölf Minuten 12 Hz Konsolidierung, fünf Minuten 14 Hz. Für Lernen, das über die Prüfung hinaus hält.",
    desc_en="Eighteen minutes of 7.83 Hz hippocampal theta, twelve minutes of 12 Hz consolidation, five minutes of 14 Hz. For learning that lasts beyond the exam.",
    method="BINAURAL", wave="SINE",
    phases=[("Hippocampus-Theta","Hippocampal theta",18,10,7.83,216,"S"),
            ("Konsolidierung","Consolidation",12,7.83,12,216,"L"),
            ("Festigen","Securing",5,12,14,216,"S")])

add(id="lesefluss", sphere="KRISTALL_528", db=-15.0,
    title="Lesefluss / Speed-Reading-Tunnel", title_en="Reading Flow / Speed Reading Tunnel",
    tag="Konstantes SMR, ruhiger Tunnel", tag_en="Constant SMR, calm tunnel",
    cat="LEARNING",
    desc="Fünfunddreißig Minuten 14,5 Hz — ein ruhiger, gleichmäßiger Tunnel ohne Dramaturgie. Fünf Minuten 12 Hz zum Ausstieg. Für Lesen mit Tempo und Behaltenswert.",
    desc_en="Thirty-five minutes of 14.5 Hz — a calm, even tunnel without dramaturgy. Five minutes of 12 Hz to exit. For reading with pace and retention.",
    method="ISOCHRONIC", wave="SINE",
    phases=[("SMR-Lesefluss","SMR reading flow",35,11,14.5,200,"L"),
            ("Ausstieg","Exit",5,14.5,12,200,"S")])

add(id="schreibfluss", sphere="HARFE_639", db=-13.0,
    title="Schreibfluss / Autoren-Trance", title_en="Writing Flow / Author Trance",
    tag="Alpha-Theta-Grenze, 42 Minuten", tag_en="Alpha-theta border, 42 minutes",
    cat="CREATIVITY",
    desc="Zweiundvierzig Minuten auf 9,2 Hz, genau an der Alpha-Theta-Grenze. Acht Minuten Rückkehr. Die Sitzung, in der Sätze sich von selbst schreiben.",
    desc_en="Forty-two minutes on 9.2 Hz, exactly at the alpha-theta border. Eight minutes of return. The session in which sentences write themselves.",
    method="BILATERAL_3D", wave="HARMONIC_WARM",
    phases=[("Alpha-Schreibflow","Alpha writing flow",42,11,9.2,192,"S"),
            ("Rückkehr","Return",8,9.2,11,192,"S")])

add(id="universal_flow", sphere="PHI_GOLD_414", db=-13.0,
    title="Universal-Flow / Mühelose Spitzenleistung", title_en="Universal Flow / Effortless Peak Performance",
    tag="Alpha-Theta-Kante, 35 Minuten", tag_en="Alpha-theta edge, 35 minutes",
    cat="FLOW",
    desc="Fünfunddreißig Minuten auf 8,8 Hz, der Kante zwischen Alpha und Theta. Zehn Minuten 13 Hz zum Herausgehen. Für Leistung, die sich nicht anstrengt.",
    desc_en="Thirty-five minutes on 8.8 Hz, the edge between alpha and theta. Ten minutes of 13 Hz to step out. For performance that does not strain.",
    method="BILATERAL_3D", wave="SINE",
    phases=[("Alpha-Theta-Kante","Alpha-theta edge",35,12,8.8,256,"S"),
            ("Herausgehen","Stepping out",10,8.8,13,256,"S")])

add(id="adhs_fokus_anker", sphere="ELYSIUM_432", db=-13.0,
    title="ADHS-Fokus-Anker / Ruhige Klarheit", title_en="ADHD Focus Anchor / Calm Clarity",
    tag="SMR 30 Minuten stabilisieren", tag_en="SMR stabilising for 30 minutes",
    cat="FOCUS",
    desc="Dreißig Minuten 13,5 Hz SMR-Stabilisierung, fünf Minuten 12 Hz. Monaural, also auch ohne Kopfhörer wirksam. Ruhige Klarheit ohne Antrieb.",
    desc_en="Thirty minutes of 13.5 Hz SMR stabilisation, five minutes of 12 Hz. Monaural, so it works without headphones. Calm clarity without drive.",
    method="MONAURAL", wave="HARMONIC_WARM",
    phases=[("SMR-Stabilisierung","SMR stabilisation",30,10,13.5,180,"L"),
            ("Nachklang","Afterglow",5,13.5,12,180,"S")])

add(id="aktivitaet_ztuendung", sphere="ERDGOLD_396", db=-15.0,
    title="Aktivität & Tatkraft-Zündung", title_en="Activation & Drive Ignition",
    tag="Hoch-Beta-Antrieb, 11 Minuten", tag_en="High beta drive, 11 minutes",
    cat="ENERGY",
    desc="Fünf Minuten 15 Hz, elf Minuten 20 Hz High-Beta-Antrieb, vier Minuten 16 Hz. Kurz, klar und antriebsstark — für den Start in einen fordernden Tag.",
    desc_en="Five minutes of 15 Hz, eleven minutes of 20 Hz high beta drive, four minutes of 16 Hz. Short, clear and driven — for the start into a demanding day.",
    method="ISOCHRONIC", wave="TRIANGLE",
    phases=[("Hochfahren","Spinning up",5,10,15,230,"L"),
            ("High-Beta-Antrieb","High beta drive",11,20,20,230,"L"),
            ("Ausklang","Wind-down",4,20,16,230,"S")])

# --- Kategorie 3: Charisma, Macht, Stimmung & Erfolg (13-18) ---
add(id="rhetorik_souveraenitaet", sphere="HERZKLANG_639", db=-15.0,
    title="Redetalent & Rhetorik-Souveränität", title_en="Speaking Talent & Rhetorical Sovereignty",
    tag="Stimmruhe, dann Wortgewandtheit", tag_en="Vocal calm, then eloquence",
    cat="LEADERSHIP",
    desc="Fünf Minuten 10,5 Hz Stimmruhe, zehn Minuten 16 Hz Wortgewandtheit mit 38-Hz-Impuls. Fünfzehn Minuten vor dem Auftritt oder dem Gespräch, das zählt.",
    desc_en="Five minutes of 10.5 Hz vocal calm, ten minutes of 16 Hz eloquence with a 38 Hz impulse. Fifteen minutes before the appearance or the conversation that counts.",
    method="BILATERAL_3D", wave="SINE",
    phases=[("Stimmruhe","Vocal calm",5,14,10.5,210,"S"),
            ("Wortgewandtheit","Eloquence",10,16,16,210,"L")])

add(id="durchsetzungskraft", sphere="BERNSTEIN_174", db=-15.0,
    title="Durchsetzungskraft & Alpha-Präsenz", title_en="Assertiveness & Alpha Presence",
    tag="SMR, Entschluss, eiskalte Ruhe", tag_en="SMR, resolve, ice-cold calm",
    cat="LEADERSHIP",
    desc="Vier Minuten 13 Hz SMR, elf Minuten 18,5 Hz Entschlusskraft, fünf Minuten 14 Hz eiskalte Souveränität. Für Momente, in denen Klarheit zählt.",
    desc_en="Four minutes of 13 Hz SMR, eleven minutes of 18.5 Hz resolve, five minutes of 14 Hz ice-cold sovereignty. For moments when clarity counts.",
    method="ISOCHRONIC", wave="HARMONIC_WARM",
    phases=[("SMR","SMR",4,13,13,220,"L"),
            ("Entschlusskraft","Resolve",11,18.5,18.5,220,"L"),
            ("Eiskalte Souveränität","Ice-cold sovereignty",5,18.5,14,220,"S")])

add(id="sozialer_erfolg", sphere="ENGELCHOR_528", db=-14.0,
    title="Sozialer Erfolg & Magnetisches Charisma", title_en="Social Success & Magnetic Charisma",
    tag="Wärme öffnet, Präsenz hält", tag_en="Warmth opens, presence holds",
    cat="LEADERSHIP",
    desc="Zehn Minuten 10,2 Hz entspannte Wärme, zehn Minuten 13,5 Hz wache Präsenz. Die Balance, die Menschen zugänglich macht, ohne beliebig zu werden.",
    desc_en="Ten minutes of 10.2 Hz relaxed warmth, ten minutes of 13.5 Hz alert presence. The balance that makes people accessible without becoming arbitrary.",
    method="BINAURAL", wave="SOFT_SAW",
    phases=[("Entspannte Wärme","Relaxed warmth",10,12,10.2,216,"S"),
            ("Wache Präsenz","Alert presence",10,10.2,13.5,216,"L")])

add(id="erfolg_fu-elle", sphere="SOLARIS_528", db=-13.0,
    title="Erfolg aller Art / Fülle-Mindset", title_en="Success of All Kinds / Abundance Mindset",
    tag="Unterbewusstsein öffnet, Klarheit folgt", tag_en="Subconscious opens, clarity follows",
    cat="SOVEREIGN",
    desc="Fünfzehn Minuten 7,83 Hz Unterbewusstseins-Öffnung, zehn Minuten 14 Hz Tatkraft, fünf Minuten 40 Hz Klarheit. Der klassische Aufbau für ein Vorhaben.",
    desc_en="Fifteen minutes of 7.83 Hz subconscious opening, ten minutes of 14 Hz drive, five minutes of 40 Hz clarity. The classic build for an undertaking.",
    method="HYBRID", wave="SINE",
    phases=[("Unterbewusstsein öffnet","Subconscious opens",15,10,7.83,264,"S"),
            ("Tatkraft","Drive",10,7.83,14,264,"L"),
            ("Klarheit","Clarity",5,14,40,264,"L")])

add(id="gute_laune", sphere="ABENDROT_396", db=-13.0,
    title="Gute Laune & Serotonin-Lift", title_en="Good Mood & Serotonin Lift",
    tag="Euphorie-Alpha, dann Leichtigkeit", tag_en="Euphoric alpha, then lightness",
    cat="MOOD",
    desc="Zehn Minuten 10,0 Hz Euphorie-Alpha, zehn Minuten 14 Hz frische Leichtigkeit. Zwanzig Minuten, die einen Tag drehen können.",
    desc_en="Ten minutes of 10.0 Hz euphoric alpha, ten minutes of 14 Hz fresh lightness. Twenty minutes that can turn a day around.",
    method="BINAURAL", wave="SINE",
    phases=[("Euphorie-Alpha","Euphoric alpha",10,10,10.0,264,"L"),
            ("Frische Leichtigkeit","Fresh lightness",10,10.0,14,264,"L")])

add(id="intuition_radar", sphere="STERNENTOR_852", db=-13.0,
    title="Intuition & Bauchgefühl-Radar", title_en="Intuition & Gut Feeling Radar",
    tag="Tiefen-Intuition, bewusste Übersetzung", tag_en="Deep intuition, conscious translation",
    cat="DEPTH",
    desc="Zwanzig Minuten 6,3 Hz Tiefen-Intuition, zehn Minuten 9,0 Hz bewusste Übersetzung. Für Entscheidungen, bei denen das Bauchgefühl mehr weiß.",
    desc_en="Twenty minutes of 6.3 Hz deep intuition, ten minutes of 9.0 Hz conscious translation. For decisions where gut feeling knows more.",
    method="BINAURAL", wave="SINE",
    phases=[("Tiefen-Intuition","Deep intuition",20,10,6.3,213,"S"),
            ("Bewusste Übersetzung","Conscious translation",10,6.3,9.0,213,"S")])

# --- Kategorie 4: Hypnopower, Autosuggestion & Switchwords (19-22) ---
add(id="hypnopower", sphere="SAMT_174", db=-12.0,
    title="Hypnopower / Tiefe Trance-Induktion", title_en="Hypno Power / Deep Trance Induction",
    tag="Theta wird zu Somnambulismus", tag_en="Theta becomes somnambulism",
    cat="DEPTH",
    desc="Acht Minuten 7,0 Hz, zweiundzwanzig Minuten 4,5 Hz Somnambulismus-Theta, fünf Minuten 8 Hz Rückkehr. Die klassische Trance-Induktion.",
    desc_en="Eight minutes of 7.0 Hz, twenty-two minutes of 4.5 Hz somnambulistic theta, five minutes of 8 Hz return. The classic trance induction.",
    method="BINAURAL", wave="TRIANGLE",
    phases=[("Induktion","Induction",8,11,7.0,174,"S"),
            ("Somnambulismus-Theta","Somnambulistic theta",22,7.0,4.5,174,"L"),
            ("Rückkehr","Return",5,4.5,8,174,"S")])

add(id="autosuggestion", sphere="NEKTAR_285", db=-12.0,
    title="Autosuggestion & Glaubenssatz-Anker", title_en="Autosuggestion & Belief Anchor",
    tag="Suggestibilität öffnen, versiegeln", tag_en="Open suggestibility, seal it",
    cat="DEPTH",
    desc="Zwanzig Minuten 6,5 Hz maximale Suggestibilität, fünf Minuten 10 Hz Versiegelung. Für die Arbeit mit Glaubenssätzen.",
    desc_en="Twenty minutes of 6.5 Hz maximum suggestibility, five minutes of 10 Hz sealing. For work with beliefs.",
    method="MONAURAL", wave="SINE",
    phases=[("Max. Suggestibilität","Max suggestibility",20,10,6.5,198,"S"),
            ("Versiegelung","Sealing",5,6.5,10,198,"S")])

add(id="switchwords", sphere="TEMPEL_852", db=-13.0,
    title="Switchwords-Resonanz / Trigger-Fokus", title_en="Switchword Resonance / Trigger Focus",
    tag="Unterbewusste Schnittstelle", tag_en="Subconscious interface",
    cat="DEPTH",
    desc="Fünfzehn Minuten 7,5 Hz unterbewusste Schnittstelle, fünf Minuten 12 Hz Aktivierung. Kurz und triggernd.",
    desc_en="Fifteen minutes of 7.5 Hz subconscious interface, five minutes of 12 Hz activation. Short and triggering.",
    method="BILATERAL_3D", wave="HARMONIC_WARM",
    phases=[("Unterbewusste Schnittstelle","Subconscious interface",15,11,7.5,213,"S"),
            ("Aktivierung","Activation",5,7.5,12,213,"L")])

add(id="tiefen_programmierung", sphere="NIRVANA_963", db=-11.0,
    title="Tiefen-Programmierung vor dem Schlaf", title_en="Deep Programming Before Sleep",
    tag="Theta, dann Delta ohne Aufwachen", tag_en="Theta, then delta without waking",
    cat="SLEEP",
    desc="Achtzehn Minuten 5,5 Hz Theta, zweiundzwanzig Minuten 2,5 Hz Delta. Kein Aufwach-Ramp — die Sitzung ist zum Schlafen gedacht.",
    desc_en="Eighteen minutes of 5.5 Hz theta, twenty-two minutes of 2.5 Hz delta. No wake-up ramp — the session is meant for sleep.",
    method="BINAURAL", wave="SINE",
    phases=[("Theta","Theta",18,10,5.5,136.1,"S"),
            ("Delta","Delta",22,5.5,2.5,136.1,"L")])

# --- Kategorie 5: Energie, Sexkraft, Chakren & Kundalini (23-30) ---
add(id="sexxxxkraft", sphere="ABENDROT_396", db=-13.0,
    title="Sexkraft & Sakrale Vitalität", title_en="Vital Force & Sacral Energy",
    tag="Sinnliche Präsenz, tiefe Energie", tag_en="Sensual presence, deep energy",
    cat="ENERGY",
    desc="Zehn Minuten 8,0 Hz sinnliche Präsenz, zehn Minuten 6,5 Hz tiefe Körper-Energie, fünf Minuten 12 Hz Vitalität.",
    desc_en="Ten minutes of 8.0 Hz sensual presence, ten minutes of 6.5 Hz deep body energy, five minutes of 12 Hz vitality.",
    method="BILATERAL_3D", wave="SOFT_SAW",
    phases=[("Sinnliche Präsenz","Sensual presence",10,11,8.0,208.5,"S"),
            ("Tiefe Körper-Energie","Deep body energy",10,8.0,6.5,208.5,"L"),
            ("Vitalität","Vitality",5,6.5,12,208.5,"S")])

add(id="kundalini", sphere="KRONENLICHT_963", db=-13.0,
    title="Kundalini-Erweckung / Aufsteigender Strom", title_en="Kundalini Awakening / Rising Current",
    tag="Von der Wurzel bis zur Krone", tag_en="From root to crown",
    cat="ENERGY",
    desc="Acht Minuten Wurzel, zehn Minuten Sakral/Solar, zehn Minuten Herz, acht Minuten Kronen-Durchbruch, vier Minuten Erdung. Der volle Aufstieg.",
    desc_en="Eight minutes root, ten minutes sacral/solar, ten minutes heart, eight minutes crown breakthrough, four minutes grounding. The full ascent.",
    method="HYBRID", wave="HARMONIC_WARM",
    phases=[("Wurzel","Root",8,7.83,7.83,136.1,"L"),
            ("Sakral/Solar","Sacral/solar",10,7.83,6.0,136.1,"S"),
            ("Herz","Heart",10,6.0,10.5,136.1,"L"),
            ("Kronen-Durchbruch","Crown breakthrough",8,10.5,40,136.1,"L"),
            ("Erdung","Grounding",4,40,10,136.1,"S")])

add(id="sieben_chakren", sphere="ELYSIUM_432", db=-13.0,
    title="7-Chakren-Vollharmonisierung", title_en="Seven Chakra Harmonisation",
    tag="Sieben Phasen, steigende Träger", tag_en="Seven phases, rising carriers",
    cat="EQUILIBRIUM",
    desc="Exakt sieben Phasen à fünf Minuten, jede auf einem anderen Solfeggio-Träger: Wurzel, Sakral, Solarplexus, Herz, Hals, Stirn, Krone. Der Klassiker.",
    desc_en="Exactly seven phases of five minutes each, each on a different Solfeggio carrier: root, sacral, solar plexus, heart, throat, brow, crown. The classic.",
    method="BINAURAL", wave="SINE",
    phases=[("Wurzel","Root",5,7.83,7.83,198,"L"),
            ("Sakral","Sacral",5,7.0,7.0,208.5,"L"),
            ("Solarplexus","Solar plexus",5,10.0,10.0,264,"L"),
            ("Herz","Heart",5,10.5,10.5,319.5,"L"),
            ("Hals","Throat",5,12.0,12.0,185.25,"L"),
            ("Stirn","Brow",5,6.5,6.5,213,"L"),
            ("Krone","Crown",5,40,40,240.75,"L")])

add(id="wurzel_urvertrauen", sphere="SAMT_174", db=-12.0,
    title="Wurzel- & Urvertrauens-Kraft", title_en="Root & Primal Trust",
    tag="Schumann erdet, Delta trägt", tag_en="Schumann grounds, delta carries",
    cat="EQUILIBRIUM",
    desc="Fünfzehn Minuten 7,83 Hz Schumann, zehn Minuten 4,5 Hz tiefe Erdung. Monaural, ohne Kopfhörer wirksam.",
    desc_en="Fifteen minutes of 7.83 Hz Schumann, ten minutes of 4.5 Hz deep grounding. Monaural, works without headphones.",
    method="MONAURAL", wave="HARMONIC_WARM",
    phases=[("Schumann","Schumann",15,10,7.83,174,"S"),
            ("Tiefe Erdung","Deep grounding",10,7.83,4.5,174,"L")])

add(id="solarplexus_wille", sphere="PERLEN_285", db=-14.0,
    title="Solarplexus-Willenskraft", title_en="Solar Plexus Willpower",
    tag="SMR, innere Stärke, Klarheit", tag_en="SMR, inner strength, clarity",
    cat="ENERGY",
    desc="Acht Minuten 14 Hz SMR, acht Minuten 17 Hz innere Stärke, vier Minuten 13 Hz. Kurz und kraftvoll.",
    desc_en="Eight minutes of 14 Hz SMR, eight minutes of 17 Hz inner strength, four minutes of 13 Hz. Short and powerful.",
    method="ISOCHRONIC", wave="TRIANGLE",
    phases=[("SMR","SMR",8,11,14,264,"L"),
            ("Innere Stärke","Inner strength",8,14,17,264,"L"),
            ("Ausklang","Wind-down",4,17,13,264,"S")])

add(id="herz_kohaerenz", sphere="HERZKLANG_639", db=-13.0,
    title="Herz-Kohärenz & Ausstrahlung", title_en="Heart Coherence & Radiance",
    tag="Alpha öffnet, Herz-Harmonie", tag_en="Alpha opens, heart harmony",
    cat="EQUILIBRIUM",
    desc="Zwölf Minuten 10,0 Hz Alpha, dreizehn Minuten 7,83 Hz Herz-Harmonie. Für Ausstrahlung, die von innen kommt.",
    desc_en="Twelve minutes of 10.0 Hz alpha, thirteen minutes of 7.83 Hz heart harmony. For radiance that comes from within.",
    method="BINAURAL", wave="HARMONIC_WARM",
    phases=[("Alpha öffnet","Alpha opens",12,11,10.0,319.5,"S"),
            ("Herz-Harmonie","Heart harmony",13,10.0,7.83,319.5,"L")])

add(id="drittes_auge", sphere="STERNENTOR_852", db=-13.0,
    title="Drittes-Auge-Klarheit", title_en="Third Eye Clarity",
    tag="Theta öffnet, Alpha integriert", tag_en="Theta opens, alpha integrates",
    cat="DEPTH",
    desc="Zwanzig Minuten 6,0 Hz Theta, zehn Minuten 8,5 Hz Alpha-Integration. Für klare innere Bilder.",
    desc_en="Twenty minutes of 6.0 Hz theta, ten minutes of 8.5 Hz alpha integration. For clear inner images.",
    method="BINAURAL", wave="SINE",
    phases=[("Theta öffnet","Theta opens",20,10,6.0,213,"S"),
            ("Alpha-Integration","Alpha integration",10,6.0,8.5,213,"S")])

add(id="reine_lebensenergie", sphere="OM_KOSMOS_136", db=-13.0,
    title="Reine Lebensenergie / Chi- & Prana-Aufladung", title_en="Pure Life Energy / Chi & Prana Charge",
    tag="Aufladen, Vital-Fluss, Frische", tag_en="Charging, vital flow, freshness",
    cat="ENERGY",
    desc="Zehn Minuten 7,83 Hz Aufladung, zehn Minuten 14 Hz Vital-Fluss, fünf Minuten 18 Hz Frische. Der aktive Abschluss.",
    desc_en="Ten minutes of 7.83 Hz charging, ten minutes of 14 Hz vital flow, five minutes of 18 Hz freshness. The active close.",
    method="HYBRID", wave="SINE",
    phases=[("Aufladung","Charging",10,10,7.83,136.1,"S"),
            ("Vital-Fluss","Vital flow",10,7.83,14,136.1,"L"),
            ("Frische","Freshness",5,14,18,136.1,"S")])

CURVE = {"L": "LINEAR", "S": "SMOOTH_STEP", "E": "EXPONENTIAL"}
RUST_CURVE = {"L": "Linear", "S": "SmoothStep", "E": "Exponential"}
METHOD = {"BINAURAL": "Binaural", "ISOCHRONIC": "Isochronic", "MONAURAL": "Monaural",
          "BILATERAL_3D": "Bilateral", "HYBRID": "Hybrid"}
RUST_CAT = {
    "EXECUTIVE": "Executive", "COGNITION": "Cognition", "ENERGY": "Energy",
    "MEDITATION": "Meditation", "SLEEP": "Sleep", "MOOD": "Mood",
    "LEADERSHIP": "Leadership", "SOVEREIGN": "Sovereign", "FOCUS": "Focus",
    "LEARNING": "Learning", "DEPTH": "Depth", "CREATIVITY": "Creativity",
    "EQUILIBRIUM": "Equilibrium", "FLOW": "Flow",
}

RUST_DIR = os.path.expanduser("~/output/windows/NeuroWave/app/src")
KT_DIR = os.path.expanduser("~/output/NeuroWave-Studio/app/src/main/java/com/example/audio")


def rs(s: str) -> str:
    return '"' + s.replace('\\', '\\\\').replace('"', '\\"') + '"'


def kt(s: str) -> str:
    return '"' + s.replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$') + '"'


def gen_rust_spheres() -> str:
    o = ["//! DIE 23 HARMONISCHEN SOLFEGGIO-SPHAEREN (Vol. 4).",
         "//!",
         "//! AUS EINER QUELLE ERZEUGT (tools/gen_v4.py). Nicht von Hand aendern -",
         "//! die Android-Fassung wird aus derselben Tabelle erzeugt.",
         "",
         "#[derive(Clone, Copy, PartialEq, Eq, Debug)]",
         "pub enum SolfeggioSphereV4 {"]
    for sid, *_ in SPHERES:
        o.append(f"    {sid},")
    o += ["}",
          "",
          "impl SolfeggioSphereV4 {",
          "    /// Alle 23 Sphären in Reihenfolge.",
          "    pub const ALL: [SolfeggioSphereV4; 23] = ["]
    for sid, *_ in SPHERES:
        o.append(f"        SolfeggioSphereV4::{sid},")
    o += ["    ];",
          "",
          "    /// Referenzfrequenz in Hz.",
          "    pub fn hz(self) -> f32 {",
          "        match self {"]
    for sid, _, _, hz, _ in SPHERES:
        o.append(f"            SolfeggioSphereV4::{sid} => {hz}f32,")
    o += ["        }",
          "    }",
          "",
          "    /// DSP-Topologie - welche der 23 harmonischen Algorithmen greift.",
          "    pub fn topology(self) -> &'static str {",
          "        match self {"]
    for sid, _, _, _, topo in SPHERES:
        o.append(f"            SolfeggioSphereV4::{sid} => {rs(topo)},")
    o += ["        }",
          "    }",
          "",
          "    /// Deutscher Anzeigename.",
          "    pub fn name(self) -> &'static str {",
          "        match self {"]
    for sid, name, _, _, _ in SPHERES:
        o.append(f"            SolfeggioSphereV4::{sid} => {rs(name)},")
    o += ["        }",
          "    }",
          "",
          "    /// Englischer Anzeigename.",
          "    pub fn name_en(self) -> &'static str {",
          "        match self {"]
    for sid, _, name_en, _, _ in SPHERES:
        o.append(f"            SolfeggioSphereV4::{sid} => {rs(name_en)},")
    o += ["        }",
          "    }",
          "",
          "    pub fn label(self, english: bool) -> &'static str {",
          "        if english { self.name_en() } else { self.name() }",
          "    }",
          "}",
          ""]
    return "\n".join(o)


def gen_rust_presets() -> str:
    o = ["//! DIE 30 ALLERGENIALSTEN PRESETS (Vol. 4).",
         "//!",
         "//! AUS EINER QUELLE ERZEUGT (tools/gen_v4.py). Datenidentisch mit",
         "//! `PresetsV4Data.kt`.",
         "",
         "use crate::model::{EntrainmentMode, FrequencyStage, ProgramCategory, RampCurve};",
         "use crate::spheres_v4_data::SolfeggioSphereV4;",
         "",
         "pub struct MasterPresetV4 {",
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
         "    pub sphere: SolfeggioSphereV4,",
         "    pub ambient_db: f32,",
         "    pub stages: Vec<FrequencyStage>,",
         "}",
         "",
         "impl MasterPresetV4 {",
         "    pub fn total_minutes(&self) -> u32 {",
         "        self.stages.iter().map(|s| s.minutes).sum()",
         "    }",
         "}",
         "",
         "pub fn master_presets_v4() -> Vec<MasterPresetV4> {",
         "    vec!["]
    for p in P:
        o.append("    MasterPresetV4 {")
        o.append(f"        id: {rs(p['id'])},")
        o.append(f"        title: {rs(p['title'])},")
        o.append(f"        title_en: {rs(p['title_en'])},")
        o.append(f"        tagline: {rs(p['tag'])},")
        o.append(f"        tagline_en: {rs(p['tag_en'])},")
        o.append(f"        category: ProgramCategory::{RUST_CAT[p['cat']]},")
        o.append(f"        description: {rs(p['desc'])},")
        o.append(f"        description_en: {rs(p['desc_en'])},")
        o.append(f"        method: EntrainmentMode::{METHOD[p['method']]},")
        o.append(f"        carrier_hz: {p['phases'][0][5]}f32,")
        o.append(f"        sphere: SolfeggioSphereV4::{p['sphere']},")
        o.append(f"        ambient_db: {p['db']}f32,")
        o.append("        stages: vec![")
        for (nm, nm_en, mins, st, en, c, cv) in p["phases"]:
            o.append(f"            FrequencyStage::new({rs(nm)}, {mins}, {st}f32, {en}f32, {c}f32, 0.5)")
            o.append(f"                .en({rs(nm_en)})"
                     + (".with_gamma()" if (en >= 30.0 or st >= 30.0) else "")
                     + f".curve(RampCurve::{RUST_CURVE[cv]}),")
        o.append("        ],")
        o.append("    },")
    o += ["    ]",
          "}",
          "",
          "pub struct BeatCarrier {",
          "    pub beat_hz: f32,",
          "    pub carrier_hz: f32,",
          "}",
          "",
          "/// Frequenzlage zum Zeitpunkt `elapsed_sec` - wortgleich zu `evaluatePhase`.",
          "pub fn evaluate_phase(p: &MasterPresetV4, elapsed_sec: f32) -> BeatCarrier {",
          "    let phases = &p.stages;",
          "    if elapsed_sec <= 0.0 {",
          "        let f = &phases[0];",
          "        return BeatCarrier { beat_hz: f.start_hz, carrier_hz: f.carrier_hz };",
          "    }",
          "    let mut acc = 0.0f32;",
          "    for st in phases.iter() {",
          "        let dur = st.minutes as f32 * 60.0;",
          "        if elapsed_sec < acc + dur {",
          "            let t = if dur <= 0.0 { 1.0 } else { (elapsed_sec - acc) / dur };",
          "            let k = st.ramp_curve.shape(t);",
          "            return BeatCarrier {",
          "                beat_hz: st.start_hz + (st.end_hz - st.start_hz) * k,",
          "                carrier_hz: st.carrier_hz,",
          "            };",
          "        }",
          "        acc += dur;",
          "    }",
          "    let last = &phases[phases.len() - 1];",
          "    BeatCarrier { beat_hz: last.end_hz, carrier_hz: last.carrier_hz }",
          "}",
          ""]
    return "\n".join(o)


def gen_kt_spheres() -> str:
    o = ["package com.example.audio",
         "",
         "/**",
         " * DIE 23 HARMONISCHEN SOLFEGGIO-SPHAEREN (Vol. 4).",
         " *",
         " * AUS EINER QUELLE ERZEUGT (tools/gen_v4.py). Nicht von Hand aendern -",
         " * die Rust-Fassung wird aus derselben Tabelle erzeugt.",
         " */",
         "enum class SolfeggioSphereV4(",
         "    val id: String,",
         "    val displayName: String,",
         "    val displayNameEn: String,",
         "    val hz: Float,",
         "    val topology: String",
         ") {"]
    for sid, name, name_en, hz, topo in SPHERES:
        o.append(f"    {sid}({kt(sid)}, {kt(name)}, {kt(name_en)}, {hz}f, {kt(topo)}),")
    o += ["    ;",
          "",
          "    fun label(useEnglish: Boolean): String = if (useEnglish) displayNameEn else displayName",
          "",
          "    companion object {",
          "        val ALL: List<SolfeggioSphereV4> = entries.toList()",
          "",
          "        fun fromId(id: String): SolfeggioSphereV4? =",
          "            ALL.firstOrNull { it.id == id || it.name == id }",
          "    }",
          "}",
          ""]
    return "\n".join(o)


def gen_kt_presets() -> str:
    o = ["package com.example.audio",
         "",
         "import com.example.model.Lang",
         "import com.example.model.ProgramCategory",
         "",
         "/**",
         " * DIE 30 ALLERGENIALSTEN PRESETS (Vol. 4).",
         " *",
         " * AUS EINER QUELLE ERZEUGT (tools/gen_v4.py). Datenidentisch mit",
         " * `presets_v4_data.rs`.",
         " */",
         "object PresetsV4Data {",
         "",
         "    data class MasterPresetV4(",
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
         "        val sphere: SolfeggioSphereV4,",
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
         "        /** Frequenzlage - identisch zu `evaluate_phase` in Rust. */",
         "        fun evaluatePhase(elapsedSec: Float): BeatCarrier {",
         "            if (elapsedSec <= 0f) {",
         "                val f = phases.first()",
         "                return BeatCarrier(f.startBeatHz, f.carrierHz)",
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
         "    val ALL: List<MasterPresetV4> = listOf("]
    for p in P:
        o.append("        MasterPresetV4(")
        o.append(f"            id = {kt(p['id'])},")
        o.append(f"            title = {kt(p['title'])},")
        o.append(f"            titleEn = {kt(p['title_en'])},")
        o.append(f"            tagline = {kt(p['tag'])},")
        o.append(f"            taglineEn = {kt(p['tag_en'])},")
        o.append(f"            category = ProgramCategory.{p['cat']},")
        o.append(f"            description = {kt(p['desc'])},")
        o.append(f"            descriptionEn = {kt(p['desc_en'])},")
        o.append(f"            method = EntrainmentMethodV2.{p['method']},")
        o.append(f"            carrierHz = {p['phases'][0][5]}f,")
        o.append(f"            sphere = SolfeggioSphereV4.{p['sphere']},")
        o.append(f"            ambientDb = {p['db']}f,")
        o.append("            phases = listOf(")
        for (nm, nm_en, mins, st, en, c, cv) in p["phases"]:
            o.append(f"                p({kt(nm)}, {kt(nm_en)}, {mins}f, {st}f, {en}f, {c}f,")
            o.append(f"                    RampCurveV2.{CURVE[cv]}),")
        o.append("            )")
        o.append("        ),")
    o += ["    )",
          "",
          "    fun byId(id: String): MasterPresetV4? = ALL.firstOrNull { it.id == id }",
          "",
          "    fun countsByCategory(): Map<ProgramCategory, Int> =",
          "        ALL.groupingBy { it.category }.eachCount()",
          "}",
          ""]
    return "\n".join(o)


RUST_TESTS = r"""
#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn genau_30_presets() {
        assert_eq!(master_presets_v4().len(), 30);
    }

    #[test]
    fn alle_phasen_summen_zur_gesamtdauer() {
        for p in master_presets_v4() {
            let sum: u32 = p.stages.iter().map(|s| s.minutes).sum();
            assert_eq!(sum, p.total_minutes(), "{}: Phasensumme", p.id);
            assert!(sum > 0, "{}: keine Dauer", p.id);
        }
    }

    #[test]
    fn evaluate_phase_an_drei_zeitpunkten() {
        for p in master_presets_v4() {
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
    fn die_sieben_chakren_haben_sieben_phasen() {
        let chakra = master_presets_v4()
            .into_iter()
            .find(|p| p.id == "sieben_chakren")
            .expect("Chakra-Preset fehlt");
        assert_eq!(chakra.stages.len(), 7, "Chakra-Sequenz braucht 7 Phasen");
        for s in &chakra.stages {
            assert_eq!(s.minutes, 5, "Chakra-Phase dauert 5 Minuten");
        }
    }

    #[test]
    fn alle_23_sphaeren_sind_gekoppelt() {
        let mut used: Vec<&str> = master_presets_v4()
            .iter()
            .map(|p| p.sphere.topology())
            .collect();
        used.sort_unstable();
        used.dedup();
        assert_eq!(used.len(), 23, "nur {} Topologien gekoppelt", used.len());
    }

    #[test]
    fn alle_taglines_kurz_genug() {
        for p in master_presets_v4() {
            assert!(p.tagline.len() <= 60, "{}: tagline {} Zeichen", p.id, p.tagline.len());
            assert!(p.tagline_en.len() <= 60, "{}: tagline_en {} Zeichen", p.id, p.tagline_en.len());
        }
    }
}
"""


def main():
    os.makedirs(RUST_DIR, exist_ok=True)
    os.makedirs(KT_DIR, exist_ok=True)

    rp = os.path.join(RUST_DIR, "presets_v4_data.rs")
    files = {
        os.path.join(RUST_DIR, "spheres_v4_data.rs"): gen_rust_spheres(),
        rp: gen_rust_presets().rstrip() + "\n" + RUST_TESTS,
        os.path.join(KT_DIR, "SpheresV4Data.kt"): gen_kt_spheres(),
        os.path.join(KT_DIR, "PresetsV4Data.kt"): gen_kt_presets(),
    }
    for path, text in files.items():
        with open(path, "w", encoding="utf-8", newline="\n") as fh:
            fh.write(text)
        print(f"   {len(text):7d} B  {path}")

    fehler = []
    for p in P:
        if len(p["tag"]) > 60:
            fehler.append(f"{p['id']}: tag {len(p['tag'])}")
        if len(p["tag_en"]) > 60:
            fehler.append(f"{p['id']}: tag_en {len(p['tag_en'])}")
        if p["cat"] not in RUST_CAT:
            fehler.append(f"{p['id']}: unbekannte Kategorie {p['cat']}")
    print(f"\n   Sphären: {len(SPHERES)}   Presets: {len(P)}")
    print(f"   Selbstpruefung: {'OK' if not fehler else 'FEHLER ' + str(fehler)}")


if __name__ == "__main__":
    main()