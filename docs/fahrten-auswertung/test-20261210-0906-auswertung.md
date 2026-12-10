# Test 10.12.2026 07:54–09:06 (SD-70 → SD-76, RC61 → RC64-AA7I, App 1.0.51, Dongle-2, Pixel 8 Pro Stock-Android)

Quelle: Daniels Log-Export `mib2-logs-20261210-090606.zip` (Radio `log/`, 126 Dateien, 21,9 MB entpackt; Handy
`handy/debug.log`, `handy/handy-gps.log`). Logs im privaten Repo `Mib2DelphiAppconnect60fpsmod/logs/test-20261210-0906/`
(ohne Persistenz-DBs `pers-*`, ohne `btdts/`, ohne Handy-GPS-Koordinaten im öffentlichen Teil). Zeilenangaben
`datei:zeile` beziehen sich auf die Dateien im Export.

Erster Test nach dem Wechsel des Pixel 8 Pro von GrapheneOS auf Stock-Android.

## 1. Ablauf und Radiostarts

| Start (diag) | Paket / AA-Variante | Radiozeit | Anlass | Ende |
|---|---|---|---|---|
| b16 | SD-70 / RC61-AA7F | 07:54:23 (**real ≈ 08:10**, siehe 1.1) | Kaltstart (Zündung) | Neustart nach Flash |
| b17 | SD-76 (Probelauf Start 1) / RC61 noch im RAM | 08:24:34 | Neustart nach App-Flash SD-76 | AUTO_REBOOT nach INSTALL_HMI_EXT (`reboot.log`, 08:25:11) |
| b18 | SD-76 / RC64-AA7I | 08:25:22 | Overlay-Neustart, neues HMI-Jar 622269 B aktiv (`boot.log:676`) | Klemme S aus 08:26:13 (`wlanign.log:141`), Radio aus |
| b19 | SD-76 / RC64 | 08:33:10 | Zündung an | Klemme S aus 08:52:47 (`wlanign.log:158`) |
| b20 | SD-76 / RC64 | 08:56:10 | Zündung an | Log-Export 09:06 |

- **HMI-Jar wurde aktualisiert**: `INSTALL_HMI_EXT rc=0` 08:24:54 (`hmi-ext.log:2158`), danach laufen alle Komponenten
  (aamedia v2, aanav v3, aacar v3, aakeys v4.3, aareboot, aaapp v7, aaradio v4, aawlan v1, aatouch v1, aasound v1,
  aasetup v2, aanotif v1; `hmi-ext.log:2183ff`).
- **Keine Abstürze**: `crash.log` hat gegenüber dem Export vom 09.12. 08:37 nur neue `armed`-Zeilen, kein `#CRASH`.
  Damit ist der AA-Radio-Absturz nach Sitzungsende (RC61, behoben in RC62) über 6 Sitzungsenden mit RC64 nicht mehr
  aufgetreten. Keine Core-Dateien.
- Alle fünf Starts sind erklärt (Kaltstart, Flash, HMI-Update, zweimal Zündung). Nach Klemme S aus endet die
  AA-Sitzung in derselben Sekunde (`b18-slog.log` „Writer thread exiting“ 08:26:13, `b19-slog.log` 08:52:47); das
  Radio läuft danach noch rund eine Minute (Handy sieht 08:27:21 noch das Radio) und schaltet ab. Die letzten ≤ 30 s
  Monitor/Slog fehlen dann, weil `diag.sh` nur alle 30 s auf die Karte schreibt (gewollt).

### 1.1 Radiouhr nach Kaltstart rund 15:40 min nach

Abgleich Radio ↔ Handy (Handyzeit = MEZ, Netzzeit):

| Ereignis | Radio (b16) | Handy | Differenz |
|---|---|---|---|
| AA-Verbindung | `b16-slog.log` „Starting link“ 07:55:52 | `debug.log` „Android Auto: verbunden“ 08:12:13 | 16:21 (Handy meldet nach Handshake) |
| AA getrennt | „Writer thread exiting“ 08:04:36 | „getrennt“ 08:20:22 | 15:46 |
| AA neu | „Starting link“ 08:05:15 | „verbunden“ 08:20:55 | 15:40 |
| letzter Monitor | `b16-mon.log` 08:08:53 | Flash fertig 08:23:37, Radio neu ≈ 08:24:30 | ≈ 15:40 |

In b17–b20 stimmt die Radiozeit auf wenige Sekunden (z. B. b19 „Starting link“ 08:33:45, Handy 08:33:57). Folgerung:
Die QNX-Systemzeit wird beim Start einmal gesetzt; beim ersten Start des Tages war die Quelle ≈ 15:40 min falsch,
später korrigierte Zeit kommt erst beim nächsten Start an (keine Sprünge innerhalb b16). Das erklärt auch die
scheinbare Lücke 08:09–08:24 (es gibt keine). Bekanntes Thema „Radiouhr“ (05.12.: 07:00:13 nach jedem Start).
**Einordnung:** Verbesserung (Diagnose). Logs des ersten Starts haben falsche Uhrzeiten; Abgleich über Handy-Log.
Vorschlag (Backlog): die App schreibt beim Tunnelaufbau einmal ihre Zeit (`ram=aaapp/handyzeit.txt|<epoch>`), boot.sh
/diag.sh notieren die Differenz.

## 2. Befunde

Einordnung: **F** = Fehler, **V** = Verbesserung, **B** = Bestätigung (funktioniert).

### F1 SOUND-/CAR-Taste ohne Wirkung bei laufendem AA (gemeldet)

- Radio-Seite **funktioniert**: `aakeys.log:298` `KEY kbd=13 key=86 … -> rule 5`, „open app page sound“;
  `aakeys.log:318` `key=6 … -> rule 4`, „open app page setup“ (b19 08:43:13 / 08:43:40, b20 08:56:49/51).
- Handy: „Taste fordert App-Seite 'sound'“ erst 08:43:27 (14 s später), 'setup' erst 08:45:33 (**113 s** später),
  die Drücke aus b20 kamen gar nicht an (`debug.log:206,216`). Beide Male zusätzlich „AA: keine App-Sitzung,
  Benachrichtigung gezeigt“ (`debug.log:207,217`): AppConnect+ hatte in dieser AA-Verbindung keine Car-App-Sitzung,
  also nur eine Benachrichtigung statt der Seite.
- Ursache 1 (Verzögerung): App 1.0.51 liest `open.txt` nur, wenn sie den Tunnel für offen hält; die Statusfrage fiel
  wegen `aa=0` bei stillem AA und der 10-s-Netzsuche aus (siehe F2). Die erfolgreichen Statusfragen liegen 1–2 min
  auseinander (`debug.log` „Dongle über Rückverbindung erreicht“ 08:42:25, 08:43:27, 08:45:31, 08:49:25).
- Ursache 2 (b20-Drücke verloren): `LinkManager.checkOpen` verwirft den ersten gelesenen Inhalt nach
  Verbindungsaufbau absichtlich (alte Anfrage einer früheren Sitzung). Taste 8 s nach AA-Start → verworfen.
- Ursache 3 (nur Benachrichtigung): Ohne laufende Car-App-Sitzung der App kann Android Auto keine Seite von außen
  öffnen (Plattformgrenze). Eine Sitzung entsteht, wenn eine der drei AppConnect+-Car-Apps in AA einmal offen war.
- Fix: Ursache 1 ist mit App 1.0.52 behoben (HookStatus, Statusfrage 2/5 s, eigene WLAN-Schleife; Thread „App-Verbindung
  und Wertesync“). Ursache 2: Vorschlag an denselben Thread, `open.txt` beim AA-Sitzungsstart radio-seitig zu löschen
  (aakeys) und dann den ersten Inhalt auszuführen.
- **B:** CAR = `key=6` (KEY_CAR) bestätigt, **SETUP = `key=7`** (KEY_SET) erstmals gemessen (`aakeys.log:342`, in
  SD-76 noch ohne Regel, Radio wechselt ins VW-Menü). aakeys v4.4 (`x:7 = radiosetup`) ist auf main → SD-77.

### F2 App-Verbindung „instabil“, Flash scheitert mit aa=0 (gemeldet)

- `debug.log:69-70` 08:14:26/38 „Flash SD-76 … Fehler: Android Auto läuft nicht über den Dongle (aa=0)“, während das
  Radio eine laufende AA-Sitzung hatte (b16, Radiozeit 07:55:52–08:04:36 = real 08:11:30–08:20:16). Statuszeilen
  08:12:45–08:14:05: `aa=0 md=871 hu=1122` → `md=872 hu=1299`: keine neuen Handy-Dienstframes (VW-Menü im Vordergrund),
  das Radio sendete aber weiter (`hu` steigt). Genau der Fall aus Thread „App-Verbindung und Wertesync“ (Befund 2.1,
  `LIVE_MS` 3 s im plain_link-Patch). **Belegt durch diese Logs.** Fix App 1.0.52 + Dongle-4 (`rd=`).
- Zusätzlich (neu, **V**): Jede Lese-Anfrage einer kleinen Datei geht **sechsfach** raus. `aalink.log` zeigt pro
  Abfrage 6 aufeinanderfolgende `seq` für dieselbe Datei innerhalb von ~30 ms (z. B. `open.txt` seq 26162–26167).
  Ursache `RadioFiles.readTo`: Es schickt sofort `READ_WINDOW = 6` READs an den Offsets 0, 4000, … 20000, auch wenn die
  Datei fehlt oder nur 20 Byte hat. Bei `open.txt` (jede Sekunde) und `aa_battery` sind das 7364 unnötige
  Anfragen in dieser Fahrt (`aalink.log`: 3902× `open.txt` st=-2, 3462× `aa_battery` st=-2) und volle Warteschlangen
  im Dongle (`bq`). Vorschlag: erst ein READ, Fenster nur, wenn die Antwort volle 4000 Byte hatte.
- **V:** `aa_battery` gibt es mit Stock-Android-Auto nie: `aa6.log` hat keine `B`-Zeile (BatteryStatus wird vom Handy
  nicht gesendet), die MFA zeigt dauerhaft „Handy --“ (`aacar.log`, alle 480 `mfa:`-Zeilen heute). Vorschlag: App
  schreibt den Handy-Akku selbst per `ram=aa_battery|<prozent> <sek> <krit>` (link.c kann das seit RC43), und fragt
  `aa_battery` nicht mehr ab, wenn sie es selbst schreibt.

### F3 Befehle ans Radio gehen verloren („aaapp cmd -> ERR unbekannter Befehl“)

- `hmi-ext.log:2637` und weitere: `aaapp cmd  -> ERR unbekannter Befehl` mit **leerem** Befehl (4× in b19/b20).
- Ursache: Rennen in `aaapp.Component.command()`. Die App schreibt `cmd.txt` als OPENW (legt leere Datei an) → WRITE →
  CLOSE über den Tunnel. aaapp benennt `cmd.txt` sofort um, sobald sie existiert, liest sie leer, antwortet „ERR“ und
  die nachfolgenden WRITE-Daten landen in der umbenannten `cmd.work`. Der Befehl ist verloren, die App wartet 6 s auf
  `res.txt` und meldet „keine Antwort“. Je langsamer der Tunnel (F2), desto häufiger.
- Fix-Vorschlag (HMI, klein): `command()` verarbeitet `cmd.txt` nur, wenn der Inhalt mit `\n` endet (die App schreibt
  `"$id $cmd\n"`); leere/teilweise Datei liegen lassen, nach 5 s ohne Zeilenende verwerfen.

### F4 Tempolimit-Schild flackert im Stand alle 30 s

- `debug.log:1434ff` 09:01–09:07: „Tempolimit --: GPS veraltet“ ↔ „Tempolimit 50: OSM residential“ im 30-s-Takt, VZE
  „Tempo jetzt kein Schild“ ↔ „Tempo jetzt 50 km/h“. `handy-gps.log:313ff`: im Stand liefert der Fused-Provider nur
  alle 30 s einen Standort (acc=100, spd=-).
- Ursache: `LimitService.tick` setzte das Schild nach fester 10-s-Grenze auf „--“.
- **Behoben** (ACP main fd59e0f, App 1.0.52): `GpsStale` – fahrend (≥ 5,4 km/h) 10 s, stehend/ohne Geschwindigkeit
  75 s; Host-Test `GpsStaleTest` 9/9.

### F5 boot.sh: „Kuenftige: cannot execute“

- `boot.log:595,664` u. a. `/sdc1/mods/boot.sh[249]: Kuenftige: cannot execute` bei jedem Start seit SD-73
  (Commit 65fffc7): Kommentarzeile ohne `#`. Ohne Funktionsfolge. **Behoben** (ACP main fd59e0f, SD-77).

### F6 aatouch H1 (ABT-Einstellungen) greift weiter nicht

- `aatouch.log:5634` „no ABT answer for 102/105: H1 not applied“ nach 3 Wiederholungen, in jeder Sitzung. Der
  Re-Read-Fix vom 09.12. reicht nicht; ABT beantwortet 102 und 105 nicht. Zuständig: Touch-/Latenz-Thread.
- **Erledigt/verworfen (10.12.):** SysServices beantwortet für Tastatur 13 nur 109 und 113/114/115/24 und sendet 101–108 nie
  per HiSIP an den ABT (Disassemblat, touch-latenz-aa.md §H1). H1 ist damit nicht umsetzbar; aatouch.cfg `abt=0` als
  Standard (ACP 84b2f35, SD-77).

### F7 Fahrzeug-Tab „aasetup nötig“ obwohl aasetup läuft (gemeldet)

- aasetup v2 läuft und schreibt Werte (`hmi-ext.log`: `aasetup cs.ok=1 …` ab b19 +739 s, `aaapp cmd car get -> OK`).
  Der Handy-Tab bekam trotzdem nichts, weil 1.0.51 bei `aa=0` keinen Tunnel annahm (F2); in `aalink.log` gibt es
  keinen einzigen Lesezugriff auf `setup.txt`. Kein Radio-Fehler. Behoben mit 1.0.52 (F2) und 2147f30 (`get` erst nach
  running/on).

### F8 Dongle-Einstellungen über die App trennen AA

- `debug.log` 08:39:43–45 „Dongle: wifi_channel_width = 0 / usb_gadget_write_transfer_bytes = 16384 /
  usb_gadget_write_pipelined = true -> HTTP 200“, 08:39:46 „Android Auto: getrennt“, 08:40:30 wieder verbunden
  (44 s ohne AA). `wifi_channel_width=0` ist 80 MHz, das am 09.12. nicht hochkam (Rückfall 20 MHz). Ohne Dongle-Log
  ist offen, welche Breite jetzt läuft. **V:** Die Dongle-Seite sollte bei Schlüsseln, die einen Neustart von
  hostapd/aa-proxy brauchen, vorher „trennt Android Auto kurz“ anzeigen. Zuständig: Dongle-Thread.
- **Nachtrag Dongle-Thread (10.12. 09:33):** `POST /config-entry` startet in aa-proxy-rs weder hostapd noch AA neu
  (nur `config.toml` schreiben + `AppConfig::load`), und die drei Werte standen schon so. Der 44-s-Ausfall kommt
  daher eher nicht vom Setzen; Ursache offen bis zum Dongle-`logread` (zeigt auch die Kanalbreite).

### F9 WLAN direkt: Local-Only-Hotspot scheitert durchgehend (gemeldet)

- 38× „Hotspot-Start fehlgeschlagen: unverträglicher Modus (ERROR_INCOMPATIBLE_MODE)“, 1× ERROR_GENERIC, 35×
  „Radio nicht gefunden“ mit Netzscan 6,6–42 s (`debug.log`). Bekannt (Thread „Hotspot per App …“): Stock-Pixel mit
  eingeschaltetem Tethering-Hotspot lässt keinen LOHS zu. Fester Hotspot + aawlan v2 sind auf main (SD-77/1.0.52).
  Das Radio blieb im eigenen AP-Modus (`wlanap.log` `updateRole 2`, SSID „VW WLAN 0935“), kein Auftrag erreichte es.

### F10 Log-Export groß und langsam (gemeldet)

Größte Posten des Exports (21,9 MB): `btdts/` 8,7 MB (40 %, SCO-Traces alter Telefonate, heute kein Anruf),
`pers-*` 3,2 MB (15 %, Persistenz-DBs mit BT-Kopplungsdaten), `jitter.log` 2,5 MB, `aacar.log` 2,0 MB (mehrere Tage,
keine Rotation), `profile.log` 0,96 MB (17 Sitzungen seit 07.12.), `aatrace.log` 0,79 MB, `aalink.log` 0,55 MB (fast
nur die ENOENT-Zeilen aus F2). Thread „Log-Export komprimiert …“ hat logpack + 4-MiB-Rotation auf main; Vorschlag
zusätzlich: `btdts/` und `pers-*` nur auf Wunsch exportieren (Größe, Datenschutz).

## 3. Messungen

### 3.1 Latenz-Messplan M1 entschieden: Handy-WLAN döst nicht

`kette_eval.py` auf diesem Export (RC64 `plat=1`, `tlat=1`, `jitter=1`, Dongle-2 **ohne** wirksames Keepawake):

| Größe | Wert |
|---|---|
| Ping-Rundlauf Radio↔Handy k=2 (nach Handy-Ping) | n=1632, Median **6 ms**, p90 9, p99 16, max 42 |
| Ping k=1 mit Touch DOWN | n=67, Median 7 ms, p99 17 |
| Ping k=1 bei ruhigem Bild (vgap > 60 ms) | n=23, Median **8 ms**, p99 17 |
| Ping nach Videopause ≥ 1 s (`plat.log`, eigene Auswertung) | n=183, Median 6 ms, p99 15 |
| Transport-Verspätung Video (gegen schnellstes Bild) | n=83004, Median 12 ms, p90 21, p99 38; > 50 ms 0,30 % |
| Takt des Handys | 60 fps 21 %, 30 fps 57 %, Ruhe 15 % |
| Touch → erstes Bild (alle / Strom vorher ruhig) | Median 14 / 26 ms |
| Tipp losgelassen → erstes Bild einer Bewegung | n=33, Median 189 ms, p10 56, p90 357 |

- Der Unterschied k=1 (ruhig) zu k=2 ist 1–2 ms. Ein Aufwachen des Pixel-WLAN aus dem Stromsparmodus würde
  10–100 ms kosten. **Die Doze-Hypothese ist für Stock-Pixel + Dongle-2 widerlegt**; Keepawake (aa-proxy-rs 0006/0009,
  `phone_keepawake_ms`) bringt nach diesen Daten keinen messbaren Gewinn, kostet aber Handy-Akku (ICMP alle 25 ms).
  Empfehlung: in Dongle-3/4 schaltbar lassen, Standard 0; M3 nur bei Bedarf.
  Nachtrag Dongle-Thread: In Dongle-2 pingte Keepawake gar nicht (Config-Wert nicht übergeben, Fix 0009 in
  Dongle-3). Die 6/8 ms gelten also **ohne** jeden Ping. Dongle-3 behält 25 ms für eine Gegenprobe (phone_rtt am
  Dongle), Dongle-4 setzt per S92 v3 `phone_keepawake_ms=0`, Quickack bleibt an.
- Die ~190 ms „Tipp → Bewegung“ entstehen auf dem Handy (App-Reaktion + Rendern + Encoder), nicht im Transport
  (6 ms) und nicht im Radio (Decoder 3,4 ms, Touch-Radioanteil 2–4 ms).
- Transport unverändert gegenüber 09.12. (13/39 ms), also kein Effekt von Stock- gegenüber GrapheneOS-Android.

### 3.2 Decoder (mcpfast v3)

`profile.log` je AA-Prozess: SD-70/RC61 (mcpfast v2) Mittel 3,47 ms, **max 75–148 ms**; SD-76/RC64 (mcpfast v3,
seit SD-74) Mittel 3,42–3,46 ms, **max 7 / 9 / 30 ms**. Die regelmäßigen ~75-ms-Ausreißer der v2 sind mit v3 weg.
**B** für Thread „Decoder-Latenz“.

### 3.3 GStreamer-Probe

`gst.log`: 4 Läufe (09.12. 08:39, 10.12. 07:58, 08:37, 09:00), GStreamer 1.16.3 / GLib 2.56.4 laufen auf dem Radio,
38 Elemente, `appsrc→queue→appsink` 300×32 KiB: min 0, Mittel 143–160 µs, max 2 ms (`gst.log:92,139,186`).
Es gibt kein Hardware-Decoder-Element; eine GStreamer-Pipeline würde die heutige Kette (Decoder 3,4 ms) nicht schneller
machen. Die Probe hat damit ihr Ergebnis geliefert (Entscheidung zu GST_PROBE im Bauplan).

### 3.4 Sonstiges

- `sysaudio.log` (RC63/64 `sysaudio=1`): SYSTEM_AUDIO-Kanal angemeldet (`R id=13 ok=1`, `O setup`), aber keine
  `S`-Zeile: das Handy hat in drei Sitzungen keinen Systemton darauf geschickt. Wunschliste F5c damit ungetestet;
  Test braucht einen Systemton (Tastenton/Benachrichtigung) bei laufendem AA.
- `aatouch.log`: Piepen zählt (`beeps=46`), HMI-Warteschlange q_avg 1–5 ms, q_max 32 ms.
- `vim.log` (Video in Fahrt), `radio.log` (AA-Radio, 27 Sender, Favoriten), `nav.log`, `media.log` unauffällig.
- `cmedia.log`: Kanal offen, keine Handy-Nachricht (wie bisher; bleibt Dev, Stabil cmedia=0).
- `rvcdyn-native.log`: 4× Rückwärtsgang, Linien sichtbar, Lenkwinkel folgt.
- `btaudio.log`: kein Telefonat. `chipid.log`: erste automatische Messung (device_type=GP). `ssh.log`: dropbear
  läuft nur auf dem WLAN-Stack, ohne Adresse (Radio im eigenen AP) – Test weiter offen.
- `mcp.log`: mcpfast in jedem Start geladen (rc=0), MCP_LOG in SD-76 absichtlich aus.
- Handy `debug.log`: 74 % der Zeilen sind VZE-Rohverkehr (`VZE  > STPX …`, 2895 Zeilen); **V** für den VZE-Teil:
  Rohzeilen nur im Debug-Modus.
- Handy zeigt „Radio: RC43-AA6M …“: das ist die feste Protokollkennung von `link.c` (`link_rc`), nicht die laufende
  Variante. **V (kosmetisch):** App-Log als „Link-Protokoll RC43“ beschriften.

## 4. Zuständigkeiten

| Befund | Art | Zuständig | Stand |
|---|---|---|---|
| F1 Tasten (Verzögerung, erster Inhalt verworfen) | F | App-Verbindung und Wertesync | 1.0.52 behebt Verzögerung; Löschen von open.txt beim Sitzungsstart vorgeschlagen |
| F2 aa=0 / Flash | F | App-Verbindung und Wertesync, Dongle (rd=) | behoben, gesammelt (1.0.52, Dongle-4) |
| F2 sechsfache READs, aa_battery | V | App-Verbindung und Wertesync | vorgeschlagen |
| F3 cmd-Rennen | F | App-Verbindung und Wertesync (aaapp) | vorgeschlagen |
| F4 Tempolimit-Flackern | F | dieser Thread | **behoben** ACP fd59e0f |
| F5 boot.sh | F | dieser Thread | **behoben** ACP fd59e0f |
| F6 aatouch H1 | F | Gesamte AA-Kette auf Latenz | verworfen, abt=0 (ACP 84b2f35) |
| F7 Fahrzeug-Tab | F | App-Verbindung (1.0.52) | behoben, gesammelt |
| F8 Dongle-Schalter trennt AA | V | Dongle-Image ausreizen | gemeldet |
| F9 LOHS | F | Hotspot per App | fester Hotspot gesammelt |
| F10 Export | V | Log-Export | gemeldet |
| 3.1 Doze widerlegt | B | Latenz-Thread, Dongle-Thread | gemeldet |
| 3.2 mcpfast v3 | B | Decoder-Latenz | gemeldet |
| 3.4 sysaudio | offen | Wunschliste | gemeldet |
| 1.1 Radiouhr | V | Backlog | offen |
