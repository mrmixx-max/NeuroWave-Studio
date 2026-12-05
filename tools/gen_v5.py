#!/usr/bin/env python3
"""Vol.-5-Generator: erzeugt Rust- und Kotlin-Datentabellen aus EINER Quelle.

Gegenstueck zu tools/gen_v3.py und tools/gen_v4.py.
"""
import os

SPHERES = [
    ("OBSIDIAN_NEBEL_174", "Obsidian-Nebel", "Obsidian Nebula", 174.0, "gravity_sub"),
    ("EREBUS_SAMT_174", "Erebus-Samt", "Erebus Velvet", 174.0, "dark_triad"),
    ("QUASAR_285", "Quasar-Tiefenlicht", "Quasar Deep Light", 285.0, "dark_vowel"),
    ("PULSAR_285", "Pulsar-Wiege", "Pulsar Cradle", 285.0, "deep_glass"),
    ("EVENT_HORIZON_396", "Ereignishorizont", "Event Horizon", 396.0, "dark_tape"),
    ("NACHTNEBEL_396", "Nachtnebel-Add9", "Night Nebula Add9", 396.0, "dark_add9"),
    ("HYPERRAUM_417", "Hyperraum-Drift", "Hyperspace Drift", 417.0, "deep_shepard"),
    ("STERNENSTAUB_417", "Sternenstaub-FM", "Stardust FM", 417.0, "dark_fm"),
    ("ANDROMEDA_432", "Andromeda-Kammerton", "Andromeda Concert Pitch", 432.0, "deep_ladder"),
    ("HELIOS_NACHT_528", "Dunkle Solaris", "Dark Solaris", 528.0, "dark_shimmer"),
    ("CHOR_DER_TIEFE_528", "Kosmischer Chor", "Cosmic Choir", 528.0, "deep_cluster"),
    ("KOMET_528", "Kometen-Schweif", "Comet Tail", 528.0, "deep_drops"),
    ("VENUS_ORBIT_639", "Venus-Orbit", "Venus Orbit", 639.0, "deep_sway"),
    ("LYRA_639", "Dunkle Äther-Harfe", "Dark Aether Harp", 639.0, "deep_pluck"),
    ("NEPTUN_741", "Neptun-Klarheit", "Neptune Clarity", 741.0, "cool_breath"),
    ("VAKUUM_STILLE_741", "Vakuum-Stille", "Vacuum Silence", 741.0, "deep_halo"),
    ("ORION_852", "Orion-Äther", "Orion Ether", 852.0, "deep_veil"),
    ("MONOLITH_852", "Monolith-Glocken", "Monolith Bells", 852.0, "deep_bells"),
    ("SINGULARITAET_963", "Kronen-Singularität", "Crown Singularity", 963.0, "deep_crown"),
    ("DEEP_VOID_963", "Samt-Vakuum", "Velvet Void", 963.0, "deep_void"),
    ("OM_ABYSS_136", "Om-Urklang", "Om Primordial", 136.1, "deep_cosmic"),
    ("GAIA_NACHT_125", "Schumann-Nacht", "Schumann Night", 125.28, "deep_gaia"),
    ("PHI_KOSMOS_414", "Goldener Kosmos", "Golden Cosmos", 414.2, "deep_phi"),
]

P = []
def add(**kw): P.append(kw)

# --- 1: Souveränität, Führung, Confidence & Weisheit ---
add(id="souveraenitaet", sphere="OBSIDIAN_NEBEL_174", db=-13.0,
    title="Souveränität & Unerschütterlichkeit", title_en="Sovereignty & Unshakeability",
    tag="SMR-Schild, stoische Ruhe, Präsenz", tag_en="SMR shield, stoic calm, presence",
    cat="SOVEREIGN",
    desc="Zwölf Minuten SMR-Schild, acht Minuten stoische Ruhe, fünf Minuten Präsenz. Für Momente, in denen nichts und niemand dich aus der Mitte bringt.",
    desc_en="Twelve minutes of SMR shield, eight minutes of stoic calm, five minutes of presence. For moments when nothing and no one pulls you out of the centre.",
    method="MONAURAL", wave="HARMONIC_WARM",
    phases=[("SMR-Schild","SMR shield",12,14,12.0,180,"S"),
            ("Stoische Ruhe","Stoic calm",8,12.0,9.5,180,"L"),
            ("Präsenz","Presence",5,9.5,13,180,"S")])
add(id="souveraene_fuehrung", sphere="EREBUS_SAMT_174", db=-14.0,
    title="Souveräne Führungskraft / Leadership-Allrounder", title_en="Sovereign Leadership / All-Rounder",
    tag="Überblick, Autorität, Entschluss", tag_en="Overview, authority, resolve",
    cat="LEADERSHIP",
    desc="Sieben Minuten Alpha-Überblick, acht Minuten klare Autorität, fünf Minuten Entschlusskraft. Der Allrounder vor jeder Führungsaufgabe.",
    desc_en="Seven minutes of alpha overview, eight minutes of clear authority, five minutes of resolve. The all-rounder before any leadership task.",
    method="ISOCHRONIC", wave="TRIANGLE",
    phases=[("Alpha-Überblick","Alpha overview",7,15,10.5,210,"S"),
            ("Klare Autorität","Clear authority",8,10.5,14.5,210,"L"),
            ("Entschlusskraft","Resolve",5,14.5,18,210,"L")])
add(id="confidence", sphere="EVENT_HORIZON_396", db=-14.0,
    title="Confidence & Selbstvertrauen", title_en="Confidence & Self-Trust",
    tag="Innere Sicherheit, Präsenz, Ausstrahlung", tag_en="Inner safety, presence, radiance",
    cat="SOVEREIGN",
    desc="Acht Minuten innere Sicherheit, acht Minuten kraftvolle Präsenz, vier Minuten Ausstrahlung. Zwanzig Minuten, die den Rücken aufrichten.",
    desc_en="Eight minutes of inner safety, eight minutes of powerful presence, four minutes of radiance. Twenty minutes that straighten the back.",
    method="BILATERAL_3D", wave="SOFT_SAW",
    phases=[("Innere Sicherheit","Inner safety",8,12,10.0,220,"S"),
            ("Kraftvolle Präsenz","Powerful presence",8,10.0,15,220,"L"),
            ("Ausstrahlung","Radiance",4,15,18,220,"L")])
add(id="resilienz", sphere="GAIA_NACHT_125", db=-13.0,
    title="Resilienz & Druck-Immunität", title_en="Resilience & Pressure Immunity",
    tag="SMR-Stabilität, Erdung, Tatkraft", tag_en="SMR stability, grounding, drive",
    cat="EQUILIBRIUM",
    desc="Vierzehn Minuten SMR-Stabilität, sechs Minuten Schumann-Erdung, fünf Minuten Tatkraft. Wenn der Druck steigt und du ruhig bleiben willst.",
    desc_en="Fourteen minutes of SMR stability, six minutes of Schumann grounding, five minutes of drive. For when pressure rises and you want to stay calm.",
    method="HYBRID", wave="SINE",
    phases=[("SMR-Stabilität","SMR stability",14,16,12.5,198,"S"),
            ("Schumann-Erdung","Schumann grounding",6,12.5,7.83,198,"L"),
            ("Tatkraft","Drive",5,7.83,13.5,198,"S")])
add(id="patience", sphere="OM_ABYSS_136", db=-12.0,
    title="Patience / Stoische Geduld", title_en="Patience / Stoic Patience",
    tag="Tiefe Gelassenheit, ruhige Wachheit", tag_en="Deep serenity, calm alertness",
    cat="DEPTH",
    desc="Achtzehn Minuten tiefe Gelassenheit, sieben Minuten ruhige Wachheit. Für das Wartenkönnen, das in einer lauten Welt selten geworden ist.",
    desc_en="Eighteen minutes of deep serenity, seven minutes of calm alertness. For the ability to wait, which has become rare in a loud world.",
    method="BINAURAL", wave="SINE",
    phases=[("Tiefe Gelassenheit","Deep serenity",18,13,8.8,174,"S"),
            ("Ruhige Wachheit","Calm alertness",7,8.8,10.5,174,"L")])
add(id="weisheit", sphere="ANDROMEDA_432", db=-13.0,
    title="Weisheit & Strategischer Weitblick", title_en="Wisdom & Strategic Foresight",
    tag="Perspektive, Synthese, Ruhe", tag_en="Perspective, synthesis, calm",
    cat="SOVEREIGN",
    desc="Achtzehn Minuten Tiefen-Perspektive, sieben Minuten Synthese-Klarheit, zehn Minuten Ruhe. Für Entscheidungen, die weit über den Tag hinausreichen.",
    desc_en="Eighteen minutes of deep perspective, seven minutes of synthesis clarity, ten minutes of calm. For decisions that reach far beyond the day.",
    method="BINAURAL", wave="HARMONIC_WARM",
    phases=[("Tiefen-Perspektive","Deep perspective",18,11,7.2,216,"S"),
            ("Synthese-Klarheit","Synthesis clarity",7,7.2,40,216,"L"),
            ("Ruhe","Calm",10,40,10,216,"S")])

# --- 2: Wissenschaft, Forschung, Produktivität & Flow ---
add(id="wissenschaft", sphere="NEPTUN_741", db=-15.0,
    title="Wissenschaftlichkeit & Empirische Präzision", title_en="Scientific Rigour & Empirical Precision",
    tag="Low-Beta-Logik, Verifikation", tag_en="Low beta logic, verification",
    cat="FOCUS",
    desc="Fünfundzwanzig Minuten Low-Beta-Logik, zehn Minuten Muster-Verifikation, fünf Minuten Ruhe. Für Arbeit, die Belege braucht statt Meinungen.",
    desc_en="Twenty-five minutes of low beta logic, ten minutes of pattern verification, five minutes of calm. For work that needs evidence rather than opinion.",
    method="ISOCHRONIC", wave="SINE",
    phases=[("Low-Beta-Logik","Low beta logic",25,12,15.5,240,"L"),
            ("Muster-Verifikation","Pattern verification",10,15.5,40,240,"L"),
            ("Ruhe","Calm",5,40,14,240,"S")])
add(id="forschung", sphere="HYPERRAUM_417", db=-14.0,
    title="Forschungsdrang & Entdeckergeist", title_en="Research Drive & Spirit of Discovery",
    tag="Neugier, Recherche, Durchbruch", tag_en="Curiosity, research, breakthrough",
    cat="LEARNING",
    desc="Zwölf Minuten Neugier-Theta, fünfzehn Minuten Recherche-Fokus, acht Minuten Durchbruch. Für das Offene, das noch niemand gesehen hat.",
    desc_en="Twelve minutes of curiosity theta, fifteen minutes of research focus, eight minutes of breakthrough. For the open question no one has seen yet.",
    method="HYBRID", wave="TRIANGLE",
    phases=[("Neugier-Theta","Curiosity theta",12,10,7.5,220,"S"),
            ("Recherche-Fokus","Research focus",15,7.5,18,220,"L"),
            ("Durchbruch","Breakthrough",8,18,40,220,"L")])
add(id="produktivitaet", sphere="VAKUUM_STILLE_741", db=-15.0,
    title="Produktivität & Deep Execution", title_en="Productivity & Deep Execution",
    tag="Beta-Tunnel, 35 Minuten", tag_en="Beta tunnel, 35 minutes",
    cat="FOCUS",
    desc="Fünfunddreißig Minuten Beta-Tunnel, zehn Minuten SMR-Ausklang. Kein Auf und Ab — nur ein ruhiger, tiefer Gang durch die Arbeit.",
    desc_en="Thirty-five minutes of beta tunnel, ten minutes of SMR wind-down. No ups and downs — just a calm, deep gear through the work.",
    method="ISOCHRONIC", wave="HARMONIC_WARM",
    phases=[("Beta-Tunnel","Beta tunnel",35,12,16.5,240,"L"),
            ("SMR-Ausklang","SMR wind-down",10,16.5,14,240,"S")])
add(id="universal_flow", sphere="PHI_KOSMOS_414", db=-13.0,
    title="Flow aller Art / Universal-Flow", title_en="Flow of All Kinds / Universal Flow",
    tag="Alpha-Theta-Kante, 35 Minuten", tag_en="Alpha-theta edge, 35 minutes",
    cat="FLOW",
    desc="Fünfunddreißig Minuten auf der Alpha-Theta-Kante, zehn Minuten Rückkehr. Für Leistung, die sich nicht anstrengt.",
    desc_en="Thirty-five minutes on the alpha-theta edge, ten minutes of return. For performance that does not strain.",
    method="BILATERAL_3D", wave="SINE",
    phases=[("Alpha-Theta-Kante","Alpha-theta edge",35,12,8.8,256,"S"),
            ("Rückkehr","Return",10,8.8,12.5,256,"S")])
add(id="minimalismus", sphere="DEEP_VOID_963", db=-14.0,
    title="Minimalismus & Geistige Klarheit", title_en="Minimalism & Mental Clarity",
    tag="Reiz-Reduktion, pure Stille", tag_en="Stimulus reduction, pure silence",
    cat="DEPTH",
    desc="Fünfzehn Minuten Reiz-Reduktion, zehn Minuten pure Stille. Wenn zu viel da ist und du weniger brauchst.",
    desc_en="Fifteen minutes of stimulus reduction, ten minutes of pure silence. For when there is too much and you need less.",
    method="BINAURAL", wave="SINE",
    phases=[("Reiz-Reduktion","Stimulus reduction",15,14,10.0,216,"S"),
            ("Pure Stille","Pure silence",10,10.0,7.83,216,"L")])
add(id="ordnung", sphere="KOMET_528", db=-15.0,
    title="Sauberkeit & Innere Ordnung", title_en="Clarity & Inner Order",
    tag="SMR-Struktur, Umsetzung", tag_en="SMR structure, execution",
    cat="FOCUS",
    desc="Achtzehn Minuten SMR-Struktur, sieben Minuten Umsetzungs-Klarheit. Für das Aufräumen, das im Kopf beginnt.",
    desc_en="Eighteen minutes of SMR structure, seven minutes of execution clarity. For the tidying that begins in the head.",
    method="ISOCHRONIC", wave="TRIANGLE",
    phases=[("SMR-Struktur","SMR structure",18,11,14.0,200,"L"),
            ("Umsetzungs-Klarheit","Execution clarity",7,14.0,16,200,"L")])

# --- 3: Wohlstand, Fortschritt, Stimmung & Liebesglück ---
add(id="wohlstand", sphere="HELIOS_NACHT_528", db=-13.0,
    title="Wohlstand & Fülle-Resonanz", title_en="Prosperity & Abundance Resonance",
    tag="Fülle öffnet, Umsetzung, Chancen", tag_en="Abundance opens, execution, chances",
    cat="SOVEREIGN",
    desc="Fünfzehn Minuten Fülle-Öffnung, zehn Minuten Umsetzungs-Fokus, fünf Minuten Chancen-Radar. Der klassische Aufbau für ein Vorhaben.",
    desc_en="Fifteen minutes of abundance opening, ten minutes of execution focus, five minutes of chance radar. The classic build for an undertaking.",
    method="HYBRID", wave="SINE",
    phases=[("Fülle-Öffnung","Abundance opening",15,10,7.83,264,"S"),
            ("Umsetzungs-Fokus","Execution focus",10,7.83,14,264,"L"),
            ("Chancen-Radar","Chance radar",5,14,40,264,"L")])
add(id="fortschritt", sphere="STERNENSTAUB_417", db=-14.0,
    title="Fortschritt & Wachstumsmindset", title_en="Progress & Growth Mindset",
    tag="SMR, Momentum, Upgrade", tag_en="SMR, momentum, upgrade",
    cat="ENERGY",
    desc="Zehn Minuten SMR, zwölf Minuten Momentum, acht Minuten Upgrade-Peak. Für den Sprung, der noch nicht da ist.",
    desc_en="Ten minutes of SMR, twelve minutes of momentum, eight minutes of upgrade peak. For the leap that has not happened yet.",
    method="HYBRID", wave="SOFT_SAW",
    phases=[("SMR","SMR",10,11,14,208.5,"L"),
            ("Momentum","Momentum",12,14,18,208.5,"L"),
            ("Upgrade-Peak","Upgrade peak",8,18,40,208.5,"L")])
add(id="superstimmung", sphere="NACHTNEBEL_396", db=-13.0,
    title="Superstimmung & Dopamin-Lift", title_en="Super Mood & Dopamine Lift",
    tag="Euphorie-Alpha, frische Energie", tag_en="Euphoric alpha, fresh energy",
    cat="MOOD",
    desc="Zehn Minuten Euphorie-Alpha, zehn Minuten frische Energie. Zwanzig Minuten, die einen Tag drehen.",
    desc_en="Ten minutes of euphoric alpha, ten minutes of fresh energy. Twenty minutes that turn a day.",
    method="BINAURAL", wave="SINE",
    phases=[("Euphorie-Alpha","Euphoric alpha",10,10,10.5,264,"L"),
            ("Frische Energie","Fresh energy",10,10.5,15,264,"L")])
add(id="glueckseligkeit", sphere="CHOR_DER_TIEFE_528", db=-13.0,
    title="Glückseligkeit / Bliss-Kohärenz", title_en="Bliss / Bliss Coherence",
    tag="Tiefe Bliss-Welle, 12 Minuten", tag_en="Deep bliss wave, 12 minutes",
    cat="MOOD",
    desc="Zwölf Minuten 7,83 Hz, zwölf Minuten tiefe Bliss-Welle, sechs Minuten Rückkehr. Für den Zustand, in dem nichts fehlt.",
    desc_en="Twelve minutes of 7.83 Hz, twelve minutes of deep bliss wave, six minutes of return. For the state in which nothing is missing.",
    method="BINAURAL", wave="HARMONIC_WARM",
    phases=[("Öffnung","Opening",12,10,7.83,264,"S"),
            ("Tiefe Bliss-Welle","Deep bliss wave",12,7.83,6.0,264,"L"),
            ("Rückkehr","Return",6,6.0,10,264,"S")])
add(id="vitalitaet", sphere="PULSAR_285", db=-14.0,
    title="Lust am Leben & Pure Vitalität", title_en="Joy of Life & Pure Vitality",
    tag="Lebensfreude, Tatendrang", tag_en="Joy of life, drive",
    cat="ENERGY",
    desc="Zehn Minuten Lebensfreude, zehn Minuten Tatendrang, fünf Minuten Ruhe. Für den Tag, der noch vor dir liegt.",
    desc_en="Ten minutes of joy of life, ten minutes of drive, five minutes of calm. For the day still ahead of you.",
    method="BILATERAL_3D", wave="SOFT_SAW",
    phases=[("Lebensfreude","Joy of life",10,10,12,216,"L"),
            ("Tatendrang","Drive",10,12,16,216,"L"),
            ("Ruhe","Calm",5,16,14,216,"S")])
add(id="liebesglueck", sphere="VENUS_ORBIT_639", db=-13.0,
    title="Liebesglück & Herz-Magnetismus", title_en="Love & Heart Magnetism",
    tag="Herz öffnet, tiefe Verbundenheit", tag_en="Heart opens, deep connection",
    cat="EQUILIBRIUM",
    desc="Fünfzehn Minuten Herz-Öffnung, fünfzehn Minuten tiefe Verbundenheit. Für Nähe, die nicht drängt.",
    desc_en="Fifteen minutes of heart opening, fifteen minutes of deep connection. For closeness that does not push.",
    method="BINAURAL", wave="HARMONIC_WARM",
    phases=[("Herz-Öffnung","Heart opening",15,11,10.0,319.5,"S"),
            ("Tiefe Verbundenheit","Deep connection",15,10.0,7.83,319.5,"L")])

# --- 4: Bio-Vitalität, Hormone, Meditation & Autosuggestion ---
add(id="testosteron", sphere="EREBUS_SAMT_174", db=-14.0,
    title="Testosteron-Vitalität & Antrieb", title_en="Vitality & Drive",
    tag="Beta-Aktivierung, High-Beta-Power", tag_en="Beta activation, high beta power",
    cat="ENERGY",
    desc="Acht Minuten Beta-Aktivierung, zwölf Minuten High-Beta-Power, fünf Minuten stabile Dominanz. Klar und antriebsstark.",
    desc_en="Eight minutes of beta activation, twelve minutes of high beta power, five minutes of stable dominance. Clear and driven.",
    method="ISOCHRONIC", wave="TRIANGLE",
    phases=[("Beta-Aktivierung","Beta activation",8,12,16,198,"L"),
            ("High-Beta-Power","High beta power",12,16,20,198,"L"),
            ("Stabile Dominanz","Stable dominance",5,20,14,198,"S")])
add(id="hgh_delta", sphere="OBSIDIAN_NEBEL_174", db=-10.0,
    title="Wachstumshormon-Tiefschlaf / HGH-Delta", title_en="Deep Sleep / HGH Delta",
    tag="Kein Aufwach-Ramp, 55 Minuten", tag_en="No wake ramp, 55 minutes",
    cat="SLEEP",
    desc="Fünf Minuten Alpha, zehn Minuten Theta, fünfzehn Minuten Delta, fünfundzwanzig Minuten Tief-Delta. Kein Aufwachen am Ende.",
    desc_en="Five minutes of alpha, ten minutes of theta, fifteen minutes of delta, twenty-five minutes of deep delta. No waking at the end.",
    method="BINAURAL", wave="SINE",
    phases=[("Alpha","Alpha",5,10,10,136.1,"L"),
            ("Theta","Theta",10,10,5.0,136.1,"S"),
            ("Delta","Delta",15,5.0,2.0,136.1,"L"),
            ("Tief-Delta","Deep delta",25,2.0,1.05,136.1,"L")])
add(id="tiefen_meditation", sphere="ORION_852", db=-12.0,
    title="Tiefen-Meditation & Kosmische Stille", title_en="Deep Meditation & Cosmic Silence",
    tag="Theta, Tief-Theta, Rückkehr", tag_en="Theta, deep theta, return",
    cat="DEPTH",
    desc="Fünfzehn Minuten Theta, zwanzig Minuten Tief-Theta, fünf Minuten Rückkehr. Für den Raum hinter den Gedanken.",
    desc_en="Fifteen minutes of theta, twenty minutes of deep theta, five minutes of return. For the space behind thoughts.",
    method="MONAURAL", wave="SINE",
    phases=[("Theta","Theta",15,10,6.0,136.1,"S"),
            ("Tief-Theta","Deep theta",20,6.0,4.0,136.1,"L"),
            ("Rückkehr","Return",5,4.0,8,136.1,"S")])
add(id="autosuggestion_v5", sphere="QUASAR_285", db=-12.0,
    title="Autosuggestion & Unterbewusstseins-Code", title_en="Autosuggestion & Subconscious Code",
    tag="Suggestibilität, Verankerung", tag_en="Suggestibility, anchoring",
    cat="DEPTH",
    desc="Zweiundzwanzig Minuten maximale Suggestibilität, acht Minuten Verankerung. Für die Arbeit mit dem eigenen Code.",
    desc_en="Twenty-two minutes of maximum suggestibility, eight minutes of anchoring. For work with your own code.",
    method="BINAURAL", wave="SINE",
    phases=[("Max. Suggestibilität","Max suggestibility",22,10,6.5,174,"S"),
            ("Verankerung","Anchoring",8,6.5,10,174,"S")])
add(id="kreativer_herz_flow", sphere="LYRA_639", db=-13.0,
    title="Kreativer Herz-Flow / Künstler-Trance", title_en="Creative Heart Flow / Artist Trance",
    tag="Alpha-Theta-Brücke, 32 Minuten", tag_en="Alpha-theta bridge, 32 minutes",
    cat="CREATIVITY",
    desc="Zweiunddreißig Minuten Alpha-Theta-Brücke, acht Minuten Rückkehr. Für das, was aus dem Herzen kommt.",
    desc_en="Thirty-two minutes of alpha-theta bridge, eight minutes of return. For what comes from the heart.",
    method="BILATERAL_3D", wave="HARMONIC_WARM",
    phases=[("Alpha-Theta-Brücke","Alpha-theta bridge",32,11,7.5,319.5,"S"),
            ("Rückkehr","Return",8,7.5,10.5,319.5,"S")])
add(id="kronen_meditation", sphere="SINGULARITAET_963", db=-13.0,
    title="Kronen-Meditation / Absolute Transzendenz", title_en="Crown Meditation / Absolute Transcendence",
    tag="Theta, Gamma, Stille", tag_en="Theta, gamma, silence",
    cat="DEPTH",
    desc="Achtzehn Minuten Theta, zwölf Minuten Gamma-Kohärenz, fünfzehn Minuten Stille. Der höchste Punkt der Reihe.",
    desc_en="Eighteen minutes of theta, twelve minutes of gamma coherence, fifteen minutes of silence. The highest point in the series.",
    method="HYBRID", wave="SINE",
    phases=[("Theta","Theta",18,10,5.5,240.75,"S"),
            ("Gamma-Kohärenz","Gamma coherence",12,5.5,40,240.75,"L"),
            ("Stille","Silence",15,40,3.5,240.75,"S")])

# --- 5: Manifestation, Verjüngung & Tiefen-Kognition ---
add(id="manifestation", sphere="HELIOS_NACHT_528", db=-13.0,
    title="Manifestation & Realitäts-Fokus", title_en="Manifestation & Reality Focus",
    tag="Anker, Visualisierung, Versiegelung", tag_en="Anchor, visualisation, sealing",
    cat="SOVEREIGN",
    desc="Zwölf Minuten Schumann-Anker, fünfzehn Minuten Theta-Visualisierung, acht Minuten Gamma-Versiegelung.",
    desc_en="Twelve minutes of Schumann anchor, fifteen minutes of theta visualisation, eight minutes of gamma sealing.",
    method="HYBRID", wave="SINE",
    phases=[("Schumann-Anker","Schumann anchor",12,10,7.83,264,"S"),
            ("Theta-Visualisierung","Theta visualisation",15,7.83,5.5,264,"L"),
            ("Gamma-Versiegelung","Gamma sealing",8,5.5,40,264,"L")])
add(id="materialisierung", sphere="EVENT_HORIZON_396", db=-13.0,
    title="Materialisierung & Umsetzungs-Kraft", title_en="Materialisation & Execution Power",
    tag="Bauplan, Verdichtung, Tatkraft", tag_en="Blueprint, densification, drive",
    cat="SOVEREIGN",
    desc="Vierzehn Minuten Bauplan-Theta, zehn Minuten SMR-Verdichtung, sechs Minuten Tatkraft. Vom Gedanken zur Sache.",
    desc_en="Fourteen minutes of blueprint theta, ten minutes of SMR densification, six minutes of drive. From thought to thing.",
    method="BILATERAL_3D", wave="SOFT_SAW",
    phases=[("Bauplan-Theta","Blueprint theta",14,11,6.3,208.5,"S"),
            ("SMR-Verdichtung","SMR densification",10,6.3,14,208.5,"L"),
            ("Tatkraft","Drive",6,14,18,208.5,"L")])
add(id="wunschverwirklichung", sphere="CHOR_DER_TIEFE_528", db=-13.0,
    title="Wunschverwirklichung & Ziel-Magnetismus", title_en="Wish Fulfilment & Goal Magnetism",
    tag="Brücke, Alpha-Vertrauen", tag_en="Bridge, alpha trust",
    cat="SOVEREIGN",
    desc="Achtzehn Minuten Unterbewusstseins-Brücke, zwölf Minuten Alpha-Vertrauen. Für das, was du wirklich willst.",
    desc_en="Eighteen minutes of subconscious bridge, twelve minutes of alpha trust. For what you really want.",
    method="BINAURAL", wave="HARMONIC_WARM",
    phases=[("Unterbewusstseins-Brücke","Subconscious bridge",18,10,6.8,216,"S"),
            ("Alpha-Vertrauen","Alpha trust",12,6.8,10.5,216,"L")])
add(id="zell_verjuengung", sphere="QUASAR_285", db=-11.0,
    title="Zell-Verjüngung & Regenerations-Code", title_en="Cell Rejuvenation & Regeneration Code",
    tag="Theta-Reset, Tiefen-Delta, Erwachen", tag_en="Theta reset, deep delta, awakening",
    cat="SLEEP",
    desc="Fünfzehn Minuten Theta-Reset, fünfundzwanzig Minuten Tiefen-Delta-Regeneration, fünf Minuten Vital-Erwachen.",
    desc_en="Fifteen minutes of theta reset, twenty-five minutes of deep delta regeneration, five minutes of vital awakening.",
    method="BINAURAL", wave="SINE",
    phases=[("Theta-Reset","Theta reset",15,10,4.5,142.5,"S"),
            ("Tiefen-Delta","Deep delta",25,4.5,1.8,142.5,"L"),
            ("Vital-Erwachen","Vital awakening",5,1.8,7.83,142.5,"S")])
add(id="eidetisches_gedaechtnis", sphere="VAKUUM_STILLE_741", db=-15.0,
    title="Fotographisches Gedächtnis / Eidetic Recall", title_en="Photographic Memory / Eidetic Recall",
    tag="Aufnahme, Speicherung, Abruf", tag_en="Intake, storage, recall",
    cat="LEARNING",
    desc="Vierzehn Minuten Hippocampus-Aufnahme, vierzehn Minuten visuelle Gamma-Speicherung, sieben Minuten Abruf-SMR.",
    desc_en="Fourteen minutes of hippocampal intake, fourteen minutes of visual gamma storage, seven minutes of recall SMR.",
    method="HYBRID", wave="SINE",
    phases=[("Hippocampus-Aufnahme","Hippocampal intake",14,11,7.83,256,"S"),
            ("Gamma-Speicherung","Gamma storage",14,7.83,40,256,"L"),
            ("Abruf-SMR","Recall SMR",7,40,13.5,256,"S")])
add(id="tiefen_durchdringung", sphere="ANDROMEDA_432", db=-14.0,
    title="Verstehen aller Art / Tiefen-Durchdringung", title_en="Understanding of All Kinds / Deep Comprehension",
    tag="Überblick, Koppelung, Aha", tag_en="Overview, coupling, aha",
    cat="COGNITION",
    desc="Zwölf Minuten Alpha-Überblick, vierzehn Minuten Tiefen-Koppelung, vierzehn Minuten Aha-Synthese.",
    desc_en="Twelve minutes of alpha overview, fourteen minutes of deep coupling, fourteen minutes of aha synthesis.",
    method="HYBRID", wave="HARMONIC_WARM",
    phases=[("Alpha-Überblick","Alpha overview",12,12,8.5,240,"S"),
            ("Tiefen-Koppelung","Deep coupling",14,8.5,6.0,240,"L"),
            ("Aha-Synthese","Aha synthesis",14,6.0,40,240,"L")])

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

def rs(s): return '"' + s.replace('\\','\\\\').replace('"','\\"') + '"'
def kt(s): return '"' + s.replace('\\','\\\\').replace('"','\\"').replace('$','\\$') + '"'

def rust_spheres():
    o = ["//! DIE 23 HARMONISCHEN SOLFEGGIO DARK SPACE DRONES (Vol. 5).",
         "//! AUS EINER QUELLE ERZEUGT (tools/gen_v5.py).",
         "", "#[derive(Clone, Copy, PartialEq, Eq, Debug)]",
         "pub enum DarkSpaceDroneV5 {"]
    for sid,*_ in SPHERES: o.append(f"    {sid},")
    o += ["}", "", "impl DarkSpaceDroneV5 {",
          "    pub const ALL: [DarkSpaceDroneV5; 23] = ["]
    for sid,*_ in SPHERES: o.append(f"        DarkSpaceDroneV5::{sid},")
    o += ["    ];", "", "    pub fn hz(self) -> f32 {", "        match self {"]
    for sid,_,_,hz,_ in SPHERES: o.append(f"            DarkSpaceDroneV5::{sid} => {hz}f32,")
    o += ["        }", "    }", "", "    pub fn topology(self) -> &'static str {", "        match self {"]
    for sid,_,_,_,t in SPHERES: o.append(f"            DarkSpaceDroneV5::{sid} => {rs(t)},")
    o += ["        }", "    }", "", "    pub fn name(self) -> &'static str {", "        match self {"]
    for sid,n,_,_,_ in SPHERES: o.append(f"            DarkSpaceDroneV5::{sid} => {rs(n)},")
    o += ["        }", "    }", "", "    pub fn name_en(self) -> &'static str {", "        match self {"]
    for sid,_,ne,_,_ in SPHERES: o.append(f"            DarkSpaceDroneV5::{sid} => {rs(ne)},")
    o += ["        }", "    }", "",
          "    pub fn label(self, english: bool) -> &'static str {",
          "        if english { self.name_en() } else { self.name() }",
          "    }", "}", ""]
    return "\n".join(o)

def rust_presets():
    o = ["//! DIE 30 ALLERGENIALSTEN MASTER-PRESETS (Vol. 5).",
         "//! AUS EINER QUELLE ERZEUGT (tools/gen_v5.py).",
         "", "use crate::model::{EntrainmentMode, FrequencyStage, ProgramCategory, RampCurve};",
         "use crate::spheres_v5_data::DarkSpaceDroneV5;", "",
         "pub struct MasterPresetV5 {",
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
         "    pub sphere: DarkSpaceDroneV5,",
         "    pub ambient_db: f32,",
         "    pub stages: Vec<FrequencyStage>,",
            "}", "",
         "impl MasterPresetV5 {",
         "    pub fn total_minutes(&self) -> u32 {",
         "        self.stages.iter().map(|s| s.minutes).sum()",
            "    }", "}", "",
         "pub fn master_presets_v5() -> Vec<MasterPresetV5> {", "    vec!["]
    for p in P:
        o.append("    MasterPresetV5 {")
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
        o.append(f"        sphere: DarkSpaceDroneV5::{p['sphere']},")
        o.append(f"        ambient_db: {p['db']}f32,")
        o.append("        stages: vec![")
        for (nm,nme,mins,st,en,c,cv) in p["phases"]:
            o.append(f"            FrequencyStage::new({rs(nm)}, {mins}, {st}f32, {en}f32, {c}f32, 0.5)")
            o.append(f"                .en({rs(nme)})"
                     + (".with_gamma()" if (en>=30.0 or st>=30.0) else "")
                     + f".curve(RampCurve::{RUST_CURVE[cv]}),")
        o.append("        ],")
        o.append("    },")
    o += ["    ]","}","",
          "pub struct BeatCarrier {","    pub beat_hz: f32,","    pub carrier_hz: f32,","}","",
          "pub fn evaluate_phase(p: &MasterPresetV5, elapsed_sec: f32) -> BeatCarrier {",
          "    let ph = &p.stages;",
          "    if elapsed_sec <= 0.0 {",
          "        let f = &ph[0];",
          "        return BeatCarrier { beat_hz: f.start_hz, carrier_hz: f.carrier_hz };",
          "    }",
          "    let mut acc = 0.0f32;",
          "    for s in ph.iter() {",
          "        let dur = s.minutes as f32 * 60.0;",
          "        if elapsed_sec < acc + dur {",
          "            let t = if dur <= 0.0 { 1.0 } else { (elapsed_sec - acc) / dur };",
          "            let k = s.ramp_curve.shape(t);",
          "            return BeatCarrier {",
          "                beat_hz: s.start_hz + (s.end_hz - s.start_hz) * k,",
          "                carrier_hz: s.carrier_hz,",
          "            };",
          "        }",
          "        acc += dur;",
          "    }",
          "    let l = &ph[ph.len() - 1];",
          "    BeatCarrier { beat_hz: l.end_hz, carrier_hz: l.carrier_hz }",
          "}",""]
    return "\n".join(o)

def kt_spheres():
    o = ["package com.example.audio","",
         "/** DIE 23 HARMONISCHEN SOLFEGGIO DARK SPACE DRONES (Vol. 5).",
         " *  AUS EINER QUELLE ERZEUGT (tools/gen_v5.py). */",
         "enum class DarkSpaceDroneV5(",
         "    val id: String,","    val displayName: String,",
         "    val displayNameEn: String,","    val hz: Float,",
         "    val topology: String",") {"]
    for sid,n,ne,hz,t in SPHERES:
        o.append(f"    {sid}({kt(sid)}, {kt(n)}, {kt(ne)}, {hz}f, {kt(t)}),")
    o += ["    ;","",
          "    fun label(useEnglish: Boolean): String = if (useEnglish) displayNameEn else displayName","",
          "    companion object {",
          "        val ALL: List<DarkSpaceDroneV5> = entries.toList()","",
          "        fun fromId(id: String): DarkSpaceDroneV5? =",
          "            ALL.firstOrNull { it.id == id || it.name == id }",
          "    }","}",""]
    return "\n".join(o)

def kt_presets():
    o = ["package com.example.audio","","import com.example.model.Lang",
         "import com.example.model.ProgramCategory","",
         "/** DIE 30 ALLERGENIALSTEN MASTER-PRESETS (Vol. 5). */",
         "object PresetsV5Data {","",
         "    data class MasterPresetV5(",
         "        val id: String,","        val title: String,",
         "        val titleEn: String,","        val tagline: String,",
         "        val taglineEn: String,","        val category: ProgramCategory,",
         "        val description: String,","        val descriptionEn: String,",
         "        val method: EntrainmentMethodV2,","        val carrierHz: Float,",
         "        val sphere: DarkSpaceDroneV5,","        val ambientDb: Float,",
         "        val phases: List<PresetPhase>","    ) {",
         "        val totalMinutes: Float get() = phases.sumOf { it.durationMinutes.toDouble() }.toFloat()",
         "        val totalSeconds: Float get() = totalMinutes * 60f","",
         "        fun title(lang: Lang): String = if (lang.isEnglish) titleEn else title",
         "        fun tagline(lang: Lang): String = if (lang.isEnglish) taglineEn else tagline",
         "        fun description(lang: Lang): String = if (lang.isEnglish) descriptionEn else description","",
         "        fun phaseIndexAt(elapsedSec: Float): Int {",
         "            if (elapsedSec <= 0f) return 0",
         "            var acc = 0f",
         "            for (i in phases.indices) {",
         "                acc += phases[i].durationSeconds",
         "                if (elapsedSec < acc) return i",
           "            }",
         "            return phases.size - 1",
         "        }","",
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
         "            val l = phases.last()",
         "            return BeatCarrier(l.endBeatHz, l.carrierHz)",
         "        }","",
         "        fun beatAt(e: Float): Float = evaluatePhase(e).beatHz",
         "        fun carrierAt(e: Float): Float = evaluatePhase(e).carrierHz",
         "        fun remainingSec(e: Float): Float = (totalSeconds - e).coerceAtLeast(0f)",
         "        fun progress(e: Float): Float =",
         "            if (totalSeconds <= 0f) 1f else (e / totalSeconds).coerceIn(0f, 1f)",
         "    }","",
         "    private fun p(name: String, nameEn: String, min: Float, start: Float,",
         "                  end: Float, carrier: Float, curve: RampCurveV2) =",
         "        PresetPhase(name, min, start, end, carrier, curve)","",
         "    val ALL: List<MasterPresetV5> = listOf("]
    for p in P:
        o.append("        MasterPresetV5(")
        for k,v in [("id",p['id']),("title",p['title']),("titleEn",p['title_en']),
                    ("tagline",p['tag']),("taglineEn",p['tag_en'])]:
            o.append(f"            {k} = {kt(v)},")
        o.append(f"            category = ProgramCategory.{p['cat']},")
        o.append(f"            description = {kt(p['desc'])},")
        o.append(f"            descriptionEn = {kt(p['desc_en'])},")
        o.append(f"            method = EntrainmentMethodV2.{p['method']},")
        o.append(f"            carrierHz = {p['phases'][0][5]}f,")
        o.append(f"            sphere = DarkSpaceDroneV5.{p['sphere']},")
        o.append(f"            ambientDb = {p['db']}f,")
        o.append("            phases = listOf(")
        for (nm,nme,mins,st,en,c,cv) in p["phases"]:
            o.append(f"                p({kt(nm)}, {kt(nme)}, {mins}f, {st}f, {en}f, {c}f,")
            o.append(f"                    RampCurveV2.{CURVE[cv]}),")
        o.append("            )")
        o.append("        ),")
    o += ["    )","","    fun byId(id: String): MasterPresetV5? = ALL.firstOrNull { it.id == id }",
          "}",""]
    return "\n".join(o)

RUST_TESTS = r'''
#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn genau_30_presets() {
        assert_eq!(master_presets_v5().len(), 30);
    }

    #[test]
    fn alle_phasen_summen() {
        for p in master_presets_v5() {
            let s: u32 = p.stages.iter().map(|x| x.minutes).sum();
            assert_eq!(s, p.total_minutes(), "{}: Phasensumme", p.id);
            assert!(s > 0);
        }
    }

    #[test]
    fn evaluate_phase_drei_zeitpunkte() {
        for p in master_presets_v5() {
            let t = p.total_minutes() as f32 * 60.0;
            let a = evaluate_phase(&p, 0.0);
            let b = evaluate_phase(&p, t * 0.5);
            let c = evaluate_phase(&p, t);
            for v in [a.beat_hz, a.carrier_hz, b.beat_hz, b.carrier_hz, c.beat_hz, c.carrier_hz] {
                assert!(v.is_finite(), "{}: NaN", p.id);
                assert!(v > 0.0, "{}: {v} <= 0", p.id);
            }
            assert!((a.beat_hz - p.stages[0].start_hz).abs() < 1e-3);
            let l = p.stages.last().unwrap();
            assert!((c.beat_hz - l.end_hz).abs() < 1e-3);
        }
    }

    #[test]
    fn drones_gekoppelt_und_vollstaendig() {
        // Die Missionsvorgabe koppelt 22 der 23 Drones an ein Preset;
        // MONOLITH_852 ist in der Bibliothek vorhanden, aber keinem Preset
        // zugeordnet. Der Test sichert beides: die Kopplung der 22 UND die
        // Vollstaendigkeit der Bibliothek (23).
        let mut u: Vec<&str> = master_presets_v5().iter().map(|p| p.sphere.topology()).collect();
        u.sort_unstable();
        u.dedup();
        assert_eq!(u.len(), 22, "nur {} Topologien gekoppelt", u.len());
        assert_eq!(DarkSpaceDroneV5::ALL.len(), 23, "Bibliothek unvollstaendig");
    }

    #[test]
    fn taglines_kurz() {
        for p in master_presets_v5() {
            assert!(p.tagline.len() <= 60, "{}", p.id);
            assert!(p.tagline_en.len() <= 60, "{}", p.id);
        }
    }
}
'''

def main():
    os.makedirs(RUST_DIR, exist_ok=True); os.makedirs(KT_DIR, exist_ok=True)
    rp = os.path.join(RUST_DIR, "presets_v5_data.rs")
    files = {
        os.path.join(RUST_DIR,"spheres_v5_data.rs"): rust_spheres(),
        rp: rust_presets().rstrip() + "\n" + RUST_TESTS,
        os.path.join(KT_DIR,"SpheresV5Data.kt"): kt_spheres(),
        os.path.join(KT_DIR,"PresetsV5Data.kt"): kt_presets(),
    }
    for path, text in files.items():
        open(path,"w",encoding="utf-8",newline="\n").write(text)
        print(f"   {len(text):7d} B  {path}")
    bad=[]
    for p in P:
        if len(p["tag"])>60: bad.append(f"{p['id']}:{len(p['tag'])}")
        if len(p["tag_en"])>60: bad.append(f"{p['id']}:{len(p['tag_en'])}")
        if p["cat"] not in RUST_CAT: bad.append(f"{p['id']}:{p['cat']}")
    print(f"\n   Drones: {len(SPHERES)}  Presets: {len(P)}")
    print(f"   Selbstpruefung: {'OK' if not bad else bad}")

if __name__ == "__main__":
    main()