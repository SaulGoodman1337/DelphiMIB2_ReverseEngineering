# CS317: DVFS-Fix opp950 einspielen und zurücknehmen

Basis: Daniels Original `/boot/rv1109-cs317.dtb` (87111 Byte, md5 `9a0295ca234258f450563377d7d6afbe`,
sha256 `7cfdcfe7…7f93`), im Repo als `rv1109-cs317.dtb.orig`.
Gepatcht mit `patch-opp950.sh` → `rv1109-cs317-opp950.dtb` (87111 Byte, md5 `a0ae593ad66f8f50f97ab8e06af479ad`,
sha256 `69f1be16…cf71`).

Änderung: 35 Properties in `/cpu0-opp-table`, jeweils nur das dritte Feld (max) 1000000 → 950000 µV.
Andere OPP-Tabellen (NPU usw.) und `vdd-arm` bleiben unverändert (per Diff der dekompilierten DTS geprüft).
Erwartung: cpufreq mit 408–1512 MHz, bei Daniels Chip (L4) 1512 MHz @ 900 mV.

## Sicherheitsnetz

* Backup liegt seit 04.12. in `/data/bak/` (p3, wird von beiden Slots gemountet).
* p2 hat dasselbe System (Buildroot 2026.02, identisches `/boot`) mit **Original-DTB**.
* U-Boot: `bootcount` wird bei `upgrade_available=1` bei jedem Start erhöht; über `bootlimit=5` läuft
  `altbootcmd` → Start von p2. **Nach erfolgreichem Test `upgrade_available` wieder auf 0**, sonst
  wechselt er nach 5 normalen Starts ebenfalls auf p2 (harmlos, aber verwirrend).
* Letzter Ausweg: Rockchip-Maskrom per USB, serielle Konsole ttyS2 1.500.000 Baud.

## Einspielen

PC:
```
scp rv1109-cs317-opp950.dtb root@10.0.0.1:/data/bak/
```
Dongle (SSH):
```
cd /data/bak
md5sum rv1109-cs317-opp950.dtb rv1109-cs317.dtb /boot/rv1109-cs317.dtb
# erwartet: a0ae593a... opp950 | 9a0295ca... Backup | 9a0295ca... /boot
cp rv1109-cs317-opp950.dtb /boot/rv1109-cs317.dtb && sync && md5sum /boot/rv1109-cs317.dtb
fw_setenv bootcount 0 && fw_setenv upgrade_available 1 && fw_printenv bootpart bootcount upgrade_available
reboot
```

## Prüfen nach dem Neustart

```
fw_printenv bootpart
dmesg | grep -iE 'opp|cpufreq|pvtm'
cd /sys/devices/system/cpu/cpufreq/policy0 && cat scaling_available_frequencies scaling_governor scaling_cur_freq cpuinfo_max_freq
cat /sys/class/thermal/thermal_zone0/temp
mount -t debugfs none /sys/kernel/debug 2>/dev/null; grep -E 'armclk' /sys/kernel/debug/clk/clk_summary
```
Erwartet: `bootpart=1`, keine „not supported by regulators“-Zeilen, `scaling_available_frequencies`
408000 … 1512000.

Für den Test volle Leistung (nicht dauerhaft, nach Neustart weg):
```
echo performance > /sys/devices/system/cpu/cpufreq/policy0/scaling_governor
```

Alles gut → Sicherheitsnetz zurückstellen:
```
fw_setenv upgrade_available 0 && fw_setenv bootcount 0
```

## Zurück

A) Dongle bootet:
```
cp /data/bak/rv1109-cs317.dtb /boot/rv1109-cs317.dtb && sync && fw_setenv upgrade_available 0 && reboot
```
B) Dongle bootet nicht: Strom bis zu 6-mal trennen und wieder anstecken (jeweils ~1 min warten).
U-Boot wechselt dann auf p2 (Original). Danach per SSH:
```
mount /dev/mmcblk0p1 /mnt && cp /data/bak/rv1109-cs317.dtb /mnt/boot/rv1109-cs317.dtb && sync && umount /mnt
fw_setenv bootpart 1 && fw_setenv bootcount 0 && fw_setenv upgrade_available 0 && reboot
```
C) Weder noch: Maskrom (USB) und Image neu schreiben.
