# Test 2026-12-03 mit RC46: Läuft AA flüssig?

Anlass: Daniel 2026-12-03 21:19: "bin nicht sicher ob ich das als flüssig
bezeichnen kann. Da würde ich gerne um Analyse bitten." Test im Stand (keine
Fahrt). Logs: `logs/test-20261203-rc46/` (profile, logio, cpupin, crash, sysinfo,
gps, nav, watch). Einstellungen: fps=60, copy=4, vsync=0, buffers=3, prio=21,
rxprio=22, logbuf=1, cpu=1.

## 1. Was das Radio mit jedem Bild macht

`profile 5.log`, 1451 Sekunden, davon 637 mit Bildern (rund 24.200 Bilder).

| Größe | Wert | Bedeutung |
|---|---|---|
| dec (Dekodieren) | Mittel 6,7 ms, höchstens 12 ms | bei 60 Bildern/s stehen 16,7 ms je Bild zur Verfügung |
| wait | immer 0 | kein Bild wartet in einer Schlange |
| ren | höchstens 2 ms | Anzeige direkt aus dem Dekoderpuffer (copy=4) |
| lat (Ankunft bis Anzeige) | Mittel 6,8 ms, höchstens 12 ms | |
| np (nicht gezeigte Bilder) | 0 | nichts verworfen |
| nos (Pakete ohne Bild) | 0 | |

Jedes Bild, das im Radio ankommt, ist spätestens 12 ms später auf dem Display.
Dekoder und Anzeige sind damit nicht die Ursache für Ruckeln.

## 2. Was ankommt

Verteilung der Bilder je Sekunde (nur Sekunden mit Bildern):

| Bilder/s | Sekunden | Anteil |
|---|---|---|
| 1 bis 8 | 118 | 19 % |
| 9 bis 12 | 274 | 43 % |
| 13 bis 24 | 54 | 8 % |
| 25 bis 49 | 92 | 14 % |
| 50 bis 55 | 32 | 5 % |
| 56 und mehr | 67 | 11 % |

- 43 % der Zeit kommen 9 bis 12 Bilder/s in gleichmäßigem Abstand (größte
  Lücke 113 bis 134 ms). Das ist der Takt, den das Handy wählt, wenn sich wenig
  ändert (Karte im Stand, Fortschrittsbalken). Das Handy schickt nur geänderte
  Bilder; das Radio kann keine dazuerfinden.
- 60 Bilder/s kommen nur in 11 % der Sekunden an (Wischen, Animationen).
  Datenrate dabei im Mittel 618 kB/s (etwa 5 Mbit/s).
- Größte Lücke zwischen zwei Bildern innerhalb einer Sekunde:

| Bilder/s | Lücke Median | 90 % unter |
|---|---|---|
| 56 und mehr | 45 ms | 77 ms |
| 50 bis 55 | 74 ms | 185 ms |
| 40 bis 49 | 116 ms | 379 ms |

  Soll bei 60 Bildern/s wären 16,7 ms. Auch in den besten Sekunden fehlen also
  einmal pro Sekunde 2 bis 3 Bilder am Stück, in den Sekunden mit 40 bis 55
  Bildern sind es 4 bis 7. Das ist als Ruckeln sichtbar.

Die Lücke wird bei der Ankunft im Dekoder gemessen, und wait ist 0. Die Bilder
fehlen also schon, bevor das Radio dekodiert. Mögliche Orte: Encoder des Handys,
WLAN Handy zu Dongle, USB Dongle zu Radio, Empfangsthread. Welcher davon, steht
in diesen Logs nicht: profile.log kennt nur die größte Lücke je Sekunde und
nicht die Zeitstempel des Handys.

## 3. Was sich ausschließen lässt

- SD-Karte: neue Karte (62 GB). `logio.log`: langsamster Schreibvorgang 32 ms
  (alte Karte 875 ms), fast alle 0 ms, Ring höchstens 4 kB von 128 kB gefüllt,
  kein Verlust. Die Logger laufen ohnehin über den Schreib-Thread.
- Kerne: `crash.log` zeigt die AA-Threads auf Kern 2 (mask=2, rc=0),
  `cpupin.log` die HMI (j9, 28 Threads) und DisplayManagement auf Kern 1
  (ok=28, err=0). Die Aufteilung ist damit erstmals am Gerät bestätigt.
- Absturz: keiner. Speicher: AA konstant etwa 6 MB, frei 1,2 GB.

## 4. Nächste Schritte

1. Vergleich fps=30 (Menü AA-Mods): Bei 30 Bildern/s liegt eine Lücke von
   45 ms nur knapp über dem Soll von 33 ms, und die Datenrate halbiert sich.
   Wenn 30 gleichmäßiger wirkt als 60, liegt es an der Strecke Handy, Dongle.
2. Messung für RC47: je Sekunde zählen, wie viele Bildabstände über 25, 50 und
   100 ms liegen, und den Zeitstempel des Handys je Bild mit der Ankunftszeit
   vergleichen. Abstand schon im Zeitstempel groß = Handy hat das Bild nicht
   erzeugt. Zeitstempel gleichmäßig, Ankunft ungleichmäßig = Funkstrecke oder
   Dongle.
