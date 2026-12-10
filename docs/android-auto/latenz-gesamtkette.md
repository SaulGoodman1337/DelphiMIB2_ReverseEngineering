# Latenz der gesamten Android-Auto-Kette: Befund, Hebel, Messwege (09.12.2026)

Auftrag Daniel 09.12.2026 21:36: die ganze Kette Handy → WLAN → Dongle → USB → Radio noch einmal durchleuchten,
Latenz und Geschwindigkeit holen, danach bauen. Der Dongle selbst gehört dem Thread „Dongle-Image ausreizen und
über App steuern“ (Doc `dongle-latenz-ausreizen.md`); hier stehen die Gesamtrechnung, die Radio-Seite, die
Handy-Seite und die Gegenprüfung der Dongle-Annahmen mit Messdaten.

Datengrundlage: Radio-Logs vom 09.12. 08:09 und 08:37 (privates Repo `Mib2DelphiAppconnect60fpsmod/logs/
test-20261209-0809` und `-0837`, 5 GHz, 20 MHz, Passthrough, mcpfast v1, RC61), 23 703 Videobilder mit
Handy-Zeitstempel (`jitter.log`), 182 Touch-Zeilen (`tlat.log`). Auswertung: `docs/werkzeuge-re/latenz/kette_eval.py`
(Aufruf mit dem Log-Ordner, Ausgabe unten). Disassemblat des USB-Empfangs: `build-deps/oem/AndroidAuto.OEM`
(sha256 `797264de…`), llvm-objdump.

Kennzeichnung: **gemessen** = aus Logs gerechnet, **belegt** = aus Code/Disassemblat, **Annahme** = nicht geprüft.

## 1. Ergebnis in Kürze

1. **Der Transport ist nicht mehr der große Block.** Ein Videobild ist im Median 13 ms länger unterwegs als das
   schnellste Bild seiner Umgebung, 90 % unter 23 ms, 99 % unter 39 ms (gemessen). Am 03.12. mit MITM waren es
   19 / 76 / 254 ms. Passthrough und 5 GHz haben das Ruckeln der Funkstrecke also weitgehend beseitigt.
2. **Die Bildgröße spielt kaum eine Rolle** (gemessen): Bilder bis 20 kB 12–15 ms, 20–40 kB 16 ms, über 40 kB
   (I-Frames, 0,6 % aller Bilder) 26 ms. Breiterer WLAN-Kanal (80 MHz) und größere USB-Transfers können deshalb
   nur bei I-Frames rund 10 ms holen und bei normalen Bildern höchstens 1–3 ms. Sie sind richtig, aber klein.
3. **40 % aller Bilder erzeugt das Handy nur im 30er-Takt, 28 % im 60er-Takt** (gemessen). 70 % der 30er-Bilder
   stehen in langen gleichmäßigen Läufen (bis 531 Bilder am Stück), und der Anteil hängt nicht davon ab, ob die
   Bilder davor verspätet waren (57 % gegen 55 %). Das ist also keine Drosselung durch Funkstrecke oder
   Flusssteuerung (`credits`/max_unacked), sondern die Quelle rendert so (Annahme: Google Maps zeichnet in AA mit
   30 Bildern/s; nicht nachgeprüft). Ein größeres Kreditfenster bringt dafür nichts. 10 % der 30er-Bilder sind
   einzelne ausgelassene Bilder, deren Ursache offen ist.
4. **Radio-Seite ist ausgereizt** (gemessen/belegt): Touch 2–4 ms, Dekodieren 3,5 ms (mcpfast), Kopie/Post 0,2 ms,
   USB-Empfang ohne feste Wartezeit (Abschnitt 4). Offen ist nur die Anzeige nach `screen_post_window` (bis zu
   einer Bildperiode, 16,7 ms, nicht messbar ohne Kamera).
5. **Die bisherige Zahl „75 ms bei ruhigem Bild“ ist als Antwortzeit nicht belastbar.** Bei ruhigem Bild schickt
   das Handy trotzdem alle rund 100 ms ein Wiederholbild (gemessen: 21 % aller Bilder, Abstand 100–130 ms).
   `tlat.log` nimmt das erste Bild nach dem Touch, und das ist oft dieses Wiederholbild. Die Streuung über etwa
   100 ms passt deshalb ebenso gut auf den Wiederholtakt wie auf das Beacon-Intervall (102 ms) des Dongles. Ob das
   WLAN des Handys zwischen zwei Beacons schläft, ist damit **nicht** belegt; der Dongle-Thread nimmt es an.
6. **Es fehlt genau eine Messung: Transport getrennt vom Handy.** Dafür ist RC64-AA7I gebaut (`plat=1`): das
   Radio misst die Laufzeit Radio ↔ Handy mit dem Ping des AA-Protokolls, einmal zusammen mit jedem Tipp und
   einmal direkt nach einem Ping des Handys (Abschnitt 6). Damit steht nach einer Fahrt fest, wie viel der
   Touch-Antwort Transport ist, wie viel das Handy braucht und ob das Handy-WLAN schläft.

## 2. Die Kette und ihr Budget

| # | Abschnitt | Zeit | Quelle |
|---|---|---|---|
| 1 | Finger → ABT-Touchcontroller, Abtastung 20 ms | 0–20 ms, im Mittel 10 | gemessen (aatouch `abt=20`) |
| 2 | HMI (Java) → AndroidAuto `reportTouch` | 2–4 ms | gemessen 09.12. |
| 3 | Radio → USB → Dongle → WLAN → Handy (Hinweg) | unbekannt, mit 9 zusammen = Ping-Rundlauf | **RC64 plat** |
| 4 | Handy: Eingabe zustellen, App zeichnet, SurfaceFlinger setzt zusammen | 2–3 Bildperioden = 33–50 ms | Annahme (Android-Grafikpipeline, 60 Hz) |
| 5 | Handy: H.264-Encoder | rund 1 Bildperiode | Annahme |
| 6 | Handy → WLAN → Dongle → USB → Radio (Rückweg), Streuung | Median +13 ms, p90 +23, p99 +39 über dem schnellsten Bild | gemessen |
| 7 | Radio: USB-Lesethread → Pipe → GAL/TLS → Videosenke | kein fester Wartepunkt | belegt (Abschnitt 4) |
| 8 | Radio: Dekodieren (mcpfast) + Post | 3,5 + 0,2 ms | gemessen |
| 9 | Radio: Anzeige (Screen, nächster Bildwechsel des Panels) | 0–16,7 ms | Annahme |

Grobe Probe für einen Tipp bei ruhigem Bild (Loslassen → erstes Bild einer Bewegung kommt im Radio an,
`kette_eval.py`, nur 8 saubere Fälle): schnellster Fall 77 ms, Median rund 150 ms. Darin steckt auch, dass die
Bedienoberfläche erst auf das Loslassen reagiert. Die Zahl ist ein Anhaltswert, kein Messwert für die Kette.

Folgerung: Von den Abschnitten gehören 4 und 5 dem Handy und sind vom Radio und vom Dongle aus nicht zu
beschleunigen. Beeinflussbar sind 3 und 6 (Dongle-Thread), 1 (ABT, Abschnitt 5 H1) und die Einstellungen am
Handy (Abschnitt 7).

## 3. Auswertung im Einzelnen (gemessen)

Ausgabe von `kette_eval.py` für `test-20261209-0809/radio`:

```
== Video: 23703 Bilder ==
Verspaetung gegen das schnellste Bild (ms): n=23703 Median 13  p90 23  p99 39  max 124
nach Bildgroesse:
       0 bis 2000    B  n=6534 Median 12  p90 22  p99 38  max 64
    2000 bis 8000    B  n=7666 Median 13  p90 23  p99 39  max 120
    8000 bis 20000   B  n=8885 Median 15  p90 24  p99 39  max 124
   20000 bis 40000   B  n=465 Median 16  p90 26  p99 44  max 67
   40000 bis mehr    B  n=153 Median 26  p90 37  p99 54  max 61
Takt des Handys (Abstand der Handy-Zeitstempel):
  60 Bilder/s   28.2 %  Verspaetung n=6681 Median 13  p90 23  p99 44  max 113
  30 Bilder/s   40.5 %  Verspaetung n=9599 Median 13  p90 22  p99 38  max 124
  dazwischen    10.0 %  Verspaetung n=2379 Median 14  p90 23  p99 36  max 49
  Ruhe (10/s)   21.3 %  Verspaetung n=5044 Median 15  p90 25  p99 37  max 120
  60er-Laeufe: 383, davon Bilder in Laeufen ab 15 Bildern 85 %, in Laeufen bis 2 Bilder 2 %
  30er-Laeufe: 1294, davon Bilder in Laeufen ab 15 Bildern 70 %, in Laeufen bis 2 Bilder 10 %
Ausreisser ueber 50 ms: 61 (0.26 %), Abstaende in s: [0.7, 46.0, 39.6, 58.8, 2.3, 75.1, 140.7, 209.4, 43.5, ...]
```

- **Methode:** Der Handy-Zeitstempel ist der Aufnahmezeitpunkt. Handy- und Radio-Uhr laufen mit 200–565 ppm
  auseinander (gemessen, bis 287 ms in 12 Minuten), deshalb wird der Versatz gleitend als Minimum von
  (Ankunft − Zeitstempel) über ±10 s bestimmt. Die Verspätung ist der Abstand zu diesem Minimum. Die feste
  Grundlaufzeit (Encoder + schnellster Transport) fällt dabei heraus und ist ohne Uhrenabgleich nicht messbar.
  Die Radio-Uhr löst 1 ms auf.
- **Ausreißer:** 61 Bilder über 50 ms in rund 35 Minuten. Die Abstände häufen sich bei 40–60 s (46, 39,6, 58,8,
  43,5, 54,5, 55,1 s). Das spricht für einen periodischen Vorgang (Annahme: WLAN-Suchlauf des Handys für die
  Standortbestimmung oder ein periodischer Vorgang im Dongle). Kleine Stichprobe, nicht belegt.
- **Kreditfenster:** `credits=4` (aa.cfg, Config-Nachricht 0x8003 `0802 1004 1800`, Trace 09.12.). Quittiert wird
  jedes Bild einzeln nach dem Dekodieren (Trace: Bild 3.238 s, Ack 3.244 s; mit mcpfast rund 3,5 ms). Der Anteil
  der 30er-Abstände ist nach verspäteten Bildern nicht höher als nach pünktlichen → das Fenster begrenzt nicht.

## 4. Radio-Empfang (belegt, Disassemblat AndroidAuto.OEM)

- `UsbReadaheadThread`-Schleife 0x134e64: `aoa_bulk_rx(handle, ep, 5000 ms, &buf, &len, 0)` (PLT 0x104fb0, einziger
  Aufrufer 0x134e9c), danach Schreiben in eine Pipe (`pipe` PLT 0x1051c0, angelegt in 0x1212f4). Die 5000 ms sind
  ein Timeout, keine Wartezeit; der Aufruf kehrt mit jedem USB-Transfer zurück.
- `UsbTransport::read` 0x134c58: blockierendes `read(fd@+0x44)` auf die Pipe; nur bei Rückgabe 0 (Pipe zu)
  `SAL_Sleep(0)`. Kein Polling, kein Schlaf im Normalfall.
- Kosten: ein Thread-Wechsel und eine Kopie durch die Pipe pro USB-Transfer, geschätzt 0,1–0,3 ms (Annahme).
  Der Empfangsthread läuft seit RC25 mit Priorität 22 (`rxprio`). Ein Umbau (Pipe weg) brächte unter 0,5 ms und
  lohnt nicht.
- Damit bleibt im Radio nur die Anzeige nach dem Post offen. Messweg: Abschnitt 8, M4.

## 5. Hebel, nach erwartetem Gewinn

| Hebel | Wo | Erwarteter Gewinn | Stand | Messweg |
|---|---|---|---|---|
| D1 Touch nicht hinter dem USB-Videoschreibvorgang warten lassen (beide Richtungen parallel), USB-Pipelining | Dongle (Patch 0003/0004 des Dongle-Threads) | Touch-Hinweg: bis zur Dauer eines Bild-Schreibvorgangs, bei I-Frames mehrere ms; Bilder: Wartezeit pro AA-Frame | gebaut im Dongle-Thread | plat k=1, `latency_stats` des Dongles |
| D2 SDIO-Bus des WLAN-Chips nicht schlafen lassen (`dhd_idletime=0`), CPU-Idle flach | Dongle | Aufwachzeit pro Paket nach >10 ms Pause; trifft bei 30/60 Bildern/s jedes Bild. Größe unbekannt, plausibel 1–5 ms | gebaut im Dongle-Thread | Verspätung Median (heute 13 ms) vorher/nachher |
| D3 Handy-WLAN wach halten (`phone_keepawake_ms=25`) | Dongle | **nur wenn** das Handy wirklich schläft: bis ~50 ms im Mittel auf dem Touch-Hinweg; sonst 0 und mehr Wärme am Handy | gebaut im Dongle-Thread, Annahme unbelegt | plat k=1 gegen k=2 mit und ohne keepawake |
| D4 80 MHz statt 20 MHz, 16-KiB-USB-Transfers | Dongle | I-Frames (0,6 % der Bilder) ~10 ms, sonst 1–3 ms | gebaut, Gerätetest offen | Verspätung nach Bildgröße |
| D5 TCP-Quickack am Dongle-Socket zum Handy | Dongle | 0 bis 40 ms in Einzelfällen: nimmt dem Handy die Wartezeit auf verzögerte ACKs, falls dessen Socket ohne TCP_NODELAY sendet oder das Sendefenster nach einer Pause klein ist (`tcp_slow_start_after_idle`). Kosten: mehr ACK-Pakete | vom Dongle-Thread zurückgestellt, hier zur Aufnahme empfohlen, schaltbar | Verspätung >40 kB und p99 |
| H1 ABT-Abtastung (DRAGSTEP/CLICKTIME) | Radio-HMI `aatouch` | bis 10 ms im Mittel beim Wischen | gebaut seit SD-71, ob der ABT antwortet ist offen | aatouch.log `A`/`W`-Zeilen, `abt=`-Feld |
| P1–P4 Einstellungen am Handy | Handy | siehe Abschnitt 7 | Vorschlag | plat, jitter, tlat |
| R1 Kreditfenster 8 statt 4 | Radio `credits=` | 0 (Abschnitt 3) | verworfen | – |
| R2 Ack vor dem Dekodieren | Radio | 0, solange das Fenster nicht begrenzt | verworfen | – |
| R3 USB-Empfang ohne Pipe | Radio | <0,5 ms | verworfen | – |
| R4 Ausgabepuffer `pace=` | Radio | glättet Schübe, kostet aber Latenz | bleibt aus | – |

## 6. RC64-AA7I `plat=1`: Transport direkt messen (gebaut)

Quelle ACP `features/aa-rc/rc64-aa7i/plat.c`, Test `emu_rc64.py` (23 Prüfungen), Regression grün. Nicht am Radio
getestet.

- Das Radio schickt auf dem Steuerkanal einen `PingRequest` (Typ 0x000b) mit eigenem Zeitstempel; das Handy
  antwortet mit `PingResponse` (0x000c) und demselben Zeitstempel. Die Antwort erzeugt der Empfangsteil von
  Android Auto auf dem Handy, ohne App, ohne Zeichnen, ohne Encoder. Dass das Handy unaufgeforderte Pings des
  Radios beantwortet, ist gemessen: am 09.12. kamen 1000 Antworten (Typ 0xc, Zeitstempel 0) auf die Ersatz-Pings
  des Dongle-Links. Dass es den Zeitstempel zurückgibt, ist dort nur für den Wert 0 gesehen (Annahme für andere
  Werte; das Radio selbst gibt ihn zurück, Trace `0899b9b1b0859727`).
- `k=1`: zusammen mit jedem Touch-DOWN (höchstens alle 200 ms), direkt hinter dem echten `reportTouch`. Das ist
  genau der Moment, in dem ein Tipp unterwegs ist, und das Handy hat ihn nicht gewählt.
- `k=2`: direkt nachdem ein Ping des Handys angekommen ist (einmal pro Sekunde). Dann ist das Handy-WLAN sicher
  wach. Das ist der Boden.
- `plat.log`: `P <µs> k=<1|2> rtt=<µs> vgap=<µs seit dem letzten Bild>`, alle 10 s eine Summenzeile `S`.
- Auswertung (`kette_eval.py` druckt sie): `rtt` = Hin- und Rückweg zusammen. `k=1` deutlich langsamer als `k=2`
  heißt: das Handy-WLAN schläft bzw. wacht langsam auf → D3 lohnt. Gleich schnell heißt: D3 bringt nichts und
  kann aus bleiben. `tlat rt − rtt` ist der Anteil des Handys (Zeichnen + Encoder).
- Sicherheit: Senden nur über `MessageRouter::queueOutgoing`, wie die Link-Antworten; vom Touch-Thread nur, wenn
  in der letzten Sekunde ein Bild kam und der ChannelManager-Zeiger des Routers gesetzt ist (Lehre aus dem
  Absturz 09.12. 08:01, RC62). Eigene Antworten werden in `six_route` abgefangen und der Bibliothek nicht
  gezeigt; fremde (Zeitstempel 0) gehen wie bisher durch. `plat=0` verhält sich wie RC63. AP-Schutz: nur
  AndroidAuto (Starter-Weg) und SD-Dateien, keiner der 11 geprüften Pfade.

## 7. Handy-Seite (Vorschläge, alle ohne Bau prüfbar)

| # | Einstellung | Warum | Prüfen mit |
|---|---|---|---|
| P1 | Entwickleroptionen → „WLAN-Scandrosselung“ an; Standort → „WLAN-Suche“ aus | Ein Suchlauf nimmt das Handy-WLAN für einige zehn ms vom Kanal des Dongles. Passt zu den Ausreißern im Abstand 40–60 s (Annahme) | Ausreißer >50 ms und ihre Abstände in `kette_eval.py` |
| P2 | Tipp-Antwort mit Handy-Display an und aus vergleichen | Bei ausgeschaltetem Display kann Android die Bildwiederholung der virtuellen Anzeige und die CPU-Takte senken (Annahme) | tlat, plat |
| P3 | Handy nicht induktiv laden, kühl halten | Wärme drosselt Encoder und CPU; in langen Fahrten stieg der 30er-Anteil (04.12.) | Takt-Anteile in `kette_eval.py` |
| P4 | Maps gegen eine andere App (Liste in Spotify wischen) vergleichen | klärt, ob der 30er-Takt von Maps kommt | Takt-Anteile |

Nicht möglich aus AppConnect+ heraus: das Handy-WLAN per `WifiLock` wach halten. `WIFI_MODE_FULL_HIGH_PERF` ist
seit Android 14 abgekündigt und wird auf `WIFI_MODE_FULL_LOW_LATENCY` abgebildet, und der wirkt nur, solange die
App im Vordergrund und das Display an ist (Android-Doku „Wi-Fi low-latency mode“,
https://source.android.com/docs/core/connect/wifi-low-latency; aus dem Gedächtnis, nicht erneut nachgelesen).

## 8. Messplan (eine Änderung pro Fahrt)

| # | Was | Aufbau | Ergebnis |
|---|---|---|---|
| M1 | Boden bestimmen | SD mit RC64 (`plat=1`, `jitter=1`, `tlat=1`), Dongle unverändert, 5 Minuten bedienen, davon 1 Minute nur tippen bei ruhigem Bild | `kette_eval.py`: Ping k=1/k=2, Verspätung, Takt |
| M2 | Dongle-Paket | wie M1 mit dem neuen Dongle-Image (D1, D2, D4), `phone_keepawake_ms=0` | Unterschied zu M1 = Gewinn von D1/D2/D4 |
| M3 | Wachhalten | wie M2 mit `phone_keepawake_ms=25` | Ping k=1 gegen M2 = Gewinn von D3 |
| M4 | Ende zu Ende mit Kamera | Handy-Zeitlupe (240 Bilder/s) auf das Radio-Display, Finger tippt sichtbar auf eine Schaltfläche; Bilder zählen bis zur ersten Änderung, ×4,2 ms. Einmal mit Dongle, einmal mit Kabel | einzige Messung, die Panel und Anzeige (Abschnitt 2 Nr. 9) enthält; Kabel gegen Dongle trennt WLAN vom Rest |
| M5 | Handy-Einstellungen P1–P4 | je eine Änderung | siehe Abschnitt 7 |

## 9. Gegenprüfung der Annahmen des Dongle-Threads

- „Ruhiges Bild = kein Upstream, das Handy döst“: Bei ruhigem Bild sendet das Handy alle 100–130 ms ein
  Wiederholbild und jede Sekunde einen Ping (gemessen). Ob der WLAN-Chip des Pixel dazwischen in den Stromsparmodus
  geht, hängt von seiner Wartezeit ab und ist offen. Die 100-ms-Streuung der Touch-Antwort beweist es nicht
  (Abschnitt 1 Punkt 5). D3 deshalb schaltbar halten und mit M3 entscheiden.
- „max_unacked im Radio als offener Großposten“: nach Abschnitt 3 kein Hebel.
- „30-fps-Drosselung“: nach Abschnitt 3 Quelle, nicht Transport.
- 80 MHz und 16-KiB-USB: richtig, aber klein (Abschnitt 1 Punkt 2). Erwartung entsprechend setzen.
- Der Fund „Touch wartet im selben select hinter dem USB-Videoschreibvorgang“ (Patch 0003) ist der plausibelste
  echte Gewinn auf dem Touch-Hinweg und mit plat k=1 direkt messbar.

## 10. Reproduktion

```
python3 docs/werkzeuge-re/latenz/kette_eval.py <Ordner mit jitter.log(.gz), tlat.log, plat.log>
llvm-objdump -d --start-address=0x134dc4 --stop-address=0x135120 build-deps/oem/AndroidAuto.OEM   # Readahead-Thread
```

## 11. Ergebnis M1 (10.12.2026, Logs 09:06, SD-76/RC64-AA7I, Dongle-2, Pixel unverändert)

Quelle: [test-20261210-0906-auswertung.md](../fahrten-auswertung/test-20261210-0906-auswertung.md) §3.1.

| Größe | Wert | Folgerung |
|---|---|---|
| Ping k=2 (Rundlauf Radio → Handy → Radio, im Sekundentakt) | Median 6 ms, p99 16 ms, n=1632 | Transport hin und zurück inklusive Dongle und USB ≈ 6 ms |
| Ping k=1 (direkt hinter einem Tipp bei ruhigem Bild) | Median 8 ms | **kein Aufwachen des Handy-WLAN**: wäre Stromsparen im Spiel, läge k=1 um eine Beacon-Periode (bis ~100 ms) über k=2. Die Annahme aus dem Dongle-Thread ist widerlegt |
| Verspätung der Bilder | Median 12 / p90 21 / p99 38 ms | unverändert gegen 09.12. (13/23/39), Dongle-2 bringt hier nichts Messbares |
| Takt | 60 fps 21 %, 30 fps 57 % | Quelle Handy, nicht Transport |
| Tipp-Ende → erstes Bewegungsbild | Median 189 ms | liegt im Handy (App-Reaktion, Rendern, Encoder), nicht in der Strecke |

Folgen für die Hebel in §5: D3 (`phone_keepawake_ms`) hat keinen Nutzen, Standard 0 (kostet sonst nur
Handy-Akku und Wärme). M3 entfällt. Auf Radio- und Dongle-Seite bleiben nur noch Millisekunden: der gesamte
Transport kostet 6 ms von rund 190 ms Antwortzeit. H1 (ABT-Einstellungen) ist nicht machbar, siehe
[touch-latenz-aa.md](touch-latenz-aa.md) Abschnitt H1. Offen bleiben M4 (Zeitlupen-Kamera Ende zu Ende,
Kabel-Gegenprobe) und M5 (Handy-Einstellungen, andere App als Maps); beides braucht keinen Bau.
