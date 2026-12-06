#!/usr/bin/env python3
"""vip_build.py - VIP-Partitions-Build-Harness.

Zweck: Aus einem (ggf. an Funktionstabellen geaenderten) VIP-Abbild ein gueltiges,
flashbares Partitions-Image erzeugen. Die einzige container-weite Integritaetsgroesse,
die beim Schreiben konsistent sein muss, ist die Kopf-Pruefsumme bei 0x20
(CRC32/IEEE ueber Bytes 0x24..Dateiende, little-endian). Diese Harness berechnet sie
nach jeder Aenderung neu und verifiziert Groesse, Magic und Kopf-CRC.

KEIN Geraetezugriff. KEIN Flashen. Reines Host-Werkzeug. Das signierte OEM-Update-
Paket (metainfo2.txt + [Signature]) bleibt unberuehrt; ein geaendertes Image wird
NIE in dieses Paket zurueckgefuehrt, sondern ausschliesslich ueber VIPUpdate -p 1|2
geschrieben (siehe docs/analysis/vip-firmware-weg-vorbereitung.md).

Belegte Konstanten (verifiziert 04.12.2026 gegen VIP1.bin/VIP2.bin, Version 1251):
  Groesse        2 621 440 Byte
  Magic @0x28    22 66 88 55 33 CC
  Kopf-CRC @0x20 CRC32(d[0x24:]) LE   (VIP1 0x5FDC32F2, VIP2 0xC52C7417)
  Whole-File-CRC CRC32(d)  (VIP1 0x68563677, VIP2 0xDF1659A9 = metainfo)
"""
import argparse, struct, zlib, sys, hashlib

SIZE      = 2621440
MAGIC_OFF = 0x28
MAGIC     = bytes.fromhex("226688553 3cc".replace(" ", ""))
CRC_OFF   = 0x20
CRC_BODY  = 0x24          # Kopf-CRC deckt 0x24..Ende
HDR_GUARD = 0x24          # 0x00..0x23 ist Kopf (CRC-Feld + Groessen), nicht patchen


def load(path):
    d = bytearray(open(path, "rb").read())
    if len(d) != SIZE:
        sys.exit(f"FEHLER: {path} hat {len(d)} Byte, erwartet {SIZE}")
    if bytes(d[MAGIC_OFF:MAGIC_OFF+6]) != MAGIC:
        sys.exit(f"FEHLER: Magic bei 0x28 fehlt ({bytes(d[MAGIC_OFF:MAGIC_OFF+6]).hex()})")
    return d


def header_crc(d):
    return zlib.crc32(bytes(d[CRC_BODY:])) & 0xFFFFFFFF


def verify(d, label=""):
    stored = struct.unpack_from("<I", d, CRC_OFF)[0]
    calc   = header_crc(d)
    whole  = zlib.crc32(bytes(d)) & 0xFFFFFFFF
    ok = stored == calc
    print(f"  {label}size={len(d)} magic=OK kopf-CRC@0x20 stored={stored:#010x} "
          f"calc={calc:#010x} {'OK' if ok else 'MISMATCH'} whole-file-CRC={whole:#010x} "
          f"sha256={hashlib.sha256(bytes(d)).hexdigest()[:12]}")
    return ok


def apply_patches(d, patches):
    """patches: Liste (offset:int, data:bytes). Schreibt data an offset, in-place."""
    for off, data in patches:
        if off < HDR_GUARD:
            sys.exit(f"FEHLER: Patch bei {off:#x} liegt im Kopfbereich (<{HDR_GUARD:#x}) - verweigert")
        if off + len(data) > SIZE:
            sys.exit(f"FEHLER: Patch bei {off:#x}+{len(data)} ueberschreitet Imagegroesse")
        if MAGIC_OFF <= off < MAGIC_OFF+6 or off < MAGIC_OFF+6 <= off+len(data):
            sys.exit(f"FEHLER: Patch bei {off:#x} wuerde Magic bei 0x28 beruehren - verweigert")
        d[off:off+len(data)] = data
    return d


def reseal(d):
    """Kopf-CRC@0x20 neu setzen, sodass das Image wieder konsistent ist."""
    struct.pack_into("<I", d, CRC_OFF, header_crc(d))
    return d


def parse_patchfile(path):
    """Textdatei: je Zeile  <hex-offset> <hex-bytes>   (# Kommentar erlaubt)."""
    out = []
    for ln in open(path):
        ln = ln.split("#", 1)[0].strip()
        if not ln:
            continue
        off_s, hx = ln.split(None, 1)
        out.append((int(off_s, 16), bytes.fromhex(hx.replace(" ", ""))))
    return out


def main():
    ap = argparse.ArgumentParser(description="VIP-Partitions-Build-Harness (Host, kein Flashen)")
    ap.add_argument("infile")
    ap.add_argument("-o", "--out")
    ap.add_argument("-p", "--patch", help="Patchdatei: <hex-offset> <hex-bytes> je Zeile")
    ap.add_argument("--set", nargs=2, metavar=("OFF", "HEX"), action="append",
                    help="Einzel-Patch: Offset(hex) Bytes(hex), mehrfach moeglich")
    ap.add_argument("--selftest", action="store_true",
                    help="Round-Trip: ohne Patch muss Ausgabe == Eingabe sein")
    a = ap.parse_args()

    d = load(a.infile)
    print("Eingang:"); verify(d, "  ")

    if a.selftest:
        import copy
        orig = bytes(d)
        reseal(d)
        print("Selftest (kein Patch, reseal):")
        same = bytes(d) == orig
        verify(d, "  ")
        print(f"  Round-Trip identisch zur Eingabe: {'JA' if same else 'NEIN'}")
        # Demo: ein Nutzdaten-Byte kippen -> Kopf-CRC muss sich aendern, Magic bleibt
        probe = bytearray(orig)
        probe[0x1000] ^= 0xFF
        c_before = struct.unpack_from("<I", probe, CRC_OFF)[0]
        reseal(probe)
        c_after = struct.unpack_from("<I", probe, CRC_OFF)[0]
        print(f"  Demo-Patch @0x1000: Kopf-CRC {c_before:#010x} -> {c_after:#010x} "
              f"(aendert sich: {'JA' if c_before != c_after else 'NEIN'}), "
              f"zurueckgepatcht==Stock: {'JA' if (lambda x: (x.__setitem__(slice(0x1000,0x1001), orig[0x1000:0x1001]), reseal(x), bytes(x)==orig)[-1])(bytearray(probe)) else 'NEIN'}")
        return

    patches = []
    if a.patch:
        patches += parse_patchfile(a.patch)
    if a.set:
        patches += [(int(o, 16), bytes.fromhex(h.replace(" ", ""))) for o, h in a.set]
    if patches:
        print(f"Wende {len(patches)} Patch(es) an:")
        for off, data in patches:
            print(f"  @{off:#08x}  {data.hex()}  ({len(data)} Byte)")
        apply_patches(d, patches)

    reseal(d)
    print("Ausgang:"); verify(d, "  ")
    if a.out:
        open(a.out, "wb").write(bytes(d))
        print(f"Geschrieben: {a.out}")
    elif patches:
        sys.exit("Patches angewandt, aber kein -o/--out angegeben.")


if __name__ == "__main__":
    main()
