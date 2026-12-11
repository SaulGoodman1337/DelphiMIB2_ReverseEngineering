# QNX SDP 6.5.0 – Build-Voraussetzung

Eigentümer meldet Besitz der Datei `qnxsdp-6.5.0-201007091524-dvd.iso` am 29.11.2026. ISO bisher nicht im Arbeitsbereich bereitgestellt; keine Prüfung des Inhalts, der Prüfsumme, Lizenz, Installation oder Compilerfunktion erfolgt. Keine ISO oder proprietäre SDK-Dateien ins Git einchecken.

## Sobald für native Rekonstruktion benötigt
- ISO-Größe/SHA256 erfassen; Inhalt read-only inventarisieren, Host-Installer/Architektur feststellen. Lizenzgerechte Installation in isolierter kompatibler Entwicklungsumgebung.
- QNX_HOST/QNX_TARGET, qcc -V und ARM little-endian Compilerprofile prüfen. ARM ELF32 EABI5/QNX Interpreter und importierte Bibliotheken des OEM vergleichen. SDP-Version allein garantiert keine binäre Kompatibilität, insbesondere C++-ABI, STL und Receiver-Symbole.
- Bestehendes tools/check_qnx_sdk.py nutzen, ggf. an SDK anpassen; minimale Host-/Crosscompile-Probe, readelf-Vergleich (ELF header, interpreter, NEEDED, symbols, relocations, ARM attributes). Keine automatische Zielgeräteausführung.
- Erst nach rekonstruiertem Quelltext und ABI-Nachweis konkrete Libraries kompilieren. Java HMI benötigt gesonderte J9/Classfile-Toolchain, nicht qcc.
