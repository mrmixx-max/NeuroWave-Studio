import re, os, json

scratch = os.path.join(os.environ.get('LOCALAPPDATA', '/tmp'), 'hermes', 'profiles', 'android-forge', 'cache', 'scratch')

# Alle Preset-Vols (V7-V15) (.kt)
files = {
    'v7': 'C:/Users/webma/output/NeuroWave-Studio-fresh/app/src/main/java/com/example/model/WellnessAndSignaturePresetsV7.kt',
    'v8': 'C:/Users/webma/output/NeuroWave-Studio-fresh/app/src/main/java/com/example/model/EverydayMasteryPresetsV8.kt',
    'v9': 'C:/Users/webma/output/NeuroWave-Studio-fresh/app/src/main/java/com/example/model/DivineAndExecutivePresetsV9.kt',
    'v10': 'C:/Users/webma/output/NeuroWave-Studio-fresh/app/src/main/java/com/example/model/FrontierMasteryPresetsV10.kt',
    'v11': 'C:/Users/webma/output/NeuroWave-Studio-fresh/app/src/main/java/com/example/model/CognitionAndIdeasPresetsV11.kt',
    'v12': 'C:/Users/webma/output/NeuroWave-Studio-fresh/app/src/main/java/com/example/model/ChakraAndKundaliniPresetsV12.kt',
    'v13': 'C:/Users/webma/output/NeuroWave-Studio-fresh/app/src/main/java/com/example/model/SchoolAndStudyPresetsV13.kt',
    'v14': 'C:/Users/webma/output/NeuroWave-Studio-fresh/app/src/main/java/com/example/model/WritingAndCodingPresetsV14.kt',
    'v15': 'C:/Users/webma/output/NeuroWave-Studio-fresh/app/src/main/java/com/example/model/MoodAndPremiumPresetsV15.kt',
}

def extract_presets_from_kt(filepath):
    with open(filepath, encoding='utf-8') as f:
        content = f.read()
    presets = []
    # Split on BrainwavePreset(
    blocks = re.split(r'BrainwavePreset\(', content)
    for block in blocks[1:]:
        # Extract fields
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
        
        # Wenn stage nicht gefunden (Pattern falsch), alternativ S::new oder FrequencyStage
        if not stages:
            for m in re.finditer(r'S::new\("([^"]+)",\s*(\d+),\s*([\d.]+),\s*([\d.]+),\s*([\d.]+),\s*([\d.]+)\)', block):
                stages.append({
                    'label': m.group(1),
                    'minutes': int(m.group(2)),
                    'start_hz': float(m.group(3)),
                    'end_hz': float(m.group(4)),
                    'carrier_hz': float(m.group(5))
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

for vol, path in files.items():
    presets = extract_presets_from_kt(path)
    print(f"{vol}: {len(presets)} presets extrahiert")
    for p in presets[:3]:
        print(f"  - {p['name']} | cat={p['category']} | mode={p['mode']} | stages={len(p['stages'])}")
    out_path = os.path.join(scratch, f'presets_{vol}.json')
    with open(out_path, 'w', encoding='utf-8') as f:
        json.dump(presets, f, indent=2, ensure_ascii=False)
    print(f"  Gespeichert: {out_path}")

# Kombiniere alle
all_files = [
    os.path.join(scratch, 'presets_v7.json'),
    os.path.join(scratch, 'presets_v8.json'),
    os.path.join(scratch, 'presets_v9.json'),
    os.path.join(scratch, 'presets_v10.json'),
    os.path.join(scratch, 'presets_v11.json'),
    os.path.join(scratch, 'presets_v12.json'),
    os.path.join(scratch, 'presets_v13.json'),
    os.path.join(scratch, 'presets_v14.json'),
    os.path.join(scratch, 'presets_v15.json'),
]
all_presets = []
for fp in all_files:
    if os.path.exists(fp):
        with open(fp, encoding='utf-8') as f:
            all_presets.extend(json.load(f))

print(f"\nTOTAL presets: {len(all_presets)}")
ids = set(p['id'] for p in all_presets)
print(f"Einzigartige IDs: {len(ids)}")

with open(os.path.join(scratch, 'presets_all.json'), 'w', encoding='utf-8') as f:
    json.dump(all_presets, f, indent=2, ensure_ascii=False)
print(f"Gespeichert: presets_all.json")