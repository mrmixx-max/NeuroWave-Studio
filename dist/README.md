# dist/ — hier liegen keine Binaries mehr

Die fertigen Programmpakete werden **nicht mehr im Repository** abgelegt.
Jede Fassung liegt stattdessen als GitHub-Release bereit:

### → [Alle Releases](https://github.com/mrmixx-max/NeuroWave-Studio/releases)

---

## Warum

Bis Version 1.0.0 lagen die fertigen Dateien in diesem Ordner und wurden
mitcommittet. Das hatte zwei Nachteile:

1. **Jede Fassung bleibt für immer in der Git-History.** Eine Android-APK ist
   rund 19 MB groß; fünf veröffentlichte Versionen bedeuten knapp 100 MB, die
   jeder beim Klonen mit herunterlädt — dauerhaft, auch wenn die alten
   Fassungen längst niemanden mehr interessieren.
2. **Das Repository wuchs schneller als der Quellcode.** Der Quellcode ist
   wenige Megabyte groß, die Binaries waren ein Vielfaches davon.

GitHub Releases sind genau für diesen Zweck gedacht: Die Dateien sind
versioniert, einzeln verlinkbar und werden **nicht** mit dem Repository
geklont.

---

## Was in einem Release liegt

| Datei | Plattform |
|---|---|
| `NeuroWave-Android-<version>-debug.apk` | Android 7.0+ |
| `NeuroWave-Windows-<version>-portable.exe` | Windows 10/11 x64, ohne Installation |
| `NeuroWave-Windows-<version>-setup.exe` | Windows 10/11 x64, mit Installer |
| `NeuroWave-AmbientEngine-V2.exe` | Windows x64, Kommandozeilen-Engine |
| `NeuroWave-Handbuch-DE.pdf` / `-EN.pdf` | Handbuch, 41 Seiten je Sprache |
| `SHA256SUMS.txt` | Prüfsummen aller Dateien |

---

## Für Mitwirkende: was hier *nicht* hingehört

`dist/` ist per `.gitignore` gegen Binärdateien geschützt
(`*.apk`, `*.aab`, `*.exe`, `*.zip`). Wenn du eine neue Fassung baust,
veröffentliche sie als Release statt sie zu committen:

```bash
# 1. Bauen
./gradlew assembleRelease bundleRelease          # Android
cargo build --release                            # Windows

# 2. Assets sammeln und Prüfsummen erzeugen
mkdir -p /tmp/release && cd /tmp/release
cp ../app/build/outputs/apk/release/app-release.apk .
sha256sum * > SHA256SUMS.txt

# 3. Release anlegen
gh release create v1.0.1 --title "NeuroWave Studio 1.0.1" \
  --notes-file RELEASE-NOTES.md ./*
```

Die Build-Ausgabe selbst (`app/build/`, `target/`) ist ebenfalls ignoriert —
niemals mitcommitten.
