# AAWireless CS317 (aa-proxy-rs) – Takt, DVFS und „Übertakten“

Stand: 2026-12-03, Thread „AAWireless CS317 übertakten“. Datenbasis: `cs317-info-20261203.txt`
(SSH-Ausgabe von Daniel) und `cs317-live-fdt-20261203.dtb` (= `/sys/firmware/fdt`, also der
Device Tree, wie ihn der Kernel nach U-Boot-Fixups sieht). Dekompiliert: `cs317-live-fdt-20261203.dts`.

## Hardware und Image (belegt)

| Punkt | Wert | Quelle |
|---|---|---|
| SoC | Rockchip RV1109, 2× Cortex-A7 (r0p5), NEON/VFPv4, **keine** ARMv8-Crypto | `/proc/cpuinfo`, compatible `rockchip,rv1109-CS317` |
| RAM | 231 MB für Linux sichtbar (CMA 264 MB reserviert, also ~512 MB physisch) | `/proc/meminfo` |
| Kernel | 4.19.111 Rockchip-BSP, PREEMPT, gebaut 26.11.2026 | `uname -a` |
| Rootfs | Buildroot 2026.02, `-g52ee2f56-dirty` | `/etc/os-release` |
| eMMC | 3,6 GB; p1 254 MB (root, ext4), p2 254 MB (zweiter Slot, swupdate `stable part2`), p3 512 MB | `/proc/partitions`, `ps` |
| WLAN/BT | AP6254/AP6255 (Broadcom BCM4345x, dhd-Treiber, SDIO SDR104), **ein Chip für BT und WLAN** | dmesg, `brcm_patchram_plus … ap6255.hcd`, DT `wifi_chip_type` |
| Temperatur (Leerlauf) | CPU 47,8 °C, NPU 47,5 °C | thermal_zone0/1 |
| Thermik-Trips | 75 °C passive, 85 °C passive, 115 °C critical | DT `cpu-thermal` |
| Last während Messung | ~5 % (kein Handy verbunden, „Not connected“) | `top` |

## Befund 1: CPU-DVFS ist komplett tot – wegen einer Zahl im Device Tree

dmesg:

```
cpu cpu0: leakage=2.125
cpu cpu0: temp=48300, pvtm=113386 (113243 + 143)
cpu cpu0: pvtm-volt-sel=4
core: _opp_supported_by_regulators: OPP minuV: 725000 maxuV: 1000000, not supported by regulator
cpu cpu0: _opp_add: OPP not supported by regulators (408000000)
... (alle 8 OPPs bis 1512000000 verworfen)
```

Folge: Es gibt kein `/sys/devices/system/cpu/cpufreq/`, kein Governor, keine Taktwahl. Die CPU läuft
**fest auf dem APLL-Takt, den U-Boot gesetzt hat**, und **fest auf der Startspannung**
`regulator-init-microvolt = 800000 µV` (0,80 V) des Reglers `vdd-arm`.

Ursache (DT):

* `/vdd-arm` ist ein `pwm-regulator` mit `regulator-min-microvolt = 650000` und
  `regulator-max-microvolt = 950000`.
* Jede OPP in `/cpu0-opp-table` trägt ein Triplet `<ziel min max>`, und **max ist überall 1000000**.
* Der 4.19-Kernel (`_opp_supported_by_regulators` → `regulator_is_supported_voltage(min, max)`)
  verlangt, dass der Regler den **ganzen** Bereich min..max kann. 1,00 V > 0,95 V ⇒ jede OPP wird verworfen.

Nebenbefund: `vdd-arm` trägt im DT `regulator-name = "vdd_npu"` (Copy-Paste des Herstellers). Für die
Funktion egal, weil die CPU per Phandle (`cpu-supply = <0x05>`) auf den Knoten zeigt.

### Was der Chip laut seiner eigenen Tabelle kann

Der Rockchip-Treiber misst beim Start Leckstrom und PVTM (Ringoszillator) und wählt damit die
Spannungsstufe. Daniels Chip landet in **L4 = beste Güteklasse** (niedrigste Spannungen):

| OPP | Spannung L4 (Daniels Chip) | Regler kann (650–950 mV) |
|---|---|---|
| 408 / 600 / 816 / 1008 MHz | 725 mV | ja |
| 1200 MHz | 800 mV | ja |
| 1296 MHz | 825 mV | ja |
| 1416 MHz | 875 mV | ja |
| 1512 MHz | 900 mV | ja (50 mV Reserve) |

Damit ist **1512 MHz keine Übertaktung**, sondern die Rockchip-Spezifikation des RV1109, und zwar mit
Spannung unterhalb der Reglergrenze. Der Hersteller hat DVFS nur durch das falsche Max-Feld
unbrauchbar gemacht.

## Befund 2: RAM läuft fest auf dem Loader-Takt

`/dmc` (`rockchip,rv1126-dmc`) und `/dfi` stehen auf `status = "disabled"`. Es gibt kein devfreq.
Der DDR-Takt ist der, den der DDR-Init-Blob im Bootloader eingestellt hat (die `dmc-opp-table` listet
328/528/784/924 MHz, 1056 MHz ist deaktiviert). Ohne DMC skaliert nichts herunter, der RAM bleibt
einfach auf Loader-Takt. **Hier gibt es per DT nichts zu holen.** Ein höherer DDR-Takt hieße, den
DDR-Blob im idbloader zu tauschen. Das ist ein echtes Brick-Risiko (Maskrom nötig), der Nutzen ist für
einen Paketweiterleiter vernachlässigbar ⇒ **verworfen**.

## Vorschlag: DVFS reparieren (umkehrbar, ohne Spannungserhöhung)

Patch: in `/cpu0-opp-table` jedes `opp-microvolt*`-Triplet mit max = 1000000 auf max = 950000 setzen
(35 Properties). Zielspannungen und Reglerbereich bleiben unverändert.

* Skript: `patch-opp950.sh` (fdtget/fdtput, ändert sonst nichts am Blob)
* Referenz auf Basis des Live-FDT: `cs317-live-fdt-opp950-REFERENZ.dtb`, Diff `opp950.diff`
* **Nicht flashen!** Das Live-FDT enthält U-Boot-Fixups (chosen/bootargs, memory). Gepatcht wird die
  DTB-Datei bzw. das boot-Image **auf der eMMC**. Wo sie liegt, ist noch offen (siehe „Nächste Daten“).

**Bewusst NICHT anfassen:** `regulator-min/max-microvolt` von `vdd-arm`. Der pwm-regulator läuft ohne
`voltage-table` im kontinuierlichen Modus: Die Spannung wird **linear aus min..max auf das PWM-Tastverhältnis
abgebildet**. Wer max auf 1,0 V hebt, verschiebt die Kennlinie, und jede angeforderte Spannung kommt
falsch an. Das ist der klassische Weg, eine CPU mit Unterspannung instabil oder mit Überspannung heiß zu
machen.

Erwartung nach dem Patch: `cpufreq-dt`/Rockchip-cpufreq registriert 408–1512 MHz, der Thermik-Regler
(75/85 °C passive) kann drosseln, `scaling_governor` lässt sich setzen (`performance` für feste
1512 MHz oder `schedutil`/`ondemand`).

### Rückweg

1. Vorher Backup der Partition/Datei, die die DTB enthält (`dd` auf p3 oder per scp auf den PC).
2. Der zweite Slot `mmcblk0p2` (swupdate) bleibt unberührt.
3. Notfall: Rockchip-Maskrom (USB, `rkdeveloptool`/RKDevTool) und serielle Konsole `ttyS2` mit 1.500.000 Baud.

## Wie viel bringt das für das AA-Ruckeln? (ehrliche Einschätzung)

* Last im Leerlauf ~5 %. Unter AA fehlen noch Messwerte.
* **Passthrough (MITM aus):** aa-proxy-rs kopiert nur TCP-Daten (AA-Video ~1–2 MB/s). Das schafft ein
  A7 auch bei 816 MHz mit wenigen Prozent. Mehr Takt ändert die 40–100-ms-Schübe dann kaum.
* **MITM an:** TLS mit AES-128-GCM in Software (A7 hat keine AES-Befehle, NEON-Implementierung grob
  20–40 MB/s pro Kern bei ~1 GHz). Entschlüsseln und Neuverschlüsseln eines 60-KB-Keyframes kostet dann
  wenige ms. Das erklärt keine 40–100-ms-Lücken, eher Grundlast. 1512 MHz würde diese Arbeit etwa
  halbieren, wenn der aktuelle Takt bei ~800 MHz liegt.
* **Wahrscheinlicher Verursacher:** das Funkband. Laut Backlog steht der Dongle seit 03.12. 18:14 auf
  **2,4 GHz** (wegen WLAN-Direkt). Der AP6255 teilt sich Antenne und Funkzeit zwischen BT und 2,4-GHz-WLAN
  (Time-Division-Koexistenz). Solange das Handy per BT mit dem Dongle spricht (RFCOMM/Companion), bekommt
  WLAN nur Zeitscheiben, und dazu kommt die Kanalbelegung durch andere Netze. Genau das erzeugt
  Paketschübe. **5 GHz mit festem Kanal (36–48) ist deshalb der erste Test, noch vor dem Takt.**

## Nächste Daten von Daniel

1. Aktuellen Takt messen (debugfs mounten): `mount -t debugfs none /sys/kernel/debug; grep -iE 'armclk|apll|dpll|dmc' /sys/kernel/debug/clk/clk_summary`
2. Wo liegt die DTB? `ls -la /boot; mount; for p in /sys/block/mmcblk0/mmcblk0p*; do echo $p $(cat $p/start) $(cat $p/size); done; cat /etc/swupdate.cfg; fw_printenv`
3. Band und Kanal: `grep -vE 'passphrase|psk|key' /var/run/hostapd.conf`
4. Last während einer laufenden AA-Session: `top -b -n 15 -d 1 | grep -E '^CPU:|aa-proxy|ksoftirq|dhd'` sowie MITM an oder aus.

## Stand 2026-12-04 06:28 MEZ (Daniel)

* MITM am aa-proxy ist ab jetzt **aus** (Passthrough, kein WASM-Modul mib2link).
* Dongle wieder auf **5 GHz**.
* Das Takt-Thema läuft weiter. Erwartung: Im Passthrough ist die CPU-Last gering, deshalb wird der DVFS-Fix
  vor allem durch den neuen Grundtakt (bis 1512 MHz) die Latenz der Weiterleitung senken, aber kaum den
  Durchsatz. Die nächste jitter.log-Fahrt mit 5 GHz + Passthrough ist die Referenz **vor** dem Fix.

## Messung 2026-12-04 ~21:00 MEZ unter AA (5 GHz, Passthrough) – `cs317-takt-20261204.txt`

| Größe | Wert | Bewertung |
|---|---|---|
| CPU `armclk` (APLL) | **600 MHz** | Die PLL-Register bestätigen den Wert: APLL_CON0 0x4064 (fbdiv 100, postdiv1 4), CON1 0x1441 (refdiv 1, postdiv2 1) ⇒ 24 MHz·100/4 = 600 MHz. Das sind **40 % von 1512 MHz**. |
| DDR | DPLL 462 MHz, `sclk_ddrc` 924 MHz | entspricht der höchsten freigegebenen DMC-OPP (924 MHz, 1056 ist deaktiviert) ⇒ **RAM läuft schon am Maximum**, kein Potenzial |
| GPLL | 1188 MHz | Bustakte, unverändert |
| CPU-Last gesamt (2 Kerne), 30 s AA mit Bewegung | 5–34 %, Median ~23 % | nie gesättigt |
| aa-proxy-rs | 0–15 % | |
| dhd (WLAN-Treiber) | 4–9 % | |
| Temperatur | 45,6–46,5 °C | ~29 K Abstand zum ersten Trip bei 75 °C |
| DTB | Datei `/boot/rv1109-cs317.dtb` auf p1 (ext4), geladen von `/boot/boot.scr` | einfacher Tausch per Datei |
| A/B | U-Boot `bootpart=1`, `altbootcmd` wechselt auf p2, `bootlimit=5`, `upgrade_available=0` | Rückfall auf p2 greift nur bei `upgrade_available=1` |
| WLAN | hostapd `hw_mode=a`, Kanal 36, 11n+11ac, WMM an | 5 GHz bestätigt |

### Einschätzung Taktpotenzial

* CPU: 600 → 1512 MHz = Faktor **2,5** bei Spannungen aus der chipeigenen L4-Tabelle (≤ 900 mV), also
  innerhalb der Spezifikation. Mögliche Zwischenstufen: 1008 / 1200 / 1296 / 1416 MHz.
* Wirkung: Die CPU ist nicht ausgelastet, der Durchsatz reicht also schon heute. Gewinnen lässt sich
  **Latenz pro Paket**: Jeder CPU-gebundene Schritt (SDIO-Interrupt und dhd, TCP-Stack, Kopie durch
  aa-proxy-rs, USB-Gadget) läuft 2,5-mal schneller, und das gilt auch für jeden Kernwechsel und jedes
  Aufwachen. Bei Lastspitzen um 30 % auf 600 MHz entspricht das wenigen ms pro Bild. Die verbleibenden
  Pausen von 40–60 ms (p90 46 ms) erklärt das allein nicht. Sie entstehen wahrscheinlich auf der
  Funkstrecke (Aggregation, Stromsparen des Handys) oder im Handy. Erwartung: p90/p99 sinken etwas,
  vollständig verschwinden werden sie nicht.
* Kosten: 1512 MHz bei 900 mV statt 600 MHz bei 800 mV heißt grob 2–3-fache CPU-Leistungsaufnahme
  unter Last. Bei ~23 % Last und 46 °C ist das unkritisch, die Thermik-Drosselung (75/85 °C) bleibt
  aktiv.
* RAM: kein Potenzial (läuft schon auf 924).

## Ergebnis 2026-12-04 21:24 MEZ: opp950 eingespielt, DVFS läuft

Daniels Ausgabe nach dem Neustart: `bootpart=1`, keine „not supported by regulators“ mehr,
`scaling_available_frequencies` = 408000 600000 816000 1008000 1200000 1296000 1416000 1512000,
Governor `ondemand` (stand bei 1200000), mit `performance` dann 1512000 kHz bei 47,8 °C.
`upgrade_available` wurde danach wieder auf 0 gesetzt.

Dauerhaft: `S99cpufreq` (in diesem Ordner) nach `/etc/init.d/` (Overlay, Upper-Layer `/data/etc`).
Begründung für performance statt ondemand: ondemand fragt die Last periodisch ab und taktet erst danach
hoch. Jede Bildschub-Spitze trifft also zunächst auf eine niedrige Stufe. Bei ~23 % Last und 48 °C kostet
der feste Höchsttakt kaum etwas, und die Thermik-Drosselung (75/85 °C) bleibt aktiv.

**Achtung bei aa-proxy-Updates:** swupdate schreibt den anderen Slot mit neuer `/boot`, also mit der
Original-DTB. Nach jedem Update die DTB erneut patchen (`patch-opp950.sh` auf die neue Datei). Das
Init-Skript liegt in `/data` und bleibt erhalten, es schaltet ohne die DTB nur nichts.
