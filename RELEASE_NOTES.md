## Full English build of LenovoMotorolovichY70 3.4 (unofficial)

The app ships Russian-only. This build is a **translation only**: every user-visible string is
English, nothing else was touched.

**Asset:** `LenovoMotorolovichY70_v3.4_EN.apk`

```
size      1,056,704 bytes
sha256    43eeaffc1afcb06a6cc6efe9ad733426c3a050ccc9bcb45b13b07b7893737cb5
package   com.moto.resolutionmaster
version   3.4 (versionCode 34)
dex       classes.dex only — same class set as upstream
cert      SHA-256 49f8ec5349ea1098be287ba9470c90bca702af7987b8017a474da1a8e35c5844
```

### Install

```bash
adb install -r LenovoMotorolovichY70_v3.4_EN.apk
adb shell pm grant com.moto.resolutionmaster android.permission.WRITE_SECURE_SETTINGS
```

- From the official Russian build: `adb uninstall com.moto.resolutionmaster` first (different key).
- From an earlier English build on this repo (3.1 / 3.2): normal update, no uninstall — same key.

### What was translated

1,377-entry ru → en map covering 1,293 unique strings in 3.4: 73 resources, 296 layout values
(320 occurrences) and 924 smali literals (1,025 occurrences). Format specifiers preserved exactly,
concatenated message fragments reflowed, emoji kept as UTF-16 surrogate pairs, quoted multi-line
strings still quoted so their line breaks survive compilation.

### Nothing else changed

- Resource table structurally identical to upstream: 13 colours / 29 drawables / 308 ids /
  18 layouts / 82 strings / 2 styles — **no added resources, none removed**.
- `AndroidManifest.xml` content identical to the original (badging diff empty apart from labels).
- Single `classes.dex`, exactly like the upstream APK — 506/506 classes, 0 structural differences,
  only string constants differ. No injected code. The `assets/nfc-fix.dex` payload is the one the
  upstream build ships, byte-identical.
- `assets/nfc-fix.dex` byte-identical to upstream.

### Verification

- All 12 menu cards plus the clone screen opened and scrolled on an Android 14 x86_64 emulator:
  **970 UI text nodes, 0 Cyrillic, 0 crashes**; the helper exits non-zero if a screen is missed.
- Applied FHD+ on the device: English confirmation dialog, 15-second countdown, automatic rollback
  back to 1080×2340 (`wm size` re-checked).
- Full evidence: [VERIFICATION.md](https://github.com/b0r1s-69/LenovoMotorolovichY70-EN/blob/main/VERIFICATION.md).

### Upstream changes carried in 3.4

Four new menu cards — IMS/CarrierConfig tuner, SystemUI tweaks, per-app game downscale, touch
polling-rate page — so the menu went from 8 cards to 12; the app cloner is a fifth new screen,
reached from a row inside the tweaks card. Drawables 23 → 29, ids 167 → 308, layouts 11 → 18,
styles 1 → 2.

### Known limitations

Shizuku- and root-gated paths (refresh-rate switching, AppOps freezing, bypass charging, IMS flags,
Goodix node writes, NFC routing) render and run, but a stock emulator cannot grant those
privileges, so they were not exercised end-to-end.

### Credits

Original app: **nik.reneyj** (4PDA). NFC routing fix: **stepchansky**.
Unofficial fan localization; not affiliated with the original author, Motorola or Lenovo.
Only text literals were replaced. Re-signed with a local key, so it will not install over an
author-signed build.
