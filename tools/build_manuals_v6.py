#!/usr/bin/env python3
"""
Modular Vol. 6 ("Göttlich" / "Divine") Manual Generator for NeuroWave Studio.

Reads the single-source Vol. 6 sphere and preset tables directly from tools/gen_v6.py
and generates:
  1. Modular Markdown/HTML chapters (100% synced with code):
     - docs/chapters_de/10_goettliche_sphaeren.md
     - docs/chapters_de/11_goettliche_presets.md
     - docs/chapters_en/10_divine_spheres.md
     - docs/chapters_en/11_divine_presets.md
  2. Standalone Golden Codex Edition HTML manuals (print-ready A4 dark-obsidian + Imperial Gold #F5C97B):
     - docs/NeuroWave-Handbuch-Vol6-Goettlich.html
     - docs/NeuroWave-Manual-Vol6-Divine-EN.html
  3. Minimal-invasive integration of Vol. 6 Imperial Gold CSS & Golden Codex appendix into:
     - docs/NeuroWave-Handbuch.html
     - docs/NeuroWave-Manual-EN.html
     (strictly preserving existing CSS blocks and all Vol. 1-5 pages).
"""

import html
import importlib.util
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
CH_DE = DOCS / "chapters_de"
CH_EN = DOCS / "chapters_en"

# Load single-source tables from tools/gen_v6.py
spec = importlib.util.spec_from_file_location("gen_v6", ROOT / "tools" / "gen_v6.py")
gen_v6 = importlib.util.module_from_spec(spec)
spec.loader.exec_module(gen_v6)

SPHERES = [
    {
        "enum": s[0],
        "pillar": s[1],
        "hz": s[2],
        "label_de": s[3],
        "label_en": s[4],
        "topology": s[5],
        "char_de": s[6],
        "char_en": s[7],
    }
    for s in gen_v6.SPHERES
]
PRESETS = [
    {
        **p,
        "stages": [
            {
                "label_de": st[0],
                "label_en": st[1],
                "min": st[2],
                "start": st[3],
                "end": st[4],
                "carrier": st[5],
            }
            for st in p["stages"]
        ],
    }
    for p in gen_v6.PRESETS
]
SPHERE_BY_ENUM = {s["enum"]: (idx + 1, s) for idx, s in enumerate(SPHERES)}

PILLAR_META_DE = {
    1: ("Säule I", "Allwissenheit &amp; Hyper-Kognition", "Reine Naturton-Klarheit für strategischen Weitblick, 40-Hz-Gamma-Synthese und kristalline Logik."),
    2: ("Säule II", "Eiserne Souveränität &amp; Stoische Bastion", "Monumentale Sub-Fundamente und unerschütterliche Präsenz für absolute Selbstbeherrschung."),
    3: ("Säule III", "Göttliches Charisma &amp; Imperiale Präsenz", "Warme Dur-Add9-Teppiche, heilige Vokal-Formanten und magnetische Ausstrahlung ohne Druck."),
    4: ("Säule IV", "Realitäts-Architektur &amp; Schöpferkraft", "Kathedraler Licht-Shimmer, Phi-Verhältnisse und prozedurale Äther-Harfen für tiefe Manifestation."),
    5: ("Säule V", "Biologische Unsterblichkeit &amp; Zell-Erneuerung", "Schumann-Harmonische, 285-Hz-Zell-Nektar und samtiger Tiefschlaf-Kokon unter 450 Hz."),
    6: ("Säule VI", "Transzendenz, Hermetik &amp; Kosmische Achse", "963-Hz-Kronen-Singularität, tibetische Klangschalen und die 136,1-Hz-Epsilon-Achse."),
}

PILLAR_META_EN = {
    1: ("Pillar I", "Omniscience &amp; Hyper-Cognition", "Pure just-intonation lucidity for strategic foresight, 40 Hz gamma synthesis, and crystalline logic."),
    2: ("Pillar II", "Iron Sovereignty &amp; Stoic Bastion", "Monumental sub-foundations and unshakable presence forged for absolute self-command."),
    3: ("Pillar III", "Divine Charisma &amp; Imperial Presence", "Warm major-add9 tapestries, sacred vocal formants, and magnetic presence without effort."),
    4: ("Pillar IV", "Reality Architecture &amp; Creative Command", "Cathedral light shimmer, golden-ratio harmonics, and procedural aether harps for deep creation."),
    5: ("Pillar V", "Biological Immortality &amp; Cellular Renewal", "Schumann harmonics, 285 Hz cellular nectar, and velvet deep-sleep cocoons below 450 Hz."),
    6: ("Pillar VI", "Transcendence, Hermetics &amp; Cosmic Axis", "963 Hz crown singularity, modal Tibetan bowls, and the 136.1 Hz epsilon axis."),
}

METHOD_DE = {
    "Binaural": "Binaural",
    "Isochronic": "Isochron",
    "Monaural": "Monaural",
    "Bilateral": "Bilateral 3D",
    "Bilateral3D": "Bilateral 3D",
    "Hybrid": "Hybrid",
}
METHOD_EN = {
    "Binaural": "Binaural",
    "Isochronic": "Isochronic",
    "Monaural": "Monaural",
    "Bilateral": "Bilateral 3D",
    "Bilateral3D": "Bilateral 3D",
    "Hybrid": "Hybrid",
}

VOL6_CSS_ADDON = """
/* === VOL. 6 IMPERIAL GOLD EXTENSION (MINIMAL-INVASIVE) === */
:root{--gold:#F5C97B;--gold-soft:rgba(245,201,123,.14);--gold-border:rgba(245,201,123,.42)}
.kicker-gold{color:var(--gold)!important}
.gold-text{color:var(--gold)}
.card-gold{border-color:var(--gold-border)!important;background:linear-gradient(160deg,rgba(245,201,123,.06),rgba(13,20,34,.95))!important}
.callout.gold{border-left:3px solid var(--gold);background:var(--gold-soft)}
.callout.gold strong{color:var(--gold)}
.badge-gold{border-color:var(--gold-border)!important;color:var(--gold)!important;background:var(--gold-soft)!important}
.sheet.vol6-sheet .phead .brand{color:var(--gold)}
.sheet.vol6-sheet h2{border-bottom:1px solid var(--gold-border);padding-bottom:.25em}
.pillar-banner{margin:1em 0 .55em;padding:.55em .85em;border-left:3px solid var(--gold);background:rgba(245,201,123,.08);border-radius:0 8px 8px 0}
.pillar-banner .pb-k{font-size:7.6pt;letter-spacing:.16em;text-transform:uppercase;color:var(--gold);font-weight:700;display:block}
.pillar-banner .pb-t{font-size:11pt;font-weight:700;color:#fff;margin:.1em 0}
.pillar-banner .pb-d{font-size:8.5pt;color:#c9d8ee;margin:0}
.sphere-item{margin:.42em 0;padding:.45em .65em;border-radius:8px;background:rgba(255,255,255,.025);border:1px solid rgba(245,201,123,.16);break-inside:avoid}
.sphere-item .si-h{display:flex;justify-content:space-between;align-items:baseline;gap:.6em}
.sphere-item .si-n{font-weight:700;color:#fff;font-size:9.1pt}
.sphere-item .si-hz{font-family:Consolas,monospace;font-size:8.2pt;color:var(--gold);font-weight:700}
.sphere-item .si-d{font-size:8.4pt;color:#c9d8ee;margin:.2em 0 0;line-height:1.42}
.sphere-item .si-top{font-family:Consolas,monospace;font-size:7.3pt;color:#8ba0bc;margin-top:.18em}
"""


def fmt_hz(val: float, de: bool) -> str:
    s = f"{val:g}"
    return s.replace(".", ",") if de else s


def fmt_stage_summary(stages, de: bool) -> str:
    parts = []
    for st in stages:
        s_hz = fmt_hz(st["start"], de)
        e_hz = fmt_hz(st["end"], de)
        rng = f"{s_hz}→{e_hz}" if abs(st["start"] - st["end"]) >= 0.05 else s_hz
        parts.append(f"{st['min']}m:{rng}Hz")
    return " · ".join(parts)


def build_spheres_chapter(de: bool) -> str:
    meta = PILLAR_META_DE if de else PILLAR_META_EN
    lines = []
    if de:
        lines.append('<span class="kicker kicker-gold">Kapitel 10 · Vol. 6 — Die 36 Göttlichen Klangsphären</span>')
        lines.append("<h2>Das Kompendium der 36 Göttlichen Klangsphären</h2>")
        lines.append(
            '<p class="lead">Sechsunddreißig akustische Heiligtümer in reiner Naturton-Stimmung — jede Sphäre mit eigener, unverwechselbarer DSP-Topologie, 1:1 gepaart mit ihrem Göttlichen Meister-Programm und frei kombinierbar im Mixer.</p>'
        )
    else:
        lines.append('<span class="kicker kicker-gold">Chapter 10 · Vol. 6 — The 36 Divine Sound Spheres</span>')
        lines.append("<h2>Compendium of the 36 Divine Sound Spheres</h2>")
        lines.append(
            '<p class="lead">Thirty-six acoustic sanctuaries sculpted in pure just intonation — each sphere bearing its own unmistakable DSP topology, paired 1:1 with its Divine master program and freely selectable in the Mixer.</p>'
        )

    for pillar in range(1, 7):
        pk, pt, pd = meta[pillar]
        lines.append(
            f'<div class="pillar-banner"><span class="pb-k">{pk}</span><div class="pb-t">{pt}</div><p class="pb-d">{pd}</p></div>'
        )
        for idx, sp in enumerate(SPHERES, start=1):
            if sp["pillar"] != pillar:
                continue
            label = html.escape(sp["label_de"] if de else sp["label_en"])
            char = html.escape(sp["char_de"] if de else sp["char_en"])
            hz = fmt_hz(sp["hz"], de)
            topo = html.escape(sp["topology"])
            lines.append(
                f'<div class="sphere-item"><div class="si-h"><span class="si-n">{idx:02d}. {label}</span>'
                f'<span class="si-hz">{hz} Hz</span></div>'
                f'<p class="si-d">{char}</p>'
                f'<div class="si-top">DSP: {topo} · 48 kHz Zero-Alloc · -3 dB @ 250 Hz Headroom</div></div>'
            )

    end = "— Ende von Kapitel 10 · 36 Göttliche Klangsphären —" if de else "— End of Chapter 10 · 36 Divine Sound Spheres —"
    lines.append(f'<div class="endline">{end}</div>')
    return "\n".join(lines) + "\n"


def build_presets_chapter(de: bool) -> str:
    meta = PILLAR_META_DE if de else PILLAR_META_EN
    m_map = METHOD_DE if de else METHOD_EN
    lines = []
    if de:
        lines.append('<span class="kicker kicker-gold">Kapitel 11 · Vol. 6 — Kategorie „Göttlich“</span>')
        lines.append("<h2>Der Goldene Kanon der 36 Göttlichen Programme</h2>")
        lines.append(
            '<p class="lead">Sechsunddreißig mehrphasige Meister-Programme (106 Phasen insgesamt) mit SmoothStep-Frequenzrampen, verankert in der Kategorie <em>„Göttlich“</em> (#F5C97B). Jedes Programm aktiviert automatisch seine 1:1 gekoppelte Göttliche Klangsphäre.</p>'
        )
        th = "<tr><th>#</th><th>Programm &amp; Kurzwirkung</th><th>Min</th><th>Modus</th><th>Phasenverlauf (Hz)</th><th>Sphäre (1:1)</th></tr>"
    else:
        lines.append('<span class="kicker kicker-gold">Chapter 11 · Vol. 6 — Category “Divine”</span>')
        lines.append("<h2>The Golden Canon of 36 Divine Programs</h2>")
        lines.append(
            '<p class="lead">Thirty-six multi-phase master programs (106 stages total) driven by SmoothStep frequency ramps inside the <em>“Divine”</em> (#F5C97B) category. Each program automatically engages its 1:1 paired Divine Sound Sphere.</p>'
        )
        th = "<tr><th>#</th><th>Program &amp; Tagline</th><th>Min</th><th>Mode</th><th>Phase Trajectory (Hz)</th><th>Sphere (1:1)</th></tr>"

    for pillar in range(1, 7):
        pk, pt, pd = meta[pillar]
        lines.append(
            f'<div class="pillar-banner"><span class="pb-k">{pk}</span><div class="pb-t">{pt}</div><p class="pb-d">{pd}</p></div>'
        )
        lines.append(f'<table class="data"><thead>{th}</thead><tbody>')
        for idx, p in enumerate(PRESETS, start=1):
            if p["pillar"] != pillar:
                continue
            title = html.escape(p["title_de"] if de else p["title_en"])
            tag = html.escape(p["tag_de"] if de else p["tag_en"])
            total_min = sum(st["min"] for st in p["stages"])
            method = html.escape(m_map[p["method"]])
            traj = html.escape(fmt_stage_summary(p["stages"], de))
            sp_num, sp = SPHERE_BY_ENUM[p["sphere"]]
            sp_label = html.escape(sp["label_de"] if de else sp["label_en"])
            lines.append(
                f'<tr><td class="mono gold-text">{idx:02d}</td>'
                f'<td><b>{title}</b><br><span class="muted small">{tag}</span></td>'
                f'<td class="mono">{total_min}</td>'
                f'<td>{method}</td>'
                f'<td class="mono small">{traj}</td>'
                f'<td class="small">#{sp_num:02d} {sp_label}</td></tr>'
            )
        lines.append("</tbody></table>")

    end = "— Ende von Kapitel 11 · 36 Göttliche Programme (106 Phasen) —" if de else "— End of Chapter 11 · 36 Divine Programs (106 Stages) —"
    lines.append(f'<div class="endline">{end}</div>')
    return "\n".join(lines) + "\n"


def extract_base_css(html_path: Path) -> str:
    text = html_path.read_text(encoding="utf-8")
    start = text.index("<style>")
    end = text.index("</style>") + len("</style>")
    style_block = text[start:end]
    if "VOL. 6 IMPERIAL GOLD EXTENSION" not in style_block:
        style_block = style_block.replace("</style>", VOL6_CSS_ADDON + "\n</style>")
    return style_block


def wrap_sheet(header_sec: str, body_html: str, foot_left: str, foot_ver: str, page_no: int) -> str:
    return (
        '<section class="sheet doc vol6-sheet">\n'
        f'  <div class="phead"><span class="brand">◆ NEUROWAVE STUDIO · VOL. 6</span><span class="ph-sec">{header_sec}</span></div>\n'
        f'  <div class="pbody">\n{body_html}\n  </div>\n'
        f'  <div class="pfoot"><span>{foot_left}</span><span>{foot_ver}</span><span class="pg">{page_no}</span></div>\n'
        "</section>"
    )


def build_vol6_sheets(de: bool, start_page: int) -> tuple[list[str], int]:
    """Builds paginated A4 sheets for all 4 Vol. 6 chapters (9..12)."""
    foot_left = "Goldener Codex · Vol. 6 „Göttlich“" if de else "Golden Codex · Vol. 6 “Divine”"
    foot_ver = "Vol. 6 · 189 Programme" if de else "Vol. 6 · 189 Programs"
    meta = PILLAR_META_DE if de else PILLAR_META_EN
    m_map = METHOD_DE if de else METHOD_EN

    sheets = []
    pg = start_page

    # Chapter 9: Prologue
    ch9 = (CH_DE / "09_goettlich_prolog.md" if de else CH_EN / "09_divine_prologue.md").read_text(encoding="utf-8")
    sheets.append(wrap_sheet("Vol. 6 · Prolog" if de else "Vol. 6 · Prologue", ch9, foot_left, foot_ver, pg))
    pg += 1

    # Chapter 10: 36 Spheres (2 Pillars = 12 spheres per A4 page -> 3 crisp pages)
    for pair_idx, pair in enumerate([(1, 2), (3, 4), (5, 6)], start=1):
        parts = []
        if pair_idx == 1:
            parts.append(
                '<span class="kicker kicker-gold">Kapitel 10 · Die 36 Göttlichen Klangsphären</span>'
                "<h2>Kompendium der 36 Göttlichen Klangsphären (Säulen I–II)</h2>"
                if de
                else '<span class="kicker kicker-gold">Chapter 10 · The 36 Divine Sound Spheres</span>'
                "<h2>Compendium of the 36 Divine Sound Spheres (Pillars I–II)</h2>"
            )
        else:
            roman = "III–IV" if pair_idx == 2 else "V–VI"
            parts.append(
                f'<span class="kicker kicker-gold">Kapitel 10 · Fortsetzung</span>'
                f"<h2>Die Göttlichen Klangsphären (Säulen {roman})</h2>"
                if de
                else f'<span class="kicker kicker-gold">Chapter 10 · Continued</span>'
                f"<h2>The Divine Sound Spheres (Pillars {roman})</h2>"
            )
        for pillar in pair:
            pk, pt, pd = meta[pillar]
            parts.append(
                f'<div class="pillar-banner"><span class="pb-k">{pk}</span><div class="pb-t">{pt}</div><p class="pb-d">{pd}</p></div>'
            )
            for idx, sp in enumerate(SPHERES, start=1):
                if sp["pillar"] != pillar:
                    continue
                label = html.escape(sp["label_de"] if de else sp["label_en"])
                char = html.escape(sp["char_de"] if de else sp["char_en"])
                hz = fmt_hz(sp["hz"], de)
                parts.append(
                    f'<div class="sphere-item"><div class="si-h"><span class="si-n">{idx:02d}. {label}</span>'
                    f'<span class="si-hz">{hz} Hz</span></div><p class="si-d">{char}</p></div>'
                )
        sheets.append(
            wrap_sheet(
                "36 Göttliche Klangsphären" if de else "36 Divine Sound Spheres",
                "\n".join(parts),
                foot_left,
                foot_ver,
                pg,
            )
        )
        pg += 1

    # Chapter 11: 36 Presets (2 Pillars = 12 presets per A4 page -> 3 crisp pages)
    th = (
        "<tr><th>#</th><th>Programm</th><th>Min</th><th>Modus</th><th>Phasen (Hz)</th><th>Sphäre</th></tr>"
        if de
        else "<tr><th>#</th><th>Program</th><th>Min</th><th>Mode</th><th>Phases (Hz)</th><th>Sphere</th></tr>"
    )
    for pair_idx, pair in enumerate([(1, 2), (3, 4), (5, 6)], start=1):
        roman = ("I–II", "III–IV", "V–VI")[pair_idx - 1]
        parts = [
            f'<span class="kicker kicker-gold">Kapitel 11 · Kategorie „Göttlich“</span>'
            f"<h2>Die 36 Göttlichen Programme (Säulen {roman})</h2>"
            if de
            else f'<span class="kicker kicker-gold">Chapter 11 · Category “Divine”</span>'
            f"<h2>The 36 Divine Programs (Pillars {roman})</h2>"
        ]
        for pillar in pair:
            pk, pt, pd = meta[pillar]
            parts.append(
                f'<div class="pillar-banner"><span class="pb-k">{pk}</span><div class="pb-t">{pt}</div></div>'
            )
            parts.append(f'<table class="data"><thead>{th}</thead><tbody>')
            for idx, p in enumerate(PRESETS, start=1):
                if p["pillar"] != pillar:
                    continue
                title = html.escape(p["title_de"] if de else p["title_en"])
                tag = html.escape(p["tag_de"] if de else p["tag_en"])
                total_min = sum(st["min"] for st in p["stages"])
                method = html.escape(m_map[p["method"]])
                traj = html.escape(fmt_stage_summary(p["stages"], de))
                sp_num, sp = SPHERE_BY_ENUM[p["sphere"]]
                sp_label = html.escape(sp["label_de"] if de else sp["label_en"])
                parts.append(
                    f'<tr><td class="mono gold-text">{idx:02d}</td>'
                    f'<td><b>{title}</b><br><span class="muted small">{tag}</span></td>'
                    f'<td class="mono">{total_min}</td>'
                    f'<td>{method}</td>'
                    f'<td class="mono small">{traj}</td>'
                    f'<td class="small">#{sp_num:02d} {sp_label}</td></tr>'
                )
            parts.append("</tbody></table>")
        sheets.append(
            wrap_sheet(
                "36 Göttliche Programme" if de else "36 Divine Programs",
                "\n".join(parts),
                foot_left,
                foot_ver,
                pg,
            )
        )
        pg += 1

    # Chapter 12: Rituals & Consecration
    ch12 = (
        CH_DE / "12_goettliche_rituale_weihe.md" if de else CH_EN / "12_divine_rituals_consecration.md"
    ).read_text(encoding="utf-8")
    sheets.append(
        wrap_sheet(
            "Rituale &amp; Das Goldene Siegel" if de else "Rituals &amp; The Golden Seal",
            ch12,
            foot_left,
            foot_ver,
            pg,
        )
    )
    pg += 1
    return sheets, pg


def build_standalone_codex(de: bool, base_css: str) -> str:
    lang = "de" if de else "en"
    title = (
        "NeuroWave Studio — Vol. 6 „Göttlich“ · Der Goldene Codex"
        if de
        else "NeuroWave Studio — Vol. 6 “Divine” · The Golden Codex"
    )
    kicker = (
        "Vol. 6 · Divine Sovereign Edition · Der Goldene Codex"
        if de
        else "Vol. 6 · Divine Sovereign Edition · The Golden Codex"
    )
    sub = (
        "Sechsunddreißig reine Naturton-Klangsphären (DivineSphereEngineV6), sechsunddreißig mehrphasige Meister-Programme in sechs hermetischen Säulen — 100 % Parität zwischen Rust und Android."
        if de
        else "Thirty-six pure just-intonation sound spheres (DivineSphereEngineV6) and thirty-six multi-phase master programs across six hermetic pillars — 100% parity between Rust and Android."
    )
    badges = (
        [
            "189 Programme gesamt",
            "36 Göttliche Programme",
            "36 Göttliche Sphären",
            "48 kHz Zero-Alloc DSP",
            "Rust &amp; Android Parität",
        ]
        if de
        else [
            "189 Total Programs",
            "36 Divine Programs",
            "36 Divine Spheres",
            "48 kHz Zero-Alloc DSP",
            "Rust &amp; Android Parity",
        ]
    )
    badge_html = "".join(f'<span class="cbadge badge-gold">{b}</span>' for b in badges)
    cover = (
        '<section class="sheet cover">\n'
        '  <div class="cover-glow" style="background:radial-gradient(circle at 78% 18%,rgba(245,201,123,.26),transparent 46%),radial-gradient(circle at 20% 85%,rgba(169,112,255,.18),transparent 48%)"></div>\n'
        '  <div class="cover-inner">\n'
        f'    <div class="cover-top"><span class="dotline" style="color:var(--gold)">◆ ◆ ◆</span><span class="cover-kicker">{kicker}</span></div>\n'
        '    <h1 class="cover-title" style="background:linear-gradient(120deg,#FFF8E7 15%,#F5C97B 55%,#A970FF);-webkit-background-clip:text;background-clip:text;-webkit-text-fill-color:transparent">NEUROWAVE<br>VOL. 6</h1>\n'
        f'    <p class="cover-sub">{sub}</p>\n'
        f'    <div class="cover-badges">{badge_html}</div>\n'
        '    <div class="cover-foot">\n'
        '      <div class="cover-meta">\n'
        f'        <div><span class="mkey">{"Edition" if not de else "Ausgabe"}</span><span class="mval">{"Vol. 6 — Divine Sovereign" if not de else "Vol. 6 — Göttlich (Sovereign)"}</span></div>\n'
        f'        <div><span class="mkey">{"Library" if not de else "Bibliothek"}</span><span class="mval">{"189 Programs (147 + 36 + 6)" if not de else "189 Programme (147 + 36 + 6)"}</span></div>\n'
        '        <div><span class="mkey">DSP</span><span class="mval">DivineSphereEngineV6 · 48 kHz Stereo</span></div>\n'
        f'        <div><span class="mkey">{"Targets" if not de else "Plattformen"}</span><span class="mval">Rust (Windows/Desktop) &amp; Kotlin (Android)</span></div>\n'
        '      </div>\n'
        '      <div class="cover-seal" style="border-color:var(--gold);color:var(--gold);box-shadow:0 0 26px rgba(245,201,123,.28)">VOL. 6<br>DIVINE<br>#F5C97B</div>\n'
        '    </div>\n'
        '  </div>\n'
        "</section>"
    )
    sheets, _ = build_vol6_sheets(de, start_page=2)
    return (
        f'<!DOCTYPE html><html lang="{lang}"><head><meta charset="utf-8">'
        f"<title>{title}</title>{base_css}</head><body>"
        + cover
        + "".join(sheets)
        + "</body></html>\n"
    )


def integrate_into_existing_manual(html_path: Path, de: bool) -> None:
    """Minimally-invasively adds Imperial Gold CSS and Vol. 6 Golden Codex sheets into an existing HTML manual."""
    text = html_path.read_text(encoding="utf-8")

    # 1. Add minimal-invasive Imperial Gold CSS addon right before </style> (idempotent)
    if "VOL. 6 IMPERIAL GOLD EXTENSION" not in text:
        text = text.replace("</style>", VOL6_CSS_ADDON + "\n</style>", 1)

    # 2. Update cover badges minimally without touching layout
    if de:
        text = text.replace('<span class="cbadge">64 Programme</span>', '<span class="cbadge badge-gold">189 Programme (inkl. Vol. 6)</span>', 1)
    else:
        text = text.replace('<span class="cbadge">64 Programmes</span>', '<span class="cbadge badge-gold">189 Programs (incl. Vol. 6)</span>', 1)

    # 3. Replace or append the marked Vol. 6 Codex block right before </body>
    marker_start = "<!-- VOL6_DIVINE_CODEX_START -->"
    marker_end = "<!-- VOL6_DIVINE_CODEX_END -->"
    sheets, _ = build_vol6_sheets(de, start_page=42)
    block = marker_start + "\n" + "\n".join(sheets) + "\n" + marker_end

    if marker_start in text and marker_end in text:
        pre = text[: text.index(marker_start)]
        post = text[text.index(marker_end) + len(marker_end) :]
        text = pre + block + post
    else:
        text = text.replace("</body></html>", block + "\n</body></html>", 1)

    html_path.write_text(text, encoding="utf-8")


def main() -> None:
    assert len(SPHERES) == 36, f"Expected 36 spheres, got {len(SPHERES)}"
    assert len(PRESETS) == 36, f"Expected 36 presets, got {len(PRESETS)}"

    # 1. Write synchronized modular chapters 10 & 11 (DE & EN)
    (CH_DE / "10_goettliche_sphaeren.md").write_text(build_spheres_chapter(de=True), encoding="utf-8")
    (CH_DE / "11_goettliche_presets.md").write_text(build_presets_chapter(de=True), encoding="utf-8")
    (CH_EN / "10_divine_spheres.md").write_text(build_spheres_chapter(de=False), encoding="utf-8")
    (CH_EN / "11_divine_presets.md").write_text(build_presets_chapter(de=False), encoding="utf-8")

    # 2. Build standalone Golden Codex HTML manuals (DE & EN)
    base_css_de = extract_base_css(DOCS / "NeuroWave-Handbuch.html")
    base_css_en = extract_base_css(DOCS / "NeuroWave-Manual-EN.html")
    (DOCS / "NeuroWave-Handbuch-Vol6-Goettlich.html").write_text(
        build_standalone_codex(de=True, base_css=base_css_de), encoding="utf-8"
    )
    (DOCS / "NeuroWave-Manual-Vol6-Divine-EN.html").write_text(
        build_standalone_codex(de=False, base_css=base_css_en), encoding="utf-8"
    )

    # 3. Minimally-invasively integrate Vol. 6 Golden Codex into master DE & EN HTML manuals
    integrate_into_existing_manual(DOCS / "NeuroWave-Handbuch.html", de=True)
    integrate_into_existing_manual(DOCS / "NeuroWave-Manual-EN.html", de=False)

    print("OK: Vol. 6 modular chapters (10/11 DE & EN), Golden Codex HTMLs, and master manuals updated.")


if __name__ == "__main__":
    main()
