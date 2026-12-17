# Bluetooth Tester

Bluetooth Tester scans for nearby Bluetooth Low Energy (BLE) devices on Android and iOS. It uses Kotlin Multiplatform and Compose Multiplatform for the shared app and Kable for Bluetooth communication.

## Scan for devices

1. Enable Bluetooth and grant the app Bluetooth access. On Android, open the app's permissions in Settings and allow Nearby devices or Location as applicable. The app doesn't request these permissions at runtime on Android.
2. Tap **Start Scan**. Each result shows the device name, identifier, and signal strength (RSSI). The app also lists advertised service UUIDs and indicates whether manufacturer data is present.
3. Tap **Stop Scan** to keep the current results on screen. Starting another scan clears them.

**The scanner automatically attempts to connect to unnamed devices** to read their Device Name characteristic. Use it where you have permission to make those connections. If the lookup fails or returns an empty name, the device disappears from the list.

The scanner ignores advertisements below −90 dBm. It lists named devices first and sorts each group by signal strength, strongest first.

## Run on Android

Open the project in Android Studio and run the `composeApp` configuration on a Bluetooth-capable device. To build a debug APK from the project root, run the Gradle wrapper.

**macOS or Linux**

```sh
./gradlew :composeApp:assembleDebug
```

**Windows PowerShell**

```powershell
.\gradlew.bat :composeApp:assembleDebug
```

## Run on iOS

On macOS, open [iosApp.xcodeproj](iosApp/iosApp.xcodeproj) in Xcode. Select your signing team and a connected iPhone, then press **Run**.

## Source code

The [shared Compose screen](composeApp/src/commonMain/kotlin/com/example/bluetooth_tester/App.kt) handles scanning, name lookup, and the results list. The [Android](composeApp/src/androidMain) and [iOS](iosApp/iosApp) folders contain the platform entry points and permission declarations.
