# Dongle (AAWireless CS317) auf maximale Latenz ausreizen: Evaluierung und Latenzpaket

Stand 09.12.2026, abends. Auftrag Daniel (21:28/21:29/21:36): erst evaluieren, welche Bestandteile und
Einstellungen im Dongle-Image wirklich gebraucht werden, was raus kann, wie Setup und Konfiguration über
AppConnect+ laufen, ohne die Grundfunktion zu gefährden und ohne die Mergebarkeit mit aa-proxy-rs zu verlieren.
Ziel laut Daniel: **maximale Latenzoptimierung**. „Wenn du fertig bist, kann direkt gebaut werden.“

Vorgänger: `aa-proxy-fork-evaluierung.md` (Abspecken, App-Weg B1/B2, 80 MHz, US/0, 16-KiB-USB) und
`../hardware/aa-proxy-cs317/README.md` (Takt, 1512 MHz bei 800 mV). Dieses Dokument baut darauf auf und
wiederholt es nicht.

Grundlage dieser Auswertung:

- buildroot `main` 80636a4 (Stand Dongle-1), Board `aaw1-cs317`, Kernel cpebit/kernel f7f6605 (4.19.111),
  WLAN-Treiber Rockchip bcmdhd 1.579 (`drivers/net/wireless/rockchip_wlan/rkwifi/bcmdhd`, fest eingebaut,
  `CONFIG_AP6XXX=y`, SDIO mit OOB-Interrupt).
- aa-proxy-rs Upstream: **`main` steht weiterhin auf 35a266d (30.11.2026), unserem Pin.** Es gibt nichts
  nachzuziehen. Die Seitenzweige (`mitm-speed`, `nodelay`, `fullframes2`, `tcp-proxy` …) sind alt bzw. MITM.
- rootfs aus dem Bau 48393565439 (`aaw1-cs317-tune.swu`), mit `debugfs` gelesen.
- Messwerte: `../fahrten-auswertung/test-20261209-0809-auswertung.md` §5 (Touch),
  `../hardware/aa-proxy-cs317/jitter-20261204-vorher.md` (Transport-Jitter).

---

## 1. Kurzfassung

1. **Größter Einzelverdacht ist das WLAN-Stromsparen des Handys, belegt ist es nicht.** Gemessen (09.12. 08:09):
   Zeit vom Touch (reportTouch im Radio) bis zum ersten geänderten Bild, wenn der Videostrom vorher ruhig war:
   **median 75 ms, p90 133 ms, max 136 ms**, Radio-Anteil 2–4 ms. Die Streuung über rund 100 ms passt auf ein
   Beacon-Intervall (102,4 ms): ruhiges Bild → kein Video → Handy-WLAN döst → Touch wartet im Dongle-AP auf den
   nächsten Beacon. **Gegenprüfung des Ketten-Threads** (`latenz-gesamtkette.md` §9): Bei ruhigem Bild sendet das
   Handy alle 100–130 ms ein Wiederholbild (21 % der Bilder); tlat nimmt das erste Bild nach dem Touch, oft genau
   dieses Wiederholbild. Die 100-ms-Streuung passt darauf genauso. Entschieden wird es mit zwei unabhängigen
   Messungen: `phone_rtt` aus diesem Paket (Dongle → Handy, ICMP) und RC64-AA7I `plat=1` (AA-Ping des Radios beim
   Touch-DOWN gegen Ping direkt nach einem Handy-Ping). Gegenmittel ist gebaut und schaltbar:
   **`phone_keepawake_ms = 25`** (Dongle pingt das Handy alle 25 ms an). Wirkt es, sinkt der Ruhefall im Median
   deutlich; ist es das Wiederholbild, bleibt er gleich und der Schalter kann auf 0.
2. **Im Dongle selbst** gab es noch vier Latenzquellen pro Bild, alle jetzt gebaut und abschaltbar:
   SDIO-Bus-Schlaf zwischen zwei Bildern (bcmdhd gibt den Busclock nach 10 ms frei), CPU-Tiefschlaf
   (PSCI-Power-Down, 250 µs Aufwachzeit), serielle USB-Schreibvorgänge (Warten auf die Completion je AA-Frame) und
   Touch-Ereignisse, die im selben `select!` hinter einem laufenden USB-Videoschreibvorgang warteten.
   Zusammen grob 1–4 ms pro Bild und bis zu einigen ms pro Touch während eines Keyframes. Rechenwerte.
3. **Messbarkeit**: Neu ist `latency_stats` in aa-proxy-rs (nur Dev). Damit trennt ein Fahrtlog erstmals, wie
   viel Zeit auf der Funkstrecke (Ankunftsstreuung eines Keyframes), im USB-Schreiben und in der Warteschlange
   vergeht, und ob das Handy noch döst (`phone_rtt`).
4. **Abspecken bringt keine Latenz** (Hotpath < 0,1 ms je Fragment, siehe Vorgänger-Doc §1.3). Was raus konnte,
   ist raus (WASM, OpenSSL, wican, obd). Weitere Dienste im Image sind Grundfunktion (Abschnitt 5).
5. **Upstream-Mergebarkeit bleibt**: Alles in aa-proxy-rs ist eine Patch-Serie im Upstream-Stil (Patches 0001–0006,
   neue Optionen mit Standard „aus“, Doku in `static/config.json`), alles Board-Spezifische liegt im
   buildroot-Board `aaw1-cs317`. Ein Upstream-Update ist: Pin anheben, Serie mit `git am` anwenden, bauen.
6. **App**: Einstellungen über die vorhandene Rückwärtsbrücke 9999 (HTTP-API des Dongles), ergänzt um ein
   Latenzprofil und die neue Live-Anzeige `GET /latency-stats`. Konzept in Abschnitt 7, Bau mit der nächsten
   befohlenen APK.

Gebaut (Daniel 21:36 „kann direkt gebaut werden“): buildroot-Branch `dongle-latenz`, Lauf 48414917325.
Ergebnis und sha256 stehen in Abschnitt 10.

---

## 2. Die Kette und wo die Zeit hingeht

```
Touch (ABT) → HMI → AndroidAuto reportTouch ─USB→ Dongle ─WLAN→ Handy (Gearhead: Eingabe, App, Rendern,
Encoder) ─WLAN→ Dongle ─USB→ Radio (Decoder 3,5 ms mit mcpfast) → Anzeige
```

| Abschnitt | gemessen / berechnet | Quelle |
|---|---|---|
| Radio: Geste → reportTouch | 2–4 ms | test-20261209-0809 §5 |
| reportTouch → erstes neues Bild am Decoder, Strom vorher ruhig | median 75, p90 133, max 136 ms | ebd. |
| dasselbe, alle Fälle (meist lief der Strom schon) | median 11, p90 71 ms | ebd. |
| Decoder (mcpfast) | 3,5 ms | ebd. §1 |
| Transport-Jitter (Verspätung gegen schnellstes Bild im Lauf) | p50 18, p90 46, p99 91 ms (04.12., 20 MHz, 600 MHz CPU) | jitter-20261204-vorher |
| Luftzeit Keyframe 100 KB | 20 MHz ≈ 16 ms, 80 MHz ≈ 4 ms (Rechenwert, 1x1) | Vorgänger-Doc §3.1 |
| Dongle-Hotpath je 16-KiB-Fragment | ≈ 50–60 µs Kopien + mpsc | Vorgänger-Doc §1.3 |

Warum der Ruhefall auf Stromsparen deuten kann: Die Differenz „ruhig“ minus „alle“ (median 75 gegen 11 ms) ist zu
groß für Kodierung allein, und die Spannweite (min bis max gut 100 ms) entspricht dem Beacon-Raster. Gleich gut
passt der Wiederholbild-Takt des Handys (alle 100–130 ms bei ruhigem Bild, Ketten-Thread §9), siehe Kurzfassung.
Neue Zahlen des Ketten-Threads (23 703 Bilder, 09.12.): Transportverspätung gegen das schnellste Bild median 13 /
p90 23 / p99 39 ms; nach Bildgröße bis 20 kB 12–15 ms, 20–40 kB 16 ms, über 40 kB (0,6 % der Bilder) 26 ms.
80 MHz und 16-KiB-USB wirken also vor allem bei I-Frames (~10 ms), sonst 1–3 ms. L3/L4 sollten am Median sichtbar
werden. Die 30-fps-Phasen entstehen an der Quelle (Handy/Maps), nicht im Transport. Ausreißer über 50 ms (61 in
~35 min) kommen gehäuft im Abstand von 40–60 s. Android-
Handys nutzen dynamisches Stromsparen (Broadcom PM2/„fast PS“): nach einer kurzen Zeit ohne Rahmen
(typisch einige 10 bis 200 ms) meldet die Station Doze beim AP. Der AP puffert dann Unicast an das Handy und setzt
das TIM-Bit im nächsten Beacon. Das Handy holt die Rahmen erst nach dem Aufwachen ab. Mit Bildschirm aus (Handy in
der Halterung, AA kabellos) hören Android-Treiber oft nur jedes n-te DTIM (`bcn_li_dtim` im Suspend), dann kann
es noch länger dauern. Das Handy ist nicht gerootet, also lässt es sich dort nicht abschalten:
`WIFI_MODE_FULL_LOW_LATENCY` greift laut AOSP nur mit App im Vordergrund, Bildschirm an **und Internetzugang**
(das Dongle-WLAN hat keinen), und `cmd wifi force-low-latency-mode` braucht `adb root`.
`WIFI_MODE_FULL_HIGH_PERF` ist seit API 34 laut Doku ohne Wirkung. Bleibt die AP-Seite: dem Handy so oft etwas
schicken, dass es nicht einschläft.

---

## 3. Hebel, priorisiert nach Latenzgewinn

Spalten: erwarteter Gewinn (Rechen-/Schätzwert, wenn nicht anders gesagt), Risiko, Aufwand, Messmethode, Stand.
„Gebaut“ heißt: im Bau `dongle-latenz`, am Gerät ungetestet, schaltbar.

| # | Hebel | Gewinn | Risiko | Aufwand | Messung | Stand |
|---|---|---|---|---|---|---|
| L1 | **Handy wach halten**: aa-proxy-rs Patch 0006 `phone_keepawake_ms` (ICMP-Echo alle 25 ms an das Handy während der Sitzung) | Touch nach ruhigem Bild: bis ~50 ms im Median, bis ~100 ms im Maximum | gering: 2 × 28 B je 25 ms (< 0,1 % Luftzeit bei 80 MHz), etwas Handy-Akku (lädt im Auto). Kann wirkungslos sein, wenn der Pixel-Treiber Ping nicht als Aktivität wertet → dann L8 | ~250 Zeilen Rust | `latency: phone_rtt` (p90 nahe 100 ms = döst noch), aatouch/tlat „T→V ruhig“ | **gebaut**, Standard per Tune v2 = 25 ms |
| L2 | **80 MHz + Ländercode US/0** (Patch 0002, config.txt) | Keyframe-Luftzeit ÷4 (16 → 4 ms bei 100 KB), kürzere Wiederholungen → p90/p99 Transport | gering (hostapd-start fällt auf 40/20 MHz zurück) | – | `logread \| grep hostapd-start`, `iw dev wlan0 info`, `latency: assembly` p90 | gebaut (Dongle-1), **ungetestet** |
| L3 | **SDIO-Bus nicht schlafen lassen**: Kernel-Parameter `bcmdhd.dhd_idletime=0` | je Bild nach ≥ 10 ms Pause: Busclock-Anforderung (HT-Clock, ggf. KSO-Aufwachen) entfällt, grob 0,3–2 ms; trifft bei 30 fps **jedes** Bild und jeden Touch | gering: Chip bleibt mit HT-Clock, wenige 10 mW mehr | 1 Zeile boot.cmd | `latency: assembly` p50 (Einzelrahmen), Temperatur | **gebaut** |
| L4 | **CPU-Tiefschlaf aus** (S94cpuidle, Zustand `cpu-sleep` gesperrt, nur WFI) | ≈ 0,25–0,4 ms je Aufwachen (Exit 250 µs + kalte Caches), weniger Streuung | gering, etwas mehr Leistung/Wärme (gemessen 46–48 °C bei 1512 MHz) | 1 Skript | Temperatur (`/sys/class/thermal`), `usb_write`/`assembly` p50 | **gebaut**, Schalter `CPUIDLE_DEEP` |
| L5 | **Touch nicht mehr hinter Video** (Patch 0003): beide Passthrough-Richtungen nebenläufig statt eines `select!` | bis zu einem USB-Videoschreibvorgang (≈ 0,5 ms bei 16 KiB, mehrere ms bei 512 B) je Touch; im Keyframe-Schub, wenn die Warteschlange voll ist, mehr | gering (gleiche Queues, gleiche Reihenfolge je Richtung) | ~50 Zeilen | `tcp_write` p90, Touch-Messung | **gebaut** (immer an) |
| L6 | **USB-Pipelining** (Patch 0004 `usb_gadget_write_pipelined`) + 16-KiB-Transfers (v1) | eine Completion-Runde (IRQ → eventfd → Task → nächster Submit, ≈ 50–150 µs) je AA-Frame, ≈ 0,5–1 ms je Keyframe | mittel: UDC-abhängig; Rückweg per Web-UI/App | ~20 Zeilen | `usb_write` p50/p90, `usb_backlog_max`, AA stabil? | **gebaut**, Standard per Tune v2 = an |
| L7 | **Messung** `latency_stats` (Patch 0005) | ermöglicht die übrigen Entscheidungen | keins (nur Dev, im Stabil-Bau aus) | ~250 Zeilen | Syslog `latency:` alle 10 s, `GET /latency-stats` | **gebaut**, nur Kanal dev |
| L7b | TCP-Sicht und Spitzen (Patch 0007): `tcp_rtt`, `tcp_retrans`, Werte ≥ 50 ms mit Uhrzeit; S95wlanstats (nur dev): Station alle 10 s (Signal, Raten, tx retries/failed, inactive) | klärt die 40–60-s-Ausreißer (Handy-Scan? etwas Periodisches im Dongle?) | keins | ~100 Zeilen + Skript | Syslog `latency: … spikes:`, `wlanstats` | **gebaut** (Vorschlag Ketten-Thread) |
| L9a | `phone_tcp_quickack` (Patch 0007): TCP_QUICKACK nach jedem Lesen neu setzen | Delayed-ACK/kleines cwnd nach einer Pause passt zu den +13 ms der Bilder über 40 kB | gering: doppelte ACK-Zahl auf der Luft | ~40 Zeilen | `assembly` p90 der großen Bilder, `tcp_retrans` | **gebaut**, Standard per Tune v2 = an (Vorschlag Ketten-Thread) |
| L8 | Beacon-Intervall 100 → 50 TU (hostapd `beacon_int`) | halbiert die Doze-Wartezeit, falls L1 nicht greift | gering (Beacons 2 × so oft, ~0,3 % Luftzeit) | 1 Zeile Template | wie L1 | **nicht gebaut**, nur falls L1 wirkungslos |
| L9 | bcmdhd `tcpack_sup_mode` REPLACE → OFF (config.txt) | ungewiss: REPLACE ersetzt wartende TCP-ACKs an das Handy, gröberer ACK-Takt für dessen Sender | gering | 1 Zeile | `assembly` p90 vorher/nachher | Messoption, nicht gebaut |
| L10 | WMM-EDCA für das Handy (config.txt `wme_ac_sta_*`, z. B. BE wie VI) | nur in vollen Kanälen (Parkhaus, Stau mit vielen Hotspots); µs bis wenige ms | mittel (Fairness) | 1 Zeile | `assembly` p99 in vollen Umgebungen | Option |
| L11 | Cut-Through statt Store-and-Forward je AA-Frame (Bytes ab Header sofort an USB) | ≤ 0,5 ms je Nachricht (USB-Zeit des letzten Frames) | mittel: Eingriff in `endpoint_reader`, plain_link-Injektion nur an Frame-Grenzen | ~200 Zeilen | `usb_write`/`assembly` | zurückgestellt (kleiner Gewinn) |
| L12 | Thread-/IRQ-Affinität (config.txt `dpc_cpucore`/`rxf_cpucore`, USB-IRQ auf CPU0) | µs-Bereich bei ≤ 34 % Last | gering | Skript | – | nicht sinnvoll bei der Last |
| L13 | anderer 80-MHz-Block (149–161) bei vollem 36–48 | situationsabhängig | rechtlich in DE fraglich (US/0 erlaubt UNII-3, EU nur mit Auflagen) | Konfig | – | nicht empfohlen |

Geprüft und verworfen (Begründung im Vorgänger-Doc §3.4/3.5 bzw. hier):

- `SO_PRIORITY 6`/`IP_TOS EF`: AC_VO gegen AC_VI bringt bei zwei Teilnehmern 10–50 µs.
- `TCP_QUICKACK`: zuerst verworfen (doppelte ACK-Rate), auf Vorschlag des Ketten-Threads doch als schaltbare
  Option gebaut (L9a), weil die großen Bilder +13 ms zeigen.
- Echtzeitpriorität für aa-proxy-rs: Risiko für dhd-/SDIO-Threads, Last ≤ 34 %; `nice -10` ist drin.
- ACS (automatische Kanalwahl beim Start): kostet Sekunden Scan beim Start.
- DDR/DMC, SDIO-Takt (schon 200 MHz SDR104), Hotpath-Umbau (< 0,1 ms).

Außerhalb des Dongles, aber für die Gesamtkette wichtig (an den Thread „Gesamte AA-Kette auf Latenz
durchleuchten“ gemeldet):

- Kabel-Gegenprobe (Handy direkt am Radio, `jitter=1`, aatouch/tlat): trennt WLAN+Dongle vom Rest.
- AA-Flusssteuerung des Radios (`max_unacked` im Video-Setup): bestimmt, wie viele Bilder unterwegs sein dürfen.
  Zu klein drosselt bei Dongle-RTT die Bildrate (Verdacht 30 fps auf langen Fahrten), zu groß puffert.
- Encoder/Wärme im Handy (30 fps auf langen Fahrten, jitter-20261204-vorher).

---

## 4. Was im Latenzpaket genau gebaut ist

### 4.1 aa-proxy-rs (Patch-Serie in `external/package/aa-proxy-rs/`, alle Optionen Standard aus)

| Patch | Änderung | Neue Option |
|---|---|---|
| 0003 `mitm: run both passthrough directions concurrently` | `proxy()` im Passthrough: zwei Futures `to_device` (Frames an das eigene Gerät, plain_link-Injektion) und `from_reader` (Frames des Lesers an die Gegenseite) mit `tokio::try_join!` im selben Task statt eines `select!`. Vorher wartete ein Touch des Radios, bis der laufende 16-KiB-USB-Schreibvorgang samt Completion fertig war, und der USB-Schreibvorgang wartete, wenn `tx.send()` an einer vollen Queue hing. | – |
| 0004 `ffs_io: optional pipelined USB writes` | Am Ende jedes AA-Frames stand `flush_async()` (wartet, bis alle AIO-Transfers des Frames fertig sind). Mit der Option werden die Transfers nur eingereiht. Die AIO-Queue (16 Einträge, usb-gadget 1.2.0) hält die Reihenfolge und blockiert, wenn sie voll ist, Gegendruck bleibt also. Der ZLP-Fall behält seinen Flush. | `usb_gadget_write_pipelined` |
| 0005 `latency_stats` | Histogramme ohne Allokation (Viertel-Oktaven-Buckets, Auflösung 12,5–25 %): `assembly` (erster bis letzter Fragment-Eingang einer Nachricht vom Handy), `usb_write`, `tcp_write`, `usb_backlog_max`, `phone_rtt`, Ping-Verluste. Ausgabe mit der Transferstatistik (`stats_interval`) und als JSON auf `GET /latency-stats`. | `latency_stats` |
| 0007 `phone_tcp` | TCP_INFO der Handy-Verbindung einmal pro Sekunde (`tcp_rtt`, `tcp_retrans`), Spitzen ≥ 50 ms mit Laufzeit und Uhrzeit im Statistik-Log, Option `phone_tcp_quickack` (TCP_QUICKACK nach jedem Lesen, tokio-Backend) | `phone_tcp_quickack` |
| 0006 `phone_keepawake` | Je Sitzung ein Task (Abbruch über das Cancel-Token der Rückwärtsbrücken): ICMP-Echo (Raw-Socket, `SO_PRIORITY 5`) an die IP des Handys im Takt der Option, Antworten → `phone_rtt`. Fehler beenden nur die Probe, nie die Sitzung. | `phone_keepawake_ms` (0 = aus, sonst 5–1000) |

Geprüft im Container: `cargo check --no-default-features` (so baut CS317), `cargo test --lib` 125 grün (neu: Bucket-,
Perzentil-, Prüfsummen-, Antwort-Parser- und Begrenzungstests), `cargo fmt --check` sauber. Commit-Texte nennen,
worauf getestet wurde und was es anderswo betreffen kann (Regel aus aa-proxy-rs `AGENTS.md`).

### 4.2 Board `aaw1-cs317`

| Datei | Wirkung | Zurück |
|---|---|---|
| `boot.cmd`: `bcmdhd.dhd_idletime=0` | bcmdhd gibt den SDIO-Busclock im Leerlauf nicht mehr frei. Quelle: `dhd_sdio.c` Watchdog: bei `idletime != 0` und `idlecount >= idletime` → `dhdsdio_bussleep()` bzw. `clkctl(CLK_NONE)`; Standard 1 Tick (`DHD_IDLETIME_TICKS`), Watchdog 10 ms. `dhd_idletime` ist `module_param`, wirkt für den eingebauten Treiber über die Kernel-Kommandozeile mit Präfix `bcmdhd.` | Zeile entfernen (Image) |
| `etc/init.d/S94cpuidle` + `etc/default/cs317-tune` | sperrt `cpu-sleep` (rv1126.dtsi: PSCI 0x0010000, entry 120 µs, exit 250 µs, `local-timer-stop`, min residency 900 µs) auf allen Kernen; loggt die Zustände und den dhd-Parameter (`logger -t cs317-cpuidle`) | `CPUIDLE_DEEP=1` in `/etc/default/cs317-tune` (liegt im /etc-Overlay auf /data), Neustart |
| `etc/init.d/S92aa-proxy-tune` v2 | einmalig (Marker `/data/.cs317-tune-v2`): `usb_gadget_write_pipelined = true`, `phone_keepawake_ms = 25`, `phone_tcp_quickack = true`. Bei jedem Start nach `/etc/cs317-kanal`: dev → `latency_stats = true` und `stats_interval = 10`, falls 0; stabil → `latency_stats = false` | Web-UI/App, bleibt danach so |
| `etc/cs317-kanal` | `dev`; der Stabil-Bau (build-dongle.yml) schreibt `stabil` hinein | – |
| `etc/init.d/S95wlanstats` | nur Kanal dev: alle 10 s `iw dev wlan0 station dump` verdichtet ins Syslog (`logger -t wlanstats`) | Stabil startet es nicht |

Unverändert aus Dongle-1: 1512 MHz bei 800 mV (performance), 80 MHz/US/0/DTIM 1 mit Rückfall, 16-KiB-Transfers,
`nice -10`, ohne WASM/OpenSSL/wican/obd, plain_link.

---

## 5. Was gebraucht wird und was raus kann

### 5.1 Dienste im Image (rootfs Dongle-1)

| Init-Skript | gebraucht? | Begründung |
|---|---|---|
| S01seedrng, S21haveged | ja | Entropie für WPA2 (hostapd) und TLS direkt nach dem Start; ohne kann der AP-Start hängen |
| S01syslogd, S02klogd | ja (Dev), im Stabil knapp halten | Syslog im RAM, Grundlage für die Log-Abholung (`/download`) |
| S02sysctl, S11modules | ja (leer/klein) | – |
| S10brcm_patchram | ja | BT-Firmware (Wireless-AA-Start über RFCOMM) |
| S30dbus-daemon, S40bluetoothd | ja | BlueZ für den Handy-Handshake und Companion-BT |
| S39cfg-prepare, S40eth_config, S40network | ja | erzeugt hostapd/dnsmasq-Konfig, startet `hostapd-start` |
| S50dropbear | ja | SSH (Daniels Rettungsweg, Messungen) |
| S80dnsmasq | ja | DHCP für das Handy |
| S80swupdate | ja | Updates (Port 8080, später aus der App) |
| S92/S93/S94/S99 | ja | Tuning, aa-proxy-rs, CPU |
| S99bootcount-reset | ja | A/B-Rückfall nach Update |

Fazit: Kein weiterer Dienst kann ohne Funktionsverlust raus. Latenz bringt das Entfernen ohnehin nicht, die
Dienste schlafen während der Sitzung.

### 5.2 aa-proxy-rs-Einstellungen, die für den MIB2-Betrieb zählen

| Schlüssel | Wert bei uns | Warum |
|---|---|---|
| `mitm` | false | Passthrough; alle AA-Mods kommen aus dem Radio |
| `plain_link` / `plain_link_topic` | true / mib2link | App ↔ Radio über den Dongle |
| `band` / `channel` / `wifi_channel_width` / `country_code` | 5 GHz / 36 / 0 (auto = 80) / US | L2 |
| `usb_gadget_write_transfer_bytes` | 16384 | L6 |
| `usb_gadget_write_pipelined` | true | L6 |
| `phone_keepawake_ms` | 25 | L1 |
| `phone_tcp_quickack` | true | L9a |
| `latency_stats` + `stats_interval` | dev: true + 10 | L7 |
| `legacy` | true (Standard) | MTP-Vorlauf vor dem Accessory-Modus; ob der MIB2 ihn braucht, ist ungeprüft (Startzeit-Hebel S3) |
| `enable_companion_bt` | true | späterer App-Weg ohne AA-Sitzung (B2) |
| `webserver` | an | HTTP-API für die App über 9999 |
| alles `bt_wireless_proxy_*`, `ev_*`, Overlays, `dpi`, `video_in_motion`, `audio_max_unacked`, `bt_sco*` | aus / ohne Wirkung | nur mit MITM oder anderem Einsatzzweck |

### 5.3 Grundfunktion (die „Basis“)

Jeder Hebel ist so gebaut, dass Wireless-AA bei einem Fehler weiterläuft oder sich ohne neues Image zurückstellen
lässt: hostapd-start fällt auf 40/20 MHz zurück; Pipelining, Keepalive und Statistik sind Konfigschlüssel; der
Tiefschlaf ist eine Schalterdatei; die Keepalive-Probe beendet nie die Sitzung. Nur `dhd_idletime=0` sitzt im
Image (Kernel-Kommandozeile) und hat keinen funktionalen Einfluss, nur auf die Leistungsaufnahme. Update-Rückfall
bleibt (swupdate A/B, `bootlimit 5`).

---

## 6. Startzeit und Temperatur (zweitrangig zum Latenzziel)

Startzeit (Zündung bis AA-Bild) ist ungemessen. Aus den Init-Skripten:

- S1: `S10brcm_patchram` wartet seriell bis 15 s auf `/sys/bcm-dhd/chip` und `wlan0`, lädt dann die BT-Firmware
  über UART (1,5 Mbaud). Erst danach laufen bluetoothd, hostapd und aa-proxy-rs. Hebel: Patchram im Hintergrund,
  hostapd parallel. Gewinn grob 1–2 s, ungemessen.
- S2: `quick_reconnect` (hält BT zum Handy, experimentell) – nur testen.
- S3: `legacy=false` (kein MTP-Vorlauf), falls der MIB2 direkt auf das Accessory geht – testen.
- Messung: Zeitstempel in `logread` von Kernelstart bis „TCP server: new client connected“ und „USB accessory“.

Temperatur: 46–48 °C bei 1512 MHz/800 mV (04.12.). L3/L4 halten Chip und CPU wacher; Erwartung wenige Grad mehr.
Prüfen: `cat /sys/class/thermal/thermal_zone0/temp` nach 30 min AA. Trip-Punkte in rv1126.dtsi: 75 °C
(Regelbeginn, power_allocator), 85 °C (Drosselziel), 115 °C (kritisch). Abstand zu 48 °C ist groß.

---

## 7. Setup und Konfiguration über AppConnect+

Weg und API wie im Vorgänger-Doc §2 (B1: Rückwärtsbrücke 9999 → Dongle 127.0.0.1:80, nur während einer
AA-Sitzung; B2: Companion-BT RFCOMM Kanal 23, auch ohne AA, für Rettung). Ergänzungen aus diesem Paket:

1. **Seite „Dongle“ in der App** (Werkzeuge):
   - Status: `GET /version`, Kanal/Build (Release-Thread liefert die Dongle-Release-Info), Temperatur und Takt
     (kleiner Status-Endpunkt als späterer Patch 0007, oder vorerst aus `/download`).
   - **Latenz live**: `GET /latency-stats` alle 10 s → Kacheln `phone_rtt` p90 (grün < 20 ms, rot ≈ 100 ms =
     Handy döst), `assembly` p90 (Funkstrecke), `usb_write` p90, `usb_backlog_max`.
   - **Latenzprofil** (ein Schalter, schreibt mehrere Schlüssel über `POST /config-entry`, danach
     `POST /restart` bzw. Neustart): „Maximal“ = 80 MHz, 16 KiB, Pipelining, Keepalive 25 ms;
     „Kompatibel“ = 20 MHz, 0, aus, aus. Einzelschlüssel darunter (Freigabeliste wie Vorgänger-Doc §2.2 plus
     `usb_gadget_write_pipelined`, `phone_keepawake_ms`, `latency_stats`).
   - Logs holen (`GET /download`), teilen.
   - WLAN-Felder nur mit Bestätigung (falscher Wert = Dongle unerreichbar, dann B2/SSH/Werksreset).
2. **Updates**: Release-Thread „aa-proxy abspecken und in App steuern“ (dongle-Releases dev/stabil, Anzeige und
   Flash über 9997 → swupdate 8080).
3. Neue Optionen gelten erst nach Neustart von aa-proxy-rs (sie werden beim Start gelesen) → App zeigt
   „gilt nach Dongle-Neustart“ und bietet `POST /reboot` an.

Aufwand App: etwa 400 Zeilen (DongleApi über die gebrückte Verbindung, Seite, Hosttest mit Fake-Server).
Gebaut wird erst mit der nächsten APK, die Daniel befiehlt.

---

## 8. Upstream-Strategie

- aa-proxy-rs bleibt gepinnt (heute 35a266d = Upstream-HEAD). Unsere Änderungen sind eine Serie im
  Upstream-Stil: 0001 plain_link, 0002 wifi_channel_width, 0003–0006 (dieses Paket). Jede Option ist Standard aus
  und in `static/config.json` beschrieben, `AppConfig::save()` schreibt sie, jeder Commit baut für sich.
- Update-Ablauf: Pin in `aa-proxy-rs.mk` anheben → Serie auf den neuen Stand mit `git am` anwenden →
  Konflikte lösen → `cargo check --no-default-features` + `cargo test --lib` → Bau in Actions.
  Upstream-Fixes kommen so ohne harten Fork herein.
- PR-Kandidaten an aa-proxy/aa-proxy-rs, sobald am Gerät bestätigt: 0002, 0003, 0004, 0005, 0006 (vor dem PR je
  ein README-Abschnitt nach `AGENTS.md`). Board-Teile (Template, hostapd-start, config.txt, boot.cmd,
  S94cpuidle) an aa-proxy/buildroot. Öffnen muss Daniel (Sitzung kann keine Fremd-Repos beschreiben).

---

## 9. Messplan nach dem Einspielen (abgestimmt mit dem Ketten-Thread, dessen §8)

Je Fahrt eine Änderung, Radio mit `jitter=1`, aatouch/tlat, RC64-AA7I `plat=1` (sobald im SD-Paket):

| Fahrt | Dongle | Zweck |
|---|---|---|
| M1 | altes Image (heutiger Stand) | Boden |
| M2 | Latenzpaket, `phone_keepawake_ms = 0`, `phone_tcp_quickack = false` (Web-UI/App) | Wirkung von 80 MHz/US0, dhd_idletime, CPU-Idle, Pipelining, 0003 |
| M3 | wie M2, `phone_keepawake_ms = 25` | Stromspar-Hypothese (phone_rtt, plat k=1 gegen k=2, T→V ruhig) |
| M4 | wie M3, `phone_tcp_quickack = true` | Quickack an Bildern > 40 kB |

Auswertung:

1. `logread | grep -E "cs317-tune|cs317-cpuidle|hostapd-start|S99cpufreq|keepawake"`:
   Tune-v2-Werte, `deep idle disabled … bcmdhd.dhd_idletime=0`, `AP up with … vht_oper_chwidth=1`.
2. `logread | grep -E "latency:|wlanstats"` alle 10 s: `phone_rtt` p90 (≈ 100 ms = Handy döst trotz Ping → L8),
   `assembly` p90, `usb_write` p90, `usb_backlog_max`, `tcp_retrans`, Spitzen mit Uhrzeit gegen die
   40–60-s-Ausreißer, Station retries/failed/inactive.
3. Radio: Transportverspätung median/p90/p99 gegen 13/23/39 ms, Touch „T→V ruhig“ gegen 75/136 ms, plat k=1/k=2.
4. Bei Problemen einzeln zurück: `usb_gadget_write_pipelined=false` (AA hängt), `phone_keepawake_ms=0`,
   `phone_tcp_quickack=false`, `CPUIDLE_DEEP=1`.

Hinweis zur Standardbelegung: Projektregel „neue Funktionen im Dev-Paket an und schaltbar“. Der Ketten-Thread
hätte Keepalive erst nach Messung eingeschaltet (Wärme im Handy könnte mehr 30-fps-Phasen bringen). Deshalb ist
M2 mit Keepalive aus geplant; die Wärme zeigt sich am 30-fps-Anteil zwischen M2 und M3.

## 10. Bau

- buildroot-Branch `dongle-latenz` (auf main 80636a4): 5d8382e (Patches 0003–0006, Board), Kompilierprobe Lauf
  48413375153 grün; 4723956 (+ 0007 Quickack/TCP-Info/Spitzen, S95wlanstats), Lauf 48414917325 grün; 74b1b32
  (+ 0008: `GET /version` liefert `image` = erste Zeile von `/etc/image-version`). buildroot `main` per
  Fast-Forward auf 74b1b32 (10.12.).
- Prüfung des Prüfbau-Images (Lauf 48414917325, rootfs per debugfs): S92aa-proxy-tune v2, S94cpuidle, S95wlanstats,
  `/etc/cs317-kanal` = dev, `/etc/default/cs317-tune`, boot.scr enthält `bcmdhd.dhd_idletime=0`, aa-proxy-rs
  20,75 MB mit den Schlüsseln `usb_gadget_write_pipelined`, `phone_keepawake_ms`, `phone_tcp_quickack`, `latency_stats`.
- Release: ACP main 38134a4 (Submodul `dongle/buildroot` → 74b1b32; build-dongle.yml schreibt `/etc/image-version`
  „<Tag> <Kanal> <ACP-Commit>“ und im Stabil-Bau `stabil` nach `/etc/cs317-kanal`), Lauf 48424701737 →
  **dongle-2-20261209** (Kanal dev), `aaw1-cs317-dongle-2.swu`, 35 406 336 B,
  SHA-256 `32c5894ae4ccec4d931f43f2dba8dcbe1b79b84c5e597b701d2a565e8fc814aa`. Im Image geprüft:
  `/etc/image-version` = `dongle-2-20261209 dev 38134a4`, 0008 im Binary.
- Ausgeliefert 10.12. 01:05 zusammen mit App 1.0.49 (dev, Dongle-Seite + Dongle-Update) und SD-75 (dev).
  Ungetestet am Gerät; Auswertung nach Messplan §9.
- **Befund 10.12. 08:39 (Daniel, App-Screenshots mit Dongle-2):** Handy-Ping „-“ (n = 0). Ursache: `main.rs`
  übernahm `phone_keepawake_ms` und `phone_tcp_quickack` nicht in `phone_keepawake::INTERVAL_MS` bzw.
  `phone_tcp::QUICKACK` (nur `usb_gadget_write_pipelined` und `latency_stats` wurden gesetzt). In Dongle-2
  sind daher Keepawake und Quickack wirkungslos. Fix = Patch 0009 (buildroot main 528c0fa, ACP b49efd9),
  Reihe 0001–0009 per `git am` auf 35a266d geprüft. Gemessen mit Dongle-2: Funk je Nachricht p90 3–6 ms,
  USB-Schreiben p90 0,06 ms, USB-Stau max. 1, TCP-RTT p90 20–27 ms (enthält das verzögerte ACK des Handys).
  App: erstes „Lesen“ endete mit ECONNABORTED (tote Brückenverbindung aus der Warteschlange), App 1.0.52
  wiederholt bis zu dreimal.
- **Dongle-3** (10.12., auf Daniels Karte „Jetzt bauen“): ACP b49efd9, buildroot 528c0fa (+ 0009), Lauf 48497899072
  → `dongle-3-20261210` (dev), `aaw1-cs317-dongle-3.swu`, 35 400 704 B,
  SHA-256 `0d111fa1287f844e2ed3bb784380bf994daeb068d7bc490236f9d6952245d955`; `/etc/image-version` geprüft.
- **Doze widerlegt (10.12., Log-Thread, `fahrten-auswertung/test-20261210-0906-auswertung.md`):** RC64 plat
  Radio↔Handy median 6 ms, ruhiges Bild 8 ms, gemessen mit Dongle-2, also ohne Keepawake-Ping. Die 75 ms
  Touch→Antwortbild entstehen im Handy (Rendern/Encoder). Folge: S92 Tune v3 setzt `phone_keepawake_ms = 0`
  (buildroot main 6a4ad76), App-Profil „Maximal“ ebenfalls 0; Dongle-3 behält 25 ms für eine Gegenprobe
  (phone_rtt am Dongle). Gesammelt für Dongle-4: 0010 plain_link `rd=`/pr-Reset, Tune v3.
- **GET /sysinfo (0011, 10.12., Daniels Wunsch „in Dev immer sehen“):** CPU-Takt cur/max/HW-max, Governor,
  Regler-Spannungen (`/sys/class/regulator/*/microvolts`), CPU-Last gesamt (`/proc/stat`-Delta) und von
  aa-proxy-rs (`/proc/self/stat`), Thermalzonen, RAM, Laufzeit, cpuidle-Zustände, `dhd_idletime`, WLAN per
  `iw dev <iface> info` / `station dump` (Band, Kanal, tatsächliche Breite, Signal, Bitraten, Retries).
  App 1.0.52 zeigt das; im Dev-Kanal automatisch beim AA-Start und live alle 10 s. Patchnummern 0012–0015
  reserviert der Thread für Cargo-Feature-Schalter (media/overlay/companion-bt/web-ui).
