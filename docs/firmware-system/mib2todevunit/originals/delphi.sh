#!/bin/sh

LOG=/sdc1/emb_test.log

echo "=== EMB TEST START ===" > "$LOG" || exit 1

echo "=== Devices ===" >> "$LOG"
ls -l /dev/mmc* >> "$LOG" 2>&1

echo "=== Mounts ===" >> "$LOG"
mount >> "$LOG" 2>&1

echo "=== HMI ===" >> "$LOG"
ls -l /extbin/apps/hmi/HMI/runHMI.sh >> "$LOG" 2>&1

echo "=== Tools ===" >> "$LOG"
for T in cp mv chmod cmp mount sync; do
    command -v "$T" >> "$LOG" 2>&1
done

echo "=== EMB TEST END ===" >> "$LOG"
sync
exit 0
