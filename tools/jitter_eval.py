#!/usr/bin/env python3
"""Evaluate mods/log/jitter.log (RC47, release/rc47-aa6r/jitter.c).

Usage: jitter_eval.py jitter.log
For every pair of consecutive video packets it compares the gap in the phone's
media timestamps (when the phone produced the picture) with the gap in the
arrival times at the radio. A stutter is an arrival gap above 2.5 nominal
frame times inside a run of pictures (gaps above 1 s count as pause).
  phone:     the timestamp gap is as large as the arrival gap -> the phone did
             not produce pictures in between
  transport: timestamps are even, arrival is late -> WLAN, dongle, USB or the
             receive thread held the picture back (usually followed by a burst)
"""
import sys
import statistics as st

rows = []
for line in open(sys.argv[1], errors='replace'):
    p = line.split()
    if len(p) == 5 and p[0] == 'F':
        try:
            rows.append((int(p[1]), int(p[2], 16) << 32 | int(p[3], 16), int(p[4])))
        except ValueError:
            pass
if len(rows) < 10:
    sys.exit('too few F lines')
pairs = []
for (a0, t0, _), (a1, t1, _) in zip(rows, rows[1:]):
    da, dt = (a1 - a0) & 0xffffffff, t1 - t0
    if 0 < da < 1_000_000 and dt > 0:
        pairs.append((da, dt, a1))
# unit of the phone timestamp: median ratio to the arrival gap (us)
ratio = st.median(dt / da for da, dt, _ in pairs)
unit = 1000 if ratio > 100 else 1
unit_name = 'ns' if unit == 1000 else 'us'
pairs = [(da, dt / unit, a) for da, dt, a in pairs]
nominal = st.median(dt for _, dt, _ in pairs if dt < 60000) if any(dt < 60000 for _, dt, _ in pairs) else 16667
lim = 2.5 * nominal
print(f'packets {len(rows)}, pairs inside runs {len(pairs)}, timestamp unit {unit_name} (ratio {ratio:.2f}), nominal frame time {nominal / 1000:.1f} ms')
st_all = [(da, dt) for da, dt, _ in pairs if da > lim]
phone = [(da, dt) for da, dt in st_all if dt > 0.7 * da]
transport = [(da, dt) for da, dt in st_all if dt <= 0.7 * da]
print(f'stutters (arrival gap > {lim / 1000:.0f} ms): {len(st_all)}')
for name, grp in (('phone (gap already in the timestamps)', phone), ('transport (timestamps even, arrival late)', transport)):
    if grp:
        g = sorted(da for da, _ in grp)
        print(f'  {name}: {len(grp)} ({100 * len(grp) / len(st_all):.0f} %), arrival gap median {g[len(g) // 2] / 1000:.0f} ms, max {g[-1] / 1000:.0f} ms')
    else:
        print(f'  {name}: 0')
# how far arrival runs behind the phone clock: offset relative to the smallest seen (clock drift ignored)
off = [((a - rows[0][0]) & 0xffffffff) - (t - rows[0][1]) / unit for a, t, _ in rows]
base = min(off)
late = sorted(o - base for o in off)
print(f'delay over the fastest packet: median {late[len(late) // 2] / 1000:.1f} ms, p90 {late[len(late) * 9 // 10] / 1000:.1f} ms, p99 {late[len(late) * 99 // 100] / 1000:.1f} ms, max {late[-1] / 1000:.1f} ms')
