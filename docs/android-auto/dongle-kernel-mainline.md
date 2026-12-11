# Dongle CS317: Ist der neueste Mainline-Kernel möglich? Nötige Treiberpatches

Stand 10.12.2026. Thread „Dongle-Boot und AA-Verbindung beschleunigen“.

Daniels Entscheidung vom 10.12. um 11:04: „erstmal auf 4.19 BSP bleiben. Neuster Stable/Mainline Linux kernel separat prüfen ob es für uns möglich ist. Nötige treiberpatches evaluieren“.

Dieses Dokument ist **reine Machbarkeitsprüfung**. Es wurde nichts gebaut und nichts geflasht. Das Image bleibt auf dem Rockchip-BSP 4.19, wie in [dongle-boot-kernel.md](dongle-boot-kernel.md) §5 beschrieben.

## 1. Ergebnis in einem Satz

**Linux 7.3.8 (Stable) ist für den CS317 machbar.** Mainline bringt Takt, Pinctrl, Power-Domains, eMMC/SDIO, UART, PWM, Watchdog, SARADC, brcmfmac (BCM43455) und hci_bcm (BCM4345C0) bereits mit. Es fehlen vier Pflichtbausteine:

1. USB-OTG im Peripheral-Modus: inno-usb2-PHY und DWC3-Knoten für den RV1126.
2. Der 32-kHz-Takt-Mux `CLK_32K_IOE` für WLAN/BT.
3. Die cpufreq-Freigabe für den RV1126.
4. Ein neuer Board-DTS für den CS317.

Für 1 und 3 gibt es fertige Patches aus OpenWrt (gegen 6.18). Sie lassen sich bis auf triviale Kontext-Hunks direkt auf 7.3.8 anwenden (geprüft, §4). Patch 2 und den DTS (4) müssen wir selbst schreiben. Empfohlen dazu: ein brcmfmac-Patch für `idletime` als Ersatz für `bcmdhd.dhd_idletime=0` und TSADC (Thermik).

PREEMPT_RT ist in 7.3 für ARM32 offiziell verfügbar (`ARCH_SUPPORTS_RT` in `arch/arm/Kconfig`).

## 2. Versionen (kernel.org, 10.12.2026)

| Zweig | Version | Bemerkung |
|---|---|---|
| Mainline | 7.4-rc6 | Release vermutlich Mitte/Ende Dezember |
| **Stable** | **7.3.8** | Ziel dieser Prüfung, PREEMPT_RT für ARM32 ab 7.1 enthalten |
| Longterm | 6.18.67 | Basis der OpenWrt-RV1126-Patches, ohne RT für ARM32 |
| Longterm | 6.12.121 / 6.6.164 / 6.1.194 | ältere RV1126-Unterstützung, nicht interessant |

Präzedenz im eigenen Buildroot-Fork: Das Upstream-Board `radxa03w` (RK3566) läuft bereits auf Mainline 6.18.18 mit `CONFIG_PREEMPT_RT=y`. Die rpi-Boards nutzen brcmfmac im AP-Modus mit aa-proxy-rs. Mainline plus brcmfmac plus RT ist für aa-proxy-rs also kein Neuland, nur der RV1109 ist es.

## 3. Hardware des CS317 gegen Linux 7.3.8

Quelle für den CS317: BSP-DTS `rv1109-cs317.dts` (cpebit/kernel f7f6605). Quelle für Mainline: Linux v7.3.8 (`git.kernel.org/.../stable/linux.git`, Tag v7.3.8), geprüft im Quelltext.

| Block am CS317 | BSP 4.19 | Linux 7.3.8 | Lücke |
|---|---|---|---|
| SoC-Grundlage (GIC, Arch-Timer, rk-timer, PSCI-SMP) | ja | ja, `rv1126.dtsi` + `rv1109.dtsi` (2 Kerne) | keine. PSCI kommt aus dem Rockchip-TEE im U-Boot-FIT, wie heute |
| CRU/PMUCRU-Takte | ja | ja, `clk-rv1126.c` (inkl. ARM-PLL-Raten bis 1608 MHz, 1512 MHz vorhanden) | **`CLK_32K_IOE` fehlt** (PMUGRF-Mux xin32k ↔ clk_rtc32k, der den 32-kHz-LPO für AP6255 auf den Pin legt) → eigener Patch P2 |
| Pinctrl, GPIO | ja | ja, `rv1126-pinctrl.dtsi` | keine |
| Power-Domains, IO-Domains | ja | ja (`pm-domains.c`, `io-domain.c` mit rv1126) | PD_USB fehlt, kommt mit OpenWrt 170-07 |
| eMMC (HS200, 8 Bit) | ja | ja, dw_mmc-rockchip mit Phasen-Takten `emmc_drv/emmc_sample` | keine |
| SDIO für WLAN (BSP: SDR104 200 MHz) | ja | ja, Tuning über `sdio_sample`. Andere Mainline-RV1109-Boards: relfor-saib mit SDR104 bei 100 MHz, Sonoff/Alientek bei 25 MHz | Takt im Versuch ermitteln (Ziel 100–150 MHz, siehe §6) |
| WLAN AP6255 (BCM43455 rev 6) | bcmdhd (Rockchip) | **brcmfmac** (`BRCMF_FW_CLM_DEF(43455, "brcmfmac43455-sdio")`) | Firmware liegt schon im Image: rkwifibt verlinkt `/lib/firmware/brcm/brcmfmac43455-sdio.bin` → Cypress 7.45.100.18 und `.txt` → nvram. Ländercode über DT `brcm,ccode-map` statt `config.txt`. Kein `idletime`-Parameter → Patch P5 |
| BT (BCM4345C0 an UART0, 1,5 MBaud) | brcm_patchram_plus (Userspace, S10) | **hci_bcm** (serdev), btbcm kennt `BCM4345C0` (0x6119) | `BCM4345C0.hcd` als `/lib/firmware/brcm/BCM4345C0.hcd` verlinken. S10brcm_patchram entfällt |
| USB-OTG → Radio (DWC3 Peripheral, FunctionFS) | ja | **nein**: inno-usb2 ohne `rockchip,rv1126-usb2phy`, kein DWC3-Knoten in `rv1126.dtsi` | OpenWrt 170-01…07 (P1). DWC3-Core und FunctionFS sind Mainline-Standard, aa-proxy-rs braucht kein Android-`f_accessory` |
| CPU-DVFS (pwm-regulator, 1512 MHz bei 800 mV) | ja (Patches OPP950 + uv800) | cpufreq-dt kann es, aber `rockchip,rv1126` fehlt in der Allowlist von `cpufreq-dt-platdev.c`, und `rv1126.dtsi` hat keine OPP-Tabelle | OpenWrt 174-01 (1 Zeile) + eigene OPP-Tabelle im Board-DTS (P3/P4). **Nicht** die OpenWrt-OPPs übernehmen: die haben `opp-microvolt` max 1000000, genau der Fehler, der im BSP die DVFS lahmgelegt hat (vdd_arm max 950000) |
| Thermik (TSADC) | ja | `rockchip_thermal.c` ohne rv1126 | OpenWrt 171-01…04 (empfohlen) |
| OTP, HW-RNG | ja | ohne rv1126 | OpenWrt 188-01…03 / 179-08…10 (optional; `cpuid#` liefert schon U-Boot) |
| Watchdog, SARADC, PWM, UART, LEDs, Tasten | ja | ja | keine |
| SFC (SPI-Flash) | Probe ins Leere | `rockchip,sfc` vorhanden | im DTS **aus** lassen, der CS317 hat keinen SPI-Flash |
| Kamera/ISP/NPU/VPU/RGA/Ton | im BSP vorhanden, für uns aus | teils über OpenWrt | nicht nötig |

Kontrolle: Der BSP-Property `vup-gpios` am u2phy0 wird vom BSP-Treiber gar nicht gelesen (in `phy-rockchip-inno-usb2.c` kein Treffer). `rockchip,vbus-always-on` ist BSP-spezifisch. In Mainline genügt `dr_mode = "peripheral"`, weil der Dongle seinen Strom (VBUS) immer vom Radio-USB bekommt.

## 4. Patch-Liste mit Prüfergebnis gegen 7.3.8

Die OpenWrt-Patches stammen aus `openwrt/openwrt` `target/linux/rockchip/patches-6.18` (Stand a16b5d8, 10.12.2026). Sie wurden der Reihe nach mit `git apply` auf v7.3.8 angewendet.

| Nr. | Patch | Quelle | Ergebnis auf 7.3.8 | Status |
|---|---|---|---|---|
| P1 | 170-01 inno-usb2 OTG-Bypass | OpenWrt | sauber | **Pflicht** |
| P1 | 170-02 inno-usb2 Host-SM ohne Linestate | OpenWrt | sauber | Pflicht |
| P1 | 170-03 DT-Binding usb2phy rv1126 | OpenWrt | 1 Hunk Kontext (yaml), trivial | Pflicht (nur Doku) |
| P1 | 170-04 inno-usb2 ohne Charger-Detect-Register | OpenWrt | sauber | Pflicht |
| P1 | 170-05 inno-usb2 rv1126-Unterstützung | OpenWrt | sauber | Pflicht |
| P1 | 170-06 DT-Binding dwc3 rv1126 | OpenWrt | sauber | Pflicht |
| P1 | 170-07 DTS: PD_USB, u2phy0/1, `usb_otg` (DWC3, HS) | OpenWrt | sauber | Pflicht |
| P2 | clk: rv1126 `CLK_32K_IOE` als MUXGRF auf PMUGRF_SOC_CON0 Bit 0 (+ ID in `rockchip,rv1126-cru.h`) | **eigen**, Vorlage BSP `clk-rv1126.c` Z. 357 | ca. 15 Zeilen | **Pflicht** für WLAN/BT-LPO. Ohne LPO laufen Sleep und Takt des BCM43455 falsch |
| P3 | 174-01 cpufreq-dt-platdev: `rockchip,rv1126` | OpenWrt | 1 Hunk Kontext, 1 Zeile | Pflicht für DVFS |
| P4 | Board-DTS `rv1109-cs317.dts` (Mainline) | **eigen** | ca. 250 Zeilen | **Pflicht**, Inhalt §5 |
| P5 | brcmfmac: Modulparameter `idletime` (0 = SDIO-Bus nie schlafen lassen) | **eigen** | ca. 10 Zeilen in `sdio.c` (`bus->idletime = BRCMF_IDLE_INTERVAL` ist fest 1) | empfohlen, Ersatz für `bcmdhd.dhd_idletime=0` aus dem Latenzpaket |
| P6 | 171-01…04 TSADC rv1126 + Thermal-Zonen | OpenWrt | 171-03 1 Hunk Kontext (`rk_tsadcv9_*` existiert in 7.3 schon, nur Einfügestelle), Rest sauber | empfohlen |
| P7 | brcmfmac: DPC-Arbeit als RT-fähiger kthread_worker statt `alloc_ordered_workqueue(WQ_HIGHPRI)` | **eigen**, optional | ca. 40 Zeilen | nur nötig, wenn S11wlanprio unter Mainline greifen soll (Highpri-kworker sind nice −20, nicht FIFO) |
| P8 | 179-08…10 HW-RNG, 188-01…03 OTP | OpenWrt | 179-10 und 188-01 je 1 Hunk Kontext | optional |
| P9 | `hostapd`-Patch DS-Params-IE in 5-GHz-Beacons | Upstream-Fork, schon im Buildroot (orangepi-z2w, brcmfmac) | – | prüfen, ob er für brcmfmac generell gilt |

Nicht nötig sind alle Kamera-, ISP-, VPU-, NPU-, RGA-, Crypto-, I2C/SPI- und Audio-Patches von OpenWrt (172-xx bis 189-xx, ohne 179-08…10 und 188-xx).

Aufwand gesamt: P1/P3/P6/P8 sind Übernahme mit Kontext-Fixes (Stunden). P2/P5 sind klein (je unter 1 Stunde). P4 ist die eigentliche Arbeit (1–2 Tage inklusive Prüfen der Pinmux gegen den BSP-DTS). Danach folgt die Inbetriebnahme am Gerät mit UART.

## 5. Inhalt des Board-DTS (P4)

Alles aus dem BSP-DTS abgeleitet, Pins und GPIOs 1:1:

- `aliases`: `mmc0 = &emmc` (sonst kann sich die Nummerierung ändern; `boot.cmd` übergibt `root=/dev/mmcblk0p${bootpart}`), `mmc1 = &sdio`, `serial2 = &uart2` (Konsole ttyS2, 1,5 MBaud).
- `vdd_arm`: `pwm-regulator` an `pwm0` mit Periode 5000 ns, invertiert, 650–950 mV **unverändert** wie im BSP (kontinuierliches Mapping, Grenzen nie ändern), `cpu-supply` an cpu0/cpu1. `vdd_npu`/`vdd_vepu` fest an (Boot-Zustand).
- OPP-Tabelle 408…1512 MHz, `opp-microvolt` mit max **950000**, 1512 MHz bei 800 mV wie Kernel-Patch 0003 (uv800, Chip L4). Governor `performance` wie heute.
- `sdio_pwrseq` mit `reset-gpios = <&gpio1 RK_PD0 GPIO_ACTIVE_LOW>` (WL_REG_ON), `clocks = <&pmucru CLK_32K_IOE>` als `ext_clock` (braucht P2), Pinmux `rtc_32k` (GPIO0_A2 Funktion 1).
- `&sdio`: 4 Bit, `cap-sdio-irq`, `non-removable`, `keep-power-in-suspend`, `vqmmc` 1,8 V (vccio_sdio), `sd-uhs-sdr104`, `max-frequency` zunächst 100 MHz. Kindknoten `wifi@1 { compatible = "brcm,bcm4329-fmac"; interrupts-extended = <&gpio1 RK_PD1 IRQ_TYPE_LEVEL_HIGH>; interrupt-names = "host-wake"; brcm,ccode-map = "US-US-0", "DE-US-0"; }`. Die ccode-map ersetzt `config.txt` mit `ccode=US regrev=0` und damit unsere Lösung für das CN/38-Problem.
- `&uart0`: `uart-has-rtscts`, Kind `bluetooth { compatible = "brcm,bcm4345c5"; shutdown-gpios = <&gpio3 RK_PA5 GPIO_ACTIVE_HIGH>; host-wakeup-gpios = <&gpio3 RK_PA4 …>; clocks = <&pmucru CLK_32K_IOE>; clock-names = "lpo"; max-speed = <1500000>; }`. `brcm,bcm4345c5` ist dieselbe Wahl wie beim Raspberry Pi 3B+ (BCM4345C0). hci_bcm unterscheidet C0/C5 nur über die Chip-ID beim Firmware-Namen.
- `&u2phy0` + `u2phy0_otg` an, `&usb_otg { dr_mode = "peripheral"; }`; `u2phy1`/EHCI/OHCI aus (kein Host-Port nötig).
- `&emmc`: HS200 1,8 V, 8 Bit, `non-removable`.
- `gpio-leds` (5 LEDs, GPIO3_D2…D6), `gpio-keys` F15/F16 (GPIO3_D0/D1), `&saradc`, `&wdt`, `&pmu_io_domains` wie BSP, `&sfc` aus.

## 6. Folgen für Userspace und Image

| Stelle | Änderung unter Mainline |
|---|---|
| `boot.cmd` | `bcmdhd.dhd_idletime=0` → `brcmfmac.idletime=0` (mit P5). zImage und DTB weiter aus `/boot` der aktiven Rootfs-Partition, U-Boot unverändert |
| `S10brcm_patchram` | entfällt (hci_bcm lädt die hcd im Kernel). Spart den Userspace-Download und die Warteschleifen |
| `/system/etc/firmware/config.txt` | entfällt (DT `brcm,ccode-map`) |
| `S11wlanprio` | Thread-Namen anpassen: brcmfmac-DPC läuft als kworker `brcmf_wq/mmc1:0001:1`, SDIO-IRQ über OOB-GPIO. Mit P7 bekommt der Worker einen festen Namen und FIFO-Priorität. Unter PREEMPT_RT zusätzlich die IRQ-Threads `irq/NN-mmc1` und `irq/NN-brcmf_oob` priorisieren |
| `hostapd-start` | Teil „dhd country“ (liest dhd-Sysfs) ersetzen durch `iw reg get`. Breitenlogik bleibt (nl80211) |
| `bootdiag`, `GET /sysinfo` | dmesg-Muster von bcmdhd auf brcmfmac umstellen. `cpuidle` unter Mainline-RV1126 hat nur WFI, `S12cpuidle` wird wirkungslos |
| Kernel-Config | neu, aus `multi_v7_defconfig` abgespeckt (nur RV1126, brcmfmac fest eingebaut, hci_uart/BCM, DWC3 Peripheral, FunctionFS, LZ4, `quiet`) |
| swupdate, A/B, genimage | unverändert (Kernel+DTB liegen in der Rootfs-Partition) |

## 7. Risiken

1. **Keine Konsole, keine Rettung im Feld.** Wenn der neue Kernel nicht bootet, greift nur der U-Boot-bootcount (5 Fehlstarts mit `upgrade_available=1` → andere Partition). Das bedeutet bis zu 5× Strom aus/an. Für die ersten Versuche ist ein UART-Adapter an ttyS2 (1,5 MBaud, 1,8/3,3-V-Pegel prüfen) Pflicht.
2. **SDIO-Takt.** Die Mainline-RV1109-Boards fahren SDIO-WLAN mit 25 MHz (Sonoff/Alientek) oder 100 MHz SDR104 (relfor-saib). Bei 25 MHz/4 Bit (ca. 60–70 Mbit/s netto) braucht ein 50-KB-Videoframe etwa 6–7 ms über den Bus statt ca. 1 ms. Das wäre eine **messbare Verschlechterung**. Ziel ist SDR104 mit 100–150 MHz und funktionierendem Tuning. Das zeigt nur der Versuch.
3. **WLAN-Verhalten brcmfmac vs. getunter bcmdhd.** 80 MHz im AP-Modus funktioniert mit brcmfmac auf BCM43455 (Raspberry Pi), aber unsere bcmdhd-Erkenntnisse (Ländercode, `dhd_idletime`, Breiten-Fallback) müssen neu verifiziert werden. Ein Latenzgewinn ist **nicht** zu erwarten; eher Gleichstand bei sauberem Tuning.
4. **pwm-regulator-Mapping.** Mainline und BSP 4.19 verwenden denselben Upstream-Treiber (`pwm-regulator.c`, kontinuierlicher Modus). Die Spannung bei 1512 MHz muss trotzdem einmal per `regulator_summary` bzw. `/sys/kernel/debug/pwm` gegen den BSP verglichen werden, bevor uv800 gilt.
5. **Pflege.** Die OpenWrt-Patches sind nicht upstream. Jeder Kernel-Sprung bringt Rebase-Arbeit, das Board-DTS bleibt bei uns.

## 8. Was ein Mainline-Kernel bringt und was nicht

- **Bringt:** aktuelle Treiber und Sicherheitsfixes (4.19 ist seit 12/2024 EOL, das BSP friert ein), PREEMPT_RT optional, hci_bcm statt Userspace-Patchram (kürzerer Boot-Pfad zu `hci0`), brcmfmac mit nl80211-Standardverhalten, sauberer Abgleich mit dem Upstream-aa-proxy-Buildroot (radxa03w zeigt den Weg).
- **Bringt nicht:** messbar weniger AA-Latenz. Die Begründung steht in [dongle-boot-kernel.md](dongle-boot-kernel.md) §5: Die Latenz entsteht im Handy und auf der Funkstrecke, PREEMPT läuft schon. Auch kein automatisch schnellerer Boot; dafür sind Config und Probes entscheidend, nicht die Version.

## 9. Vorschlag für das weitere Vorgehen (nur auf Daniels Wort)

1. Branch `kernel-mainline` im Buildroot-Fork, neues Defconfig `aaw1-cs317-mainline_defconfig` auf Basis 7.3.8 (Tarball wie radxa03w), Patches P1–P6 unter `external/board/aaw1-cs317/patches/linux-mainline/`, eigenes Board-DTS. Das Produkt-Defconfig bleibt unberührt.
2. Bauprüfung in GitHub Actions (kompiliert Kernel + DTB).
3. Erster Boot nur mit UART-Adapter: Konsole, eMMC-Root, USB-Gadget zum Radio, dann WLAN-AP, dann BT.
4. Erst wenn alles läuft: Vergleich mit Dongle-4 per bootdiag und latency_stats (SDIO-Takt, Frame-Zusammenbau p90, Boot bis „Starting to proxy data“), danach RT an/aus.

## 10. Umsetzung (10.12.2026, Daniel: „parallel baust du den 7.3.8 kernel“)

Daniel 10.12. 10:20 UTC: Fehlstart ohne UART und unklarer SDIO-Takt sind ihm egal, „solange man mit
reflash wieder zurück kommt“. Produktion bleibt BSP 4.19, Mainline läuft als Testvariante parallel.

**Wo:** buildroot-Fork Branch `kernel-mainline` (Basis main cd45668), Board `aaw1-cs317-mainline`
(`external/board/aaw1-cs317-mainline/`, README dort). Workflow `build-dongle-mainline.yml` im Repo
DelphiMIB2_AppConnectPlus (Prüfbau ohne Release; `release=ja` nur auf Daniels Wort, Tag
`dongle-ml-<n>-<datum>`, passt absichtlich nicht zum `dongle-<n>`-Muster der App; `rt=ja` = PREEMPT_RT).

**Aufbau:** `defconfig_merger.sh` legt bei `<board>-mainline` die komplette `aaw1-cs317_defconfig` davor.
Pakete, Overlays, U-Boot, Partitionen, sw-description und ab-boot sind identisch, eine .swu der einen
Variante installiert sich über die andere. Überschrieben werden nur Kernel (kernel.org-Tarball 7.3.8,
sha256 `92e118f3…` gegen `sha256sums.asc` geprüft, LZ4), DTB, boot.cmd, WLAN/BT-Stapel.

### 10.1 Patches (`patches/linux/`)

| Nr. | Herkunft | Anmerkung beim Anwenden auf 7.3.8 |
|---|---|---|
| 0001–0007 | OpenWrt 170-01…07 (openwrt a16b5d8, patches-6.18) | 170-03: yaml-Hunk zu clock-names entfällt (7.3 erlaubt phyclk+pclk bereits) |
| 0008–0011 | OpenWrt 171-01…04 TSADC | 171-03 mit Fuzz, Hunk nach `rk_tsadcv8_initialize` gesetzt, keine Doppelung |
| 0012 | OpenWrt 174-01 cpufreq-Allowlist | Fuzz 2 |
| 0013 | eigen: `CLK_32K_IOE` | MUXGRF in PMUGRF_SOC_CON0 Bit 0 (xin32k/clk_rtc32k), nur registriert, wenn die PMUGRF-Regmap gefunden wird (sonst würde der Mux im SYS-GRF am gleichen Offset landen) |
| 0014 | eigen: brcmfmac `idletime` | Modulparameter, 0 = SDIO nie idle (entspricht `dhd_idletime=0`) |
| 0015 | eigen: hci_bcm `bcm_bdaddr` | setzt `public_addr` + `HCI_QUIRK_USE_BDADDR_PROPERTY`; BD-Adresse aus U-Boot `ethaddr` wie bisher bei `brcm_patchram_plus --bd_addr`, damit bleiben Kopplungen gültig |
| 0016 | eigen: `rv1109-cs317.dts` | GPIOs aus dem BSP-DTB (siehe 10.2) |

Weggelassen: OpenWrt-RNG 179-08/09 (braucht Krypto-PD/Clock-Patches), OTP 188.

### 10.2 Board-DTS

OPP 408–1008 MHz @ 725 mV, 1200–1512 MHz @ 800 mV (uv800-Stand), **alle mit Maximum 950000 µV**;
`vdd_arm` pwm-regulator pwm0 invertiert 650–950 mV, min/max unverändert. SDIO 4 Bit `max-frequency
200000000` + `sd-uhs-sdr104`, wifi@1 `brcm,bcm4329-fmac` mit OOB-IRQ GPIO1_D1, `brcm,ccode-map`
US/DE/00 → US/0 (ersetzt `config.txt`). BT an uart0 (RTS/CTS) als serdev `brcm,bcm4345c5`, LPO =
`CLK_32K_IOE`, `shutdown-gpios` GPIO3_A5, absichtlich ohne host-wakeup (kein UART-Schlafmodus).
sdio_pwrseq mit `CLK_32K_IOE` und Reset GPIO1_D0. eMMC HS200 8 Bit wie im BSP. ramoops bei 0x8000000
(1 MiB) mit identischem Layout wie im BSP. LEDs: grün an, blau Heartbeat = Mainline läuft; rot = ab-boot-Fehler.
`dtc W=1` ohne Warnungen.

### 10.3 Kernel-Config

`allnoconfig` + `kernel.fragment.src` → `savedefconfig` = `kernel.config` (Rundlauf geprüft). PREEMPT,
HZ 1000, NO_HZ_IDLE, cpuidle aus, cpufreq performance, CFG80211 (ohne signierte regdb), MAC80211 aus,
brcmfmac und hci_uart **als Module** (Abweichung von §6: Firmware liegt in der Rootfs, eingebaut würden
die Treiber vor dem Mount proben), USB-Host aus, DWC3 nur Gadget + FunctionFS (aa-proxy-rs nutzt seit
dem Pin 35a266d FunctionFS, `f_accessory` und `CONFIGFS_UEVENT` aus `aaw-common/kernel.config.part`
gibt es in Mainline nicht und werden ignoriert), pstore RAM/console/pmsg, kein Thumb-2, keine Debug-Infos.
`CMDLINE_EXTEND` gesetzt, damit `init=/etc/overlay_init` aus dem gemeinsamen Fragment wirkt (geprüft per
merge_config). `kernel-rt.fragment` = `CONFIG_PREEMPT_RT=y` (ARM32 in 7.3 verfügbar).
Lokaler Kompiliertest (nur Prüfung, kein Release): zImage 4,75 MB (LZ4), DTB 29 KB, PREEMPT und
PREEMPT_RT bauen fehlerfrei.

### 10.4 Userspace-Anpassungen

- `S10brcm_patchram` (Overlay, ersetzt rkwifibt): `modprobe brcmfmac idletime=${BRCMF_IDLETIME:-0}`,
  `modprobe hci_uart bcm_bdaddr=<ethaddr>`, wartet bis 15 s auf wlan0. `brcm_patchram_plus` entfernt.
- `post-build.sh`: `brcm/brcmfmac43455-sdio.{bin,clm_blob}` → Cypress-Dateien aus linux-firmware
  (rkwifibt hat keinen CLM-Blob; ohne CLM kein 5 GHz/80 MHz im AP), NVRAM bleibt `nvram_ap6255.txt`,
  `brcm/BCM4345C0.hcd` → `ap6255.hcd`, Marker `/etc/cs317-kernel`.
- boot.cmd: `rootwait=15` + `panic=5`, kein `bcmdhd.*`.
- Unverändert und unter Mainline wirkungslos bzw. harmlos: `S11wlanprio` (findet keine dhd-Threads und
  loggt das; brcmfmac-DPC läuft als Workqueue, siehe offener Punkt P7), `S12cpuidle` (cpuidle aus),
  dhd-Länderzeile in `hostapd-start` (nur Log). Der Breiten-Cache von hostapd-start hängt an
  `/etc/image-version`, ein Mainline-Image probiert 80 MHz also neu.

### 10.5 Rückfall und Diagnose ohne UART

1. Panic/Oops → `panic=5` → Reset; kein Root → `rootwait=15` → Panic → Reset. U-Boot zählt nur bei
   `upgrade_available=1`, nach `bootlimit` 3 bootet `altbootcmd` den alten Slot.
2. `ab-boot` (gemeinsam mit 4.19) bekommt eine optionale **Zusatzprüfung** (`AB_EXTRA`, Mainline:
   `/usr/libexec/ab-boot-check` = AP oben laut `/run/ap-ready`, UDC vorhanden, `hci0` vorhanden).
   Grund: Ohne sie würde ein Slot bestätigt, in dem aa-proxy-rs läuft, aber das WLAN tot ist; der Dongle
   wäre dann nicht mehr per WLAN flashbar. Ohne Hook-Datei (4.19-Image) verhält sich ab-boot wie vorher.
3. **Fehler-Hook** (`AB_FAILHOOK`, `/usr/libexec/ab-boot-fail`): rote LED, Grund, cmdline, Module, cpufreq,
   `mmc1/ios`, `regulator_summary`, logread/dmesg-Auszug nach `/dev/pmsg0`.
4. `S02pstore` (beide Varianten) holt beim nächsten Start pstore (Konsole/dmesg des abgestürzten Kernels
   + pmsg) nach `/var/log/aa-proxy-pstore.log` (RAM) → App-Log-Download. Keine eMMC-Schreibzugriffe.
5. Hosttests ab-boot: neue Fälle 9 (Zusatzprüfung schlägt fehl → Neustart, Grund im Hook) und 10
   (Zusatzprüfung grün → bestätigt), alle grün mit busybox sh und dash.
6. **Hänger ohne Panic vor dem Userspace** (falsche Spannung, Takt, hängender Probe): Im Probestart
   (`upgrade_available=1`) schaltet `boot.scr` den dw_wdt schon in U-Boot ein (0xff680000: TORR 0xff,
   CRR 0x76, CR 1, dieselbe Folge wie `designware_wdt_start()`, Timeout 2^31 pclk-Takte ≈ 21 s bei
   100 MHz) und setzt `watchdog.open_timeout=120`. Der Kernel-Treiber erkennt den laufenden Watchdog beim
   Probe (`WDOG_HW_RUNNING`), der Watchdog-Core füttert ihn höchstens 120 s, bis ab-boot (S01) ihn öffnet.
   Hängt der Kernel vorher, kommt der Reset, U-Boot zählt. Bestätigte Starts schalten ihn nie ein.
   Der A/B-Thread hat das für die 4.19-boot.cmd übernommen (buildroot main 36442aa, dort mit
   `watchdog.handle_boot_enabled=0`, da 4.19 kein `open_timeout` kennt).
7. Letzte Rettung, falls alles versagt: Maskrom (rkdeveloptool) mit dem Factory-Image.

### 10.5a Belege für den Rückfall (Hosttests, 10.12.2026)

- U-Boot-Logik gelesen in cpebit/u-boot c87f1c8: `common/autoboot.c` (bootcount+1 pro Start,
  `bootcount > bootlimit` → `altbootcmd`), `drivers/bootcount/bootcount_env.c` (laden/speichern nur bei
  `upgrade_available=1`), `include/configs/evb_rv1126.h` (altbootcmd, `CONFIG_RESET_TO_RETRY` +
  `BOOT_RETRY_TIME 5`: scheitert `load`/`bootz`, resettet U-Boot nach 5 s, auch das zählt).
- `tests/uboot-script-test.sh`: boot.scr der Mainline-Variante und `altbootcmd` (wörtlich) laufen in einer
  echten U-Boot-Sandbox (v2025.01, alter hush-Parser wie im 2017er Rockchip-U-Boot; der Rockchip-Fork
  selbst baut als Sandbox nicht). 8/8 grün: Watchdog nur im Probestart, bootargs, Slotwechsel 1↔2.
- `tests/ab-rollback-sim.sh`: ganze Abläufe gegen ein U-Boot-Env-File mit dem echten ab-boot und
  ab-boot-check, sw-description-Variablen wie swupdate. 23/23 grün:
  4.19 → Mainline per App (bestätigt im 1. Start) → 4.19 per App (bestätigt) → normaler Start;
  Kernel-Panic, Hänger vor dem Userspace, aa-proxy-rs tot, WLAN-AP fehlt, USB-Gadget fehlt, Bluetooth fehlt:
  jeweils Rückfall auf 4.19 nach 4 Starts, ab.json meldet `fallback`, danach erneut flashbar;
  Stromausfall mitten im Probestart: Zähler bleibt, Rückfall nach insgesamt 4 Starts.
- Nicht abgedeckt (nur auf dem Gerät prüfbar): ob der dw_wdt-Reset auf dem RV1109 tatsächlich einen
  Neustart auslöst (gleiche Annahme wie ab-boot unter 4.19), ob pclk_wdt in U-Boot läuft.

### 10.5b App

App 1.0.52 (ACP Branch app/dongle-ml): eigene Liste „Test-Kernel (Mainline 7.3.8)“ unter Pakete >
Dongle-Firmware für `dongle-ml-*`, gleicher FlashService mit SHA-256-Pflicht, nie als Update angeboten;
die normale Dongle-Liste schließt `dongle-ml-*` aus. Hosttest UpdateLogicTest 59/59.

### 10.5c Prüfbau (GitHub Actions, 10.12.2026)

- Lauf 48531075986 (PREEMPT, buildroot kernel-mainline 8625760): **grün** nach ~45 min. Artefakt
  `aaw1-cs317-dongle-ml-pruefbau-1.swu` 33 975 808 B, sha256 `798a378c…`. Kernel-Tarball-Hash geprüft,
  alle 16 Patches angewendet. Inhalt der Rootfs geprüft: `/boot/zImage` 5,17 MB, `rv1109-cs317.dtb`
  29 189 B, `boot.scr`, Module `7.3.8-cs317` (brcmfmac + cyw/bca/wcc), Firmware-Links
  `brcm/brcmfmac43455-sdio.{bin,clm_blob}` → `../cypress/`, `.txt` → `nvram_ap6255.txt`,
  `BCM4345C0.hcd` → `ap6255.hcd`, `S02pstore`, `S10brcm_patchram` (Mainline), `ab-boot-check/-fail`,
  `/etc/cs317-kernel` = `mainline 7.3.8-cs317`.
- Lauf 48531117451 (PREEMPT_RT, `rt=ja`): **grün**. `aaw1-cs317-dongle-ml-pruefbau-2-rt.swu` 34 007 552 B,
  sha256 `3d6400be…`; Versionsstring im entpackten zImage: `7.3.8-cs317 #1 SMP PREEMPT_RT`. Ein RT-Release
  (`dongle-ml-<n>-<datum>-rt`) nur auf Daniels Wort, sinnvoll erst nach dem PREEMPT-Gerätetest als A/B-Vergleich.
- buildroot main cdb0423 = Merge von kernel-mainline (inkl. Watchdog in boot.scr und Rückfall-Tests),
  ACP 037979b Submodul. Das Release `dongle-ml-<n>` baut der Gesamtbau (Daniel 10.12. 11:07: „bau mir dazu
  bitte ein seperates paket was ich über die app auch flashen kann“).

### 10.5d Gerätetest ML-1 und Debug-Image ML-2 (10.12.2026 abends)

**ML-1 (dongle-ml-1-20261210) auf dem Gerät:** Der Kernel startete. Die LED zeigte dauerhaft grün mit blauem
Heartbeat, also die Vorgabe aus dem Mainline-DTS (`rgb-green` default-on, `rgb-blue` heartbeat). aa-proxy-rs hat
die LEDs nie übernommen. Es setzt sie erst in der Hauptschleife, und die beginnt erst nach `bluetooth::init`. Diese
Funktion wartet im 1-s-Takt endlos auf den Adapter. Nach dem Ab- und Anstecken lief der Dongle wieder auf Dongle-4
(4.19.111, root=/dev/mmcblk0p2), der A/B-Rückfall hat also gegriffen. Daniels Log-Download (Uptime 105 s) enthält
nur den 4.19-Start. pstore war leer, weil der Stromausfall den RAM gelöscht hat. Zeilen von ab-boot fehlen, weil
S01ab-boot vor syslogd startet. **Ursache des ML-1-Fehlstarts: unbekannt.** Hauptverdacht ist der BT-Pfad unter 7.3.8
(hci_uart/hci_bcm: Firmware-Download, Baudrate).

**Lücke im Probestart:** aa-proxy-rs startet den Webserver vor `bluetooth::init`. `/version` antwortet also auch
dann, wenn die BT-Einrichtung hängt, und `/sys/class/bluetooth/hci0` beweist nicht, dass die Controller-Einrichtung
gelungen ist. Seit ML-2 verlangt `ab-boot-check` zusätzlich die Logzeile „Opened bluetooth adapter“. Für 4.19
übernimmt der Thread „aa-proxy abspecken“ das nach Dongle-5.

**ML-2 = Debug-Image** (Daniel 20:47: „Bau ein Kernel 7er Image was sein Log mit allen drum und dran im emmc schreibt.
Das holen wir uns nach dem a/b Switch und debuggen“, buildroot main 8e034cd, ACP 4341a85):
- `S00ml-debuglog` legt pro Start `/data/ml-debug/boot-<n>/` an. Darin liegen `info.txt` (cmdline, Image,
  U-Boot-Env), `kmsg.log` (live aus `/dev/kmsg`, `log_buf_len=1M`), Kopien von `messages`, `aa-proxy-rs.log` und
  `bootdiag.init` sowie `snap-<s>.txt` (10 s bis 600 s), `snap-last.txt` und `snap-fail.txt` (aus ab-boot-fail).
  Nach jedem Durchlauf folgt ein `sync`, die letzten 6 Starts bleiben erhalten, nach 900 s ist Schluss.
- Auslesen unter 4.19 ohne Änderung am 4.19-Image: `/etc` ist ein Overlay mit Upper-Dir `/data/etc` (overlay_init),
  das beide Slots gemeinsam nutzen. ML-2 legt `/etc/init.d/S03ml-import` dorthin. Das Skript läuft nach dem Rückfall
  auch unter Dongle-4/5 und kopiert die letzten 4 ML-Starts nach `/var/log/aa-proxy-ml-boot<n>.log` sowie
  `/data/ab-history.log` nach `/var/log/aa-proxy-ab-history.log`. Der Log-Download von aa-proxy-rs
  (`download_handler`, Glob `/var/log/aa-proxy-*log` und `/var/log/messages`, geprüft im Quelltext 35a266d) nimmt
  sie mit. Abruf über die App oder `http://10.0.0.1/download`. Fehlt `/data/ml-debug`, entfernt sich das Skript.
- Mehr Ausgaben: `loglevel=8 initcall_debug`, `CONFIG_DYNAMIC_DEBUG`, `CONFIG_BRCMDBG` mit brcmfmac `debug=0x4` und
  dyndbg `func __brcmf_dbg` (`__brcmf_dbg` gibt nur per `pr_debug` aus, ohne dyndbg bliebe es stumm), btbcm/hci_bcm.c
  per dyndbg.
- Tests: `tests/ml-debuglog-test.sh` 22/22 (busybox sh, dash), uboot-script 8/8, ab-rollback-sim 26/26.
- Release **dongle-ml-2-20261211** (Kanal dev, Run 48668745777 aus ACP 1847dd5 / buildroot 8e034cd, SWU-SHA-256 521258e4…, 34.180.608 B). Inhalt geprüft: S00ml-debuglog, S03ml-import, ml-snapshot, /etc/default/ml-debug, boot.scr mit `loglevel=8 initcall_debug log_buf_len=1M`, brcmfmac.ko mit Parameter `debug` und `__dyndbg`. Erster Lauf 48635531543 um 20:30 UTC manuell abgebrochen (Ursache offen), zweiter scheiterte an einer falschen Commit-ID.

### 10.5e /data nach Mainline-Lauf unter 4.19 nicht mehr einhängbar (11.12.2026)

Der Befund stammt aus dem Thread „Bild- und Tonaussetzer 11.12.“. Unter 4.19 hängt `/data` (mmcblk0p3) nicht mehr ein,
weil im Superblock das ro_compat-Merkmal 0x10000 (`ORPHAN_PRESENT`) steht. Ursache: buildroot erzeugt `userdata.ext4`
(genimage, `use-mke2fs`) und das rootfs mit host-e2fsprogs 1.47.x, und dessen mke2fs schaltet `orphan_file` standardmäßig
ein (`dumpe2fs` am ML-2-rootfs: `orphan_file metadata_csum_seed …`). Kernel ab 5.15 setzt `ORPHAN_PRESENT`, solange
gelöschte, aber noch offene Dateien existieren, und löscht es nur beim sauberen Aushängen. Nach Stromverlust, Watchdog-Reset
oder `reboot -f` durch ab-boot bleibt es stehen. 4.19 kennt 0x10000 nicht und verweigert den rw-Mount („unsupported optional
features“). Read-only geht, weil ein unbekanntes ro_compat-Merkmal nur den Schreibzugriff sperrt. overlay_init legt die
`/etc`- und `/var`-Overlays dann auf das rootfs, und die Einstellungen in `/data` liegen brach.

- Logs holen ohne Reparatur: per SSH `mount -o ro /dev/mmcblk0p3 /tmp/d` (notfalls `ro,noload`), die boot-*-Ordner nach
  `/var/log/aa-proxy-ml-boot<n>.log` kopieren, danach Log-Download.
- Fix (buildroot main 009f5f7, für Dongle-6 und ML-3): `/usr/sbin/userdata-fsfix` aus overlay_init vor dem Mount. Hat
  userdata `orphan_file`/`orphan_present`, läuft `e2fsck -fy` (verarbeitet die Orphan-Datei, löscht ORPHAN_PRESENT) und
  danach `tune2fs -O ^orphan_file`. Sonst kostet es nur ein `tune2fs -l`. `/proc` wird dafür kurz eingehängt, weil overlay_init
  als init läuft. Dazu `BR2_PACKAGE_E2FSPROGS=y`, rootfs `-O ^64bit,^orphan_file`, genimage userdata `-O ^orphan_file`.
  Hosttest `external/board/aaw1-cs317/tests/userdata-fsfix-test.sh` 8/8. Ohne das Merkmal nutzt auch Kernel 7 die klassische
  Orphan-Liste im Superblock, die 4.19 versteht.

### 10.5f Auswertung ML-2-Fehlstart (11.12.2026, Logs im privaten Repo `logs/ml2-20261211-0831/`)

Daniels Archiv (SSH-Sammlung auf dem laufenden Dongle-5) enthält `ab-history.log` (von der ro-gemounteten
Partition p3) und die 4.19-Logs (`dmesg`, `messages`, `aa-proxy-rs.log`, `bootdiag`). **Das Verzeichnis
`/data/ml-debug/` fehlt im Archiv**, und es gibt auch keine `aa-proxy-ml-boot<n>.log`. Der Bootfehler selbst ist damit
noch nicht sichtbar. Aus `ab-history.log` (Uhr 1970, ab-boot ohne RTC) folgt:

1. Slot 2 (Dongle-4/5, 4.19) war bestätigt (Probestart, „bestätigt nach 9 s“).
2. ML-2 auf Slot 1, Start 1, `bootcount=1/3`: ab-boot läuft (Userspace erreicht S01), aber nach der Frist von 90 s
   steht dort **„aa-proxy-rs läuft nicht“**, dann `reboot -f`. Es ist also nicht die BT-Sperre in aa-proxy-rs: der Prozess ist gar nicht
   vorhanden (nie gestartet, nach dem Start abgestürzt, oder ein Init-Skript vor S45aa-proxy-rs hängt). Das ändert den
   Hauptverdacht aus ML-1 („hängt in `bluetooth::init`“). Der Kandidat ist jetzt ein blockierendes Init-Skript vor S45, vor allem
   `S10brcm_patchram` (`modprobe btbcm/hci_uart` im Vordergrund; die Serdev-Probe von hci_bcm kann dort hängen) oder
   `S39cfg-prepare` (`aa-proxy-rs --generate-system-config`, synchron), oder ein sofortiger Absturz von aa-proxy-rs unter 7.3.8.
3. Start 2 und 3 (`bootcount=2/3`, `3/3`, `up=1s`): kein Fehlereintrag. Sie endeten vor Ablauf der 90 s (Watchdog-Reset oder Stecker).
4. Danach U-Boot-Rückfall auf Slot 2. Der Rückfalleintrag („Rückfall: Slot 1 startete nicht“) fehlt, weil 4.19 `/data`
   nicht schreibbar einhängen kann (Merkmal 0x10000, §10.5e), `dmesg` Zeile 370/372 „couldn't mount RDWR because of unsupported optional features (10000)“.
5. Beim ro-Mount von Daniel (Uptime 1036 s) hat 4.19 das Journal von p3 abgespielt (`recovery complete`). Das ist normal und schadet nicht.

Offen: Inhalt von `/data/ml-debug/` (erwartet: `n`, `boot-1..3` mit `kmsg.log`, `snap-*.txt`, `snap-fail.txt`). Fehlt das Verzeichnis
auf p3, lief `S00ml-debuglog` nicht, dann ist `/data` im ML-Start nicht gemountet gewesen (`/data` Mount in overlay_init)
oder es war nicht ML-2 (dongle-ml-1) aufgespielt. `userdata-fsfix` (69c113f) mountet `/proc` und `/sys` bei Bedarf selbst.

### 10.5g Ursache des ML-1/ML-2-Fehlstarts gefunden: `CONFIG_COMPAT_32BIT_TIME` fehlte (11.12.2026)

Die zwei Panic-Berichte aus `/data/aa-proxy-rs/crashes` (Daniel, 11.12. 08:38) lauten identisch:
`thread 'aa-proxy-watchdog'`, `library/std/src/sys/pal/unix/thread.rs:266`, `assertion left == right failed, left: 38, right: 4`.
`std::thread::sleep` ruft glibc `nanosleep()` auf und erwartet bei einem Fehler `EINTR` (4). Der Kernel lieferte
`ENOSYS` (38). Der Watchdog-Thread von aa-proxy-rs schläft als Erstes 2 s und stirbt damit ~3 s nach dem Start. Der
Panic-Handler beendet den ganzen Prozess, aa-proxy-rs ist weg („aa-proxy-rs läuft nicht“ in `ab-history.log`), und
ab-boot startet nach 90 s neu.

**Ursache:** `kernel.config` entsteht aus `allnoconfig` + Fragment. `allnoconfig` beantwortet jede Bool-Option mit n,
auch `COMPAT_32BIT_TIME` („default !64BIT || COMPAT“, arch/Kconfig). Ohne sie fehlen auf ARM32 die `*_time32`-Syscalls
(nanosleep, clock_gettime, futex, ppoll, select, …). Das Userland (glibc 2.41, aa-proxy-rs) nutzt sie weiter.
Das Fragment hatte `# CONFIG_COMPAT_32BIT_TIME is not set` im `kernel.config` stehen lassen.

**Beleg (QEMU, 11.12.):** Kernel 7.3.8 `vexpress_defconfig` + ARCH_VIRT + virtio-blk, `qemu-system-arm -M virt -cpu cortex-a15`,
Rootfs aus `dongle-ml-2` (200 MiB auf 256 MiB gestreckt), `init=/bin/sh`. Ohne die Option: `aa-proxy-rs --web-only`
panict mit **exakt dem Bericht von Daniel** (`left: 38, right: 4`, Datei `panic_…_threadThreadId(4).txt`).
Mit `CONFIG_COMPAT_32BIT_TIME=y`: der Watchdog-Thread läuft, der einzige verbleibende Fehler ist ein QEMU-Artefakt
(`127.0.0.1` ohne `lo`). BusyBox `sleep` funktioniert auch ohne die Option (anderer Aufrufpfad), darum fiel es nirgends sonst auf.

**Fix (buildroot main 051e282, ML-3, nicht gebaut):** `CONFIG_COMPAT_32BIT_TIME=y` im Fragment. `savedefconfig`
lässt Default-Werte weg, deshalb steht die Zeile nicht in `kernel.config`; beim Bau gilt der Default y (geprüft:
`olddefconfig` auf die gespeicherte Datei ergibt `=y`). Zusätzlich prüft `post-build.sh` im fertigen `.config`
COMPAT_32BIT_TIME, FUTEX, EPOLL, TIMERFD, EVENTFD, SIGNALFD und INOTIFY_USER und bricht den Bau sonst ab.
Weitere `allnoconfig`-Lücken: Abgleich der Default-Optionen (`olddefconfig` ohne Vorgabe) gegen unsere Config für
init/, kernel/, mm/, fs/, net/, arch/arm/, lib/ ergibt außer dieser Option nichts, was das Userland braucht
(Rest: Tracing, Ftrace, SWAP, SECCOMP, KEYS, Namespaces, PM_SLEEP, KEXEC u. ä.).

**Warum kein `ml-debug` auf p3 liegt:** siehe §10.5h (zweiter Fehler, nur in ML-2).

### 10.5h Zweiter Fehler: ML-2 hat kein /proc, /sys, /mnt, /opt, /media, dev/pts, dev/shm (11.12.2026)

**Befund.** Daniel: Slot 1 trägt `dongle-ml-2-20261211 dev 1847dd5` (11.12. 09:12), ML-2 lief also tatsächlich. Trotzdem gibt es
weder `/data/ml-debug` noch neue Einträge in `ab-history.log`. Die 6 Zeilen von `ab-history.log` stammen alle aus ML-1
(Daniels erstem Test, der ab-boot noch ausführen konnte); ML-2 hat **nie** ab-boot oder S00ml-debuglog ausgeführt.

`debugfs -R "ls /"` auf dem Rootfs aus `dongle-ml-2.swu` (sha 521258e4, direkt aus dem Actions-Artefakt entpackt):
`lost+found bin boot data dev etc lib lib32 linuxrc root run sbin system tmp usr var`. Es fehlen `proc sys mnt opt media`
sowie `dev/pts` und `dev/shm`. `dongle-5` (GitHub-Runner) und ML-1/Prüfbau 5 (GitHub-Runner) haben sie, ebenso ein
**4.19-Prüfbau vom eigenen Runner** (Run 48656732849, `dongle-pruefbau-13`) hat sie **nicht**. Es hängt also am Bauort, nicht
am Mainline-Board.

**Folge im Gerät (QEMU, ML-2-Rootfs, Kernel 7.3.8 mit COMPAT_32BIT_TIME, `init=/etc/overlay_init`):**
`mount: mounting proc on /proc failed`, `mounting sysfs on /sys failed`, dann `rcS: line 11: can't create /dev/fd/64:
nonexistent directory`. `rcS` beginnt mit `exec 1> >(logger …)`, das `/dev/fd` (Link auf `/proc/self/fd`) braucht; die
Shell bricht ab, **kein einziges S\*-Skript läuft** (kein S00ml-debuglog, S01ab-boot, S45aa-proxy-rs). Die Probestart-
Zähler laufen deshalb nie ab: U-Boot fällt nach 3 Starts per bootcount zurück (Daniel sah das „bootete nicht, Rückfall ok“).
Die Panic-Dateien in `/data/aa-proxy-rs/crashes` (pid 946/949) und die ab-history-Zeilen sind ML-1.

**Ursache des Verlusts.** Im Build-Log von ML-2 laufen `skeleton-init-common`/`-sysv` mit den üblichen rsync-Zeilen durch;
ein Probelauf auf Daniels Runner (ZFS-`/cache`, gleicher Container, gleiche Befehle) legt alle Verzeichnisse an. Im
persistenten `output/aaw1-cs317-mainline-rt-nein/target` fehlen später aber **alle** leeren Verzeichnisse (auch `tmp`, `root`,
`run`; `tmp` und `root` kommen im Image nur zurück, weil `system/device_table.txt` sie anlegt). Die Verzeichnisse aus dem
Board-Overlay (`data` mit `.empty`) sind im Image vorhanden, weil der Overlay-Schritt erst kurz vor dem Image läuft.
Wer die leeren Verzeichnisse während des Baus entfernt, ist nicht gefunden: keine cron/timer-Einträge im Runner-LXC
(`systemd-tmpfiles-clean` lässt `/cache` unberührt, per Probe belegt), kein Skript mit `-empty` im Template, ein Bau mit
Beobachter wurde nicht gestartet (50 Minuten auf Daniels Hardware, vom Berechtigungssystem nicht freigegeben). Daniels Infra-Thread
sollte prüfen, ob auf dem Host oder in der JIT-Vorlage etwas leere Verzeichnisse unter `/cache` löscht.

**Fix (buildroot main 2bfee99, ML-3/Dongle-6, nicht gebaut):** die sieben Mountpunkte liegen als `.empty` im
`board/aaw1-cs317/rootfs_overlay` (gilt für 4.19 und Mainline, der Overlay-Schritt legt sie unabhängig vom Verlust an);
`board/aaw1-cs317/check-rootfs-mountpoints.sh` läuft in `post-image.sh` und bricht den Bau ab, wenn das fertige
`rootfs.ext4` eines von `proc sys mnt opt media tmp root run dev dev/pts dev/shm etc var` nicht hat. Test
`tests/rootfs-mountpoints-test.sh` 11/11 (Negativkontrolle: das ML-2-Rootfs fällt durch, `dongle-5` besteht).

**Beleg (QEMU):** ML-2-Rootfs plus diese Verzeichnisse (per `debugfs mkdir`), userdata mit orphan_file, Kernel mit COMPAT=y:
`overlay_init` mountet `/data` und Overlays, `S00ml-debuglog` legt `/data/ml-debug/boot-1` an („eMMC-Log aktiv“), danach
syslogd, klogd, dbus, aa-proxy-rs (`Starting aa-proxy-rs: OK`, **kein Panic**), dropbear, swupdate laufen durch.
`wlan0 fehlt` ist QEMU.

**Regel für ML-3:** Vor jedem ML-/Dongle-Release das gebaute Rootfs im QEMU-Rig vollständig booten (kein `init=/bin/sh`).
Dieser zweite Fehler wäre dort aufgefallen.

### 10.6 Offen

- **ML-2-Gerätetest** (Daniel): flashen, Dongle am Strom lassen bis zum Rückfall, dann Log-Download unter 4.19
  (aa-proxy-ml-boot<n>.log) auswerten und den BT/WLAN-Fehler unter 7.3.8 beheben.
- **Gerätetest** (Daniel): flashen, LEDs, AA-Verbindung, dann bootdiag/sysinfo: SDIO-Takt
  (`/sys/kernel/debug/mmc1/ios`), AP-Breite (`iw dev wlan0 info`), cpufreq 1512 MHz, Temperatur.
- **Spannung**: `regulator_summary` bei 1512 MHz gegen BSP (800 mV) vergleichen, bevor die Variante als gleichwertig gilt.
- **P7**: brcmfmac-DPC als RT-kthread_worker (heute ordered Workqueue, per chrt nicht priorisierbar).
- PREEMPT gegen PREEMPT_RT per latency_stats (A/B), erwarteter Nutzen gering.
- Upstream: 0013–0015 sind Kandidaten für LKML, nur auf Daniels Wort.

## Quellen

- kernel.org Versionsstand: https://www.kernel.org/finger_banner
- Linux v7.3.8 Quelltext: `git.kernel.org/pub/scm/linux/kernel/git/stable/linux.git` Tag v7.3.8 (`arch/arm/boot/dts/rockchip/rv1126.dtsi`, `rv1109-*.dts`, `drivers/clk/rockchip/clk-rv1126.c`, `drivers/phy/rockchip/phy-rockchip-inno-usb2.c`, `drivers/cpufreq/cpufreq-dt-platdev.c`, `drivers/net/wireless/broadcom/brcm80211/brcmfmac/{sdio,of}.c`, `drivers/bluetooth/{hci_bcm,btbcm}.c`, `arch/arm/Kconfig`)
- OpenWrt RV1126-Patches: https://github.com/openwrt/openwrt/tree/main/target/linux/rockchip/patches-6.18 (PR https://github.com/openwrt/openwrt/pull/25769)
- Rockchip-BSP CS317: `cpebit/kernel` f7f6605 `arch/arm/boot/dts/rv1109-cs317.dts`, `drivers/clk/rockchip/clk-rv1126.c`
- Linux 7.4-rc6 / 7.3.8: https://phoronix.com/news/Linux-7.4-rc6, https://www.warp2search.net/story/linux-kernel-738-61867-612121-66164-and-61194-released-in-single-december-batch/
- Eigener Buildroot-Fork: `external/configs/radxa03w_defconfig` (Mainline 6.18.18), `external/board/radxa03w/kernel.config` (`CONFIG_PREEMPT_RT=y`), `external/package/rkwifibt/rkwifibt.mk` (brcmfmac-Firmware-Links)
