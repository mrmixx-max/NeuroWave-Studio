# Play-Store-Release — Checkliste

**App:** NeuroWave Studio · **Paket-ID:** `de.neurowave.studio` · **Version:** 1.0.2 (versionCode 3)
**Stand:** 4. Dezember 2025

Diese Liste trennt sauber, was **im Repository fertig** ist, was **du selbst tun
musst** (Google verlangt das von Menschen) und was **blockiert**.

---

## A. Im Repository erledigt ✓

| # | Punkt | Nachweis |
|---|---|---|
| A1 | Paket-ID auf Produktions-ID gesetzt | `app/build.gradle.kts` → `de.neurowave.studio` |
| A2 | Version normalisiert | `versionCode = 1`, `versionName = "1.0.0"` |
| A3 | R8/ProGuard aktiviert | `isMinifyEnabled = true`, `isShrinkResources = true` |
| A4 | ProGuard-Regeln geschrieben | `app/proguard-rules.pro` — inkl. Enum-Keep |
| A5 | Release-Build läuft durch | `assembleRelease` **BUILD SUCCESSFUL**, 0 Warnungen |
| A6 | AAB erzeugt | `bundleRelease` → `app/build/outputs/bundle/release/` |
| A7 | App-Name vereinheitlicht | `strings.xml` → „NeuroWave Studio" (war „NeuroWave") |
| A8 | Verbleibende Compiler-Warnung behoben | `StudioScreen.kt` — `Icons.AutoMirrored` |
| A9 | Datenschutzerklärung DE + EN | `store/privacy-policy-DE.html`, `-EN.html` |
| A10 | Store-Texte DE + EN | `store/store-listing-DE.md`, `-EN.md` |
| A11 | Data-Safety-Antworten | `store/data-safety.md` |
| A12 | Store-Grafiken | `store/graphics/` — Icon 512, Feature-Graphic 1024×500, Promo-Hero + OG-Variante |
| A13 | Berechtigungen geprüft | Internet-Berechtigung **nicht** vorhanden |
| A14 | Netzwerkcode im Release geprüft | **0 Treffer** im DEX |

### Messergebnisse am Release-Artefakt

```
Release-APK:   2.740.151 B   (Debug: 19.098.375 B → R8 schrumpft auf 14 %)
versionCode:   1
versionName:   1.0.0
targetSdk:     36
Label:         NeuroWave Studio

Berechtigungen:
  FOREGROUND_SERVICE
  FOREGROUND_SERVICE_MEDIA_PLAYBACK
  POST_NOTIFICATIONS
  WAKE_LOCK
  WRITE_EXTERNAL_STORAGE (maxSdkVersion=28)

Internet-Berechtigung:        nicht vorhanden ✓
Netzwerkcode im Release-DEX:  0 Treffer ✓
```

---

## B. Das musst du selbst tun 🔴

### B1 — Upload-Keystore erstellen und sicher verwahren

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks -alias upload \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass 'DEIN_STORE_PASSWORT' -keypass 'DEIN_KEY_PASSWORT' \
  -dname "CN=Erik Gieske, O=NeuroWave, C=DE"
```

> ⚠️ **Verliere diese Datei und die Passwörter nicht.** Ohne den Upload-Key
> kannst du keine Updates mehr veröffentlichen — Google kann ihn nicht
> zurücksetzen. Lege eine Kopie in einem Passwortmanager oder auf einem
> verschlüsselten Datenträger ab, **niemals ins Repo** (ist per `.gitignore`
> bereits ausgeschlossen).

```bash
# Release mit echtem Key bauen
export KEYSTORE_PATH=/absoluter/pfad/my-upload-key.jks
export STORE_PASSWORD='...'
export KEY_PASSWORD='...'
./gradlew bundleRelease
# Ergebnis: app/build/outputs/bundle/release/app-release.aab
```

### B2 — Datenschutzerklärung hosten

Google verlangt eine **öffentlich erreichbare URL** — auch für Offline-Apps.
Die Dateien `store/privacy-policy-DE.html` und `-EN.html` sind fertig; du
brauchst nur Webspace. Zwei kostenlose Wege:

* **GitHub Pages:** Dateien ins Repo-Root unter `docs/`, dann
  Settings → Pages → Branch `main` / Ordner `/docs`.
* **Cloudflare Pages:** Ordner `store/` hochladen, fertig.

Trage die URL danach in der Play Console **und** in beiden Store-Texten ein.

### B3 — Store-Grafiken: Screenshots fehlen noch

Vorhanden in `store/graphics/`:

| Datei | Maße | Wofür |
|---|---|---|
| `icon-512.png` | 512×512 | Play-Store-App-Icon ✓ |
| `icon-512-round.png` | 512×512 | runde Variante |
| `feature-graphic-1024x500.png` | 1024×500 | Play-Store-Feature-Graphic ✓ |
| `promo-hero.png` | 1376×768 | Website, README, Präsentationen |
| `promo-og-1200x630.png` | 1200×630 | Social-Vorschau (Open Graph) |

> ⚠️ **`promo-hero.png` ist kein Screenshot.** Das Bild zeigt ein
> **Gerätemockup** mit nachgebauter Oberfläche — die Wellenform, die
> VU-Meter und der Programmverlauf sind gestaltet, nicht abfotografiert.
> Es eignet sich für Website, README und Social-Media, aber **nicht** als
> Play-Store-Screenshot: Google verlangt Aufnahmen der echten App und lehnt
> Einträge ab, die eine nicht existierende Oberfläche zeigen. Auch die
> Feature-Graphic darf kein Gerätemockup enthalten, das die App falsch
> darstellt — die von mir erzeugte `feature-graphic-1024x500.png` zeigt nur
> Icon und Text und ist damit unbedenklich.

**Fehlend: Smartphone-Screenshots — mindestens 2, empfohlen 8.** Die vier Bilder in
`docs/screenshots/` zeigen die **Windows**-Version und sind dafür **nicht zulässig**.

So erzeugst du sie: App auf einem Gerät oder Emulator starten, dann pro
Bereich einen Screenshot — Studio, Mixer, Presets, Editor, Timer. Format:
mindestens 1080×1920, kein Alphakanal, ohne Geräterahmen.

> Ich kann das nicht übernehmen: auf diesem Rechner ist **kein Android-Emulator
> und kein System-Image installiert**. Ich habe die App nie laufen sehen.

### B4 — Demo-Video für den Foreground-Service

Google verlangt für `FOREGROUND_SERVICE_MEDIA_PLAYBACK` eine Bildschirmaufnahme,
die die Medien-Benachrichtigung während der Wiedergabe zeigt. Etwa 20 Sekunden
genügen: Wiedergabe starten → Heimtaste → Benachrichtigung sichtbar →
Pause/Stop darüber bedienen. Der Erklärungstext liegt in
`store/store-listing-DE.md` / `-EN.md`.

### B5 — Play-Console-Konto und Formulare

1. Entwicklerkonto anlegen (einmalig 25 USD).
2. App erstellen, Paket-ID `de.neurowave.studio` eintragen.
3. Store-Eintrag aus `store/store-listing-*.md` übernehmen.
4. Data-Safety-Formular aus `store/data-safety.md` ausfüllen.
5. Inhaltsbewertung: überall „Nein" → USK 0.
6. Zielgruppe: **18+**.
7. AAB hochladen.

---

## C. Blocker und Risiken ⚠️

### C1 — 12 Tester, 14 Tage (kritisch für den Zeitplan)

Bei einem **privaten** Entwicklerkonto (das ist der Normalfall für
Einzelentwickler) verlangt Google seit November 2023 einen **geschlossenen Test
mit mindestens 12 Personen über 14 zusammenhängende Tage**, bevor die
Produktionsfreigabe beantragt werden kann. Bei einem **Organisationskonto**
entfällt das.

Das bedeutet: **Der früheste mögliche Release liegt rund drei Wochen nach dem
Start des geschlossenen Tests.** Plane das ein, wenn du einen Termin hast.

### C2 — Architektur-Duplikate (nicht release-blockierend)

Zwei Baustellen, die ich bewusst **nicht** angefasst habe, weil ein Umbau kurz
vor dem Release mehr Risiko als Nutzen bringt:

* **Zwei `BrainwavePreset`-Klassen:** `com.example.audio.BrainwavePreset`
  (Kategorie als String, für die 38 Expansion-Packs) und
  `com.example.model.BrainwavePreset` (Kategorie als Enum, für die
  Programmbibliothek). Folge: Die 38 Pack-Presets lassen sich nicht in der
  eigenen Programmbibliothek speichern — sie sind nur anwendbar.
* **`AmbientDspEngineV2.kt` (49 KB) + `AmbientMixerSliderV2.kt` (5 KB)** sind
  **toter Code**: 0 Referenzen aus dem Rest der App. Die aktive Wiedergabe läuft
  über `AudioEngine.kt` + `AmbientSynthesizer.kt` mit 44,1 kHz.

Empfehlung: nach dem Release in Ruhe angehen.

### C3 — Testabdeckung (erledigt in 1.0.1)

Bis 1.0.0 enthielt `app/src/test/` nur die zwei AI-Studio-Templates; der
Robolectric-Template-Test war zudem **kaputt** (er erwartete den Platzhalter
„My Application"). In 1.0.1 sind daraus **18 echte Tests** geworden:

| Suite | Tests | Prüft |
|---|---|---|
| `ExpansionPacksDataTest` | 13 | 38 Presets vollständig, IDs eindeutig, Phasensummen = Dauer, Taglines ≤ 60 Zeichen, Beat 0–60 Hz, Träger 20–1000 Hz, keine leeren Felder |
| `PresetsLibraryUiTest` | 3 | Rendert die Bibliothek auf **360 dp** (Telefonbreite): alle drei Untermodus-Schalter vollständig beschriftet, Packs-Tab klickbar, 38 Presets sichtbar |
| `PackProgramsConversionTest` | 10 | 64 Programme in einer Liste, 127 Phasen erhalten, Beschreibungen/Phasennamen/Frequenzen identisch zur Quelle, alle 13 Kategorien belegt |
| `ExampleRobolectricTest` | 1 | App-Name korrekt |
| `ExampleUnitTest` | 1 | Template |

```bash
./gradlew testDebugUnitTest     # 18 Tests, 0 Fehler
```

Der UI-Test ist der wichtige: er liefert den Beweis, dass die Untermodus-Labels
auf einem Telefon **nicht mehr abgeschnitten** werden — und zwar auf der JVM,
ohne Emulator.

**Weiterhin offen:** Tests für die Audio-Engine selbst (`AudioEngine.kt`,
`AmbientSynthesizer.kt`). DSP-Tests brauchen einen anderen Ansatz, weil
`AudioTrack` im Unit-Test nicht verfügbar ist — sinnvoll wäre, die reine
Signalberechnung von der Android-Ausgabe zu trennen.

---

## D. Was ich geprüft habe — und was nicht

**Geprüft (mit echtem Werkzeuglauf):**

* Release-APK und AAB bauen mit R8 durch, 0 Fehler, 0 Warnungen
* Enum-Konstantennamen überleben R8 (im DEX nachgesehen)
* Keine Internet-Berechtigung im Artefakt
* Kein Netzwerkcode im Release-DEX
* Debug-APK installierbar, 64 Programme in der App sichtbar

**Nicht geprüft (ehrlich gesagt):**

* **Die App läuft nicht auf einem echten Android-Gerät** — kein Emulator
  installiert. Ob die UI auf einem Telefon gut aussieht, ob Audio wirklich
  klingt, ob der Foreground-Service im Hintergrund durchhält: **unbekannt.**
* R8 auf Laufzeitfehler: Der Build ist grün, das ist **kein** Beweis, dass die
  App nach dem Schrumpfen fehlerfrei startet. Ein Testlauf auf einem Gerät mit
  dem **Release**-Build ist Pflicht, bevor du hochlädst.
* Der Signaturvorgang mit deinem echten Upload-Key (ich habe mit einem
  Wegwerf-Testschlüssel gebaut).
