# =====================================================================
#  NeuroWave Studio - R8/ProGuard-Regeln fuer den Release-Build
# =====================================================================
#
#  Die App ist bewusst reflexionsfrei: keine kotlinx.serialization, kein
#  Gson/Moshi, kein Firebase. JSON wird ueber das Android-eigene org.json
#  gelesen, das keine Keep-Regeln braucht. Deshalb ist diese Datei kurz -
#  bis auf die Enum-Regel in Abschnitt 1.
#
#  Geprueft gegen app/src/main/java/com/example/.
# =====================================================================


# ---------------------------------------------------------------------
#  1. ENUM-KONSTANTENNAMEN ERHALTEN  (zwingend!)
# ---------------------------------------------------------------------
#
#  PresetRepository speichert eigene Programme als JSON und liest sie
#  ueber den Namen zurueck:
#
#      put("category", p.category.name)                       // schreiben
#      ProgramCategory.valueOf(obj.optString("category"))     // lesen
#
#  R8 darf Enum-Konstanten umbenennen, wenn es sie fuer unerreichbar
#  haelt. Dann schlaegt valueOf() nach dem Update still fehl und
#  gespeicherte Nutzerprogramme gehen verloren - ohne Fehlermeldung,
#  weil der Aufruf in runCatching steht.
#
#  Betroffen: ProgramCategory, EntrainmentMode, DefaultAmbientSound,
#             CarrierWave, OscilloscopeMode, AmbientWorldV2, RampCurveV2
#
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}


# ---------------------------------------------------------------------
#  2. LESBARE CRASH-BERICHTE
# ---------------------------------------------------------------------
#
#  Ohne diese Zeilen zeigen Stacktraces aus der Play Console nur
#  "a.b.c(SourceFile:1)" statt echter Datei- und Zeilennummern.
#  Kostet etwas Groesse, spart bei jedem Fehlerbericht viel Zeit.
#
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile


# ---------------------------------------------------------------------
#  3. KOTLIN / COROUTINES
# ---------------------------------------------------------------------
#
#  Die Kotlin-Metadaten sind durch die mitgelieferten Regeln abgedeckt,
#  Coroutines brauchen keine zusaetzlichen Regeln. Die folgenden Zeilen
#  unterdruecken nur Warnungen ueber Klassen, die zur Compile-Zeit
#  bekannt, zur Laufzeit aber nicht vorhanden sind.
#
-dontwarn kotlinx.coroutines.**
-dontwarn org.jetbrains.annotations.**


# ---------------------------------------------------------------------
#  4. COMPOSE
# ---------------------------------------------------------------------
#
#  Jetpack Compose ist seit AGP 8 vollstaendig R8-kompatibel. Die frueher
#  ueblichen breiten Keep-Regeln fuer androidx.compose.** sind nicht mehr
#  noetig und wuerden den Schrumpf-Effekt zerstoeren - der
#  Compose-Compiler liefert seine eigenen Regeln mit.
#
#  Keine Regeln noetig.


# ---------------------------------------------------------------------
#  5. PRUEFBEFEHL NACH DEM RELEASE-BUILD
# ---------------------------------------------------------------------
#
#  R8 entfernt unbenutzte Klassen. Da die App keine Netzwerkbibliothek
#  und keine INTERNET-Berechtigung hat, darf im Release-Artefakt kein
#  Netzwerkcode mehr stecken. Gegenprobe fuer das Data-Safety-Formular:
#
#      ./gradlew assembleRelease
#      unzip -p app/build/outputs/apk/release/app-release.apk classes.dex \
#        | strings | grep -iE "http://|https://|okhttp" | head
#
#  Erwartung: nur harmlose XML-Namespace-Strings, kein Client-Code.
#
