# TV Audio Connect

![TV Audio Connect](docs/banner.svg)

[![Build Android APK](https://github.com/dankkss/tv-audio-connect/actions/workflows/android.yml/badge.svg)](https://github.com/dankkss/tv-audio-connect/actions/workflows/android.yml)

A focused Android TV remote for Bluetooth audio: see paired headphones and speakers, connect or disconnect in one tap, and optionally switch Sony noise control from the couch.

This is an open-source fork of [AndroidTVBluetooth](https://github.com/saihgupr/AndroidTVBluetooth), rebuilt with a TV-first interface, a new package (`app.tvaudio.connect`), runtime permission handling and full localization. It works on Android TV, Google TV, phones and tablets (Android 8.0+).

## Features

- One-tap connect and disconnect for paired Bluetooth audio devices.
- Auto-connect on launch, with a persistent default device.
- Safe startup volume, set in 10% steps from 30% to 80%.
- Battery level on connected device cards when the headset exposes it.
- Sony noise control: noise cancelling, transparency and off.
- Optional mute-button remap for supported Sony headsets.
- Quick Connect activity for Button Mapper and ADB automation.
- Quick Settings tile and home-screen widget on phones and tablets.
- No MAC addresses shown in the UI; no internet permission.

## Localization

The interface and app name are localized for:

English, Português (Brasil), Español, Français, Deutsch, Italiano, Русский, 简体中文, 日本語, 한국어, العربية, हिन्दी, Bahasa Indonesia, Türkçe, Polski, Nederlands, Українська, Tiếng Việt and ไทย.

Missing strings fall back to English. Translation fixes are welcome.

## Install

Download the latest signed APK from [Releases](https://github.com/dankkss/tv-audio-connect/releases/latest), then sideload it:

```bash
adb install -r TV-Audio-Connect-1.0.0.apk
```

On first launch, allow **Nearby devices** when Android asks. You can also grant it over ADB:

```bash
adb shell pm grant app.tvaudio.connect android.permission.BLUETOOTH_CONNECT
```

Pair your headphones or speaker in the TV's own Bluetooth settings first. The app only lists devices that Android has already paired.

## Build from source

Requirements: JDK 17 and Android SDK 34.

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/TV-Audio-Connect-1.0.0.apk
```

The release build is signed by the CI workflow using repository secrets. See [.github/workflows/android.yml](.github/workflows/android.yml).

## Remote button (Button Mapper)

Use [Button Mapper](https://play.google.com/store/apps/details?id=flar2.homebutton) to send a TV remote button to the invisible quick-connect activity:

```text
app.tvaudio.connect/.QuickConnectActivity
```

It connects to the default device, or the most recently used one, and closes without opening the main screen.

For Sony noise control, map another button to:

```text
app.tvaudio.connect/.ToggleTransparencyActivity
```

## ADB automation

The broadcast receiver is protected by the system `DUMP` permission, so only shell/root can trigger it.

```bash
# Connect by name
adb shell am broadcast -a app.tvaudio.connect.ACTION_CONNECT \
  -n app.tvaudio.connect/.BluetoothControlReceiver \
  -e name "Headphones"

# Connect by address (use your own address)
adb shell am broadcast -a app.tvaudio.connect.ACTION_CONNECT \
  -n app.tvaudio.connect/.BluetoothControlReceiver \
  -e address "AA:BB:CC:DD:EE:FF"

# Disconnect
adb shell am broadcast -a app.tvaudio.connect.ACTION_DISCONNECT \
  -n app.tvaudio.connect/.BluetoothControlReceiver \
  -e name "Headphones"

# Sony noise mode: toggle, nc, transparency, ambient or off
adb shell am broadcast -a app.tvaudio.connect.ACTION_ANC \
  -n app.tvaudio.connect/.BluetoothControlReceiver \
  -e mode toggle
```

## Privacy

No accounts, ads, analytics or telemetry. The app has no internet permission. Bluetooth data stays on the device. Read [PRIVACY.md](PRIVACY.md).

## Credits and license

Original project by [Saihgupr](https://github.com/saihgupr/AndroidTVBluetooth), MIT licensed. Fork changes are by TV Audio Connect contributors. See [CREDITS.md](CREDITS.md) and [LICENSE](LICENSE).
