# aa-proxy-rs: Befund aus Daniels Export (02.12.2026)

Thread „aa-proxy-Hacks ins Radio übernehmen“. Auftrag: alle Hacks, die aa-proxy-rs
per MITM am AA-Strom macht, auf die Radio-Seite (AndroidAuto-RC, `aa.cfg`) holen,
damit der Dongle auf reines Durchreichen (Passthrough) gehen kann.

## Was geliefert wurde

`aa-proxy-rs-1795962690697.tar.gz` (Download aus dem Web-Interface des Dongles):

| Datei | Inhalt |
|---|---|
| `aa-proxy-rs.log` | Log von aa-proxy-rs, nur die ersten ~47 s nach dem Booten, endet vor dem AA-Sitzungsstart |
| `messages` | BusyBox-syslog (Kernel, bluetoothd, hostapd, dnsmasq, swupdate) |

**Keine `config.toml` enthalten.** Das Archiv ist das Log-Paket, nicht der Config-Export.
Die Datei selbst liegt nicht im Repo (sie enthält MAC-Adressen und WLAN-Zugangsdaten).

## Was die Logs belegen

| Befund | Logzeile (gekürzt) | Bedeutung |
|---|---|---|
| Hardware AAWireless 1 (RV1109, Kernel 4.19.111) | `host device: AAWireless 1` | wie bekannt (`aawireless-7.1.2-fps-research.md`) |
| Build (vermutlich offiziell, kein Fork) | `build: 20261030_150516, git: 96ceaac-br#740b7f4` | `br#` = Buildroot-Hash. companion_bt und reverse bridge stehen auch upstream (`src/companion_bt.rs`, `mitm.rs`), Korrektur 02.12. 11:56 MEZ |
| **MITM aus** | `running in passthrough mode (MITM disabled in config)` (2x) | Dongle verändert keine AA-Nachricht |
| Config-Pfad | `config loaded from file: /etc/aa-proxy-rs/config.toml` | diese Datei wird gebraucht |
| SDR-Overrides | `SDR UI overrides: enabled file=/etc/aa-proxy-rs/sdr-ui-overrides.toml autocreate=true` | Änderungen an der ServiceDiscoveryResponse; wirken nur mit MITM, also aktuell **ohne Wirkung** |
| companion_bt | RFCOMM-Profil „AA Proxy Companion Control“, UUID `3f0d2c8e-7e7e-4f38-8c98-6a7a4d94c001`, Kanal 23, HMAC-Auth; SPP-Fallback Kanal 24 | Steuerkanal Handy↔Dongle über BT (Companion-App) |
| companion reverse bridge | `WS remote=<Handy>:9998 local=127.0.0.1:80`, SWUPDATE `:9997 -> :8080`, HTTP `:9999 -> :80` | Handy erreicht Web-UI/WebSocket des Dongles auch ohne direkte IP-Verbindung |
| bt-wireless-proxy / car-wifi-mitm | `PHONE TCP accepted on MD listener; commit barrier seq=1` | Startlogik (trotz Name kein AA-MITM, das bleibt aus) |
| WLAN | AP 10.0.0.1, DHCP 10.0.0.2–20, Handy 10.0.0.7 | Zugangsdaten stehen im Log, hier bewusst nicht wiedergegeben |
| USB-Start | erster Versuch `No USB accessory session available (gadget setup failed)`, nach ~47 s `accessory gadget bound (vid=18d1, pid=2d00)` | erster AOA-Anlauf scheitert, zweiter klappt. Auswirkung auf die Startzeit am Radio noch offen (Log endet hier) |

## Folgerung: Abgleich „im Dongle“ ↔ „im Radio“

Weil MITM aus ist, war in Daniels letzter guter Konfiguration **kein** Dongle-Hack aktiv.
Alle Einstellungen, die man typischerweise per aa-proxy-rs-MITM setzt, kommen schon heute vom Radio:

| Typische aa-proxy-rs-MITM-Option | Im Radio (RC42-AA6L, `aa.cfg`) | Status |
|---|---|---|
| DPI-Override | `dpi=110` (RC8+) | drin |
| Developer-Mode / Kennung „Desktop Head Unit“ | `make/model/hu_make/hu_model` (RC4+) | drin |
| Video 60 fps / FPS-Cap | `fps=60` (RC17+) | drin |
| Auflösung | `resolution=800x480` (Panel kann nur 800x480) | drin, nicht erweiterbar |
| Video-Credits / Unacked frames | `credits=4` | drin |
| Ping-Timeout (Funkaussetzer des Dongles) | `ping_to=8000` (RC37) | drin |
| Fahrzeugname | `car_name=Golf` (RC37) | drin |
| Kraftstoffart (EV/fuel) | `fuel=3` Diesel (RC37) | drin; EV-Akku-Daten entfallen (Diesel) |
| Sensoren GPS/Kompass/Fahrzeug | `gps`, `gps_rate`, `gps_lead`, `compass`, `car` (RC38–RC41) | drin |
| Theme/Insets/UI | `ui`, `ui_theme`, `ui_hide`, `myou`, `ui_upd` (RC31, RC39) | drin |
| Audio (Ansagen 48 kHz) | `guid48=1` (RC31) | drin |
| Remove-Tap-Restriction / Video in Fahrt | nicht im Radio | **offen**: hängt an der Fahrzustands-Meldung (Driving Status) ans Handy; erst nach Lesen der config.toml entscheiden, ob Daniel das überhaupt nutzte |
| Senderate/Bitrate am Dongle | nicht relevant | Passthrough reicht die Videodaten 1:1 durch |

Ergebnis: **Für Passthrough muss nichts portiert werden, Daniel fährt bereits Passthrough.**
Ein RC43 nur für die Übernahme ist nicht nötig. Endgültig erst, wenn `config.toml` vorliegt
(dort könnten Optionen außerhalb von MITM stehen, z. B. Bluetooth/Telefonie).

## Auswirkung auf den App→Radio-Link (RC42 `link=1`, PR #74)

Der WASM-Hook `mib2link` braucht `mitm=true` (siehe `aa-link-app-radio.md`). Mit der
exportierten Config (MITM aus) kommt beim Radio nichts an, `aalink.log` bleibt leer.
Im Passthrough ist der AA-Strom Ende-zu-Ende TLS zwischen Handy und Radio; der Dongle
kann nichts einschleusen. Handy→Dongle ist offen (companion_bt, reverse bridge), es fehlt
Dongle→Radio. Bekannte Alternativen sind verworfen (PAN, RFCOMM, Radio-WLAN nur 2,4 GHz).

Korrektur durch den Thread „Tempolimit per Handy-App in die MFA“ (02.12., 10:41 MEZ),
statisch belegt in `libautoreceiver.so.1` (v62, `decodeFrame` byteidentisch zu v6):
TLS gilt im AA-Protokoll **je Frame** (Flag 0x08), der Frame-Kopf ist immer Klartext.
`ChannelManager::decodeFrame` (0x724b0) entschlüsselt nur bei gesetztem SslWrapper **und**
Flag 0x08 (`tst r2,#8` bei 0x726a0). `ChannelManager::checkFragment` (0x73bc0) lässt
unverschlüsselte Frames genau auf Kanal 0 zu (andere Kanäle -3). Ein Klartext-Frame
Kanal 0, Typ 0x4D32, Flags 0x03 erreicht also auch ohne MITM `six_route` → RC42 `link.c`,
**ohne Änderung am Radio**.

Am Dongle zerlegt aa-proxy-rs auch im Passthrough in ganze Frames; es fehlt ein kleiner
Dongle-Patch, der ein WebSocket-Ereignis als Klartext-Frame in die Sendeschlange Richtung HU
legt (nicht während eine mehrteilige Kanal-0-Nachricht offen ist). WASM-Hooks laufen im
Passthrough nicht, deshalb ein nativer Patch. Doku: `aa-link-app-radio.md` Abschnitte 6a/6a.1
(Branch `claude/project-thread-9u1xjz`, PR #74), Issue #75.

Entscheidung:
- **MITM darf dauerhaft aus**, sobald der Dongle-Patch gebaut und auf Daniels Build geflasht ist.
- Bis dahin `mitm=true` nur für den Link-Test (ohne dpi-/SDR-Overrides, nur als Träger des Hooks).
- Daniels Build (`96ceaac-br#740b7f4`) ist vermutlich ein offizieller upstream-Build; der Patch
  wird gegen upstream aa-proxy-rs `96ceaac` gebaut. Upstream main geprüft: im Passthrough sendet
  nichts Richtung HU (alle `hu_tx`-Stellen im MITM-Teil), also ohne MITM nur der Klartext-Patch
  (`aa-link-app-radio.md` Abschnitt 6a.2). Die companion reverse bridge (Handy → Dongle-Port 80) liefert den Weg
  Handy→Dongle bereits.
- USB-Composite-Gadget: verworfen (QNX-Treiber nötig, zu riskant).

## Von Daniel noch benötigt

1. `/etc/aa-proxy-rs/config.toml` (Web-Interface `http://10.0.0.1` → Einstellungen, oder per
   SSH: `cat /etc/aa-proxy-rs/config.toml`). Passwörter/WLAN-Schlüssel werden nie committet.
2. `/etc/aa-proxy-rs/sdr-ui-overrides.toml`.
3. Ein Log, das eine ganze AA-Sitzung umfasst.
4. Ob MITM schon einmal an war und ob es dabei Probleme gab (Ruckeln, Last).
5. (entfällt: Build ist vermutlich offizieller upstream-Stand `96ceaac`)

## Nachtrag 05.12.2026: Log-Bundle mit MITM (Frage „geht der Dongle-Modus mit MITM nicht mehr?“)

Bundle `aa-proxy-rs-1796484139248.tar.gz` (nicht im Repo, enthält MAC/WLAN-Daten). Seit 04.12.
läuft am Dongle der OPP950-DTB mit Undervolting (800 mV bei 1512 MHz).

| Befund | Logzeile (gekürzt) |
|---|---|
| Neuer Build 20261126_070847, git `41e245a-br#17b6ffb` | Startzeile |
| **MITM ist an** | `running in MITM mode (TLS backend: rustls)` |
| WASM-Hook geladen | `loaded wasm script: /data/wasm-hooks/mib2link-0.2.wasm`, `mib2link 0.2 loaded: ... ch 0 type 0x4d32/0x4d34, answers 0x4d33` |
| TLS zu beiden Seiten erfolgreich | `mitm/MD ... TLSv1_2 ... AES_128_GCM`, `mitm/HU ... TLSv1_2 ... AES_256_GCM` (15:08:05) |
| Alle 13 Radio-Dienste + Companion-Kanal 0x0e offen | `final SDR service ids: [1..14]` |
| Video läuft durchgehend 15:08–15:21 | `IDR cached on ch 0x01` alle 5–10 s; 15:13:30 neues CODEC_CONFIG = Video-Neustart (Fokuswechsel), **kein** zweiter TLS-Handshake, keine Trennung |
| Kein Kernel-Oops, kein Panic, kein Neustart | `messages`: nur WLAN-Neuverbindung beim Start (reason 8, normal) |
| Hook bekam **keine** Nachricht der App | kein `script_event`/`mib2link`-Eintrag nach dem Laden |
| MITM verändert die Dienstliste | `video_in_motion: stripped motion sensors from SDR, location_characterization=RAW_GPS_ONLY`; zusätzlicher vendor_extension_service 0x0e (aaproxy_companion) |

Folgerung: MITM funktioniert, die AA-Sitzung stand 13 min stabil. Kein Hinweis auf Zertifikats-,
WASM- oder Undervolting-Problem (Undervolting-Instabilität zeigte sich als Absturz/Neustart oder
TLS-Abbruch, beides fehlt). Zwei echte Punkte:
1. Die Option `video_in_motion` entfernt die Bewegungssensoren des Radios aus der Dienstliste und
   setzt RAW_GPS_ONLY. Das hebelt RC38/RC39 (`gps_rate`, `gps_lead`, `compass`) teilweise aus und
   ist ein Dongle-Hack, der die Radio-Werte überschreibt. Empfehlung: aus, wenn Video in Fahrt nicht
   gebraucht wird.
2. Die App AA-Fahrzeug hat den Hook in dieser Sitzung nicht erreicht (kein Ereignis im Log). Prüfen:
   App 0.7 offen und Link aktiv, Antwort „ok aa=1“ in der App, `aalink.log` auf der SD-Karte.

Umsetzung (05.12., Wunsch Daniel „Video in motion bitte konfigurierbar ins image einbauen“): RC54-AA6Y,
`release/rc54-aa6y/` (vim.c, Schlüssel `vim=0..3`, Standard 2). Ersetzt die Dongle-Option ohne Sensoren
zu streichen; GPS-Position, -Tempo und -Kurs bleiben bei vim=2 echt. Details in der README dort.

## Nachtrag 05.12.2026, 16:48: Backup „backup 8“ und Log 16:46 (Frage: WASM läuft mit der App nicht)

**Backup** (tar.gz trotz Endung .zip, Stand config.toml 29.11. 21:53, Hooks 02.12.): enthält config.toml,
sdr-ui-overrides.toml, Zertifikate/Schlüssel (hu/md/galroot, dropbear-Hostkey), BT-Kopplung. Nichts davon
ins Repo. Relevante Werte aus config.toml: `mitm = true`, `video_in_motion = true`,
`level_video_in_motion = "full"`, `remove_tap_restriction = true`, `disable_driving_status = true`,
`add_vendor_channel = true`, `sdr_ui_override_enabled = true`, `dpi = 0` (Radio-Wert), `developer_mode = false`,
`band = "5"`, `channel = 36`, `enable_companion_bt = true`, `wasm_hooks_dir = "/data/wasm-hooks"`.
sdr-ui-overrides.toml: zwei Profile (Google/Desktop Head Unit und Volkswagen/VW3700), Dichte 110, keine Insets.
Damit ist die Übernahme-Liste vollständig: video_in_motion → RC54 `vim=`; remove_tap_restriction und
disable_driving_status entsprechen vim≥1 (Fahrstatus 0 hebt auch die Tipp-/Tastatur-Sperren auf);
dpi/Kennung kommen schon aus aa.cfg. Offen bleibt nur add_vendor_channel (Companion-App-Kanal).

**Log 16:46** (Build 41e245a): MITM an, `video_in_motion` **weiterhin an** (SDR gestrippt), Hook mib2link 0.2 geladen.
**Kein einziger** `[ws] incoming ws message`-Eintrag. aa-proxy-rs schreibt diese INFO-Zeile für jede Textnachricht
auf `/ws` (web.rs, `handle_socket`, upstream main und 41e245a). Auch im Log 16:08 fehlt sie. Die App erreicht den
Websocket des Dongles also gar nicht; der Hook ist nicht die Ursache. Die reverse bridge des Dongles
(Dongle → Handy 10.0.0.7:9998/9999/9997 → Dongle 127.0.0.1:80) war von 0:16 bis 6:37 „Connection refused“, danach
belegt, vermutlich durch die aa-proxy-Companion-App.
Vermutete Ursache: Android Auto verbindet das Handy per `WifiNetworkSpecifier` mit dem Dongle-WLAN. Ein solches
Netz ist nur für die anfragende App (Gearhead) nutzbar, andere Apps sehen es nicht als Netzwerk und können ihren
Socket nicht daran binden. Genau deshalb hat aa-proxy-rs die reverse bridge (der Dongle verbindet sich zum Handy).
Fix-Richtung für AppConnect+ (gesammelt, nicht gebaut): Status der App prüfen („kein WLAN“ /
„kein Dongle im WLAN gefunden“), dann den Weg über die reverse bridge oder den Companion-Vendor-Kanal nutzen.

**Bestätigung (App-Thread, Handy-debug.log 05.12. 16:11, App 1.0.26):** „WLAN direkt: wlan.txt nicht lesbar:
kein Dongle im WLAN gefunden (aa-proxy-rs Webserver auf Port 80?)“, kein „kein WLAN“. Die App sieht also ein WLAN,
aber nicht das Dongle-Netz. Das passt zur Vermutung: Das Netz hat Gearhead per WifiNetworkSpecifier angefordert.

**APP-PUNKT für die nächste angeordnete App-Version (AppConnect+ ab 1.0.28, Branch `claude/project-thread-hqefem`):**
DongleLink über die reverse bridge von aa-proxy-rs. Die App öffnet einen TCP-Listener auf 0.0.0.0:9998. Der Dongle
verbindet sich nach dem AA-Start zu <Handy>:9998 und koppelt die Verbindung an seinen Port 80. Über diese Verbindung
spricht die App HTTP-Upgrade auf `/ws` und dann die bekannten `script_event`-Nachrichten. Konflikt: Die Companion-App
`com.github.deadknight.aaproxycompanion` hört auf denselben Ports, daher nur eine von beiden betreiben oder einen
Schalter vorsehen. Nachweis im Dongle-Log: Zeilen `[ws] incoming ws message`.

**APP-PUNKT 2: OSM-Tempolimit stabiler** (Daniel 05.12. 16:53 „Osm Stabilität verbessern!“, Screenshot App 1.0.28:
„OSM nicht erreichbar (kein Mobilfunk-Internet: overpass-api.de: IOException HTTP 502 nach 369 ms …“).
Befund aus dem APK 1.0.28 (Strings): Abfrage `[out:json][timeout:20];(way … (around:1200, …` gegen vier Server
(overpass-api.de, overpass.kumi.systems, overpass.private.coffee, maps.mail.ru), laut UI alle 5 s.
- HTTP 502 nach 369 ms heißt: Internet ist da, der Server lehnt ab (Überlast/Drosselung). Der Text „kein
  Mobilfunk-Internet“ ist dann falsch und verwirrt. 502/429/504 als „Server überlastet“ melden.
- Ursache der Instabilität: eine around:1200-Abfrage alle 5 s ist für die öffentlichen Overpass-Server zu viel
  (Rate-Limit pro IP, Slots). Fix: Kachel-Cache. Einmal eine Kachel (z. B. 4 x 4 km, Raster fest, nur `way[highway]`
  mit `maxspeed`, `out geom`) holen, lokal speichern (Datei, 7 Tage gültig) und die Position lokal gegen die Wege
  matchen (nächster Weg, Fahrtrichtung, `maxspeed:forward/backward`). Neu laden nur beim Verlassen der Kachel,
  die Nachbarkachel in Fahrtrichtung vorab.
- Bei Fehlern: Server rotieren (nächster Server sofort, defekter Server 60 s gesperrt), exponentielles Backoff
  5/10/20/40/60 s, letzten gültigen Wert halten (Alter anzeigen), nie „--“, solange die Kachel gilt.
- Optional: Kacheln entlang der Route im Heim-WLAN vorladen.

## Nachtrag 05.12.: Flashen über den Link bricht ab (brx=0)

Hook-Status aus der App: `ok aa=1 q=0 rx=7 tx=7 old=0 md=1126 hu=1125 bq=1 btx=8 ob=0 brx=0 blost=0`.
Geprüft gegen aa-proxy-rs 41e245a (`src/proxy.rs`, `src/mitm.rs`, `src/script_wasm.rs`) und mib2link 0.2:

1. **Weg App → Radio auf dem Dongle ist korrekt.** `proxy.rs` verdrahtet die zwei Proxy-Tasks über Kreuz:
   die MD-Task bekommt `hu_tx = tx_md`, und `tx_md` speist `rx_hu` der HU-Task. `host::send` aus einem
   `modify_packet` mit `proxy_type MobileDevice` landet also in der HU-Task. Dort läuft das Paket durch
   den normalen `rx.recv()`-Zweig (`pkt_modify_hook(HeadUnit, ToEndpoint)`, kein Drop für Kanal 0),
   dann `encrypt_payload()`: Flag 0x08 gesetzt → `conn.encrypt()` mit der HU-seitigen TLS-Sitzung,
   danach `transmit()`. Gleiche Queue wie alle anderen Pakete, also keine Reihenfolgeprobleme mit TLS.
   `from_wasm_packet()` übernimmt `payload` unverändert (Message-ID 0x4D34 steht genau einmal vorne).
   Flags 0x0b (ENCRYPTED|FIRST|LAST, ohne CONTROL) sind auf Kanal 0 richtig.
2. **Abfangen der Antwort ist ebenfalls korrekt aufgebaut.** Rahmen vom Radio kommen über `rxr`,
   werden mit `decrypt_payload()` entschlüsselt und erst danach an `pkt_modify_hook(HeadUnit, FromEndpoint)`
   → `run_wasm_hooks()` gegeben. Der Hook sieht 0x4D33 im Klartext. Eine Antwort ≤ 4006 Byte ist
   ein einzelner Rahmen mit FIRST|LAST.
3. Nebenbefund: `modify_packet` wird für jedes Paket zweimal gerufen (Quell-Task FromEndpoint und
   Ziel-Task ToEndpoint), der Hook kann die Richtung nicht unterscheiden. Für das Senden ist das egal
   (beide MD-Aufrufe senden Richtung Radio), es erklärt aber md≈hu.
4. **Damit liegt brx=0 sehr wahrscheinlich auf der Radioseite**: Das Radio hat 0x4D34 entweder nicht
   bekommen (`six_route` nicht eingehängt, weil `want_bye`/gal-Prüfung fehlschlug), nicht verarbeitet
   (`link=0` oder Image älter als RC43) oder nicht beantwortet (`s->qout` nur gesetzt, wenn `want_sdr`
   oder `want_bye`; `s->router` erst nach dem ersten `six_qout`). brx>0 ist im Auto nie belegt worden,
   auch der Text-Link 0x4D32 hat keine Bestätigung aus dem Auto (bisher nur Emulator).
5. Beweis aus `mods/log/aalink.log` auf der SD-Karte: `L #n` = Text kam an, `B op seq status len path`
   = Binäranfrage kam an und wurde beantwortet. Keine Zeile → Rahmen erreichen `six_route` nicht
   (dann aa6.log/six-Log auf `E hook` prüfen).

### Radioseite statisch geprüft (lib v6/v61/v62/v7)

- Offsets in allen vier Libs identisch: `Controller::sendByeByeRequest` 0x75460 Prolog e92d4070, Controller-vtable 0x116fb8
  (vptr 0x116fc0), Relocation 0x116fd4 → `Controller::routeMessage` 0x762a8 (= `SIX_CTL_ROUTE_SLOT` 7).
- Empfang: `ChannelManager::queueIncoming` 0x73e88 → Flag 0x04 → `handleChannelControl`, sonst `checkFragment`
  → `MessageRouter::routeMessage` 0x7f7ec → `extractType` → Objekt-vtable+0x14 (= `six_route`, wenn umgebogen). Vor
  `six_route` gibt es keinen Typfilter, 0x4D34 kommt also an.
- Bleiben nur Laufzeitbedingungen: six-Zustand vorhanden, `gal` != 0, `ctl[0]` == lib+0x116fc0. Nachweis über aa6.log
  `I lib=… hooks=X` (Bit 0x4 Wrapper, Bit 0x2 qout) bzw. `E hook not set, step 3/2`.
