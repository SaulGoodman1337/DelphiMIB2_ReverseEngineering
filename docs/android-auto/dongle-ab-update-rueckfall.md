# Dongle (CS317): Update aus der App, A/B-Partitionen und Rückfall

Stand 10.12.2026. Anlass: Daniels Fragen „Firmware-Update aus der App sichergestellt? Steht in der App der Status der
A/B-Partition? Funktioniert ein Fallback, wenn etwas nicht bootet, z. B. der neue 7er-Linux-Kernel?“
Umsetzung: buildroot main `cd45668`, ACP `3a32eef` (App 1.0.52, Dongle-4), gesammelt, nicht gebaut, nicht am Gerät getestet.

## 1. So läuft ein Update (Ist-Zustand, aus den Quellen belegt)

| Schritt | Wer | Beleg |
|---|---|---|
| App lädt `.swu`, prüft SHA-256 aus dem Release-Text, `POST /upload` (multipart, Feld `file`) über Brücke 9997 oder direkt `10.0.0.1:8080` | App `FlashService.dongle()`, `DongleHttp.upload()` | ACP `app/android/.../DongleHttp.java` |
| swupdate 2025.05 (mongoose) nimmt an, wählt die **inaktive** Partition: `-e stable,part<N>` mit N = andere als `bootpart` | `/etc/swupdate/conf.d/09-swupdate-args` | buildroot `board/aaw-common/rootfs_overlay` |
| schreibt `rootfs.ext4` roh nach `/dev/mmcblk0p<N>` (installed-directly, gzip, sha256) | swupdate raw handler | `board/aaw1-cs317/sw-description` |
| setzt **danach** im U-Boot-Env: `bootpart=N`, `upgrade_available=1` (neu: `bootlimit=3`, `ab_try=N`) | swupdate bootloader handler | sw-description `uboot:`-Abschnitt |
| `postupdatecmd "(sleep 3 && reboot) &"` | swupdate.cfg | `board/aaw1-cs317/rootfs_overlay/etc/swupdate.cfg` |
| U-Boot zählt jeden Start in `bootcount`, solange `upgrade_available=1`; bei `bootcount > bootlimit` läuft `altbootcmd`: anderer Slot, `upgrade_available=0`, `bootcount=0`, `saveenv` | U-Boot cpebit `c87f1c8`, `include/configs/evb_rv1126.h`, `drivers/bootcount/bootcount_env.c`, `common/autoboot.c` | CONFIG_BOOTCOUNT_LIMIT + CONFIG_BOOTCOUNT_ENV, bootlimit=5 als Vorgabe |

**Korrektur eines früheren Befunds:** swupdate schreibt das U-Boot-Env sehr wohl (sw-description hat einen
`uboot:`-Abschnitt, Bootloader-Handler ist gebaut, Env auf der eMMC bei 0x3f0000/0x3f8000, `/etc/fw_env.config`).
Bricht der Upload ab oder ist das Paket kaputt, bleibt `bootpart` unverändert (im Test: `recovery_status=in_progress`,
`bootpart=1`, Slot 1 unberührt).

## 2. Test des Flash-Wegs (ohne Dongle, echtes swupdate)

`app/android/hosttest/swupdate-real.sh` (ACP) baut swupdate 2025.05 aus den Quellen (U-Boot-Handler mit Env-Datei,
mongoose, raw, gzip, sha256), startet es mit der schlanken Update-Seite als Dokumentwurzel und lädt mit **dem
App-Code** (`DongleHttp.upload`) hoch. Ergebnis 10.12.2026:

- Test-.swu aus der neuen sw-description (Geräte auf Dateien umgebogen): HTTP 200, „SWUPDATE successful“, Env danach
  `bootpart=2 upgrade_available=1 bootlimit=3 ab_try=2`, Slot 2 = Image, Slot 1 unberührt.
- Echtes Release `dongle-3-20261210` (35 400 704 B) im Trockenlauf (`-n`, Hardware aaw1-cs317 1.0): HTTP 200,
  „SWUPDATE successful“.
- Die Upstream-Weboberfläche (`BR2_PACKAGE_SWUPDATE_INSTALL_WEBSITE=n`) wird für den Upload nicht gebraucht; `POST
  /upload` ist im swupdate-Binary.
- Nebenbefund swupdate 2025.05: die Antwort auf `/upload` ist kaputt formatiert (`HTTP/1.1 200 OK\r\n%sContent-Length:
  43 \r\n\r\nContent-Type: text/plain\r\nConnection: close\r\nOk, d3.swu - 6 bytes.`). Status stimmt, die App prüft nur
  den Status; die Meldung wird ab 1.0.52 bereinigt (`DongleHttp.uploadText`).

## 3. Lücken im Rückfall (vorher) und Abhilfe (jetzt)

Der Rückfall greift nur, wenn ein fehlschlagender Start **mit einem Reset endet**, denn U-Boot zählt nur Starts.

| Fehlerfall | vorher | jetzt |
|---|---|---|
| Kernel-Panik / Oops | Kernel hing ewig (`CONFIG_PANIC_TIMEOUT` 0, kein `panic=`), kein Zählen. Erst Zündung aus/an zählte, Rückfall nach 6 Zündungen | `panic=5` in boot.cmd: Reset nach 5 s, Rückfall nach 4 Starts (≈1 min) |
| Userspace hängt in einem init-Skript | nie bestätigt, aber auch kein Reset (wie oben, nur über Zündungen) | `ab-boot` läuft als S01 im Hintergrund, Neustart nach 90 s, Hardware-Watchdog falls `reboot` hängt |
| aa-proxy-rs startet nicht / stürzt ab / Web-Server tot | **bestätigt** von `S99bootcount-reset` (setzte `upgrade_available=0`, sobald S99 lief) → kein Rückfall möglich | Bestätigung nur bei gleicher PID in zwei Prüfungen 3 s auseinander und Antwort auf `GET /version` (Port aus `config.toml`, `webserver = ""` → nur PID) |
| Kernel findet die eMMC/Root nicht (`rootwait` wartet ewig) | Hänger | 4.19: unverändert (siehe 5.); Mainline: `rootwait=<s>` |

`ab-boot` (`board/aaw1-cs317/rootfs_overlay/usr/sbin/ab-boot`):
- Probestart (`upgrade_available=1`): öffnet `/dev/watchdog` (dw_wdt, Vorgabe 30 s) und füttert es alle ≤6 s. Bei
  Erfolg: `fw_setenv upgrade_available 0`, dann `bootcount 0`, dann `ab_try` löschen (einzelne Aufrufe; die erste
  Zeile allein stoppt das Zählen schon, ein Stromausfall dazwischen kann also keinen falschen Rückfall auslösen;
  `fw_setenv -s` erwartet je nach libubootenv-Version ein anderes Format, im Test bemerkt). Danach magisches `V` und
  Schließen: dw_wdt hat am RV1126 keine Reset-Leitung (`dw_wdt_stop` setzt nur `WDOG_HW_RUNNING`), der Kernel füttert
  ihn weiter. Ohne Erfolg: Grund nach `/data/ab-history.log`, `sync`, `reboot -f`.
- Rückfall erkannt (`ab_try` ≠ laufender Slot, `upgrade_available=0`): einmal protokolliert, `ab_try` gelöscht.
- Status `/run/ab.json` (nur RAM): `slot`, `other`, `version`/`other_version` (aus `/etc/image-version` der
  Partition, schreibgeschützt mit `noload` eingehängt, damit das `/etc`-Overlay auf `/data` nichts verdeckt),
  `upgrade_available`, `bootcount`, `bootlimit`, `state` (normal/trial/ok/failed/fallback/error), `detail`, `last`.
  swupdate liefert es als `http://10.0.0.1:8080/ab.json` (Symlink im Image) – unabhängig von aa-proxy-rs.
- `S99bootcount-reset` ist für cs317 abgeschaltet (`BR2_PACKAGE_BOOTCOUNT_RESET=n`).
- Hosttest `board/aaw1-cs317/tests/ab-boot-test.sh` (dash und busybox sh, Env-Datei über libubootenv): 20 Prüfungen
  grün (Normalstart, Bestätigung inkl. Watchdog-Bytes, kein Proxy, keine Antwort, Web aus, anderer Port, Rückfall).

`bootlimit=3` statt 5: Rückfall auf dem 4. unbestätigten Start. Ein Zündung-aus während der ~20 s Probestart zählt als
Fehlstart; bei 3 bleibt dafür Luft.

## 4. App (1.0.52)

Pakete > Dongle-Firmware > „Version und Partitionen abfragen“: `/version` über 9999 wie bisher, zusätzlich
`/ab.json` über 9997 bzw. direkt 10.0.0.1:8080 (`DongleApi.abStatus`, Text `DongleHttp.abSummary`, Hosttest).
Kotlin-Teil nicht kompiliert (Prüfbau aus der Sitzung gesperrt).

## 5. Grenzen und Mainline-Kernel 7.3.8

- U-Boot liegt außerhalb der A/B-Slots (eMMC 8 MiB, nicht in der sw-description) und wird per App nie geändert.
  Hänger **vor** S01 ohne Panik deckt seit buildroot `36442aa` das Startskript ab (liegt im Slot, übernommen vom
  Mainline-Board cb1cef6): nur bei `upgrade_available=1` schaltet boot.scr den dw_wdt ein (`mw.l` TORR 0xff, CRR 0x76,
  CR 1, ≈21 s bei 100 MHz pclk) und setzt `watchdog.handle_boot_enabled=0` (4.19 kennt `watchdog.open_timeout` nicht;
  so füttert der Kernel den laufenden Watchdog nicht, bis ab-boot `/dev/watchdog` öffnet). Rand: von `mw.l CR=1` bis ab-boot
  `/dev/watchdog` öffnet (Kernel laden, Boot, overlay_init, S01) muss unter dem Timeout bleiben (≈21 s bei 100 MHz,
  43 s bei 50 MHz); laut Boot-Thread liegt S01 bei wenigen Sekunden (bootdiag misst es). overlay_init hängt /data
  mit busybox mount ein, ohne fsck. Ein ausnahmsweise langsamer guter Start kostet höchstens einen der 3 Versuche.
  Ungeprüft: pclk/Timeout am Gerät. Fehlerfall: jeder Probestart setzt zurück und fällt auf den alten Slot (sicher, aber Update geht dann nie).
- boot.cmd liegt **im Slot** (`/boot/boot.scr`), also kann ein Mainline-Slot eigene Parameter mitbringen. Für den
  Mainline-Kernel nötig: `panic=5`, `rootwait=15` (ab Linux 6.5 mit Zeitlimit, danach Panik → Reset; NICHT in die
  4.19-boot.cmd, 4.19 kennt `rootwait=<s>` nicht), DTS-Alias `mmc0 = &emmc`, damit die eMMC `/dev/mmcblk0` bleibt
  (`root=`, `/etc/fw_env.config`, swupdate-Geräte und `ab-boot` nutzen den Namen), dw_wdt im DTS an.
- Ohne funktionierendes `fw_setenv` (falsches Gerät) bestätigt der neue Slot nie → Rückfall nach 4 Starts. Das ist
  gewollt sicher, aber ein Mainline-Image ohne Alias fällt so jedes Mal zurück.
- Nicht am Gerät geprüft: `/dev/watchdog` vorhanden und füttert, `fw_setenv` auf der eMMC, Rückfall-Kette real.

## 6. Test am Gerät (Vorschlag, nur auf Daniels Wort)

1. Dongle-4 per App einspielen, danach `cat /data/ab-history.log` und `http://10.0.0.1:8080/ab.json` → `state ok`.
2. Rückfall absichtlich: `/data/etc/init.d/S45aa-proxy-rs` als `exit 0`-Stub anlegen (Overlay), Dongle-4 noch
   einmal einspielen → 4 Neustarts, danach alte Partition, `state fallback`; Stub löschen.
