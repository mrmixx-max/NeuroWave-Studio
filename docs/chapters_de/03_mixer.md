<span class="kicker">Kapitel 3</span>
<h2>Die Waage der drei Ebenen — Der unabhängige Mixer</h2>

<p class="lead">Drei Ebenen, drei Regler und eine Hand, die sie zueinander stellt. Spur A trägt die Frequenz, Spur B trägt den Raum, der Master entscheidet, was hinausgeht. Dieses Kapitel nennt die Regler so, wie sie auf dem Bildschirm stehen, rechnet ihre Werte nach und zeigt, warum zwei getrennte Wege mehr sind als ein einziger.</p>

<h3>Die drei Bänder</h3>

<p><strong>Der Entrainment-Bus</strong> ist Spur A. Auf Android heißt er „Gehirnwellen-Spur“ mit dem Untertitel „Binaural / Isochron / Monaural“, unter Windows „Ton-Lautstaerke“. Er trägt das Frequenzsignal in einem von fünf Modi: Binaurale Beats, Isochrone Töne, Monaurale Beats, Bilateral 3D-Pan oder Kombiniert (Binaural + Isochron). Binaurale Beats, der Bilateral 3D-Pan und der kombinierte Modus verlangen Kopfhörer; Isochrone Töne und Monaurale Beats nicht. Auf Android reicht die Trägerfrequenz im Studio von 40 bis 963 Hertz, der Beat von 0,1 bis 60 Hertz. Dieser Bus ist der eigentliche Träger der Übung.</p>

<p><strong>Der Ambient-Bus</strong> ist Spur B. Auf Android heißt er „Ambient &amp; Natur-Spur“, unter Windows „Ambient-Lautstaerke“. Er trägt die Klangwelt: Tibetisches Monochord, Kristall-Klang, Generativer Tiefen-Drone, Weltraum-Drohne, Kathedralen-Orgel, Sphärenklang (Ambient-Pad) und Naturgeräusche wie Ozeanbrandung oder Sommernacht-Regen. Die Göttlichen Klangsphären (Vol. 6) fließen ebenfalls in Spur B, unter Windows auch die Dark-Space-Sphären (Vol. 5). Die Absicht der Anordnung ist klar: ein tiefer Drone, der den Puls von unten trägt, ein heller Chor, der ihn oben hält.</p>

<p><strong>Der Master</strong> ist die Summe. Er fasst Spur A und Spur B zusammen; am Ende der Kette biegt eine tanh-Kurve die Spitzen weich, bevor sie hart übersteuern. Auf Android läuft der Master-Regler von 0 bis 100 Prozent, unter Windows als „Master-Lautstaerke“ in Dezibel.</p>

<p>Daß diese drei Bänder unabhängig sind, ist die eigentliche Leistung. Ein einziger Lautstärkeregler würde bedeuten: lauter Entrainment heißt lauter Ambient. Zwei getrennte Regler bedeuten: du kannst das Signal klar und die Klangwelt leise halten — oder umgekehrt. Dazu kommt der Crossfader, auf Android „HARMONISCHER CROSSFADER“: Bei −1 läuft nur Spur A, bei +1 nur Spur B, in der Mitte stehen beide im Verhältnis 50/50. Auf Android springt er bei einer Auslenkung unter 0,035 in die Mitte. Beide Spuren folgen einer Equal-Power-Kurve: Spur A mit cos, Spur B mit sin.</p>

<h3>Der Ambient-Bus: −60 dB bis +6 dB</h3>

<p>Die Dezibel-Skala ist keine Spielerei, sondern eine Rechnung. Jeder Wert wird als Faktor gelesen: 10 hoch (Dezibel durch 20). −60 dB ist nicht „sehr leise“, sondern <strong>echte Stille</strong>: der Pegel ist exakt 0,0, ohne Restrauschen und ohne Restsignal. +6 dB entspricht dem Faktor 1,995, praktisch der doppelten Amplitude. Bei −14 dB steht der Regler auf dem Faktor 0,2; auf diesem Wert startet die Drohnen-Engine der Sphären.</p>

<p>Sichtbar wird die Skala unter Windows: Ton-Lautstaerke, Ambient-Lautstaerke und Master-Lautstaerke sind dort Schieberegler in Dezibel, jeder von −60,0 bis +6,0 dB. Auf Android zeigt der Ambient-Regler Prozent von 0 bis 100. Die Göttlichen Klangsphären rechnen diesen Wert intern in Dezibel um und enden dort bei 0 dB; ein Anheben über den Nullpunkt gibt es auf Android nicht.</p>

<p>Wer den Ambient-Bus auf −60 dB stellt, hört die Sphäre nicht mehr. Das ist gewollt: Die Übung kennt Sitzungen, in denen jede Klangwelt stört, und für sie ist diese Stufe da. Wer ihn auf −14 dB stellt, hört die Klangwelt deutlich, aber unter dem Entrainment.</p>

<h3>Der Master-Pegel</h3>

<p>Der Master ist der letzte Regler vor dem Ohr. Auf Android startet er bei 85 Prozent, unter Windows bei −1,4 dB. Je höher er steht, desto früher greift die tanh-Kurve; die Summe wird dann stärker gebogen und wächst nicht mehr im selben Maß. Am Ende einer Sitzung erklingt auf Android, sofern im Timer aktiviert, eine Endglocke: Grundton 256 Hertz, Anschlag in 0,04 Sekunden, Ausklang nach 5,5 Sekunden. Sie wird mit dem Master skaliert und vor der Kurve addiert. Außerdem blendet jede Sitzung auf Android standardmäßig in 5 Sekunden ein und in 10 Sekunden aus; beide Spuren folgen diesem Verlauf.</p>

<h3>Die 20-Millisekunden-Glättung</h3>

<p>Ein Pegel springt nie. Die Sphären-Engines glätten ihren Ambient-Pegel mit einem Ein-Pol-Filter von 20 Millisekunden Zeitkonstante. Beim Stummschalten löst die Vol.-5-Engine den Wert unterhalb von 0,00001 (−100 dB) hart auf null; vom Startwert −14 dB aus dauert das rund 200 Millisekunden. Wer den Ambient-Bus stummschaltet, hört den Klang deshalb ausgleiten, nicht abbrechen.</p>

<p>Die Fader der Mischstufe auf Android gehen einen anderen, ebenso sauberen Weg: Sie gleiten pro Sample mit dem Faktor 0,0022 auf ihr Ziel zu. Bei 44,1 Kilohertz ist das eine Zeitkonstante von rund 10 Millisekunden. Die Regel bleibt dieselbe: Ein Sample, das sofort auf null springt, knackt.</p>

<h3>Der 1,5-Sekunden-Crossfade</h3>

<p>Wenn die Sphäre wechselt, geschieht das nicht hart, sondern in einem Equal-Power-Crossfade über 1,5 Sekunden, das sind 72.000 Samples bei 48 Kilohertz. Die alte Sphäre wird mit cos gewichtet, die neue mit sin — nicht linear, sondern so, daß die Leistung in der Mitte nicht einbricht. Ein linearer Crossfade verlöre bei zwei unabhängig klingenden Sphären rund 3 Dezibel. Der Wechsel ist als Übergang hörbar, nicht als Sprung. Er gehört zur Engine der Sphären Vol. 5.</p>

<h3>Warum die Übung leise beginnt</h3>

<p>Dies ist der wichtigste Satz dieses Kapitels: Der Ambient-Bus hat eine Stufe, die keine Klangwelt mehr ist. −60 dB ist der Nullwert, alles darüber ist Klang. Wer die Übung leise beginnt, gibt dem Entrainment den Vorrang. Die Absicht ist, daß die Aufmerksamkeit beim Puls bleibt und nicht bei der Klangwelt — eine Praxis, keine Messung.</p>

<p>Ein lauter Ambient-Bus verlangt Aufmerksamkeit für sich selbst. Ein leiser erlaubt, sie zu lenken: Wer die Klangwelt leise hält, lässt dem Geist den Weg nach innen, statt ihn nach außen horchen zu lassen.</p>

<div class="callout info"><strong>Die goldene Regel:</strong> Stelle den Ambient-Bus so ein, daß du die Sphäre gerade noch wahrnimmst, wenn du still sitzt. Nicht lauter.</div>

<h3>Ein konkreter Weg durch den Mixer</h3>

<p>Wer beginnt, geht in vier Schritten vor, von den Ausgangswerten aus, die der Mixer ohne gespeicherte Einstellungen trägt. Erstens: den Master auf 85 Prozent lassen (unter Windows −1,4 dB). Zweitens: Spur A, die Gehirnwellen-Spur, auf 72 Prozent stellen (Windows: −2,9 dB). Drittens: Spur B, die Ambient &amp; Natur-Spur, auf 68 Prozent stellen (Windows: −3,3 dB). Viertens: erst hören, dann korrigieren. Ist die Sphäre zu präsent, senke Spur B, bis du sie gerade noch wahrnimmst, wenn du still sitzt.</p>

<p>Wer diese vier Schritte kennt, braucht keine Anleitung mehr. Der Mixer ist dann kein Bedienfeld, sondern ein Instrument.</p>

<div class="endline">— Ende von Kapitel 3 —</div>
