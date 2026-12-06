#!/bin/sh
# Stabilitaetstest CS317 (Undervolting). Beide Kerne voll ausgelastet mit fester Pruefsumme.
# Jede Abweichung = Rechenfehler = Spannung zu niedrig. Aufruf: sh uv-stabtest.sh [Minuten]
min=${1:-30}; ref=$(dd if=/dev/zero bs=1M count=64 2>/dev/null | md5sum | cut -d' ' -f1)
log=/data/bak/uv-stabtest.log; end=$(( $(date +%s) + min*60 )); err=0; n=0
echo "start $(date) min=$min gov=$(cat /sys/devices/system/cpu/cpufreq/policy0/scaling_governor) f=$(cat /sys/devices/system/cpu/cpufreq/policy0/scaling_cur_freq) $(dmesg | grep -o 'pvtm-volt-sel=[0-9]*')" >> $log
worker() { while [ $(date +%s) -lt $end ]; do s=$(dd if=/dev/zero bs=1M count=64 2>/dev/null | md5sum | cut -d' ' -f1); [ "$s" = "$ref" ] || echo "FEHLER $(date) $s" >> $log; done; }
worker & worker &
while [ $(date +%s) -lt $end ]; do echo "$(date +%T) T=$(cat /sys/class/thermal/thermal_zone0/temp) f=$(cat /sys/devices/system/cpu/cpufreq/policy0/scaling_cur_freq)" >> $log; sleep 60; done
wait; c=$(grep -c FEHLER $log); echo "ende $(date) fehler_gesamt=$c" >> $log; tail -3 $log
