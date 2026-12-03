# Verification log

Latest run: **v3.4**. The v3.2 and v3.1 logs follow below.

## v3.4 (versionCode 34)

Artifact:

```
sha256  43eeaffc1afcb06a6cc6efe9ad733426c3a050ccc9bcb45b13b07b7893737cb5
size    1,056,704 bytes
cert    SHA-256 49f8ec5349ea1098be287ba9470c90bca702af7987b8017a474da1a8e35c5844
dex     classes.dex only — identical class set to upstream, no extra dex
```

Environment: AVD `en34`, `system-images;android-34;default;x86_64`, 1080×2340 @440 dpi, KVM,
`emulator -no-window -gpu swiftshader_indirect`.

### Install and launch

```
$ adb install -r LenovoMotorolovichY70_v3.4_EN.apk
Install command complete in 762 ms
$ adb shell dumpsys package com.moto.resolutionmaster | grep -E 'versionName|versionCode'
    versionCode=34 minSdk=26 targetSdk=34
    versionName=3.4
$ adb shell pm grant com.moto.resolutionmaster android.permission.WRITE_SECURE_SETTINGS
$ adb shell am start -W -n com.moto.resolutionmaster/.MainMenuActivity
Status: ok
TotalTime: 1625
```

3.4 keeps every sub-activity `exported="false"`, so `am start` for them is refused by the
platform (`SecurityException`) — by design. The audit therefore drives the UI the way a user
does: tap the menu card, dump the tree, scroll, go back.

### Every screen, every string

Menu card → activity, counted by `tools/verify_screens.py`, which taps cards (not `am start`):

| Card | Activity | Text nodes | Cyrillic |
|---|---|---|---|
| (menu) | MainMenuActivity | 32 | 0 |
| Display and resolution | MainActivity | 105 | 0 |
| Eye care (anti-PWM) | EyeCareActivity | 82 | 0 |
| Smart Always On Display | AodActivity | 72 | 0 |
| Power and Bypass Charging | PowerActivity | 61 | 0 |
| Network speed in the status bar | NetworkSpeedActivity | 60 | 0 |
| Sound and Dolby Atmos | AudioActivity | 63 | 0 |
| App cleanup (debloater) | DebloatActivity | 114 | 0 |
| NFC fix (Mir Pay / SBPay) | NfcFixActivity | 40 | 0 |
| VoLTE / VoWiFi / 5G SA (IMS) | ImsTunerActivity | 89 | 0 |
| SystemUI tweaks and hidden RETEU | SystemTweaksActivity | 76 | 0 |
| Game downscale (per app) | GameDownscaleActivity | 52 | 0 |
| Touch response (300+ Hz) | TouchRateActivity | 68 | 0 |
| Clone row → app cloner | AppCloneActivity | 56 | 0 |
| **total** | | **970** | **0** |

Counts are `tools/verify_screens.py` output: initial dump plus three scroll dumps per screen.
They move by a few nodes between runs because scroll position and lazily populated lists change;
the pass/fail signal is the Cyrillic and crash count, and the tool exits non-zero when a screen
cannot be captured.

`CRASH/EXCEPTION LINES: 0` (logcat scanned for `FATAL`, `AndroidRuntime` and
`InflateException` mentions of `com.moto`).

### Behaviour smoke test

FHD+ was applied through the UI on the emulator:

```
dialog title    Screen confirmation
dialog body     Mode FHD+ (390 DPI) applied.
                Please confirm that everything displays correctly.
                Automatic rollback in: 11 sec...
buttons         ROLL BACK NOW / KEEP
```

The panel switched (`dumpsys` reported 1080 × 2376 at 390 DPI) and the 15-second auto-rollback
returned it to the stock size:

```
$ adb shell wm size
Physical size: 1080x2340
```

Two earlier defects were caught this way and fixed before release:

- the resolution descriptions lost their line break (map values were double-quoted, so the
  compiler collapsed the newline) — fixed by storing them unquoted;
- the `getevent` chip on the touch page wrapped to two lines and was clipped by its 40 dp
  height — label shortened to `📊 getevent 5 s (Shizuku)`.

### Structural parity

```
classes      506 / 506   (none missing, none added)
smali diff   382 identical, 124 string-literal-only, 0 structural
resources    452 / 452 ids, 74 changed — all of type `string`
Cyrillic in EN resource values: 0
compiled layouts with Cyrillic: 0 / 18
manifest     identical to the original (badging diff empty apart from labels)
members      54 / 54, only META-INF signature files replaced
asset dex    assets/nfc-fix.dex byte-identical to upstream
upstream     LenovoMotorolovichY70_v3.4.apk sha256 bc72b656e5c0f865142aee6e414868befc4ea70889536f08a567c5e6248d0543
             (not redistributed here; every 'identical to upstream' line is against this file)
dex verifier 1,927 methods checked, 0 violations
```

### Known limitations

- Measurement was done on an x86_64 emulator. Emulator panels do not implement the Moto display
  manager, so the *real* 1440p↔1080p panel switch was not exercised; behaviour (dialog, countdown,
  rollback, `wm size` change) was.
- Shizuku- and root-gated paths (refresh-rate switching, AppOps freezing, bypass charging, IMS
  flags, Goodix node writes, NFC routing) render correctly and their code runs, but a stock
  emulator cannot grant those privileges — they were not exercised end-to-end.

---

# v3.2 (versionCode 32)

Artifact measured here is the file attached to the **v3.2-en release** (822,219 B). The `v3.2-en`
tag tree predates the repository cleanup: it still contains the 3.1 APK and an earlier 3.2 build,
so download from the release page, not from the tag's `apk/` directory.

```
sha256  57d95678544f8f8375488ef603e9175106a2c2dd27ee6bd807ad168b12576909
size    822,219 bytes
dex     classes.dex only — identical class set to upstream, no extra dex
```

### Screens

v3.2 made every sub-activity `exported="false"`, so screens are reached through the menu cards
instead of `am start`. 8 cards, all opened, scrolled three times each:

| Card | Activity | Text nodes | Cyrillic |
|---|---|---|---|
| Display and resolution | MainActivity | 98 | 0 |
| Eye protection | EyeCareActivity | 36 | 0 |
| Smart Always On Display | AodActivity | 24 | 0 |
| Power and Bypass Charging | PowerActivity | 76 | 0 |
| Audio and Bluetooth | AudioActivity | 44 | 0 |
| Network speed | NetworkSpeedActivity | 56 | 0 |
| App cleanup | DebloatActivity | 117 | 0 |
| NFC fix | NfcFixActivity | 40 | 0 |
| **total** | | **523** | **0** |

`CRASH/EXCEPTION LINES: 0`

### Structural parity

```
RU resources: color 13, drawable 23, id 167, layout 11, string 82, style 1
EN resources: color 13, drawable 23, id 167, layout 11, string 82, style 1
types differing: none
Cyrillic in EN resource table: 0
Manifest diff vs original: none (identical)
```

---

# v3.1 (versionCode 31)

Everything below was executed against the v3.1 artifact:

```
sha256  39114ecf8e7bbcc3e1d66b63e8e79169959f253e18e63b9f582e62a49d362e7b
size    814,027 bytes
```

## 1. Install and launch

Emulator: AVD `en34`, `system-images;android-34;default;x86_64`, 1080×2340 @440 dpi, KVM.

```
$ adb install -r LenovoMotorolovichY70_v3.1_EN.apk
Install command complete in 302 ms
$ adb shell dumpsys package com.moto.resolutionmaster | grep versionName
    versionName=3.1
$ adb shell am start -W -n com.moto.resolutionmaster/.MainMenuActivity
Status: ok / LaunchState: COLD / TotalTime: 1615
```

`WRITE_SECURE_SETTINGS` was granted so the display screen could be exercised:

```
$ adb shell pm grant com.moto.resolutionmaster android.permission.WRITE_SECURE_SETTINGS
```

## 2. Every activity, every string

`tools/verify_screens.py` launches each activity, dumps the accessibility tree, scrolls three
times, and flags any Cyrillic text node or crash line.

| Activity | Text nodes | Cyrillic |
|---|---|---|
| MainMenuActivity | 124 | 0 |
| MainActivity (display) | 94 | 0 |
| EyeCareActivity | 36 | 0 |
| AodActivity | 24 | 0 |
| PowerActivity | 36 | 0 |
| NetworkSpeedActivity | 56 | 0 |
| AudioActivity | 44 | 0 |
| DebloatActivity | 113 | 0 |
| NfcFixActivity | 40 | 0 |
| **total** | **567** | **0** |

`CRASH/EXCEPTION LINES: 0`

`TouchActivity` from v3.0 is not in this list because upstream v3.1 removed it — it is absent from
the manifest of the *untranslated* APK as well (`am start` returns
`Activity class ... does not exist`). Re-verified independently:

```
$ grep -oP 'android:name="\.[A-Za-z]+Activity"' AndroidManifest.xml | sort -u     # 9 entries, no TouchActivity
$ # Cyrillic audit of the whole v3.1 string corpus:
touch-related RU strings in v3.1: 0
has Турбо-режим: False
has тач: False
```

## 3. Structural parity with the untranslated APK

Resource table, both builds:

```
RU: {'color': 13, 'drawable': 23, 'id': 167, 'layout': 11, 'string': 82, 'style': 1}
EN: {'color': 13, 'drawable': 23, 'id': 167, 'layout': 11, 'string': 82, 'style': 1}
strings still Cyrillic in EN table: 0
```

Manifest, `aapt2 dump xmltree` with line numbers stripped:

```
$ diff m31_orig.txt m31_en.txt   →   identical
```

Dex round-trip: the rebuilt `classes.dex` was decoded back to smali and diffed against the
translated tree — only `'` → `\'` re-encoding differences, no changed bytecode.

## 4. Behaviour parity control

The untranslated v3.1 was installed on the same emulator and driven through the same actions as the
English build (apply FHD+, observe the confirmation dialog and countdown, let it expire):

| | untranslated | English |
|---|---|---|
| dialog title | Подтверждение экрана | Display confirmation |
| body | Установлен режим FHD+ (390 DPI)… | Mode FHD+ (390 DPI) enabled… |
| buttons | ОТКАТИТЬ СЕЙЧАС / ОСТАВИТЬ | ROLL BACK NOW / KEEP |
| countdown rollback | returned to display screen | returned to display screen |
| exceptions | none | none |

Same dialog, same countdown, same rollback, no exceptions on either side.

## 5. Screens

`shots/` captures from the v3.1 run are kept outside the repository; the release notes carry the
main menu render.

## Known limitations

- All measurement was done on an x86_64 emulator. Emulator panels do not implement the Moto
  display manager, so resolution/refresh-rate writes cannot actually take effect there — that path
  was verified for *behaviour parity* (identical dialog/countdown/rollback and identical absence of
  exceptions), not for a real 1440p→1080p panel change. On a real Legion Y70 the same code runs
  against the hardware it was written for.
- Shizuku- and root-gated features (refresh-rate switching, AppOps freezing, bypass charging, NFC
  routing) were not exercised end-to-end; their strings and dialogs render correctly and the code
  paths run, but a stock emulator cannot grant those privileges.
