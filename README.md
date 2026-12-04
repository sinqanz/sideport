<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/banner-dark.png">
  <img src="docs/images/banner.png" alt="Sideport" width="460">
</picture>

<h3>Your Android phone, on your desktop.</h3>

<p>
  Sideport is a free, open-source app for macOS, Windows and Linux.<br>
  See what's going on with your phone, take screenshots and install apps, without typing a single adb command.
</p>

<p>
  <a href="https://github.com/sinqanz/sideport/releases/latest"><img src="https://img.shields.io/github/v/release/sinqanz/sideport?style=for-the-badge&label=Release&color=104B4C&labelColor=0B3536" alt="Latest release"></a>
  <a href="https://github.com/sinqanz/sideport/releases"><img src="https://img.shields.io/github/downloads/sinqanz/sideport/total?style=for-the-badge&label=Downloads&color=44BFA5&labelColor=0B3536" alt="Downloads"></a>
  <a href="https://github.com/sinqanz/sideport/actions/workflows/build.yml"><img src="https://img.shields.io/github/actions/workflow/status/sinqanz/sideport/build.yml?branch=main&style=for-the-badge&label=Build&labelColor=0B3536" alt="Build status"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/sinqanz/sideport?style=for-the-badge&label=License&color=104B4C&labelColor=0B3536" alt="License"></a>
</p>

<p>
  <img src="https://img.shields.io/badge/Kotlin-2.5-44BFA5?style=flat-square&logo=kotlin&logoColor=white&labelColor=104B4C" alt="Kotlin 2.5">
  <img src="https://img.shields.io/badge/Compose_Multiplatform-1.13-44BFA5?style=flat-square&logo=jetpackcompose&logoColor=white&labelColor=104B4C" alt="Compose Multiplatform 1.13">
  <img src="https://img.shields.io/badge/Material_3-design-44BFA5?style=flat-square&logo=materialdesign&logoColor=white&labelColor=104B4C" alt="Material 3">
  <img src="https://img.shields.io/badge/Android-only-44BFA5?style=flat-square&logo=android&logoColor=white&labelColor=104B4C" alt="Android only">
</p>

<p>
  <a href="#download"><b>Download</b></a>
  &nbsp;·&nbsp;
  <a href="#features"><b>Features</b></a>
  &nbsp;·&nbsp;
  <a href="#getting-started"><b>Getting started</b></a>
  &nbsp;·&nbsp;
  <a href="#building-from-source"><b>Build from source</b></a>
</p>

<br>

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/hero-dark.png">
  <img src="docs/images/hero-light.png" alt="The Sideport overview screen showing a connected phone" width="920">
</picture>

</div>

<br>

## Features

<table>
  <tr>
    <td width="33%" valign="top">
      <h3>Everything at a glance</h3>
      Battery, storage, memory and Wi-Fi, plus the Android version, build number and security update of every connected device.
    </td>
    <td width="33%" valign="top">
      <h3>Screenshots in one click</h3>
      Grab the phone's screen and find the picture in your <code>Pictures/Sideport</code> folder right away.
    </td>
    <td width="33%" valign="top">
      <h3>Install apps</h3>
      Pick one or more APK files and Sideport installs them on the phone, replacing older versions.
    </td>
  </tr>
  <tr>
    <td width="33%" valign="top">
      <h3>Several devices</h3>
      USB, Wi-Fi and emulators are picked up automatically. Switch between them from the sidebar.
    </td>
    <td width="33%" valign="top">
      <h3>Developer shortcuts</h3>
      Restart into recovery or the bootloader, show layout bounds and open developer options.
    </td>
    <td width="33%" valign="top">
      <h3>Feels at home</h3>
      Material 3 design with a light and a dark theme that follow your system.
    </td>
  </tr>
</table>

### On the way

- [ ] App manager with permissions and storage
- [ ] File browser for copying files in both directions
- [ ] Logcat with filters
- [ ] Interactive shell
- [ ] Screen mirroring
- [ ] Wireless pairing and port forwarding

## Download

Packaged downloads are not available yet. The [Releases page](https://github.com/sinqanz/sideport/releases) will list published installers when they are ready. For now, see [Building from source](#building-from-source).

Before installing a future release, check its published checksums and build attestations. Packaging workflows alone do not verify that an app is safe to run.

## Getting started

1. Install [Android platform-tools](https://developer.android.com/tools/releases/platform-tools) if you don't have `adb` yet.
2. On your phone, open **Settings › About phone** and tap **Build number** seven times.
3. Open **Settings › System › Developer options** and turn on **USB debugging**.
4. Connect the phone with a USB cable, open Sideport and tap **Allow** on the phone.

Sideport looks for `adb` in `ANDROID_HOME`, `ANDROID_SDK_ROOT`, your `PATH` and the default Android SDK folder. If it lives somewhere else, choose it under **Settings › ADB**.

## Privacy and security

Sideport runs entirely on your computer. There are no accounts, no analytics and no network requests. It only talks to the `adb` program on your machine, and every command it sends to your phone is part of the source code you see here.

Restarting your phone requires a confirmation dialog. Selecting APK files starts installation immediately, and toggling layout bounds applies the change immediately. Found a problem? See [SECURITY.md](SECURITY.md).

## Building from source

Sideport is written in Kotlin with Compose Multiplatform. You need JDK 21.

```sh
git clone https://github.com/sinqanz/sideport.git
cd sideport
./gradlew run
```

| Command | What it does |
|---------|--------------|
| `./gradlew run` | Starts Sideport |
| `./gradlew test` | Runs the tests |
| `./gradlew packageDistributionForCurrentOS` | Builds the installer for the system you're on |

## Contributing

Ideas, bug reports and pull requests are welcome. Have a look at [CONTRIBUTING.md](CONTRIBUTING.md) to get started.

## License

Sideport is released under the [Apache License 2.0](LICENSE).

## Credits

Sideport uses the [Google Sans Flex](https://github.com/googlefonts/googlesans-flex) and [Google Sans Code](https://github.com/googlefonts/googlesans-code) fonts, [Material Symbols](https://github.com/google/material-design-icons) and [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform). [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) lists everything Sideport includes and the licenses that apply.

<br>

<div align="center">
  <sub>Android is a trademark of Google LLC. Sideport is an independent project and isn't affiliated with or endorsed by Google.</sub>
</div>
