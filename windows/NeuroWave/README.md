# NeuroWave Studio — Windows Edition

Native Windows-Desktop-Version von **NeuroWave Studio** — ein Präzisions-Generator für
binaurale, isochrone und monaurale Gehirnwellen mit Echtzeit-Audio-Engine, Oszilloskop,
Ambient-Klangwelten, LunarSight-Frequenzbibliothek und 26 Mehrphasen-Programmen.

Vollständig in **Rust** geschrieben — App und Installer. Keine WebView, kein Node, kein
Laufzeit-Framework nötig.

---

## Bestandteile

| Komponente | Datei | Beschreibung |
|---|---|---|
| Anwendung | `NeuroWave.exe` | Native GUI (egui/eframe) + Echtzeit-DSP (cpal) |
| Installer | `NeuroWaveSetup.exe` | Windows-Installer, enthält die App als Payload |

---

## Bauen

### Voraussetzungen
- Rust 1.80+ (`rustup`, Target `x86_64-pc-windows-msvc`)
- Visual Studio Build Tools (MSVC-Linker) — für das `msvc`-Target zwingend

### Schnellbau (PowerShell)
```powershell
cd NeuroWave
.\build-installer.ps1
```
Ergebnis:
- `dist\NeuroWave.exe` (portable App)
- `dist\NeuroWaveSetup.exe` (Installer)

### Manuell
```bash
# 1) App bauen (der Installer bettet sie zur Compile-Zeit ein!)
cargo build -p neurowave-app --release

# 2) Installer bauen
cargo build -p neurowave-setup --release

# 3) Artefakte einsammeln
mkdir -p dist
cp target/release/NeuroWave.exe dist/
cp target/release/NeuroWaveSetup.exe dist/
```

> **Wichtig:** Der Setup-Crate bettet `target/release/NeuroWave.exe` per
> `include_bytes!` ein. Die App **muss** daher vor dem Installer in `--release`
> gebaut werden, sonst schlägt die Kompilierung fehl.

---

## Installation

`NeuroWaveSetup.exe` starten (keine Administratorrechte nötig — Installation im
Benutzerprofil):

1. Zielordner wählen (Standard: `%LOCALAPPDATA%\Programs\NeuroWave Studio`)
2. Optional: Startmenü- und Desktop-Verknüpfungen
3. **Installieren** → **Fertig**

Der Installer registriert die App unter *Einstellungen → Apps → Installierte Apps*
mit DisplayIcon, Version, Publisher und Größe.

### Silent / Automatisiert
```bat
NeuroWaveSetup.exe --silent        :: stille Installation
NeuroWaveSetup.exe --uninstall     :: Deinstallation (mit Fenster)
uninstall.exe --uninstall --silent :: stille Deinstallation
```

### Deinstallation
Über *Apps & Features* oder `%LOCALAPPDATA%\Programs\NeuroWave Studio\uninstall.exe`.
Entfernt Programmdateien, Verknüpfungen, Registry-Eintrag und die gespeicherten
Einstellungen (`%APPDATA%\NeuroWave Studio`).

---

## Bedienung

Fünf Bereiche über die Seitenleiste:

| Bereich | Inhalt |
|---|---|
| **Studio** | Beat- & Trägerfrequenz, **1-Klick-Umschalter Binaural ↔ Isochron**, vollständige Methodenliste, Wellenform, **Lautstärke-Regler + Stumm-Schalter**, Oszilloskop, Transport |
| **Mixer** | Ton-/Ambient-/Master-Lautstärke, Equal-Power-Crossfader, Stereo-Balance, 10 Ambient-Layer |
| **Presets** | 35 LunarSight-Frequenzen, nach Band gruppiert |
| **Editor** | Alle 26 Programme mit vollständigem Phasen- und Frequenzverlauf |
| **Timer** | Dauer, Fade-In/Out, End-Glocke, Frequenz-Rampe, Sicherheitshinweis |

### Schnellzugriff im Studio
- **Methode:** Die beiden Hauptverfahren **Binaural** und **Isochron** lassen sich mit *einem Klick*
  umschalten (segmentierte Schaltfläche). Das Dropdown daneben bietet zusätzlich Monaural,
  Bilateral und Kombiniert.
- **Lautstärke:** Master-Lautstärke-Regler und **Stumm**-Schalter liegen direkt in der
  Transport-Zeile — erreichbar, ohne den Tab zu wechseln.
- Die App passt sich der Methode an: Bei Isochron/Hybrid erscheint der **Duty-Cycle**-Regler,
  der Kopfhörer-Hinweis wird nur bei kopfhörerpflichtigen Verfahren eingeblendet.

### Schnellstart
`Studio` öffnen → Band-Kachel antippen (z. B. **Alpha**) → **▶ Start**.
Für binaurale Beats (Standard) einen **Stereo**-Kopfhörer verwenden; für Betrieb ohne
Kopfhörer die Methode **Isochron** oder **Monaural** wählen.

---

## Technik

| Bereich | Details |
|---|---|
| Sprache | Rust (Edition 2021) |
| GUI | `eframe` / `egui` 0.38 (OpenGL-Backend) |
| Audio | `cpal` 0.18, Echtzeit-Synthese im Audio-Callback |
| Installer | Rust + `mslnk` (Verknüpfungen) + `winreg` (Registry) |
| Ressourcen | `winresource` (Icon, Versionsinfo, Manifest) |

### Signalweg
```
Beat/Träger-Frequenzen ─► Wellenform (Sinus/Warm/Dreieck/Klangschale)
      │
      ├─ Binaural: L = f − beat/2, R = f + beat/2
      ├─ Isochron: Puls-Hüllkurve (click-frei) in Beat-Frequenz
      ├─ Monaural: zwei Töne physisch gemischt
      ├─ Bilateral: Pan-Modulation L↔R
      └─ Hybrid: binaural + Isochron-Hüllkurve
      │
Ambient (10 Layer: Rauschen, Ozean, Regen, Wind, Feuer, Pad, Harfe, Schalen, Drone)
      │
Equal-Power-Crossfader ─► Lautstärken ─► Stereo-Balance ─► tanh-Sättigung ─► Ausgabe
```

Frequenzwechsel werden im UI-Thread weich interpoliert (keine Klicks), Programm-Rampen
berechnen die Zielfrequenz aus der verstrichenen Zeit.

### Einstellungen
Werden als JSON unter `%APPDATA%\NeuroWave Studio\settings.json` gespeichert
(automatisch alle 5 Sekunden und beim Beenden).

---

## Sicherheitshinweis

Gehirnwellen-Entrainment ist ein Entspannungs- und Konzentrationswerkzeug und **ersetzt
keine medizinische Behandlung**. Nicht anwenden bei Epilepsie, implantierten
Herzschrittmachern/Defibrillatoren, in der Schwangerschaft oder bei akuten psychiatrischen
Erkrankungen — nur nach ärztlicher Rücksprache. Delta-, Theta- und Epsilon-Programme
niemals im Straßenverkehr oder beim Bedienen von Maschinen hören. Leise hören.

## Lizenz

MIT.
