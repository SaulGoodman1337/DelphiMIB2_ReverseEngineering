# AppConnect Analyse – Einstieg und Abdeckung

## Umfang

Firmware Delphi 08xx, EXTBIN_APPS sowie STDF/STDB und weitere Komponenten, soweit für AppConnect und dessen Laufzeitabhängigkeiten erforderlich. Keine Analyse von Bootloader/Flash als Voraussetzung für Funktionsentwicklung. EXTBIN ist ein gzip-TAR. Die HMI kann Java/J9-JXE und native ELF-Komponenten enthalten; JXE ist nicht automatisch als normale Java-JAR dekompilierbar.

## Vorhandene Befunde

- [Nativer Gesamtexport, Receiver-Endpunkte, HMI und Autostart-Evidenz](native-coverage.md): 38 ELF, 48.269 erkannte Funktionen vollständig exportiert, 193 Java-Klassen disassembliert; beide JXE aus IFS gewonnen.

- [AndroidAuto OEM Atlas](../../research/androidauto-oem/README-DE.md), [Ghidra-Export](../../research/androidauto-oem/ghidra-output/coverage.txt): 2214 erkannte, 2214 dekompilierte, 0 fehlgeschlagene Funktionen. Externe und nicht erkannte Funktionen ausgeschlossen.
- [AA Funktions-/Patchatlas](../../research/androidauto-oem/10-patch-atlas.md)
- [Autostart Startservice](../rc6-autostart-research.md) und [Video-Focus-/HMI-Pfad](../rc6-video-focus-capability-audit.md)
- [Funktionskatalog](../CAPABILITIES.md)

## Reproduzierbare Analyse

1. `tools/appconnect_inventory.py`: prüft EXTBIN-SHA256, inventarisiert TAR-Mitglieder und alle ELF, erfasst DT_NEEDED/SONAME, sucht AppConnect-Wurzeln, traversiert direkte/transitive Abhängigkeiten, markiert fehlende und mehrdeutige Auflösungen und HMI-Kandidaten.
2. `tools/decompile_appconnect.py`: verifiziert alle ausgewählten ELF-Hashes, importiert jede Datei getrennt in Ghidra, exportiert erkannte Funktionen und deren Pseudocode sowie Fehler-/Laufstatus. Kein OEM-Code wird ausgeführt.
3. Weitere Image-/HMI-Analyse: fehlende Abhängigkeiten zuordnen; dlopen-/Plug-in-Pfade und Java/JXE erfassen. Xref-/Funktionsatlas für 38 native ELF liegt lokal vor; semantische Dokumentation folgt je Modul.
4. Rekompilierung erst nach buildfähiger Rekonstruktion und passendem QNX SDK; symbolische Pseudocode-Ausgabe ist keine Bibliothek.

Ausgaben können groß sein; private lokale Artefakte vorziehen, keine OEM-Rohdaten öffentlich publizieren. Jeder unvollständige Export muss klar gekennzeichnet sein.

- [Analysearchive und SHA-256](ARCHIVE.md)

- [AP Protection – Auslöser](ap-protection-ausloeser.md): 11 feste Dateien, Prüfung durch VIP zur Laufzeit, Reaktion EMB; sichere und verbotene Pfade für Patches.

- [Java-HMI: Reconnect, StartService und Auto Video Focus](hmi-autostart.md) – 24.735 ROM-Klassen konvertiert, 470 relevante Bytecode-Exporte; OEM-Autostartpfad statisch nachgewiesen.

- [AA Medienmetadaten und Playback-Status](aa-media-metadata.md) – erster B2-Funktionspfad.
- [QNX SDP 6.5.0 – Toolchain-Plan](qnx-sdk.md).

- [OEM-Medienmodell und Java-HMI-Adapter](aa-media-hmi.md) – OEM-List/Property-Pfad, Source-Ownership und compile-only Typprüfung.

- [AA Cluster-Navigation](aa-cluster-navigation.md): 770 zusätzliche ausgewählte Navigationsklassen, Receiver- und OEM-BAP-Pfad, offene Integration.
- [SD-Karten-Overlay beim Radiostart](sd-overlay-boot.md) – SD-Hook `delphi.sh` nur bei `/tmp/developer` (OTP-Entwicklungsgerät, gesetzt von `SysInfo -c`); flüchtiges Overlay per `ln -sP` nach `/proc/boot`.
- [Direktverbindung Handy ↔ MIB ohne Dongle](bt-pan-5ghz-direktverbindung.md) – Bluetooth-PAN (für AA zu langsam), 5-GHz-WLAN (Hardware-Grenze), Board-Profile der Modulfirmware D409, Vorschlag AA per TCP über den Radio-Hotspot; Messbaustein `features/nettest`.
