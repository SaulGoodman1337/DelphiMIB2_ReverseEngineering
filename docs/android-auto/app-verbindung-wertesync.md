# AppConnect+: Verbindung stabil, Werte-Cache, Ausblenden, Tempolimit automatisch (App 1.0.52)

Stand 10.12.2026, Thread „App-Verbindung und Wertesync zuverlässig machen“. Code: ACP `app/android`
(Branch `app/verbindung-sync`, danach main). Status: gesammelt für App 1.0.52, **nicht gebaut, ungetestet**.

## 1. Daniels Rückmeldung (10.12. 08:54, erster Test Stock-Pixel, SD-76/RC64, Dongle-2)

1. Verbindungserkennung unzuverlässig, man muss den Refresh-Knopf drücken. 09:02: „Radio Connection instabil“,
   Startseite „Suche Radio …“ und „Dongle bereit, Android Auto läuft nicht über den Dongle“, obwohl AA im Auto lief.
2. Im Auto nicht verfügbare Optionen ausblenden, optional einblenden.
3. Werte beim Verbinden cachen, im Intervall im Hintergrund aktuell halten, nach dem Setzen im Hintergrund syncen.
4. Tempolimit soll immer automatisch laufen (Screenshot: Schalter an, Status „-- (aus)“, Knopf „Jetzt starten“).

## 2. Befunde

### 2.1 `aa=0` bei laufendem AA (Hauptursache „instabil“)

aa-proxy-rs Patch `0001-plain_link` (buildroot `external/package/aa-proxy-rs`), `status()`:

```rust
let live = match s.last_md { Some(t) if s.session && t.elapsed().as_millis() < LIVE_MS => 1, _ => 0 };  // LIVE_MS = 3000
```

`last_md` setzt nur `on_phone_frame` für **verschlüsselte Dienst-Frames (Kanal ≠ 0, letztes Fragment)**. Zeigt das
Radio das VW-Menü (Videofokus beim Radio, Handy stoppt das Video) und läuft kein Ton, schickt das Handy nur noch
Pings auf Kanal 0 → nach 3 s `aa=0`. Der Seitenkanal ist trotzdem offen: `take_injections()` verlangt nur
`session && ready && !ch0_open`, und `ws_request` weckt den HU-Task per `notify`, also gehen Anfragen auch ohne
Handy-Frame ans Radio. Die App (bis 1.0.51) setzte `tunnel = r.contains(" aa=1")` und ließ dann Werte, Befehle,
Tempolimit-Weg („Weg keiner“) und Flash fallen; jeder Datei-Request (Antwort enthält dieselbe Statuszeile) setzte
`lastAa` wieder auf false.

Fix `link/HookStatus.kt`: Tunnel offen, wenn `aa=1` **oder** das Radio in derselben Sitzung (`ss` gleich) in den
letzten 20 s geantwortet hat (`brx` oder `hu` gestiegen). Ist es länger als 8 s still und hat das Radio den
Klartextkanal in dieser Sitzung bestätigt (`pr=1`, beim WASM-Hook ohne `pl` immer), fragt die Statusfrage aktiv
`RadioFiles.info(2500)` (höchstens alle 10 s). Neue Sitzung (`ss` geändert) verwirft alte Antworten.
Nachtrag 10.12.: Der Dongle-Thread hat Patch 0010 für Dongle-4 vorgemerkt (buildroot f86f7cd): letztes Feld
`rd=1`, solange eine Sitzung läuft und bereit ist, und `pr` wird bei `session_end` auf 0 gesetzt. Die App wertet
`rd` aus, wenn es da ist (entscheidet dann allein, keine aktive Prüfung); fehlt es (Dongle-2/3), gilt die
brx/hu-Logik. Test `ConnSyncTest.dongleReadyField`.

### 2.2 Verbindungsschleife

- Statusfrage lief nur jeden 5. Takt **nach** `WlanAuto.tick` + `tryDirect`; der Netzscan dauert bis 10 s
  (Screenshot: „0 Treffer in 9677 ms“) → Statusfrage effektiv alle 15–20 s.
- Eine unerwartete Ausnahme in `run()` beendete die Coroutine (SupervisorJob), neu gestartet wurde sie nur bei einem
  CarConnection-Wechsel oder über den Refresh-Knopf.
- `command()` und `evaluate()` teilten sich den Monitor von `LinkManager`; ein Befehl (bis 6 s) blockierte die
  Erkennung (auch den Main-Thread beim CarConnection-Callback).
- Tote Sockets: Android beendet TCP-Sockets eingefrorener Apps; die erste Anfrage danach scheiterte, erst die nächste
  Statusfrage 5 s später verband neu.

Fix: eigene Schleife für WLAN direkt; Statusfrage 2 s ohne / 5 s mit Tunnel; try/catch je Durchlauf; eigenes
Befehlsschloss; `DongleLink.raw` wiederholt nach Fehler auf einer **wiederverwendeten** Verbindung einmal mit
frischer Verbindung, aber nur idempotente Anfragen (`RetryPolicy`: `?`, RadioFiles INFO/READ/LIST; nie `get`,
WRITE/OPENW/CLOSE/REMOVE/MKDIR, `key=value`). `wake()` bei App-Vordergrund (ProcessLifecycleOwner), WLAN
onAvailable/onLost, neuer Rückverbindung (ReverseBridge.onAccept), Bluetooth-ACL zum gelernten Radio. Android Auto
gilt zusätzlich als verbunden, wenn der Dongle sich in den letzten 90 s per Rückverbindung gemeldet hat oder der
Tunnel offen ist.

### 2.3 Tempolimit startete nicht

`LimitService.start` kam nur aus `FahrzeugService.onStart` (AA öffnet die App-Sitzung nur, wenn man die App in AA
antippt) oder aus `VzeAutoService` (nur mit MX+/VZE scharf). Die AA-Sitzung zu beenden stoppte den Dienst.
Fix `link/LimitAuto.kt`: Start bei AA verbunden (CarConnection/Rückverbindung), Nachprüfung alle 5 s, Stopp mit der
AA-Verbindung (außer VZE automatisch läuft). Start aus dem Hintergrund braucht Akku-Optimierung aus
(Ausnahme der FGS-Startsperre ab Android 12), GPS im Hintergrund Standort „Immer erlauben“; die Startseite zeigt
dafür Knöpfe, „Jetzt starten“ entfällt. Nachtrag 10.12. 09:22 (Daniel): `ui/LimitPrereq.kt` prüft Standort genau,
„Immer erlauben“ (ACCESS_BACKGROUND_LOCATION), Akku-Optimierung, Benachrichtigungen (API 33+) und zeigt fehlende
Punkte als Hinweis oben auf der Startseite; Knöpfe: Laufzeitdialog, Hintergrund-Standort über die Laufzeitanfrage
(Android 11+ öffnet damit die Standort-Seite der App, Rückfall App-Details), ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
Benachrichtigungen per Dialog bzw. ACTION_APP_NOTIFICATION_SETTINGS. Neu geprüft bei ON_RESUME und alle 2 s.

### 2.4 Fahrzeug-Tab „Warte auf Werte … aasetup nötig“ trotz SD-76

`aasetup.Component.command("get")` antwortet `OK`, **bevor** geprüft wird, ob die Komponente läuft (`touch()` +
`return "OK"`); aaapp meldet „aasetup fehlt im HMI-Jar“ nur, wenn die Klasse fehlt. Läuft aasetup nicht (Jar ohne
aasetup-Thread, `HMI_OFF_aasetup.Component`, `on=0`), entsteht nie `setup.txt`. Die App sagt das jetzt aus der
Kombination „get OK + setup.txt fehlt“. Vorschlag HMI-Thread: `get` erst nach `running`/`on` beantworten.

## 3. Werte-Cache und Abgleich

- `DataHub`: Präfixe `snd.`, `cs.`, `rad.` veralten nicht (Zustände), `fresh()` = in den letzten 10 s gelesen.
  Persistenz `files/radio_cache.txt` (`schlüssel<TAB>zeit<TAB>text`, höchstens alle 5 s geschrieben), geladen in
  `App.onCreate`. Eine komplett gelesene Datei ersetzt ihr Präfix (`replacePrefix`), entfallene Punkte verschwinden.
- `LinkManager.syncAll`: beim Tunnel-Aufbau, alle 60 s und per Knopf `snd get`, `car get`, `rad get` (wecken die
  Komponenten, die ihre Datei nur 30 s nach einer Anfrage schreiben), 1,3 s warten, alle Wertedateien lesen.
  Komponenten mit „fehlt im HMI-Jar“ nur beim nächsten Verbinden erneut.
- `syncAfterWrite`: nach jedem Sound-/Fahrzeug-/Radio-Befehl die Datei nach 1,5 s und 4,5 s nachlesen.
- Bedienbar, sobald Tunnel steht und ein Stand bekannt ist; Statuszeile „Stand von vor x min“.

## 4. Ausblenden

Fahrzeug: vorhanden = `cs.<key>.a` gemeldet (aasetup `functionExistent`). Sound: vorhanden = `snd.<key>` gemeldet
(aasound schreibt nur bekannte Datapool-Werte). Ohne bekannten Stand alles zeigen. Schalter
`Prefs.showUnavailable` („Im Auto nicht vorhandene Optionen zeigen“, Standard aus) gilt für Handy-Tabs und AA-Seiten.
Ersetzt Daniels Vorgabe vom 10.12. 00:03 („nicht vorhandene Punkte sichtbar, gesperrt“) für nicht vorhandene Punkte;
vorübergehend nicht verfügbare (`.a=0`, z. B. Zündung aus) bleiben sichtbar und gesperrt.

## 4a. Umsetzung der Log-Auswertung 10.12. 09:06 (fahrten-auswertung/test-20261210-0906-auswertung.md)

- F1 erste Tasten-Anfrage: `LinkManager.checkOpen` vergleicht beim ersten Lesen nach dem Verbinden den Zeitstempel
  in open.txt mit der Radio-Uhr (aaapp v8 schreibt `ms=` in values.txt, gleiche JVM-Uhr wie aakeys) und führt
  Anfragen bis 15 s Alter aus (`SoundModel.openFresh`). Ohne `ms` (altes Jar) wie bisher verworfen.
- F2 `RadioFiles.readTo`: Fenster startet mit 1 READ, erst nach voller erster Antwort (4000 B) READ_WINDOW=6.
- aa_battery: Stock-AA schickt kein BatteryStatus; App schreibt `ram=aa_battery|<p> 0 <krit>` (link.c RC43+) bei
  Änderung bzw. alle 5 min (`link/PhoneBattery.kt`), liest die Datei nicht mehr.
- F3 aaapp v8: cmd.txt nur mit vollständiger Zeile (endet mit `\n`), sonst nach 5 s verwerfen.
- Anzeige „Radio: RC43-AA6M“ → „Link-Protokoll“.
- Dauerabfrage open.txt/play.txt (Nachtrag, Daniel 10.12. 11:27 „weniger unnötige Dateizugriffe“): vorher je ein
  `readText` pro Sekunde auf beide Dateien, meist ENOENT (mit altem readTo je 6 READs = bis 43 200 Anfragen/h).
  Jetzt ein `RadioFiles.list("ram/aaapp")` pro Sekunde (OP_LIST, link.c `case 7` setzt `quiet = 1`, also auch keine
  aalink.log-Zeile), `checkOpen(names)` und `MfaBridge.play(..., names)` lesen nur, wenn der Name in der Liste steht.
  LIST-Fehler (ausser ENOENT) → `null` → direktes Lesen wie bisher. Rund 3600 Anfragen/h.
- Vorschlag „open.txt beim AA-Start radio-seitig löschen (aakeys)“ nicht umgesetzt: der Zeitstempelvergleich (F1)
  löst dasselbe ohne Änderung an aakeys und auch dann, wenn die App erst nach dem AA-Start verbindet.

## 5. Tests

- JVM `ConnSyncTest` (6): HookStatus-Parser, stille Sitzung bleibt offen, neue Sitzung, RetryPolicy, CacheFile,
  SetupModel.visible. Lokal grün; `hosttest/run.sh` grün (ReverseBridge, RadioFiles geändert).
- Prüfplan Gerät: AA verbinden, App nicht öffnen → Tempolimit läuft (Benachrichtigung, Kombi-Schild); VW-Menü
  zeigen, kein Ton → Startseite bleibt „Tunnel aktiv (Android Auto gerade still …)“; App 10 min im Hintergrund,
  öffnen → in ≤ 2 s verbunden ohne Knopf; Fahrzeug-/Sound-Tab sofort mit Werten; Regler bewegen → ✓ übernommen.
  debug.log: Zeilen „Verbindung:“, „Tunnel: alte Verbindung tot“, „Werte-Abgleich“, „Tempolimit: automatischer Start“.
