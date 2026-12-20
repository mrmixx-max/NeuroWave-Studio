import re, os, json

scratch = os.path.join(os.environ.get('LOCALAPPDATA', '/tmp'), 'hermes', 'profiles', 'android-forge', 'cache', 'scratch')
os.makedirs(scratch, exist_ok=True)

model_dir = 'C:/Users/webma/output/NeuroWave-Studio-fresh/app/src/main/java/com/example/model'

# Alle *_PresetsV*.kt Dateien automatisch erkennen (V1–V25)
files = {}
for fname in sorted(os.listdir(model_dir)):
    if fname.endswith('.kt') and 'Presets' in fname:
        vol_key = fname.replace('.kt', '').lower()
        files[vol_key] = os.path.join(model_dir, fname)

def extract_presets_from_kt(filepath):
    with open(filepath, encoding='utf-8') as f:
        content = f.read()
    presets = []
    blocks = re.split(r'BrainwavePreset\(', content)
    for block in blocks[1:]:
        id_m = re.search(r'id = "([^"]+)"', block)
        name_m = re.search(r'name = "([^"]+)"', block)
        nameEn_m = re.search(r'nameEn = "([^"]+)"', block)
        desc_m = re.search(r'description = "([^"]+)"', block)
        category_m = re.search(r'category = ProgramCategory\.(\w+)', block)
        mode_m = re.search(r'mode = EntrainmentMode\.(\w+)', block)

        stages = []
        # stage("id", "label", N, start, end, carrier, duty)
        for m in re.finditer(r'stage\("([^"]+)",\s*"([^"]+)",\s*(\d+),\s*([\d.]+)f,\s*([\d.]+)f,\s*([\d.]+)f', block):
            stages.append({
                'label': m.group(2),
                'minutes': int(m.group(3)),
                'start_hz': float(m.group(4)),
                'end_hz': float(m.group(5)),
                'carrier_hz': float(m.group(6))
            })
        if not stages:
            # FrequencyStage("id", "label", N, start, end, carrier, duty)
            for m in re.finditer(r'FrequencyStage\("([^"]+)",\s*"([^"]+)",\s*(\d+),\s*([\d.]+)f,\s*([\d.]+)f,\s*([\d.]+)f', block):
                stages.append({
                    'label': m.group(2),
                    'minutes': int(m.group(3)),
                    'start_hz': float(m.group(4)),
                    'end_hz': float(m.group(5)),
                    'carrier_hz': float(m.group(6))
                })

        total_min = sum(s['minutes'] for s in stages)
        presets.append({
            'id': id_m.group(1) if id_m else '?',
            'name': name_m.group(1) if name_m else '?',
            'nameEn': nameEn_m.group(1) if nameEn_m else '',
            'desc': desc_m.group(1) if desc_m else '',
            'category': category_m.group(1) if category_m else '?',
            'mode': mode_m.group(1) if mode_m else '?',
            'stages': stages,
            'total_min': total_min
        })
    return presets

all_presets = []
for vol, path in files.items():
    presets = extract_presets_from_kt(path)
    print(f"{vol}: {len(presets)} presets extrahiert")
    for p in presets[:2]:
        print(f"  - {p['name']} | cat={p['category']} | mode={p['mode']} | stages={len(p['stages'])}")
    out_path = os.path.join(scratch, f'presets_{vol}.json')
    with open(out_path, 'w', encoding='utf-8') as f:
        json.dump(presets, f, indent=2, ensure_ascii=False)
    print(f"  Gespeichert: {out_path}")
    all_presets.extend(presets)

print(f"\nTOTAL presets: {len(all_presets)}")
ids = set(p['id'] for p in all_presets)
print(f"Einzigartige IDs: {len(ids)}")

with open(os.path.join(scratch, 'presets_all.json'), 'w', encoding='utf-8') as f:
    json.dump(all_presets, f, indent=2, ensure_ascii=False)
print(f"Gespeichert: presets_all.json")
