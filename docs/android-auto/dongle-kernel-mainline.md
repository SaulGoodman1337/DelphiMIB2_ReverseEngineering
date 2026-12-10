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

## Quellen

- kernel.org Versionsstand: https://www.kernel.org/finger_banner
- Linux v7.3.8 Quelltext: `git.kernel.org/pub/scm/linux/kernel/git/stable/linux.git` Tag v7.3.8 (`arch/arm/boot/dts/rockchip/rv1126.dtsi`, `rv1109-*.dts`, `drivers/clk/rockchip/clk-rv1126.c`, `drivers/phy/rockchip/phy-rockchip-inno-usb2.c`, `drivers/cpufreq/cpufreq-dt-platdev.c`, `drivers/net/wireless/broadcom/brcm80211/brcmfmac/{sdio,of}.c`, `drivers/bluetooth/{hci_bcm,btbcm}.c`, `arch/arm/Kconfig`)
- OpenWrt RV1126-Patches: https://github.com/openwrt/openwrt/tree/main/target/linux/rockchip/patches-6.18 (PR https://github.com/openwrt/openwrt/pull/25769)
- Rockchip-BSP CS317: `cpebit/kernel` f7f6605 `arch/arm/boot/dts/rv1109-cs317.dts`, `drivers/clk/rockchip/clk-rv1126.c`
- Linux 7.4-rc6 / 7.3.8: https://phoronix.com/news/Linux-7.4-rc6, https://www.warp2search.net/story/linux-kernel-738-61867-612121-66164-and-61194-released-in-single-december-batch/
- Eigener Buildroot-Fork: `external/configs/radxa03w_defconfig` (Mainline 6.18.18), `external/board/radxa03w/kernel.config` (`CONFIG_PREEMPT_RT=y`), `external/package/rkwifibt/rkwifibt.mk` (brcmfmac-Firmware-Links)
