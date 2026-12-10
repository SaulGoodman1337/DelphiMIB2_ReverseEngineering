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
- Auftrag `pack <id>` bzw. `pack <id> cores`: `cd mods && nice -n 10 tar -cf - [--exclude=core --exclude=*.core] log
  | nice -n 10 gzip -6 -c > mods/export/mib2-logs.tar.gz.part`, danach `mv`. `nice 10`, damit AA/HMI nicht ruckeln.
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
