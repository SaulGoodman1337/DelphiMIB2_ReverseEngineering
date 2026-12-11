# Fahrt 11.12.2026 07:48–08:03 (SD-77, RC64-AA7I, App 1.0.5x, Dongle-4 → Dongle-5, Pixel 8 Pro)

Quelle: Daniels Log-Export `mib2-logs-20261211-080331.zip` (170 Dateien, 25,9 MB entpackt: Radio `log/`,
Handy `handy/debug*.log`, Dongle `dongle/bootdiag-*.txt`). Logs im privaten Repo
`Mib2DelphiAppconnect60fpsmod/logs/test-20261211-0803/` (ohne `pers-*`, ohne `btdts/`, ohne Handy-GPS).
`export-fehler.txt`: logpack brach mit `tar rc=2` ab (überlanger Pfad, `gps.log`/`jitter.log` während des Lesens
gewachsen), die App hat auf Einzeldateien umgeschaltet; es fehlt dadurch nichts, was hier gebraucht wird.

Daniels Meldung: **Bild- und Tonaussetzer** in Android Auto.

## 1. Ergebnis

Die Aussetzer kommen vom **Dongle-5**, nicht vom Radio und nicht vom Handy. Dongle-5 lief auf
**2,4 GHz Kanal 6 (20 MHz)** statt auf 5 GHz Kanal 36. Grund: Die Daten-Partition `/data` (mmcblk0p3) ließ sich
unter dem BSP-Kernel 4.19 nicht einhängen (ext4 `ORPHAN_PRESENT`, hinterlassen vom Mainline-Testkernel). Dadurch fehlte
die gespeicherte `config.toml` mit dem Band, und aa-proxy-rs hat das Band zu früh erkannt (Abschnitt 4).

## 2. Zeitachse (Handy-Uhr = MEZ; Radio-Uhr ging ~9 min nach, Radio-Laufzeit aus jitter/plat)

| MEZ | Ereignis | Beleg |
|---|---|---|
| ≈07:42 | Radio startet (b27, Radiouhr 07:33:31) | `boot.old.log:4050`, Radio-Laufzeit 0 |
| 07:48:15 | AA verbunden über **Dongle-4** = Sitzung 1 (Radio-Laufzeit 70 s) | `handy/debug.1.log`, `aatrace.log` B 0.468 |
| 07:51:01–07:51:17 | App spielt `dongle-5-20261210` über Brücke 9997 ein, AA getrennt 07:51:21 | `handy/debug.1.log` |
| ≈07:52 | Dongle-5 erster Start (Probestart Slot 2, bootcount 1/3) | `bootdiag-20261211-075411`, Syslog `ab-boot` |
| 07:52–07:54 | Kopplung neu (Pixel kennt den Dongle nicht mehr, Zahlenvergleich 565419) | ebd. aa-proxy-rs.log |
| 07:53:55 | AA verbunden über **Dongle-5** = Sitzung 2 (Fahrt) | `aatrace.log` B 340.734 |
| 08:03:18 | AA getrennt, Dongle startet neu (Zündung), 08:03:32 wieder verbunden = Sitzung 3 (Stand, Log-Export) | `handy/debug.log`, `bootdiag-20261211-080349` |

Die drei Sitzungen liegen in einem einzigen AndroidAuto-Prozess, das Radio ist nicht abgestürzt (`crash.log` ohne
`#CRASH`). Damit ist ein direkter Vergleich gleiches Radio / gleiches Handy / anderer Dongle möglich.

## 3. Messung am Radio (kette_eval.py, je Sitzung getrennt)

| | Sitzung 1, Dongle-4 (5 GHz) | Sitzung 2, Dongle-5 (2,4 GHz), Fahrt | Sitzung 3, Dongle-5, Stand |
|---|---|---|---|
| Bilder | 5214 | 6058 | 2522 |
| Bildverspätung Median / p90 / p99 / max | 13 / 20 / **34** / 55 ms | 25 / 82 / **876** / 2635 ms | 26 / 98 / **1141** / 1812 ms |
| Bilder > 50 ms zu spät | 0,06 % | **22,4 %** | **24,3 %** |
| Ping Radio↔Handy (plat k=2) Median / p99 / max | 5 / 15 / 17 ms | 20 / 431 / **1308** ms | 24 / 304 / 500 ms |
| Touch → erstes Bild (tlat) Median / p99 | – | 28 / 925 ms | – |

- Der Ping (RC64 `plat`) misst nur den Transport Radio↔Dongle↔Handy ohne Rendern. Er steigt mit Dongle-5 um den
  Faktor 4 im Median und um den Faktor 30–80 in den Spitzen. Bildverspätungen von 0,9–2,6 s sind sichtbare Standbilder;
  der Ton läuft über dieselbe TCP-Verbindung und reißt bei denselben Lücken ab.
- Sitzung 3 war im Stand und zeigt dasselbe Bild. Fahren, Ort oder Geschwindigkeit sind nicht die Ursache.
- Radio-Seite unauffällig: Dekodieren 3–4 ms (`profile.log`), keine Abstürze. Das Handy ist auch dasselbe wie in Sitzung 1.
- Handy-Seite: Der „WLAN direkt“-Scan (3 × /24, alle 60 s) und die fehlschlagenden Local-Only-Hotspot-Versuche laufen in
  Sitzung 1 genauso (`debug.1.log` 07:48–07:51) und scheiden aus.

## 4. Ursache auf dem Dongle

1. **/data nicht eingehängt.** dmesg beider Dongle-5-Starts:
   `EXT4-fs (mmcblk0p3): couldn't mount RDWR because of unsupported optional features (10000)`.
   0x10000 ist ext4 `RO_COMPAT_ORPHAN_PRESENT`. Das Merkmal gibt es nur zusammen mit `orphan_file`, das mke2fs ≥ 1.47
   standardmäßig setzt (buildroot e2fsprogs 1.47.3, genimage `use-mke2fs`). Ein Kernel ab 5.15 (Mainline-Test 7.3.8)
   nutzt die Orphan-Datei und lässt `ORPHAN_PRESENT` nach Stromausfall stehen; 4.19 kennt das Merkmal nicht und verweigert
   den Mount. Am 10.12. 20:23 (Dongle-4) war mmcblk0p3 noch eingehängt („recovery complete“).
   Folgen: `/etc`- und `/var`-Overlay liegen im leeren Ordner `/data` des Root-Dateisystems. Alle Tune-Stufen v1–v6
   laufen erneut (Syslog `cs317-tune: v1 … v6`), die Bluetooth-Kopplung ist weg (manuelle Kopplung heute früh).
2. **2,4 GHz.** In der vom Image erzeugten `config.toml` stehen `band`, `channel` und `wifi_version` nur auskommentiert
   (`src/bin/generate_config.rs`: „generated at runtime on the actual device“). aa-proxy-rs ermittelt sie dann in
   `AppConfig::default()` per `iw list` (`src/config.rs:1255–1273`). Das passiert in `S39cfg-prepare`
   (`aa-proxy-rs --generate-system-config`, 1,63–1,76 s), die WLAN-Firmware läuft aber erst ab 2,86 s
   (`dhd_bus_devreset: == WLAN ON ==`). Vorher meldet bcmdhd nur das 2,4-GHz-Band, also `band = "2.4"`, `channel = 6`,
   hostapd `hw_mode=g` (dmesg `wl_cfg80211_set_channel … target channel(6)`, aa-proxy „Wi-Fi channel width: 20 MHz“).
   Mit Dongle-4 stand in der gespeicherten Config `band = "5"` (vom Speichern über Weboberfläche/App, das den später
   erkannten Wert schreibt), deshalb lief er auf Kanal 36 (dmesg 20:23: `target channel(36)`).
3. Warum 2,4 GHz so schlecht ist: Der AP6255 teilt sich die Antenne zwischen WLAN 2,4 GHz und Bluetooth (Koexistenz,
   Zeitscheiben), dazu kommen das Radio-WLAN „VW WLAN 0935“ auf Kanal 1 (`wlanap.log`) und das Bluetooth des Handys im
   selben Band.

## 5. Fixes (gesammelt für Dongle-6, nicht gebaut)

| Fix | Stand |
|---|---|
| `userdata-fsfix` vor dem Mount (e2fsck bei ORPHAN_PRESENT, `tune2fs -O ^orphan_file`), e2fsprogs im Image, rootfs/userdata ohne orphan_file | buildroot main b7ec058 (Thread „Mainline-Kernel 7.3.8“), siehe `docs/android-auto/dongle-kernel-mainline.md` §10.5e |
| `cs317-defaults.toml`: `band = "5"`, `channel = 36`, `wifi_version = 5` (Image-Config und frisches /data) | buildroot main 15d5875 |
| Tune-Skript `S44aa-proxy-tune` → `S38aa-proxy-tune` (vor S39cfg-prepare), v7 setzt das Band, wenn es fehlt oder der Rückfall 2.4/6 eingetragen ist; Handwahl bleibt | buildroot main 15d5875, `tests/tune-v7-test.sh` 10/10 |
| bootdiag: Abschnitt „/data und WLAN-Band“ (Mount, ext4-Features, userdata-fsfix, hostapd hw_mode/channel, Config) und EXT4-/Kanal-Zeilen in den Phasen | buildroot main 15d5875 |

Hinweis: `tests/ab-boot-test.sh` meldet in dieser Umgebung 18 Fehler, auch auf dem unveränderten Stand 964eadb
(Umgebung, nicht diese Änderung).

## 6. Bis Dongle-6 (Daniel)

- Sofort-Abhilfe ohne neues Image: In der Dongle-Weboberfläche oder der App das Band auf 5 GHz / Kanal 36 stellen und
  speichern, dann Dongle neu starten. Das schreibt in die Ersatz-Config im Root-Dateisystem und hält bis zum nächsten
  Image. /data selbst bleibt bis zur Reparatur durch `userdata-fsfix` ausgehängt.
- ML-2 (Mainline 7.3.8) kann `ORPHAN_PRESENT` nach jedem Stromausfall wieder setzen, solange `orphan_file` auf /data
  aktiv ist. Erst ein Image mit `userdata-fsfix` (Dongle-6 oder ML-3) entfernt das Merkmal dauerhaft.
