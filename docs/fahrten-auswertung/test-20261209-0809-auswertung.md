# Auswertung der Radio-Logs vom 2026-12-09 08:09 (SD-68, RC61, App 1.0.44)

Upload von Daniel `mib2-logs-20261209-080930.zip` (sha256 `9af89cc0…`, 110 Dateien). Logs ohne `pers-*` und
`btdts/` im privaten Repo `Mib2DelphiAppconnect60fpsmod/logs/test-20261209-0809/`, vollständig im Projektordner
`logs/test-20261209-0809/`. Auswertungsskripte: Abschnitt 8.

## 1. Was lief

| Start | Zeit | Paket | AA-Variante | Beleg |
|---|---|---|---|---|
| b8 | 06:56 | SD-64 | RC58-AA7C | boot.log `Paketstand: SD-64` |
| b9 | 07:54 | SD-68 (per App eingespielt, flash.log 07:54:32) | RC58 (alte Variante im RAM bis zum Neustart) | b9-start.txt |
| b10 | 07:55 | SD-68 | **RC61-AA7F** | Neustart nach INSTALL_HMI_EXT (reboot.log), b10-start.txt |
| b11 | 08:08 | SD-68 | RC61-AA7F | b11-start.txt |

App-Probelauf: Bestätigung bei Start 2 (flash.log 07:55:59), neue Version bleibt. HMI-Jar 595842 B installiert.
SD-67 (mcpfast) lief vorher nie: 09.12. 07:54 ist der erste mcpfast-Lauf am Radio.

## 2. Absturz AndroidAuto 08:01 (RC61) → Fix RC62-AA7G

`crash.log`: `#CRASH sig=0b code=2 ip=0101f5d4 addr=00000808 tid=16`, `lr=7817fc6c`, `r0=r1=0x808`.

- libc liegt bei 0x01000000 (Kopfzeile `libc=1000000`, crash.c leitet sie aus dem memset-GOT ab) → ip = libc+0x1f5d4.
- libautoreceiver bei 0x78100000 (radio.log/aa6.log `lib=78100000`). Rücksprungkette (Lib v62 disassembliert):
  lr 0x7fc6c `Mutex::lock` ← 0x7fc84 `Autolock::Autolock` ← 0x73ca0 `ChannelManager::queueOutgoing(int,bool,void*,unsigned,bool)`
  mit `this = 0` (Mutex bei this+0x808 = 0x808) ← 0x7f5f8 `MessageRouter::queueOutgoing(u8,void*,u32)`, das
  `[router+0x4fc]` lädt.
- `MessageRouter::shutdown` (0x7f464) ist genau `str 0, [r0, #0x4fc]`. Layout aus `GalReceiver::init` (0x77080):
  MessageRouter = GalReceiver+0, ChannelManager = GalReceiver+0x500, `MessageRouter::init(gal, gal+0x500)` speichert
  den Zeiger bei +0x4fc. `GalReceiver::shutdown` (0x7703c) ruft `ChannelManager::shutdown(gal+0x500)`.
- Stack enthält Text der radio.log-Zeile `V vw playing=1 khz=104700 -> muted=0 cur=104700` und `b len=16 khz=106700`.
- Zeitlinie (aa6.log/radio.log haben Prozess-Sekunden): 320,038 s `V vis=0 focus=1 video=0 why=D` (Sitzung zu Ende,
  Handy meldet um ~08:01 „Android Auto getrennt“), 345,348 s `V vw … khz=104700` (Senderwechsel am VW-Radio), danach
  keine `A type=801b`-Zeile mehr → Absturz beim Senden. watch.log 08:01:36: neue AndroidAuto-PID.
- Ursache: `radio_main` (eigener Thread, 500 ms) sendet bei VW-Zustandswechsel 0x801B, sobald `ep->open`; das
  Flag bleibt nach einem Abbau 1, weil `onChannelClosed` beim Shutdown nicht aufgerufen wird.

Fix **RC62-AA7G** (ACP `features/aa-rc/rc62-aa7g`, README-DE.md): `radio_cm()` liest `[router+0x4fc]` selbst und
ruft `ChannelManager::queueOutgoing` über den Lib-PLT-Stub 0x6c0a8 (GOT 0x11b64c → 0x73d90) mit diesem Zeiger;
ist er 0 (oder gehört der Endpunkt nicht zum aktuellen GalReceiver), wird nichts gesendet und einmal pro Sitzung
`D type=.. not sent: session ended` geloggt. Emulator: emu_radio 597 Prüfungen (9 neu), alle RC61-Regressionen grün,
GitHub-Actions-Prüfbau 48252391949 grün, Binary bitgleich sha256 `2911ec09…` (566860 B). Nicht am Radio getestet.

Gleiche Fehlerklasse geprüft: nav.c sendet aus dem eigenen Thread nur direkt nach dem Öffnen (open_pending), link.c
antwortet nur auf dem Empfangsthread; car/gps/media sind durch die Teardown-Regel aus RC44 abgesichert.

## 3. mcpfast (Decoder-Patch) wirkt: 6,7 → 3,5 ms pro Bild

profile.log, Sitzungen mit Bildern (dec = Decoderzeit je Bild am Radio):

| Sitzung | Firmware | Bilder | dec Mittel | dec Max (pro s) |
|---|---|---|---|---|
| 0–5 (07.12., 09.12. 06:56) | OEM | 18 728 | **6,72 ms** | 11–19 ms |
| 6 (09.12. 07:54, b9) | mcpfast | 418 | 3,88 ms | 146 ms (nur 1. Sekunde) |
| 7 (b10, RC61) | mcpfast | 4 639 | **3,47 ms** | 76 ms (nur 1. Sekunde) |
| 8 (b10 nach Neustart / b11) | mcpfast | 1 168 | **3,56 ms** | 75 ms (nur 1. Sekunde) |

Gewinn 3,2 ms pro Bild (−48 %), Schätzung aus der Evaluierung war 2,8–3,6 ms. Kein schwarzes Bild, kein Fehler.
Auffällig: das erste Bild jeder Sitzung (IDR, Sekunde 1) braucht 75–146 ms statt 7 ms; danach liegen 95 % der
Sekunden-Maxima unter 5 ms. Vermutlich Kaltstart von IVA-HD nach dem ConnectMCP-Neuladen; einmalig pro Sitzung,
offen (Backlog).

**Fehler in mcp.sh** (behoben): Nach dem erfolgreichen ConnectMCP-Lauf fehlt in mcp.log jede `Status:`-Zeile, und
der Logger-Kopf meldet `Firmware: OEM`. Einzige Anweisung zwischen Ausgabe und `state()` ist
`$(( ${t1:-0} - ${t0:-0} ))` mit `t=$(date +%s)`; das QNX-`date` kennt `%s` nicht, die Rechnung bricht die Funktion
ab → `load_fast` liefert ≠ 0 ohne Status. mcpfast war trotzdem geladen (Dekodierzeit oben). Fix: ksh `$SECONDS`.

**MCP-Logger**: `MCPUtility -log -get` ist eine Endlosschleife (research/video-codecs/mcp-logger.md) und schreibt
blockgepuffert; im Log stehen nur die ersten 2048 B (Kopf bis „Video encoder will be configured for max re“).
Die Zeilen „[Decoder] Avg/High ms“ bleiben im Puffer. Ohne pty/stdbuf auf dem Radio nicht lösbar; profile.log
liefert die Decodezeit ohnehin. Offen (Backlog, niedrige Priorität).

## 4. RC61 vkeep (VW-Menü ↔ AA) funktioniert, auch mit Rückwärtsgang

aa6.log b10-Sitzung: vier Wechsel ins VW-Menü und zurück, jedes Mal `K vkeep hide` → `K vkeep show` nach 3,5 /
5,7 / 10,7 / 17,4 s, **ohne** `P stop`/`P start` dazwischen (kein Video-Neuaufbau). Die Rückkehr zeigt sofort
`V vis=1 focus=1 video=1 why=F`, also 0 statt bisher median 0,39 s Neuaufbau. Der Wechsel 158,7 → 169,4 s ist der
**Rückwärtsgang**: rvcdyn-native.log 07:58:02 Fenster sichtbar, 07:58:12 unsichtbar (10 s), passt auf die Sekunde.
b11: Rückwärtsgang 08:09:53 erneut mit `K vkeep hide` (Logs danach abgezogen). Kein Timeout, kein `native`.

## 5. Touch-Latenz (H0 gemessen, H1 nicht wirksam)

Quellen: aatouch.log (HMI, ms Wanduhr) und tlat.log (AndroidAuto, µs monoton). Zuordnung über Aktion + Koordinate,
179 Paare, konstanter Versatz.

| Abschnitt | Median | p90 | Max | Bedeutung |
|---|---|---|---|---|
| G → P (DSI updateGesture2 → DSIAndroidAuto2.postTouchEvent, Java) | 1 ms | 3 ms | 29 ms | 817 Ereignisse, `q` |
| P → T (JDSI → AndroidAutoServices → SAL → AndroidAuto reportTouch) | 1 ms | 2 ms | 19 ms | relativ zum kleinsten Versatz |
| T → V, Strom vorher ruhig (gap−rt ≥ 25 ms), erste Bewegung | 75 ms | 133 ms | 136 ms | echte Antwort des Handys inkl. Dongle |
| T → V, alle | 11 ms | 71 ms | 136 ms | kleine Werte = Bild kam ohnehin (Animation) |

- Der radioseitige Anteil vom Eintreffen der Geste in der HMI bis zur Übergabe an die Lib liegt bei **≈ 2–4 ms**.
  Die Hebel H2 (Java-Abkürzung), H3 (nativer Pfad) und H4 (Thread-Priorität) bringen damit höchstens 1–3 ms und
  lohnen sich nicht. Der große Block ist Handy + Kodierung + WLAN/Dongle + USB (50–135 ms bis zum ersten
  geänderten Bild am Decodereingang), danach Decoder (jetzt 3,5 ms) und Anzeige.
- ABT liefert beim Wischen alle 20 ms eine Position (G-Feld `abt=20`, an Richtungswechseln 50) → 50 Hz Abtastung.
- **H1 nicht angewendet:** aatouch fragte 101..115 beim HMI-Start ab, es kam nur `A 109=255` (die eigene Maske der
  HMI), keine Antwort für 101–108 → keine `W`-Zeilen, abt=1 blieb wirkungslos. Fix in aatouch: neue Leseanfrage,
  wenn AA nach vorne kommt (max. 3×), Anwenden 1,5 s später, Antworten anderer Tastenfelder als `A kbd=..`.
  Ob der ABT 102/105 überhaupt beantwortet, zeigt erst der nächste Log.

## 6. WLAN automatisch (WLAN_AUTO) zum ersten Mal am Gerät bestätigt

App: „WLAN auto: Radio meldet Auftrag …: verbunden (res=0, AndroidShare_…)“ 07:56:04 und 08:09:37, „WLAN direkt
aktiv über Beacon“ 07:56:34 bzw. 08:10:17. wlan.log: Kick `aawlan: neues WLAN verbunden` 08:09:21, Adresse
10.222.89.221 erst im nächsten 30-s-Durchlauf 08:09:52. Fix wlan.sh: nach dem Kick bis 60 s alle 2 s prüfen
(Achtung: wlan.txt liefert ohne Adresse `ip=`, nicht leer). Davor scheiterten App-Verbindungen auf 7315 mit
Zeitüberschreitung; ob das nur an der späten Adresse lag, zeigt der nächste Log.

## 7. Sonstiges

- Sound (aasound v1): Lesepfad läuft, `snd get` alle ~10 s, `snd.ok=1` mit plausiblen Werten; kein Schreibbefehl
  im Log → Schreibpfad weiter ungetestet. Keine Exceptions.
- cpupin, btaudio (WBS aktiv=0, kein Anruf), wlanhold, rvcdyn, Starter, Menü: unauffällig.
- `aanav poll: FileNotFoundException nav.log` einmal kurz nach dem Start (Datei entsteht erst mit der Sitzung), harmlos.

## 8. Auswertung reproduzieren

- Touch-Paarung: `aatouch.log` P-Zeilen (a, x, y) gegen `tlat.log` T-Zeilen (a, x, y); Versatz = T_ms − P_ms,
  häufigster 100-ms-Behälter, Abstand zum Minimum = P→T-Laufzeit.
- profile.log: pro `# aa-profile`-Kopf eine Sitzung, Summe `dec` / Summe `n` je Sitzung.
