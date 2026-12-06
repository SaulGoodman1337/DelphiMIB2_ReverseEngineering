# Pro AA-Sitzung: Anteil 60/30 fps im Handy-Zeitstempel und Verspaetung p90. Aufruf: python3 tools/jitter_sessions.py jitter.log
import sys
FT=16667
fr=[]
for l in open(sys.argv[1],errors='replace'):
    p=l.split()
    if len(p)>=5 and p[0]=='F': fr.append((int(p[1]),(int(p[2],16)<<32)|int(p[3],16)))
segs=[[]]
for f in fr:
    if segs[-1] and (f[0]-segs[-1][-1][0]>1e6 or f[1]<segs[-1][-1][1]): segs.append([])
    segs[-1].append(f)
for s in segs:
    if len(s)<200: continue
    g=[(s[i][1]-s[i-1][1])/FT for i in range(1,len(s))]
    c1=sum(0.5<=x<1.5 for x in g);c2=sum(1.5<=x<2.5 for x in g)
    late=[a-t for a,t in s]; m=min(late); late=sorted((x-m)/1000 for x in late)
    print(f"t={s[0][0]/1e6:7.0f}s dur={(s[-1][0]-s[0][0])/1e6:5.0f}s n={len(s):5d} 60fps={100*c1/len(g):3.0f}% 30fps={100*c2/len(g):3.0f}% late p90={late[int(.9*len(late))]:.0f}")
