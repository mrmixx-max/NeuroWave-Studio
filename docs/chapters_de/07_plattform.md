<span class="kicker">Kapitel 7</span>
<h2>Zwei Pforten, ein Instrument — Windows &amp; Android</h2>

<p class="lead">Zwei Pforten führen zum selben Instrument. Beide Fassungen führen 189 Programme, 23 Klangsphären aus Vol. 5, 36 Göttliche Klangsphären und 35 Einzelfrequenzen; fünf Modi und sechs Frequenzbänder sind auf beiden Wegen dieselben. Verschieden sind die Wege durch die Schwelle: die Bedienung, der Austausch von Dateien und alles, was um die Programme herum liegt. Dieses Kapitel führt durch beide Pforten — Einstieg, Kopfhörer, Aufnahme, Dateien, Widget und den Betrieb ohne Netz.</p>

<h3>Die Windows-Fassung (Rust)</h3>

<p>Die Windows-Fassung ist in Rust geschrieben. Die Oberfläche läuft über egui und eframe, die Audioausgabe über cpal. Die Töne entstehen im Ausgabe-Callback der Audio-Engine. Es gibt zwei Dateien: die portable <em>NeuroWave.exe</em>, die ohne Installation startet, und den Installer <em>NeuroWaveSetup.exe</em>. Der Installer legt die App im Benutzerprofil ab, unter <em>%LOCALAPPDATA%\Programs\NeuroWave Studio</em>, und verlangt keine Administratorrechte. Der Sicherheitshinweis steht in dieser Fassung als feste untere Leiste.</p>

<p><strong>Der Einstieg:</strong> Starte die <em>NeuroWave.exe</em>. Im Tab <em>Presets</em> steht der Umschalter <em>Programme (189)</em>; seine andere Stellung heißt <em>Frequenzen (35)</em>. Wähle ein Programm aus der Liste. Das Laden setzt Methode, Ambient, Frequenz und Dauer, startet aber noch nichts. Den Schalter <em>▶ Start</em> findest du in der Transportzeile der Tabs <em>Studio</em> und <em>Timer</em>. Im Tab <em>Mixer</em> liegen <em>Ambient-Lautstärke</em>, <em>Master-Lautstärke</em> und der <em>Crossfader</em>, der von −1 (Generator) bis +1 (Ambient) reicht.</p>

<p><strong>Die Aufnahme:</strong> Im Tab <em>Timer</em> steht der Block <em>Aufnahme / Export</em>. Er schreibt, was du hörst, einschließlich Ambient und Lautstärke, in den gewählten Zielordner: als WAV (16 Bit, verlustfrei) oder als MP3 (192 kbit/s). Die Abtastrate übernimmt die Aufnahme vom Standard-Ausgabegerät; eine feste Rate schreibt der Code nicht vor. Die Aufnahme läuft in Echtzeit: Eine 45-Minuten-Sitzung braucht 45 Minuten. Startest du die Aufnahme bei stehender Wiedergabe, startet auch die Wiedergabe.</p>

<p><strong>Die Einstellungen:</strong> Methode, Mixer, Timer und Ambient sichert die Windows-App alle fünf Sekunden in <em>settings.json</em> unter <em>%APPDATA%\NeuroWave Studio</em>. Beim Start liest sie die Datei wieder ein.</p>

<h3>Die Android-Fassung (Kotlin)</h3>

<p>Die Android-Fassung läuft ab Android 7.0 und ist die leichtere der beiden Pforten. Sie wird als Debug-APK über die GitHub-Releases verteilt, zum Beispiel als <em>NeuroWave-Android-1.0.13-debug.apk</em>. Die Töne entstehen auf dem Gerät. Die Wiedergabe läuft als Vordergrunddienst mit der Benachrichtigung <em>NeuroWave aktiv</em> und dem Schalter <em>Stopp</em>; so läuft sie weiter, wenn du die App verlässt.</p>

<p><strong>Der Einstieg:</strong> Installiere die APK und öffne die App. Unten liegt die Leiste mit <em>Studio</em>, <em>Mixer</em>, <em>Presets</em>, <em>Editor</em> und <em>Timer</em>. Im Tab <em>Presets</em> wählst du den Reiter <em>Programme</em>. Auf der Karte eines Programms liegt der Wiedergabe-Schalter; er öffnet das Studio und startet das Programm sofort. Oben rechts steht das Hilfe-Symbol, daneben der Umschalter, der zwischen Deutsch und Englisch wechselt. Den Sicherheitshinweis findest du im Tab <em>Timer</em>.</p>

<p><strong>Das Widget:</strong> Das Widget <em>NeuroWave Studio</em> ist ein Schnellzugriff auf die zuletzt gespielten Sitzungen. Es zeigt je nach Größe bis zu drei Knöpfe, einen pro Zelle. Ohne gespielte Sitzung steht dort <em>Keine Sitzungen</em>. Ein Tipp auf einen Knopf öffnet die App im Studio und startet das Programm.</p>

<p><strong>Export und Import:</strong> Ein Programm ist eine JSON-Datei. Im Editor exportierst du es: Du speicherst es über den Dateimanager, verschickst es über das Teilen-Menü oder kopierst den Text in die Zwischenablage. Mit <em>JSON importieren</em> lädst du ein oder mehrere Programme aus einer Datei oder aus eingefügtem Text; sie werden als eigene Programme gespeichert. Im Tab <em>Presets</em> exportierst du alle eigenen Programme als ZIP (<em>Eigene als ZIP</em>): jedes Programm als eigene JSON-Datei im Archiv, geteilt über das Teilen-Menü. Dort gibt es außerdem einen Dateiimport für JSON-Dateien. Die Programme der Bibliothek sind eingebaut; für sie ist kein Import nötig.</p>

<h3>Die Wahl der Kopfhörer</h3>

<p>Dies ist keine Nebensache. Drei Grundsätze:</p>

<p><strong>Binaurale, bilaterale und kombinierte Programme brauchen Kopfhörer.</strong> Das betrifft die Methoden Binaurale Beats, Bilateral 3D-Pan und Kombiniert (Binaural + Isochron). Die App zeigt es an: Android mit dem Kopfhörer-Symbol im Studio, Windows mit dem Hinweis „Stereo-Kopfhörer empfohlen“. Binaural braucht zwei getrennte Kanäle. Ein Kopfhörer, der beide Kanäle zu einem Mono-Signal zusammenführt, trägt die Differenz nicht.</p>

<p><strong>Isochron und Monaural brauchen keine Kopfhörer.</strong> Sie funktionieren über jeden Lautsprecher, auch über den des Telefons. Die App sagt es ebenso: „Funktioniert auch ohne Kopfhörer“.</p>

<p><strong>Geschlossene Over-Ear-Kopfhörer ohne Active Noise Cancelling.</strong> Die Stille des Akasha verlangt sie ausdrücklich. Die übrigen binauralen, bilateralen und kombinierten Hermetischen Programme verlangen Kopfhörer; die Smaragden-Alchemie ist monaural und auch ohne Kopfhörer nutzbar.</p>

<h3>Die Offline-Souveränität</h3>

<p>NeuroWave Studio lädt nichts nach. Die App braucht kein Konto und kein Abonnement, und sie enthält keine Klangdateien: Die Klänge entstehen beim Abspielen. Die Android-Fassung hat keine Internet-Berechtigung und keinen Netzwerkcode; die Windows-Fassung bindet keine Netzwerkbibliothek ein. Telemetrie ist im Code nicht vorhanden.</p>

<p>Die praktische Folge: Die App funktioniert im Flugzeug, im Keller und in einem Land ohne Netz. Sie braucht keinen Server, also gibt es keinen, der abgeschaltet werden könnte.</p>

<p>Eine Ausnahme liegt beim Betriebssystem. Die Android-Fassung ist für die Systemsicherung freigegeben: <em>allowBackup</em> ist gesetzt, die Sicherungsregeln sind leer. Eigene Programme und Einstellungen können darüber in die Sicherung des Geräts gelangen. Die App selbst lädt nichts hoch.</p>

<h3>Ein verantwortungsvoller Hinweis</h3>

<p>Gehirnwellen-Entrainment ist als Werkzeug zur Entspannung und Konzentration gedacht. Es ersetzt keine medizinische Diagnose oder Behandlung. Der Wortlaut des Sicherheitshinweises steht in der App; die folgenden Punkte gelten vollständig.</p>

<p><strong>Kontraindikationen:</strong> Bei Epilepsie oder anderen Anfallsleiden, bei implantiertem Herzschrittmacher oder Defibrillator, in der Schwangerschaft und bei akuten psychiatrischen Erkrankungen nicht anwenden; so lautet der Sicherheitshinweis der App. Bei Krampfneigung, bei Herzschrittmachern, in der Schwangerschaft, bei psychiatrischen Erkrankungen oder unter dem Einfluss von Psychopharmaka bitte vorab ärztlichen Rat einholen.</p>

<p><strong>Gamma:</strong> Das Band Gamma reicht von 30 bis 100 Hz. Programme mit Gamma-Frequenzen sollten langsam eingeführt werden.</p>

<p><strong>Im Straßenverkehr:</strong> Kein Entrainment beim Fahren, beim Gehen im Verkehr oder beim Bedienen von Maschinen. Delta-, Theta- und Epsilon-Programme hörst du nie im Straßenverkehr oder beim Bedienen von Maschinen; so lautet der Hinweis der App. Die Programme sind für sitzende, geschützte Situationen gedacht.</p>

<p><strong>Die Lautstärke:</strong> Leise hören; 60 % genügen. Bei Unwohlsein, Schwindel oder Kopfschmerzen sofort abbrechen; so lautet der Hinweis der App.</p>

<p><strong>Die vernünftige Haltung:</strong> Ein Werkzeug, das man kennt, ist nützlicher als eines, dem man blind vertraut. Beginne leise, beginne kurz, und höre auf deinen Körper — nicht auf die Zahl.</p>

<div class="final-box">
  <div class="fb-icon">◆</div>
  <h3>Du hast nun alles in der Hand</h3>
  <p>189 Programme, 23 Klangsphären aus Vol. 5, 36 Göttliche Klangsphären, 35 Einzelfrequenzen, fünf Modi und sechs Frequenzbänder. Der Rest ist keine Technik, sondern Aufmerksamkeit. Beginne einfach: App öffnen, ein Programm wählen, starten.</p>
</div>

<div class="endline">— Ende des Handbuchs · NeuroWave Studio v1.0.13 · 7 Kapitel —</div>