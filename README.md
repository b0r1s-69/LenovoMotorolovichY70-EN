> **Moved:** development continues in the fork
> [**b0r1s-69/LenovoMotorolovichY70**](https://github.com/b0r1s-69/LenovoMotorolovichY70), which is a
> real GitHub fork of the [upstream source repository](https://github.com/f1rzen-n/LenovoMotorolovichY70)
> and translates at the source level — upstream updates arrive with `git merge upstream/main`.
> This repository keeps its historical releases; the 3.4 asset here and in the fork are the same build
> apart from how they were produced.

# LenovoMotorolovichY70 — English translation (v3.4)

Unofficial full English localization of **LenovoMotorolovichY70** (`com.moto.resolutionmaster`),
a display / power / debloat toolkit for the **Lenovo Legion Y70** and **Moto Edge 70 Max**.
The original app is Russian-only; this build ships the same code with every user-visible
string translated to English.

**Download:** see the [Releases](https://github.com/b0r1s-69/LenovoMotorolovichY70-EN/releases) page.

| | |
|---|---|
| Package | `com.moto.resolutionmaster` |
| Version | 3.4 (versionCode 34) |
| Size | 1,056,704 B |
| SHA-256 | `43eeaffc1afcb06a6cc6efe9ad733426c3a050ccc9bcb45b13b07b7893737cb5` |
| Min / target SDK | 26 / 34 |
| Signing cert SHA-256 | `49f8ec5349ea1098be287ba9470c90bca702af7987b8017a474da1a8e35c5844` |

## What was translated

1,293 unique Russian strings in 3.4, all covered by the 1,377-entry map, across the three places
text actually lives in an Android app:

| Layer | Unique | Replacements | Examples |
|---|---|---|---|
| `res/values/strings.xml` | 73 | 74 | dialogs, toasts, permission text, preset tables |
| `res/layout/*.xml` (`android:text` / `hint`) | 296 | 320 | screen titles, chips, warning blocks |
| `smali` string literals | 924 | 1,025 | runtime toasts, `String.format` fragments, 111 package descriptions, Magisk `module.prop` + `service.sh` |

Terminology was localized rather than transliterated:

| Russian | English |
|---|---|
| Герцовка | refresh rate |
| Сток | Stock |
| ШИМ / Анти-ШИМ | PWM / anti-PWM |
| Анти-шлейф | anti-smearing |
| Экстра-затемнение | Extra Dim |
| Плотность | density |
| СБПэй | SBPay |
| МЧС | Ministry of Emergency Situations |
| Шторка / тайлы | Quick Settings / tiles |

Details that matter for correctness:

- **Format specifiers preserved** — `%1$s`, `%2$d`, `%d`, `%.0f Гц` → `%.0f Hz`, `%d%%`. A parity
  check over every map entry confirmed no specifier was added, dropped or reordered.
- **Runtime concatenation reflowed** — the app builds messages by gluing fragments
  (`"Battery: "` + value, `"Enabled "` + n + `" of "` + m + `" preset packages."`).
  Fragments were translated so the joined result is grammatical English.
- **Emoji kept** — including astral-plane emoji, emitted as UTF-16 surrogate pairs
  (`\ud83d\ude80`) in smali. A plain `\u1f680` is parsed as `\u1f68` + `"0"` and silently
  corrupts the glyph.
- **Quoted multi-line resources stay quoted** — the three resolution descriptions and the
  confirmation/permission dialogs keep their line breaks; the map stores them unquoted and
  `tools/apply_translations.py` re-applies apktool's quoting convention.

## What this build is not

This is a **translation only**. No features were added, no code was changed beyond text
literals, and the manifest and resource table are structurally identical to upstream
(13 colours / 29 drawables / 308 ids / 18 layouts / 82 strings / 2 styles — identical to the
original APK; manifest diff empty).

Nothing else ships here: no patches, no added resources. The APK carries a single
`classes.dex` plus the same `assets/nfc-fix.dex` payload the upstream build ships — that asset is
byte-identical to upstream.

## Install

```bash
adb install -r LenovoMotorolovichY70_v3.4_EN.apk
```

- If the **original Russian build** is installed, uninstall it first — the signature differs:
  `adb uninstall com.moto.resolutionmaster`
- Every English build here shares one key, so updating from the 3.1 or 3.2 build needs no
  uninstall; both remain downloadable from their release pages (`v3.1-en`, `v3.2-en`). The `v3.2-en` tag
  tree predates the repository cleanup and still carries an older 3.2 build plus the 3.1 APK — the
  release asset is the build recorded in VERIFICATION.md.

Full functionality needs the same privileges the original requires:

```bash
adb shell pm grant com.moto.resolutionmaster android.permission.WRITE_SECURE_SETTINGS
```

Resolution and refresh-rate switching on Android 14+ additionally need Shizuku or root.

## Verification

See [VERIFICATION.md](VERIFICATION.md) for the full evidence trail. Summary:

- Installed and launched on an Android 14 (x86_64) emulator (`en34`, 1080×2340 @440 dpi).
- All 12 menu cards and the clone screen opened and scrolled by `tools/verify_screens.py`:
  **970 UI text nodes, 0 Cyrillic characters, 0 crashes**. The tool exits non-zero if a screen
  cannot be captured, so a skipped screen cannot pass silently.
- Applied FHD+ on the device: the English confirmation dialog appeared, counted down, and the
  15-second auto-rollback returned the panel to 1080×2340 (`wm size` re-checked).
- Resource table structurally identical to the untranslated build.
- `AndroidManifest.xml` content identical to the original (compared against the upstream APK
  `LenovoMotorolovichY70_v3.4.apk`, sha256 `bc72b656e5c0f865142aee6e414868befc4ea70889536f08a567c5e6248d0543`, which is not redistributed here).
- Dex round-trip: 506/506 classes, 0 structural differences — only string constants differ.

## Upstream changes carried in 3.4

- Four new menu cards: IMS / CarrierConfig tuner, SystemUI tweaks, per-app game downscale and a
  touch polling-rate page — the menu grew from 8 cards to 12. A fifth new screen, the app cloner,
  is reached from a row inside the SystemUI-tweaks card.
- Resource table grew with them: drawables 23 → 29, ids 167 → 308, layouts 11 → 18, styles 1 → 2.
  String resources stayed at 82, and the APK still carries a single `classes.dex`.
- New Shizuku-gated paths (IMS flags, clone profiles, `am compat` downscaling, Goodix node writes)
  and a KernelSU/Magisk audio module export flow.

## History

- **3.4** — four new screens, app cloner, IMS tuner, game downscale and touch-rate pages;
  map grown from 841 to 1,377 entries.
- **3.2** — bypass charging became root-gated; every sub-activity became `exported="false"`;
  all eight screens reachable only through the menu cards.
- **3.1** — upstream removed the Touch / Turbo module: `TouchActivity` is gone from the manifest
  (10 activities → 9) and no touch-related strings remain. Not something this translation removed.
- **3.0** — first localization; not published here.

3.3 was never supplied to this repository, so no 3.3 build exists here.

Earlier builds stay downloadable from their own release tags.

## Repository layout

```
apk/                       the current signed, installable APK (3.4)
translation/en.json        ru → en map (1,377 entries) — drop-in for future versions
tools/apply_translations.py  applies the map to an apktool-decoded tree
tools/verify_screens.py    opens every screen through the menu cards, dumps UI text,
                           flags Cyrillic / crashes
```

To localize a future release:

```bash
apktool d -f LenovoMotorolovichY70_v3.4.apk -o dec
python3 tools/apply_translations.py dec     # reports any string not in the map
apktool b dec -o unsigned.apk
zipalign -p -f 4 unsigned.apk aligned.apk
apksigner sign --ks keystore.jks --out app_EN.apk aligned.apk
```

Only strings missing from `translation/en.json` need new work — 3.4 needed 536 new entries on top
of the 3.2 map.

## Credits & disclaimer

- Original app: **nik.reneyj** (4PDA). NFC routing fix: **stepchansky**.
- This repository is an unofficial fan localization. Not affiliated with the original author,
  Motorola or Lenovo. No code was added or removed — only text literals were replaced.
- The APK is re-signed with a locally generated key, so it cannot be installed over a build signed
  by the original author.
- Use at your own risk. These tools change display resolution, refresh rate and system settings.
