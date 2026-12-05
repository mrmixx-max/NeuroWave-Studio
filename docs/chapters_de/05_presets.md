<span class="kicker">Kapitel 5</span>
<h2>Der Kodex der 189 Programme</h2>

<p class="lead">Einhundertneunundachtzig Programme liegen in der Bibliothek, und jedes von ihnen ist eine Folge aus Zeit und Frequenz: eine Trägerfrequenz, eine Sphäre, ein Modus, ein Verlauf aus Phasen. Dieses Kapitel liest den Kodex nicht als Verzeichnis, sondern als Bauplan. Wer den Aufbau kennt, wählt nicht nach dem klingenden Namen, sondern nach den Zahlen, und er weiß, bevor der erste Ton erklingt, was er hören wird.</p>

<h3>Der Aufbau eines Programms</h3>

<p>Ein Programm ist ein Gefüge aus wenigen festen Gliedern. Jedes trägt einen Namen, den du auf dem Bildschirm wiederfindest, und jedes wirkt auf das Ganze. Der <b>Modus</b> bestimmt den Weg, auf dem der Ton zum Ohr gelangt. Die App kennt fünf Modi: Binaural, Isochron, Monaural, Bilateral und Hybrid. Auf dem Umschalter im Studio der Android-App heißt der Hybrid-Modus „Kombi“, auf den Karten der Bibliothek „Kombiniert“. Binaural, Bilateral und Hybrid verlangen Kopfhörer. Isochron und Monaural kommen ohne aus.</p>

<p>Die <b>Trägerfrequenz</b> ist der Ton, auf dem die Schwebung ruht. Bei der Stille des Akasha sind es 136,1 Hz. Die <b>Sphäre</b> ist die Klangsphäre, die das Programm mit Namen und Hertz nennt. Die Göttlichen Klangsphären des sechsten Bandes sind 36, je eine pro Göttlichem Programm. Die <b>Klangwelt</b> ist der Ambient, den das Programm vorschlägt. Die <b>Phasen</b> bilden den Verlauf, Glied für Glied.</p>

<p>Der <b>Ambient-Pegel</b> ist eine Empfehlung, keine Vorgabe. Die hier genannten Programme empfehlen Werte zwischen −10 und −15 dB. Eingestellt wird der Pegel am Regler der Spur „Ambient &amp; Natur-Spur“ im Tab Mixer. Die Skala reicht von −60 dB, echter Stille mit dem Verstärkungsfaktor 0,0, bis +6 dB, der doppelten Amplitude.</p>

<p>Sechs Klangwelten stehen zur Wahl:</p>

<ul>
<li>Tibetisches Monochord</li>
<li>Kristall-Klang</li>
<li>Generativer Tiefen-Drone</li>
<li>Weltraum-Drohne</li>
<li>Kathedralen-Orgel</li>
<li>Sphärenklang (Ambient-Pad)</li>
</ul>

<p>Wer ein Programm lädt, übernimmt seine Gestalt. Die App setzt die Timer-Dauer auf die Summe aller Phasen, das Einblenden (Fade-In) auf fünf und das Ausblenden (Fade-Out) auf zehn Sekunden. Bei Programmen der Kategorie Schlaf schaltet sie die Abschluss-Klangschale ab.</p>

<h3>Die Bausteine einer Phase</h3>

<p>Eine Phase ist mehr als eine Zeitspanne. Sie trägt einen Namen, eine Dauer in Minuten, eine Startschwebung und eine Endschwebung in Hertz, eine Trägerfrequenz und ein Tastverhältnis. Im Editor setzt du Namen, Dauer, Start- und Ziel-Frequenz sowie das Tastverhältnis.</p>

<p>Das Tastverhältnis, englisch Duty Cycle, bestimmt bei isochronen Programmen den Takt des Pulses: welcher Anteil jedes Pulszyklus aktiv ist. Standardmäßig steht es auf 0,50, also auf der Hälfte. Im Studio heißt die Anzeige „Tastverhältnis (Duty Cycle)“.</p>

<p>Die Klangfarbe des Trägers wählst du im Studio unter KLANGFARBE / WELLENFORM. Vier Wellenformen kennt die App: Reiner Sinus, Warm-Sinus, Weiches Dreieck und Klangschale.</p>

<h3>Die Bänder der Schwebung</h3>

<p>Jede Schwebung gehört zu einem Gehirnwellenband. Die App kennt sechs: Epsilon von 0,1 bis 0,5 Hz, Delta von 0,5 bis 4,0 Hz, Theta von 4,0 bis 8,0 Hz, Alpha von 8,0 bis 13,0 Hz, Beta von 13,0 bis 30,0 Hz und Gamma von 30,0 bis 100 Hz. Das Band einer Phase richtet sich nach dem Mittelwert aus Start- und Endfrequenz, das Band eines Programms nach seiner längsten Phase. Im Studio erscheint das aktive Band unter GEHIRNWELLEN-BEREICH.</p>

<h3>Phasen und Frequenzrampen</h3>

<p>Eine Phase besteht aus drei Zahlen: ihrer Dauer in Minuten, ihrer Startfrequenz und ihrer Endfrequenz in Hertz. Sind beide Frequenzen gleich, hält die Phase einen Wert. Sind sie verschieden, wandert die Schwebung gleichmäßig von der einen zur anderen, und zwar über genau die Dauer der Phase. Die Rampe ist also eine Gerade in der Zeit. Sechs Minuten in der Phase „12 min von 6,5 auf 4,0 Hz“ stehen bei 5,25 Hz; nach zwölf Minuten sind 4,0 Hz erreicht.</p>

<p>Zwischen zwei Phasen gibt es keine Überblendung. Endet eine Phase bei 10 Hz und beginnt die nächste bei 6,5 Hz, springt die Schwebung an dieser Grenze. Genau so baut die Stille des Akasha: Die erste Phase endet bei 10 Hz, die zweite beginnt bei 6,5 Hz. Wer in einem eigenen Programm einen stetigen Verlauf will, setzt den Endwert der einen Phase gleich dem Startwert der nächsten.</p>

<p>Im Datenmodell gilt eine Phase als Rampe, sobald sich Start- und Endfrequenz um mindestens 0,05 Hz unterscheiden; darunter hält sie einen Wert. Bei der Stille des Akasha halten die Phasen eins und drei, die Phasen zwei und vier gleiten.</p>

<p>Die Daten der Vol.-Reihen kennen drei Kurvenformen: LINEAR gleichmäßig, SMOOTH_STEP weich anlaufend und auslaufend, EXPONENTIAL träge anlaufend und dann stark zunehmend. SMOOTH_STEP folgt der Kurve 3t² − 2t³, EXPONENTIAL der Kurve (e^t − 1) / (e − 1), jeweils mit t als normierter Zeit von 0 bis 1. Die Studio-Engine rechnet jede Phase geradlinig; die Kurvenform geht beim Übertragen nicht in die Engine ein.</p>

<p>Zwei Beispiele zeigen die Bauform. Glückseligkeit / Bliss-Kohärenz beginnt mit zwölf Minuten Öffnung, die von 10 auf 7,83 Hz weich absinkt; danach folgen zwölf Minuten von 7,83 auf 6,0 Hz und sechs Minuten Rückkehr auf 10 Hz. Basalt-Tiefschlaf aus Vol. 3 führt in zwölf Minuten von 9 auf 4,5 Hz, in achtzehn Minuten von 4,5 auf 2,0 Hz und in dreißig Minuten von 2,0 auf 0,9 Hz hinab.</p>

<p>Die Frequenz-Reise (Session-Rampe) im Tab Timer gleitet linear über die gesamte Sitzungsdauer von einem Startwert zu einem Zielwert. Sie ist standardmäßig aus; beim Laden eines Programms schaltet die App sie ab.</p>

<h3>Die Kategorien</h3>

<p>Fünfzehn Kategorien ordnen die Bibliothek nach der Absicht einer Übung. Der deutsche Name steht vor dem Schrägstrich, der englische dahinter.</p>

<ul>
<li>Geschäftsleute &amp; Executive Focus / Executive</li>
<li>Intelligenz, Lernen &amp; Kognition / Cognition</li>
<li>Anregend, Energie &amp; Tatkraft / Energy</li>
<li>Meditation &amp; Bewusstsein / Meditation</li>
<li>Schlaf &amp; Tiefenregeneration / Sleep</li>
<li>Stimmung &amp; Balance / Mood</li>
<li>Führung &amp; Verantwortung / Leadership</li>
<li>Souveränität &amp; Wirkmacht / Sovereign</li>
<li>Fokus &amp; Tiefe Arbeit / Focus</li>
<li>Lernen &amp; Aufnahme / Learning</li>
<li>Tiefe &amp; Innenschau / Depth</li>
<li>Kreativität &amp; Ideenfluss / Creativity</li>
<li>Ausgleich &amp; Balance / Equilibrium</li>
<li>Flow &amp; mühelose Spitzenleistung / Flow</li>
<li>Göttlich / Divine</li>
</ul>

<div class="callout info"><strong>Die Reihenfolge der Kategorien:</strong> Sie ist keine Rangfolge. „Göttlich“ trägt die Akzentfarbe Imperial Gold (#F5C97B) und steht nicht über „Ausgleich &amp; Balance“. Es sind fünfzehn Blickwinkel auf dasselbe Instrument. Wähle den, der heute gemeint ist.</div>

<p>Jedes Programm trägt genau eine Kategorie, und sie benennt die Absicht. Führung &amp; Verantwortung umfasst die Souveräne Führungskraft / Leadership-Allrounder, Souveränität &amp; Wirkmacht das Programm Confidence &amp; Selbstvertrauen, Ausgleich &amp; Balance den Tetrapolaren Magnet, Geschäftsleute &amp; Executive Focus die Krisen-Kälte / Druck-Immunität. Tiefe &amp; Innenschau versammelt Minimalismus &amp; Geistige Klarheit, die Stille des Akasha und die Lockerung der Matrizen. Fokus &amp; Tiefe Arbeit trägt Produktivität &amp; Deep Execution sowie Wissenschaftlichkeit &amp; Empirische Präzision, Lernen &amp; Aufnahme den Forschungsdrang &amp; Entdeckergeist. Stimmung &amp; Balance nimmt Glückseligkeit / Bliss-Kohärenz und die Smaragden-Alchemie auf, Meditation &amp; Bewusstsein die Kosmische Sprache und die Theta-Gamma-Gnosis, Schlaf &amp; Tiefenregeneration den Basalt-Tiefschlaf.</p>

<h3>Die Bibliothek</h3>

<p>Die Bibliothek im Tab Presets trägt die Überschrift PRESET-BIBLIOTHEK. Sie umfasst 189 Programme:</p>

<ul>
<li>26 klassische Programme,</li>
<li>38 aus den Expansion Packs: 15 aus Vol. 2, 23 aus dem Executive-, Leadership- und Sovereign-Pack,</li>
<li>23 aus Vol. 3, 30 aus Vol. 4 und 30 aus Vol. 5,</li>
<li>36 Göttliche Programme aus Vol. 6,</li>
<li>die Hermetischen Sechs der Version 1.0.13.</li>
</ul>

<p>Die Ansicht der Expansion Packs zeigt die 38 kuratierten Presets als Karten. Ein Tipp auf eine Karte zeigt Phasen, Frequenzverlauf und Übernahme, so der Hinweis der App. Die Schaltfläche „Im Studio anwenden“ überträgt Modus, Trägerwelle, Trägerfrequenz, die Startschwebung der ersten Phase und den Ambient-Pegel in den Studio-Zustand. Die volle Mehrphasenfolge läuft erst, wenn du das Programm aus der Bibliothek startest.</p>

<p>Eigene Programme entstehen im Tab Editor. Dort fügst du mit „Phase hinzufügen“ Phasen an, benennst sie unter „Phasen-Name“, setzt „Dauer“, „Start-Frequenz“ und „Ziel-Frequenz (Rampe)“, wählst „Kategorie“ und „Stimulations-Modus“, legst den „Standard Ambient-Klang“ fest und speicherst mit „Speichern &amp; Starten“. Im Tab Presets liegt daneben der LunarSight-Explorer mit 35 Einzelfrequenzen. Dort lassen sich Einzelfrequenzen mit „Als Favorit merken“ vormerken; ab Werk sind vier vorgemerkt.</p>

<p>Jede Karte nennt die Frequenzübersicht, den Modus und die Standard-Klangwelt. Die Schaltfläche mit dem Play-Symbol lädt ein Programm und startet es in einem Zug. Eigene Programme speichert die App in der Bibliothek; „Speichern &amp; Starten“ im Editor tut beides in einem Schritt.</p>

<h3>Vom Programm zur Sitzung</h3>

<p>Mit dem Laden eines Programms setzt die App die Sitzung neu. Die Timer-Dauer folgt der Summe aller Phasen, die Frequenz-Reise schaltet sich ab, und das Einblenden und Ausblenden nehmen ihre Standardwerte: fünf Sekunden hinein, zehn Sekunden hinaus. Die Meldung „Programm … geladen (N Min)“ bestätigt den Vorgang. Beim Einblenden steigt die Lautstärke über die ersten fünf Sekunden linear an, beim Ausblenden sinkt sie in den letzten zehn Sekunden linear ab.</p>

<p>Die Abschluss-Klangschale ist der sanfte Gong am Ende der Session. Der Hinweis im Timer lautet „Sanfter Gong am Ende der Session (für Schlaf deaktivieren)“, und bei Programmen der Kategorie Schlaf ist sie von Anfang an aus. Im Studio kennzeichnet AKTIVES PROGRAMM · PHASE den laufenden Abschnitt; der Hinweis „Kopfhörer“ erscheint bei Modi, die Kopfhörer verlangen, sonst „Ohne Kopfhörer“.</p>

<h3>Die Hermetischen Sechs</h3>

<p>Die Hermetischen Sechs sind die jüngste Gruppe der Bibliothek. Seit Version 1.0.13 sind sie eingebaut, und Android wie Windows tragen dieselben Werte. Einen JSON-Import brauchst du dafür nicht. Zusammen dauern die sechs Programme 220 Minuten und bestehen aus 21 Phasen. Die Ambient-Pegel sind Empfehlungen; du stellst sie am Ambient-Regler ein, gespeichert werden sie nicht im Programm. Die Tabelle nennt, was du einstellst und was du hörst.</p>

<table>
<tr><th>Programm</th><th>Dauer</th><th>Modus</th><th>Sphäre</th><th>Klangwelt</th><th>Träger</th><th>Phasen</th></tr>
<tr><td>Stille des Akasha</td><td>40 min</td><td>Binaural · Kopfhörer</td><td>Krone der Einsamkeit 136 (136,1 Hz)</td><td>Tibetisches Monochord</td><td class="mono">136,1 Hz</td><td>10 min bei 10 Hz · 12 min von 6,5 auf 4,0 Hz · 12 min bei 3,5 Hz · 6 min von 7,83 auf 10 Hz</td></tr>
<tr><td>Kosmische Sprache</td><td>35 min</td><td>Kombiniert · Kopfhörer</td><td>Diamant-Logos 741 (741 Hz)</td><td>Kristall-Klang</td><td class="mono">264 Hz</td><td>10 min von 10 auf 7,5 Hz · 15 min bei 5,5 Hz · 10 min bei 40 Hz</td></tr>
<tr><td>Tetrapolarer Magnet</td><td>30 min</td><td>Bilateral · Kopfhörer</td><td>Astral-Schachbrett 432 (432 Hz)</td><td>Generativer Tiefen-Drone</td><td class="mono">216 Hz</td><td>10 min bei 12 Hz · 12 min bei 7,83 Hz · 8 min bei 10,5 Hz</td></tr>
<tr><td>Lockerung der Matrizen</td><td>40 min</td><td>Binaural · Kopfhörer</td><td>Paradox-Äther 417 (417 Hz)</td><td>Weltraum-Drohne</td><td class="mono">208,5 Hz</td><td>10 min von 10 auf 7 Hz · 15 min bei 6,3 Hz · 10 min bei 4 Hz · 5 min von 8,5 auf 12 Hz</td></tr>
<tr><td>Theta-Gamma-Gnosis</td><td>45 min</td><td>Kombiniert · Kopfhörer</td><td>Kronen-Singularität 963 (963 Hz)</td><td>Kathedralen-Orgel</td><td class="mono">240,75 Hz</td><td>12 min von 14 auf 6 Hz · 15 min bei 6 Hz · 10 min bei 40 Hz · 8 min bei 10 Hz</td></tr>
<tr><td>Smaragden-Alchemie</td><td>30 min</td><td>Monaural · ohne Kopfhörer</td><td>Aura Solaris 528 (528 Hz)</td><td>Sphärenklang (Ambient-Pad)</td><td class="mono">264 Hz</td><td>10 min bei 7,83 Hz · 12 min bei 6,5 Hz · 8 min bei 10,5 Hz</td></tr>
</table>

<p><b>Stille des Akasha</b> gehört zur Kategorie Tiefe &amp; Innenschau. Vierzig Minuten, binaural, mit geschlossenen Over-Ear-Kopfhörern ohne Active Noise Cancelling. Der Ambient-Pegel liegt bei −14 dB. Die Haltung lautet: „Ich bin der Mittelpunkt meines Körpers, ein ruhiger Punkt jenseits von Raum und Zeit.“ Das Ziel laut Beschreibung ist eine tägliche Gedankenleere-Praxis und das bewusste Eintreten in das Akasha-Prinzip. Für sehr Geübte kann Phase 3 auf 0,5 Hz (Epsilon) gesenkt werden.</p>

<p><b>Kosmische Sprache</b> gehört zur Kategorie Meditation &amp; Bewusstsein. Fünfunddreißig Minuten, kombiniert aus binauraler Phasenverschiebung und isochronen Pulsen, mit Kopfhörern. Die Sphäre ist Diamant-Logos 741 (741 Hz), der Träger liegt bei 264 Hz, der Ambient-Pegel bei −14 dB. Die Haltung lautet: „Der Laut ist keine akustische Schwingung, sondern eine schöpferische Ur-Vibration.“ Die dritte Phase hält 40 Hz zehn Minuten lang. 40 Hz liegt im Gamma-Bereich, der in der App von 30 bis 100 Hz reicht.</p>

<p><b>Tetrapolarer Magnet</b> gehört zur Kategorie Ausgleich &amp; Balance. Dreißig Minuten, bilateral 3D, also ein weiches Wandern zwischen links und rechts, mit Kopfhörern. Die Sphäre ist Astral-Schachbrett 432 (432 Hz), der Träger 216 Hz, der Ambient-Pegel −13 dB. Die Haltung lautet: „Ordnung beginnt im Gleichgewicht der inneren Kräfte.“ Das Ziel laut Beschreibung: tägliche Elementeharmonisierung und Erdung bei innerer Unruhe.</p>

<p><b>Lockerung der Matrizen</b> gehört zur Kategorie Tiefe &amp; Innenschau. Vierzig Minuten, binaural, mit Kopfhörern. Die Klangwelt ist die Weltraum-Drohne, die Sphäre Paradox-Äther 417 (417 Hz), der Träger 208,5 Hz, der Ambient-Pegel −14 dB. Die Haltung lautet: „Der Körper ruht; das Bewusstsein tritt frei durch die Schwelle.“ Das Ziel laut Beschreibung: gezielte Übungen zur Bewusstseinsversetzung, Mentalreisen und luzide Schwellenzustände.</p>

<p><b>Theta-Gamma-Gnosis</b> gehört zur Kategorie Meditation &amp; Bewusstsein. Fünfundvierzig Minuten, kombiniert, mit Kopfhörern. Die Klangwelt ist die Kathedralen-Orgel, die Sphäre Kronen-Singularität 963 (963 Hz), der Träger 240,75 Hz, der Ambient-Pegel −13 dB. Die Haltung lautet: „Nicht greifen, sondern empfangen – in der Kohärenz öffnet sich das Tor.“ Das Ziel laut Beschreibung: tiefe Invokationen, Sigillen-Aufladung und transformative Bewusstseinsarbeit. Die Phase bei 40 Hz dauert zehn Minuten.</p>

<p><b>Smaragden-Alchemie</b> gehört zur Kategorie Stimmung &amp; Balance. Dreißig Minuten, monaural, auch ohne Kopfhörer nutzbar. Die Klangwelt ist der Sphärenklang (Ambient-Pad), die Sphäre Aura Solaris 528 (528 Hz), der Träger 264 Hz, der Ambient-Pegel −13 dB. Die Haltung lautet: „Fülle ist eine Ausrichtung, kein Kampf.“ Das Ziel laut Beschreibung: tägliche Manifestations-, Spiegel- und Fülle-Rituale.</p>

<div class="callout info"><strong>Sicherheitshinweis:</strong> Nicht anwenden bei Epilepsie oder anderen Anfallsleiden, bei implantiertem Herzschrittmacher oder Defibrillator, in der Schwangerschaft sowie bei akuten psychiatrischen Erkrankungen. Delta-, Theta- und Epsilon-Programme niemals im Straßenverkehr oder beim Bedienen von Maschinen hören. Leise hören – 60 % Lautstärke genügen. Bei Unwohlsein, Schwindel oder Kopfschmerzen sofort abbrechen.</div>

<div class="endline">— Ende von Kapitel 5 —</div>

