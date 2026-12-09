# aa-proxy-rs: abspecken, Einstellungen in AppConnect+, weitere Latenzhebel (Evaluierung)

Stand 08.12.2026. Nur Evaluierung: nichts gebaut, nichts geflasht, keine Einstellung am Dongle geändert.

Grundlage:

- aa-proxy-rs Upstream-Commit `35a266dd` (Pin in `SaulGoodman1337/buildroot`, `external/package/aa-proxy-rs/aa-proxy-rs.mk`)
  plus Patch `0001-plain_link-*.patch`.
- Image-Artefakt `aaw1-cs317-swu` aus buildroot-Lauf 47852096098 (main 60f3262, 1512 MHz/800 mV, plain_link).
  Daraus mit `debugfs` gelesen: `/usr/bin/*`, `/etc/init.d/*`, Standard-`config.toml`.
- Vorhandene Messungen: `docs/hardware/aa-proxy-cs317/cs317-takt-20261204.txt` (Last, hostapd.conf),
  `cs317-live-fdt-20261203.dts` (SDIO), `jitter-20261204-vorher.md` (lateness p90 46 / p99 91 ms).
- Dongle-Konfiguration laut Projektstand: `mitm=false`, `plain_link=true`, 5 GHz Kanal 36, Radio-`link=1`.

Kurzfassung:

1. **Abspecken:** Ja, aber als Patch-Serie im buildroot-Fork (wie `plain_link`), nicht als harter Fork. Im
   Passthrough läuft ohnehin nur ein kleiner Teil des Codes. Abspecken bringt Flash/RAM/Startzeit, aber
   **keine** messbare Videolatenz. Sofort möglich ohne Quelländerung: WASM und OpenSSL per Cargo-Feature
   abschalten, `aa-proxy-wican` und `aa-proxy-obd` aus dem Image nehmen.
2. **Einstellungen in der App:** Ja, ohne Dongle-Patch über die schon vorhandene Rückwärtsbrücke **Port 9999**
   (Dongle verbindet sich zu Handy:9999 und leitet auf 127.0.0.1:80, die HTTP-API). Die JSON-API existiert
   (`GET /config`, `GET /config-data`, `POST /config-entry`, `POST /restart`, `GET /download`). Für Zugriff
   ohne laufende AA-Sitzung später zusätzlich der Companion-BT-Kanal (RFCOMM, REST-Tunnel).
3. **Latenz:** Der größte offene Hebel ist die **WLAN-Kanalbreite**. Das CS317-Template für hostapd setzt weder
   `ht_capab` noch `vht_oper_chwidth`, also läuft der AP auf Kanal 36 mit **20 MHz** (1x1, max. 86,7 Mbit/s
   PHY). 80 MHz + Short GI vervierfacht die PHY-Rate und verkürzt I-Frame-Schübe entsprechend. Zweiter Hebel:
   USB-Transfergröße zum Radio (`usb_gadget_write_transfer_bytes`, Standard 512 B je Transfer). Der in
   `touch-latenz-aa.md` als H5 geplante `IP_TOS` EF ist **wirkungslos** (Begründung in Abschnitt 3.4).

---

## 1. Abspecken: was wir nutzen, was raus kann

### 1.1 Was im Passthrough tatsächlich läuft

`mitm.rs::proxy()` prüft `passthrough = !cfg.mitm || cfg.runtime_mitm_failed` und läuft dann nur durch eine
`select!`-Schleife: Frame vom Lese-Task holen, optional Protokollversion überschreiben, an das andere Gerät
schreiben. Kein TLS, kein Protobuf, keine Dienstliste. Alles, was AA-Inhalte verändert (dpi, Overlays,
Displays, Album-Art, Sensoren, video_in_motion, Tap-Restriction, WASM-Hooks), läuft **nur mit MITM** und ist bei
uns tot. Unsere AA-Hacks kommen aus dem Radio (`aa.cfg`, RC-Blob), siehe `aa-proxy-export-befund.md`.

Datenpfad Handy → Radio im Passthrough (`proxy.rs::io_loop`, `mitm.rs`):

```
TCP-Socket Handy ──read 16 KiB──> endpoint_reader (VecDeque, Frames schneiden)
   ──mpsc(10)──> proxy(MD) ──mpsc(10)──> proxy(HU) ──Packet::transmit──> FfsWrite (FunctionFS/AIO, DWC3) ──> Radio
```

### 1.2 Inventar (Module von `35a266dd`, 52 917 Zeilen Rust)

| Bereich | Module (Zeilen) | Nutzen wir? | Begründung |
|---|---|---|---|
| Kern: Start, Konfig, Schleife | `main.rs` (1837), `config.rs` (1752), `config_types.rs`, `proxy.rs` (1255), `io_tokio.rs`, `crash.rs`, `device_info.rs`, `led.rs`, `button.rs` | **ja** | TCP-Server für das Handy, Rückwärtsbrücken 9997/9998/9999, Watchdog |
| Passthrough + Framing | Teil von `mitm.rs` (Packet, `endpoint_reader`, Passthrough-Zweig, ~600 von 5175 Zeilen) | **ja** | eigentlicher Datenpfad |
| USB zum Radio | `usb_functionfs.rs` (944), `ffs_io.rs`, `mtp/` | **ja** | AOA-Gadget per FunctionFS; MTP nur im `legacy`-Vorlauf (Standard `legacy=true`) |
| Bluetooth-Start (Wireless-AA) | `bluetooth.rs` (8241), `bt_helper.rs` | **teilweise** | RFCOMM-Handshake mit dem Handy (WLAN-Daten) nötig; der große Rest von `bluetooth.rs` ist `bt_wireless_proxy` (Dongle als Proxy vor einem kabellosen Auto-Radio) = ungenutzt |
| Web-UI + JSON-API + /ws | `web.rs` (3131), `static/` | **ja** | Einstellungen, `/ws` für App und `plain_link` |
| plain_link | `plain_link.rs` (Patch 0001) | **ja** | App ↔ Radio ohne MITM |
| Companion | `companion_bt.rs` (862), `companion_http.rs`, `companion_protocol.rs` | optional | Kandidat für App-Zugriff ohne AA-Sitzung (Abschnitt 2.3) |
| TLS/MITM | `ssl*.rs`, MITM-Teil von `mitm.rs`, `mitm_prettyprint.rs` (1347), `packet_fragment.rs` | **nein** | nur bei `mitm=true` |
| Video/Overlay | `overlay.rs` (5489), `overlay_vars.rs`, `overlay_data_api.rs`, `display.rs` (1184), `inject_displays.rs`, `v4l2_m2m.rs` (1875), `cvi*.rs`, `map_album_art*.rs`, `album_art_inject.rs` (1283), `media_tap.rs` (1112), `mpegts.rs`, `sdr_ui*.rs` (1278+), `sdr_snapshot.rs` | **nein** | alles MITM; zieht die Crates `rusty_h264` (Encoder mit asm), `rust_h264`, `fontdue`, `png` immer mit |
| WASM | `script_wasm.rs` (950), `wasm_config.rs`, `wasm_hooks_web.rs` | **nein** | Hooks laufen nur mit MITM; `mib2link` ist durch `plain_link` ersetzt; zieht `wasmtime` + `cranelift` |
| BT-Audio/HFP | `bt_sco.rs` (1462), `bt_sco_echo.rs`, `bt_sco_media_bridge.rs` (1142), `hfp_guard.rs`, `bt_real_hu_passthrough.rs` | **nein** | Telefonie läuft über Radio-HFP; `bt_sco` zurückgestellt (BACKLOG) |
| EV/Fahrzeugdaten | `ev.rs`, `vendor_ext.rs` (946), `hu_input.rs` | **nein** | MITM-Injektionen; VZE läuft über App + MX+ |
| Kabel-Handy | `aoa.rs`, `usb_stream.rs` | **nein** | Handy kommt per WLAN |
| io_uring | `io_uring.rs` | **nein** | im CS317-Build ohnehin aus (`BR2_PACKAGE_AA_PROXY_RS_IO_URING=n`) |

Gemessen im Image 60f3262:

| Datei | Größe |
|---|---|
| `/usr/bin/aa-proxy-rs` | **32,3 MB** (gestrippt; `.text` 27,1 MB, `.rodata` 2,9 MB) |
| `/usr/bin/aa-proxy-obd` | 5,5 MB (EV-OBD-Daemon, nur über `ev_battery_logger` gestartet) |
| `/usr/bin/aa-proxy-wican` | 4,6 MB (WiCAN-Client für EV-Daten, nicht zu verwechseln mit Daniels WiCAN-PRO-Firmware) |

Laufzeit (cs317-takt-20261204): `aa-proxy-rs` VSZ 73,6 MB = 32 % des RAM (~230 MB nutzbar), CPU unter AA
≤ 15 % bei damals 600 MHz. Der Build-Typ ist `armv7-unknown-linux-gnueabihf` (glibc). In `aa-proxy-rs.mk`
greift damit der Zweig `--no-default-features --features wasm-scripting,openssl-backend`: **WASM ist im
CS317-Binary drin**. In den Strings des Binaries kommen `wasmtime` 151-mal und `cranelift` 64-mal vor,
also sind beide eingelinkt.

### 1.3 Was Abspecken bringt und was nicht

- **Videolatenz: nichts Messbares.** Je 16-KiB-Fragment kopiert der Passthrough etwa viermal
  (VecDeque → Vec, `drain` des Headers, `payload.clone()` in `transmit`, `CopyToBytes` im FFS-Sink). Bei rund
  1 GB/s memcpy auf dem A7 sind das grob 50–60 µs je Fragment, dazu zwei mpsc-Übergaben im Bereich
  einiger 10 µs. Gegen lateness p90 46 ms ist das unter 1 %. Ein Umbau des heißen Pfads lohnt sich nicht.
- **Was es bringt:** kleineres Image (schnelleres Einspielen per swupdate), weniger RSS und Seitenfehler beim
  Start, kleinere Angriffsfläche, weniger Hintergrund-Tasks. Wie viel Startzeit es spart, ist **nicht gemessen**.
  Schätzung: unter 1 s (Demand Paging lädt nur benutzte Seiten). Messbar über die Zeitstempel im
  aa-proxy-Log (Start bis „BT ready“).

### 1.4 Empfohlener Weg (Stufen)

| Stufe | Änderung | Aufwand | Risiko |
|---|---|---|---|
| A1 | `aa-proxy-rs.mk`: für `aaw1-cs317` ohne `wasm-scripting` und ohne `openssl-backend` bauen (der Patch `plain_link` ist laut Commit mit `--no-default-features` getestet) | 3 Zeilen buildroot | gering; MITM fiele nur auf rustls zurück, und MITM ist aus |
| A2 | `aaw1-cs317_defconfig`: `BR2_PACKAGE_AA_PROXY_WICAN=n`, `BR2_PACKAGE_AA_PROXY_OBD=n` | 2 Zeilen | keins (beide werden nur über Konfig gestartet) |
| A3 | Patch `0002-lite`: neues Cargo-Feature `media` (Standard an, Upstream-verträglich) sperrt `overlay`, `display`, `map_album_art*`, `album_art_inject`, `media_tap`, `mpegts`, `v4l2_m2m`, `sdr_ui*` samt Crates `rusty_h264`, `rust_h264`, `fontdue`, `png` aus; CS317 baut ohne | mittel (cfg-Gates in `main.rs`, `web.rs`, `mitm.rs`) | mittel; bei jedem Upstream-Update nachziehen |
| A4 | Harter Fork „aa-proxy-lite“ (Module löschen) | hoch | hoch; Upstream bewegt sich schnell, wir verlieren Fixes |

Empfehlung: A1 + A2 sofort beim nächsten Dongle-Bau, A3 nur, wenn A1 die Größe nicht ausreichend senkt.
A4 nicht. Vor A1 einen Messlauf in Actions, der die Binärgröße vorher/nachher ausgibt.

---

## 2. aa-proxy-Einstellungen in AppConnect+

### 2.1 Was der Dongle schon anbietet (ohne Patch)

HTTP-API in `web.rs` auf `0.0.0.0:80` (Standard `webserver`):

| Route | Zweck für die App |
|---|---|
| `GET /config` | alle 209 Felder von `AppConfig` als JSON |
| `GET /config-data` | dieselben Werte **mit Schema** aus `static/config.json` (Gruppe, Typ, Beschreibung, erlaubte Werte, `advanced`) → generische Einstellungsseite ohne Hartkodierung |
| `POST /config-entry` `{"key":…, "value":…}` | ein Feld setzen; schreibt `/etc/aa-proxy-rs/config.toml` (liegt im Overlay auf `/data`) und lädt die Konfig neu |
| `POST /config` | ganze Konfig setzen (nicht nutzen, zu grob) |
| `POST /restart` | `Action::Reconnect` (AA neu verbinden, nötig z. B. für `plain_link`, WLAN) |
| `POST /reboot` | Dongle neu starten |
| `GET /version` | Build-Info |
| `GET /download` | Log-Paket → in der App speichern/teilen (heute nur per SSH) |
| `GET /speed`, `/battery-status`, `/bt/devices` | Status |

Rückwärtsbrücken (`proxy.rs`, nur während einer AA-Sitzung, nur zum Handy, das gerade per TCP verbunden ist):

| Handy-Port | Ziel am Dongle | Heute in der App |
|---|---|---|
| 9998 | 127.0.0.1:80, gedacht für WebSocket | **ja**: `ReverseBridge.java`, `/ws` für Tunnel/plain_link |
| 9999 | 127.0.0.1:80, gedacht für HTTP | nein |
| 9997 | 127.0.0.1:8080 (swupdate-Webserver) | nein |

`tcp_bridge` hält je Port **genau eine** Verbindung und baut nach deren Ende sofort die nächste auf. Darum
kann der WebSocket auf 9998 nicht gleichzeitig HTTP tragen. 9999 ist genau dafür da.

### 2.2 Empfehlung: HTTP über 9999 (Stufe B1, nur App)

- `ReverseBridge` für mehrere Ports instanziieren (9998 wie bisher, zusätzlich 9999). Gleicher Konflikt wie
  heute: Die aa-proxy-Companion-App belegt dieselben Ports und muss beendet sein.
- `DongleApi.kt`: kleiner HTTP/1.1-Client direkt auf dem gebrückten Socket (Keep-Alive, `Content-Length`
  und `chunked` lesen). OkHttp passt nicht, weil der Socket vom Dongle kommt und nicht von uns aufgebaut wird.
- Seite „Dongle“ unter Werkzeuge:
  - Status: Version, Takt/Governor (über Log oder neuer Status-Endpunkt, siehe 2.4), Verbindungsweg.
  - Einstellungen generisch aus `/config-data`, aber nur eine **Freigabeliste** editierbar:
    `plain_link`, `plain_link_topic`, `mitm`, `usb_gadget_write_transfer_bytes`, `quick_reconnect`,
    `timeout_secs`, `stats_interval`, `debug`, `enable_ssh`, `band`, `channel`, `country_code`, `ssid`,
    `wpa_passphrase` (plus die neuen Schlüssel aus Abschnitt 3). Felder, die nur mit MITM wirken (`dpi`,
    `video_in_motion`, `developer_mode`, Overlays …), werden ausgegraut und so beschriftet.
  - Nach Änderung: Hinweis „gilt nach AA-Neuverbindung“ und Knopf „AA neu verbinden“ (`POST /restart`).
  - WLAN-Felder (`band`, `channel`, `ssid`, `wpa_passphrase`, `country_code`) nur mit Bestätigung. Ein falscher
    Wert macht den Dongle für das Handy unerreichbar; dann hilft nur SSH oder ein Werksreset.
  - „Dongle-Logs holen“ (`GET /download`) → Datei in der App, teilbar.
- Aufwand: etwa 300 Zeilen + Hosttest mit einem Fake-Server (wie `ReverseBridgeTest`).
- Grenze: Die App erreicht den Dongle **nur während AA läuft**, weil die Brücken erst mit der TCP-Verbindung
  des Handys starten.

### 2.3 Ohne AA-Sitzung: Companion-BT (Stufe B2, optional)

`companion_bt.rs` registriert RFCOMM-Kanal 23 (UUID `3f0d2c8e-7e7e-4f38-8c98-6a7a4d94c001`, Standard
`enable_companion_bt=true`) mit 10-Byte-Rahmen. `COMPANION_OP_REST_CALL(_SYNC)` tunnelt beliebige
HTTP-Anfragen an dieselbe Web-API. Die Authentisierung läuft per HMAC-SHA256 über eine Server-Nonce
(`companion_bt_auth_required=true`). Ist noch kein Token gesetzt, darf der erste Client es setzen
(`COMPANION_OP_AUTH_SET_TOKEN`). Hat die offizielle Companion-App schon eins gesetzt, muss Daniel es in der App
eintragen oder per Web-UI zurücksetzen.

Nutzen: Einstellungen und Rettung (falsche WLAN-Werte zurückstellen), auch wenn AA nicht verbindet. Kosten:
BT-Berechtigung `BLUETOOTH_CONNECT`, RFCOMM-Socket, eigenes Rahmenprotokoll. Aufwand etwa 400 Zeilen. Sinnvoll
erst nach B1.

### 2.4 Bewusst nicht

- **plain_link/`/ws` für Einstellungen erweitern:** doppelt zur HTTP-API und würde den Seitenkanal zum Radio
  mit Dongle-Themen vermischen.
- **Dongle-Firmware aus der App flashen (9997 → swupdate):** technisch möglich (A/B mit `upgrade_available`
  und Bootcount), aber ein Flash über WLAN mitten in einer AA-Sitzung ist riskant. Nur auf ausdrücklichen
  Wunsch, und dann mit Releases aus dem buildroot-Workflow.
- Optionaler kleiner Fork-Patch für B1: `GET /status` mit `scaling_cur_freq`, Governor, Temperatur,
  `iw station dump` (Bitrate, Retries). Damit sieht die App die Werte aus Abschnitt 3 live.

---

## 3. Weitere Performance- und Latenzhebel auf dem Dongle

Bereits umgesetzt: MITM aus, 5 GHz, 1512 MHz/800 mV mit Governor performance, `TCP_NODELAY` auf beiden
Handy-Sockets und **`SO_PRIORITY 5` (WMM AC_VI) auf dem Handy-Socket** (`proxy.rs::set_phone_socket_priority`,
in `35a266dd` schon drin).

### 3.1 Hebel W1: WLAN-Kanalbreite 20 → 80 MHz (groß, nur Konfig)

Befund: `external/board/aaw1-cs317/rootfs_overlay/etc/hostapd.conf.in` enthält `ieee80211n=1`,
`ieee80211ac=1`, `channel=36`, aber kein `ht_capab`, kein `vht_capab`, kein `vht_oper_chwidth`. Die von
Daniel ausgelesene `/var/run/hostapd.conf` (cs317-takt-20261204.txt) hat dieselben Zeilen. Ohne `[HT40+]` in
`ht_capab` arbeitet hostapd mit 20 MHz. `vht_oper_chwidth` ist dann 0 („20/40 laut HT“), also bleibt es bei
20 MHz.

Folge bei 1x1 (AP6255 = BCM43455): 20 MHz VHT MCS8 = 86,7 Mbit/s PHY (mit SGI), praktisch etwa 50 Mbit/s TCP.
80 MHz MCS9 = 433 Mbit/s PHY, praktisch etwa 200–250 Mbit/s. Ein I-Frame von 60–100 KB braucht damit auf
der Luft grob 10–16 ms statt 2–4 ms. Wiederholungen werden entsprechend kürzer. Genau solche Schübe tauchen
in p99 (91 ms) auf. Die Zahlen sind Rechenwerte, nicht gemessen.

Vorschlag für Kanal 36 (36–48, keine DFS-Kanäle, in DE und US erlaubt):

```
ht_capab=[HT40+][SHORT-GI-20][SHORT-GI-40]
vht_capab=[SHORT-GI-80]
vht_oper_chwidth=1
vht_oper_centr_freq_seg0_idx=42
dtim_period=1
```

`dtim_period=1` (Standard 2) verkürzt die Pufferzeit für Rahmen an das Handy, falls es kurz in den Powersave
geht (Touch-Ereignisse, TCP-ACKs). Das ist ein kleiner Zusatz.

Test ohne Image-Bau: `/etc` liegt als OverlayFS auf `/data` (`/etc/overlay_init`). Daniel kann
`/etc/hostapd.conf.in` per SSH ändern. aa-proxy erzeugt daraus beim Start `/var/run/hostapd.conf`
(`main.rs`, `HOSTAPD_CONF_IN`). Zurück geht es, indem die Datei in der Overlay-Oberschicht gelöscht wird.
Prüfen mit `iw dev wlan0 info` (Zeile `width:`) und `iw dev wlan0 station dump` (tx/rx bitrate, retries)
während AA läuft.

Ins Image gehört es als Fork-Patch `0003-hostapd-width`: neue Konfigschlüssel `wifi_channel_width`
(20/40/80, Standard 20 = Upstream-Verhalten) und `dtim_period`. Der Patch füllt die Platzhalter
`{{HT_CAPAB}}`, `{{VHT_CHWIDTH}}` und `{{VHT_SEG0}}` aus dem Kanal (36→42, 149→155 …). So passt die
Mittenfrequenz auch nach einem Kanalwechsel aus der App. Ein festes 80-MHz-Template wäre falsch, sobald
jemand den Kanal ändert. Offene Prüfung: ob der dhd-Treiber das 80-MHz-chanspec von cfg80211 im AP-Modus
übernimmt. Bei Rockchip-bcmdhd ist das üblich, am Gerät ist es aber noch nicht bestätigt.

### 3.2 Hebel U1: USB-Transfergröße zum Radio (mittel, nur Konfig)

`ffs_io.rs`: `usb_gadget_write_transfer_bytes = 0` (Standard, auch im Image) heißt, dass jeder
AIO-Transfer ein Max-Packet von 512 B ist. Ein 16-KiB-Videofragment braucht damit 32 AIO-Submits und 32
UDC-Interrupts (DWC3), danach `flush_async`. Läuft die AIO-Queue zwischendurch leer, sendet das Gadget NAKs,
und der Host (MIB2) fragt erst im nächsten Microframe (125 µs) wieder an. Mit `16384` geht ein Fragment als
ein Transfer raus. Die Option ist upstream ausdrücklich als „testen, nicht jede UDC verträgt es“ markiert.

Test: Wert per Web-UI (später App) auf `16384` setzen, AA neu verbinden, eine Fahrt mit `jitter=1`. Läuft AA
nicht an oder friert ein, zurück auf `0`. Erwartung: weniger CPU, kürzere Übertragung großer Frames zum Radio
(grob 1 ms je I-Frame, geschätzt). Die Gegenrichtung (Radio → Dongle) bleibt bewusst bei 512 B
(Kommentar in `ffs_io.rs`: ohne ZLP bliebe ein Frame hängen).

### 3.3 Hebel K1: TCP-Quickack zum Handy (klein, Patch)

Linux bestätigt einen einseitigen Datenstrom verzögert: ein ACK je zwei volle Segmente, das letzte ungerade
Segment eines Frames erst nach dem Delayed-ACK-Timer (min. 40 ms). Das trifft das Handy, wenn sein `cwnd`
gerade knapp ist, etwa am Anfang eines I-Frame-Schubs. `TCP_QUICKACK` ist unter Linux nicht dauerhaft und
müsste nach jedem `read` neu gesetzt werden: ein Syscall je 16 KiB, das ist vernachlässigbar.
Alternative ohne Code: Routen-Attribut `quickack 1` auf das Dongle-Netz. Das braucht iproute2, weil
`ip` von busybox es nicht kann. Wirkung unsicher, daher erst nach W1/U1 und nur mit Messung.

### 3.4 H5 aus `touch-latenz-aa.md` (IP_TOS EF): wirkungslos

- Der dhd-Treiber leitet die WMM-Klasse nur dann aus dem DSCP ab, wenn `skb->priority == 0`
  (`dhd_start_xmit` → `pktsetprio` nur bei `PKTPRIO == 0`). aa-proxy setzt aber schon `SO_PRIORITY 5`,
  also bleibt es bei AC_VI.
- Schlimmer: Unter Linux setzt `setsockopt(IP_TOS)` zugleich `sk_priority = rt_tos2priority(tos)`. Für 0xB8
  ist das 4 (TC_PRIO_INTERACTIVE_BULK). Je nach Reihenfolge würde EF die 5 durch 4 ersetzen. Das ist
  weiterhin AC_VI, also kein Gewinn.
- AC_VO ginge nur mit `SO_PRIORITY 6` (als letzter Aufruf). Der Unterschied VI → VO (CWmin 7 → 3) liegt bei
  einem einzigen Client im Bereich von 10–50 µs. Kein lohnender Hebel; H5 wird gestrichen.
- Das DSCP auf Paketen an das Handy beeinflusst nicht, mit welcher Klasse das Handy sein Video sendet.

### 3.5 Geprüft und verworfen

| Idee | Warum nicht |
|---|---|
| Heißen Pfad neu schreiben (Zero-Copy, ein Task statt drei) | ≤ 0,1 ms je Fragment, siehe 1.3 |
| aa-proxy mit Echtzeitpriorität (`chrt`) | Last ≤ 15 % auf 2 Kernen, PREEMPT-Kernel; Planungslatenz liegt schon unter 1 ms. Allenfalls `nice -10` im Init-Skript, Nutzen nicht messbar |
| WMM-EDCA-Parameter für das Handy aggressiver ausschreiben | Nur zwei Teilnehmer im Netz, Backoff im µs-Bereich |
| `bt_poweroff` | Auf 5 GHz keine BT/WLAN-Koexistenz-Kollision; schadet der Wiederverbindung |
| SDIO-Takt erhöhen | DTS hat schon `sd-uhs-sdr104`, `max-frequency` 200 MHz, 4 Bit = 800 Mbit/s roh, reicht für 80 MHz 1x1 |
| DDR/DMC | schon verworfen (cs317-README) |
| `io-uring` | Mit dem FunctionFS-Pfad laut Upstream nicht nutzbar |

### 3.6 Messplan (Reihenfolge, je Fahrt eine Änderung)

| # | Änderung (Daniel, per SSH oder Web-UI) | Messung |
|---|---|---|
| M0 | keine | `iw dev wlan0 info; iw dev wlan0 station dump` während AA, Radio `jitter=1` (Nachher-Basis 1512 MHz, ersetzt die offene „jitter-Nachher-Fahrt“) |
| M1 | W1: hostapd 80 MHz + SGI + DTIM 1 im Overlay | wie M0; Erwartung `width: 80 MHz`, tx bitrate > 300 Mbit/s, p99 runter |
| M2 | U1: `usb_gadget_write_transfer_bytes = 16384` | wie M0; AA stabil? lateness, CPU |
| M3 | Kabel statt Dongle (H0 aus touch-latenz-aa) | Obergrenze dessen, was am Dongle überhaupt zu holen ist |

Alles davon ist rückstellbar und braucht kein neues Image. Ins Image (Patches 0002/0003, A1/A2) kommt es erst
auf Daniels Anweisung, gebaut in GitHub Actions (buildroot `build.yml`).

---

## 4. Nächste Schritte

1. Daniel: M0 (zwei `iw`-Befehle während AA) → bestätigt 20 MHz und liefert Bitrate/Retries.
2. Daniel: M1/M2 nacheinander, je eine Fahrt mit `jitter=1`.
3. Auf Anweisung: buildroot A1+A2 + Patch 0003 (Kanalbreite als Konfigschlüssel), gebaut in Actions.
4. Auf Anweisung, zusammen mit der nächsten App-Version: B1 (Dongle-Seite in AppConnect+ über 9999).
5. Optional danach: B2 (Companion-BT) und Patch `GET /status`.

---

## 5. Umsetzung 08.12.: Dongle-Image mit 80-MHz-Kanal (Bauauftrag Daniel 10:06)

Daniels Auftrag: Dongle-Image mit aa-proxy-Tunnel-Patch (`plain_link`), Übertaktung, Undervolting und
80-MHz-Kanalpatch. Den Kanalpatch als möglichen Upstream-PR an aa-proxy-rs vormerken, falls er sich bewährt.

buildroot-Branch `wifi-80mhz` (auf main 60f3262, das schon `plain_link`, OPP950/1512 MHz, 800 mV,
Governor performance und S99cpufreq enthält). Zwei Commits:

1. **`external/package/aa-proxy-rs/0002-hostapd-configurable-Wi-Fi-channel-width.patch`**:
   eigenständiger aa-proxy-rs-Commit auf 35a266d + 0001, als Upstream-PR gedacht.
   - Neuer Konfigschlüssel `wifi_channel_width` (u16): `0` = auto (Standard), `20`, `40`, `80`.
     Steht in `static/config.json` (Web-UI) und wird von `AppConfig::save()` geschrieben.
   - Neues Modul `src/hostapd_width.rs`, eine reine Funktion `channel_width(requested, band, wifi_version, channel)`:
     - auto: 80 MHz auf 5 GHz ab Wi-Fi 5, 40 MHz bei Wi-Fi 4, 20 MHz auf 2,4 GHz (dort nie breiter).
     - HT40-Vorzeichen aus dem Kanal (36/44/52/60/100/…/149/157 → `+`, die anderen → `-`).
     - 80-MHz-Mitte aus dem Kanal (36–48 → 42, 52–64 → 58, 100–112 → 106, …, 149–161 → 155).
     - Ohne passenden Block fällt es eine Stufe zurück (Kanal 165 → 20 MHz).
   - `--generate-hostapd` ersetzt den Platzhalter `{{CHANNEL_WIDTH_OPTIONS}}` im Template. Boards ohne den
     Platzhalter (heute alle Upstream-Boards) bleiben unverändert. So hält sich der Patch an die
     Kompatibilitätsregel in `AGENTS.md` von aa-proxy-rs.
   - Geprüft: 3 neue Unit-Tests (Breite, Mitte, Vorzeichen, Rückfälle), `cargo check --no-default-features`
     und `cargo test --lib --no-default-features` (120 grün) im Container. Gebaut wird nur in Actions.
2. **CS317-Board** (`external/board/aaw1-cs317/rootfs_overlay`):
   - `etc/hostapd.conf.in`: `{{CHANNEL_WIDTH_OPTIONS}}` und `dtim_period=1`. Für Kanal 36 ergibt das
     `ht_capab=[HT40+][SHORT-GI-20][SHORT-GI-40]`, `vht_capab=[SHORT-GI-80]`, `vht_oper_chwidth=1` und
     `vht_oper_centr_freq_seg0_idx=42`.
   - `usr/sbin/hostapd-start` + eigenes `etc/network/interfaces.in` (ruft das Skript statt `hostapd -B`):
     wartet bis 8 s auf `state=ENABLED` (`hostapd_cli status`). Kommt der AP nicht hoch, entfernt es die
     Breitenzeilen und startet mit 20 MHz neu. Ein vom Treiber abgelehnter 80-MHz-Kanal kann den Dongle
     damit nicht ohne WLAN lassen. Das Ergebnis steht im Syslog (Tag `hostapd-start`).

Prüfung nach dem Einspielen (nur Daniel, nur auf seine Anweisung):

- `logread | grep hostapd-start` → „AP up with: ht_capab=[HT40+]… vht_oper_chwidth=1 …“ oder Rückfall-Meldung.
- `iw dev wlan0 info` → `width: 80 MHz`, `center1: 5210 MHz`.
- Unter AA `iw dev wlan0 station dump` → tx/rx bitrate deutlich über 100 Mbit/s (bei 20 MHz max. 86,7).
- Radio mit `jitter=1`: lateness p90/p99 gegen 46/91 ms.
- Zurück auf 20 MHz ohne neues Image: in der Web-UI `wifi_channel_width = 20` und neu starten.
- Achtung: Liegt in `/data` (Overlay von `/etc`) eine eigene Kopie von `hostapd.conf.in` oder
  `network/interfaces.in`, überdeckt sie die neuen Dateien aus dem Image.

Gebaut 08.12.: buildroot-Lauf 48037436747 grün (11:26 UTC), main f108d9d, Artefakt `aaw1-cs317-swu`
(ID 16162447649), `.swu` sha256 `f4b38703…09ef97` (43 384 832 B). Im rootfs geprüft: Template mit Platzhalter
und `dtim_period=1`, `/usr/sbin/hostapd-start`, `interfaces.in` ruft es auf, aa-proxy-rs enthält
`wifi_channel_width` und `plain_link`. Nicht geflasht.

Flashen: Laptop ins Dongle-WLAN, `http://10.0.0.1:8080` (swupdate-Webserver, `/etc/swupdate.cfg`), `.swu`
hochladen. swupdate schreibt die inaktive Partition (`-e stable,partN`), setzt `upgrade_available=1` und startet
neu; nach 5 Fehlversuchen bootet U-Boot die alte Partition. `/data` (Konfig) bleibt.

Upstream: Bewährt sich der Patch, geht Commit 0002 als PR an `aa-proxy/aa-proxy-rs` (zusammen mit dem
CS317-Template als PR an `aa-proxy/buildroot`). Der PR ist **noch nicht** geöffnet.

## 6. Ländercode CN/38 am Dongle (09.12.)

Befund aus der Fahrt 09.12. 08:37 (`docs/fahrten-auswertung/test-20261209-0837-auswertung.md` §5): Der
80-MHz-Start schlug fehl, `hostapd-start` fiel auf 20 MHz zurück. Der Treiber meldete das Land **CN/38**.

Ursache im Treiber-Quelltext (cpebit/kernel f7f6605, `drivers/net/wireless/rockchip_wlan/rkwifi/bcmdhd`):

- `dhd_config.c::dhd_conf_preinit()` setzt für `BCM4345_CHIP_ID` (AP6255) fest
  `country_abbrev = ccode = "CN"`, `rev = 38`. Das ist der Rockchip-Standard für China-Geräte.
- Überschreiben lässt es sich nur über die Modul-Konfig `config.txt` mit `ccode=` und `regrev=`
  (`dhd_conf_read_config`). Gelesen wird sie im Verzeichnis der nvram-Datei. Weil
  `CONFIG_PATH_AUTO_SELECT` in `dhd_config.h` auskommentiert ist, heißt die Datei genau `config.txt` und nicht
  `config_ap6255.txt`.
- Das rkwifibt-Paket liefert weder `config.txt` noch eine CLM-Blob (`dhd_apply_default_clm: Ignore clm file`).
  Es gilt die in die Firmware 7.45.100.18 eingebaute CLM 7.14.8 von 2014. Deren Kanalfreigaben für CN/38
  bestimmen die Kanalflags, die dhd an cfg80211 meldet. Damit lehnt hostapd die 80-MHz-Konfiguration ab,
  bevor `wl_cfg80211_set_channel` überhaupt aufgerufen wird. Die hostapd-Einstellung `country_code=US` ändert
  daran nichts, weil die Firmware-CLM den Kanalsatz des Treibers vorgibt.

Welcher Code die geringsten Einschränkungen hat: Broadcom-CLMs kennen Test-Locales wie `ALL` oder `XZ`/`XV`.
Ob die eingebaute CLM 7.14.8 sie enthält, ist ohne `wl country list` am Gerät nicht feststellbar, und ein
unbekannter Code wird von der Firmware abgelehnt. Für 36–48 bei 80 MHz ohne DFS reicht **US/0**: UNII-1 ist
dort ohne DFS und mit bis zu 30 dBm (EIRP-Grenze FCC) erlaubt, mehr als in der EU (23 dBm). US/0 passt außerdem
zum aa-proxy-Standard `country_code = US`.

Umsetzung buildroot (Branch `wifi-country-us`):

- `external/board/aaw1-cs317/rootfs_overlay/system/etc/firmware/config.txt`: `ccode=US`, `regrev=0`.
- `hostapd-start` schreibt zusätzlich die Länderzeilen des Treibers aus dmesg ins Syslog
  (`hostapd-start:   dhd: … Country code: US (US/0)`).
- Mit dabei ist v2 von `hostapd-start` (49e006e): hostapd-Fehlerzeilen und `iw phy`-Kanalflags im Syslog,
  dazwischen eine 40-MHz-Stufe.

Gebaut 09.12.: Lauf 48258670642 grün, buildroot main 953007b, `.swu` sha256 `31a31f0f…7a5425e` (43 385 856 B), im rootfs geprüft (`config.txt`, `hostapd-start` mit Länderzeile und 40-MHz-Stufe, Template-Platzhalter). Nicht geflasht.

Prüfen nach dem Einspielen: `logread | grep hostapd-start` zeigt `Country code: US (US/0)` und „AP up with: … vht_oper_chwidth=1“.
Kommt trotzdem nur 40 oder 20 MHz, stehen die Fehlerzeilen und die Flags für 36–48 im selben Log.

Upstream: zusammen mit Patch 0002 (aa-proxy-rs) als PR an `aa-proxy/buildroot` vorgemerkt (CS317-Template,
`hostapd-start`, `config.txt`). Noch nicht geöffnet.

## 7. Optimierungspaket für den Dongle (Daniel 09.12. 21:03 „dann bau mal“)

buildroot-Branch `dongle-tune` auf main 953007b (enthält schon US/0, 80 MHz, DTIM 1, hostapd-start v2):

| Hebel | Umsetzung | Begründung | Zurück |
|---|---|---|---|
| U1 USB-Transfergröße | `/etc/init.d/S92aa-proxy-tune` setzt **einmalig** `usb_gadget_write_transfer_bytes = 16384` (Marker `/data/.cs317-tune-v1`, Syslog-Tag `cs317-tune`) | Ein AIO-Transfer je 16-KiB-Fragment statt 32 × 512 B (Abschnitt 3.2). Die Konfig liegt im `/etc`-Overlay auf `/data`, darum erreicht ein neuer Image-Standard eine vorhandene `config.toml` nie. Daher die einmalige Migration, danach gilt der Wert aus der Web-UI | Web-UI `usb_gadget_write_transfer_bytes = 0`, AA neu verbinden |
| Prozesspriorität | Board-Kopie von `S93aa-proxy-rs` startet mit `start-stop-daemon -N -10` | Der Proxy wartet bei Last auf beiden Kernen nicht hinter Web-UI/BT; kein Echtzeitrisiko (dhd-Threads bleiben unberührt) | – |
| A1 Abspecken | `aa-proxy-rs.mk`: nur für aaw1-cs317 `--no-default-features` (ohne wasmtime/cranelift, ohne OpenSSL; MITM ginge weiter mit rustls) | kleineres Binary, weniger RSS, schnellerer Start | – |
| A2 Abspecken | `aaw1-cs317_defconfig`: `BR2_PACKAGE_AA_PROXY_WICAN=n`, `BR2_PACKAGE_AA_PROXY_OBD=n` | 10 MB ungenutzte EV-Daemons | – |

Bewusst **nicht** eingebaut:
- TCP-Quickack (K1): Er verdoppelt die ACK-Rate. Jeder ACK belegt auf der Luft eine eigene AC_VI-Übertragung und
  konkurriert mit dem Video-Uplink des Handys. Der Nutzen ist ungewiss, deshalb erst nach einer Messung mit US/80 MHz und U1.
- `SO_PRIORITY 6` (AC_VO): Gewinn im µs-Bereich (Abschnitt 3.4).
- Echtzeit-Scheduling für aa-proxy: Risiko für dhd-/SDIO-Threads, Nutzen bei ≤ 15 % Last nicht messbar.

Gebaut 09.12.: Lauf 48393565439 grün, `.swu` sha256 `91b80648…0defbc52` (35 379 712 B statt 43 385 856 B). Im rootfs geprüft: `/usr/bin/aa-proxy-rs` 20,7 MB statt 32,3 MB (kein wasmtime mehr, `wifi_channel_width` und `plain_link` enthalten), `aa-proxy-wican`/`-obd` weg, S92/S93 vorhanden, `config.txt` US/0. Nicht geflasht.

Prüfen nach dem Einspielen: `logread | grep -E "cs317-tune|hostapd-start|S99cpufreq"`, in der Web-UI
`usb_gadget_write_transfer_bytes = 16384`, Größe von `/usr/bin/aa-proxy-rs` (vorher 32,3 MB), Fahrt mit `jitter=1`.
Startet AA nicht mehr (Verdacht auf die USB-Transfergröße am DWC3), den Wert in der Web-UI auf 0 setzen.
