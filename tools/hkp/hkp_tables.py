#!/usr/bin/env python3
"""HKP-Anwendung (m3poc_78k0r_APP.bin, 90112 Byte, SHA-1 01f898f1...) statisch zerlegen.

Liest nur. Aufruf: python3 -I hkp_tables.py m3poc_78k0r_APP.bin
Basisadresse der Datei im HKP-Flash: 0x20000 (metainfo2.txt, ImageStartAdr).
Gibt aus: Fan_*-Zustandsnamen und die Nachrichten-Dispatch-Tabelle (ID -> Handleradresse).
Disassembler: GNU binutils 2.42 (Ubuntu apt-get source binutils), configure --target=rl78-elf, make all-binutils,
  objdump -D -b binary -m rl78 --adjust-vma=0x20000 app.bin
  Achtung: das ist der RL78-Befehlssatz (Nachfolger des 78K0R). Er ist nahezu, aber nicht sicher vollstaendig
  binaerkompatibel; Treffer in Datenbereichen (0x0..0x700) sind Tabellen, kein Code.
"""
import hashlib, re, struct, sys
d = open(sys.argv[1], 'rb').read()
assert hashlib.sha1(d).hexdigest() == '01f898f1c83be6fa971245211f5341a4f8bf35f2', 'anderer Build'
for m in re.finditer(rb'Fan_[A-Za-z_]+', d):
    print('0x%05x %s' % (0x20000 + m.start(), m.group().decode()))
p = 0x102
ents = []
while True:
    a = struct.unpack_from('<I', d, p)[0]
    i = struct.unpack_from('<H', d, p + 4)[0]
    if not (0x20000 <= a < 0x36000):
        break
    ents.append((i, a)); p += 6
print('Dispatch-Tabelle ab 0x20102, %d Eintraege (ID:Handler):' % len(ents))
print(' '.join('%x:%x' % e for e in ents))
