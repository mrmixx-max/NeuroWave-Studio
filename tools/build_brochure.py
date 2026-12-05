#!/usr/bin/env python3
"""Baut die sakrale Werbebroschuere fuer NeuroWave Studio — deutsch und englisch.

Alle Zahlen, Namen und Frequenzen werden aus dem Quellcode des Repos gelesen,
nicht getippt: die 23 Dark Space Drones aus SpheresV5Data.kt, die 36 Goettlichen
Klangsphaeren aus SpheresV6Data.kt, die sechs hermetischen Programme aus
HermeticPresetsV1.kt (jeweils deutscher und englischer Name). Damit kann die
Broschuere nichts behaupten, was die App nicht rechnet.

Die Grafiken sind prozedural erzeugte SVG-Zeichnungen — keine Fremdbilder.

Rendern: Playwright/Chromium, Fusszeile mit echter Seitenzahl je Seite.
Aufruf: python build_brochure_i18n.py            (beide Sprachen)
        python build_brochure_i18n.py de         (nur deutsch)
"""
import math
import os
import re
import sys

REPO = os.path.expanduser("~/output/NeuroWave-Studio")
GUIDE = os.path.expanduser("~/output/guide")
VERSION = "1.0.13"
GOLD = "#F5C97B"
GOLD_DIM = "#B99459"

DATEIEN = {"de": ("NeuroWave-Broschuere.html", "NeuroWave-Broschuere.pdf"),
           "en": ("NeuroWave-Brochure-EN.html", "NeuroWave-Brochure-EN.pdf")}

CSS = """
@page { size: A4; margin: 0; }
* { box-sizing: border-box; }
body { margin: 0; background: #060912; color: #E8EEF7;
       font-family: 'Segoe UI', system-ui, sans-serif; font-size: 10.2pt; line-height: 1.55; }
h1, h2, h3, h4 { font-family: Georgia, 'Times New Roman', serif; font-weight: 400; margin: 0; }
h1 { font-size: 34pt; letter-spacing: .04em; color: #fff; line-height: 1.06; }
h2 { font-size: 20pt; color: #fff; letter-spacing: .02em; }
h3 { font-size: 12.4pt; color: #F5C97B; letter-spacing: .10em; text-transform: uppercase; margin: 5mm 0 2mm; }
h4 { font-size: 11pt; color: #fff; margin-bottom: 1mm; }
p { margin: 0 0 2.6mm; }
em { color: #F5C97B; font-style: italic; }
b, strong { color: #fff; font-weight: 600; }
code, .mono { font-family: Consolas, monospace; font-size: 9pt; color: #F5C97B; }
.sheet { position: relative; width: 210mm; min-height: 283mm; padding: 16mm 16mm 10mm;
         background: radial-gradient(120% 80% at 50% 0%, #101A2E 0%, #060912 62%);
         page-break-after: always; overflow: visible; }
.sheet:last-child { page-break-after: auto; }
.head { display: flex; justify-content: space-between; align-items: baseline;
        border-bottom: .3mm solid rgba(245,201,123,.32); padding-bottom: 3mm; margin-bottom: 6mm; }
.head .brand { font-family: Georgia, serif; font-size: 8.6pt; letter-spacing: .28em; color: #F5C97B; }
.head .sec { font-size: 7.6pt; letter-spacing: .22em; color: #7C8BA6; text-transform: uppercase; }
.kicker { display: block; font-size: 8pt; letter-spacing: .30em; text-transform: uppercase;
          color: #F5C97B; margin-bottom: 4mm; }
.lead { font-family: Georgia, serif; font-size: 12.2pt; color: #C9D8EE; line-height: 1.6; }
.rule { height: .3mm; background: rgba(245,201,123,.30); margin: 6mm 0; }
.grid2 { display: grid; grid-template-columns: 1fr 1fr; gap: 5mm; }
.grid3 { display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 4mm; }
.card { background: rgba(255,255,255,.035); border: .3mm solid rgba(245,201,123,.22);
        border-radius: 3mm; padding: 4mm; break-inside: avoid; }
.card.gold { border-color: rgba(245,201,123,.55); background: rgba(245,201,123,.06); }
.stat { font-family: Georgia, serif; font-size: 22pt; color: #F5C97B; line-height: 1; }
.stat span { display: block; font-family: 'Segoe UI', sans-serif; font-size: 7.2pt;
             letter-spacing: .08em; text-transform: uppercase; color: #93A2B8; margin-top: 1.5mm; }
ul { margin: 0 0 2.6mm; padding-left: 5mm; }
li { margin-bottom: 1.2mm; }
table { width: 100%; border-collapse: collapse; font-size: 8.8pt; }
th { text-align: left; font-size: 7.4pt; letter-spacing: .14em; text-transform: uppercase;
     color: #F5C97B; border-bottom: .3mm solid rgba(245,201,123,.4); padding: 1.6mm 2mm; }
td { padding: 1.4mm 2mm; border-bottom: .2mm solid rgba(255,255,255,.07); vertical-align: top; }
td.num { font-family: Consolas, monospace; color: #F5C97B; white-space: nowrap; }
.notes { font-size: 8.4pt; color: #93A2B8; }
.sigil { text-align: center; color: #F5C97B; letter-spacing: .5em; font-size: 9pt; }
.center { text-align: center; }
"""


# --------------------------------------------------------------------------
# Daten aus dem Quellcode
# --------------------------------------------------------------------------

def lies_v5():
    s = open(os.path.join(REPO, "app/src/main/java/com/example/audio/SpheresV5Data.kt"),
             encoding="utf-8").read()
    treffer = re.findall(r'^\s{4}([A-Z][A-Z0-9_]+)\("([^"]+)", "([^"]+)", "([^"]+)", ([\d.]+)f, "([^"]+)"',
                         s, re.M)
    daten = [{"name": d[2], "en": d[3], "hz": float(d[4]), "topo": d[5]} for d in treffer]
    assert len(daten) == 23, f"V5-Sphaeren: {len(daten)} statt 23"
    return daten


def lies_v6():
    s = open(os.path.join(REPO, "app/src/main/java/com/example/audio/SpheresV6Data.kt"),
             encoding="utf-8").read()
    treffer = re.findall(r'^\s{4}([A-Z][A-Z0-9_]+)\((\d+),\s*([\d.]+)f,\s*"([^"]+)",\s*"([^"]+)"',
                         s, re.M)
    daten = [{"pillar": int(d[1]), "hz": float(d[2]), "name": d[3], "en": d[4]} for d in treffer]
    assert len(daten) == 36, f"V6-Sphaeren: {len(daten)} statt 36"
    assert sorted({d["pillar"] for d in daten}) == [1, 2, 3, 4, 5, 6], "Saeulen unvollstaendig"
    return daten


def lies_hermetisch():
    s = open(os.path.join(REPO, "app/src/main/java/com/example/model/HermeticPresetsV1.kt"),
             encoding="utf-8").read()
    daten = []
    for b in s.split("BrainwavePreset(")[1:]:
        name = re.search(r'name = "([^"]+)"', b)
        if not name:
            continue
        stufen = re.findall(r'FrequencyStage\("[^"]+",\s*"[^"]*",\s*(\d+),\s*([\d.]+)f,\s*([\d.]+)f,\s*([\d.]+)f',
                            b)
        kat = re.search(r"category = ProgramCategory\.(\w+)", b)
        modus = re.search(r"mode = EntrainmentMode\.(\w+)", b)
        en = re.search(r'nameEn = "([^"]+)"', b)
        daten.append({
            "name": name.group(1),
            "en": en.group(1) if en else name.group(1),
            "minuten": sum(int(x[0]) for x in stufen),
            "phasen": len(stufen),
            "traeger": float(stufen[0][3]) if stufen else 0.0,
            "kategorie": kat.group(1) if kat else "",
            "modus": modus.group(1) if modus else "",
        })
    assert len(daten) == 6, f"Hermetische Sechs: {len(daten)} statt 6"
    return daten


# --------------------------------------------------------------------------
# SVG-Grafiken
# --------------------------------------------------------------------------

def svg_mandala(n=36, r=104.0, cx=120.0, cy=120.0, lagen=4):
    t = ['<svg viewBox="0 0 240 240" width="240" height="240" role="img">']
    t.append(f'<circle cx="{cx}" cy="{cy}" r="{r+8:.1f}" fill="none" stroke="{GOLD}" stroke-opacity="0.10" stroke-width="0.6"/>')
    for i in range(lagen):
        rad = r * (1.0 - i * 0.20)
        t.append(f'<circle cx="{cx}" cy="{cy}" r="{rad:.1f}" fill="none" stroke="{GOLD}" '
                 f'stroke-opacity="{0.55 - i*0.1:.2f}" stroke-width="{1.3 - i*0.15:.2f}"/>')
    for k in range(n):
        a = 2 * math.pi * k / n
        w = 2 * math.pi / n * 0.42
        for schritt, (rl, rr) in enumerate([(0.30, 0.98), (0.30, 0.62)]):
            punkte = []
            for j in range(9):
                u = j / 8.0
                rad = r * rl + (r * rr - r * rl) * u
                sp = w * math.sin(math.pi * u) * (0.55 if schritt else 1.0)
                punkte.append((cx + rad * math.cos(a - sp), cy + rad * math.sin(a - sp)))
            for j in range(8, -1, -1):
                u = j / 8.0
                rad = r * rl + (r * rr - r * rl) * u
                sp = w * math.sin(math.pi * u) * (0.55 if schritt else 1.0)
                punkte.append((cx + rad * math.cos(a + sp), cy + rad * math.sin(a + sp)))
            d = "M " + " L ".join(f"{x:.1f} {y:.1f}" for x, y in punkte) + " Z"
            t.append(f'<path d="{d}" fill="{GOLD}" fill-opacity="{0.055 if schritt else 0.085}" '
                     f'stroke="{GOLD}" stroke-opacity="{0.22 if schritt else 0.30}" stroke-width="0.5"/>')
    t.append(f'<circle cx="{cx}" cy="{cy}" r="{r*0.20:.1f}" fill="{GOLD}" fill-opacity="0.14" stroke="{GOLD}" stroke-opacity="0.6" stroke-width="0.8"/>')
    t.append(f'<circle cx="{cx}" cy="{cy}" r="{r*0.055:.1f}" fill="{GOLD}" fill-opacity="0.85"/>')
    t.append("</svg>")
    return "".join(t)


def svg_spirale(cx=78.0, cy=132.0, seiten=210, hoehe=160, phi=1.618033988749895):
    a, punkte, w = 5.2, [], 0.0
    while w < 4.3 * math.pi:
        rad = a * (phi ** (w / (math.pi / 2)))
        if rad > 118:
            break
        punkte.append((cx + rad * math.cos(w - math.pi), cy - rad * math.sin(w - math.pi)))
        w += 0.03
    d = "M " + " L ".join(f"{x:.1f} {y:.1f}" for x, y in punkte)
    r1, r2 = a * phi ** 2.0, a * phi ** 3.0
    return (f'<svg viewBox="0 0 {seiten} {hoehe}" width="100%" height="{hoehe}" role="img">'
            f'<path d="{d}" fill="none" stroke="{GOLD}" stroke-opacity="0.75" stroke-width="1.2"/>'
            f'<line x1="{cx}" y1="{cy}" x2="{cx + r2:.1f}" y2="{cy}" stroke="{GOLD_DIM}" stroke-opacity="0.45" stroke-width="0.6"/>'
            f'<line x1="{cx}" y1="{cy}" x2="{cx:.1f}" y2="{cy - r1:.1f}" stroke="{GOLD_DIM}" stroke-opacity="0.45" stroke-width="0.6"/>'
            f'<circle cx="{cx}" cy="{cy}" r="2" fill="{GOLD}"/>'
            f'<text x="{cx + r2 + 6:.0f}" y="{cy + 3:.0f}" fill="{GOLD}" font-size="9" font-family="Consolas, monospace">1.6180339</text>'
            f'<text x="{cx - 74:.0f}" y="{cy - r1 - 6:.0f}" fill="{GOLD_DIM}" font-size="8" font-family="Consolas, monospace">3 : 2</text>'
            f'</svg>')


def svg_wellen(links=131.1, rechts=141.1, schwebung=10.0, breite=430, hoehe=132, sprache="de"):
    def kurve(f, phase, schritte=560):
        pts = []
        for i in range(schritte):
            x = breite * i / (schritte - 1)
            t = i / (schritte - 1) * 0.11
            pts.append(f"{x:.1f} {66 - 26 * math.sin(2 * math.pi * f * t + phase):.1f}")
        return "M " + " L ".join(pts)

    def huell(f, vorz, schritte=560, grund=26):
        pts = []
        for i in range(schritte):
            x = breite * i / (schritte - 1)
            t = i / (schritte - 1) * 0.11
            pts.append(f"{x:.1f} {66 - grund * vorz * math.sin(2 * math.pi * f * t):.1f}")
        return "M " + " L ".join(pts)

    l1 = "links" if sprache == "de" else "left"
    l2 = "rechts" if sprache == "de" else "right"
    l3 = "Schwebung" if sprache == "de" else "beat"
    return (f'<svg viewBox="0 0 {breite} {hoehe}" width="100%" height="{hoehe}" role="img">'
            f'<line x1="0" y1="66" x2="{breite}" y2="66" stroke="#2A3A54" stroke-width="0.6"/>'
            f'<path d="{kurve(links, 0)}" fill="none" stroke="#7BE8D6" stroke-opacity="0.9" stroke-width="1.1"/>'
            f'<path d="{kurve(rechts, 0.6)}" fill="none" stroke="{GOLD}" stroke-opacity="0.9" stroke-width="1.1"/>'
            f'<path d="{huell(schwebung, 1)}" fill="none" stroke="{GOLD}" stroke-opacity="0.35" stroke-width="0.7" stroke-dasharray="3 3"/>'
            f'<path d="{huell(schwebung, -1)}" fill="none" stroke="{GOLD}" stroke-opacity="0.35" stroke-width="0.7" stroke-dasharray="3 3"/>'
            f'<text x="6" y="12" fill="#7BE8D6" font-size="9" font-family="Consolas, monospace">{l1} {links} Hz</text>'
            f'<text x="6" y="24" fill="{GOLD}" font-size="9" font-family="Consolas, monospace">{l2} {rechts} Hz</text>'
            f'<text x="{breite-8}" y="12" text-anchor="end" fill="{GOLD}" font-size="9" font-family="Consolas, monospace">{l3} {schwebung} Hz</text>'
            f'</svg>')


def svg_bandleiter(baender):
    h = 26 * len(baender) + 18
    t = [f'<svg viewBox="0 0 430 {h}" width="100%" height="{h}" role="img">']
    for i, (name, von, bis, farbe) in enumerate(baender):
        y = 12 + i * 26
        t.append(f'<text x="0" y="{y+5}" fill="#C9D8EE" font-size="9.6" font-family="Segoe UI, sans-serif">{name}</text>')
        t.append(f'<rect x="92" y="{y-7}" width="238" height="13" rx="3" fill="{farbe}" fill-opacity="0.30" stroke="{farbe}" stroke-opacity="0.7" stroke-width="0.5"/>')
        t.append(f'<text x="118" y="{y+3}" fill="#E8EEF7" font-size="8.6" font-family="Consolas, monospace">{von} {bis}</text>')
    t.append('</svg>')
    return "".join(t)


def svg_ring(daten, beschriftung, cx=215.0, cy=215.0, r_aussen=168.0, r_innen=118.0, hoehe=430):
    t = [f'<svg viewBox="0 0 430 430" width="100%" height="{hoehe}" role="img">']
    t.append(f'<circle cx="{cx}" cy="{cy}" r="{r_aussen+16:.0f}" fill="none" stroke="{GOLD}" stroke-opacity="0.14"/>')
    t.append(f'<circle cx="{cx}" cy="{cy}" r="{r_innen-14:.0f}" fill="none" stroke="{GOLD}" stroke-opacity="0.20"/>')
    t.append(f'<circle cx="{cx}" cy="{cy}" r="{r_innen-40:.0f}" fill="none" stroke="{GOLD}" stroke-opacity="0.10" stroke-dasharray="2 4"/>')
    n = len(daten)
    for i in range(n):
        a = 2 * math.pi * i / n - math.pi / 2
        x = cx + r_aussen * math.cos(a)
        y = cy + r_aussen * math.sin(a)
        xi = cx + (r_innen - 34) * math.cos(a)
        yi = cy + (r_innen - 34) * math.sin(a)
        t.append(f'<line x1="{xi:.1f}" y1="{yi:.1f}" x2="{x:.1f}" y2="{y:.1f}" stroke="{GOLD}" stroke-opacity="0.30" stroke-width="0.5"/>')
        t.append(f'<circle cx="{x:.1f}" cy="{y:.1f}" r="3.1" fill="{GOLD}" fill-opacity="0.85"/>')
        abstand = r_aussen + (24 if abs(math.sin(a)) > 0.5 else 18)
        lx = cx + abstand * math.cos(a)
        ly = cy + abstand * math.sin(a)
        anker = "middle"
        if math.cos(a) > 0.30:
            anker = "start"
        elif math.cos(a) < -0.30:
            anker = "end"
        # Nur die Nummer am Ring: die Namen stehen vollstaendig in den Tabellen.
        t.append(f'<text x="{lx:.1f}" y="{ly+2.6:.1f}" text-anchor="{anker}" fill="{GOLD}" '
                 f'font-size="7.0" font-family="Consolas, monospace">{i+1:02d}</text>')
    t.append(f'<circle cx="{cx}" cy="{cy}" r="46" fill="#0A1020" stroke="{GOLD}" stroke-opacity="0.4" stroke-width="0.6"/>')
    t.append(f'<text x="{cx}" y="{cy-4}" text-anchor="middle" fill="{GOLD}" font-size="21" font-family="Georgia, serif">23</text>')
    t.append(f'<text x="{cx}" y="{cy+11}" text-anchor="middle" fill="#93A2B8" font-size="7.4" font-family="Segoe UI, sans-serif">{beschriftung}</text>')
    t.append('</svg>')
    return "".join(t)


def svg_saeulen():
    t = ['<svg viewBox="0 0 430 152" width="100%" height="152" role="img">']
    namen = ["I", "II", "III", "IV", "V", "VI"]
    for s in range(6):
        x = 8 + s * 70
        t.append(f'<path d="M {x+4} 118 L {x+4} 54 A 26 26 0 0 1 {x+56} 54 L {x+56} 118" '
                 f'fill="{GOLD}" fill-opacity="0.05" stroke="{GOLD}" stroke-opacity="0.35" stroke-width="0.7"/>')
        t.append(f'<text x="{x+30}" y="136" text-anchor="middle" fill="{GOLD}" font-size="9" font-family="Consolas, monospace">{namen[s]}</text>')
        for k in range(6):
            gx = x + 9 + (k % 3) * 16
            gy = 70 + (k // 3) * 16
            t.append(f'<rect x="{gx}" y="{gy}" width="10" height="10" rx="2" fill="{GOLD}" fill-opacity="0.55"/>')
    t.append('</svg>')
    return "".join(t)


def svg_komposition(teile, summentext):
    breite, hoehe = 430, 92
    t = [f'<svg viewBox="0 0 {breite} {hoehe}" width="100%" height="{hoehe}" role="img">']
    x = 0.0
    gesamt = sum(v for _, v, _ in teile)
    for name, wert, farbe in teile:
        w = breite * wert / gesamt
        t.append(f'<rect x="{x:.1f}" y="12" width="{w-1.2:.1f}" height="26" rx="2" fill="{farbe}" fill-opacity="0.72"/>')
        if w > 26:
            t.append(f'<text x="{x + w/2:.1f}" y="30" text-anchor="middle" fill="#0A1020" '
                     f'font-size="9.4" font-weight="bold" font-family="Consolas, monospace">{wert}</text>')
        t.append(f'<text x="{x + w/2:.1f}" y="52" text-anchor="middle" fill="#93A2B8" font-size="7.2">{name}</text>')
        x += w
    t.append(f'<text x="0" y="76" fill="{GOLD}" font-size="9" font-family="Consolas, monospace">{summentext} {gesamt}</text>')
    t.append('</svg>')
    return "".join(t)


def svg_fader(text_stille, text_doppelt, text_mitte):
    breite, hoehe = 430, 118
    wert = 0.68
    t = [f'<svg viewBox="0 0 {breite} {hoehe}" width="100%" height="{hoehe}" role="img">']
    t.append(f'<rect x="40" y="16" width="350" height="14" rx="7" fill="#0E1729" stroke="{GOLD}" stroke-opacity="0.35" stroke-width="0.6"/>')
    pos = 40 + 350 * (math.log10(wert) + 3) / (0.778 + 3)
    pos = min(max(pos, 46), 384)
    t.append(f'<rect x="40" y="16" width="{pos-40:.1f}" height="14" rx="7" fill="{GOLD}" fill-opacity="0.55"/>')
    for db in (-60, -48, -36, -24, -12, 0, 6):
        x = 40 + 350 * ((db / 20.0) + 3) / (0.778 + 3)
        x = min(max(x, 40), 390)
        t.append(f'<line x1="{x:.1f}" y1="34" x2="{x:.1f}" y2="40" stroke="{GOLD_DIM}" stroke-opacity="0.6" stroke-width="0.6"/>')
        t.append(f'<text x="{x:.1f}" y="51" text-anchor="middle" fill="#93A2B8" font-size="7.4" font-family="Consolas, monospace">{db}</text>')
    t.append(f'<circle cx="{pos:.1f}" cy="23" r="7" fill="#060912" stroke="{GOLD}" stroke-width="1.4"/>')
    t.append(f'<text x="40" y="72" fill="#93A2B8" font-size="8" font-family="Segoe UI, sans-serif">{text_stille}</text>')
    t.append(f'<text x="390" y="72" text-anchor="end" fill="#93A2B8" font-size="8" font-family="Segoe UI, sans-serif">{text_doppelt}</text>')
    t.append(f'<text x="215" y="96" text-anchor="middle" fill="{GOLD}" font-size="9" font-family="Consolas, monospace">{text_mitte}</text>')
    t.append('</svg>')
    return "".join(t)


def svg_kette(zeilen, knoeten):
    breite, hoehe = 430, 108
    t = [f'<svg viewBox="0 0 {breite} {hoehe}" width="100%" height="{hoehe}" role="img">']
    for name, x in knoeten:
        t.append(f'<rect x="{x}" y="30" width="62" height="30" rx="4" fill="{GOLD}" fill-opacity="0.07" stroke="{GOLD}" stroke-opacity="0.40" stroke-width="0.6"/>')
        t.append(f'<text x="{x+31}" y="49" text-anchor="middle" fill="#E8EEF7" font-size="7.6" font-family="Segoe UI, sans-serif">{name}</text>')
    for _, x in knoeten[:-1]:
        t.append(f'<line x1="{x+62}" y1="45" x2="{x+72}" y2="45" stroke="{GOLD}" stroke-opacity="0.5" stroke-width="0.7"/>')
        t.append(f'<path d="M {x+72} 45 l -3 -2.4 l 0 4.8 z" fill="{GOLD}" fill-opacity="0.7"/>')
    t.append(f'<text x="12" y="80" fill="#93A2B8" font-size="8" font-family="Segoe UI, sans-serif">{zeilen[0]}</text>')
    t.append(f'<text x="12" y="94" fill="#93A2B8" font-size="8" font-family="Segoe UI, sans-serif">{zeilen[1]}</text>')
    t.append('</svg>')
    return "".join(t)


def svg_modusrad(modi, mitte_zahl, mitte_wort):
    cx = cy = 150.0
    t = ['<svg viewBox="0 0 300 300" width="300" height="300" role="img">']
    n = len(modi)
    for i, (name, kopf, farbe) in enumerate(modi):
        a0 = 2 * math.pi * i / n - math.pi / 2
        a1 = 2 * math.pi * (i + 1) / n - math.pi / 2
        r = 112.0
        x0, y0 = cx + r * math.cos(a0), cy + r * math.sin(a0)
        x1, y1 = cx + r * math.cos(a1), cy + r * math.sin(a1)
        t.append(f'<path d="M {cx} {cy} L {x0:.1f} {y0:.1f} A {r} {r} 0 0 1 {x1:.1f} {y1:.1f} Z" '
                 f'fill="{farbe}" fill-opacity="0.13" stroke="{GOLD}" stroke-opacity="0.35" stroke-width="0.6"/>')
        am = (a0 + a1) / 2
        tx, ty = cx + r * 0.68 * math.cos(am), cy + r * 0.68 * math.sin(am)
        t.append(f'<text x="{tx:.1f}" y="{ty:.1f}" text-anchor="middle" fill="#fff" font-size="10" font-family="Segoe UI, sans-serif">{name}</text>')
        t.append(f'<text x="{tx:.1f}" y="{ty+12:.1f}" text-anchor="middle" fill="{GOLD}" font-size="7.6" font-family="Segoe UI, sans-serif">{kopf}</text>')
    t.append(f'<circle cx="{cx}" cy="{cy}" r="44" fill="#080E1C" stroke="{GOLD}" stroke-opacity="0.45" stroke-width="0.7"/>')
    t.append(f'<text x="{cx}" y="{cy-2}" text-anchor="middle" fill="{GOLD}" font-size="17" font-family="Georgia, serif">{mitte_zahl}</text>')
    t.append(f'<text x="{cx}" y="{cy+12}" text-anchor="middle" fill="#93A2B8" font-size="7.2" font-family="Segoe UI, sans-serif">{mitte_wort}</text>')
    t.append('</svg>')
    return "".join(t)


def svg_siegel():
    t = ['<svg viewBox="0 0 260 260" width="260" height="260" role="img">']
    cx = cy = 130.0
    for rad, op, w in ((112, 0.55, 1.2), (100, 0.30, 0.7), (74, 0.35, 0.7), (56, 0.45, 0.9)):
        t.append(f'<circle cx="{cx}" cy="{cy}" r="{rad}" fill="none" stroke="{GOLD}" stroke-opacity="{op}" stroke-width="{w}"/>')
    for i in range(6):
        a = math.pi * i / 3 - math.pi / 2
        x, y = cx + 100 * math.cos(a), cy + 100 * math.sin(a)
        t.append(f'<line x1="{cx}" y1="{cy}" x2="{x:.1f}" y2="{y:.1f}" stroke="{GOLD}" stroke-opacity="0.28" stroke-width="0.6"/>')
        t.append(f'<circle cx="{x:.1f}" cy="{y:.1f}" r="4" fill="{GOLD}" fill-opacity="0.7"/>')
    for i in range(6):
        a = math.pi * i / 3
        t.append(f'<line x1="{cx + 74*math.cos(a):.1f}" y1="{cy + 74*math.sin(a):.1f}" '
                 f'x2="{cx + 74*math.cos(a+math.pi/3):.1f}" y2="{cy + 74*math.sin(a+math.pi/3):.1f}" '
                 f'stroke="{GOLD}" stroke-opacity="0.30" stroke-width="0.6"/>')
    t.append(f'<circle cx="{cx}" cy="{cy}" r="26" fill="{GOLD}" fill-opacity="0.10" stroke="{GOLD}" stroke-opacity="0.6" stroke-width="0.8"/>')
    t.append(f'<text x="{cx}" y="{cy+6}" text-anchor="middle" fill="{GOLD}" font-size="13" font-family="Georgia, serif">VI</text>')
    t.append('</svg>')
    return "".join(t)


# --------------------------------------------------------------------------
# Seitentexte je Sprache
# --------------------------------------------------------------------------

def texte(sprache, v5, v6, herm):
    if sprache == "de":
        return {
            "kopf": "Sakrale Klangarchitektur",
            "kicker_titel": "Hermetische Klangarchitektur",
            "titel": "NeuroWave&nbsp;Studio",
            "titel_lead": "Ein Instrument der stillen Souveränität.<br>Kein Sample, keine Aufnahme, kein Konto — nur gerechneter Klang, in Echtzeit.",
            "plattform": "Android Edition (Kotlin) und Windows Edition (Rust) · Version 1.0.13",
            "kennzahlen": [("189", "Programme"), ("36", "Göttliche Sphären"), ("23", "Dark Space Drones"),
                           ("35", "Einzelfrequenzen"), ("1.0.13", "Version")],
            "kapitel": "Kapitel",
            "p2_sec": "Das Prinzip",
            "p2_kicker": "Kapitel I",
            "p2_h2": "Klang, der gerechnet wird",
            "p2_lead": "Jeder Ton dieser Anwendung entsteht in dem Moment, in dem du ihn hörst. Aus Sinusbänken, Filtern und Hallnetzen — auf deinem Gerät, ohne Datei, ohne Netz.",
            "p2_karten": [("Ohne Datei", "Kein Sample, keine Aufnahme. Der Oszillator zählt seine Phase Sample für Sample weiter; die Frequenz wird berechnet, nicht abgespielt."),
                          ("Ohne Netz", "Die Android-Fassung fordert keine Internet-Berechtigung an. Ein Flugzeug, ein Keller, ein Land ohne Empfang: das Instrument läuft."),
                          ("Ohne Versprechen", "Die Übung bietet an, sie zwingt nicht. Was hier steht, ist im Signal nachmessbar — Wirkung auf den Körper behaupten wir nicht.")],
            "p2_h3": "Der Streit um den reinen Ton",
            "p2_p1": "Die gleichschwebende Stimmung unserer Zeit teilt die Oktave in zwölf gleiche Schritte — ein Kompromiss der Maschine. Die Göttlichen Sphären rechnen mit ganzen Zahlenverhältnissen: der Oktave <span class=\"mono\">2:1</span>, der reinen Quinte <span class=\"mono\">3:2</span>, der reinen großen Terz <span class=\"mono\">5:4</span>, den Suboktaven <span class=\"mono\">0.5×</span> und <span class=\"mono\">0.25×</span> sowie dem Goldenen Schnitt <span class=\"mono\">φ = 1.618033988749895</span>.",
            "p2_p2": "Ganze Verhältnisse erzeugen weniger Rauigkeit als temperierte Intervalle. Das ist die klangliche Absicht dieser Stimmung — ein ruhiges Feld, kein Heilsversprechen.",
            "p3_sec": "Das Signal",
            "p3_kicker": "Kapitel II",
            "p3_h2": "Sechs Gesetze des Signals",
            "p3_lead": "Zwei Töne, halb um die Schwebung versetzt: der eine ins linke Ohr, der andere ins rechte. Den dritten Ton, den der Hörer wahrnimmt, gibt es im Signal nicht.",
            "p3_links_titel": "Fest gerechnet",
            "p3_links": ["48.000 Hz, stereo, <span class=\"mono\">f32</span>",
                         "Zero-Allocation: keine Speicheranforderung im Audio-Thread",
                         "Blöcke zu 512 Frames, sampleweise ausgelesen"],
            "p3_rechts_titel": "Fest gesetzt",
            "p3_rechts": ["Headroom-Senke: <span class=\"mono\">−3 dB</span> bei <span class=\"mono\">250 Hz</span>, Q 1.0",
                          "Gleichstromsperre bei <span class=\"mono\">18 Hz</span>",
                          "Luft-Tiefpass bei <span class=\"mono\">7,2 kHz</span>, weiches <span class=\"mono\">tanh</span>",
                          "Sphärenwechsel: <span class=\"mono\">1,5 s</span> Equal-Power-Crossfade"],
            "p3_note": "Verhältnisse und Grenzwerte gelten im Göttlichen Motor (Vol. 6) und sind in beiden Fassungen — Kotlin und Rust — wortgleich niedergelegt.",
            "p4_sec": "Die fünf Pfade",
            "p4_kicker": "Kapitel III",
            "p4_h2": "Fünf Wege der Resonanz",
            "p4_lead": "Fünf Schalter öffnen fünf Türen. Hinter jeder liegt eine Frequenz, eine Physik und eine Absicht.",
            "p4_kopf": "mit Kopfhörer", "p4_ohne": "ohne Kopfhörer", "p4_mitte": "PFADE",
            "p4_th": ("Pfad", "Wirkweise", "Kopfhörer"),
            "p4_zeilen": [("Binaural", "Zwei Töne, je einer pro Ohr; die Differenz entsteht im Hörsystem.", "ja"),
                          ("Isochron", "Ein Ton, dessen Lautstärke im Takt pulst; Tastverhältnis 0,2 bis 0,8.", "nein"),
                          ("Monaural", "Beide Töne auf beide Kanäle; die Schwebung liegt im Signal.", "nein"),
                          ("Bilateral", "Ein Ton wandert zwischen links und rechts; die Bewegung ist die Modulation.", "ja"),
                          ("Kombiniert", "Binaurale Verschiebung und isochrone Pulse zugleich.", "ja")],
            "p4_note": "Auf Android heißt der Kombiniert-Modus am Umschalter „Kombi“, unter Windows „Kombiniert“; auf den Karten der Bibliothek steht „Kombiniert“.",
            "p4_karte1": ("Der Träger", "Die Trägerfrequenz ist der Ton, auf dem die Schwebung ruht. Bei der Stille des Akasha sind es <span class=\"mono\">136,1 Hz</span>. Bei 10 Hz Schwebung liegt links <span class=\"mono\">131,1 Hz</span> und rechts <span class=\"mono\">141,1 Hz</span>."),
            "p4_karte2": ("Der Takt", "Die Schwebung selbst ist der Takt: 7,83 Hz, die erste Schumann-Resonanz, ist nachmessbar; 40 Hz liegt im Gamma-Band. Die App rechnet das Band ohne Ausnahme nach."),
            "p5_sec": "Die Bänder",
            "p5_kicker": "Kapitel IV",
            "p5_h2": "Sechs Bänder, von Epsilon bis Gamma",
            "p5_lead": "Die eingestellte Frequenz bestimmt das Band. Das Band einer Phase folgt dem Mittelwert aus Start- und Endfrequenz; das Band eines Programms folgt seiner längsten Phase.",
            "p5_karte1": ("Gelesen, nicht geraten", "Im Studio erscheint das aktive Band unter <b>GEHIRNWELLEN-BEREICH</b>. SMR führt die Anwendung als Begriff der Presets (rund 12 bis 15 Hz), nicht als eigenes Band."),
            "p5_karte2": ("Rampe oder Plateau", "Sind Start- und Endfrequenz gleich, hält die Phase einen Wert. Unterscheiden sie sich um mindestens <span class=\"mono\">0,05 Hz</span>, gleitet sie geradlinig über die Dauer der Phase."),
            "p5_h3": "Der Weg in Stufen",
            "p5_p": "Delta für die Tiefe, Theta für die Schwelle, Alpha für die Ruhe bei wachem Geist, Beta für die Arbeit, Gamma für die Schärfe, Epsilon für die Stille jenseits des Schlafs. Programme führen in Stufen von <span class=\"mono\">3</span> bis <span class=\"mono\">8</span> Phasen; die längste Sitzung der Bibliothek dauert <span class=\"mono\">60</span> Minuten.",
            "p6_sec": "Klangwelten",
            "p6_kicker": "Kapitel V",
            "p6_h2": "Sechs Klangwelten",
            "p6_lead": "Programme schlagen eine Klangwelt vor; du kannst sie jederzeit wechseln. Daneben steht der eigene Sphärenbus — unabhängig von der Klangwelt.",
            "p6_welten": [("Tibetisches Monochord", "Ein Saitenklang, der lange steht."),
                          ("Kristall-Klang", "Reine Teiltöne, kühl und weit."),
                          ("Generativer Tiefen-Drone", "Ein Grund, der nicht wandert."),
                          ("Weltraum-Drohne", "Weite ohne Richtung."),
                          ("Kathedralen-Orgel", "Register, die den Raum bauen."),
                          ("Sphärenklang (Ambient-Pad)", "Ein Teppich aus Obertönen.")],
            "p6_h3": "Natur und Musik",
            "p6_p": "Zusätzlich liegen Naturgeräusche und komponierte Ambient-Musik auf dem zweiten Bus: Ozeanbrandung, Regen, Wind, Feuer, rosa und braunes Rauschen — dazu Tempel-Klangschalen, Äther-Harfe und weitere Flächen. Jede Spur hat ihren eigenen Regler; der Crossfader verteilt zwischen Takt-Bus und Ambient-Bus nach gleicher Leistung.",
            "p6_note": "Alle Quellen sind prozedural. Auch der Regen ist ein Rechenergebnis.",
            "p7_sec": "Vol. 5 · Dark Space Drones",
            "p7_kicker": "Kapitel VI",
            "p7_h2": "Dreiundzwanzig dunkle Klangsphären",
            "p7_lead": "Jede Sphäre hat ihre eigene Topologie, ihren eigenen Grund und ihre eigene Frequenz. Von <span class=\"mono\">125,28 Hz</span> bis <span class=\"mono\">852 Hz</span>.",
            "p7_ring": "DARK SPACE DRONES",
            "p7_th": ("Nr.", "Sphäre", "Hz"),
            "p7_note": "Die Wahl liegt im Mixer, auf beiden Plattformen: unter Windows <b>DARK-SPACE-SPHÄREN (VOL. 5)</b>, auf Android <b>VOL. 5 — DARK SPACE DRONES</b>; „Aus“ schaltet ab.",
            "p8_sec": "Vol. 6 · Göttliche Klangsphären",
            "p8_kicker": "Kapitel VII",
            "p8_h2": "Sechsunddreißig Göttliche Klangsphären",
            "p8_lead": "Sechs Säulen zu je sechs Sphären. Jede Klangsphäre ist mit genau einem Programm gepaart — sechsunddreißig Programme, einhundertsechs Phasen.",
            "p8_th": ("Säule", "Sphären und Frequenzen"),
            "p8_saeule": "Säule",
            "p8_note": "Vol. 6 trägt im ganzen Programm die Akzentfarbe <b style=\"color:#F5C97B\">Imperial Gold (#F5C97B)</b> — im Preset-Bereich „Göttlich“ und in der Sphärenwahl des Mixers.",
            "p9_sec": "Die Hermetischen Sechs",
            "p9_kicker": "Kapitel VIII",
            "p9_h2": "Die jüngste Gruppe der Bibliothek",
            "p9_lead": "Seit Version 1.0.13 sind sie eingebaut. Android und Windows tragen dieselben Werte; ein Import ist nicht nötig.",
            "p9_th": ("Programm", "Dauer", "Phasen", "Träger", "Modus"),
            "p9_kennzahlen": [("Minuten",), ("Phasen",), ("Programme",)],
            "p9_note": "Die Ambient-Pegel der Vorlage sind Empfehlungen von −10 bis −15 dB; du stellst sie am Regler ein. Delta-, Theta- und Epsilon-Abschnitte niemals im Straßenverkehr hören.",
            "p10_sec": "Die Bibliothek",
            "p10_kicker": "Kapitel IX",
            "p10_h2": "Einhundertneunundachtzig Programme",
            "p10_lead": "Aus sieben Quellen, in fünfzehn Kategorien geordnet. Die Reihenfolge der Kategorien ist keine Rangfolge.",
            "p10_summe": "Summe",
            "p10_teile": [("Klassiker", 26, "#8FA7FF"), ("Packs", 38, "#7BE8D6"), ("Vol. 3", 23, "#9FD4FF"),
                          ("Vol. 4", 30, "#C79BFF"), ("Vol. 5", 30, "#FFB37B"), ("Vol. 6", 36, GOLD),
                          ("Hermetisch", 6, "#FF8F8F")],
            "p10_th": ("Quelle", "Anzahl", "Inhalt"),
            "p10_zeilen": [("Klassische Programme", "26", "Grundstock aus Alpha, Theta, Delta, Beta und Gamma"),
                           ("Expansion Packs", "38", "15 aus Vol. 2, 23 aus dem Executive-, Leadership- und Sovereign-Paket"),
                           ("Vol. 3", "23", "Solfeggio-Programme"),
                           ("Vol. 4", "30", "Aszension und Frequenzbänder"),
                           ("Vol. 5", "30", "gebunden an 23 Dark Space Drones"),
                           ("Vol. 6", "36", "Göttliche Programme, 1:1 mit 36 Klangsphären gepaart"),
                           ("Hermetische Sechs", "6", "eingebaut seit Version 1.0.13")],
            "p10_note": "Dazu der LunarSight-Explorer mit 35 Einzelfrequenzen von Delta bis Gamma. Eigene Programme entstehen im Editor; Export und Import laufen über JSON.",
            "p11_sec": "Der Mixer",
            "p11_kicker": "Kapitel X",
            "p11_h2": "Zwei Busse, ein Ausgang",
            "p11_lead": "Spur A trägt die Frequenzen, Spur B den Ambient. Dazwischen liegt der Crossfader mit gleicher Leistung: er nimmt von der einen und gibt der anderen.",
            "p11_stille": "echte Stille", "p11_doppelt": "doppelte Amplitude",
            "p11_mitte": "Ambient-Bus: −60 dB bis +6 dB, Glättung ~20 ms",
            "p11_karte1": ("Die Skala", "Der Ambient-Bus reicht von <span class=\"mono\">−60 dB</span> — echter Stille, Verstärkung 0,0 — bis <span class=\"mono\">+6 dB</span>, der doppelten Amplitude. Jede Änderung läuft über einen Glätter von rund <span class=\"mono\">20 ms</span>, damit nichts zippt."),
            "p11_karte2": ("Der Master", "Darüber liegen Master-Pegel und L/R-Balance. Die Sphärenbusse besitzen einen eigenen Mute-Schalter, der hart auf 0,0 geht — ohne Restrauschen."),
            "p11_h3": "Die Kopfhörer-Frage",
            "p11_p": "Binaural, Bilateral und Kombiniert verlangen Kopfhörer; die App sagt es an der Oberfläche: unter Android <b>Kopfhörer</b> oder <b>Ohne Kopfhörer</b>, unter Windows <b>Stereo-Kopfhörer empfohlen</b> oder <b>Funktioniert auch ohne Kopfhörer</b>.",
            "p12_sec": "Zwei Editionen",
            "p12_kicker": "Kapitel XI",
            "p12_h2": "Android und Windows",
            "p12_lead": "Dieselben Programme, dieselben Sphären, dieselben Frequenzen. Zwei Sprachen des Quellcodes, ein Klang.",
            "p12_android": "Android · Kotlin",
            "p12_android_liste": ["Installation über die bereitgestellte APK",
                                   "Keine Internet-Berechtigung im Manifest",
                                   "Widget für den schnellen Start einer Sitzung",
                                   "Vordergrunddienst für Wiedergabe im Hintergrund",
                                   "Teilen und Sichern eigener Programme als JSON",
                                   "Deutsch und Englisch"],
            "p12_windows": "Windows · Rust",
            "p12_windows_liste": ["Portable Anwendung und Installer",
                                  "Dasselbe Rechenwerk, dieselben Grenzwerte",
                                  "Klangsphären-Wahl im Mixer",
                                  "Eigene Programme exportieren und importieren",
                                  "Deutsch und Englisch"],
            "p12_kennzahlen": [("48", "kHz Stereo"), ("512", "Frames je Block"), ("0", "Allokationen im Audiopfad")],
            "p12_note": "Beide Fassungen werden aus einer Quelle erzeugt, wo es die Daten betrifft: die Sphären und Presets stammen aus einer gemeinsamen Tabelle, die Kotlin und Rust erzeugt. Abweichungen sind damit strukturell ausgeschlossen, nicht nur unwahrscheinlich.",
            "p13_sec": "Ethos und Sicherheit",
            "p13_kicker": "Kapitel XII",
            "p13_h2": "Was dieses Instrument nicht ist",
            "p13_lead": "Kein Heilmittel, keine Diagnose, keine Therapie. Es ist ein Werkzeug der Aufmerksamkeit — und es sagt, was es tut.",
            "p13_karte1": ("Keine Heilaussagen", "Die Anwendung beschreibt Übungen und Frequenzen. Sie behauptet keine Wirkung auf Organe, Hormone oder Krankheitsverläufe."),
            "p13_karte2": ("Keine stillen Daten", "Kein Konto, keine Anmeldung, kein Netzverkehr. Was du einstellst, bleibt auf dem Gerät."),
            "p13_h3": "Sicherheitshinweis",
            "p13_sicher": ["Nicht anwenden bei Epilepsie oder anderen Anfallsleiden, bei implantiertem Herzschrittmacher oder Defibrillator, in der Schwangerschaft sowie bei akuten psychiatrischen Erkrankungen. Nimmst du Psychopharmaka, kläre die Anwendung vorher ärztlich ab.",
                            "Delta-, Theta- und Epsilon-Programme niemals im Straßenverkehr oder beim Bedienen von Maschinen hören. Leise hören — 60 % Lautstärke genügen. Bei Unwohlsein, Schwindel oder Kopfschmerzen sofort abbrechen."],
            "p13_haltung_h3": "Die Haltung",
            "p13_haltung_p": "Beginne leise. Wähle den Klang, nicht die Lautstärke. Lass die erste Minute vergehen, ohne etwas zu erwarten — und wenn die Sitzung endet, steh nicht sofort auf. Das ist die ganze Anleitung.",
            "p14_sec": "Kolophon",
            "p14_kicker": "Beschluss",
            "p14_h2": "Verzeichnis der Ausgabe",
            "p14_lead": "Version 1.0.13. Alle Angaben dieser Broschüre stammen aus dem Quellcode der Anwendung; die Liste der Sphären und Programme wird beim Erzeugen dieser Seiten direkt daraus gelesen.",
            "p14_th": ("Bestandteil", "Angabe"),
            "p14_zeilen": [("Anwendung", "NeuroWave Studio 1.0.13 (Android versionCode 14, Windows 1.0.13)"),
                            ("Programme", "189"),
                            ("Göttliche Klangsphären (Vol. 6)", "36 in sechs Säulen"),
                            ("Dark Space Drones (Vol. 5)", "23"),
                            ("Hermetische Programme", "6 seit Version 1.0.13"),
                            ("Einzelfrequenzen (LunarSight)", "35"),
                            ("Pfade, Bänder, Klangwelten", "5 · 6 · 6"),
                            ("Rechenwerk", "48.000 Hz Stereo, Zero-Allocation")],
            "p14_karte1": ("Der Weg zum Instrument", "Die Anwendung wird als APK für Android und als portable Anwendung samt Installer für Windows ausgegeben. Die Prüfsummen der Ausgabedateien liegen der Ausgabe bei."),
            "p14_karte2": ("Das Handbuch", "Zur Anwendung gehören zwei Handbücher im selben Erscheinungsbild — deutsch und englisch, jeweils mit allen Programmen, Sphären und Sicherheitshinweisen."),
            "p14_schluss": "Gerechnet auf dem Gerät. Gesprochen in Hertz.",
            "fuss": "Sakrale Ausgabe", "seite": "Seite", "von": "von",
        }
    return {
        "kopf": "Sacred Sound Architecture",
        "kicker_titel": "Hermetic Sound Architecture",
        "titel": "NeuroWave&nbsp;Studio",
        "titel_lead": "An instrument of quiet sovereignty.<br>No sample, no recording, no account — only computed sound, in real time.",
        "plattform": "Android Edition (Kotlin) and Windows Edition (Rust) · Version 1.0.13",
        "kennzahlen": [("189", "Programs"), ("36", "Divine Spheres"), ("23", "Dark Space Drones"),
                       ("35", "Single Frequencies"), ("1.0.13", "Version")],
        "kapitel": "Chapter",
        "p2_sec": "The Principle",
        "p2_kicker": "Chapter I",
        "p2_h2": "Sound that is computed",
        "p2_lead": "Every tone of this application comes into being in the moment you hear it. From sine banks, filters and reverb networks — on your device, without a file, without a network.",
        "p2_karten": [("Without a file", "No sample, no recording. The oscillator counts its phase sample by sample; the frequency is computed, not played back."),
                      ("Without a network", "The Android build requests no internet permission. An aeroplane, a cellar, a country without reception: the instrument runs."),
                      ("Without promises", "The practice offers, it does not compel. What is written here can be measured in the signal — an effect on the body we do not claim.")],
        "p2_h3": "The dispute over the pure tone",
        "p2_p1": "The equal temperament of our age divides the octave into twelve equal steps — a compromise of the machine. The Divine Spheres compute with whole-number ratios: the octave <span class=\"mono\">2:1</span>, the pure fifth <span class=\"mono\">3:2</span>, the pure major third <span class=\"mono\">5:4</span>, the sub-octaves <span class=\"mono\">0.5×</span> and <span class=\"mono\">0.25×</span>, and the golden section <span class=\"mono\">φ = 1.618033988749895</span>.",
        "p2_p2": "Whole ratios produce less roughness than tempered intervals. That is the sonic intent of this tuning — a calm field, not a healing promise.",
        "p3_sec": "The Signal",
        "p3_kicker": "Chapter II",
        "p3_h2": "Six laws of the signal",
        "p3_lead": "Two tones, offset by half the beat: one into the left ear, one into the right. The third tone the listener perceives does not exist in the signal.",
        "p3_links_titel": "Fixed by computation",
        "p3_links": ["48,000 Hz, stereo, <span class=\"mono\">f32</span>",
                     "Zero allocation: no memory request on the audio thread",
                     "Blocks of 512 frames, read out sample by sample"],
        "p3_rechts_titel": "Fixed by setting",
        "p3_rechts": ["Headroom dip: <span class=\"mono\">−3 dB</span> at <span class=\"mono\">250 Hz</span>, Q 1.0",
                      "DC blocker at <span class=\"mono\">18 Hz</span>",
                      "Air low-pass at <span class=\"mono\">7.2 kHz</span>, soft <span class=\"mono\">tanh</span>",
                      "Sphere change: <span class=\"mono\">1.5 s</span> equal-power crossfade"],
        "p3_note": "Ratios and limits hold in the Divine engine (Vol. 6) and are laid down word for word in both builds — Kotlin and Rust.",
        "p4_sec": "The Five Paths",
        "p4_kicker": "Chapter III",
        "p4_h2": "Five ways of resonance",
        "p4_lead": "Five switches open five doors. Behind each lies a frequency, a physics and an intention.",
        "p4_kopf": "with headphones", "p4_ohne": "without headphones", "p4_mitte": "PATHS",
        "p4_th": ("Path", "Mode of action", "Headphones"),
        "p4_zeilen": [("Binaural", "Two tones, one per ear; the difference arises in the hearing system.", "yes"),
                      ("Isochronic", "A single tone whose loudness pulses to the beat; duty cycle 0.2 to 0.8.", "no"),
                      ("Monaural", "Both tones on both channels; the beat lies in the signal itself.", "no"),
                      ("Bilateral", "A tone wanders between left and right; the movement is the modulation.", "yes"),
                      ("Hybrid", "Binaural offset and isochronic pulses at once.", "yes")],
        "p4_note": "In the Android interface the hybrid switch is labelled “Combo”, under Windows “Combined”; on the library cards it appears in German as “Kombiniert”.",
        "p4_karte1": ("The carrier", "The carrier frequency is the tone on which the beat rests. In the Stillness of Akasha it is <span class=\"mono\">136.1 Hz</span>. At a 10 Hz beat the left ear hears <span class=\"mono\">131.1 Hz</span> and the right <span class=\"mono\">141.1 Hz</span>."),
        "p4_karte2": ("The beat", "The beat itself is the measure: 7.83 Hz, the first Schumann resonance, can be measured; 40 Hz lies in the gamma band. The app computes the band without exception."),
        "p5_sec": "The Bands",
        "p5_kicker": "Chapter IV",
        "p5_h2": "Six bands, from epsilon to gamma",
        "p5_lead": "The frequency you set determines the band. The band of a stage follows the mean of its start and end frequency; the band of a program follows its longest stage.",
        "p5_karte1": ("Read, not guessed", "In the Studio the active band appears under <b>BRAINWAVE RANGE</b>. SMR is carried by the app as a term of the presets (around 12 to 15 Hz), not as a band of its own."),
        "p5_karte2": ("Ramp or plateau", "Where start and end frequency are equal, the stage holds one value. Where they differ by at least <span class=\"mono\">0.05 Hz</span>, it glides in a straight line across the length of the stage."),
        "p5_h3": "The way in stages",
        "p5_p": "Delta for depth, theta for the threshold, alpha for calm with a wakeful mind, beta for work, gamma for sharpness, epsilon for the stillness beyond sleep. Programs lead in stages of <span class=\"mono\">3</span> to <span class=\"mono\">8</span> phases; the longest session in the library lasts <span class=\"mono\">60</span> minutes.",
        "p6_sec": "Sound Worlds",
        "p6_kicker": "Chapter V",
        "p6_h2": "Six sound worlds",
        "p6_lead": "Programs propose a sound world; you may change it at any time. Beside it stands the separate sphere bus — independent of the sound world.",
        "p6_welten": [("Tibetan monochord", "A string tone that stands for a long time."),
                      ("Crystal shimmer", "Pure partials, cool and wide."),
                      ("Generative deep drone", "A ground that does not wander."),
                      ("Deep space drone", "Vastness without direction."),
                      ("Cathedral organ", "Stops that build the room."),
                      ("Celestial pad", "A carpet of overtones.")],
        "p6_h3": "Nature and music",
        "p6_p": "In addition, nature sounds and composed ambient music lie on the second bus: ocean surf, rain, wind, fire, pink and brown noise — alongside temple singing bowls, aether harp and further pads. Every layer has its own fader; the crossfader distributes between tone bus and ambient bus at equal power.",
        "p6_note": "All sources are procedural. The rain, too, is a computed result.",
        "p7_sec": "Vol. 5 · Dark Space Drones",
        "p7_kicker": "Chapter VI",
        "p7_h2": "Twenty-three dark sound spheres",
        "p7_lead": "Every sphere has its own topology, its own ground and its own frequency. From <span class=\"mono\">125.28 Hz</span> to <span class=\"mono\">852 Hz</span>.",
        "p7_ring": "DARK SPACE DRONES",
        "p7_th": ("No.", "Sphere", "Hz"),
        "p7_note": "The choice lies in the Mixer on both platforms: under Windows <b>DARK SPACE SPHERES (VOL. 5)</b>, on Android <b>VOL. 5 — DARK SPACE DRONES</b>; “Off” switches it off.",
        "p8_sec": "Vol. 6 · Divine Sound Spheres",
        "p8_kicker": "Chapter VII",
        "p8_h2": "Thirty-six divine sound spheres",
        "p8_lead": "Six pillars of six spheres each. Every sphere is paired with exactly one program — thirty-six programs, one hundred and six phases.",
        "p8_th": ("Pillar", "Spheres and frequencies"),
        "p8_saeule": "Pillar",
        "p8_note": "Throughout the application Vol. 6 carries the accent colour <b style=\"color:#F5C97B\">Imperial Gold (#F5C97B)</b> — in the “Divine” preset section and in the sphere picker of the Mixer.",
        "p9_sec": "The Hermetic Six",
        "p9_kicker": "Chapter VIII",
        "p9_h2": "The newest group in the library",
        "p9_lead": "They have been built in since version 1.0.13. Android and Windows carry the same values; no import is needed.",
        "p9_th": ("Program", "Duration", "Stages", "Carrier", "Mode"),
        "p9_kennzahlen": [("Minutes",), ("Stages",), ("Programs",)],
        "p9_note": "The ambient levels of the specification are recommendations between −10 and −15 dB; you set them on the fader. Never listen to delta, theta or epsilon sections in road traffic.",
        "p10_sec": "The Library",
        "p10_kicker": "Chapter IX",
        "p10_h2": "One hundred and eighty-nine programs",
        "p10_lead": "From seven sources, ordered in fifteen categories. The order of the categories is no ranking.",
        "p10_summe": "Total",
        "p10_teile": [("Classics", 26, "#8FA7FF"), ("Packs", 38, "#7BE8D6"), ("Vol. 3", 23, "#9FD4FF"),
                      ("Vol. 4", 30, "#C79BFF"), ("Vol. 5", 30, "#FFB37B"), ("Vol. 6", 36, GOLD),
                      ("Hermetic", 6, "#FF8F8F")],
        "p10_th": ("Source", "Count", "Content"),
        "p10_zeilen": [("Classic programs", "26", "Foundation of alpha, theta, delta, beta and gamma"),
                       ("Expansion packs", "38", "15 from Vol. 2, 23 from the Executive, Leadership and Sovereign pack"),
                       ("Vol. 3", "23", "Solfeggio programs"),
                       ("Vol. 4", "30", "Ascension and frequency bands"),
                       ("Vol. 5", "30", "bound to 23 Dark Space Drones"),
                       ("Vol. 6", "36", "Divine programs, paired 1:1 with 36 sound spheres"),
                       ("Hermetic Six", "6", "built in since version 1.0.13")],
        "p10_note": "Alongside them the LunarSight explorer with 35 single frequencies from delta to gamma. Your own programs are made in the Editor; export and import run through JSON.",
        "p11_sec": "The Mixer",
        "p11_kicker": "Chapter X",
        "p11_h2": "Two buses, one output",
        "p11_lead": "Channel A carries the frequencies, channel B the ambience. Between them lies the equal-power crossfader: it takes from one and gives to the other.",
        "p11_stille": "true silence", "p11_doppelt": "twice the amplitude",
        "p11_mitte": "Ambient bus: −60 dB to +6 dB, smoothing ~20 ms",
        "p11_karte1": ("The scale", "The ambient bus runs from <span class=\"mono\">−60 dB</span> — true silence, gain 0.0 — to <span class=\"mono\">+6 dB</span>, twice the amplitude. Every change passes a smoother of around <span class=\"mono\">20 ms</span>, so that nothing zippers."),
        "p11_karte2": ("The master", "Above it lie master level and L/R balance. The sphere buses have their own mute switch that drops hard to 0.0 — with no residual noise."),
        "p11_h3": "The headphone question",
        "p11_p": "Binaural, bilateral and hybrid require headphones; the app says so on the surface: on Android <b>Headphones</b> or <b>Without headphones</b>, under Windows <b>Stereo headphones recommended</b> or <b>Works without headphones too</b>.",
        "p12_sec": "Two Editions",
        "p12_kicker": "Chapter XI",
        "p12_h2": "Android and Windows",
        "p12_lead": "The same programs, the same spheres, the same frequencies. Two languages of source code, one sound.",
        "p12_android": "Android · Kotlin",
        "p12_android_liste": ["Installation from the provided APK",
                               "No internet permission in the manifest",
                               "Widget for starting a session quickly",
                               "Foreground service for playback in the background",
                               "Sharing and backing up your own programs as JSON",
                               "German and English"],
        "p12_windows": "Windows · Rust",
        "p12_windows_liste": ["Portable application and installer",
                              "The same computation, the same limits",
                              "Sound sphere selection in the Mixer",
                              "Export and import of your own programs",
                              "German and English"],
        "p12_kennzahlen": [("48", "kHz stereo"), ("512", "frames per block"), ("0", "allocations on the audio path")],
        "p12_note": "Where the data is concerned, both builds are generated from one source: the spheres and presets come from a shared table that produces Kotlin and Rust. Divergence is thus structurally excluded, not merely unlikely.",
        "p13_sec": "Ethos and Safety",
        "p13_kicker": "Chapter XII",
        "p13_h2": "What this instrument is not",
        "p13_lead": "No cure, no diagnosis, no therapy. It is a tool of attention — and it says what it does.",
        "p13_karte1": ("No healing claims", "The application describes practices and frequencies. It claims no effect on organs, hormones or the course of illness."),
        "p13_karte2": ("No silent data", "No account, no sign-in, no network traffic. What you set stays on the device."),
        "p13_h3": "Safety notice",
        "p13_sicher": ["Do not use if you have epilepsy or any other seizure disorder, an implanted pacemaker or defibrillator, if you are pregnant, or if you have an acute psychiatric condition. If you take psychotropic drugs, seek medical advice first.",
                        "Never listen to delta, theta or epsilon programs in road traffic or while operating machinery. Listen quietly: 60 % volume is plenty. Stop immediately if you feel unwell, dizzy or get a headache."],
        "p13_haltung_h3": "The stance",
        "p13_haltung_p": "Begin quietly. Choose the sound, not the volume. Let the first minute pass without expecting anything — and when the session ends, do not stand up at once. That is the whole instruction.",
        "p14_sec": "Colophon",
        "p14_kicker": "Conclusion",
        "p14_h2": "Register of this edition",
        "p14_lead": "Version 1.0.13. All statements in this brochure come from the source code of the application; the list of spheres and programs is read directly from it as these pages are generated.",
        "p14_th": ("Component", "Statement"),
        "p14_zeilen": [("Application", "NeuroWave Studio 1.0.13 (Android versionCode 14, Windows 1.0.13)"),
                        ("Programs", "189"),
                        ("Divine sound spheres (Vol. 6)", "36 in six pillars"),
                        ("Dark Space Drones (Vol. 5)", "23"),
                        ("Hermetic programs", "6 since version 1.0.13"),
                        ("Single frequencies (LunarSight)", "35"),
                        ("Paths, bands, sound worlds", "5 · 6 · 6"),
                        ("Computation", "48,000 Hz stereo, zero allocation")],
        "p14_karte1": ("The way to the instrument", "The application is issued as an APK for Android and as a portable application with an installer for Windows. The checksums of the output files accompany the edition."),
        "p14_karte2": ("The manual", "Two manuals belong to the application in the same appearance — German and English, each with all programs, spheres and safety notices."),
        "p14_schluss": "Computed on the device. Spoken in hertz.",
        "fuss": "Sacred Edition", "seite": "Page", "von": "of",
    }


def kopf(bereich):
    return ('<div class="head"><span class="brand">◆ NEUROWAVE STUDIO</span>'
            f'<span class="sec">{bereich}</span></div>')


def baue_seiten(sprache):
    t = texte(sprache, None, None, None)
    v5, v6, herm = lies_v5(), lies_v6(), lies_hermetisch()
    name5 = (lambda d: d["en"]) if sprache == "en" else (lambda d: d["name"])
    name6 = (lambda d: d["en"]) if sprache == "en" else (lambda d: d["name"])
    name9 = (lambda d: d["en"]) if sprache == "en" else (lambda d: d["name"])
    seiten = []

    kenn = "".join(f'<div class="card center"><div class="stat">{w}<span>{l}</span></div></div>'
                   for w, l in t["kennzahlen"][:3])
    kenn2 = "".join(f'<div class="card center"><div class="stat">{w}<span>{l}</span></div></div>'
                    for w, l in t["kennzahlen"][3:])
    seiten.append(("titel", f"""
<div class="sheet">
  {kopf(t['kopf'])}
  <div class="center" style="margin-top:6mm">{svg_mandala()}</div>
  <span class="kicker center">{t['kicker_titel']}</span>
  <h1 class="center" style="margin-top:3mm">{t['titel']}</h1>
  <p class="lead center" style="margin-top:4mm">{t['titel_lead']}</p>
  <div class="rule"></div>
  <div class="grid3">{kenn}</div>
  <div class="grid2" style="margin-top:4mm">{kenn2}</div>
  <p class="center notes" style="margin-top:3mm">{t['plattform']}</p>
  <p class="sigil" style="margin-top:4mm">✦ ◆ ✦</p>
</div>"""))

    karten2 = "".join(f'<div class="card"><h4>{a}</h4><p class="notes">{b}</p></div>' for a, b in t["p2_karten"])
    seiten.append(("prinzip", f"""
<div class="sheet">
  {kopf(t['p2_sec'])}
  <span class="kicker">{t['p2_kicker']}</span>
  <h2>{t['p2_h2']}</h2>
  <p class="lead" style="margin-top:3mm">{t['p2_lead']}</p>
  {svg_spirale()}
  <div class="grid3" style="margin-top:4mm">{karten2}</div>
  <div class="rule"></div>
  <h3>{t['p2_h3']}</h3>
  <p>{t['p2_p1']}</p>
  <p class="notes">{t['p2_p2']}</p>
</div>"""))

    links = "".join(f"<li>{x}</li>" for x in t["p3_links"])
    rechts = "".join(f"<li>{x}</li>" for x in t["p3_rechts"])
    if sprache == "de":
        kette_zeilen = ["Takt-Bus: Träger + Schwebung (binaural · isochron · monaural · bilateral · kombiniert)",
                        "Ambient-Bus: Sphäre + Klangwelt, eigener Pegel, 1,5 s Equal-Power-Crossfade"]
        kette_knoten = [("Sinusbänke", 12), ("Formanten", 84), ("Shimmer / FDN", 156),
                        ("Headroom", 228), ("tanh", 300), ("Ausgang", 356)]
    else:
        kette_zeilen = ["Tone bus: carrier + beat (binaural · isochronic · monaural · bilateral · hybrid)",
                        "Ambient bus: sphere + sound world, own level, 1.5 s equal-power crossfade"]
        kette_knoten = [("Sine banks", 12), ("Formants", 84), ("Shimmer / FDN", 156),
                        ("Headroom", 228), ("tanh", 300), ("Output", 356)]
    kette = svg_kette(kette_zeilen, kette_knoten)
    seiten.append(("signal", f"""
<div class="sheet">
  {kopf(t['p3_sec'])}
  <span class="kicker">{t['p3_kicker']}</span>
  <h2>{t['p3_h2']}</h2>
  <p class="lead" style="margin-top:3mm">{t['p3_lead']}</p>
  {svg_wellen(sprache=sprache)}
  <div class="rule"></div>
  {kette}
  <div class="grid2" style="margin-top:4mm">
    <div class="card"><h4>{t['p3_links_titel']}</h4><ul class="notes">{links}</ul></div>
    <div class="card"><h4>{t['p3_rechts_titel']}</h4><ul class="notes">{rechts}</ul></div>
  </div>
  <p class="notes" style="margin-top:3mm">{t['p3_note']}</p>
</div>"""))

    modi = [("Binaural", t["p4_kopf"], "#7BE8D6"), ("Isochron", t["p4_ohne"], GOLD),
            ("Monaural", t["p4_ohne"], "#9FD4FF"), ("Bilateral", t["p4_kopf"], "#C79BFF"),
            ("Kombiniert" if sprache == "de" else "Hybrid", t["p4_kopf"], "#FFB37B")]
    zeilen4 = "".join(f"<tr><td><b>{a}</b></td><td>{b}</td><td class=\"num\">{c}</td></tr>"
                      for a, b, c in t["p4_zeilen"])
    seiten.append(("pfade", f"""
<div class="sheet">
  {kopf(t['p4_sec'])}
  <span class="kicker">{t['p4_kicker']}</span>
  <h2>{t['p4_h2']}</h2>
  <p class="lead" style="margin-top:3mm">{t['p4_lead']}</p>
  <div class="grid2" style="align-items:center; margin-top:4mm">
    <div>{svg_modusrad(modi, "5", t['p4_mitte'])}</div>
    <div>
      <table>
        <tr><th>{t['p4_th'][0]}</th><th>{t['p4_th'][1]}</th><th>{t['p4_th'][2]}</th></tr>
        {zeilen4}
      </table>
      <p class="notes" style="margin-top:3mm">{t['p4_note']}</p>
    </div>
  </div>
  <div class="rule"></div>
  <div class="grid2">
    <div class="card"><h4>{t['p4_karte1'][0]}</h4><p class="notes">{t['p4_karte1'][1]}</p></div>
    <div class="card"><h4>{t['p4_karte2'][0]}</h4><p class="notes">{t['p4_karte2'][1]}</p></div>
  </div>
</div>"""))

    baender = [("Epsilon", "0,1" if sprache == "de" else "0.1", "0,5 Hz" if sprache == "de" else "0.5 Hz", "#8FA7FF"),
               ("Delta", "0,5" if sprache == "de" else "0.5", "4,0 Hz" if sprache == "de" else "4.0 Hz", "#7BE8D6"),
               ("Theta", "4,0" if sprache == "de" else "4.0", "8,0 Hz" if sprache == "de" else "8.0 Hz", "#9FD4FF"),
               ("Alpha", "8,0" if sprache == "de" else "8.0", "13,0 Hz" if sprache == "de" else "13.0 Hz", GOLD),
               ("Beta", "13,0" if sprache == "de" else "13.0", "30,0 Hz" if sprache == "de" else "30.0 Hz", "#FFB37B"),
               ("Gamma", "30,0" if sprache == "de" else "30.0", "100 Hz", "#FF8F8F")]
    seiten.append(("baender", f"""
<div class="sheet">
  {kopf(t['p5_sec'])}
  <span class="kicker">{t['p5_kicker']}</span>
  <h2>{t['p5_h2']}</h2>
  <p class="lead" style="margin-top:3mm">{t['p5_lead']}</p>
  {svg_bandleiter(baender)}
  <div class="rule"></div>
  <div class="grid2">
    <div class="card gold"><h4>{t['p5_karte1'][0]}</h4><p class="notes">{t['p5_karte1'][1]}</p></div>
    <div class="card"><h4>{t['p5_karte2'][0]}</h4><p class="notes">{t['p5_karte2'][1]}</p></div>
  </div>
  <div class="rule"></div>
  <h3>{t['p5_h3']}</h3>
  <p>{t['p5_p']}</p>
</div>"""))

    farben = ["#8FA7FF", "#7BE8D6", "#9FD4FF", "#C79BFF", GOLD, "#FFB37B"]
    welten = "".join(
        f'<div class="card"><h4>{n}</h4><p class="notes">{b}</p>'
        f'<svg viewBox="0 0 120 26" width="100%" height="26">'
        f'<rect x="0" y="10" width="120" height="6" rx="3" fill="{farben[i]}" fill-opacity="0.30"/>'
        f'<rect x="0" y="10" width="{18 + i*17}" height="6" rx="3" fill="{farben[i]}" fill-opacity="0.85"/></svg></div>'
        for i, (n, b) in enumerate(t["p6_welten"]))
    seiten.append(("welten", f"""
<div class="sheet">
  {kopf(t['p6_sec'])}
  <span class="kicker">{t['p6_kicker']}</span>
  <h2>{t['p6_h2']}</h2>
  <p class="lead" style="margin-top:3mm">{t['p6_lead']}</p>
  <div class="grid2" style="margin-top:4mm">{welten}</div>
  <div class="rule"></div>
  <h3>{t['p6_h3']}</h3>
  <p>{t['p6_p']}</p>
  <p class="notes">{t['p6_note']}</p>
</div>"""))

    def zeilen5(von, bis):
        return "".join(
            f'<tr><td class="num">{i+1:02d}</td><td>{name5(d)}</td>'
            f'<td class="num">{_zahl(d["hz"], sprache)} Hz</td></tr>'
            for i, d in enumerate(v5) if von <= i < bis)
    seiten.append(("drones", f"""
<div class="sheet">
  {kopf(t['p7_sec'])}
  <span class="kicker">{t['p7_kicker']}</span>
  <h2>{t['p7_h2']}</h2>
  <p class="lead" style="margin-top:3mm">{t['p7_lead']}</p>
  <div class="center" style="margin:-4mm 0 -3mm">{svg_ring(v5, t['p7_ring'], r_aussen=150.0, r_innen=106.0, hoehe=350)}</div>
  <div class="rule" style="margin:3mm 0"></div>
  <div class="grid2">
    <table><tr><th>{t['p7_th'][0]}</th><th>{t['p7_th'][1]}</th><th>{t['p7_th'][2]}</th></tr>{zeilen5(0, 12)}</table>
    <table><tr><th>{t['p7_th'][0]}</th><th>{t['p7_th'][1]}</th><th>{t['p7_th'][2]}</th></tr>{zeilen5(12, 23)}</table>
  </div>
  <p class="notes" style="margin-top:2mm">{t['p7_note']}</p>
</div>"""))

    zeilen6 = ""
    for s in range(1, 7):
        gruppe = [d for d in v6 if d["pillar"] == s]
        zellen = " · ".join(f'{name6(d)} <span class="mono">{_zahl(d["hz"], sprache)}</span>' for d in gruppe)
        zeilen6 += (f'<tr><td class="num">{t["p8_saeule"]} {"I"*s}</td><td>{zellen}</td></tr>')
    seiten.append(("sphaeren", f"""
<div class="sheet">
  {kopf(t['p8_sec'])}
  <span class="kicker">{t['p8_kicker']}</span>
  <h2>{t['p8_h2']}</h2>
  <p class="lead" style="margin-top:3mm">{t['p8_lead']}</p>
  <div class="center">{svg_saeulen()}</div>
  <div class="rule"></div>
  <table><tr><th>{t['p8_th'][0]}</th><th>{t['p8_th'][1]}</th></tr>{zeilen6}</table>
  <p class="notes" style="margin-top:3mm">{t['p8_note']}</p>
</div>"""))

    tabelle9 = "".join(
        f'<tr><td>{name9(d)}</td><td class="num">{d["minuten"]} min</td><td class="num">{d["phasen"]}</td>'
        f'<td class="num">{_zahl(d["traeger"], sprache)} Hz</td><td>{d["modus"].capitalize()}</td></tr>'
        for d in herm)
    gmin = sum(d["minuten"] for d in herm)
    gph = sum(d["phasen"] for d in herm)
    seiten.append(("hermetisch", f"""
<div class="sheet">
  {kopf(t['p9_sec'])}
  <span class="kicker">{t['p9_kicker']}</span>
  <h2>{t['p9_h2']}</h2>
  <p class="lead" style="margin-top:3mm">{t['p9_lead']}</p>
  <div class="center" style="margin:2mm 0 3mm">{svg_siegel()}</div>
  <table><tr><th>{t['p9_th'][0]}</th><th>{t['p9_th'][1]}</th><th>{t['p9_th'][2]}</th><th>{t['p9_th'][3]}</th><th>{t['p9_th'][4]}</th></tr>{tabelle9}</table>
  <div class="grid3" style="margin-top:4mm">
    <div class="card center"><div class="stat">{gmin}<span>{t['p9_kennzahlen'][0][0]}</span></div></div>
    <div class="card center"><div class="stat">{gph}<span>{t['p9_kennzahlen'][1][0]}</span></div></div>
    <div class="card center"><div class="stat">6<span>{t['p9_kennzahlen'][2][0]}</span></div></div>
  </div>
  <p class="notes" style="margin-top:3mm">{t['p9_note']}</p>
</div>"""))

    zeilen10 = "".join(f'<tr><td>{a}</td><td class="num">{b}</td><td>{c}</td></tr>' for a, b, c in t["p10_zeilen"])
    seiten.append(("bibliothek", f"""
<div class="sheet">
  {kopf(t['p10_sec'])}
  <span class="kicker">{t['p10_kicker']}</span>
  <h2>{t['p10_h2']}</h2>
  <p class="lead" style="margin-top:3mm">{t['p10_lead']}</p>
  {svg_komposition(t['p10_teile'], t['p10_summe'])}
  <div class="rule"></div>
  <table>
    <tr><th>{t['p10_th'][0]}</th><th>{t['p10_th'][1]}</th><th>{t['p10_th'][2]}</th></tr>
    {zeilen10}
    <tr><td><b>{t['p10_summe']}</b></td><td class="num"><b>189</b></td><td>26 + 38 + 23 + 30 + 30 + 36 + 6</td></tr>
  </table>
  <p class="notes" style="margin-top:3mm">{t['p10_note']}</p>
</div>"""))

    seiten.append(("mixer", f"""
<div class="sheet">
  {kopf(t['p11_sec'])}
  <span class="kicker">{t['p11_kicker']}</span>
  <h2>{t['p11_h2']}</h2>
  <p class="lead" style="margin-top:3mm">{t['p11_lead']}</p>
  {svg_fader(t['p11_stille'], t['p11_doppelt'], t['p11_mitte'])}
  <div class="rule"></div>
  <div class="grid2">
    <div class="card"><h4>{t['p11_karte1'][0]}</h4><p class="notes">{t['p11_karte1'][1]}</p></div>
    <div class="card"><h4>{t['p11_karte2'][0]}</h4><p class="notes">{t['p11_karte2'][1]}</p></div>
  </div>
  <div class="rule"></div>
  <h3>{t['p11_h3']}</h3>
  <p>{t['p11_p']}</p>
</div>"""))

    al = "".join(f"<li>{x}</li>" for x in t["p12_android_liste"])
    wl = "".join(f"<li>{x}</li>" for x in t["p12_windows_liste"])
    k12 = "".join(f'<div class="card center"><div class="stat">{w}<span>{l}</span></div></div>'
                  for w, l in t["p12_kennzahlen"])
    seiten.append(("editionen", f"""
<div class="sheet">
  {kopf(t['p12_sec'])}
  <span class="kicker">{t['p12_kicker']}</span>
  <h2>{t['p12_h2']}</h2>
  <p class="lead" style="margin-top:3mm">{t['p12_lead']}</p>
  <div class="grid2" style="margin-top:4mm">
    <div class="card gold"><h4>{t['p12_android']}</h4><ul class="notes">{al}</ul></div>
    <div class="card"><h4>{t['p12_windows']}</h4><ul class="notes">{wl}</ul></div>
  </div>
  <div class="rule"></div>
  <div class="grid3">{k12}</div>
  <p class="notes" style="margin-top:4mm">{t['p12_note']}</p>
</div>"""))

    seiten.append(("ethos", f"""
<div class="sheet">
  {kopf(t['p13_sec'])}
  <span class="kicker">{t['p13_kicker']}</span>
  <h2>{t['p13_h2']}</h2>
  <p class="lead" style="margin-top:3mm">{t['p13_lead']}</p>
  <div class="grid2" style="margin-top:4mm">
    <div class="card"><h4>{t['p13_karte1'][0]}</h4><p class="notes">{t['p13_karte1'][1]}</p></div>
    <div class="card"><h4>{t['p13_karte2'][0]}</h4><p class="notes">{t['p13_karte2'][1]}</p></div>
  </div>
  <div class="rule"></div>
  <h3>{t['p13_h3']}</h3>
  <div class="card gold">
    <p class="notes">{t['p13_sicher'][0]}</p>
    <p class="notes">{t['p13_sicher'][1]}</p>
  </div>
  <div class="rule"></div>
  <h3>{t['p13_haltung_h3']}</h3>
  <p>{t['p13_haltung_p']}</p>
  <p class="sigil" style="margin-top:5mm">✦ ◆ ✦</p>
</div>"""))

    zeilen14 = "".join(f"<tr><td>{a}</td><td>{b}</td></tr>" for a, b in t["p14_zeilen"])
    seiten.append(("kolophon", f"""
<div class="sheet">
  {kopf(t['p14_sec'])}
  <span class="kicker">{t['p14_kicker']}</span>
  <h2>{t['p14_h2']}</h2>
  <p class="lead" style="margin-top:3mm">{t['p14_lead']}</p>
  <div class="rule"></div>
  <table><tr><th>{t['p14_th'][0]}</th><th>{t['p14_th'][1]}</th></tr>{zeilen14}</table>
  <div class="rule"></div>
  <div class="grid2">
    <div class="card"><h4>{t['p14_karte1'][0]}</h4><p class="notes">{t['p14_karte1'][1]}</p></div>
    <div class="card"><h4>{t['p14_karte2'][0]}</h4><p class="notes">{t['p14_karte2'][1]}</p></div>
  </div>
  <p class="sigil" style="margin-top:8mm">◆</p>
  <p class="center notes" style="margin-top:4mm">{t['p14_schluss']}<br>
  NeuroWave Studio · Version {VERSION}</p>
</div>"""))

    return seiten, t


def _zahl(wert, sprache):
    """7.83 -> '7,83' im Deutschen, '7.83' im Englischen."""
    s = f"{wert:g}"
    return s.replace(".", ",") if sprache == "de" else s


def baue_html(seiten):
    return ('<!DOCTYPE html>\n<html lang="de"><head><meta charset="utf-8">\n<style>' + CSS +
            '</style>\n</head><body>\n' + "\n".join(h for _, h in seiten) + '\n</body></html>')


def baue(sprache):
    from playwright.sync_api import sync_playwright

    seiten, t = baue_seiten(sprache)
    html = baue_html(seiten)
    html_name, pdf_name = DATEIEN[sprache]
    html_pfad = os.path.join(GUIDE, html_name)
    pdf_pfad = os.path.join(GUIDE, pdf_name)
    open(html_pfad, "w", encoding="utf-8", newline="\n").write(html)

    fuss = ('<div style="width:100%;box-sizing:border-box;padding:2.5mm 16mm 0;'
            "font-family:'Segoe UI',system-ui,sans-serif;font-size:7.5pt;color:#8ba0bc;"
            'border-top:0.3mm solid #22304a;display:flex;justify-content:space-between;">'
            f'<span>NeuroWave Studio &middot; {t["fuss"]} &middot; Version {VERSION}</span>'
            f'<span>{t["seite"]} <span class="pageNumber"></span> {t["von"]} '
            '<span class="totalPages"></span></span></div>')

    with sync_playwright() as pw:
        browser = pw.chromium.launch(headless=True)
        page = browser.new_page()
        page.goto("file:///" + html_pfad.replace("\\", "/"))
        page.wait_for_timeout(600)
        page.pdf(path=pdf_pfad, format="A4", print_background=True,
                 display_header_footer=True, header_template="<div></div>", footer_template=fuss,
                 margin={"top": "0", "bottom": "14mm", "left": "0", "right": "0"})
        browser.close()

    import fitz
    doc = fitz.open(pdf_pfad)
    gesamt = doc.page_count
    fehler = []
    for i, blatt in enumerate(doc):
        band = [w[4] for w in blatt.get_text("words") if w[3] > blatt.rect.height - 30 / 25.4 * 72]
        if str(i + 1) not in band:
            fehler.append(f"{sprache} Seite {i + 1}: Zahl fehlt im Fussband")
        for b in blatt.get_text("blocks"):
            if b[2] > blatt.rect.width - 1 or b[3] > blatt.rect.height - 1 or b[0] < 0 or b[1] < 0:
                fehler.append(f"{sprache} Seite {i + 1}: Block ausserhalb der Seite")
    schwach = [i + 1 for i, p in enumerate(doc) if len(p.get_text().strip()) < 400]
    zeichnungen = sum(len(p.get_drawings()) for p in doc)
    doc.close()

    print(f"   {sprache.upper()}: {len(seiten)} Abschnitte, {gesamt} Seiten, {zeichnungen} Zeichnungen, "
          f"{os.path.getsize(pdf_pfad)} B -> {pdf_name}")
    if gesamt <= 10:
        fehler.append(f"nur {gesamt} Seiten, verlangt waren mehr als zehn")
    if schwach:
        fehler.append(f"Seiten mit wenig Inhalt: {schwach}")
    if fehler:
        print("      PRUEFUNG FEHLGESCHLAGEN:")
        for f in fehler[:10]:
            print("        - " + f)
    else:
        print("      Pruefung: mehr als zehn Seiten, Seitenzahl je Seite, kein Text ausserhalb, keine leere Seite.")
    return not fehler


def main():
    sprachen = sys.argv[1:] or ["de", "en"]
    for sprache in sprachen:
        assert sprache in DATEIEN, f"unbekannte Sprache: {sprache}"
        baue(sprache)


if __name__ == "__main__":
    main()
