# Vorher-Messung 04.12. 07:2x–07:50: 5 GHz, MITM aus, CS317 ohne Takt-Fix

Log: `logs/fahrt-20261204-0753/jitter.log` (RC51-AA6V, fps=60, mehrere Radiostarts in einer Datei).
Vergleich: Test 03.12. 22:33 (RC48, Dongle 2,4 GHz/MITM-Stand von damals, Stand im Haus, 97 s).
Werkzeug: `tools/jitter_runs.py`. Es rechnet exakt die Metriken aus `docs/test-20261203-2233-jitter-rc48.md`
nach: Auf das RC48-Log angewendet kommt dasselbe heraus, ist also gegengeprüft. Dazu `tools/jitter_sessions.py`
für die Werte pro Sitzung.

## Transport (Dongle/WLAN/USB): deutlich besser

Die Verspätung eines Bildes wird gegenüber dem schnellsten Bild seines Laufs gemessen. Ein Lauf ist eine
Folge, in der das Handy mindestens 30 Bilder/s erzeugt. Diese Größe hängt nicht von der Bildrate ab.

| Größe | 03.12. RC48 | 04.12. 5 GHz + Passthrough |
|---|---|---|
| Läufe / Bilder | 66 / 2797 | 256 / 16116 |
| Verspätung p50 | 19 ms | 18 ms |
| Verspätung p90 | 76 ms | **46 ms** |
| Verspätung p95 | 124 ms | **58 ms** |
| Verspätung p99 | 254 ms | **91 ms** |
| gleichmäßig mit pace=40 / 80 / 125 ms | 75 / 91 / 95 % | 85 / 98 / 100 % |

Die langen Ausreißer (über 100 ms) sind weitgehend weg, p99 sinkt auf ein gutes Drittel. Das passt zu der
These aus `README.md`: 2,4 GHz mit BT-Koexistenz auf dem AP6255 bzw. MITM verursachten die Schübe.
Die Pausen von 40–60 ms sind aber noch da (p90 46 ms).

## Neu: Das Handy erzeugt während der Fahrt meist nur 30 Bilder/s

| | 03.12. | 04.12. |
|---|---|---|
| Zeitstempelabstand 1 Bildzeit (60 fps) | 71 % | 24 % |
| 2 Bildzeiten (30 fps) | 17 % | **55 %** |

Pro Sitzung: Kurze Sitzungen (4–40 s) laufen mit 75–99 % 60 fps, lange Fahrsitzungen (77–352 s) mit nur
0–12 % 60 fps und 60–100 % 30 fps. Eine Sitzung von 77 s war zu 100 % 30 fps. Der Zeitstempel ist der
Aufnahmezeitpunkt im Handy. Die 30 fps entstehen also **im Handy**, nicht auf der Funkstrecke.

Mögliche Ursachen, noch nicht belegt:
1. Pixel 8 Pro drosselt bei Wärme (Auto, Laden, Navi, Halterung in der Sonne).
2. Gegendruck durch die AA-Flusssteuerung: Das Handy schickt nur so viele Bilder, wie unbestätigt
   (unacked) sein dürfen. Kommen die Bestätigungen über den Dongle spät zurück, sinkt die Rate.
3. Der Vergleich hinkt: 03.12. war ein Standtest im Haus (97 s), 04.12. eine echte Fahrt (~16 min).

Gegenprobe: dieselbe Strecke mit Kabel und jitter=1. Liefert das Handy dort 60 fps, ist es Punkt 2
(Strecke), sonst Punkt 1 (Handy).

## Folge für den Takt-Fix

Die Vorher-Referenz für den CS317-DVFS-Fix ist diese Messung: p90 46 ms, p99 91 ms, 24 % 60 fps.
Im Passthrough leitet der Dongle nur weiter. Wenn der Fix wirkt, sollte sich vor allem p90/p99
(Weiterleitungslatenz) bewegen. Die Bildrate des Handys ändert sich nur, wenn Ursache 2 zutrifft.
