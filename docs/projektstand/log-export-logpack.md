# Log-Export gepackt (logpack) und speichern statt teilen

Stand 10.12.2026. Auftrag Daniel (10.12., Screenshot Tools > Logs & Protokoll): „Dem Radio ZIP oder 7z beibringen,
sodass Logs dadurch kommen können. Export und speichern, nicht teilen.“

## Ausgangslage (Befund)

- App bis 1.0.51 (`tools/RadioTools.exportLogs`): listet `mods/log` rekursiv und holt **jede Datei einzeln und
  unkomprimiert** über das Dateiprotokoll (`RadioFiles.read`, Stücke zu 4000 Byte, Tunnel über Dongle oder WLAN direkt).
  Daniels Lauf: 137 Dateien, `mods/log/jitter.log` allein 15 667 KB. Die gesamte Rohmenge geht über die langsamste
  Strecke der Kette.
- Danach öffnete die App den Teilen-Dialog (`ACTION_SEND`), obwohl die ZIP schon in Download lag.
- `jitter.log` (RC47+, `jitter=1` in Dev-aa.cfg) schreibt je Videobild eine Zeile, rund 2–3 KB/s AA-Laufzeit, und
  hatte **keine Grenze**: nur `boot.log` wurde bei 256 KiB nach `boot.old.log` geschoben.

## Entscheidung: kein eigenes Packer-Binary, tar | gzip der Firmware

Die Firmware P0879D hat GNU `tar` (`/ffs/sbin/tar`) und `gzip` (`/ifs2`, in `delphibin.ifs`) schon an Bord
(Befund full-backup 30.11., [`../firmware-system/full-backup.md`](../firmware-system/full-backup.md)).
gzip ist derselbe Deflate-Algorithmus wie in ZIP; ein eigener ZIP-/7z-Writer (miniz, minizip, LZMA) brächte keine
bessere Kompression für Text-Logs auf der Strecke, die zählt, aber ein weiteres QNX-Binary mit Pflege und
Thumb/ARM-Risiko. 7z (LZMA) wäre etwa 20–30 % kleiner als Deflate, kostet auf dem A15 aber ein Vielfaches an CPU
und RAM neben laufendem AA. Deshalb: Radio packt `tar | gzip`, **die App packt das tar.gz auf dem Handy in eine
normale ZIP um** (Ergebnis für Daniel bleibt eine ZIP, die Windows und Android ohne Zusatzprogramm öffnen).

Messung Host (gleiche Werkzeuge): 5,7 MB jitter-artiger Text → 0,53 MB (Faktor ≈ 10,7). Für Daniels 15,7-MB-jitter.log
sind also ≈ 1,5 MB über den Tunnel zu erwarten statt 15,7 MB. Gemessen am Radio: noch offen.

## Radio-Seite: `mods/bin/logpack/logpack.sh` (ACP)

- Start aus `boot.sh` als Wächter (`logpack.sh watch`), prüft alle 2 s `/ramdisk/sdmods/aaapp/logpack.req`.
- Auftrag `pack <id> [cores] [privat]`: `cd mods && on -p 2 tar -cf - [--exclude=core --exclude=*.core] log
  | on -p 2 gzip -6 -c > <ziel>.part`, danach `mv` (Ziel siehe unten).
- GNU tar rc 1 („Datei hat sich beim Lesen geändert“, laufende Logs) gilt als Erfolg, rc ≥ 2 oder gzip-Fehler als Fehler.
- Kein `gzip -t` auf dem Radio (unbekannt, ob das alte gzip es kann); die App prüft CRC32 und Länge aus dem
  gzip-Trailer beim Entpacken (`GZIPInputStream`).
- Zustand `/ramdisk/sdmods/aaapp/logpack.state` (atomar über `.part` + `mv`):
  `v=1`, `lauf=ja|nein`, `id=`, `status=bereit|packe|ok|fehler`, `datei=mods/export/mib2-logs.tar.gz <Byte>`,
  `roh=<Byte unkomprimiert, aus gzip -l>`, `sek=`, `tarrc=`, `fehler=`.
- `clean` löscht das Archiv (die App schickt es nach erfolgreichem Laden).
- Programme werden an festen Orten gesucht (`/ffs/sbin`, `/proc/boot`, `/ifs2`, `/extbin/apps/bin`, …), weil `/ffs/sbin`
  nicht im PATH des Boot-Skripts liegt. Fehlt eins: `status=fehler`, App fällt auf Einzeldateien zurück.
- Schreibt nur auf die Karte (`mods/export/`, `mods/log/logpack.log`) und in die RAM-Disk. **AP-Schutz:** keiner der
  11 geprüften Pfade wird gelesen, geändert oder überlagert.

## Priorität und Schreibziel (Daniel 10.12.: AA, Ton und Bild dürfen nicht leiden)

- **Priorität absolut, nicht relativ.** QNX-`nice` verschiebt nur relativ zur Priorität des Aufrufers. boot.sh erbt
  15 (`on -p 15 ksh /ffs/etc/rc`), `nice -n 10` ergäbe 5, knapp unter den HMI-Warteschlangen (6–8). Gemessene
  Prioritäten aus pidin-Mitschnitten (Logs 02.12./09.12., privates Log-Repo): AndroidAuto-Threads 10r, 11r, 12r,
  16r, 22r (Empfang/Decoder oben), rvcdyn 9 (`on -p 9`), HMI-Touch-Warteschlangen 6–8
  ([`../android-auto/touch-latenz-aa.md`](../android-auto/touch-latenz-aa.md)). Audio-Treiberthreads sind in den
  Mitschnitten nicht enthalten; sie liegen bei QNX üblicherweise deutlich über 10 (nicht gemessen).
- `logpack.sh` startet tar und gzip mit **`on -p 2`** (das Werkzeug ist auf dem Radio vorhanden, rvcdyn.sh nutzt es
  seit 01.12.), Rückfall `nice -n 19`. Bei zwei A15-Kernen bekommen sie nur Zeit, die alle anderen übrig lassen.
  Die gewählte Variante steht in `logpack.log` (`prio=`).
- **gzip -6 bleibt**: bei Prio 2 kostet die CPU-Zeit niemanden etwas; der Engpass ist der Tunnel zum Handy, und -6
  macht Text-Logs etwa 25 % kleiner als -1.
- **Archiv bevorzugt in die RAM-Disk** (`/ramdisk/sdmods/aaapp/mib2-logs.tar.gz`, App liest `ram/aaapp/…`).
  /ramdisk = `devf-ram -s0,32m`, df am Gerät 09.12.: 32 256 KB, 28 238 KB frei. Bedingung: Rohgröße/3 + 8 MB Reserve
  < frei (Text schrumpft 8–11×). Harte Grenze zusätzlich: `ulimit -f` für gzip auf (frei − 8 MB); reißt sie, bricht
  gzip ab und es wird auf die Karte gepackt. Mit Core-Dumps immer Karte. Grund: die Karte braucht bis 875 ms je
  Schreibvorgang (Messung alte Karte), und die Logger schreiben dort gleichzeitig. Lesen der Logs bleibt auf der Karte.
- Gepackt wird nur auf Auftrag der App, nie selbständig.
- App wartet jetzt bis 600 s auf das Packen (Prio 2 kann bei voller AA-Last länger brauchen).

## Log-Begrenzung: `boot.sh`

Jede `mods/log/*.log` (außer `boot.log` und `*.old.log`) über **1 MiB** (zuerst 4 MiB; auf 1 MiB gesenkt, weil
`aacar.log` mit 2 MB über mehrere Tage sonst nie rotiert wäre) wird beim Start nach `<name>.old.log`
verschoben (nur `mv`). Damit liegen höchstens laufende und vorige Sitzung auf der Karte. Innerhalb einer langen
Sitzung kann `jitter.log` weiter wachsen (Messfahrten brauchen die ganze Sitzung); Stabil-Bau setzt `jitter=0`.

## Private und große Teile nur auf Wunsch

Aufschlüsselung des Exports 10.12. 09:06 (21,9 MB, [`../fahrten-auswertung/test-20261210-0906-auswertung.md`](../fahrten-auswertung/test-20261210-0906-auswertung.md) F10):
`btdts/` 8,7 MB (40 %, SCO-Traces alter Telefonate), `pers-*` 3,2 MB (15 %, Persistenz-DBs mit BT-Kopplungsdaten),
`jitter.log` 2,5 MB, `aacar.log` 2,0 MB, `profile.log` 0,96 MB, `aatrace.log` 0,79 MB, `aalink.log` 0,55 MB.
Deshalb: `btdts/` und `pers-*` nur mit Häkchen „BT-Traces und Persistenz-DBs mitnehmen“ (Standard aus), Auftrag
`pack <id> privat`, tar `--exclude=btdts --exclude=pers-*`; Einzeldatei-Rückfall überspringt sie ebenso.

## App-Seite (1.0.52, gesammelt)

- `tools/RadioTools.exportLogs`: zuerst logpack (Zustand lesen → Auftrag → bis 300 s auf `id` warten → Archiv mit
  `RadioFiles.readTo` in den Cache → `TarGz.toZip` → `clean`). Fortschritt: „Radio packt …“, „Archiv laden x von y KB“,
  „Umpacken Datei n“.
- Rückfall auf Einzeldateien, wenn `logpack.state` fehlt (älteres SD-Paket), logpack läuft/fehlschlägt oder nicht
  antwortet. Grund steht in `export-fehler.txt` in der ZIP und im App-Protokoll.
- `TarGz.java`: ustar/GNU-Köpfe, GNU-Langnamen `L`, pax `path=`, base-256-Größen, Kopf-Prüfsumme, Pfadschutz
  (kein `..`, kein absoluter Pfad). Hosttest `hosttest/TarGzTest.java` gegen echtes GNU tar | gzip, inkl. Pfad > 100
  Zeichen und absichtlich beschädigtem Archiv.
- Ziel: `Download/AppConnectPlus/mib2-logs-<datum>.zip` über MediaStore (`IS_PENDING` bis fertig, bei Fehler gelöscht).
  Button „Exportieren und speichern“; danach optional „Gespeicherte ZIP teilen“.

## Offen / Test

1. Gerätetest Dev: Logs exportieren, `mods/log/logpack.log` zeigt Größe und Dauer; prüfen, ob `/ffs/sbin/tar` die
   Optionen `--exclude` kann (falls nicht: `status=fehler`, Rückfall greift, dann ohne Ausschluss packen).
2. Dauer messen: Packen auf der Karte vs. Übertragung; falls die Karte bremst, Archiv in `/ramdisk` erwägen
   (Größe der RAM-Disk vorher prüfen).

## Befund 11.12.2026: tar rc=2 „log/...: Cannot stat: Filename too long“ (SD-77, erster Gerätetest)

Livelog/`logpack.log` 07:49:55 und 08:21:54: `/ffs/sbin/tar: log/...: Cannot stat: Filename too long`, dazu
`log/gps.log` bzw. `log/jitter.log: file changed as we read it` und `Error exit delayed from previous errors`, tar rc=2.
logpack meldete `status=fehler`, die App fiel wie vorgesehen auf Einzeldateien zurück (139 Dateien, 13,4 MB ungepackt).

- **Ursache:** tar durchläuft `mods/log` selbst; readdir von fs-dos liefert dort einen Eintrag „...“, den `stat()` mit
  ENAMETOOLONG ablehnt. Welcher FAT-Eintrag das ist, ist offen (der Einzeldatei-Rückfall überspringt Namen mit „..“,
  deshalb taucht er in keiner Liste auf). „file changed as we read it“ ist harmlos (rc 1, laufende Logs; tar packt die
  Länge zum Zeitpunkt von stat).
- **Fix (ACP, gesammelt):** `logpack.sh` baut die Dateiliste selbst über ksh-Muster `log/*`, `log/*/*`, `log/*/*/*`
  (Muster treffen keine Namen mit führendem Punkt), lässt alles außer `[A-Za-z0-9._-]` aus und übergibt die Liste per
  `-T`. `--ignore-failed-read`, wenn das tar es kann (zur Laufzeit geprüft). tar rc 2 gilt als Erfolg mit Warnung
  (`warnung=` im Zustand, App → `export-fehler.txt`), Fehler nur bei rc ≥ 3, gzip-Fehler oder leerer Liste.
  Ausgelassene und versteckte Namen (`ls -a`) stehen in `logpack.log` („nicht gepackt: …“): daraus lässt sich der
  „...“-Eintrag beim nächsten Export identifizieren.
- Der Wächter läuft jetzt komplett auf Prio 2 (`on -p 2 ksh logpack.sh watch` in boot.sh), damit auch Dateiliste,
  ls und awk unter AA (10–22) und HMI (6–8) liegen.
- Nebenbefund, nicht logpack: „WLAN direkt: Radio nicht gefunden“ (Scan 0 Treffer) passt zu `wlan.log`
  `WLAN-Adressen: ip=` (leer): das Radio war in keinem WLAN, also auch nicht im Handy-Hotspot.
