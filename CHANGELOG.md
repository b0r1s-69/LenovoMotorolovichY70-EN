# Changelog

## v3.4-en — 2026-12-03

English localization of LenovoMotorolovichY70 **3.4** (versionCode 34) — **translation only**.
No added features, no code changes, single `classes.dex` exactly like upstream.

Translation:
- 1,293 unique Russian strings covered: 73 resources (74 replacements), 296 layout values
  (320 occurrences) and 924 smali literals (1,025 occurrences).
- Map grown from 841 to 1,377 entries; 536 strings were new relative to 3.2, and 271 existing
  entries were reworded so the new screens and the old ones speak with one voice
  (`Eye protection`/`Eye care`, `Smooth AOD fade-out`, the bypass-power subtitle).
- Fixed while verifying on the emulator: double-quoted map values collapsed the line break in the
  three resolution descriptions, and the `getevent` chip on the touch page wrapped and clipped.

Upstream changes carried in 3.4:
- Four new menu cards — IMS/CarrierConfig tuner, SystemUI tweaks, per-app game downscale, touch
  polling-rate page — so the menu went from 8 cards to 12; the app cloner is a fifth new screen,
  reached from a row inside the tweaks card.
- Resource table: drawables 23 → 29, ids 167 → 308, layouts 11 → 18, styles 1 → 2.
- New Shizuku-gated paths (IMS flags, clone profiles, `am compat` downscaling, Goodix writes) and
  a KernelSU/Magisk audio-module export flow.

Repository:
- The charge-limit experiment and its release tag were removed; this repository is
  translation-only again (the tag `charge-limit-module-v1.0` no longer exists, so the module and
  the charge-limit APK are not reachable from a release).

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
