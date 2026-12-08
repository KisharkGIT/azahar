# Azahar 3D+

A small personal mod of [Azahar](https://github.com/azahar-emu/azahar) 2127.1 for Android that adds
3DS-style 3D slider controls you can use mid-game.

## What it adds

Three new hotkeys under **Settings > Controls > Hotkeys**:

| Hotkey | What it does |
|---|---|
| **Toggle 3D** | Turns 3D off, or back on at the depth you had, like flicking the 3D slider |
| **Increase 3D Depth** | +5% depth (up to 255%) |
| **Decrease 3D Depth** | -5% depth (down to 0%, which is off) |

A short message shows the new depth. Changes take effect immediately because games read the 3D
slider continuously and Azahar feeds them the Depth setting on every controller update.

The code is in `src/android/app/src/main/java/org/citra/citra_emu/utils/Stereo3DHelper.kt`, with
small additions to `Hotkey.kt`, `InputMappingSetting.kt`, `GamepadHelper.kt`,
`GamepadEventHandler.kt` and `strings.xml`. Desktop Azahar already has equivalent
"Increase/Decrease 3D Factor" hotkeys; this brings them to Android.

## Swap Screens fix

Official Azahar starts each game with its own saved copy of Swap Screens and ignores the value in
`config.ini`. Azahar 3D+ starts from `config.ini` instead, so Azahar 3D Toggle's 3D/2D switch sets
the screens correctly. The touch-overlay swap button now saves to `config.ini` too, like the
hotkey and quick menu already do.

## Installing next to official Azahar

The app is called **Azahar 3D+** and uses its own app ID (`org.azahar_emu.azahar.plus3d`), so it
installs alongside official Azahar. On first launch, choose the **same user folder** official
Azahar uses to share games, saves and settings. Don't run both at the same time.

## Builds

`.github/workflows/azahar-3d-plus.yml` builds an arm64 APK on every push to the `3d-plus` branch
and publishes it as a release. The upstream all-platform workflows are set to manual-only on this
branch.
