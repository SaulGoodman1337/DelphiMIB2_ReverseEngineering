<!-- claude-projects-attribution: {"github_login":"SaulGoodman1337"} -->
_Requested by **Daniel Kromberg** · [project thread](https://claude.ai/code/project/chan_019BJgc8GT9nKNsbi2rpUPDZ?thread=cmsg_019BJgc8GT9nKNsbi2rpUPDZ2MJg2wCiK4Mi5b5Cwm8v73)_

## Problem

On the AAWireless 1 (CS317, RV1109) image the CPU never scales: there is no
`/sys/devices/system/cpu/cpufreq/` and the CPU stays at the APLL rate set by U-Boot,
**600 MHz** (verified via `clk_summary` and the APLL registers: CON0 0x4064, CON1 0x1441
→ 24 MHz × 100 / 4).

dmesg shows that every CPU OPP is dropped:

```
core: _opp_supported_by_regulators: OPP minuV: 725000 maxuV: 1000000, not supported by regulator
cpu cpu0: _opp_add: OPP not supported by regulators (408000000)
... (same for 600 / 816 / 1008 / 1200 / 1296 / 1416 / 1512 MHz)
```

## Root cause

* `vdd-arm` is a `pwm-regulator` with `regulator-min-microvolt = <650000>` and
  `regulator-max-microvolt = <950000>`.
* Every entry of `cpu0-opp-table` uses the triplet `<target min max>` with
  **max = 1000000**.
* `_opp_supported_by_regulators()` (4.19) requires the regulator to support the whole
  min..max range, so 1.00 V > 0.95 V rejects every OPP.

The target voltages themselves are well inside the regulator range. With the PVTM
selection on our unit (`pvtm-volt-sel=4`), 1512 MHz needs 900 mV.

## Fix

New kernel patch `external/board/aaw1-cs317/patches/linux/0002-ARM-dts-rv1109-cs317-fix-CPU-OPP-max-voltage.patch` overrides `&cpu0_opp_table` in the board DTS and sets the third (max) cell of every `opp-microvolt*` property to
`950000`. Target voltages, the regulator range and all other OPP tables (NPU, DMC, …)
are unchanged.

`regulator-max-microvolt` of `vdd-arm` is intentionally **not** raised. Without a
`voltage-table`, the pwm-regulator maps duty cycle linearly onto min..max, so changing
the range would shift every requested voltage.

## Testing (AAWireless 1 CS317, image 2026.02 / kernel 4.19.111)

* After the change: `scaling_available_frequencies` = 408000 600000 816000 1008000
  1200000 1296000 1416000 1512000, `ondemand` default, `performance` → 1512000 kHz.
* Temperature at 1512 MHz under Android Auto (passthrough, 5 GHz): ~48 °C, compared with
  the first passive trip at 75 °C.
* Before the change, CPU load with AA running was 5–34 % at 600 MHz. The DDR already runs
  at the top enabled DMC OPP (924 MHz), so nothing changes there.
* Boots normally. The A/B fallback (`altbootcmd`) was armed during the test and never
  triggered.

Optionally the image could also default to the `performance` governor, because ondemand
adds ramp-up latency to the bursty AA video stream. That can be a separate PR if you
want it.

🤖 Generated with [Claude Code](https://claude.com/claude-code)

https://claude.ai/code/session_01UEUFkU75hrS1M7YicFCit2
