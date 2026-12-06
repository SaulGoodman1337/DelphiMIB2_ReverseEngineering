# Laeufe-basierte Auswertung von jitter.log (RC47+), Metriken wie docs/test-20261203-2233-jitter-rc48.md. Aufruf: python3 tools/jitter_runs.py jitter.log
import sys
FT=16667
def pct(a,p):
    a=sorted(a); return a[min(len(a)-1,int(p/100*len(a)))] if a else float('nan')
fr=[]  # (arr_us, ts_us)
for l in open(sys.argv[1],errors='replace'):
    p=l.split()
    if len(p)>=5 and p[0]=='F':
        try: fr.append((int(p[1]),(int(p[2],16)<<32)|int(p[3],16),int(p[4])))
        except: pass
# merge packets with same ts (fragments of one frame) -> keep first arrival
fr2=[]
for a,t,n in fr:
    if fr2 and fr2[-1][1]==t: continue
    fr2.append((a,t,n))
# sessions: split at arrival gap > 1 s or ts backwards/jump > 2 s
segs=[[]]
for f in fr2:
    if segs[-1]:
        pa,pt,_=segs[-1][-1]
        if f[0]-pa>1_000_000 or f[1]<pt or f[1]-pt>2_000_000: segs.append([])
    segs[-1].append(f)
segs=[s for s in segs if len(s)>=10]
tsg=[];  # ts gap in frames
for s in segs:
    for i in range(1,len(s)): tsg.append((s[i][1]-s[i-1][1])/FT)
n=len(tsg)
b=lambda lo,hi: sum(1 for g in tsg if lo<=g<hi)
print(f"frames {len(fr2)} packets {len(fr)} sessions {len(segs)} duration_s {sum((s[-1][0]-s[0][0]) for s in segs)/1e6:.0f}")
print("tsgap 1:%d %.0f%% 2:%d %.0f%% 3-5:%d %.0f%% >=6:%d %.0f%%"%(b(0.5,1.5),100*b(0.5,1.5)/n,b(1.5,2.5),100*b(1.5,2.5)/n,b(2.5,5.5),100*b(2.5,5.5)/n,b(5.5,1e9),100*b(5.5,1e9)/n))
# runs with phone >=30 fps: split session where ts gap > 2.5 frames
runs=[]
for s in segs:
    cur=[s[0]]
    for f in s[1:]:
        if (f[1]-cur[-1][1])/FT>2.5:
            if len(cur)>=10: runs.append(cur)
            cur=[f]
        else: cur.append(f)
    if len(cur)>=10: runs.append(cur)
ag=[];late=[]
for r in runs:
    m=min(a-t for a,t,_ in r)
    for i,(a,t,_) in enumerate(r):
        late.append((a-t-m)/1000)
        if i: ag.append((a-r[i-1][0])/1000)
print(f"runs {len(runs)} frames {sum(len(r) for r in runs)}")
print("arrgap p10/50/90/99 ms: %.0f / %.0f / %.0f / %.0f"%tuple(pct(ag,p) for p in (10,50,90,99)))
print("arr<12ms %.0f%%  arr>25ms %.0f%%"%(100*sum(g<12 for g in ag)/len(ag),100*sum(g>25 for g in ag)/len(ag)))
print("lateness p50/90/95/99 ms: %.0f / %.0f / %.0f / %.0f"%tuple(pct(late,p) for p in (50,90,95,99)))
for v in (40,80,125): print(f"pace {v}ms -> {100*sum(x<=v for x in late)/len(late):.0f}% even")
# stutters over all sessions
ph=tr=0
for s in segs:
    for i in range(1,len(s)):
        da=(s[i][0]-s[i-1][0])/1000; dt=(s[i][1]-s[i-1][1])/1000
        if da>42:
            if dt>=0.8*da: ph+=1
            else: tr+=1
print(f"stutter >42ms: phone {ph} ({100*ph/(ph+tr):.0f}%) transport {tr} ({100*tr/(ph+tr):.0f}%)  per minute transport {tr/(sum((s[-1][0]-s[0][0]) for s in segs)/6e7):.1f}")
