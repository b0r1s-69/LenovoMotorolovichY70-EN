# LenovoMotorolovichY70 — English translation (v3.2)

Unofficial full English localization of **LenovoMotorolovichY70** (`com.moto.resolutionmaster`),
a display / power / debloat toolkit for the **Lenovo Legion Y70** and **Moto Edge 70 Max**.
The original app is Russian-only; this build ships the same code with every user-visible
string translated to English.

**Download:** see the [Releases](https://github.com/b0r1s-69/LenovoMotorolovichY70-EN/releases) page.
One APK and one module are published:

| File | What it is |
|---|---|
| `LenovoMotorolovichY70_v3.2_EN.apk` | **translation only** — upstream behaviour, nothing added |
| `charge_limit_module_v1.0.zip` | KernelSU/Magisk module: adjustable charge ceiling (80/85/90/95 %) |

| | |
|---|---|
| Package | `com.moto.resolutionmaster` |
| Version | 3.2 (versionCode 32) |
| Size | 822,219 B |
| SHA-256 | `57d95678544f8f8375488ef603e9175106a2c2dd27ee6bd807ad168b12576909` |
| Min / target SDK | 26 / 34 |
| Signing cert SHA-256 | `49f8ec5349ea1098be287ba9470c90bca702af7987b8017a474da1a8e35c5844` |

## What was translated

836 unique Russian strings in 3.2, all covered by the 841-entry map, across the three places text actually lives in an Android app:

| Layer | Strings | Examples |
|---|---|---|
| `res/values/strings.xml` | 74 | dialogs, toasts, permission text, preset tables |
| `res/layout/*.xml` (`android:text` / `hint`) | 146 unique (160 occurrences) | screen titles, chips, warning blocks |
| `smali` string literals | 616 unique (668 occurrences) | runtime toasts, `String.format` fragments, 111 package descriptions, Magisk `module.prop` + `service.sh` |

Terminology was localized rather than transliterated:

| Russian | English |
|---|---|
| Герцовка | refresh rate |
| Сток | Stock |
| ШИМ / Анти-ШИМ | PWM / anti-PWM |
| Анти-шлейф | anti-black-smearing |
| Экстра-затемнение | Extra dim |
| Плотность | Density |
| СБПэй | SBPay |
| МЧС | civil defense |
| Шторка / тайлы | Quick Settings / tiles |

Details that matter for correctness:

- **Format specifiers preserved** — `%1$s`, `%2$d`, `%d`, `%.0f Гц` → `%.0f Hz`, `%d%%`. A parity
  check over all 841 map entries confirmed no specifier was added, dropped or reordered.
- **Runtime concatenation reflowed** — the app builds messages by gluing fragments
  (`"AOD turns off after "` + `" sec"`, `"Enabled "` + n + `" of "` + m + `" preset packages."`).
  Fragments were translated so the joined result is grammatical English, not translated in isolation.
- **Emoji kept** — including astral-plane emoji, which must be emitted as UTF-16 surrogate pairs
  (`\ud83d\ude80`) in smali. A plain `\u1f680` is parsed as `\u1f68` + `"0"` and silently corrupts the glyph.

## Charge limit — as a module, not an app patch

The repository tracks the official app, so the charge limit lives outside it: a **KernelSU / Magisk
module** in [`module/`](module/), shipped as `charge_limit_module_v1.0.zip`.

It writes `qpnp_adaptive_charge.ko` — "Motorola QPNP adaptive charging", the module that registers as
`ADAPTIVE_CHARGING_VOTER` and whose parameters `motorola.hardware.health-service` normally drives.
That is the same mechanism behind Motorola's stock 80 % cap, and the only real percentage knob on
these devices.

```
/sys/module/qpnp_adaptive_charge/parameters/upper_limit   ← charge stops here (%)
/sys/module/qpnp_adaptive_charge/parameters/lower_limit   ← charging resumes here
```

- UI: **WebUI** (module page → Open) with a slider and presets, or the module's **Action** button
  (cycles 80 → 85 → 90 → 95 → off), or the CLI `bin/chargelimit set 95`.
- Re-applies your saved value at boot; uninstall restores the neutral state.
- **Bypass / passthrough charging keeps working** — the module never touches `moto_extend_service`,
  `input_suspend` or any charging-enable path, only the two voter parameters.
- Verified with an emulated driver: `module/test_emulate.py`, 18/18 checks.

Two traps worth knowing, both measured on an XT2611-1 (Android 17, SM8845):

- `charge_control_end_threshold` in `/sys/class/power_supply/battery/` looks like the switch but is a
  **stub**: writes return success and the value never changes.
- The driver rejects an out-of-order pair — `lower_limit` must stay below `upper_limit`, otherwise the
  parameter neutrals itself (upper → 100, lower → -1). The helper orders its writes and verifies.

Module parameters are runtime state, so the module re-applies the saved value after each boot.

## What the translation-only build is not

This is a **translation only**. No features were added, no code was changed beyond text
literals, and the manifest and resource table are byte-for-byte equivalent to upstream in
structure (13 colours / 23 drawables / 167 ids / 11 layouts / 82 strings / 1 style — identical to
the original APK; manifest diff empty).

A charge-limit experiment was prototyped on a rooted-path basis and is **not** part of any released
APK here. Its sources are kept in `feature/` for reference only; nothing from it is compiled into
`apk/`.

## Install

```bash
adb install -r LenovoMotorolovichY70_v3.2_EN.apk
```

- If the **original Russian build** is installed, uninstall it first — the signature differs:
  `adb uninstall com.moto.resolutionmaster`
- Every English build here shares one key, so updating from the 3.1 build needs no uninstall;
  3.1 itself stays available from its release tag.

Full functionality needs the same privileges the original requires:

```bash
adb shell pm grant com.moto.resolutionmaster android.permission.WRITE_SECURE_SETTINGS
```

Resolution and refresh-rate switching on Android 14+ additionally need Shizuku or root.

## Verification

See [VERIFICATION.md](VERIFICATION.md) for the full evidence trail. Summary:

- Installed and launched on an Android 14 (x86_64) emulator; all 8 menu screens opened and scrolled.
- 523 UI text nodes captured via `uiautomator`: **0 Cyrillic characters, 0 crashes/exceptions**.
- Resource table identical to the untranslated build in structure
  (13 colors / 23 drawables / 167 ids / 11 layouts / 82 strings / 1 style).
- `AndroidManifest.xml` content identical to the original (line numbers normalized).
- Behaviour parity control: the untranslated v3.2 was installed on the same emulator and driven
  through the same actions; both builds produced the same dialogs, countdown and rollback, with no
  exceptions on either side.

## Upstream changes carried in 3.2

- Bypass charging moved to a root-gated path: `moto_extend_service` is signature-protected, so the
  app now says so instead of failing silently.
- All sub-activities became `exported="false"` (they were exported in 3.1) — the screens are only
  reachable through the menu cards now.
- Two strings reworded; everything else was already covered by the existing map.

## History

- **3.2** — bypass charging became root-gated; every sub-activity became `exported="false"`;
  all eight screens are now reachable only through the menu cards.
- **3.1** — upstream removed the Touch / Turbo module: `TouchActivity` is gone from the manifest
  (10 activities → 9) and no touch-related strings remain. Not something this translation removed.
- **3.0** — first localization; not published here.

The 3.1 English build is still downloadable from its own release tag.

## Repository layout

```
apk/                       the current signed, installable APK (3.2)
translation/en.json        ru → en map (841 entries) — drop-in for future versions
tools/apply_translations.py  applies the map to an apktool-decoded tree
tools/verify_screens.py    launches every activity, dumps UI text, flags Cyrillic / crashes
feature/                   experimental charge-limit card — sources only, NOT shipped in apk/
```

To localize a future release:

```bash
apktool d -f LenovoMotorolovichY70_v3.2.apk -o dec
python3 tools/apply_translations.py dec     # reports any string not in the map
apktool b dec -o unsigned.apk
zipalign -p -f 4 unsigned.apk aligned.apk
apksigner sign --ks keystore.jks --out app_EN.apk aligned.apk
```

Only strings missing from `translation/en.json` need new work — v3.2 needed 2, v3.1 needed 3.

## Credits & disclaimer

- Original app: **nik.reneyj** (4PDA). NFC routing fix: **stepchansky**.
- This repository is an unofficial fan localization. Not affiliated with the original author,
  Motorola or Lenovo. No code was added or removed — only text literals were replaced.
- The APK is re-signed with a locally generated key, so it cannot be installed over a build signed
  by the original author.
- Use at your own risk. These tools change display resolution, refresh rate and system settings.
