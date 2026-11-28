# Changelog

## v3.2-en + root charge limit — 2026-11-29

Second APK added alongside the translation-only build: `LenovoMotorolovichY70_v3.2_EN_charge-limit.apk`.

- Adds a **Battery charge limit** card to Power and Bypass Charging: Off / 80 / 85 / 90 / 95 %.
- Drives **`qpnp_adaptive_charge.ko`** ("Motorola QPNP adaptive charging"), the module that registers
  as `ADAPTIVE_CHARGING_VOTER` and whose parameters `motorola.hardware.health-service` writes —
  i.e. the same mechanism Motorola's own 80 % cap uses.
- Measured on the device: `upper_limit` / `lower_limit` follow the tapped preset exactly
  (85/80, 90/85, 95/90, Off → -1/-1, re-apply → 95/90), UI state matches the kernel after each tap.
- Requires root (`su`). Writes `/sys/module/qpnp_adaptive_charge/parameters/upper_limit` and
  `…/lower_limit`; nothing else is touched.
- Two behaviours discovered and encoded:
  - `charge_control_end_threshold` exists but is a **stub** — every write returns success and the
    value never changes, so it cannot be used;
  - the driver rejects an out-of-order pair: `lower_limit` must stay below `upper_limit`, and an
    invalid write resets the parameter. The card therefore writes in a safe order.
- Note: module parameters do not persist across reboot — re-tap a preset after rebooting.

## v3.2-en — 2026-11-28

## v3.2-en — 2026-11-28

English localization of LenovoMotorolovichY70 **3.2** (versionCode 32) — **translation only**.
No added features, no code changes, single `classes.dex` exactly like upstream.

Translation:
- 2 new strings (`Требуется Root или системный режим`, the root-gated bypass explanation); the other
  616 smali / 146 layout / 74 resource strings were already covered by the map.
- Map grown to 841 entries.

Upstream changes carried in 3.2:
- Bypass charging is now root-gated (`moto_extend_service` is signature-protected).
- Every sub-activity is `exported="false"` now, so screens are menu-only.

## v3.1-en — 2026-11-24

English localization of LenovoMotorolovichY70 **3.1** (versionCode 31).

- 839 Russian strings translated: 74 resources, 146 layout attributes (160 occurrences),
  614 smali literals (661 occurrences).
- Only 3 strings were new relative to v3.0; the rest of the map carried over unchanged:
  `fps_144_desc`, `fps_auto_desc`, `section_fps_desc` (reworded upstream).
- Format specifiers, run-time concatenation fragments and emoji (as UTF-16 surrogate pairs)
  preserved.
- Signed so it upgrades over the v3.0 English build without an uninstall.

### Upstream changes carried in 3.1

- Touch / Turbo module removed: `TouchActivity` deleted (10 activities → 9), all touch-related
  strings gone.
- Refresh-rate and resolution descriptions reworded.

## v3.0-en — earlier

Initial English localization of LenovoMotorolovichY70 3.0. Not published in this repository.
