# Privacy

TV Audio Connect is a local utility. It has no accounts, ads, analytics, telemetry or crash reporting, and it does **not** request the `INTERNET` permission.

## What the app accesses

- Paired Bluetooth device names, addresses, connection state and battery level, only to draw the device list and connect or disconnect.
- A locally stored preference file for the default device, auto-connect, startup volume and noise-control settings.
- The Bluetooth RFCOMM control service of supported Sony headphones when you use noise control.

## What leaves the device

Nothing. The app does not transmit data to any server.

Android may show Bluetooth device names in system logs. The app never uploads those logs. ADB broadcasts that change connection state are protected by the system `DUMP` permission.

## Removing data

Uninstalling the app removes its local preferences. You can also clear them in Android Settings > Apps > TV Audio Connect > Storage.
