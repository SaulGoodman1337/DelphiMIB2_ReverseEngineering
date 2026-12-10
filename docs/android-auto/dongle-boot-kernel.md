# Dongle CS317: Boot und AA-Verbindung beschleunigen, Kernel-Bewertung

Stand 10.12.2026, Thread „Dongle-Boot und AA-Verbindung beschleunigen“ (Daniel: „rasend schneller Boot und
Verbindung zu AA-Radio, das hat jetzt Prio“; Boot-Mitschnitt per SSH entfällt, „mach es ohne“).
Gerät: AAWireless 1, Board CS317, Rockchip RV1109 (2× Cortex-A7, 1512 MHz bei 800 mV), eMMC, AP6255
(BCM4345 rev 6, WLAN über SDIO + BT über UART0 mit 1,5 MBaud). Quellen: Fork `SaulGoodman1337/buildroot`
(Board `aaw1-cs317`), Kernel `cpebit/kernel` f7f6605 (Rockchip-BSP 4.19.111), U-Boot `cpebit/u-boot`
c87f1c8, aa-proxy-rs 35a266d plus Patchreihe `external/package/aa-proxy-rs/0001–0022`.

Umgesetzt auf buildroot `main` 8d60bf3 (Branch `dongle-boot`), ACP-Submodul `dongle/buildroot`,
**für Dongle-4 gesammelt, nicht gebaut**, Kanal dev.

## 1. Bootablauf aus den Quellen

| # | Phase | Was passiert | Quelle |
|---|---|---|---|
| 1 | Bootrom → TPL/SPL | `idblock.bin` bei 32 KiB der eMMC, DDR-Init | `genimage.cfg` |
| 2 | U-Boot | FIT `uboot.img` bei 8 MiB, `CONFIG_BOOTDELAY=-2` (keine Wartezeit, nicht unterbrechbar), A/B über Env `bootpart`, `upgrade_available`, `bootcount`/`bootlimit`, `altbootcmd` → andere Partition | `board/common/uboot/fragments/bootdelay.fragment`, `fw_env.config` (Env 0x3f0000/0x3f8000) |
| 3 | boot.scr | lädt zImage + DTB aus `/boot` der aktiven Rootfs-Partition | `board/aaw1-cs317/boot.cmd` |
| 4 | Kernel 4.19 | LZ4-zImage, bcmdhd fest eingebaut (`WIFI_LOAD_DRIVER_WHEN_KERNEL_BOOTUP`, Firmware-Download über SDIO beim Boot), PREEMPT, HZ 300 | `board/aaw1-cs317/kernel.config` |
| 5 | overlay_init | mountet `/data`, Factory-Reset/Restore, Overlay auf `/etc` und `/var` (obere Ebene auf der eMMC), dann BusyBox-init | `rootfs_overlay/etc/overlay_init` |
| 6 | rcS | **alle S??-Skripte nacheinander**, jedes blockiert das nächste | `rootfs_overlay/etc/init.d/rcS` |
| 7 | aa-proxy-rs | BT-Init (bluer, wiederholt im 1-s-Takt bis hci0 da ist) → USB-Gadget-Init (FunctionFS) → BT-Connect zum bekannten Handy (HSP-AG `connect_profile`) → Handy öffnet RFCOMM „AA Wireless“ (Kanal 8) → `WifiStartRequest`/`WifiInfoResponse` → Handy geht ins WLAN (Scan, 4-Way-Handshake, DHCP) → TCP 5288 → **erst dann** USB zum Radio (`change_usb_order=false`) → Radio: AOA GET_PROTOCOL/Strings/Start → Accessory-Gadget → „Starting to proxy data“ | `src/main.rs` `tokio_main`, `src/bluetooth.rs` `aa_handshake`, `src/proxy.rs` `io_loop` |

Wichtig für jede Änderung:

- **U-Boot und seine Env werden von swupdate nicht geschrieben.** `sw-description` schreibt nur `rootfs.ext4`
  nach p1/p2 und setzt `bootpart`/`upgrade_available`. Hebel in U-Boot (Falcon/SPL-Direktstart, Rockchip
  „fast boot“) gingen nur per Vollflash mit `rkdeveloptool` und gefährden den A/B-Rückfall. Nicht angefasst.
- `/var/log` ist im Buildroot-Skelett ein Symlink auf `/tmp` (tmpfs). Syslog, aa-proxy-Log und hostapd-Log
  liegen im RAM, obwohl `/var` als Overlay auf `/data` liegt.
- `/etc` liegt als Overlay auf `/data`: Jede Schreiboperation in `/etc` ist ein eMMC-Schreibzugriff (plus
  Copy-up beim ersten Mal). Eine geänderte Kopie unter `/data/etc/init.d` verdeckt ein Skript aus dem Image.

## 2. Gefundene Zeitfresser (Analyse der Quellen, Werte geschätzt)

| Stelle | Befund | Kosten pro Boot |
|---|---|---|
| hostapd-start v2 | prüft `state=ENABLED` nur **jede Sekunde**; eine abgelehnte Kanalbreite wartet die **vollen 8 s**, bevor 40 bzw. 20 MHz versucht wird | 0,5–1 s immer, 9–18 s wenn 80 MHz scheitert |
| rcS seriell | hostapd, dnsmasq, dropbear, swupdate laufen alle **vor** aa-proxy-rs (S93) | Summe aller Skripte vor S93 |
| S10brcm_patchram | wartet in 1-s-Schritten auf `/sys/bcm-dhd/chip` und `wlan0` | bis 1 s je Schleife |
| Konsole | `console=ttyS2,1500000`, kein `quiet`: printk schreibt synchron auf den UART (~150 KB/s) | 0,2–0,4 s |
| Kernel | Kamera/ISP/CIF, 5 Sensor-Treiber, DRM/DSI, MPP-Codecs, RGA, ALSA/ASoC, Touch, STMMAC, SFC-NAND/NOR eingebaut; DTS aktiviert `&sfc` ohne Pinctrl (Probe auf nicht vorhandenen SPI-Flash) | größeres zImage + Probes |
| BT-Connect zum Handy | Versuch bis **20 s** (`CONNECT_PROFILE_TIMEOUT`), 3 Versuche je Runde, Pause dazwischen verdoppelt sich bis **15 s** | bis 60 s + 15 s, wenn das Handy beim ersten Versuch noch nicht bereit ist |
| eMMC-Schreibzugriffe | S92 schrieb `config.toml` per `sed -i` bei **jedem** Boot neu, `--generate-system-config` schrieb `dnsmasq.conf` und `interfaces` bei jedem Boot | Flash-Verschleiß, Copy-up |
| USB zum Radio | wird erst nach dem kompletten Handy-Handshake eingeschaltet, Radio-Enumeration + AOA laufen nicht parallel | Enumeration + AOA (am Radio zu messen) |

## 3. Umgesetzt (Stufe 1, Dongle-4, Kanal dev)

| Hebel | Umsetzung | erwarteter Effekt |
|---|---|---|
| hostapd-start v3 | Polling 100 ms, Abbruch sofort wenn hostapd beendet ist, merkt sich die Breite, die hochkam (`/data/.cs317-ap-width`, nur bei Änderung geschrieben, Schlüssel = Optionen + Image-Version, ein neues Image probiert wieder breit) | −0,5…1 s, bei abgelehntem 80 MHz −8…17 s |
| AP im Hintergrund | `interfaces.in`: `hostapd-start &`, meldet `/run/ap-ready` bzw. `/run/ap-failed` | AP-Start überlappt mit BT/aa-proxy |
| Gate in aa-proxy-rs | Patch **0022**: `WifiStartRequest` wartet auf `AA_PROXY_AP_READY_FILE` (50-ms-Polling, max. 15 s); das Handy bekommt die Zugangsdaten nie vor dem AP | Parallelstart ohne Risiko eines fehlgeschlagenen WLAN-Joins |
| Reihenfolge | `S93aa-proxy-rs` → **S45**, `S92aa-proxy-tune` → **S44**, `S80dnsmasq` → **S41** (DHCP steht vor dem Handy-Join), `S94cpuidle` → **S12**; alte Namen S93/S80 bleiben als Stubs (start = nichts, stop/restart → neues Skript), damit das Paket-Skript nicht doppelt startet und SSH-Gewohnheiten weiter gehen | aa-proxy-rs startet vor dropbear/swupdate |
| Polling S10brcm_patchram | 100 ms statt 1 s | bis −1 s |
| Kernel `quiet` | `boot.cmd`; dmesg bleibt vollständig, nur die Konsole schweigt | −0,2…0,4 s |
| Kernel entschlackt | 50 Optionen aus (Kamera/ISP/CIF/Sensoren, DRM/Panel/Backlight, RGA2, MPP, ALSA/ASoC, GT1X, STMMAC, RK-SFC); MTD/UBI bleiben für swupdate | kleineres zImage, weniger Probes |
| BT-Connect schneller | S44 Tune **v4** einmalig: `bt_connect_attempt_timeout_secs=6`, `bt_connect_max_delay_secs=2` (Schlüssel werden in `main.rs` beim Start übernommen, geprüft) | Handy wird spätestens wenige Sekunden nach Erreichbarkeit gefunden statt bis 75 s |
| keine unnötigen eMMC-Schreibzugriffe | S44 `set_key` schreibt nur bei geändertem Wert; Patch **0021**: aa-proxy-rs schreibt generierte Netzwerk-Configs nur bei geändertem Inhalt | 0 Schreibzugriffe im Normalboot |
| WLAN-Threads RT-Priorität | `S11wlanprio`: `dhd_dpc`, `dhd_rxf`, dhd-Watchdog auf SCHED_FIFO 50 (nur wenn noch SCHED_OTHER), Schalter `WLAN_RTPRIO` | weniger Jitter bei voller CPU (siehe §5) |
| Boot-Diagnose (nur dev, nur RAM) | rcS schreibt Start/Ende jedes Skripts nach `/run/bootdiag.init`; `bootdiag` schreibt 10 s nach Beginn der ersten AA-Sitzung `/tmp/aa-proxy-bootdiag.log` (Phasentabelle in Sekunden ab Kernelstart: Kernel-Meilensteine, jedes init-Skript, hostapd-Schritte, hostapd-Ereignisse AP-ENABLED/STA-CONNECTED/4-Way, aa-proxy-Phasen BT/RFCOMM/WLAN-Stufen/TCP/AOA/Proxy; danach fw_printenv, dmesg, Syslog, aa-proxy-Log, ps, lsmod, IRQs, Thread-Prioritäten). Patch **0020** `GET /bootdiag`; auch in `GET /download`. App 1.0.52 holt ihn pro AA-Sitzung über Brücke 9999 und legt ihn in den Log-Export unter `dongle/`. Stabil-Bau entfernt bootdiag und wlanstats (build-dongle.yml) | ab dem ersten Boot von Dongle-4 echte Zahlen ohne SSH |

A/B-Rückfall und Flash-Weg: unverändert. `S80swupdate`, `S50dropbear` und `S99bootcount-reset` laufen
weiter; bootcount-reset bestätigt den Boot wie bisher am Ende von rcS.

## 4. Stufe 2 (nach den ersten Bootberichten von Dongle-4)

1. **`change_usb_order=true`** testen (nur Config, kein Bau): Radio-Enumeration und AOA laufen während
   des Handy-Handshakes. Risiko: das Radio sitzt im Accessory-Modus ohne Antwort auf seine
   Versionsanfrage, bis das Handy da ist; ob der MIB2-Stack dabei abbricht, zeigt nur der Test.
2. **S10brcm_patchram entkoppeln**: Warten auf die dhd-Probe blockiert dbus, bluetoothd und alles danach.
   Wenn der Bericht dort > 0,5 s zeigt, wird das Warten in den Hintergrund verlegt.
3. Kernel weiter: `initcall_debug` einmalig im Dev-Bau, dann die langsamsten Initcalls gezielt.
4. dropbear/swupdate erst nach der AA-Sitzung starten (spart CPU in der heißen Phase).
5. `dongle_mode`: bewertet der Thread „aa-proxy abspecken“.

## 5. Kernel-Bewertung (Daniel: „besten Kernel für das Gerät evaluieren, RT hat hier bestimmt auch Vorteile?“)

### Optionen

| Option | Stand der Unterstützung | Ampel |
|---|---|---|
| **A. Rockchip-BSP 4.19 (cpebit) behalten und ausreizen** | läuft, OPP 1512 MHz/800 mV, bcmdhd mit `config.txt` (US/0), `dhd_idletime=0`, alle Dongle-Funktionen getestet | 🟢 **empfohlen** |
| B. Neueres Rockchip-BSP (5.10/6.1) | gibt es für RV1126/RV1109 **nicht**: Rockchips SDK für RV1126/RV1109 bleibt bei 4.19; Kernel 6.1 gibt es nur für den neuen, anderen Chip **RV1126B** (arm64) | 🔴 |
| C. Mainline **6.18 LTS** + OpenWrt-RV1126-Patches | Mainline hat `rv1126.dtsi`/Pinctrl/Clock, USB2-PHY+DWC3, cpufreq, TSADC und hwrng nur als Downstream-Patches in OpenWrt (seit Okt. 2026 auf 6.18 gemergt). WLAN wäre brcmfmac statt bcmdhd, BT über `hci_uart`/`btbcm` (serdev) statt brcm_patchram. aa-proxy-rs nutzt reines FunctionFS (AOA im Userspace), braucht also kein Android-`f_accessory` | 🟡 machbar, großer Port |
| D. Mainline **7.1+** mit PREEMPT_RT | RT für 32-Bit-ARM ist erst ab Linux 7.1 in Mainline; Voraussetzung ist der Port aus C | 🟡/🔴 |
| E. 4.19-BSP + altes 4.19-rt-Patchset | Patchset gegen Vanilla-4.19, Rockchip-BSP weicht stark ab, bcmdhd ist nicht RT-geprüft | 🔴 |

### Was ein neuer Kernel bringen würde und was nicht

- **Boot-Zeit:** Ein Mainline-Kernel bootet nicht von sich aus schneller. Die Zeit hängt an Konfiguration,
  Probes und dem WLAN-Firmware-Download; das ist in A mit §3 bereits adressiert.
- **WLAN:** brcmfmac in AP-Mode mit 80 MHz geht auf BCM43455 (Raspberry-Pi-Erfahrung), braucht aber eine
  passende CLM-Blob-Datei und `regdb`. Unser gelöstes Ländercode-Problem (bcmdhd `config.txt` US/0) und
  `dhd_idletime=0` müssten neu gelöst bzw. als Treiberpatch nachgebaut werden. Latenzvorteil gegenüber dem
  getunten bcmdhd ist nicht belegt.
- **Risiko:** DTS für CS317 komplett neu (pwm-Regler, OPP-Tabelle mit 800 mV, SDIO-Pwrseq, WLAN-OOB-IRQ,
  BT-serdev, LEDs, DWC3 Peripheral). Ohne seriellen UART wäre ein nicht bootender Kernel blind; Rückfall
  nur über bootcount (5 Fehlstarts mit `upgrade_available=1`, also bis zu 5× Strom aus/an).

### PREEMPT_RT: Vorteil für diesen Dongle?

Kurz: **messbar kaum.** Begründung mit den Messwerten von Dongle-2/-3 (siehe
[dongle-latenz-ausreizen.md](dongle-latenz-ausreizen.md), [latenz-gesamtkette.md](latenz-gesamtkette.md)):

- Der Kernel ist bereits `PREEMPT` (vollständig unterbrechbar außerhalb von Spinlocks). Die
  Scheduling-Latenz liegt damit im Bereich unter 1 ms; PREEMPT_RT drückt den **schlechtesten Fall** auf
  etwa 50–100 µs.
- Gemessen addiert der Dongle: Zusammensetzen eines Frames p90 3–6 ms (das ist Warten auf WLAN-Fragmente,
  keine CPU-Wartezeit), USB-Schreiben 0,06 ms, CPU-Last unter AA ≤ 34 %. Die Streuung (Verspätung p99 39 ms)
  entsteht in Luftschnittstelle und Handy. RT verkürzt keinen dieser Anteile.
- RT kostet auf 2× A7 Durchsatz (Spinlocks werden schlafende Locks, Interrupts laufen als Threads) und
  verlangt sauber gesetzte Prioritäten, sonst kann die Latenz sogar steigen.
- Der Teil von RT, der hier etwas bringen kann (Treiberarbeit vor Userspace priorisieren), geht auch
  **ohne RT-Kernel**: bcmdhd arbeitet ohnehin in Kernel-Threads (`dhd_dpc`, `dhd_rxf`). Die bekommen jetzt
  SCHED_FIFO (`S11wlanprio`, §3). Ob das sichtbar wird, zeigen `latency_stats` im Vergleich `WLAN_RTPRIO=0`
  gegen 50.

Nachtrag 10.12. (Daniel: „erstmal auf 4.19 BSP bleiben“, Mainline separat prüfen): Prüfung von Linux 7.3.8
samt Patch-Liste in [dongle-kernel-mainline.md](dongle-kernel-mainline.md).

### Empfehlung

🟢 Bei A bleiben und ausreizen (§3 umgesetzt, §4 nach Messung). 🟡 C nur als getrennter Versuchszweig,
wenn Daniel einen UART-Adapter am Dongle anschließen kann und Wartbarkeit/aktuelle Treiber das Ziel sind,
nicht Latenz. 🔴 B und E. RT (D) erst, wenn C läuft und eine Messung zeigt, dass Scheduling-Spitzen einen
Anteil haben.

Quellen: OpenWrt PR 25769 (RV1126-Downstream-Patches auf 6.18, gemergt 13.10.2026)
https://github.com/openwrt/openwrt/pull/25769 · RT auf 32-Bit-ARM ab Linux 7.1
https://phoronix.com/news/linux-7.1-arm-rt · 6.18 als LTS
https://phoronix.com/news/linux-6.18-lts-6.12-6.6-extend · RV1126B-BSP mit Kernel 6.1
https://wiki.seeedstudio.com/recamera_pro_bsp_source_overview/ · Rockchip-USB-Leitfaden (RV1126: DWC3)
https://github.com/mfkiwl/rk-open-docs/blob/master/USB/Rockchip_Developer_Guide_USB_EN.md

## 6. Was Daniel nach dem Einspielen von Dongle-4 tun muss

Nichts zusätzlich: AA einmal normal starten, die App holt den Bootbericht selbst. Für die Auswertung den
Log-Export der App schicken (enthält `dongle/bootdiag-*.txt`). Für den RT-Vergleich optional per SSH
`WLAN_RTPRIO=0` in `/etc/default/cs317-tune` setzen, eine Fahrt, wieder 50.
