<h1 align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/gokfre-banner-dark.png" />
    <img src="docs/assets/gokfre-banner.png" alt="gokfre" width="600" />
  </picture>
</h1>

<p align="center">
  <strong>Tiling window management, one hotkey away.</strong>
</p>

<p align="center">
  <a href="https://github.com/adrinand/gokfre/releases/latest">
    <img src="https://img.shields.io/github/v/release/adrinand/gokfre?style=flat-square&color=F3B53E&labelColor=925A25" alt="Latest release" />
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/github/license/adrinand/gokfre?style=flat-square&color=F3B53E&labelColor=925A25" alt="AGPL-3.0 license" />
  </a>
</p>

**gokfre** is a keyboard-first tiling window manager for Linux and macOS. It
runs quietly in the system tray: press a global hotkey, choose a tile layout,
and the window you are working in is moved and resized instantly.

No dragging, no window snapping menus, and no permanent changes to your desktop
environment.

## How it works

1. Press **Super+K** (**Command+K** on macOS) to open the layout preview over
   the focused window.
2. Press a tile key twice for a single tile, or two different keys to select a
   split.
3. Gokfre arranges the window and closes the preview.

The preview shows the exact result before anything moves. Press **Backspace** to
clear a selection or **Escape** to close it.

The grid, tile keys, and global hotkey are configurable from **Settings** in the
tray menu. Gokfre supports native window management on X11, Wayland, and macOS.

## Install

Download the latest build from [Releases](https://github.com/adrinand/gokfre/releases/latest).

### Linux

Choose an AppImage for x86_64 or aarch64, or a `.deb`/`.rpm` for x86_64.

```bash
# AppImage
chmod +x Gokfre-*.AppImage
./Gokfre-*.AppImage

# Debian / Ubuntu
sudo apt install ./gokfre_*.deb

# Fedora / RHEL
sudo dnf install ./gokfre-*.rpm
```

Gokfre needs access to input devices for its global hotkey. Add your user to the
`input` and `uinput` groups, then log out and back in:

```bash
sudo usermod -aG input,uinput "$USER"
```

> [!WARNING]
> Members of the `input` group can read keyboard and mouse events from all
> devices on the machine, while members of `uinput` can inject synthetic input.
> Remove your user from both groups if you stop using Gokfre's evdev-based
> hotkey.

If Gokfre reports that `/dev/uinput` is missing, load the kernel module:

```bash
sudo modprobe uinput
```

| Session | Window-management setup |
| --- | --- |
| X11 | Works out of the box. |
| GNOME on Wayland | Requires the `gokfre@adrinand` GNOME Shell extension. |
| KDE Plasma on Wayland | Works out of the box through KWin scripting. |
| Other Wayland compositors | Falls back to XWayland windows only. |

From a source checkout, copy the GNOME extension into your user extensions
directory:

```bash
git clone https://github.com/adrinand/gokfre.git
mkdir -p ~/.local/share/gnome-shell/extensions/gokfre@adrinand
cp -r gokfre/extensions/gnome/gokfre@adrinand/. ~/.local/share/gnome-shell/extensions/gokfre@adrinand/
```

The extension supports GNOME Shell 45–50. Other versions may mark it as out of
date.

Log out and back in so GNOME discovers it, then enable it:

```bash
gnome-extensions enable gokfre@adrinand
```

### macOS

1. Download the Apple Silicon or Intel `.dmg` from
   [Releases](https://github.com/adrinand/gokfre/releases/latest).
2. Open the disk image and move **Gokfre** to Applications.
3. Launch Gokfre and grant Accessibility permission when prompted, then restart
   it.

Or install with Homebrew:

```bash
brew install --cask adrinand/gokfre/gokfre
```

The permission can be managed in **System Settings → Privacy & Security →
Accessibility**.

### First run

Once the required permissions are configured, Gokfre starts hidden in the system
tray. Press **Super+K** (**Command+K** on macOS) to open the preview. If the
shortcut is already used by another app or your desktop, choose a different one
in **Settings**.

## Development

### Requirements

- JDK 25 (LTS)
- Rust stable for the Linux global-hotkey library
- Linux: membership in the `input` and `uinput` groups (see above)
- A desktop session for E2E tests; `xdotool` is required on Linux

### Run from source

```bash
git clone https://github.com/adrinand/gokfre.git
cd gokfre
./gradlew run
```

Gokfre is built with Kotlin and Compose Desktop. Platform window backends live
in `core/screen/`, global hotkey providers in `core/hotkey/`, and the Rust Linux
hotkey library in `lib/gokfre-hotkey/`.

### Tests

```bash
./gradlew check
cd lib/gokfre-hotkey && cargo test
cd ../.. && ./gradlew e2e
```

`./gradlew check` runs the Kotlin tests, ktlint, detekt, and coverage checks.
`cargo test` is Linux-only. E2E tests need a real desktop; on Wayland they also
need the GNOME extension or KWin scripting.

### Package

```bash
./gradlew package
```

This creates a `.deb` or `.rpm` on Linux and a `.dmg` on macOS. The release
workflows build the final AppImages and publish all distribution artifacts.

## License

Gokfre is free and open source under the
[GNU Affero General Public License v3.0](LICENSE).
