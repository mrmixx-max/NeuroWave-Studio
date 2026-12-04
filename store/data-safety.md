# Data-Safety-Formular — Antwortvorlage

Diese Datei bildet den Google-Play-Fragebogen „Datensicherheit" **Punkt für
Punkt** ab. Grundlage sind das tatsächliche Verhalten der App und der geprüfte
Release-Build — nicht Annahmen.

**Grundregel des Formulars:** Eine Angabe ist nur dann „erhoben", wenn Daten
das Gerät verlassen. Reine lokale Speicherung gilt **nicht** als Erhebung.

---

## 1. Datenerhebung und -weitergabe

| Frage in der Play Console | Antwort |
|---|---|
| Erhebt oder teilt deine App erforderliche Nutzerdatentypen? | **Nein** |
| Werden alle erhobenen Nutzerdaten verschlüsselt übertragen? | *entfällt* |
| Bietet der Entwickler eine Möglichkeit, die Löschung von Daten anzufordern? | **Ja** (Selbstlöschung — siehe unten) |

### Begründung je Kategorie (alle „Nein")

| Kategorie | Antwort | Warum |
|---|---|---|
| Standort | nicht erhoben | keine Standort-Berechtigung im Manifest |
| Persönliche Infos (Name, E-Mail, Adresse) | nicht erhoben | kein Konto, kein Anmeldeformular |
| Finanzinfos | nicht erhoben | keine Käufe, keine Zahlungsfunktion |
| Gesundheit und Fitness | nicht erhoben | keine Sensoren, keine Eingabe, keine Übertragung |
| Nachrichten | nicht erhoben | keine Kommunikationsfunktion |
| Fotos und Videos | nicht erhoben | kein Kamera-, kein Galerie-Zugriff |
| Audiodateien | nicht erhoben | Aufnahme ist lokaler Export, siehe Hinweis unten |
| Dateien und Dokumente | nicht erhoben | Zugriff nur auf den selbst gewählten Exportordner |
| Kalender | nicht erhoben | keine Berechtigung |
| Kontakte | nicht erhoben | keine Berechtigung |
| App-Aktivität | nicht erhoben | keine Analyse-Bibliothek enthalten |
| Web-Browsing | nicht erhoben | keine Netzwerkfunktion |
| App-Info und Leistung | nicht erhoben | kein Crash-Reporting an Dritte |
| Geräte- oder andere IDs | nicht erhoben | keine Werbe-ID, kein Analytics-SDK |

### Hinweis zu Audiodateien — wichtig

Die App kann die **eigene** Audioausgabe aufzeichnen und auf Wunsch als WAV/M4A
im Ordner `Music/NeuroWave/` ablegen. Das ist **keine Erhebung** im Sinne des
Formulars:

* Die Aufnahme startet ausschließlich durch eine bewusste Nutzeraktion.
* Aufgezeichnet wird das von der App selbst erzeugte Signal, nicht das Mikrofon.
* Die Datei bleibt auf dem Gerät und wird nicht übertragen.
* Es gibt keine Mikrofon-Berechtigung im Manifest.

**Empfehlung:** Im Formular „Nein" bei Audiodateien wählen und diesen Absatz in
das Feld für zusätzliche Hinweise übernehmen, damit eine spätere Prüfung nicht
als Widerspruch gedeckt wird.

---

## 2. Datensicherheit (Sicherheitspraktiken)

| Frage | Antwort |
|---|---|
| Werden Daten verschlüsselt übertragen? | *entfällt — keine Übertragung* |
| Können Nutzer die Löschung ihrer Daten verlangen? | **Ja** |
| Löschweg | Android-Einstellungen → Apps → NeuroWave Studio → Speicher → *Daten löschen*; zusätzlich entfernt die Deinstallation alle lokalen Daten |
| Hat die App die Familienrichtlinie geprüft? | **Ja** — App ist nicht für Kinder bestimmt |
| Wurden unabhängige Sicherheitsüberprüfungen durchgeführt? | **Nein** |

---

## 3. Nachweise (im Repo hinterlegt)

Diese Angaben lassen sich am Artefakt selbst belegen:

```bash
# 1) Keine Internet-Berechtigung im Manifest
grep -c "android.permission.INTERNET" app/src/main/AndroidManifest.xml
#    Erwartung: 0

# 2) Kein Netzwerkcode im Release-Artefakt
unzip -p app/build/outputs/apk/release/app-release.apk classes.dex \
  | strings | grep -icE "okhttp|httpurlconnection|socketfactory"
#    Erwartung: 0

# 3) Vollständige Berechtigungsliste
$ANDROID_HOME/build-tools/36.0.0/aapt2 dump permissions \
  app/build/outputs/apk/release/app-release.apk
```

**Geprüftes Ergebnis für Version 1.0.0:**

* Internet-Berechtigung: **nicht vorhanden** ✓
* Netzwerkcode im Release-DEX: **nicht vorhanden** ✓
* Berechtigungen: `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`,
  `POST_NOTIFICATIONS`, `WAKE_LOCK`, `WRITE_EXTERNAL_STORAGE`
  (`maxSdkVersion="28"`) ✓

---

## 4. Medizinische Einordnung

Die App ist **kein Medizinprodukt** und wird in der Kategorie „Gesundheit &
Fitness" eingegeben, nicht als Medizinprodukt deklariert. Der
Haftungsausschluss steht:

* in der App selbst (Sicherheitshinweis-Banner im Studio-Bereich),
* in der Store-Beschreibung (Abschnitt „Wichtiger Hinweis"),
* in der Datenschutzerklärung (Abschnitt 7).

Damit ist der Hinweis an allen drei von Google geprüften Stellen vorhanden.
