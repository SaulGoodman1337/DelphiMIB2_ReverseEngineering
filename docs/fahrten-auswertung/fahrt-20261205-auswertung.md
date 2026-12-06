# Auswertung der Fahrt vom 2026-12-05 (Nachmittag/Abend)

Logs: `logs/fahrt-20261205/` (alle Dateien aus `mods/log` der Karte, Upload von Daniel als `Archiv.zip`,
sha256 `d36e77e7…`, 72 Dateien). Weggelassen: die 22 Persistenz-Dateien `pers-*` (Kopplungsschlüssel,
Kontakte). Die vollständige Kopie inklusive `pers-*` liegt in `/mnt/project-files/logs/fahrt-20261205/`.
`aacar.log` und `jitter.log` sind gepackt (`.gz`). `hmi-ext.log`, `gps.log` und `nav.log` enthalten
Positionen und Straßennamen und gehören deshalb nur in dieses private Repo.

## 1. Welche Karte lief

Nicht das zuletzt gebaute Paket 4514944e (17:05), sondern **712b079f** (Bau 15:59):

| Beleg | Wert | Passt zu |
|---|---|---|
| boot.log „laufende Variante" | RC53-AA6X (Schalter AA_RC53 + AA_RC52) | 712b079f (RC55 kam erst mit 4514944e) |
| aa.cfg im RAM | `dpi=110`, kein `par=`, kein `vim=`, `radio=3` | 712b079f (4514944e hat dpi=130, par=11800, vim=2) |
| HMI-Jar | 565946 B, Log „aaradio v3.4 running" | Jar cf5e4af9 (aakeys v4.1); 8d7b71a1 (aaradio v3.5, 566302 B) ist erst in e29c9524/4514944e |

Die Fahrt begann gegen 16:03 MEZ, also vor dem Bau von 4514944e. **RC54 (vim), RC55 (Tastatur),
aaradio v3.5 und RADIO=radio+aa:65539 sind damit noch ungetestet.**

## 2. Zeitleiste (vier Radiostarts, zwölf AA-Sitzungen)

Die Radiouhr stand bei b1/b2 auf „2015-02-01 07:00"; die echte Uhrzeit kommt aus den Kombi-Zeitmeldungen
in `hmi-ext.log` (`{hours:16,minutes:6,…}` bei b2 + 142 s).

| Start | echte Zeit | Fahrzeug | AA-Sitzungen | Bemerkung |
|---|---|---|---|---|
| b1 | ≈16:03 | steht | 1 (16 s) | INSTALL_HMI_EXT gefunden, Jar installiert, Auto-Neustart nach 10 s per aareboot (reboot.log) |
| b2 | 16:04–16:28 | fährt (bis 67 km/h) | 3 | 1 Abbruch mitten in der Fahrt (≈16:08), Ende 16:28 = Zündung aus |
| b3 | 16:39–16:54 | fährt (bis 43 km/h) | 2 | 16:54:04 Zündung aus (wlanhold klemmeS 0), 16:54:33 AA neu, danach Radiostart |
| b4 | 16:55–17:43 | **steht bis ≈17:22**, dann fährt (bis 78 km/h) | 6 | 5 Neuverbindungen nur im Stand (16:56, 17:02, 17:03, 17:08, 17:17); von 17:17 bis Fahrtende eine stabile Sitzung |

Fahrzeugstand aus `gps.log` (kmh10 je 2 Minuten): b4 Minute 0–26 durchgehend 0 km/h.

## 3. Funktionen einzeln geprüft

| Funktion | Ergebnis | Beleg |
|---|---|---|
| RC53-AA6X, 60 fps, rxprio 22 | **läuft**, kein Absturz | crash.log nur Kopfzeilen, 4 Prozesse, watch.log Speicher stabil (AA 5,7–6,4 MB) |
| Stottern (jitter=1) | **behoben**, gemessen | siehe 3.1 |
| HMI-Jar-Installation / Auto-Update | **funktioniert** | siehe 3.2 |
| aaradio v3.4 | funktioniert, ein Schönheitsfehler | siehe 3.3 |
| aakeys v4.1 | funktioniert | aakeys.log b2: MEDIA (key 1) → Regel 1, Aktion 2 (AA-Start); RADIO (key 15) → Regel 3, Aktion 7, `aa_radio.req play 0`. In b3/b4 wurde keine umbelegte Taste gedrückt (alle Zeilen `aa=?` ohne Regel; key 16/78/86/42 sind nicht umbelegt) |
| aa6/aalink (App-Link, Flash über Tunnel) | **kommt am Radio nicht an** | siehe 3.4 |
| VZE (App → MX+ → Kombi) | **funktioniert** | aacar.log `TrafficRegulation updateCurrentTrafficSign trafficSignOne=7/11/15/21` = 30/50/70/100 km/h (Code = Limit/5 + 1), 45 Wechsel; MFA-Zeile „Limit 50/70/100/30" |
| MFA-Werte (aacar) | funktioniert | „Oel <50 / Getriebe 11 / 12,2 V / Aussen 9", danach echte Werte |
| Handy-Akku in der MFA (`{aabatt}`) | **kein Wert** | „Handy --" in allen 879 MFA-Zeilen; aa6.log hat keine einzige `B`-Zeile, das Handy schickt den Akkustand nicht über AA |
| Kombi-Pfeile (aanav) | funktioniert | hmi-ext.log `navsd f18 dist=…`, `f23 main=13 dir=64`, Zielführung `S 1`/`S 2` in nav.log |
| Fahrzeugwerte ans Handy (carsens, RC41) | funktioniert | `C pbrake=1 range_km=290 temp_c10=85 light=1`; `E no sensor source` nur während Neuverbindungen |
| GPS (RC38) | funktioniert | 8–11 Satelliten, 4734 Positionen |
| btaudio (Breitband-Telefonie) | **nie aktiv** | siehe 3.5 |
| Telefon/MFA-Anrufseite | nicht beurteilbar | kein Anruf: btaudio `WBS aktiv=0`, phone.log nur `P n=0` |
| wlanhold (WLAN ohne Zündung) | hält Klemme S | 16:54:04 und 17:42:17 klemmeS 0 → sofort wieder 1 („Daten-Schreiben klappt"); ob WLAN nach Zündung aus blieb, steht nicht im Log (Radio fährt kurz danach herunter) |
| rvcdyn (Rückfahrlinien, sign=-1) | zeichnet | 4 Rückwärtsgänge (z. B. 16:42:15 steer_deg10 -680 → -4770, 33 Frames). Richtung kann nur Daniel am Bild beurteilen |
| therm | unkritisch | 31–45 °C, Drosselung erst ab 80 °C; hkp.log wieder ohne Antwort |
| nettest (iperf) | läuft, kein Client | 17:22:17 bekommt wlan0 die Adresse 10.33.143.221 (Radio als Client in einem WLAN, wahrscheinlich Handy-Hotspot); kein iperf-Client verbunden |
| WLAN_DIREKT (aaappd 3) | läuft | Ports 7313/7315 offen, ab 17:21:51 mit IP; keine Verbindung der App geloggt |
| btpers | läuft | Schnappschüsse bei Start/Flush, „nichts Ungespeichertes" |
| Medien (RC20) | funktioniert | Spotify „Sonne", Podcast #274 mit Titel/Dauer |
| Navi-Ansagen und Podcast | **Pausen kommen vom Handy** | siehe 3.6 |
| SD-Schreiblast (logio) | unkritisch | max. 517 ms pro write, Ring max. 5,7 KB von 128 KB, 0 verlorene Zeilen |
| HMI_LAT | **liefert wieder kein Ergebnis** | siehe 3.7 |
| Boot-Zähler / Uhr | erklärt | siehe 3.8 |

### 3.1 Stottern: seit der CS317-Taktänderung weg

Ausgewertet wurde die Verzögerungsschwankung jedes Videopakets: Ankunftszeit minus Medien-Zeitstempel des
Handys, bezogen auf das Minimum der letzten 10 s (Skript in der Auswertung, gleiche Methode für alle Fahrten):

| Fahrt | Frames | Median | p99 | Anteil > 50 ms | Anteil > 100 ms |
|---|---|---|---|---|---|
| 03.12. 22:33 | 3 277 | 25,6 ms | 262 ms | 22,5 % | 7,9 % |
| 04.12. morgens (vor OPP950) | 22 226 | 20,5 ms | 94 ms | 9,1 % | 0,8 % |
| 04.12. 22:09 (nach OPP950) | 29 497 | 12,2 ms | 37 ms | 0,38 % | 0,07 % |
| **05.12. (diese Fahrt)** | **65 144** | **12,5 ms** | **36 ms** | **0,22 %** | **0,10 %** |

Damit ist zum zweiten Mal belegt, dass die Bündelung der Frames auf der Dongle-Seite mit dem 1512-MHz-Takt
verschwunden ist. Die Radioseite ist unauffällig: Dekodierzeit max. 23 ms, im Mittel 7 ms (profile.log).
Die Bildrate schwankt mit dem Inhalt (Handy schickt bei ruhiger Karte weniger Frames), das ist normal.

### 3.2 HMI-Jar: Installation und Auto-Update funktionieren

b1: `INSTALL_HMI_EXT gefunden` → Prüfungen OK → installiert → `AUTO_REBOOT … nach INSTALL_HMI_EXT` → aareboot
übernimmt nach 2 s. b2/b3/b4: `installiertes Jar 565946 B, Karte 565946 B (aktuell)` → kein unnötiges
Update. Die Größenprüfung aus 712b079f arbeitet also. Der Befund vom Test 3e596f3c (altes Jar) ist damit
erledigt. Echter Test der Aktualisierung über die Größenabweichung kommt mit 4514944e: dort hat das Jar
566302 B, das Radio meldet 565946 B, also muss beim ersten Start „aktualisieren" + Neustart erscheinen.

### 3.3 aaradio v3.4

- Senderliste 17 → 43 Sender (wächst über die Fahrt), 1 VW-Favorit, Zustand korrekt (`V vw playing=1 khz=104700`).
- Jede AA-Sitzung schickt nach 3–5 s `0x801C mute=0` (Play), wenn das Radio „spielt" meldet. aaradio stellt
  dann **jedes Mal 104,7 neu ein** (`aaradio: tune 104.7 context=1`, 15× in dieser Fahrt), auch wenn der
  Tuner genau diesen Sender schon spielt. Das ist ein kurzer, unnötiger Neuabgleich (hörbar als kurzer
  Aussetzer, besonders bei den Neuverbindungen im Stand). Vorschlag aaradio v3.6: Play ignorieren, wenn
  Kontext 1 aktiv ist und die Frequenz stimmt.
- Kurze Wechsel 104,7 → 106,7 → 104,7 (10–35 s, 9×) kommen von der VW-Seite (`V vw …`, kein Befehl vom
  Handy). Muster und Dauer passen zu Verkehrsdurchsagen über einen anderen Sender (TP/EON). Kein Fehler.

### 3.4 App-Link und Flash: Rahmen erreichen das Radio, werden aber nicht verarbeitet

- `aalink.log` fehlt im Export. RC53 legt diese Datei beim **ersten** empfangenen Link-Rahmen an
  (`link_msg`/`link_bin` → `log_open(0, "aalink.log")`). Kein File heißt: `six_route` hat in der ganzen
  Fahrt keinen einzigen 0x4D32/0x4D34-Rahmen an link.c gegeben.
- aa6.log meldet in allen vier Prozessen `hooks=1f` (Controller-Wrapper und qout gesetzt), keine
  `E hook`-Zeile. Am Einhängen liegt es also nicht.
- **Neu und auffällig:** b4-slog.log enthält ab **17:05:16** bis Fahrtende **2114×
  „Sending unexpected message on channel 0"** (rund 80 pro Minute, auch über drei Neuverbindungen hinweg).
  In keinem früheren Log (03.12., 04.12. morgens und abends) gibt es diese Meldung auf Kanal 0.
  Laut unserer Dekompilierung (docs/analysis/aa-protocol-upgrade.md) heißt sie: Auf Kanal 0 kam eine
  Nachricht an, deren Typ weder die VW-Bibliothek noch unser Wrapper angenommen hat (Endpoint liefert -253,
  `MessageRouter::routeMessage` ruft `sendUnexpectedMessage`).
- Zeitlich passt das zum Stand-Test 16:55–17:22 (App 1.0.30/1.0.31, Rückverbindung 9998, Hook-Status
  `btx=8 brx=0`). Die Rate (~1/s) passt zu den Werte-Nachrichten der App. **Sehr wahrscheinliche Deutung:
  Die Rahmen des mib2link-Hooks kommen am Radio an, aber `six_route` erkennt sie nicht als Link-Typ, die
  VW-Bibliothek antwortet „unexpected", deshalb keine 0x4D33-Antwort (brx=0) und kein aalink.log.**
  Belegt ist das noch nicht: Die Meldung nennt den Typ nicht, und aatrace protokolliert pro Typ nur die
  ersten Rahmen. Mögliche Ursachen: anderer Typwert als 0x4D32/0x4D34 im Rahmen (z. B. doppelte
  Message-ID oder andere Bytefolge), oder der Rahmen läuft an `six_route` vorbei.
- Folgerung: Diagnose-Variante RC57 (Plan, Punkt S3): `six_route` schreibt jeden nicht angenommenen
  Kanal-0-Typ mit Länge und ersten 16 Bytes nach aalink.log, aalink.log wird bei Sitzungsbeginn immer
  angelegt. Eine Fahrt damit klärt die Ursache eindeutig.
- Nebenbefund: Wenn das stimmt, war MITM auf dem Dongle während der Fahrt **an**, und das Video lief trotzdem
  ohne Stottern (3.1). MITM ist mit dem 1512-MHz-Takt also offenbar kein Ruckel-Grund mehr.

### 3.5 btaudio und pspatch schließen sich aus

Bei allen vier Starts: `pspatch hook (PAN-Patch) haengt schon am PhoneServer - Breitband-Hook NICHT gestartet`.
pspatch kommt aus dem aaapp-Paket (Schalter ENABLE_AAAPP) und hängt zuerst am PhoneServer. Damit ist
Breitband-Telefonie (WBS/mSBC, PR #73) seit Einführung im gesamttest **nie aktiv** gewesen. BT-PAN wird
laut Befund vom 04.12. (PR #84, „zu langsam für AA") nicht mehr gebraucht. Vorschlag im Plan: PAN-Hook
nur noch auf ausdrücklichen Schalter, BT_WIDEBAND bekommt Vorrang.

### 3.6 Navi-Ansagen und Podcast

In b4 (Zielführung ab 1775 s) pausiert der Podcast 14× für 2,5–6 s (`S state=3` = pausiert, `state=2` =
spielt), immer kurz nach Beginn einer Navi-Ansage. In media.log steht dabei **keine** VW-Fokusmeldung
(`A vw=` fehlt). Nach den Kriterien aus navi-ansagen-spotify-mischen.md ist das die **Handy-Seite**:
Android duckt Sprachinhalte (Podcasts, Hörbücher) nicht automatisch, die Podcast-App pausiert beim
kurzzeitigen Fokusverlust selbst. RC56 guidduck behebt nur Pausen nach einem VW-Fokusverlust (Musik);
für Podcasts hilft nur eine Einstellung in der Podcast-App (falls vorhanden). Für Musik bleibt RC56 sinnvoll.

### 3.7 HMI_LAT

hmilat.log enthält wieder nur „Vorbereitung", hmilat-live.txt endet nach den Schnappschüssen
(7 Prozesse × 16 s = 112 s, die Messung soll aber nur 90 s dauern). Ergebnis wird nie geschrieben,
hmilat.err ist leer. Seit drei Paketen derselbe Zustand. Vorschlag: standardmäßig aus, bis repariert.

### 3.8 Uhr 07:00:13 und Radiostarts

- b1 und b2 liefen auf „2015-02-01 07:00", obwohl das Kombi die echte Zeit lieferte (hmi-ext.log
  16:06…16:28) und GPS 9 Satelliten hatte. b3 und b4 hatten ab dem ersten Logeintrag die richtige Zeit.
  Deutung: Nach langer Standzeit (erster Start des Tages) startet das Radio ohne gültige Zeit; die
  QNX-Systemuhr wird während des Laufs **nicht** aus Kombi/GPS nachgestellt, erst beim nächsten Start
  nach kurzem Schlaf ist sie richtig. Folge nur für uns: falsche Zeitstempel in den Logs der ersten Etappe.
  Optional: kleiner Uhrabgleich aus der HMI-Erweiterung (Plan S6).
- Der Start b4 um 16:55 kam ohne Overlay-Anlass (reboot.log nur b1). 16:54:04 Zündung aus, 16:54:33 AA
  wieder verbunden, 16:55:38 boot.sh. Das passt zu Zündung aus/ein beim kurzen Halt; ein Absturz ist
  nirgends geloggt.
- bootcount 4 = b1…b4, stimmt.

### 3.9 AA-Neuverbindungen

12 Sitzungen, davon 4 durch Start/Zündung. Von den 8 übrigen fallen 5 in den Stand-Test (16:56–17:17),
nur **1 in echter Fahrt** (b2 ≈16:08). Muster jedes Mal gleich: Video stoppt (aa6 `why=D`), 20–25 s später
beendet das Radio die Verbindung ohne Fehler („Reader thread shutting down on request", einmal
„fatal error on write"), ~22 s später neue Sitzung. Das Radio selbst stürzt nicht ab. Ursache liegt
zwischen Handy und Dongle (WLAN/aa-proxy-Neustart, z. B. beim Umstellen von Dongle-Einstellungen im Stand).
Zum Vergleich 04.12. abends: 8 Sitzungen in 2 Starts. Wenn Abbrüche in Fahrt wieder auftreten, das
aa-proxy-Log des Dongles exportieren; Unterspannung 800 mV ist ein Verdacht, aber aus dieser Fahrt
nicht belegbar.

## 4. Kleinere Auffälligkeiten

- aaapp loggt jede DSI-Meldung mit falscher Beschriftung (`aaapp Bluetooth updateUserFriendlyName {…Fahrzeugwerte…}`).
  hmi-ext.log 305 KB und aacar.log 1 MB in 80 min. Beschriftung reparieren und Menge reduzieren (HMI-Thread).
- Versionszeilen im HMI-Jar veraltet: „aakeys v1 running", „aamedia v1", „aanav v1", obwohl aakeys v4.1 läuft.
- b4-slog 17:07:42 einmal `Master send did not terminate for slave 0x22` (I²C), folgenlos.
- `UG: remote disconnect` bei jedem AA-Start: das BT-Modul sieht beim Wechsel auf AA eine Trennung, bekannt.

## 5. Offene Fragen an Daniel

1. Lief im Stand 16:55–17:22 der Flash-/Link-Test mit MITM an (App 1.0.30/1.0.31)? Wurden dabei Dongle-Einstellungen geändert?
2. Welche Podcast-App? Manche haben „bei Navigation leiser statt Pause".
3. Rückfahrlinien: Stimmt die Richtung jetzt (sign=-1)?
