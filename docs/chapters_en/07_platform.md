<span class="kicker">Chapter 7</span>
<h2>Two Gates, One Instrument — Windows &amp; Android</h2>

<p class="lead">Two gates lead to the same instrument. Both editions carry 189 programs, 23 spheres from Vol. 5, 36 Divine Spheres and 35 single frequencies; five modes and six frequency bands are the same on both paths. What differs are the ways through the threshold: the operation, the exchange of files and everything that lies around the programs. This chapter leads through both gates — entry, headphones, recording, files, widget and operation without a network.</p>

<h3>The Windows edition (Rust)</h3>

<p>The Windows edition is written in Rust. Its interface runs on egui and eframe, its audio output on cpal. The tones are produced in the output callback of the audio engine. There are two files: the portable <em>NeuroWave.exe</em>, which starts without installation, and the installer <em>NeuroWaveSetup.exe</em>. The installer places the app in the user profile, under <em>%LOCALAPPDATA%\Programs\NeuroWave Studio</em>, and requires no administrator rights. In this edition the safety notice stands as a fixed bottom bar.</p>

<p><strong>The entry:</strong> Start the <em>NeuroWave.exe</em>. In the <em>Presets</em> tab stands the switch <em>Programs (189)</em>; its other position is called <em>Frequencies (35)</em>. Choose a program from the list. Loading sets the mode, the ambience, the frequency and the duration, but starts nothing. The <em>▶ Start</em> switch sits in the transport row of the <em>Studio</em> and <em>Timer</em> tabs. In the <em>Mixer</em> tab stand <em>Ambience volume</em>, <em>Master volume</em> and the <em>Crossfader</em>, which runs from −1 (generator) to +1 (ambience).</p>

<p><strong>The recording:</strong> In the <em>Timer</em> tab stands the block <em>Recording / Export</em>. It writes what you hear, including ambience and volume, into the chosen output folder: as WAV (16-bit, lossless) or as MP3 (192 kbit/s). The recording takes its sample rate from the default output device; the code sets no fixed rate. The recording runs in real time: a 45-minute session takes 45 minutes. If you start a recording while playback is stopped, playback starts as well.</p>

<p><strong>The settings:</strong> Every five seconds the Windows app saves mode, mixer, timer and ambience into <em>settings.json</em> under <em>%APPDATA%\NeuroWave Studio</em>. At start it reads the file again.</p>

<h3>The Android edition (Kotlin)</h3>

<p>The Android edition runs from Android 7.0 and is the lighter of the two gates. It is distributed as a debug APK through the GitHub releases, for example as <em>NeuroWave-Android-1.0.13-debug.apk</em>. The tones are produced on the device. Playback runs as a foreground service with a media notification and a stop switch; it keeps running when you leave the app.</p>

<p><strong>The entry:</strong> Install the APK and open the app. At the bottom runs the bar with <em>Studio</em>, <em>Mixer</em>, <em>Presets</em>, <em>Editor</em> and <em>Timer</em>. In the <em>Presets</em> tab choose the sub-tab <em>Programs</em>. On the card of a program stands the playback switch; it opens the studio and starts the program at once. At the top right stands the help symbol, beside it the switch between German and English. The safety notice is in the <em>Timer</em> tab.</p>

<p><strong>The widget:</strong> The widget <em>NeuroWave Studio</em> is a quick access to the most recently played sessions. Depending on its size it shows up to three buttons, one per cell. Without a played session it reads <em>No sessions yet</em>. A tap on a button opens the app in the studio and starts the program.</p>

<p><strong>Export and import:</strong> A program is a JSON file. In the editor you export it: save it through the file manager, send it via the share sheet, or copy the text to the clipboard. With <em>Import JSON</em> you load one or several programs from a file or from pasted text; they are saved as own programs. In the <em>Presets</em> tab you export all own programs as a ZIP (<em>Own as ZIP</em>): each program as its own JSON file inside the archive, shared via the share sheet. The same tab offers a file import for JSON files. The library's programs are built in; they need no import.</p>

<h3>Choosing the headphones</h3>

<p>This is no side matter. Three principles:</p>

<p><strong>Binaural, bilateral and combined programs need headphones.</strong> This concerns the modes Binaural beats, Bilateral 3D pan and Hybrid (binaural + isochronic). The app says so: on Android a headphone symbol appears in the studio; on Windows the note “Stereo headphones recommended”. Binaural needs two separate channels. A headphone that merges both channels into one mono signal does not carry the difference.</p>

<p><strong>Isochronic and monaural need no headphones.</strong> They work through any loudspeaker, including the phone's. The app says so as well: “Works without headphones too”.</p>

<p><strong>Closed over-ear headphones without active noise cancelling.</strong> The Stillness of Akasha asks for them explicitly. The other binaural, bilateral and combined Hermetic programs ask for headphones; Emerald Alchemy is monaural and usable without headphones.</p>

<h3>Offline sovereignty</h3>

<p>NeuroWave Studio downloads nothing. The app needs no account and no subscription, and it contains no sound files: the sounds come into being while they play. The Android edition holds no internet permission and no network code; the Windows edition links no network library. The code contains no telemetry.</p>

<p>The practical consequence: the app works in an aeroplane, in a cellar, in a country without a network. It needs no server, so there is no server that could be switched off.</p>

<p>One exception lies with the operating system. The Android edition is open to the system backup: <em>allowBackup</em> is set, the backup rules are empty. Own programs and settings can reach the device backup that way. The app itself uploads nothing.</p>

<h3>A responsible note</h3>

<p>Brainwave entrainment is meant as a tool for relaxation and concentration. It does not replace medical diagnosis or treatment. The wording of the safety notice stands in the app; the points below apply in full.</p>

<p><strong>Contraindications:</strong> Do not use with epilepsy or other seizure disorders, with an implanted pacemaker or defibrillator, during pregnancy, or with an acute psychiatric condition; so reads the safety notice of the app. With a tendency to seizures, with pacemakers, during pregnancy, with psychiatric conditions or under the influence of psychotropic drugs, seek medical advice first.</p>

<p><strong>Gamma:</strong> The gamma band runs from 30 to 100 Hz. Programs with gamma frequencies should be introduced slowly.</p>

<p><strong>In road traffic:</strong> No entrainment while driving, while walking in traffic or while operating machinery. Delta, theta and epsilon programs are never to be listened to in road traffic or while operating machinery; so reads the note of the app. The programs are meant for seated, protected situations.</p>

<p><strong>The volume:</strong> Listen quietly; 60 % is enough. If you feel unwell, dizzy or get a headache, stop at once; so reads the note of the app.</p>

<p><strong>The sensible attitude:</strong> A tool one knows is more useful than one to which one blindly trusts. Begin quietly, begin briefly, and listen to your body — not to the number.</p>

<div class="final-box">
  <div class="fb-icon">◆</div>
  <h3>You now have everything in hand</h3>
  <p>189 programs, 23 spheres from Vol. 5, 36 Divine Spheres, 35 single frequencies, five modes and six frequency bands. The rest is not technique but attention. Simply begin: open the app, choose a program, start.</p>
</div>

<div class="endline">— End of the manual · NeuroWave Studio v1.0.13 · 7 chapters —</div>