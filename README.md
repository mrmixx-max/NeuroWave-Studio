# NeuroWave Studio

**Präzisions-Generator für binaurale, isochrone und monaurale Gehirnwellen** — mit Echtzeit-Oszilloskop,
Ambient-Klangwelten, LunarSight-Frequenzbibliothek und 26 Mehrphasen-Programmen.

Verfügbar für **Android** (Kotlin / Jetpack Compose) und **Windows** (Rust / egui + cpal).

<p>
<img alt="Platform" src="https://img.shields.io/badge/Plattformen-Android%20%7C%20Windows-1EE3CF">
<img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.4-7F52FF">
<img alt="Rust" src="https://img.shields.io/badge/Rust-1.80%2B-000000">
<img alt="Lizenz" src="https://img.shields.io/badge/Lizenz-MIT-3EF08B">
</p>

---

## Plattformen

| Plattform | Technik | Artefakt | Einstieg |
|---|---|---|---|
| **Android** | Kotlin 2.4 · Jetpack Compose · Material 3 · AGP 9.1.1 | `NeuroWave-Android-1.0.0-debug.apk` (19 MB) | `app/` |
| **Windows** | Rust · eframe/egui 0.38 · cpal 0.18 | `NeuroWave-Windows-1.0.0-setup.exe` (11,2 MB) | `windows/` |

Beide Apps teilen dieselbe Produktlogik: identische Frequenzbänder, dieselben 5 Entrainment-Methoden,
dieselben 64 Programme in 13 Kategorien und dieselbe LunarSight-Bibliothek mit 35 Frequenzen.

---

## Downloads

Alle Programmpakete liegen als **[GitHub-Release](https://github.com/mrmixx-max/NeuroWave-Studio/releases/latest)**
bereit — bewusst **nicht** im Repository, damit die Git-History nicht mit jeder
Fassung um 19 MB wächst (siehe [`dist/README.md`](dist/README.md)):

| Datei | Größe | Beschreibung |
|---|---|---|
| `NeuroWave-Windows-1.0.0-setup.exe` | 11,2 MB | **Windows-Installer** — installiert in `%LOCALAPPDATA%\Programs\NeuroWave Studio`, legt Startmenü- und Desktop-Verknüpfung an, registriert in *Apps & Features* |
| `NeuroWave-Windows-1.0.0-portable.exe` | 5,9 MB | Portable Windows-App (keine Installation nötig) |
| `NeuroWave-Android-1.0.0-debug.apk` | 19 MB | Android-App (Debug-Signatur — vor einem Play-Store-Update deinstallieren) |
| `NeuroWave-AmbientEngine-V2.exe` | 422 KB | Kommandozeilen-Engine, exportiert die 10 Klangwelten als WAV |
| `SHA256SUMS.txt` | 584 B | Prüfsummen aller Dateien |

📖 **Handbuch:** [`docs/NeuroWave-Studio-Handbuch.pdf`](docs/NeuroWave-Studio-Handbuch.pdf) — 41 Seiten,
vollständige Referenz zu allen Bändern, Methoden, Programmen und zur Bedienung (auch als
[EN-Fassung](docs/NeuroWave-Studio-Manual-EN.pdf)).

---

## Screenshots

### Windows (Rust)

| Studio — Generator & Oszilloskop | 1-Klick-Umschalter Binaural ↔ Isochron |
|---|---|
| ![Studio](docs/screenshots/windows-studio-binaural.png) | ![Isochron](docs/screenshots/windows-studio-isochron.png) |

| Mixer mit dB-Lautstärkereglern | Installer |
|---|---|
| ![Mixer](docs/screenshots/windows-mixer.png) | ![Icons](docs/screenshots/icons-overview.png) |

### Android

| Adaptive Icon | Launcher-Artwork |
|---|---|
| ![Icon](docs/screenshots/icons-overview.png) | ![Artwork](app/src/main/res/drawable/ic_neurowave_launcher_1796373466810.jpg) |

---

## Funktionen

### Audio-Engine (Echtzeit-DSP)
- **5 Entrainment-Methoden:** Binaural · Isochron · Monaural · Bilateral (3D-Pan) · Hybrid
- **4 Trägerwellen:** Reiner Sinus · Warm-Sinus · Weiches Dreieck · Klangschale
- **Beat-Bereich** 0,1 – 100 Hz · **Trägerbereich** 40 – 963 Hz
- **10 Ambient-Layer:** Ozean · Regen · Wind · Feuer · Rosa Rauschen · Braunrauschen ·
  Sphären-Pad · Äther-Harfe · Tempel-Klangschalen · Generativer Tiefen-Drone
- **Equal-Power-Crossfader** und **dB-Kennlinie** für gehörrichtige Lautstärkeregelung
- Weiche Frequenzinterpolation ohne Klicks, `tanh`-Sättigung statt harter Begrenzung

### Bedienung
- **1-Klick-Umschalter Binaural ↔ Isochron** direkt im Studio; vollständige Methodenliste per Dropdown
- **Lautstärke-Regler + Stumm-Schalter** in der Transport-Zeile (ohne Tab-Wechsel)
- Kontextabhängige Oberfläche: Duty-Cycle-Regler erscheint nur bei isochronen Verfahren,
  Kopfhörer-Hinweis nur bei kopfhörerpflichtigen Methoden
- **4 Oszilloskop-Modi:** Überlagerung · Dual L/R · Lissajous X-Y · Spektrum & Aura
- **Merkt sich den letzten Bereich** und alle Einstellungen (`settings.json`)

### Inhalt
- **6 Frequenzbänder** mit Farbcodierung: Epsilon, Delta, Theta, Alpha, Beta, Gamma
- **26 Mehrphasen-Programme** in 6 Kategorien (Executive, Kognition, Energie, Meditation, Schlaf, Balance)
  — mit echten Frequenz-Rampen, Trägerfrequenzen und kuratierten Ambient-Paarungen
- **35 LunarSight-Frequenzen** inkl. Solfeggio (136,1 – 963 Hz) und Schumann-Resonanzen
- **Session-Timer** mit Fade-In/Out, End-Glocke und Frequenz-Rampe

---

## Repository-Struktur

```
NeuroWave-Studio/
├── README.md                    ← diese Datei
├── docs/
│   ├── NeuroWave-Studio-Handbuch.pdf     41-seitiges Handbuch (DE)
│   ├── NeuroWave-Studio-Manual-EN.pdf    41-seitiges Handbuch (EN)
│   ├── NeuroWave-Handbuch.html           HTML-Quelle des Handbuchs
│   └── screenshots/                      Bilder für dieses README
├── store/                       Play-Store-Unterlagen (Texte, Grafik, Checkliste)
├── dist/                        nur noch README — Binaries liegen als Release
│
├── app/                         ── ANDROID (Kotlin) ──
│   └── src/main/java/com/example/
│       ├── audio/               DSP-Engine (AudioTrack), Foreground-Service
│       ├── data/                DataStore-Repositories
│       ├── model/               Bänder, Modi, Programme, LunarSight-Katalog
│       ├── ui/                  Compose-Screens, Theme, Komponenten
│       └── viewmodel/           UDF-State-Handling
├── gradle/ , gradlew , settings.gradle.kts
│
└── windows/                     ── WINDOWS (Rust) ──
    └── NeuroWave/
        ├── Cargo.toml           Workspace
        ├── app/src/             eframe/egui-GUI + cpal-DSP
        │   ├── audio.rs         Echtzeit-Synthese
        │   ├── model.rs         Datenmodelle
        │   ├── programs.rs      Die 26 klassischen Programme
        │   ├── presets.rs       LunarSight-Bibliothek
        │   ├── theme.rs         Obsidian-Theme + Windows-Fonts
        │   └── app.rs           UI & Wiedergabelogik
        ├── setup/src/main.rs    Windows-Installer (Rust)
        ├── assets/              App-Icon (Multi-Size ICO)
        └── build.sh | build-installer.ps1
```

---

## Build

### Android

**Voraussetzungen:** JDK 17+, Android SDK mit Platform 36.1 und Build-Tools 36.0.0

```bash
# SDK-Pfad eintragen (Forward-Slashes verwenden!)
echo 'sdk.dir=C:/Users/<user>/android-sdk' > local.properties

# Debug-Keystore anlegen (wird vom Projekt erwartet)
keytool -genkeypair -v -keystore debug.keystore -storepass android -keypass android \
  -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=Android Debug,O=Android,C=US"

./gradlew assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk
```

> **Hinweis:** `local.properties` **muss** Forward-Slashes enthalten. Java-Properties zerlegt
> Backslash-Pfade stillschweigend (`C\:\Users\...` → `C:Users...`), was zu
> *„Die Syntax für den Dateinamen … ist falsch"* führt.

### Windows (Rust)

**Voraussetzungen:** Rust 1.80+ (MSVC-Toolchain), Visual Studio Build Tools

```bash
cd windows/NeuroWave
./build.sh              # oder: powershell -File build-installer.ps1
```

Ergebnis in `windows/NeuroWave/target/release/`: `NeuroWave.exe` (portable) und
`NeuroWaveSetup.exe` (Installer).

> **Wichtig:** Der Installer bettet die App per `include_bytes!` ein. Die App **muss** daher
> zuerst in `--release` gebaut werden, sonst schlägt die Kompilierung des Setup-Crates fehl.

#### Verifizieren
```bash
cargo build -p neurowave-app --release
cargo build -p neurowave-setup --release
# Installer testen (still, ohne Rückstände)
./target/release/NeuroWaveSetup.exe --silent
./target/release/NeuroWave.exe --help 2>/dev/null; # App starten
"%LOCALAPPDATA%/Programs/NeuroWave Studio/uninstall.exe" --uninstall --silent
```

---

## Handbuch

Das 41-seitige Handbuch ([`docs/NeuroWave-Studio-Handbuch.pdf`](docs/NeuroWave-Studio-Handbuch.pdf))
ist die vollständige Referenz — inhaltlich aus dem Quellcode erzeugt, nicht generisch:

1. Grundlagen der Gehirnwellen und des Entrainments
2. Alle 6 Frequenzbänder im Detail
3. Die 5 Entrainment-Methoden mit Wellenform-Diagrammen
4. Trägerwellen, Oszilloskop-Modi, 10 Ambient-Klangwelten
5. Installation und App-Tour über alle fünf Bereiche
6. Solfeggio-Lexikon und Schumann-Resonanzen
7. **Vollständiger Programmkatalog** — alle 64 Programme mit Phasentabellen
8. Anwendungsrezepte, Sicherheit, FAQ, technische Spezifikationen, Glossar

---

## Technik

| | Android | Windows |
|---|---|---|
| Sprache | Kotlin 2.4 | Rust (Edition 2021) |
| UI | Jetpack Compose + Material 3 | egui / eframe 0.38 (OpenGL) |
| Audio | `android.media.AudioTrack` | `cpal` 0.18 |
| Architektur | MVVM, Unidirectional Data Flow | Echtzeit-Synthese im Audio-Callback |
| Persistenz | Jetpack DataStore (JSON) | JSON in `%APPDATA%\NeuroWave Studio` |
| Build | AGP 9.1.1 · Gradle 9.3.1 · JDK 21 | Cargo · `winresource` · `mslnk` · `winreg` |

Beide Engines erzeugen dasselbe Signal: binaural über Frequenzdifferenz der Kanäle,
isochron über eine click-freie Amplituden-Hüllkurve, monaural über physische Mischung.

### Berechtigungen (Android)
`FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `POST_NOTIFICATIONS`, `WAKE_LOCK`
— ausschließlich für die Hintergrund-Wiedergabe. Keine Internet-Berechtigung, keine Analyse, keine Konten.

---

## Sicherheitshinweis

Gehirnwellen-Entrainment ist ein Werkzeug zur Entspannung und Konzentrationsunterstützung und
**ersetzt keine medizinische Diagnose oder Behandlung**.

Nicht anwenden bei Epilepsie oder anderen Anfallsleiden, implantierten Herzschrittmachern/Defibrillatoren,
in der Schwangerschaft sowie bei akuten psychiatrischen Erkrankungen — nur nach ärztlicher Rücksprache.
Delta-, Theta- und Epsilon-Programme **niemals** im Straßenverkehr oder beim Bedienen von Maschinen hören.
Leise hören — 60 % Lautstärke genügen.

---

## Lizenz

MIT — siehe [LICENSE](LICENSE).

---

<sub>NeuroWave Studio · Version 1.0 · Android 7.0+ (API 24–36) · Windows 10/11 x64</sub>
