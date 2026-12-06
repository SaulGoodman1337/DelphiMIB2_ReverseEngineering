# WiCAN Pro: Firmware mit VZE-Kamera, Releases und automatischem Upstream-Merge

Stand 04.12.2026 23:55 (MEZ), Thread „VZE-Kamera auf WiCAN Pro umsetzen“. Auftrag von Daniel (23:38): Repo forken,
die Änderung einbauen und eine Pipeline bauen, die Releases automatisch erzeugt und Upstream automatisch mergt.

## Ort
- Fork `SaulGoodman1337/wican-fw` (Daniel forkt selbst, weil der Claude-Zugang weder forken noch Repos anlegen darf).
  Standardzweig `vze-pro`.
- Vollständiger Patch zusätzlich hier: [`wican-pro-vze/0001-vze-kamera-pipeline.patch`](wican-pro-vze/0001-vze-kamera-pipeline.patch)
  (gegen meatpiHQ/wican-fw `wican-pro` @ `e66db4c`). Anwenden mit `git am`.
- Basis war der Entwurf `firmware/wican-vze/` (DelphiMIB2_AppConnectPlus, Zweig `claude/project-thread-hqefem`),
  erweitert um die Punkte aus [wican-pro-vze-ohne-firmware-mod.md](wican-pro-vze-ohne-firmware-mod.md).

## Änderungen gegenüber dem Entwurf
1. **Wecken über CAN.** Der Transceiver ist ein **TJA1044GT/3** (Schaltplan `sch/wican_obd_pro_sch_v151.pdf`,
   Block „CAN“: STB an GPIO 38 mit 51 kΩ nach 3V3, RXD an GPIO 1, TXD an GPIO 2, VIO 3V3, VCC 5V). Im Standby meldet er
   ein Wake-up-Muster auf dem Bus mit RXD = low. Vor jedem Leichtschlaf schaltet `vze_cam_sleep_prepare()` deshalb
   GPIO-Wakeup auf GPIO 1 (Low-Pegel) scharf. Weckt die CAN-Aktivität, startet `sleep_mode.c` neu wie beim Wecken über
   die Spannung. Liegt RX schon vor dem Schlaf auf low (Transceiver ohne Versorgung), bleibt das CAN-Wecken aus. Sonst
   würde jeder Zyklus wecken.
   Ablauf im Auto: Aufschließen → Gateway wach → der Kombi fragt (Regel 1 leitet auf Pin 6/14) → WiCAN wacht auf und
   startet in etwa 1–3 s → die nächste Kombi-Anfrage (etwa 5 s später) wird beantwortet.
2. **Wachhalten.** Solange eine Kombi-Sitzung läuft, setzt `sleep_mode.c` im Zustand LOW_VOLTAGE den Schlaftimer
   zurück. So schläft der WiCAN bei Motor aus nicht weg, solange der Kombi bedient wird.
3. **Sitzungsende statt fester 30 s.** Der Kombi ist nach dem Handshake vermutlich still (nicht belegt, wird mitgeloggt).
   Die 30-s-Regel des Entwurfs hätte den HeartBeat abgeschaltet und den Fehler zurückgebracht (App-Test: 13 s Pause →
   Fehler). Neu:
   - online, solange der Motor läuft (Spannung ≥ Schlafschwelle, `vehicle.c`) oder die letzte Kombi-Anfrage jünger als
     `IDLE` ist (Standard 10 min);
   - sofort offline, wenn kein Steuergerät mehr quittiert (TWAI error passive/bus off). Dann schläft das Fahrzeug, und
     weitere Frames würden es nur wecken;
   - offline wird nichts gesendet, die nächste Kombi-Anfrage startet neu.
   **Offener Punkt:** Ob unser HeartBeat das Gateway wachhält (Diagnose-CAN-Aktivität), ist nicht gemessen. Schlimmster
   Fall: Das Fahrzeug bleibt nach dem Abschließen bis zu `IDLE` Minuten länger wach. Test: abschließen und im Log nach
   „offline“ schauen, Ruhestrom mit Zange.
4. **Schild-TTL.** Kommt `TTL` Minuten (Standard 10) kein neues Tempo von der App, wird das Schild gelöscht, damit kein
   altes Limit stehen bleibt.
5. **SD-Log** `vze.log` auf der microSD des WiCAN (gepuffert, alle 10 s, Rotation bei 1 MB nach `vze_old.log`).
   Inhalt: Start/Weckgrund, jede Kombi-Anfrage (Opcode/Fkt), online/offline mit Grund, Schildwechsel, TX-Zähler.
6. **TWAI immer an.** Ist VZE an, wird der CAN-Controller nach der Protokollwahl im Normalmodus (nicht silent) gestartet,
   auch im ELM327/AutoPID-Betrieb.
7. **Befehle** `VZE <km/h>`, `VZE ?`, `VZE ON|OFF`, `VZE IDLE <min>`, `VZE TTL <min>` über BLE/WLAN, mit Antwortzeile.
   Einstellungen im NVS-Namensraum `vze`.

## Pipeline
- `vze-build.yml`: Container `espressif/idf:v6.0.2` (die Upstream-`dependencies.lock` verlangt IDF 6.0.2),
  `idf.py build` und `idf.py merge-bin`. Bei jedem Push auf `vze-pro` und beim Start per Hand entsteht ein Release
  `vze-<Datum>-<sha>` mit `*-ota.bin` (WiCAN-Weboberfläche), `*-komplett-usb.bin` (esptool ab 0x0), Bootloader,
  Partitionstabelle und SHA256SUMS. Pull Requests werden nur gebaut.
- `upstream-sync.yml`: täglich 03:17 UTC und per Hand. Holt `meatpiHQ/wican-fw` `wican-pro`, spiegelt ihn nach
  `upstream-wican-pro` und mergt auf `auto/upstream-merge`. Dann folgt ein Testbuild (Aufruf von `vze-build.yml`), und
  nur bei Grün wird `vze-pro` vorgespult und ein Release angestoßen. Bei Konflikt, rotem Build oder einem verweigerten
  Push öffnet die Pipeline ein Issue, `vze-pro` bleibt unverändert. Grenze: Ändert Upstream Dateien unter
  `.github/workflows`, darf der Actions-Token nicht pushen, dann kommt ein Issue.
- Die Upstream-Workflows (Docs, Fahrzeugprofile) laufen nur auf `main`, das wir nicht anfassen.

## Stand Fork und Build (05.12.2026 00:10)
- Fork `SaulGoodman1337/wican-fw` angelegt (Daniel), Zweig `vze-pro` gepusht, Standardzweig = `vze-pro` (Daniel).
- Build 1 rot: Upstream-`dependencies.lock` wurde unter Windows erzeugt, die Hashes der Git-Komponenten
  (`meatpihq/usb_host_ch34x_vcp`, `nopnop2002/sqlite3`) passen unter Linux nicht („component is corrupted“). Fix nur im
  CI: `component_hash` der Git-Quellen vor dem Build entfernen, die Commits bleiben gepinnt (Commit `2d0a3d1`).
- Build 2 grün, erstes Release
  [`vze-20261204-2d0a3d1b`](https://github.com/SaulGoodman1337/wican-fw/releases/tag/vze-20261204-2d0a3d1b):
  OTA-Image 3,57 MB (App-Partition 0x4EE000, 31 % frei), USB-Komplettimage 3,64 MB. Die interne Versionskennung endet auf
  `-dirty`, weil das CI die Lock-Datei anpasst. Das ist nur kosmetisch.
- Der Upstream-Merge läuft erstmals in der Nacht (03:17 UTC). Aktuell ist Upstream schon enthalten, also kein Merge.

## Prüfung
- `vze_cam.c` übersetzt fehlerfrei mit ESP-IDF 6.0.2 (Xtensa GCC 15.2, `-Wall -Wextra -Werror`) in einem Testprojekt.
- Der Gesamtbuild läuft nur in GitHub Actions, weil die Komponenten-Registry von Espressif aus der Cloud-Umgebung
  gesperrt ist.
- Nichts geflasht. Aufspielen nur auf Daniels Anweisung, per OTA in der WiCAN-Weboberfläche. Zurück geht es jederzeit
  mit der Original-Firmware.
