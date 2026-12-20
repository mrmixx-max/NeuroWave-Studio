import json, os

scratch = os.path.join(os.environ.get('LOCALAPPDATA', '/tmp'), 'hermes', 'profiles', 'android-forge', 'cache', 'scratch')

with open(os.path.join(scratch, 'presets_all.json'), encoding='utf-8') as f:
    all_presets = json.load(f)

print(f"Total presets: {len(all_presets)}")

cat_de = {
    'HEALTH': 'Gesundheit & Regeneration',
    'FOCUS': 'Konzentration',
    'CREATIVITY': 'Kreativität',
    'LEARNING': 'Lernen',
    'SLEEP': 'Schlaf',
    'SOVEREIGN': 'Souveränität',
    'LEADERSHIP': 'Führung',
    'DEPTH': 'Tiefe',
    'FLOW': 'Flow',
    'MOOD': 'Stimmung',
    'ENERGY': 'Energie',
    'DIGITAL_DETOX': 'Digitale Entgiftung',
    'GOETTLICH': 'Göttlich',
    'EXECUTIVE': 'Executive',
    'FRONTIER': 'Frontier Mastery',
    'COGNITION': 'Kognition',
    'CHAKRA': 'Chakren & Kundalini',
    'ALCHEMIE': 'Alchemie',
    'THERAPIE': 'Therapie',
    'EQUILIBRIUM': 'Gleichgewicht',
    'MEDITATION': 'Meditation',
}

cat_en = {
    'HEALTH': 'Health & Regeneration',
    'FOCUS': 'Concentration',
    'CREATIVITY': 'Creativity',
    'LEARNING': 'Learning',
    'SLEEP': 'Sleep',
    'SOVEREIGN': 'Sovereignty',
    'LEADERSHIP': 'Leadership',
    'DEPTH': 'Depth',
    'FLOW': 'Flow',
    'MOOD': 'Mood',
    'ENERGY': 'Energy',
    'DIGITAL_DETOX': 'Digital Detox',
    'GOETTLICH': 'Divine',
    'EXECUTIVE': 'Executive',
    'FRONTIER': 'Frontier Mastery',
    'COGNITION': 'Cognition',
    'CHAKRA': 'Chakras & Kundalini',
    'ALCHEMIE': 'Alchemy',
    'THERAPIE': 'Therapy',
    'EQUILIBRIUM': 'Equilibrium',
    'MEDITATION': 'Meditation',
}

CSS = """
<style>
  @page { size: A4; margin: 2cm 1.8cm 2cm 1.8cm;
    @bottom-center { content: "NeuroWave Studio · Page " counter(page) " of " counter(pages); font-family: sans-serif; font-size: 8pt; color: #6b7280; }
    @bottom-right { content: "github.com/mrmixx-max/NeuroWave-Studio"; font-family: sans-serif; font-size: 8pt; color: #6b7280; }
  }
  body { font-family: 'Segoe UI', sans-serif; line-height: 1.6; color: #1f2937; }
  h1 { font-size: 26pt; color: #0f172a; border-bottom: 3px solid #00f2ff; padding-bottom: 10px; margin-bottom: 30px; }
  h2 { font-size: 18pt; color: #bf00ff; margin-top: 35px; margin-bottom: 15px; }
  h3 { font-size: 12.5pt; color: #0f172a; margin-top: 20px; margin-bottom: 8px; border: none; }
  p { margin: 8px 0; text-align: justify; }
  .preset-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 18px; margin: 20px 0; }
  .preset-card { border: 1px solid #e2e8f0; border-radius: 10px; padding: 16px; background: #fafafa; page-break-inside: avoid; }
  .preset-card .meta { font-size: 8pt; color: #64748b; display: flex; gap: 12px; margin-bottom: 10px; flex-wrap: wrap; }
  .preset-card .meta span { background: #e2e8f0; padding: 2px 8px; border-radius: 10px; font-weight: 600; }
  .preset-card .desc { font-size: 9pt; color: #334155; margin: 8px 0; font-style: italic; }
  .preset-card .stages { font-size: 7.5pt; color: #475569; margin-top: 8px; border-top: 1px solid #cbd5e1; padding-top: 6px; }
  .preset-card .stage-row { display: flex; gap: 8px; margin: 3px 0; }
  .preset-card .stage-label { flex: 1; font-weight: 600; color: #0f172a; }
  .preset-card .stage-freq { color: #00f2ff; font-family: 'Courier New', monospace; }
  .preset-card .stage-dur { color: #bf00ff; }
  .cat-badge { display: inline-block; padding: 4px 10px; border-radius: 12px; font-size: 7.5pt; font-weight: 700; text-transform: uppercase; letter-spacing: 0.5px; margin-bottom: 6px; }
  .cat-HEALTH { background: #dcfce7; color: #166534; }
  .cat-FOCUS { background: #dbeafe; color: #1e40af; }
  .cat-CREATIVITY { background: #fce7f3; color: #9d174d; }
  .cat-LEARNING { background: #fef3c7; color: #92400e; }
  .cat-SLEEP { background: #e0e7ff; color: #3730a3; }
  .cat-SOVEREIGN { background: #f3e8ff; color: #6b21a8; }
  .cat-LEADERSHIP { background: #fecaca; color: #991b1b; }
  .cat-DEPTH { background: #cffafe; color: #0f766e; }
  .cat-FLOW { background: #ffe4e6; color: #be185d; }
  .cat-MOOD { background: #fef9c3; color: #854d0e; }
  .cat-ENERGY { background: #ffedd5; color: #c2410c; }
  .cat-DIGITAL_DETOX { background: #f1f5f9; color: #334155; }
  .cat-GOETTLICH { background: #f5f3ff; color: #5b21b6; border: 1px solid #a78bfa; }
  .cat-EXECUTIVE { background: #fff1f2; color: #881337; border: 1px solid #f472b6; }
  .cat-FRONTIER { background: #f0fdf4; color: #14532d; border: 1px solid #86efac; }
  .cat-CHAKRA { background: #fdf4ff; color: #7e22ce; border: 1px solid #e9d5ff; }
  .cat-COGNITION { background: #fffbeb; color: #713f12; border: 1px solid #fcd34d; }
  .cat-ALCHEMIE { background: #f0f9ff; color: #0c4a6e; border: 1px solid #0ea5e9; }
  .cat-THERAPIE { background: #fce7f3; color: #9d174d; border: 1px solid #f472b6; }
  .cat-EQUILIBRIUM { background: #f0fdf4; color: #14532d; border: 1px solid #86efac; }
  .cat-MEDITATION { background: #e0e7ff; color: #3730a3; border: 1px solid #a5b4fc; }
  .mode-badge { font-size: 7pt; font-weight: 700; text-transform: uppercase; letter-spacing: 0.4px; padding: 2px 7px; border-radius: 8px; }
  .mode-BINAURAL { background: #dcfce7; color: #166534; }
  .mode-ISOCHRONIC { background: #dbeafe; color: #1e40af; }
  .mode-MONAURAL { background: #fce7f3; color: #9d174d; }
  .mode-BILATERAL { background: #fef3c7; color: #92400e; }
  .mode-HYBRID { background: #e0e7ff; color: #3730a3; }
  .disclaimer { font-size: 7.5pt; color: #64748b; border-top: 2px solid #cbd5e1; margin-top: 40px; padding-top: 15px; }
</style>
"""

def preset_card(p, lang):
    cat_map = cat_de if lang == 'de' else cat_en
    cat_name = cat_map.get(p['category'], p['category'])
    stages_html = ''
    for s in p['stages']:
        stages_html += f'''
        <div class="stage-row">
          <span class="stage-label">{s["label"]}</span>
          <span class="stage-freq">{s["start_hz"]}→{s["end_hz"]} Hz · {s["carrier_hz"]} Hz</span>
          <span class="stage-dur">{s["minutes"]} Min</span>
        </div>'''
    return f'''
  <div class="preset-card">
    <span class="cat-badge cat-{p["category"]}">{cat_name}</span>
    <h3>{p["name"]}</h3>
    <span class="mode-badge mode-{p["mode"]}">{p["mode"]}</span> · {p["total_min"]} Min · Träger: variable
    <p class="desc">{p["desc"]}</p>
    <div class="stages">{stages_html}</div>
  </div>'''

def generate_handbook(lang):
    cat_map = cat_de if lang == 'de' else cat_en
    by_cat = {}
    for p in all_presets:
        by_cat.setdefault(p['category'], []).append(p)
    cat_order = ['HEALTH', 'FOCUS', 'CREATIVITY', 'LEARNING', 'SLEEP', 'SOVEREIGN', 'LEADERSHIP', 'DEPTH', 'FLOW', 'MOOD', 'ENERGY', 'DIGITAL_DETOX', 'GOETTLICH', 'EXECUTIVE', 'FRONTIER', 'COGNITION', 'CHAKRA', 'ALCHEMIE', 'THERAPIE', 'EQUILIBRIUM', 'MEDITATION']
    cards_html = ''
    for cat in cat_order:
        if cat in by_cat:
            cards_html += f'<h2>{cat_map.get(cat, cat)} ({len(by_cat[cat])} Programme)</h2>\n<div class="preset-grid">\n'
            for p in by_cat[cat]:
                cards_html += preset_card(p, lang)
            cards_html += '</div>\n'
    title = "NeuroWave Studio — Handbuch" if lang == 'de' else "NeuroWave Studio — User Manual"
    subtitle = "Das Handbuch für binaurales, isochrones und monaurales Gehirnwellentraining" if lang == 'de' else "The User Manual for Binaural, Isochronic and Monaural Brainwave Training"
    legal = 'Rechtliches & Disclaimer' if lang == 'de' else 'Legal & Disclaimer'
    legal_text = 'NeuroWave Studio erzeugt akustische Gehirnwellensignale zu Wellness-, Entspannungs- und Konzentrationszwecken. Es ist kein Medizinprodukt.' if lang == 'de' else 'NeuroWave Studio generates acoustic brainwave signals for wellness, relaxation, and concentration purposes. It is not a medical device.'
    html = f"""<!DOCTYPE html>
<html lang="{lang}">
<head><meta charset="UTF-8"><title>{title}</title>{CSS}</head>
<body>
<h1>{title}</h1>
<div style="font-size: 14pt; letter-spacing: 4px; color: #00f2ff; margin-bottom: 20px;">NEUROWAVE STUDIO</div>
<h2>{subtitle}</h2>
<div style="margin: 30px 0;">
<p><strong>Version:</strong> 1.0.19 · Dezember 2026</p>
<p><strong>Presets:</strong> {len(all_presets)} Programme (Vol. 7–15, V16–V25)</p>
<p><strong>Plattformen:</strong> Windows · Android</p>
<p><strong>Quellcode:</strong> <a href="https://github.com/mrmixx-max/NeuroWave-Studio">github.com/mrmixx-max/NeuroWave-Studio</a></p>
</div>
{cards_html}
<div class="disclaimer">
<strong>{legal}:</strong> {legal_text} <br><br>
© 2026 Erik Gieske (mrmixx-max) · Open Source · <strong>https://github.com/mrmixx-max/NeuroWave-Studio</strong>
</div>
</body>
</html>"""
    return html

de_html = generate_handbook('de')
en_html = generate_handbook('en')

out_de = 'C:/Users/webma/output/NeuroWave-Studio-fresh/handbook_v10_de.html'
out_en = 'C:/Users/webma/output/NeuroWave-Studio-fresh/handbook_v10_en.html'

with open(out_de, 'w', encoding='utf-8') as f:
    f.write(de_html)
with open(out_en, 'w', encoding='utf-8') as f:
    f.write(en_html)

print("DE HTML:", len(de_html), "Bytes ->", out_de)
print("EN HTML:", len(en_html), "Bytes ->", out_en)
PYEOF