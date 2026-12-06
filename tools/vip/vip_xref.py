#!/usr/bin/env python3
"""Statische Querverweis-/Disassemblier-Hilfe fuer VIP1.bin (VIP_20191212_SOP4.1, sha256 e1892b72...1716).
Nur lesend. Pfad zu VIP1.bin per Umgebungsvariable VIP_BIN (Standard: ../mib2patch/firmware/VIP1.bin).
Benutzt fuer docs/analysis/ioc-routing-pruefung.md: LDR/ADR-Literal-Xrefs, BL-Aufrufer, Funktionsanfang, Thumb-Disassembly (capstone).
Beispiel: python3 -I -c "import sys;sys.path.insert(0,\"tools/vip\");from vip_xref import *;print(dis(0x80089160,40))"
"""
# VIP xref/disasm helper (read-only). usage via import
import struct, capstone, re, sys
import os
IMG=open(os.environ.get('VIP_BIN','../mib2patch/firmware/VIP1.bin'),'rb').read()
FOFF=0x594; BASE=0x80000000; SZ=0x1EFBA8
CODE=IMG[FOFF:FOFF+SZ]
DATA_FOFF=0x1F013C; DATA_BASE=0x80418E40; DATA_SZ=0x12ACB
def f2a(o): return BASE+o-FOFF
def a2f(a): return a-BASE+FOFF
def rd32(a):
    if BASE<=a<BASE+SZ: return struct.unpack_from('<I',CODE,a-BASE)[0]
    if DATA_BASE<=a<DATA_BASE+DATA_SZ: return struct.unpack_from('<I',IMG,DATA_FOFF+a-DATA_BASE)[0]
    return None
def rd(a,n):
    if BASE<=a<BASE+SZ: return CODE[a-BASE:a-BASE+n]
    if DATA_BASE<=a<DATA_BASE+DATA_SZ: return IMG[DATA_FOFF+a-DATA_BASE:DATA_FOFF+a-DATA_BASE+n]
def cstr(a):
    b=rd(a,200) or b''; return b.split(b'\0')[0].decode('latin1')
md=capstone.Cs(capstone.CS_ARCH_ARM, capstone.CS_MODE_THUMB); md.detail=False
_lit=None
def words():
    global _lit
    if _lit is None:
        _lit={}
        for i in range(0,SZ-3,4):
            w=struct.unpack_from('<I',CODE,i)[0]
            _lit.setdefault(w,[]).append(BASE+i)
    return _lit
_ldr=None
def ldrmap():
    """literal addr -> list of insn addrs loading it (LDR lit 16/32, ADR)"""
    global _ldr
    if _ldr is None:
        _ldr={}
        for i in range(0,SZ-3,2):
            h=struct.unpack_from('<H',CODE,i)[0]; a=BASE+i
            if (h>>11)==0b01001:
                t=((a+4)&~3)+(h&0xff)*4; _ldr.setdefault(t,[]).append(a)
            elif (h&0xff7f)==0xf85f:
                h2=struct.unpack_from('<H',CODE,i+2)[0]
                imm=h2&0xfff; u=(h>>7)&1
                t=((a+4)&~3)+(imm if u else -imm); _ldr.setdefault(t,[]).append(a)
    return _ldr
def xrefs(target):
    res=[]
    for v in (target, target|1):
        for la in words().get(v,[]):
            for ia in ldrmap().get(la,[]): res.append(ia)
    return sorted(set(res))
def litrefs(target):
    return words().get(target,[])+words().get(target|1,[])
def dis(a,n=40):
    out=[]
    for ins in md.disasm(rd(a,n*4),a):
        s=f"{ins.address:08x}: {ins.mnemonic} {ins.op_str}"
        m=re.search(r'\[pc, #(0x[0-9a-f]+|\d+)\]',ins.op_str)
        if m and ins.mnemonic.startswith('ldr'):
            t=((ins.address+4)&~3)+int(m.group(1),0); v=rd32(t)
            if v is not None:
                s+=f"   ; =0x{v:08x}"
                if BASE<=v<BASE+SZ:
                    c=cstr(v)
                    if len(c)>=4 and all(32<=ord(x)<127 for x in c[:20]): s+=f' "{c[:60]}"'
        out.append(s); n-=1
        if n<=0: break
    return "\n".join(out)
def funcstart(a):
    """walk back to push {..lr}"""
    for b in range(a&~1, a-0x2000, -2):
        h=struct.unpack_from('<H',CODE,b-BASE)[0]
        if (h&0xff00)==0xb500: return b
        if h==0xe92d:
            h2=struct.unpack_from('<H',CODE,b-BASE+2)[0]
            if h2&0x4000: return b
    return None
def sfind(s):
    """string -> runtime addresses"""
    b=s.encode(); r=[]; i=CODE.find(b)
    while i>=0: r.append(BASE+i); i=CODE.find(b,i+1)
    return r
_bl=None
def blmap():
    global _bl
    if _bl is None:
        _bl={}
        for i in range(0,SZ-3,2):
            h1,h2=struct.unpack_from('<HH',CODE,i)
            if (h1&0xf800)==0xf000 and (h2&0xd000) in (0xd000,0xc000,0x9000):
                S=(h1>>10)&1; imm10=h1&0x3ff; J1=(h2>>13)&1; J2=(h2>>11)&1; imm11=h2&0x7ff
                I1=1-(J1^S); I2=1-(J2^S)
                off=(S<<24)|(I1<<23)|(I2<<22)|(imm10<<12)|(imm11<<1)
                if S: off-=1<<25
                a=BASE+i; t=a+4+off
                if (h2&0xd000)==0xc000: t&=~3  # blx
                _bl.setdefault(t,[]).append(a)
    return _bl
def callers(t): return blmap().get(t&~1,[])
_adr=None
def adrmap():
    global _adr
    if _adr is None:
        _adr={}
        for i in range(0,SZ-3,2):
            h=struct.unpack_from('<H',CODE,i)[0]; a=BASE+i
            if (h>>11)==0b10100:
                t=((a+4)&~3)+(h&0xff)*4; _adr.setdefault(t,[]).append(a)
            elif (h&0xfbff) in (0xf20f,0xf2af):
                h2=struct.unpack_from('<H',CODE,i+2)[0]
                imm=((h>>10)&1)<<11 | ((h2>>12)&7)<<8 | (h2&0xff)
                t=((a+4)&~3)+(-imm if (h&0xfbff)==0xf2af else imm); _adr.setdefault(t,[]).append(a)
    return _adr
def axrefs(t): return sorted(set(xrefs(t)+adrmap().get(t,[])))
