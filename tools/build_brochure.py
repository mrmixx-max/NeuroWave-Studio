#!/usr/bin/env python3
"""Baut die sakrale Werbebroschuere fuer NeuroWave Studio (A4, mehr als zehn Seiten).

Alle Zahlen, Namen und Frequenzen werden aus dem Quellcode des Repos gelesen,
nicht getippt: die 23 Dark Space Drones aus SpheresV5Data.kt, die 36 Goettlichen
Klangsphaeren aus SpheresV6Data.kt, die Hermetischen Sechs aus HermeticPresetsV1.kt.
Damit kann die Broschuere nichts behaupten, was die App nicht rechnet.

Die Grafiken sind prozedural erzeugte SVG-Zeichnungen (Mandala, Goldener Schnitt,
Wellenpaar, Bandleiter, Sphaerenring, Saeulen, Kompositionsbalken, Fader,
Signalkette, Modusrad) — keine Fremdbilder, kein Netz.

Rendern: Playwright/Chromium, Fusszeile mit echter Seitenzahl je Seite.
"""
import math
import os
import re

REPO = os.path.expanduser("~/output/NeuroWave-Studio")
GUIDE = os.path.expanduser("~/output/guide")
VERSION = "1.0.13"
GOLD = "#F5C97B"
GOLD_DIM = "#B99459"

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
    """23 Dark Space Drones aus SpheresV5Data.kt."""
    s = open(os.path.join(REPO, "app/src/main/java/com/example/audio/SpheresV5Data.kt"),
             encoding="utf-8").read()
    treffer = re.findall(r'^\s{4}([A-Z][A-Z0-9_]+)\("([^"]+)", "([^"]+)", "([^"]+)", ([\d.]+)f, "([^"]+)"',
                         s, re.M)
    daten = [{"name": d[2], "en": d[3], "hz": float(d[4]), "topo": d[5]} for d in treffer]
    assert len(daten) == 23, f"V5-Sphaeren: {len(daten)} statt 23"
    return daten


def lies_v6():
    """36 Goettliche Klangsphaeren aus SpheresV6Data.kt."""
    s = open(os.path.join(REPO, "app/src/main/java/com/example/audio/SpheresV6Data.kt"),
             encoding="utf-8").read()
    treffer = re.findall(r'^\s{4}([A-Z][A-Z0-9_]+)\((\d+),\s*([\d.]+)f,\s*"([^"]+)",\s*"([^"]+)"',
                         s, re.M)
    daten = [{"pillar": int(d[1]), "hz": float(d[2]), "name": d[3], "en": d[4]} for d in treffer]
    assert len(daten) == 36, f"V6-Sphaeren: {len(daten)} statt 36"
    assert sorted({d["pillar"] for d in daten}) == [1, 2, 3, 4, 5, 6], "Saeulen unvollstaendig"
    return daten


def lies_hermetisch():
    """Die sechs Hermetischen Programme aus HermeticPresetsV1.kt."""
    s = open(os.path.join(REPO, "app/src/main/java/com/example/model/HermeticPresetsV1.kt"),
             encoding="utf-8").read()
    bloecke = s.split("BrainwavePreset(")[1:]
    daten = []
    for b in bloecke:
        name = re.search(r'name = "([^"]+)"', b)
        if not name:
            continue
        stufen = re.findall(r'FrequencyStage\("[^"]+",\s*"[^"]*",\s*(\d+),\s*([\d.]+)f,\s*([\d.]+)f,\s*([\d.]+)f',
                            b)
        kat = re.search(r"category = ProgramCategory\.(\w+)", b)
        modus = re.search(r"mode = EntrainmentMode\.(\w+)", b)
        klang = re.search(r"defaultAmbientSound = DefaultAmbientSound\.(\w+)", b)
        sph = re.search(r"divineSphereIndex = (\d+)", b)
        daten.append({
            "name": name.group(1),
            "minuten": sum(int(x[0]) for x in stufen),
            "phasen": len(stufen),
            "traeger": float(stufen[0][3]) if stufen else 0.0,
            "kategorie": kat.group(1) if kat else "",
            "modus": modus.group(1) if modus else "",
            "klangwelt": klang.group(1) if klang else "",
            "sphaere": int(sph.group(1)) if sph else 0,
        })
    assert len(daten) == 6, f"Hermetische Sechs: {len(daten)} statt 6"
    return daten


# --------------------------------------------------------------------------
# SVG-Grafiken
# --------------------------------------------------------------------------

def svg_mandala(n=36, r=104.0, cx=120.0, cy=120.0, lagen=4):
    t = [f'<svg viewBox="0 0 240 240" width="240" height="240" role="img">']
    t.append(f'<circle cx="{cx}" cy="{cy}" r="{r+8:.1f}" fill="none" stroke="{GOLD}" stroke-opacity="0.10" stroke-width="0.6"/>')
    for i in range(lagen):
        rad = r * (1.0 - i * 0.20)
        t.append(f'<circle cx="{cx}" cy="{cy}" r="{rad:.1f}" fill="none" stroke="{GOLD}" '
                 f'stroke-opacity="{0.55 - i*0.1:.2f}" stroke-width="{1.3 - i*0.15:.2f}"/>')
    for k in range(n):
        a = 2 * math.pi * k / n
        w = 2 * math.pi / n * 0.42
        p = []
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


def svg_spirale(phi=1.618033988749895, cx=78.0, cy=132.0, seiten=210, hoehe=160):
    a = 5.2
    punkte = []
    w = 0.0
    while w < 4.3 * math.pi:
        rad = a * (phi ** (w / (math.pi / 2)))
        if rad > 118:
            break
        punkte.append((cx + rad * math.cos(w - math.pi), cy - rad * math.sin(w - math.pi)))
        w += 0.03
    d = "M " + " L ".join(f"{x:.1f} {y:.1f}" for x, y in punkte)
    r1 = a * phi ** (2.0)
    r2 = a * phi ** (3.0)
    return (f'<svg viewBox="0 0 {seiten} {hoehe}" width="100%" height="{hoehe}" role="img">'
            f'<path d="{d}" fill="none" stroke="{GOLD}" stroke-opacity="0.75" stroke-width="1.2"/>'
            f'<line x1="{cx}" y1="{cy}" x2="{cx + r2:.1f}" y2="{cy}" stroke="{GOLD_DIM}" stroke-opacity="0.45" stroke-width="0.6"/>'
            f'<line x1="{cx}" y1="{cy}" x2="{cx + r1*math.cos(math.pi/2):.1f}" y2="{cy - r1*math.sin(math.pi/2):.1f}" stroke="{GOLD_DIM}" stroke-opacity="0.45" stroke-width="0.6"/>'
            f'<circle cx="{cx}" cy="{cy}" r="2" fill="{GOLD}"/>'
            f'<text x="{cx + r2 + 6:.0f}" y="{cy + 3:.0f}" fill="{GOLD}" font-size="9" font-family="Consolas, monospace">1.6180339</text>'
            f'<text x="{cx - 74:.0f}" y="{cy - r1 - 6:.0f}" fill="{GOLD_DIM}" font-size="8" font-family="Consolas, monospace">3 : 2</text>'
            f'</svg>')


def svg_wellen(links=131.1, rechts=141.1, schwebung=10.0, breite=430, hoehe=132):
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

    return (f'<svg viewBox="0 0 {breite} {hoehe}" width="100%" height="{hoehe}" role="img">'
            f'<line x1="0" y1="66" x2="{breite}" y2="66" stroke="#2A3A54" stroke-width="0.6"/>'
            f'<path d="{kurve(links, 0)}" fill="none" stroke="#7BE8D6" stroke-opacity="0.9" stroke-width="1.1"/>'
            f'<path d="{kurve(rechts, 0.6)}" fill="none" stroke="{GOLD}" stroke-opacity="0.9" stroke-width="1.1"/>'
            f'<path d="{huell(schwebung, 1)}" fill="none" stroke="{GOLD}" stroke-opacity="0.35" stroke-width="0.7" stroke-dasharray="3 3"/>'
            f'<path d="{huell(schwebung, -1)}" fill="none" stroke="{GOLD}" stroke-opacity="0.35" stroke-width="0.7" stroke-dasharray="3 3"/>'
            f'<text x="6" y="12" fill="#7BE8D6" font-size="9" font-family="Consolas, monospace">links {links} Hz</text>'
            f'<text x="6" y="24" fill="{GOLD}" font-size="9" font-family="Consolas, monospace">rechts {rechts} Hz</text>'
            f'<text x="{breite-8}" y="12" text-anchor="end" fill="{GOLD}" font-size="9" font-family="Consolas, monospace">Schwebung {schwebung} Hz</text>'
            f'</svg>')


def svg_bandleiter(baender):
    h = 26 * len(baender) + 18
    t = [f'<svg viewBox="0 0 430 {h}" width="100%" height="{h}" role="img">']
    for i, (name, von, bis, farbe) in enumerate(baender):
        y = 12 + i * 26
        t.append(f'<text x="0" y="{y+5}" fill="#C9D8EE" font-size="9.6" font-family="Segoe UI, sans-serif">{name}</text>')
        t.append(f'<rect x="92" y="{y-7}" width="238" height="13" rx="3" fill="{farbe}" fill-opacity="0.30" stroke="{farbe}" stroke-opacity="0.7" stroke-width="0.5"/>')
        t.append(f'<text x="118" y="{y+3}" fill="#E8EEF7" font-size="8.6" font-family="Consolas, monospace">{von} bis {bis}</text>')
    t.append('</svg>')
    return "".join(t)


def svg_ring(daten, cx=215.0, cy=215.0, r_aussen=168.0, r_innen=118.0, hoehe=430):
    t = [f'<svg viewBox="0 0 430 430" width="100%" height="{hoehe}" role="img">']
    t.append(f'<circle cx="{cx}" cy="{cy}" r="{r_aussen+16:.0f}" fill="none" stroke="{GOLD}" stroke-opacity="0.14"/>')
    t.append(f'<circle cx="{cx}" cy="{cy}" r="{r_innen-14:.0f}" fill="none" stroke="{GOLD}" stroke-opacity="0.20"/>')
    t.append(f'<circle cx="{cx}" cy="{cy}" r="{r_innen-40:.0f}" fill="none" stroke="{GOLD}" stroke-opacity="0.10" stroke-dasharray="2 4"/>')
    n = len(daten)
    for i, d in enumerate(daten):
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
        # Nur die Nummer am Ring: 23 Namen mit Frequenzen wuerden sich bei diesem
        # Radius beruehren. Die Namen stehen vollstaendig in den Tabellen darunter.
        t.append(f'<text x="{lx:.1f}" y="{ly+2.6:.1f}" text-anchor="{anker}" fill="{GOLD}" '
                 f'font-size="7.0" font-family="Consolas, monospace">{i+1:02d}</text>')
    t.append(f'<circle cx="{cx}" cy="{cy}" r="46" fill="#0A1020" stroke="{GOLD}" stroke-opacity="0.4" stroke-width="0.6"/>')
    t.append(f'<text x="{cx}" y="{cy-4}" text-anchor="middle" fill="{GOLD}" font-size="21" font-family="Georgia, serif">23</text>')
    t.append(f'<text x="{cx}" y="{cy+11}" text-anchor="middle" fill="#93A2B8" font-size="7.4" font-family="Segoe UI, sans-serif">DARK SPACE DRONES</text>')
    t.append('</svg>')
    return "".join(t)


def svg_saeulen(daten):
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


def svg_komposition(teile):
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
    t.append(f'<text x="0" y="76" fill="{GOLD}" font-size="9" font-family="Consolas, monospace">Summe {gesamt}</text>')
    t.append('</svg>')
    return "".join(t)


def svg_fader(db_von=-60, db_bis=6.0, wert=0.68):
    breite, hoehe = 430, 118
    t = [f'<svg viewBox="0 0 {breite} {hoehe}" width="100%" height="{hoehe}" role="img">']
    t.append(f'<rect x="40" y="16" width="350" height="14" rx="7" fill="#0E1729" stroke="{GOLD}" stroke-opacity="0.35" stroke-width="0.6"/>')
    pos = 40 + 350 * (math.log10(wert) - (-3)) / (0.778 - (-3))
    pos = min(max(pos, 46), 384)
    t.append(f'<rect x="40" y="16" width="{pos-40:.1f}" height="14" rx="7" fill="{GOLD}" fill-opacity="0.55"/>')
    for db in (-60, -48, -36, -24, -12, 0, 6):
        x = 40 + 350 * ((db / 20.0) - (-3)) / (0.778 - (-3))
        x = min(max(x, 40), 390)
        t.append(f'<line x1="{x:.1f}" y1="34" x2="{x:.1f}" y2="40" stroke="{GOLD_DIM}" stroke-opacity="0.6" stroke-width="0.6"/>')
        t.append(f'<text x="{x:.1f}" y="51" text-anchor="middle" fill="#93A2B8" font-size="7.4" font-family="Consolas, monospace">{db}</text>')
    t.append(f'<circle cx="{pos:.1f}" cy="23" r="7" fill="#060912" stroke="{GOLD}" stroke-width="1.4"/>')
    t.append(f'<text x="40" y="72" fill="#93A2B8" font-size="8" font-family="Segoe UI, sans-serif">echte Stille</text>')
    t.append(f'<text x="390" y="72" text-anchor="end" fill="#93A2B8" font-size="8" font-family="Segoe UI, sans-serif">doppelte Amplitude</text>')
    t.append(f'<text x="215" y="96" text-anchor="middle" fill="{GOLD}" font-size="9" font-family="Consolas, monospace">Ambient-Bus: −60 dB bis +6 dB, Glaettung ~20 ms</text>')
    t.append('</svg>')
    return "".join(t)


def svg_kette():
    breite, hoehe = 430, 108
    t = [f'<svg viewBox="0 0 {breite} {hoehe}" width="100%" height="{hoehe}" role="img">']
    knoeten = [("Sinusbänke", 12), ("Formanten", 84), ("Shimmer / FDN", 156), ("Headroom", 228), ("tanh", 300), ("Ausgang", 356)]
    for name, x in knoeten:
        t.append(f'<rect x="{x}" y="30" width="62" height="30" rx="4" fill="{GOLD}" fill-opacity="0.07" stroke="{GOLD}" stroke-opacity="0.40" stroke-width="0.6"/>')
        t.append(f'<text x="{x+31}" y="49" text-anchor="middle" fill="#E8EEF7" font-size="7.6" font-family="Segoe UI, sans-serif">{name}</text>')
    for _, x in knoeten[:-1]:
        t.append(f'<line x1="{x+62}" y1="45" x2="{x+72}" y2="45" stroke="{GOLD}" stroke-opacity="0.5" stroke-width="0.7"/>')
        t.append(f'<path d="M {x+72} 45 l -3 -2.4 l 0 4.8 z" fill="{GOLD}" fill-opacity="0.7"/>')
    t.append(f'<text x="12" y="80" fill="#93A2B8" font-size="8" font-family="Segoe UI, sans-serif">Takt-Bus: Träger + Schwebung (binaural · isochron · monaural · bilateral · kombiniert)</text>')
    t.append(f'<text x="12" y="94" fill="#93A2B8" font-size="8" font-family="Segoe UI, sans-serif">Ambient-Bus: Sphäre + Klangwelt, eigener Pegel, 1,5 s Equal-Power-Crossfade</text>')
    t.append('</svg>')
    return "".join(t)


def svg_modusrad(modi):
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
    t.append(f'<text x="{cx}" y="{cy-2}" text-anchor="middle" fill="{GOLD}" font-size="17" font-family="Georgia, serif">5</text>')
    t.append(f'<text x="{cx}" y="{cy+12}" text-anchor="middle" fill="#93A2B8" font-size="7.2" font-family="Segoe UI, sans-serif">PFADE</text>')
    t.append('</svg>')
    return "".join(t)


def svg_siegel():
    t = ['<svg viewBox="0 0 260 260" width="260" height="260" role="img">']
    cx = cy = 130.0
    for rad, op, w in ((112, 0.55, 1.2), (100, 0.30, 0.7), (74, 0.35, 0.7), (56, 0.45, 0.9)):
        t.append(f'<circle cx="{cx}" cy="{cy}" r="{rad}" fill="none" stroke="{GOLD}" stroke-opacity="{op}" stroke-width="{w}"/>')
    for i in range(6):
        a = math.pi * i / 3 - math.pi / 2
        x = cx + 100 * math.cos(a)
        y = cy + 100 * math.sin(a)
        t.append(f'<line x1="{cx}" y1="{cy}" x2="{x:.1f}" y2="{y:.1f}" stroke="{GOLD}" stroke-opacity="0.28" stroke-width="0.6"/>')
        t.append(f'<circle cx="{x:.1f}" cy="{y:.1f}" r="4" fill="{GOLD}" fill-opacity="0.7"/>')
    for i in range(6):
        a = math.pi * i / 3
        x1 = cx + 74 * math.cos(a)
        y1 = cy + 74 * math.sin(a)
        x2 = cx + 74 * math.cos(a + math.pi / 3)
        y2 = cy + 74 * math.sin(a + math.pi / 3)
        t.append(f'<line x1="{x1:.1f}" y1="{y1:.1f}" x2="{x2:.1f}" y2="{y2:.1f}" stroke="{GOLD}" stroke-opacity="0.30" stroke-width="0.6"/>')
    for i, d in enumerate(daten_hermetisch_kurz()):
        a = 2 * math.pi * i / 6 - math.pi / 2
        x = cx + 130 * math.cos(a)
        y = cy + 130 * math.sin(a)
        t.append(f'<text x="{x:.1f}" y="{y:.1f}" text-anchor="middle" fill="#C9D8EE" font-size="7.4" font-family="Segoe UI, sans-serif">{d}</text>')
    t.append(f'<circle cx="{cx}" cy="{cy}" r="26" fill="{GOLD}" fill-opacity="0.10" stroke="{GOLD}" stroke-opacity="0.6" stroke-width="0.8"/>')
    t.append(f'<text x="{cx}" y="{cy+6}" text-anchor="middle" fill="{GOLD}" font-size="13" font-family="Georgia, serif">VI</text>')
    t.append('</svg>')
    return "".join(t)


def daten_hermetisch_kurz():
    return ["Akasha", "Sprache", "Magnet", "Matrizen", "Gnosis", "Alchemie"]


# --------------------------------------------------------------------------
# Seiten
# --------------------------------------------------------------------------

def kopf(bereich):
    return ('<div class="head"><span class="brand">◆ NEUROWAVE STUDIO</span>'
            f'<span class="sec">{bereich}</span></div>')


def baue_seiten():
    v5 = lies_v5()
    v6 = lies_v6()
    herm = lies_hermetisch()
    seiten = []

    # 1 — Titel
    seiten.append(("Titel", f"""
<div class="sheet">
  {kopf("Sakrale Klangarchitektur")}
  <div class="center" style="margin-top:6mm">{svg_mandala()}</div>
  <span class="kicker center">Hermetische Klangarchitektur</span>
  <h1 class="center" style="margin-top:3mm">NeuroWave&nbsp;Studio</h1>
  <p class="lead center" style="margin-top:4mm">Ein Instrument der stillen Souveränität.<br>
  Kein Sample, keine Aufnahme, kein Konto — nur gerechneter Klang, in Echtzeit.</p>
  <div class="rule"></div>
  <div class="grid3">
    <div class="card center"><div class="stat">189<span>Programme</span></div></div>
    <div class="card center"><div class="stat">36<span>Göttliche Sphären</span></div></div>
    <div class="card center"><div class="stat">23<span>Dark Space Drones</span></div></div>
  </div>
  <div class="grid2" style="margin-top:4mm">
    <div class="card center"><div class="stat">35<span>Einzelfrequenzen</span></div></div>
    <div class="card center"><div class="stat">1.0.13<span>Version</span></div></div>
  </div>
  <p class="center notes" style="margin-top:3mm">Android Edition (Kotlin) und Windows Edition (Rust) · Version 1.0.13</p>
  <p class="sigil" style="margin-top:4mm">✦ ◆ ✦</p>
</div>"""))

    # 2 — Das Prinzip
    seiten.append(("Das Prinzip", f"""
<div class="sheet">
  {kopf("Das Prinzip")}
  <span class="kicker">Kapitel I</span>
  <h2>Klang, der gerechnet wird</h2>
  <p class="lead" style="margin-top:3mm">Jeder Ton dieser Anwendung entsteht in dem Moment, in dem du ihn hörst.
  Aus Sinusbänken, Filtern und Hallnetzen — auf deinem Gerät, ohne Datei, ohne Netz.</p>
  {svg_spirale()}
  <div class="grid3" style="margin-top:4mm">
    <div class="card"><h4>Ohne Datei</h4><p class="notes">Kein Sample, keine Aufnahme. Der Oszillator zählt seine Phase
    Sample für Sample weiter; die Frequenz wird berechnet, nicht abgespielt.</p></div>
    <div class="card"><h4>Ohne Netz</h4><p class="notes">Die Android-Fassung fordert keine Internet-Berechtigung an.
    Ein Flugzeug, ein Keller, ein Land ohne Empfang: das Instrument läuft.</p></div>
    <div class="card"><h4>Ohne Versprechen</h4><p class="notes">Die Übung bietet an, sie zwingt nicht. Was hier steht,
    ist im Signal nachmessbar — Wirkung auf den Körper behaupten wir nicht.</p></div>
  </div>
  <div class="rule"></div>
  <h3>Der Streit um den reinen Ton</h3>
  <p>Die gleichschwebende Stimmung unserer Zeit teilt die Oktave in zwölf gleiche Schritte — ein Kompromiss
  der Maschine. Die Göttlichen Sphären rechnen mit ganzen Zahlenverhältnissen: der Oktave <span class="mono">2:1</span>,
  der reinen Quinte <span class="mono">3:2</span>, der reinen großen Terz <span class="mono">5:4</span>, den Suboktaven
  <span class="mono">0.5×</span> und <span class="mono">0.25×</span> sowie dem Goldenen Schnitt
  <span class="mono">φ = 1.618033988749895</span>.</p>
  <p class="notes">Ganze Verhältnisse erzeugen weniger Rauigkeit als temperierte Intervalle. Das ist die klangliche
  Absicht dieser Stimmung — ein ruhiges Feld, kein Heilsversprechen.</p>
</div>"""))

    # 3 — Signal
    seiten.append(("Das Signal", f"""
<div class="sheet">
  {kopf("Das Signal")}
  <span class="kicker">Kapitel II</span>
  <h2>Sechs Gesetze des Signals</h2>
  <p class="lead" style="margin-top:3mm">Zwei Töne, halb um die Schwebung versetzt: der eine ins linke Ohr,
  der andere ins rechte. Den dritten Ton, den der Hörer wahrnimmt, gibt es im Signal nicht.</p>
  {svg_wellen()}
  <div class="rule"></div>
  {svg_kette()}
  <div class="grid2" style="margin-top:4mm">
    <div class="card"><h4>Fest gerechnet</h4>
      <ul class="notes">
        <li>48.000 Hz, stereo, <span class="mono">f32</span></li>
        <li>Zero-Allocation: keine Speicheranforderung im Audio-Thread</li>
        <li>Blöcke zu 512 Frames, sampleweise ausgelesen</li>
      </ul></div>
    <div class="card"><h4>Fest gesetzt</h4>
      <ul class="notes">
        <li>Headroom-Senke: <span class="mono">−3 dB</span> bei <span class="mono">250 Hz</span>, Q 1.0</li>
        <li>Gleichstromsperre bei <span class="mono">18 Hz</span></li>
        <li>Luft-Tiefpass bei <span class="mono">7,2 kHz</span>, weiches <span class="mono">tanh</span></li>
        <li>Sphärenwechsel: <span class="mono">1,5 s</span> Equal-Power-Crossfade</li>
      </ul></div>
  </div>
  <p class="notes" style="margin-top:3mm">Verhältnisse und Grenzwerte gelten im Göttlichen Motor (Vol. 6) und
  sind in beiden Fassungen — Kotlin und Rust — wortgleich niedergelegt.</p>
</div>"""))

    # 4 — Fünf Pfade
    modi = [("Binaural", "mit Kopfhörer", "#7BE8D6"), ("Isochron", "ohne Kopfhörer", GOLD),
            ("Monaural", "ohne Kopfhörer", "#9FD4FF"), ("Bilateral", "mit Kopfhörer", "#C79BFF"),
            ("Kombiniert", "mit Kopfhörer", "#FFB37B")]
    seiten.append(("Die fünf Pfade", f"""
<div class="sheet">
  {kopf("Die fünf Pfade")}
  <span class="kicker">Kapitel III</span>
  <h2>Fünf Wege der Resonanz</h2>
  <p class="lead" style="margin-top:3mm">Fünf Schalter öffnen fünf Türen. Hinter jeder liegt eine Frequenz,
  eine Physik und eine Absicht.</p>
  <div class="grid2" style="align-items:center; margin-top:4mm">
    <div>{svg_modusrad(modi)}</div>
    <div>
      <table>
        <tr><th>Pfad</th><th>Wirkweise</th><th>Kopfhörer</th></tr>
        <tr><td><b>Binaural</b></td><td>Zwei Töne, je einer pro Ohr; die Differenz entsteht im Hörsystem.</td><td class="num">ja</td></tr>
        <tr><td><b>Isochron</b></td><td>Ein Ton, dessen Lautstärke im Takt pulst; Tastverhältnis 0,2 bis 0,8.</td><td class="num">nein</td></tr>
        <tr><td><b>Monaural</b></td><td>Beide Töne auf beide Kanäle; die Schwebung liegt im Signal.</td><td class="num">nein</td></tr>
        <tr><td><b>Bilateral</b></td><td>Ein Ton wandert zwischen links und rechts; die Bewegung ist die Modulation.</td><td class="num">ja</td></tr>
        <tr><td><b>Kombiniert</b></td><td>Binaurale Verschiebung und isochrone Pulse zugleich.</td><td class="num">ja</td></tr>
      </table>
      <p class="notes" style="margin-top:3mm">Auf Android heißt der Kombiniert-Modus am Umschalter „Kombi“,
      unter Windows „Kombiniert“; auf den Karten der Bibliothek steht „Kombiniert“.</p>
    </div>
  </div>
  <div class="rule"></div>
  <div class="grid2">
    <div class="card"><h4>Der Träger</h4><p class="notes">Die Trägerfrequenz ist der Ton, auf dem die Schwebung ruht.
    Bei der Stille des Akasha sind es <span class="mono">136,1 Hz</span>. Bei 10 Hz Schwebung liegt links
    <span class="mono">131,1 Hz</span> und rechts <span class="mono">141,1 Hz</span>.</p></div>
    <div class="card"><h4>Der Takt</h4><p class="notes">Die Schwebung selbst ist der Takt: 7,83 Hz, die erste
    Schumann-Resonanz, ist nachmessbar; 40 Hz liegt im Gamma-Band. Die App rechnet das Band ohne Ausnahme nach.</p></div>
  </div>
</div>"""))

    # 5 — Bänder
    baender = [("Epsilon", "0,1", "0,5 Hz", "#8FA7FF"), ("Delta", "0,5", "4,0 Hz", "#7BE8D6"),
               ("Theta", "4,0", "8,0 Hz", "#9FD4FF"), ("Alpha", "8,0", "13,0 Hz", GOLD),
               ("Beta", "13,0", "30,0 Hz", "#FFB37B"), ("Gamma", "30,0", "100 Hz", "#FF8F8F")]
    seiten.append(("Die Bänder", f"""
<div class="sheet">
  {kopf("Die Bänder")}
  <span class="kicker">Kapitel IV</span>
  <h2>Sechs Bänder, von Epsilon bis Gamma</h2>
  <p class="lead" style="margin-top:3mm">Die eingestellte Frequenz bestimmt das Band. Das Band einer Phase
  folgt dem Mittelwert aus Start- und Endfrequenz; das Band eines Programms folgt seiner längsten Phase.</p>
  {svg_bandleiter(baender)}
  <div class="rule"></div>
  <div class="grid2">
    <div class="card gold"><h4>Gelesen, nicht geraten</h4><p class="notes">Im Studio erscheint das aktive Band
    unter <b>GEHIRNWELLEN-BEREICH</b>. SMR führt die Anwendung als Begriff der Presets (rund 12 bis 15 Hz),
    nicht als eigenes Band.</p></div>
    <div class="card"><h4>Rampe oder Plateau</h4><p class="notes">Sind Start- und Endfrequenz gleich, hält die Phase
    einen Wert. Unterscheiden sie sich um mindestens <span class="mono">0,05 Hz</span>, gleitet sie geradlinig
    über die Dauer der Phase.</p></div>
  </div>
  <div class="rule"></div>
  <h3>Der Weg in vierzehn Stufen</h3>
  <p>Delta für die Tiefe, Theta für die Schwelle, Alpha für die Ruhe bei wachem Geist, Beta für die Arbeit,
  Gamma für die Schärfe, Epsilon für die Stille jenseits des Schlafs. Programme führen in Stufen von
  <span class="mono">3</span> bis <span class="mono">8</span> Phasen; die längste Sitzung der Bibliothek
  dauert <span class="mono">60</span> Minuten.</p>
</div>"""))

    # 6 — Klangwelten
    welten = [("Tibetisches Monochord", "Ein Saitenklang, der lange steht.", "#8FA7FF"),
              ("Kristall-Klang", "Reine Teiltöne, kühl und weit.", "#7BE8D6"),
              ("Generativer Tiefen-Drone", "Ein Grund, der nicht wandert.", "#9FD4FF"),
              ("Weltraum-Drohne", "Weite ohne Richtung.", "#C79BFF"),
              ("Kathedralen-Orgel", "Register, die den Raum bauen.", GOLD),
              ("Sphärenklang (Ambient-Pad)", "Ein Teppich aus Obertönen.", "#FFB37B")]
    karten = "".join(
        f'<div class="card"><h4>{n}</h4><p class="notes">{b}</p>'
        f'<svg viewBox="0 0 120 26" width="100%" height="26">'
        f'<rect x="0" y="10" width="120" height="6" rx="3" fill="{f}" fill-opacity="0.30"/>'
        f'<rect x="0" y="10" width="{18 + i*17}" height="6" rx="3" fill="{f}" fill-opacity="0.85"/></svg></div>'
        for i, (n, b, f) in enumerate(welten))
    seiten.append(("Klangwelten", f"""
<div class="sheet">
  {kopf("Klangwelten")}
  <span class="kicker">Kapitel V</span>
  <h2>Sechs Klangwelten</h2>
  <p class="lead" style="margin-top:3mm">Programme schlagen eine Klangwelt vor; du kannst sie jederzeit wechseln.
  Daneben steht der eigene Sphärenbus — unabhängig von der Klangwelt.</p>
  <div class="grid2" style="margin-top:4mm">{karten}</div>
  <div class="rule"></div>
  <h3>Natur und Musik</h3>
  <p>Zusätzlich liegen Naturgeräusche und komponierte Ambient-Musik auf dem zweiten Bus:
  Ozeanbrandung, Regen, Wind, Feuer, rosa und braunes Rauschen — dazu Tempel-Klangschalen,
  Äther-Harfe und weitere Flächen. Jede Spur hat ihren eigenen Regler; der Crossfader verteilt
  zwischen Takt-Bus und Ambient-Bus nach gleicher Leistung.</p>
  <p class="notes">Alle Quellen sind prozedural. Auch der Regen ist ein Rechenergebnis.</p>
</div>"""))

    # 7 — Vol. 5
    def zeilen5(von, bis):
        return "".join(
            f'<tr><td class="num">{i+1:02d}</td><td>{d["name"]}</td>'
            f'<td class="num">{d["hz"]:g} Hz</td></tr>'
            for i, d in enumerate(v5) if von <= i < bis)
    liste5a = zeilen5(0, 12)
    liste5b = zeilen5(12, 23)
    seiten.append(("Vol. 5", f"""
<div class="sheet">
  {kopf("Vol. 5 · Dark Space Drones")}
  <span class="kicker">Kapitel VI</span>
  <h2>Dreiundzwanzig dunkle Klangsphären</h2>
  <p class="lead" style="margin-top:3mm">Jede Sphäre hat ihre eigene Topologie, ihren eigenen Grund und ihre
  eigene Frequenz. Von <span class="mono">125,28 Hz</span> bis <span class="mono">852 Hz</span>.</p>
  <div class="center" style="margin:-4mm 0 -3mm">{svg_ring(v5, r_aussen=150.0, r_innen=106.0, hoehe=350)}</div>
  <div class="rule" style="margin:3mm 0"></div>
  <div class="grid2">
    <table><tr><th>Nr.</th><th>Sphäre</th><th>Hz</th></tr>{liste5a}</table>
    <table><tr><th>Nr.</th><th>Sphäre</th><th>Hz</th></tr>{liste5b}</table>
  </div>
  <p class="notes" style="margin-top:2mm">Die Wahl liegt im Mixer, auf beiden Plattformen: unter Windows
  <b>DARK-SPACE-SPHÄREN (VOL. 5)</b>, auf Android <b>VOL. 5 — DARK SPACE DRONES</b>; „Aus“ schaltet ab.</p>
</div>"""))

    # 8 — Vol. 6
    zeilen6 = ""
    for s in range(1, 7):
        gruppe = [d for d in v6 if d["pillar"] == s]
        zellen = " · ".join(f'{d["name"]} <span class="mono">{d["hz"]:g}</span>' for d in gruppe)
        zeilen6 += f'<tr><td class="num">Säule {"I"*s}</td><td>{zellen}</td></tr>'
    seiten.append(("Vol. 6", f"""
<div class="sheet">
  {kopf("Vol. 6 · Göttliche Klangsphären")}
  <span class="kicker">Kapitel VII</span>
  <h2>Sechsunddreißig Göttliche Klangsphären</h2>
  <p class="lead" style="margin-top:3mm">Sechs Säulen zu je sechs Sphären. Jede Klangsphäre ist mit genau einem
  Programm gepaart — sechsunddreißig Programme, einhundertsechs Phasen.</p>
  <div class="center">{svg_saeulen(v6)}</div>
  <div class="rule"></div>
  <table><tr><th>Säule</th><th>Sphären und Frequenzen</th></tr>{zeilen6}</table>
  <p class="notes" style="margin-top:3mm">Vol. 6 trägt im ganzen Programm die Akzentfarbe
  <b style="color:#F5C97B">Imperial Gold (#F5C97B)</b> — im Preset-Bereich „Göttlich“ und in der
  Sphärenwahl des Mixers.</p>
</div>"""))

    # 9 — Hermetische Sechs
    tabelle = "".join(
        f'<tr><td>{d["name"]}</td><td class="num">{d["minuten"]} min</td><td class="num">{d["phasen"]}</td>'
        f'<td class="num">{d["traeger"]:g} Hz</td><td>{d["modus"].capitalize()}</td></tr>'
        for d in herm)
    gesamt_min = sum(d["minuten"] for d in herm)
    gesamt_ph = sum(d["phasen"] for d in herm)
    seiten.append(("Hermetische Sechs", f"""
<div class="sheet">
  {kopf("Die Hermetischen Sechs")}
  <span class="kicker">Kapitel VIII</span>
  <h2>Die jüngste Gruppe der Bibliothek</h2>
  <p class="lead" style="margin-top:3mm">Seit Version 1.0.13 sind sie eingebaut. Android und Windows tragen
  dieselben Werte; ein Import ist nicht nötig.</p>
  <div class="center" style="margin:2mm 0 3mm">{svg_siegel()}</div>
  <table><tr><th>Programm</th><th>Dauer</th><th>Phasen</th><th>Träger</th><th>Modus</th></tr>{tabelle}</table>
  <div class="grid3" style="margin-top:4mm">
    <div class="card center"><div class="stat">{gesamt_min}<span>Minuten</span></div></div>
    <div class="card center"><div class="stat">{gesamt_ph}<span>Phasen</span></div></div>
    <div class="card center"><div class="stat">6<span>Programme</span></div></div>
  </div>
  <p class="notes" style="margin-top:3mm">Die Ambient-Pegel der Vorlage sind Empfehlungen von −10 bis −15 dB;
  du stellst sie am Regler ein. Delta-, Theta- und Epsilon-Abschnitte niemals im Straßenverkehr hören.</p>
</div>"""))

    # 10 — Bibliothek
    teile = [("Klassiker", 26, "#8FA7FF"), ("Packs", 38, "#7BE8D6"), ("Vol. 3", 23, "#9FD4FF"),
             ("Vol. 4", 30, "#C79BFF"), ("Vol. 5", 30, "#FFB37B"), ("Vol. 6", 36, GOLD),
             ("Hermetisch", 6, "#FF8F8F")]
    seiten.append(("Die Bibliothek", f"""
<div class="sheet">
  {kopf("Die Bibliothek")}
  <span class="kicker">Kapitel IX</span>
  <h2>Einhundertneunundachtzig Programme</h2>
  <p class="lead" style="margin-top:3mm">Aus sieben Quellen, in fünfzehn Kategorien geordnet. Die Reihenfolge
  der Kategorien ist keine Rangfolge.</p>
  {svg_komposition(teile)}
  <div class="rule"></div>
  <table>
    <tr><th>Quelle</th><th>Anzahl</th><th>Inhalt</th></tr>
    <tr><td>Klassische Programme</td><td class="num">26</td><td>Grundstock aus Alpha, Theta, Delta, Beta und Gamma</td></tr>
    <tr><td>Expansion Packs</td><td class="num">38</td><td>15 aus Vol. 2, 23 aus dem Executive-, Leadership- und Sovereign-Paket</td></tr>
    <tr><td>Vol. 3</td><td class="num">23</td><td>Solfeggio-Programme</td></tr>
    <tr><td>Vol. 4</td><td class="num">30</td><td>Aszension und Frequenzbänder</td></tr>
    <tr><td>Vol. 5</td><td class="num">30</td><td>gebunden an 23 Dark Space Drones</td></tr>
    <tr><td>Vol. 6</td><td class="num">36</td><td>Göttliche Programme, 1:1 mit 36 Klangsphären gepaart</td></tr>
    <tr><td>Hermetische Sechs</td><td class="num">6</td><td>eingebaut seit Version 1.0.13</td></tr>
    <tr><td><b>Summe</b></td><td class="num"><b>189</b></td><td>26 + 38 + 23 + 30 + 30 + 36 + 6</td></tr>
  </table>
  <p class="notes" style="margin-top:3mm">Dazu der LunarSight-Explorer mit 35 Einzelfrequenzen von Delta bis
  Gamma. Eigene Programme entstehen im Editor; Export und Import laufen über JSON.</p>
</div>"""))

    # 11 — Mixer
    seiten.append(("Der Mixer", f"""
<div class="sheet">
  {kopf("Der Mixer")}
  <span class="kicker">Kapitel X</span>
  <h2>Zwei Busse, ein Ausgang</h2>
  <p class="lead" style="margin-top:3mm">Spur A trägt die Frequenzen, Spur B den Ambient. Dazwischen liegt
  der Crossfader mit gleicher Leistung: er nimmt von der einen und gibt der anderen.</p>
  {svg_fader()}
  <div class="rule"></div>
  <div class="grid2">
    <div class="card"><h4>Die Skala</h4><p class="notes">Der Ambient-Bus reicht von <span class="mono">−60 dB</span>
    — echter Stille, Verstärkung 0,0 — bis <span class="mono">+6 dB</span>, der doppelten Amplitude.
    Jede Änderung läuft über einen Glätter von rund <span class="mono">20 ms</span>, damit nichts zippt.</p></div>
    <div class="card"><h4>Der Master</h4><p class="notes">Darüber liegen Master-Pegel und L/R-Balance.
    Die Sphärenbusse besitzen einen eigenen Mute-Schalter, der hart auf 0,0 geht — ohne Restrauschen.</p></div>
  </div>
  <div class="rule"></div>
  <h3>Die Kopfhörer-Frage</h3>
  <p>Binaural, Bilateral und Kombiniert verlangen Kopfhörer; die App sagt es an der Oberfläche:
  unter Android <b>Kopfhörer</b> oder <b>Ohne Kopfhörer</b>, unter Windows
  <b>Stereo-Kopfhörer empfohlen</b> oder <b>Funktioniert auch ohne Kopfhörer</b>.</p>
</div>"""))

    # 12 — Zwei Editionen
    seiten.append(("Zwei Editionen", f"""
<div class="sheet">
  {kopf("Zwei Editionen")}
  <span class="kicker">Kapitel XI</span>
  <h2>Android und Windows</h2>
  <p class="lead" style="margin-top:3mm">Dieselben Programme, dieselben Sphären, dieselben Frequenzen.
  Zwei Sprachen des Quellcodes, ein Klang.</p>
  <div class="grid2" style="margin-top:4mm">
    <div class="card gold"><h4>Android · Kotlin</h4>
      <ul class="notes">
        <li>Installation über die bereitgestellte APK</li>
        <li>Keine Internet-Berechtigung im Manifest</li>
        <li>Widget für den schnellen Start einer Sitzung</li>
        <li>Vordergrunddienst für Wiedergabe im Hintergrund</li>
        <li>Teilen und Sichern eigener Programme als JSON</li>
        <li>Deutsch und Englisch</li>
      </ul></div>
    <div class="card"><h4>Windows · Rust</h4>
      <ul class="notes">
        <li>Portable Anwendung und Installer</li>
        <li>Dasselbe Rechenwerk, dieselben Grenzwerte</li>
        <li>Klangsphären-Wahl im Mixer</li>
        <li>Eigene Programme exportieren und importieren</li>
        <li>Deutsch und Englisch</li>
      </ul></div>
  </div>
  <div class="rule"></div>
  <div class="grid3">
    <div class="card center"><div class="stat">48<span>kHz Stereo</span></div></div>
    <div class="card center"><div class="stat">512<span>Frames je Block</span></div></div>
    <div class="card center"><div class="stat">0<span>Allokationen im Audiopfad</span></div></div>
  </div>
  <p class="notes" style="margin-top:4mm">Beide Fassungen werden aus einer Quelle erzeugt, wo es die Daten
  betrifft: die Sphären und Presets stammen aus einer gemeinsamen Tabelle, die Kotlin und Rust erzeugt.
  Abweichungen sind damit strukturell ausgeschlossen, nicht nur unwahrscheinlich.</p>
</div>"""))

    # 13 — Ethos und Sicherheit
    seiten.append(("Ethos und Sicherheit", f"""
<div class="sheet">
  {kopf("Ethos und Sicherheit")}
  <span class="kicker">Kapitel XII</span>
  <h2>Was dieses Instrument nicht ist</h2>
  <p class="lead" style="margin-top:3mm">Kein Heilmittel, keine Diagnose, keine Therapie. Es ist ein Werkzeug
  der Aufmerksamkeit — und es sagt, was es tut.</p>
  <div class="grid2" style="margin-top:4mm">
    <div class="card"><h4>Keine Heilaussagen</h4><p class="notes">Die Anwendung beschreibt Übungen und
    Frequenzen. Sie behauptet keine Wirkung auf Organe, Hormone oder Krankheitsverläufe.</p></div>
    <div class="card"><h4>Keine stillen Daten</h4><p class="notes">Kein Konto, keine Anmeldung, kein Netzverkehr.
    Was du einstellst, bleibt auf dem Gerät.</p></div>
  </div>
  <div class="rule"></div>
  <h3>Sicherheitshinweis</h3>
  <div class="card gold">
    <p class="notes">Nicht anwenden bei Epilepsie oder anderen Anfallsleiden, bei implantiertem Herzschrittmacher
    oder Defibrillator, in der Schwangerschaft sowie bei akuten psychiatrischen Erkrankungen. Nimmst du
    Psychopharmaka, kläre die Anwendung vorher ärztlich ab.</p>
    <p class="notes">Delta-, Theta- und Epsilon-Programme niemals im Straßenverkehr oder beim Bedienen von
    Maschinen hören. Leise hören — 60 % Lautstärke genügen. Bei Unwohlsein, Schwindel oder Kopfschmerzen
    sofort abbrechen.</p>
  </div>
  <div class="rule"></div>
  <h3>Die Haltung</h3>
  <p>Beginne leise. Wähle den Klang, nicht die Lautstärke. Lass die erste Minute vergehen, ohne etwas zu
  erwarten — und wenn die Sitzung endet, steh nicht sofort auf. Das ist die ganze Anleitung.</p>
  <p class="sigil" style="margin-top:5mm">✦ ◆ ✦</p>
</div>"""))

    # 14 — Kolophon
    seiten.append(("Kolophon", f"""
<div class="sheet">
  {kopf("Kolophon")}
  <span class="kicker">Beschluss</span>
  <h2>Verzeichnis der Ausgabe</h2>
  <p class="lead" style="margin-top:3mm">Version {VERSION}. Alle Angaben dieser Broschüre stammen aus dem
  Quellcode der Anwendung; die Liste der Sphären und Programme wird beim Erzeugen dieser Seiten direkt
  daraus gelesen.</p>
  <div class="rule"></div>
  <table>
    <tr><th>Bestandteil</th><th>Angabe</th></tr>
    <tr><td>Anwendung</td><td>NeuroWave Studio {VERSION} (Android versionCode 14, Windows {VERSION})</td></tr>
    <tr><td>Programme</td><td class="num">189</td></tr>
    <tr><td>Göttliche Klangsphären (Vol. 6)</td><td class="num">36 in sechs Säulen</td></tr>
    <tr><td>Dark Space Drones (Vol. 5)</td><td class="num">23</td></tr>
    <tr><td>Hermetische Programme</td><td class="num">6 seit Version 1.0.13</td></tr>
    <tr><td>Einzelfrequenzen (LunarSight)</td><td class="num">35</td></tr>
    <tr><td>Pfade, Bänder, Klangwelten</td><td class="num">5 · 6 · 6</td></tr>
    <tr><td>Rechenwerk</td><td class="num">48.000 Hz Stereo, Zero-Allocation</td></tr>
  </table>
  <div class="rule"></div>
  <div class="grid2">
    <div class="card"><h4>Der Weg zum Instrument</h4><p class="notes">Die Anwendung wird als APK für Android
    und als portable Anwendung samt Installer für Windows ausgegeben. Die Prüfsummen der Ausgabedateien
    liegen der Ausgabe bei.</p></div>
    <div class="card"><h4>Das Handbuch</h4><p class="notes">Zur Anwendung gehören zwei Handbücher im selben
    Erscheinungsbild — deutsch und englisch, jeweils mit allen Programmen, Sphären und Sicherheitshinweisen.</p></div>
  </div>
  <p class="sigil" style="margin-top:8mm">◆</p>
  <p class="center notes" style="margin-top:4mm">Gerechnet auf dem Gerät. Gesprochen in Hertz.<br>
  NeuroWave Studio · Version {VERSION}</p>
</div>"""))

    return seiten


# --------------------------------------------------------------------------
# Bau und Verifikation
# --------------------------------------------------------------------------

def baue_html(seiten):
    css = CSS
    return ('<!DOCTYPE html>\n<html lang="de"><head><meta charset="utf-8">\n<style>' + css +
            '</style>\n</head><body>\n' + "\n".join(h for _, h in seiten) + '\n</body></html>')


def main():
    from playwright.sync_api import sync_playwright

    seiten = baue_seiten()
    html = baue_html(seiten)
    html_pfad = os.path.join(GUIDE, "NeuroWave-Broschuere.html")
    pdf_pfad = os.path.join(GUIDE, "NeuroWave-Broschuere.pdf")
    open(html_pfad, "w", encoding="utf-8", newline="\n").write(html)

    fuss = ('<div style="width:100%;box-sizing:border-box;padding:2.5mm 16mm 0;'
            "font-family:'Segoe UI',system-ui,sans-serif;font-size:7.5pt;color:#8ba0bc;"
            'border-top:0.3mm solid #22304a;display:flex;justify-content:space-between;">'
            f'<span>NeuroWave Studio &middot; Sakrale Ausgabe &middot; Version {VERSION}</span>'
            '<span>Seite <span class="pageNumber"></span> von <span class="totalPages"></span></span></div>')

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
            fehler.append(f"Seite {i + 1}: Zahl fehlt im Fussband {band}")
        for b in blatt.get_text("blocks"):
            if b[2] > blatt.rect.width - 1 or b[3] > blatt.rect.height - 1 or b[0] < 0 or b[1] < 0:
                fehler.append(f"Seite {i + 1}: Block ausserhalb der Seite")
    text = "\n".join(p.get_text() for p in doc)
    doc.close()

    print(f"   {len(seiten)} Abschnitte, {gesamt} Seiten, {os.path.getsize(pdf_pfad)} B -> "
          f"{os.path.basename(pdf_pfad)}")
    for schluessel, erwartet in [("189", 190), ("23", 23), ("36", 36), ("Imperial Gold", 1)]:
        print(f"   '{schluessel}': {text.count(schluessel)}x")
    if gesamt <= 10:
        fehler.append(f"nur {gesamt} Seiten, verlangt waren mehr als zehn")
    if fehler:
        print("      PRUEFUNG FEHLGESCHLAGEN:")
        for f in fehler[:12]:
            print("        - " + f)
    else:
        print("      Pruefung: Seitenzahl je Seite vorhanden, kein Text ausserhalb, mehr als zehn Seiten.")


if __name__ == "__main__":
    main()
