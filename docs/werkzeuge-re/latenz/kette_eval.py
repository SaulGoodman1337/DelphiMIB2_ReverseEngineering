#!/usr/bin/env python3
"""Latenz der AA-Kette aus den Radio-Logs einer Fahrt.

Aufruf: kette_eval.py <Ordner mit jitter.log[.gz], optional tlat.log, plat.log>

jitter.log (RC47, jitter=1): Ankunft und Handy-Zeitstempel jedes Videobilds.
  Handy- und Radio-Uhr laufen auseinander (gemessen 200 bis 565 ppm), deshalb wird der
  Versatz gleitend bestimmt: kleinster Wert von (Ankunft - Zeitstempel) im Fenster von
  +-10 s. "Verspaetung" eines Bildes = sein Wert minus dieses Minimum, also die Zeit,
  die es laenger unterwegs war als das schnellste Bild in seiner Umgebung
  (Encoder + WLAN + Dongle + USB + Empfang; die feste Grundlaufzeit faellt heraus).
plat.log (RC64, plat=1): Ping-Rundlauf Radio <-> Handy. k=1 mit Touch, k=2 nach Handy-Ping.
tlat.log (RC60, tlat=1): Touch -> erstes Bild.
"""
import gzip
import os
import re
import statistics as st
import sys


def lines(d, name):
    for p, op in ((os.path.join(d, name + '.gz'), gzip.open), (os.path.join(d, name), open)):
        if os.path.exists(p):
            return op(p, 'rt', errors='replace')
    return []


def pct(v, q):
    v = sorted(v)
    return v[min(len(v) - 1, int(len(v) * q))]


def dist(v):
    return 'n=%d Median %.0f  p90 %.0f  p99 %.0f  max %.0f' % (len(v), st.median(v), pct(v, .9), pct(v, .99), max(v)) if v else 'n=0'


def frames(d):
    F = []
    for l in lines(d, 'jitter.log'):
        p = l.split()
        if len(p) == 5 and p[0] == 'F':
            F.append((int(p[1]), (int(p[2], 16) << 32) | int(p[3], 16), int(p[4])))
    segs, s = [], 0
    for i in range(1, len(F)):
        if F[i][0] < F[i - 1][0] or abs((F[i][1] - F[i - 1][1]) - (F[i][0] - F[i - 1][0])) > 5_000_000:
            segs.append(F[s:i])
            s = i
    segs.append(F[s:])
    rows = []                       # Verspaetung ms, Laenge, Zeitstempelabstand us, Ankunft us, Sitzung
    for si, fs in enumerate(segs):
        if len(fs) < 300:
            continue
        arr = [x[0] for x in fs]
        raw = [x[0] - x[1] for x in fs]
        lo = hi = 0
        for i in range(len(fs)):
            while arr[i] - arr[lo] > 10_000_000:
                lo += 1
            while hi < len(fs) - 1 and arr[hi + 1] - arr[i] < 10_000_000:
                hi += 1
            if i:
                rows.append(((raw[i] - min(raw[lo:hi + 1])) / 1000, fs[i][2], fs[i][1] - fs[i - 1][1], arr[i], si))
    return rows


def video(rows):
    print('== Video: %d Bilder ==' % len(rows))
    print('Verspaetung gegen das schnellste Bild (ms):', dist([r[0] for r in rows]))
    print('nach Bildgroesse:')
    for lo, hi in ((0, 2000), (2000, 8000), (8000, 20000), (20000, 40000), (40000, 10 ** 9)):
        v = [r[0] for r in rows if lo <= r[1] < hi]
        if v:
            print('  %6d bis %-7s B  %s' % (lo, hi if hi < 10 ** 9 else 'mehr', dist(v)))
    print('Takt des Handys (Abstand der Handy-Zeitstempel):')
    for nm, f in (('60 Bilder/s', lambda g: g < 20000), ('30 Bilder/s', lambda g: 20000 <= g < 40000),
                  ('dazwischen', lambda g: 40000 <= g < 90000), ('Ruhe (10/s)', lambda g: g >= 90000)):
        v = [r[0] for r in rows if f(r[2])]
        print('  %-12s %5.1f %%  Verspaetung %s' % (nm, 100 * len(v) / len(rows), dist(v)))
    runs, cur, n = {1: [], 2: []}, None, 0
    for r in rows:
        k = 1 if r[2] < 20000 else 2 if r[2] < 40000 else 0
        if k != cur:
            if cur in runs:
                runs[cur].append(n)
            cur, n = k, 0
        n += 1
    for k, nm in ((1, '60er'), (2, '30er')):
        if runs[k]:
            tot = sum(runs[k])
            print('  %s-Laeufe: %d, davon Bilder in Laeufen ab 15 Bildern %.0f %%, in Laeufen bis 2 Bilder %.0f %%' % (
                nm, len(runs[k]), 100 * sum(x for x in runs[k] if x >= 15) / tot, 100 * sum(x for x in runs[k] if x <= 2) / tot))
    sp, last, gaps = [r for r in rows if r[0] > 50], None, []
    for r in sp:
        if last is not None and r[4] == last[4] and r[3] - last[3] > 500000:
            gaps.append(round((r[3] - last[3]) / 1e6, 1))
        last = r
    print('Ausreisser ueber 50 ms: %d (%.2f %%), Abstaende in s: %s' % (len(sp), 100 * len(sp) / len(rows), gaps[:60]))


def plat(d):
    P = {1: [], 2: []}
    idle = {1: [], 2: []}
    for l in lines(d, 'plat.log'):
        m = re.match(r'P (\d+) k=(\d) rtt=(\d+) vgap=(\d+)', l)
        if m:
            k = int(m.group(2))
            P[k].append(int(m.group(3)) / 1000)
            if int(m.group(4)) > 60000:
                idle[k].append(int(m.group(3)) / 1000)
    if not (P[1] or P[2]):
        return
    print('== Ping-Rundlauf Radio <-> Handy (ms), Transport ohne Rendern ==')
    print('k=2 nach Handy-Ping (Handy-WLAN wach):', dist(P[2]))
    print('k=1 mit Touch DOWN                   :', dist(P[1]))
    print('k=1 bei ruhigem Bild (vgap > 60 ms)  :', dist(idle[1]))
    if P[1] and P[2]:
        print('Unterschied der Mediane k=1 - k=2: %.0f ms (deutlich ueber 0 = Aufwachzeit/Stromsparen auf dem Hinweg)' % (
            st.median(P[1]) - st.median(P[2])))


def touch(d):
    rt, idle = [], []
    for l in lines(d, 'tlat.log'):
        m = re.match(r'V \d+ rt=(\d+) gap=(\d+)', l)
        if m:
            rt.append(int(m.group(1)) / 1000)
            if int(m.group(2)) - int(m.group(1)) >= 25000:
                idle.append(int(m.group(1)) / 1000)
    if rt:
        print('== Touch -> erstes Bild (tlat, ms) ==')
        print('alle                      :', dist(rt))
        print('Strom vorher ruhig        :', dist(idle))


def answer(d, rows):
    """Echte Antwort auf einen Tipp: tlat nimmt das erste Bild nach dem Touch, bei ruhigem Bild ist das oft nur
    das Wiederholbild, das das Handy ohnehin alle 100 ms schickt. Hier zaehlt das erste Bild, das nach dem
    Loslassen (UP eines kurzen Tipps, darauf reagiert die Bedienoberflaeche) ankommt UND einen Lauf mit 30/60
    Bildern/s beginnt (naechstes Bild weniger als 40 ms spaeter aufgenommen), nur wenn das Bild vorher ruhig war."""
    T = []
    for l in lines(d, 'tlat.log'):
        m = re.match(r'T (\d+) a=(\d+)', l)
        if m:
            T.append((int(m.group(1)), int(m.group(2))))
    if not T or not rows:
        return
    import bisect
    arr = [r[3] for r in rows]
    out, down = [], None
    for t, a in T:
        if a == 0:
            down = t
        elif a == 1 and down is not None and t - down < 300000:
            i = bisect.bisect_right(arr, t)
            if 2 <= i < len(rows) - 2 and rows[i - 1][2] > 60000 and t - arr[i - 1] < 200000:
                j = i
                while j < len(rows) - 1 and arr[j] - t < 600000 and not rows[j + 1][2] < 40000:
                    j += 1
                if j < len(rows) - 1 and arr[j] - t < 600000:
                    out.append((arr[j] - t) / 1000)
            down = None
    if out:
        print('== Tipp losgelassen -> erstes Bild einer Bewegung kommt im Radio an (ms), Bild vorher ruhig ==')
        print(dist(out), ' p10 %.0f' % pct(out, .1))


def main():
    d = sys.argv[1]
    rows = frames(d)
    if rows:
        video(rows)
    plat(d)
    touch(d)
    answer(d, rows)


if __name__ == '__main__':
    main()
