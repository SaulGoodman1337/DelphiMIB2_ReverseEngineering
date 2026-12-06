#!/usr/bin/env python3
"""Nachladbares Routing im Gateway J533 (5Q0 907 530 AJ, SW 1244, Lear) - Regel-Generator.

Befund aus der Dekompilierung (docs/analysis/gateway-nachladbares-routing.md):
  UDS WriteDataByIdentifier 0x2E, DID 0x05F0..0x05F9 = Regel 0..9, genau 12 Datenbytes:
    [0]    aktiv (0x01) / inaktiv (0x00)
    [1]    Quellbus  (0x10..0x15)
    [2..5] Empfangs-CAN-ID auf dem Quellbus (Big Endian, < 0x20000000)
    [6]    Zielbus   (0x10..0x15, != Quellbus)
    [7..10] Sende-CAN-ID auf dem Zielbus (Big Endian, < 0x20000000)
    [11]   Prüfbyte = (CRC-32(zlib) über Bytes 1..10) >> 24  (big-endian, FUN_000b4718)
  Zugriff: Sitzung 0x10 0x40 (0x03 gibt NRC 0x31!), Security Access 0x27 0x03/0x04, Key = Seed + 0x4E87 (Login 20103),
  danach Werkstattcode 2E F1 98 + 6 Byte (sonst NRC 0x24), erst dann 2E 05Fx.
  Gespeichert im Gateway-EEPROM ab 0x0C68 (10x12 Byte + CRC-16/ARC), wirksam nach Gateway-Neustart.
Buscodes (aus FUN_0003737c + Descriptor-Auswahl FUN_0009edec):
  0x10 Diagnose-CAN (OBD Pin 6/14)    0x11 Bus mit Airbag_01   0x12 Komfort/Kombi-CAN (KOMBI_01, VZA-ASG 0x17332101)
  0x13 Infotainment-CAN (Radio)       0x14 Bus mit LH_EPS_03   0x15 Extended-CAN (Kamera, VZA-FSG 0x17332110)
"""
import argparse, struct, zlib

BUS = {"diag": 0x10, "airbag": 0x11, "kombi": 0x12, "info": 0x13, "eps": 0x14, "ext": 0x15}

def rule(active, src, rx_id, dst, tx_id):
    if src == dst: raise ValueError("Quellbus == Zielbus wird vom Gateway abgelehnt (NRC 0x31)")
    for b in (src, dst):
        if not 0x10 <= b <= 0x15: raise ValueError("Bus muss 0x10..0x15 sein")
    for i in (rx_id, tx_id):
        if i >= 0x20000000: raise ValueError("CAN-ID muss < 0x20000000 sein")
    body = bytes([src]) + struct.pack(">I", rx_id) + bytes([dst]) + struct.pack(">I", tx_id)
    chk = (zlib.crc32(body) >> 24) & 0xFF   # Big-Endian-Rueckgabe -> unterstes Byte = oberstes zlib-Byte; am Auto per Autosuche zu bestaetigen
    return bytes([1 if active else 0]) + body + bytes([chk])

def key(seed): return (seed + 0x4E87) & 0xFFFFFFFF

def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--slot", type=int, default=0, help="Regel 0..9 (DID 0x05F0+slot)")
    p.add_argument("--src", default="diag"); p.add_argument("--dst", default="kombi")
    p.add_argument("--rx", default="17332110"); p.add_argument("--tx", default="17332110")
    p.add_argument("--off", action="store_true", help="Regel deaktivieren (Rückweg)")
    p.add_argument("--seed", help="Seed aus 67 03 xx xx xx xx (hex) -> Key ausgeben")
    a = p.parse_args()
    if a.seed:
        s = int(a.seed, 16); print("27 04 %08X" % key(s)); return
    src = BUS.get(a.src, None) or int(a.src, 16); dst = BUS.get(a.dst, None) or int(a.dst, 16)
    r = rule(not a.off, src, int(a.rx, 16), dst, int(a.tx, 16))
    did = 0x05F0 + a.slot
    print("Regel %d (DID %04X): %s" % (a.slot, did, r.hex(" ").upper()))
    print("UDS:   2E %02X %02X %s" % (did >> 8, did & 0xFF, r.hex(" ").upper()))
    print("MX+:   STPX h:710, d:2E%04X%s, r:1" % (did, r.hex().upper()))

if __name__ == "__main__":
    main()
