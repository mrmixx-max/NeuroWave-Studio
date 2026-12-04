//! LunarSight-Frequenzbibliothek - 35 kuratierte Presets.
//! Quelle der Werte: LunarSight Frequency Listing (vgl. Android-Katalog).

use crate::model::{EntrainmentMode, FrequencyPreset};

pub fn lunar_presets() -> Vec<FrequencyPreset> {
    vec![
        FrequencyPreset::new(
            "Epsilon Tiefen-Stille", 0.3, 136.1, EntrainmentMode::Binaural,
            "Epsilon / Delta",
            "Ultra-langsame Gehirnwellen unter 0,5 Hz — laut LunarSight verbunden mit außergewöhnlichen Bewusstseinszuständen, tiefer yogischer Stille und geistiger Klarheit.",
        ),
        FrequencyPreset::new(
            "Tiefe Entspannung & Linderung", 0.5, 174.0, EntrainmentMode::Binaural,
            "Epsilon / Delta",
            "Übergang von Epsilon zu Delta (0,5 Hz): tief entspannend, begleitend bei Kopfschmerzen und Verspannungen, ideal für ruhige Abend-Sessions.",
        ),
        FrequencyPreset::new(
            "Vitalität & Regeneration", 1.05, 174.0, EntrainmentMode::Binaural,
            "Epsilon / Delta",
            "Klassische LunarSight-Frequenz (1,05 Hz), assoziiert mit nächtlicher Erholung, tiefer körperlicher Regeneration und erholsamer Schlafqualität.",
        ),
        FrequencyPreset::new(
            "Delta Tiefschlaf-Basis", 1.5, 150.0, EntrainmentMode::Binaural,
            "Epsilon / Delta",
            "Sanfte 1,5 Hz Delta-Wellen für tiefen, traumlosen Schlaf und ruhige Entlastung nach geistig fordernden Tagen.",
        ),
        FrequencyPreset::new(
            "Tiefschlaf & Beruhigung", 2.5, 174.0, EntrainmentMode::Binaural,
            "Epsilon / Delta",
            "2,5 Hz unterstützt das Loslassen von innerer Unruhe und fördert sanftes Einschlafen sowie tiefe körperliche Entspannung.",
        ),
        FrequencyPreset::new(
            "Erholsamer Nachtschlaf", 3.4, 180.0, EntrainmentMode::Hybrid,
            "Epsilon / Delta",
            "3,4 Hz bildet die klassische LunarSight-Einschlaf-Frequenz nahe der Delta-Theta-Grenze für ruhige, tiefe Nachtruhe.",
        ),
        FrequencyPreset::new(
            "Schamanisches Bewusstsein", 4.5, 136.1, EntrainmentMode::Isochronic,
            "Theta",
            "4,5 Hz entspricht dem klassischen rhythmischen Trommel-Puls traditioneller Meditation — öffnet tiefe innere Bilderwelten.",
        ),
        FrequencyPreset::new(
            "Tiefe Introspektion", 4.9, 192.0, EntrainmentMode::Binaural,
            "Theta",
            "4,9 Hz induziert tiefe Entspannung, nach innen gerichtete Achtsamkeit und sanften Übergang in meditative Stille.",
        ),
        FrequencyPreset::new(
            "Innere Führung & Intuition", 5.5, 216.0, EntrainmentMode::Binaural,
            "Theta",
            "5,5 Hz fördert nach LunarSight den Zugang zu Intuition, kreativer Eingebung und klaren inneren Erkenntnissen.",
        ),
        FrequencyPreset::new(
            "Gedächtnis & Beschleunigtes Lernen", 6.3, 220.0, EntrainmentMode::Binaural,
            "Theta",
            "6,3 Hz unterstützt emotionale Integration, bildhaftes Vorstellungsvermögen und vertiefte Gedächtnisverarbeitung.",
        ),
        FrequencyPreset::new(
            "Kreative Problemlösung", 7.5, 240.0, EntrainmentMode::Binaural,
            "Theta",
            "7,5 Hz an der Theta-Alpha-Schwelle: ideal für künstlerische Ideen, freies Assoziieren und entspannte Inspiration.",
        ),
        FrequencyPreset::new(
            "Schumann-Resonanz (Erdfrequenz)", 7.83, 200.0, EntrainmentMode::Binaural,
            "Schumann",
            "7,83 Hz — die fundamentale elektromagnetische Resonanz der Erde. Laut LunarSight erdend, stressausgleichend und belebend wie ein Tag in der Natur.",
        ),
        FrequencyPreset::new(
            "Schumann II · Erd-Oberton", 14.1, 282.0, EntrainmentMode::Isochronic,
            "Solfeggio",
            "14,1 Hz (zweite Schumann-Harmonische): fördert ruhige Wachheit, Präsenz und ausdauernde mentale Klarheit ohne Hektik.",
        ),
        FrequencyPreset::new(
            "Schumann III · Energie-Resonanz", 20.3, 320.0, EntrainmentMode::Isochronic,
            "Solfeggio",
            "20,3 Hz (dritte Schumann-Harmonische): aktivierend gegen Müdigkeit und hilfreich für fokussiertes Arbeiten.",
        ),
        FrequencyPreset::new(
            "Schumann V · Pyramiden-Resonanz", 33.0, 396.0, EntrainmentMode::Binaural,
            "Solfeggio",
            "33,0 Hz (fünfte Schumann-Harmonische / hohe Bewusstseinsfrequenz): strahlend klar für wache, präsente Meditation.",
        ),
        FrequencyPreset::new(
            "Kreativität & Ausdruck", 8.22, 256.0, EntrainmentMode::Binaural,
            "Alpha",
            "8,22 Hz am unteren Alpha-Rand: sanfte Brücke zwischen bildhafter Theta-Kreativität und wachem Ausdruck.",
        ),
        FrequencyPreset::new(
            "Harmonische Ruhe", 9.41, 264.0, EntrainmentMode::Binaural,
            "Alpha",
            "9,41 Hz zentriert den Geist im angenehmen Alpha-Leerlauf — ideal zum Abschalten nach der Arbeit.",
        ),
        FrequencyPreset::new(
            "Alpha Kern-Entspannung", 10.0, 256.0, EntrainmentMode::Binaural,
            "Alpha",
            "10,0 Hz — die zentrale Alpha-Frequenz des entspannten, aber wachen Gehirns. Unterstützt Körper-Geist-Integration, klare Ruhe und positive Stimmung.",
        ),
        FrequencyPreset::new(
            "Geist-Körper-Harmonie", 10.5, 285.0, EntrainmentMode::Binaural,
            "Alpha",
            "10,5 Hz verbindet ruhige Achtsamkeit mit ausgeglichener Wachheit — hervorragend mit sanftem Bilateral-Panning.",
        ),
        FrequencyPreset::new(
            "Zentrierung & Mentale Stabilität", 12.0, 288.0, EntrainmentMode::Binaural,
            "Alpha",
            "12,0 Hz an der Grenze zu Low-Beta (SMR): zentriert, ordnet Gedanken und schafft ruhige geistige Präsenz.",
        ),
        FrequencyPreset::new(
            "SMR Entspannter Fokus", 14.0, 300.0, EntrainmentMode::Binaural,
            "Beta",
            "14,0 Hz Sensomotorischer Rhythmus (Low Beta): ruhige, stabile Aufmerksamkeit ohne Nervosität — ideal zum Lesen und Studieren.",
        ),
        FrequencyPreset::new(
            "Konzentriertes Denken", 15.4, 320.0, EntrainmentMode::Binaural,
            "Beta",
            "15,4 Hz aktiviert klare äußere Aufmerksamkeit und strukturiertes analytisches Arbeiten.",
        ),
        FrequencyPreset::new(
            "Beta Aktivierung & Wachheit", 18.0, 340.0, EntrainmentMode::Binaural,
            "Beta",
            "18,0 Hz Mid-Beta: schärft Urteilskraft, logisches Denken und geistige Reaktionsschnelligkeit.",
        ),
        FrequencyPreset::new(
            "Energie-Boost gegen Müdigkeit", 20.0, 360.0, EntrainmentMode::Binaural,
            "Beta",
            "20,0 Hz belebt den Geist bei Nachmittagstiefs und fördert wache Ausdauer bei komplexen Aufgaben.",
        ),
        FrequencyPreset::new(
            "40 Hz Gamma Höchstleistung", 40.0, 432.0, EntrainmentMode::Binaural,
            "Solfeggio",
            "40,0 Hz — die bekannteste Gamma-Frequenz auf LunarSight und in der Neurowissenschaft: unterstützt komplexe Informationsverarbeitung, Problemlösung und hohe neuronale Synchronität.",
        ),
        FrequencyPreset::new(
            "Tantrische Energie & Präsenz", 55.0, 440.0, EntrainmentMode::Binaural,
            "Gamma",
            "55,0 Hz Hoch-Gamma: auf LunarSight mit intensiver yogischer Bewusstheit und dynamischer geistiger Klarheit verknüpft.",
        ),
        FrequencyPreset::new(
            "Gamma Kristall-Klarheit", 70.0, 528.0, EntrainmentMode::Binaural,
            "Gamma",
            "70,0 Hz hohe Gamma-Schwingung für intensive, kurze Fokus-Sprints und wache Geistesgegenwart.",
        ),
        FrequencyPreset::new(
            "136,1 Hz · Kosmisches Om (Erdenjahr)", 7.83, 136.1, EntrainmentMode::Binaural,
            "Solfeggio",
            "Klassischer 136,1 Hz Om-Trägerton (32. Oktave des Erdenjahres) kombiniert mit 7,83 Hz Schumann-Schwebung für tiefe Meditation.",
        ),
        FrequencyPreset::new(
            "174 Hz · Fundament & Geborgenheit", 3.0, 174.0, EntrainmentMode::Binaural,
            "Solfeggio",
            "Tiefster Solfeggio-Trägerton (174 Hz) mit sanfter 3 Hz Delta-Schwebung für maximale körperliche Ruhe und Loslassen.",
        ),
        FrequencyPreset::new(
            "396 Hz · Befreiung & Leichtigkeit", 6.0, 396.0, EntrainmentMode::Binaural,
            "Solfeggio",
            "Solfeggio 396 Hz kombiniert mit 6 Hz Theta-Schwebung zum Lösen emotionaler Anspannung.",
        ),
        FrequencyPreset::new(
            "432 Hz · Naturton-Harmonie", 10.0, 432.0, EntrainmentMode::Binaural,
            "Solfeggio",
            "Warmer 432 Hz Kammerton gepaart mit 10 Hz Alpha-Wellen für harmonische Entspannung und klaren Geist.",
        ),
        FrequencyPreset::new(
            "528 Hz · Transformation & Herzklang", 7.83, 528.0, EntrainmentMode::Binaural,
            "Solfeggio",
            "Die berühmte 528 Hz Solfeggio-Frequenz in Resonanz mit 7,83 Hz Schumann-Schwebung — strahlend, klar und harmonisierend.",
        ),
        FrequencyPreset::new(
            "639 Hz · Verbindung & Empathie", 8.5, 639.0, EntrainmentMode::Binaural,
            "Solfeggio",
            "Solfeggio 639 Hz mit sanftem 8,5 Hz Alpha-Entrainment für Ausgeglichenheit und innere Verbundenheit.",
        ),
        FrequencyPreset::new(
            "852 Hz · Intuition & Wachheit", 6.5, 852.0, EntrainmentMode::Binaural,
            "Solfeggio",
            "Kristallklarer 852 Hz Solfeggio-Träger mit 6,5 Hz Theta-Wellen für stille Kontemplation und tiefe Einsicht.",
        ),
        FrequencyPreset::new(
            "963 Hz · Reine Stille & Weite", 40.0, 963.0, EntrainmentMode::Binaural,
            "Solfeggio",
            "Höchste Solfeggio-Frequenz (963 Hz) gepaart mit 40 Hz Gamma-Puls für lichtvolle, hochwache Meditation.",
        ),
    ]
}
