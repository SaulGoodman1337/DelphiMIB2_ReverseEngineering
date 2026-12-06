#!/bin/sh
# Setzt in /cpu0-opp-table jedes opp-microvolt*-Triplet <ziel min MAX> mit MAX=1000000 auf MAX=950000.
# Grund: vdd-arm (pwm-regulator) deckt nur 650000..950000 uV ab; der Kernel verwirft sonst ALLE CPU-OPPs.
# Zielspannungen bleiben unverändert (kein Overvolting). Benötigt fdtget/fdtput (device-tree-compiler).
# Aufruf: sh patch-opp950.sh <eingabe.dtb> <ausgabe.dtb>
set -e
in="$1"; out="$2"; [ -n "$in" ] && [ -n "$out" ] || { echo "usage: $0 in.dtb out.dtb"; exit 1; }
cp "$in" "$out"
n_changed=0
for n in $(fdtget -l "$out" /cpu0-opp-table); do
  for pr in $(fdtget -p "$out" /cpu0-opp-table/$n | grep '^opp-microvolt'); do
    set -- $(fdtget -t u "$out" /cpu0-opp-table/$n $pr)
    if [ "$3" = 1000000 ]; then fdtput -t u "$out" /cpu0-opp-table/$n $pr $1 $2 950000; n_changed=$((n_changed+1)); fi
  done
done
echo "geaendert: $n_changed Properties"
fdtget -t u "$out" /vdd-arm regulator-min-microvolt; fdtget -t u "$out" /vdd-arm regulator-max-microvolt
