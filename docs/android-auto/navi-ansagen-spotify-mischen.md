# Navi-Ansagen und Spotify: wer stoppt die Musik? (05.12.2026)

Anlass: Daniel, 05.12. 17:26 MEZ: „Lassen sich Navi-Ansagen mit Spotify-Ausgaben mischen? Es nervt, dass
Spotify immer stoppt.“ Ziel: Musik bei einer Ansage nur leiser (Ducking), nicht weg.

Status: **Analyse fertig, Fix entworfen (RC56-Kandidat „guidmix“), noch nichts gebaut.** Keine Datei der
AP-Protection-Liste betroffen, alles würde im AndroidAuto-Blob laufen.

## 1. Befund aus den Logs: das Handy pausiert Spotify bei Ansagen nicht

Fahrt 04.12. 07:53 (`/mnt/project-files/logs/fahrt-20261204-0753/`, RC5x mit media=1, trace=1), Sitzung 1:

- Spotify spielt ab 60,9 s (`media.log`: `S state=2`). Danach bis Sitzungsende (758 s) nur
  Titelwechsel (`state=1 pos=0` → `state=2` bei 333 s und 656 s). **Kein `state=3` (Pause).**
- Zielführung aktiv von 105 s bis 641 s (`nav.log`: `S 1` … `S 2`).
- In der Zeit **9 Ansagen** auf dem Guidance-Kanal (`aatrace.log`, Kanal 6, 0x8001 START / 0x8002 STOP):
  105,5 / 178,3 / 195,5 / 312,5 / 326,0 / 335,3 / 535,7 / 577,5 / 613,7 s.
- In derselben Zeit **keine** Audio-Fokus-Meldung: weder eine Anfrage des Handys (`A req=`) noch eine
  Antwort/Meldung von VW (`A vw=`). AA hielt durchgehend GAIN (vw=1 seit 60,7 s).

Folgerung: Das Handy spielt Spotify während der Ansage weiter und meldet das auch. Die Fokus-Antwort des
Radios (`afocus`, RC26/RC27) ist dabei gar nicht beteiligt, weil das Handy für eine Ansage keinen neuen
Fokus anfragt, solange es GAIN hat. Ein Fix über die Fokus-Antwort (MAY_DUCK statt TRANSIENT) greift
deshalb hier nicht.

Fokus-Anfragen für Ansagen kommen nur, wenn AA gerade **keinen** Fokus hat (VW-Radio läuft):
Fahrt 04.12. 22:09, 701,7 s `A req=3` (MAY_DUCK) bei vw=3 → VW antwortet 7
(GAIN_TRANSIENT_GUIDANCE_ONLY); 1579,7 s `A req=2` (GAIN_TRANSIENT) → ebenfalls 7. Das ist der Fall
„UKW + Ansage“, nicht Spotify.

## 2. Befund im OEM-Code: wie das Radio die Ansage abspielt

AndroidAuto (P0879D, Disassembly `research/androidauto-oem/01-disassembly.asm`, GOT-Basis 0x176130):

| Adresse | Funktion |
|---|---|
| 0x119908 | `Server::useNonDuckingAudioChannel(bool)`; ohne Sitzung Log „useNonDuckingAudioChannel cannot be processed …“ (0x169688), sonst → 0x1202bc |
| 0x1202bc → 0x128a90 | Sink: schreibt das bool nach Guidance-Sink-Objekt **+0x24** |
| 0x111860..0x111898 | in `EV_AA_INT_ON_AUDIO_FOCUS_REQ_NOTIFICATION`: Anfrage des Handys == 2 (GAIN_TRANSIENT) → `useNonDucking(true)`, sonst `false` |
| 0x113470 | VW-Fokuswert 1..7 → AA-Zustand; bei 5 (LOSS_TRANSIENT) und 6 (GAIN_MEDIA_ONLY) `useNonDucking(false)`; danach `setAudioFocusToPhone` 0x11976c |
| 0x129244..0x129384 | Guidance-Start: Flag +0x24 = 1 → „Playing audio using **ANN** channel“ (Player +0x18, Zustand 2); sonst „Playing audio using **NAV** channel“ (Player +0x14, Zustand 1) |

Die Ansage läuft also als eigene VW-Audioquelle „NAV“ (oder „ANN“ nach einer GAIN_TRANSIENT-Anfrage).
Was mit der Entertainment-Quelle (hier AA-Medien = Spotify) passiert, solange NAV/ANN spielt, entscheidet
das VW-Audiomanagement, nicht das Handy. Nach Daniels Beschreibung wird die Musik dabei stumm bzw. so stark
abgesenkt, dass es wie „Stopp“ klingt. Auf dem Handy läuft der Titel währenddessen weiter (siehe 1.).

**Offene Bestätigung von Daniel:** Steht Spotify nach der Ansage wirklich auf Pause (Pause-Symbol, Titel
an derselben Stelle) oder ist es nur während der Ansage still und läuft danach an späterer Stelle weiter?
Die Logs sprechen klar für „still, läuft weiter“.

## 3. Fix-Optionen

**A. RC56 „guidmix“ (empfohlen): Ansage im Radio selbst in den AA-Medienstrom mischen.**
Läuft gerade AA-Medienton (Daten auf dem Medien-Sink in den letzten ~300 ms), wird die Ansage nicht an den
VW-NAV-Kanal gegeben, sondern ihre PCM-Samples werden im AA-Prozess in die Medien-Samples gemischt, die
Musik dabei auf `guidmix_duck` % abgesenkt (Standard 30 %). VW sieht nur die laufende Medienquelle und
schaltet nichts stumm. Läuft kein AA-Medienton (UKW, Pause), bleibt der OEM-Weg (NAV-Kanal) unverändert.
Ansatzpunkte, alle schon in der RC-Linie verwendet:
- Medien-Daten: vtable AaMediaAudioSinkCallbacks +0xc (0x175d7c → 0x1276fc), heute `rx_media_data`.
- Ansage-Daten: AaGuidAudioSinkCallbacks +0xc (0x175de4 → 0x128b84), heute `rx_guid_data`.
- Ansage-Start: Funktion um 0x129244 (Wahl NAV/ANN), dort im Mischmodus den Player-Start auslassen.
- Format: Medien 48 kHz/16 bit/Stereo, Ansage mit `guid48=1` 48 kHz/16 bit/Mono (sonst 16 kHz →
  ×3 hochrechnen).
Noch zu klären vor dem Bau: wo die ACKs (0x8004) für Kanal 6 erzeugt werden, damit das Handy weiter
Ansage-Daten schickt, wenn der VW-Player nicht läuft; Puffergröße des Mischrings (Ansage ≤ 6 s gesehen).
Schalter: `guidmix=1` (Standard an im gesamttest), `guidmix_duck=10..100`, GEM-Eintrag
„Navi-Ansagen in Musik mischen“ + Absenkung 20/30/50 %.

**B. VW-Absenkung umstellen.** Falls das Audiomanagement die Entertainment-Absenkung bei NAV-Ansagen aus
einer Einstellung/Codierung liest, wäre das ohne Blob-Patch lösbar. Beim Composition-Media ohne Werksnavi
gibt es dafür keinen Menüpunkt; ob ein Persistenz-/Codierwert existiert, ist nicht untersucht.

**Nicht geeignet:** `afocus`-Varianten (greifen bei Ansagen mit laufendem Spotify nicht, siehe 1.;
`afocus=2` ist außerdem Verdacht für den Reboot vom 01.12.). Guidance-Sink abmelden, damit das Handy selbst
mischt: Das Sink-Objekt wird an mehreren Stellen ohne Nullprüfung benutzt (0x1202f0, 0x1291bc ff.), und mit
UKW als Quelle gingen Ansagen verloren.

## 4. Neubewertung nach Daniels Antwort (05.12. 17:38): „Ja, Spotify wird gestoppt“

Daniel bestätigt eine echte Pause. Durchsucht wurden alle Logs mit `media=1`:
`logs/fahrt-20261204-0753`, `logs/fahrt-20261204-2209`, `logs/daniel-20261203-2233`, `media*.log` vom
01.–03.12. im Projektordner und `sd-write/logs-fahrt-20261202` (dort ohne media.log, aber mit aatrace).

- Einziger Abschnitt mit Spotify **und** Ansagen bleibt 04.12. 07:53 Sitzung 1: dort keine Pause (siehe 1.).
- Jede echte Pause in den Logs folgt 0,4–0,9 s auf einen VW-Verlust `A vw=3 unsol=1`, also eine Meldung des
  Radios an das Handy (z. B. 02.12.: 277,4 s → 278,7 s, 457,1 s → 457,7 s, 591,6 s → 593,1 s; 04.12.:
  765,5 s → 766,1 s). Bei 457,1 s kam gleichzeitig der Videofokus ans Radio (Kanal 1 0x8008 `08021001`),
  das war ein Wechsel ins VW-Menü bzw. auf eine VW-Quelle. Eine Ansage war in diesen Fällen nicht beteiligt.
- Die Pause kommt also in allen belegten Fällen über den Fokus-Weg vom Radio (Zustand 3 = endgültiger Verlust,
  Android pausiert dann). Dass das auch bei Ansagen passiert, ist in den vorhandenen Logs nicht zu sehen, passt
  aber zu Daniels Beobachtung, wenn VW bei manchen Ansagen (z. B. abhängig von Quelle/Lautstärke-Situation)
  einen Verlust meldet.

Umgesetzt deshalb als **RC56-AA7A `guidduck=1`** (`release/rc56-aa7a/README-DE.md`): Während Ansage-Daten
laufen, wird ein VW-Verlust (3/5) dem Handy als „kurz leiser“ (4) gemeldet; Spotify duckt statt zu pausieren.
Zusätzlich steht jede Ansage als `G on n=..` im media.log. Damit zeigt die nächste Fahrt eindeutig, ob die
Pause von einer VW-Fokusmeldung während der Ansage kommt (dann behoben) oder von der Handy-Seite (dann
`G`-Zeile ohne `A vw=` daneben). Option A „guidmix“ (Mischen im Radio gegen Stummschalten) bleibt Plan B,
falls die Musik zwar weiterläuft, aber während der Ansage stumm ist.
