<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/logo-white.svg">
    <img src="docs/logo-black.svg" alt="Blueslam" width="420">
  </picture>
</p>

<p align="center"><b>📱 Slam via Bluetooth!</b></p>

**Blueslam** is a proof-of-concept Android application designed to replicate the legendary "zero-click" Bluetooth transfer experience of the classic **Nokia Slam** feature.

Instead of relying on modern Android's High-Level APIs (which force users to interact with a system UI / Device Picker), Blueslam dives deep into the Low-Level Bluetooth Protocol. It uses custom OBEX OPP (Object Push Profile) via RFCOMM Sockets to seamlessly transfer files to the nearest device in the room without a single extra tap.

## ✨ Key Features

* **Zero-Click Transfer:** Triggered directly from Android's native Share Menu. No in-app buttons required.
* **Auto-Discovery Radar:** Automatically scans for Bluetooth devices for 4 seconds.
* **RSSI Sorting Algorithm:** Sorts devices by signal strength and automatically connects to the closest one (the loudest signal).
* **UI Bypass:** Bypasses Android's native `Intent.ACTION_SEND` device picker by building a standalone OBEX client.
* **Haptic Feedback:** Vibrates upon successful target lock, mimicking physical device collision.

## 🛠 Under the Hood (The Architecture)
Modern Android hides the `javax.obex` framework from developers (`@hide` annotation) to prevent background file transfers. To bypass this, Blueslam incorporates the raw `javax.obex` source code directly from the **Android Open Source Project (AOSP)**. 
By coupling the AOSP OBEX engine with a custom `BluetoothSocket` wrapper, the app essentially acts as an independent OBEX Client, completely invisible to the OS's native Bluetooth sharing UI.

## ⬇️ Download

Get the APK from [Releases](../../releases) and install it on your phone (allow installs from
unknown sources when asked). Blueslam isn't distributed on the Play Store.

## 🚀 How to Use

1. Install the APK on the sender's device.
2. Ensure the receiving device has Bluetooth turned on and is discoverable (or is running an OBEX Daemon for auto-accept enabled).
3. Open the desired file, e.g. Photos/Videos and tap **Share -> Blueslam**.
4. Hold the devices close together. The app will lock onto the nearest signal and transfer the file automatically.

## 🖥️ Source code

The full source code for each version is attached to its release as a .zip. Open it in Android Studio. 
*(source code will be attached soon)*

## 🛡️ Google Play Protect Notice & Security

We want to be completely transparent: as developers, we have absolutely no intention of causing any issues or compromising your security. We do our best to ensure this application remains safe, clean, and private. 
Because this application is distributed directly (sideloaded via APK) and not through the Google Play Store, **Google Play Protect may occasionally flag it with a warning.** 
Since this project is entirely **open-source**, we highly encourage you to take some time to audit the source code yourself to verify its safety. Ultimately, the choice is yours—we respect your decision, and it all comes down to your personal trust. 
If you choose to proceed, please ensure you only download official APKs from our [Releases](../../releases) page.

## 📜 Credits & License

* Conceptualized by Hirolizia ([@hirolizia15](https://github.com/hirolizia15)) with major assistance from Gemini Pro.
* The `javax.obex` packages used in this project are derived from the [Android Open Source Project (AOSP)](https://android.googlesource.com/).
* Developed as an educational archive and a legacy preservationist project.
