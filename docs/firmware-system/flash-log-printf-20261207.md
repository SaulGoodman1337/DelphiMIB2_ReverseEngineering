# flash.log von delphi.sh v2 lückenhaft (Befund 07.12.2026)

## Beobachtung
- Daniel spielte das Release `sd-gesamttest-rc63-20261206` per App (aaflash) ein. Laut boot.log lief
  der Start um 07:54:19 mit dem neuen Stand (HMI-Jar 568171 B, aaradio v3.7), der Kartensnapshot
  08:15 zeigt `aaflash/old/` mit dem alten Stand, `TRIAL` und `tries` waren weg.
- `mods/log/flash.log` enthielt trotzdem nur eine einzige Zeile vom 05.12.:
  `2026-12-05 23:47:28 Probelauf erfolgreich (150 s nach boot.sh), neue Version bleibt`.
  Es fehlten „Paket up_… wird eingespielt“, die Dateiliste, „Probelauf Start N von 3“.

## Ursache
delphi.sh v2 sammelte alle Zeilen in der Variablen `FLOG` und schrieb sie am Ende mit
`printf '%s' "$FLOG" >> mods/log/flash.log`. Auf dem Radio gibt es kein `printf` (QNX-ksh hat es
nicht eingebaut, `/bin/printf` fehlt, siehe GEM-Menü-Befund vom 30.11.: `menu.sh gen` schrieb aus
demselben Grund eine leere esd). Der Fehler ging auf stderr von rc, nicht in eine Logdatei. Die einzige
Zeile, die ankam, stammt aus der 150-s-Subshell, die mit `echo` schreibt.

Dass heute auch die Erfolgszeile fehlt, passt dazu, dass der Probelauf vorher beendet wurde: die
App-Funktion „Bestätigen“ (`RadioFiles.confirm()`) löscht `TRIAL` und `tries`, ohne etwas zu
protokollieren; die Subshell findet dann kein `TRIAL` mehr und schreibt nichts. (Alternative: der
Start 07:55 hat die 150 s nicht erreicht und 08:12 bestätigte; aus den Logs nicht unterscheidbar,
genau deshalb gibt es jetzt die zusätzlichen Zeilen.)

## Fix (ACP main c62467a, delphi.sh v2.1)
- `flog` schreibt jede Zeile per `echo` nach `/ramdisk/flash-pending.log` (mods/log liegt während des
  Tauschs kurz in aaflash/old), danach `cat … >> mods/log/flash.log`, auch wenn `mods/boot.sh` fehlt.
- Neue Zeile nach boot.sh: „Probelauf Start N: boot.sh fertig (rc=…), Bestätigung in 150 s“.
- Nach 150 s ohne `TRIAL`: „Probelauf war nach 150 s schon beendet (in der App bestätigt oder Rückfall
  angefordert)“.
- Nach dem Einspielen wird der leere Upload-Ordner still entfernt (vorher falsche Meldung
  „unvollständiger Upload up_… gelöscht“).
- App (gesammelt für die nächste APK): Upload fertig, „Bestätigen“ und „Rückfall“ hängen je eine Zeile
  mit Handyzeit an flash.log an (OPENW-Append von aaappd).

Getestet in einer Simulation mit bash als ksh-Ersatz (Pfade auf /tmp umgebogen): Einspielen, Start 1,
Start 2 schreiben die erwarteten Zeilen. Am Radio noch nicht geprüft.
