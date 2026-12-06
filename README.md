# DelphiMIB2 Reverse Engineering

Dekompilate, Analysen, Firmware-Befunde und Forschung zum VW-Radio MIB2 STD Delphi 08xx
(Firmware MST2_EU_VW_P0879D, HMI H29.319.115, QNX 6.5 ARMv7) und zu Android Auto.

Einstieg: [INDEX.md](INDEX.md).

Bauteile fuer den SD-Karten-Build und die App liegen im Repo DelphiMIB2_AppConnectPlus, das
dieses Repo als Submodul `reverse-engineering/` einbindet.

## Inhalt
- `docs/analysis/`: Befunde, Designs und Index (README.md, ARCHIVE.md)
- `docs/reverse-engineering/`: Ablage der Reverse-Engineering-Notizen
- `research/androidauto-oem/`: Disassembly, ELF-Inventar, Symbole, Ghidra-Export
- `research/video-codecs/`: Video-Codec- und Notification-ABI-Untersuchung
- `firmware/mib2/`: Update-Paket MST2_EU_VW_P0879D, grosse Dateien in 40-MiB-Teilen, mit SHA256
- `toolchain/qnx-sdp/`: QNX SDP 6.5.0 DVD-ISO in 40-MiB-Teilen, mit SHA256

## Nicht enthalten
- Logs, Geraetedumps (fs0*, mmc0t177 u. a.), Persistenz-Datenbanken, Secrets.

Herkunft: Inhalte aus SaulGoodman1337/mib2delphiappconnect60fpsmod (Branch main, Stand 06.12.2026).
