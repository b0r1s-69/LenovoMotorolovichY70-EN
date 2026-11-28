# Adaptive charge limit — KernelSU / Magisk module

Sets a **charge ceiling** on Motorola phones (50–100 %, presets 80/85/90/95) by driving
`qpnp_adaptive_charge.ko` — "Motorola QPNP adaptive charging", the module that registers as
`ADAPTIVE_CHARGING_VOTER`. This is the same mechanism behind the stock 80 % cap, and it is the only
percentage knob that actually exists on these devices.

## Why not the sysfs node

`/sys/class/power_supply/battery/charge_control_end_threshold` reads `80` and looks like the switch,
but it is a **stub**: every write returns success and the value never changes (measured with 75, 79,
80, 100). The real parameters are the module ones below.

## Install

KernelSU: *Modules → Install from storage* → pick the zip.
Magisk: *Modules → Install from storage* → pick the zip.
Reboot, then open the module's **Action** button (cycles presets) or its **WebUI** (slider + presets).

## Use

```
su -c "/data/adb/modules/charge_limit/bin/chargelimit status"
su -c "/data/adb/modules/charge_limit/bin/chargelimit set 95"
su -c "/data/adb/modules/charge_limit/bin/chargelimit off"
su -c "/data/adb/modules/charge_limit/bin/chargelimit autoboot 0"   # stop re-applying at boot
```

The WebUI (**module page → Open**) does the same from a slider and preset buttons.

## State

| state | `upper_limit` | `lower_limit` |
|---|---|---|
| 80 % | 80 | 75 |
| 90 % | 90 | 85 |
| 95 % | 95 | 90 |
| off | 100 (or -1) | -1 |

`blocking` is a read-only flag the driver raises while it is actually holding the charge.

## Two behaviours worth knowing

- **Ordering rule**: `lower_limit` must stay below `upper_limit`. A pair that violates it is
  rejected and the offending parameter neutrals itself (upper → 100, lower → -1). The helper moves
  the resume point out of the way before raising a ceiling, and verifies every write by reading back.
- **Not persistent by itself**: module parameters are runtime state. This module re-applies your
  saved value from `config.conf` at boot (`service.sh`), and `uninstall.sh` restores neutral.

## Bypass / passthrough charging is unaffected

The module touches **only** `upper_limit` and `lower_limit`. Bypass charging on these devices is
`moto_extend_service` (`com.motorola.misc.IMotoExtendService`), a completely separate path. Nothing
here disables charging, flips `input_suspend`, or touches `battery_charging_enabled` — so bypass
keeps working, and with bypass active the battery simply doesn't reach the ceiling at all.

## Tests

`test_emulate.py` runs the helper against an emulated driver that encodes the measured rules
(ordering rejection, neutral values, silent write refusal): **18/18 checks**. Run it before shipping
a change: `python3 test_emulate.py`.
