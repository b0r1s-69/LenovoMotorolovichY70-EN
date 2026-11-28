## Full English build of LenovoMotorolovichY70 3.2 (unofficial)

The app ships Russian-only. This build is a **translation only**: every user-visible string is
English, nothing else was touched.

**Two assets:**

| File | What it is |
|---|---|
| `LenovoMotorolovichY70_v3.2_EN.apk` | translation only — upstream behaviour, nothing added |
| `LenovoMotorolovichY70_v3.2_EN_charge-limit.apk` | translation **+ root charge-limit card** (80/85/90/95 %) |

Checksums:

```
LenovoMotorolovichY70_v3.2_EN.apk               822,219 B  57d95678…2576909
LenovoMotorolovichY70_v3.2_EN_charge-limit.apk  834,589 B  2c09a2d8…c31281
```

```
size      822,219 bytes
sha256    57d95678544f8f8375488ef603e9175106a2c2dd27ee6bd807ad168b12576909
package   com.moto.resolutionmaster
version   3.2 (versionCode 32)
dex       classes.dex only — same class set as upstream
cert      SHA-256 49f8ec5349ea1098be287ba9470c90bca702af7987b8017a474da1a8e35c5844
```

### Install

```bash
adb install -r LenovoMotorolovichY70_v3.2_EN.apk
adb shell pm grant com.moto.resolutionmaster android.permission.WRITE_SECURE_SETTINGS
```

- From the official Russian build: `adb uninstall com.moto.resolutionmaster` first (different key).
- From an earlier English build on this repo: normal update, no uninstall.

### The charge-limit build needs root

It writes `/sys/module/qpnp_adaptive_charge/parameters/upper_limit` and `…/lower_limit` — the
"Motorola QPNP adaptive charging" voter that `motorola.hardware.health-service` normally drives,
i.e. the same mechanism behind the stock 80 % cap.

Measured on device: 85 % → `85/80`, 90 % → `90/85`, 95 % → `95/90`, Off → `-1/-1`, and re-applying
after Off works. Two traps documented in the README: `charge_control_end_threshold` is a stub
(writes succeed, value never changes), and `lower_limit` must stay below `upper_limit`.
Module parameters reset on reboot — re-tap a preset after rebooting.

### What was translated

841-entry ru → en map. For 3.2 specifically: 2 new strings, plus 74 resources, 146 layout
attributes (160 occurrences) and 616 smali literals (668 occurrences) carried over from the map.
Format specifiers preserved exactly, concatenated message fragments reflowed, emoji kept as
UTF-16 surrogate pairs.

### Nothing else changed

- Resource table structurally identical to upstream: 13 colours / 23 drawables / 167 ids /
  11 layouts / 82 strings / 1 style — **no added resources, none removed**.
- `AndroidManifest.xml` content identical to the original (line numbers normalised, diff empty).
- Single `classes.dex`, exactly like the upstream APK — no extra dex, no injected code.

### Verification

- 8 menu screens opened and scrolled on Android 14 x86_64: 0 Cyrillic text nodes, 0 crashes.
- Full evidence: [VERIFICATION.md](https://github.com/b0r1s-69/LenovoMotorolovichY70-EN/blob/main/VERIFICATION.md).

### Upstream changes carried in 3.2

Bypass charging became root-gated (`moto_extend_service` is signature-protected) and every
sub-activity is `exported="false"` now, so the screens are reachable only through the menu cards.

### Credits

Original app: **nik.reneyj** (4PDA). NFC routing fix: **stepchansky**.
Unofficial fan localization; not affiliated with the original author, Motorola or Lenovo.
Only text literals were replaced. Re-signed with a local key, so it will not install over an
author-signed build.
