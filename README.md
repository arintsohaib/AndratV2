# 📡 Andrat Tracker

A "dangerous" Android tracker & remote-control agent — GPS, keylogging, camera,
microphone, notifications, files and live screen streaming, controlled from a
web dashboard or Telegram.

> ⚠️ **Install only on devices you own or have permission to monitor.** This app asks for
> almost everything on purpose.

![Platform](https://img.shields.io/badge/Android-13%2B-green)
![Min SDK](https://img.shields.io/badge/minSDK-33-blue)
![Build](https://img.shields.io/badge/build-javac%20%2B%20aapt2-orange)
![Dependencies](https://img.shields.io/badge/dependencies-none-lightgrey)

---

## 📥 Download

Grab the latest APK from the [**Releases**](../../releases) page
(`andrat-tracker.apk`), or build it yourself (below).

## ✨ Features

| Area | What it does |
|---|---|
| 📍 **Location** | GPS tracking, live on the dashboard map link |
| ⌨️ **Keylogging** | Typed text captured via Accessibility (`TYPE_VIEW_TEXT_CHANGED`) |
| 🔔 **Notifications** | WhatsApp / Telegram / SMS previews via NotificationListener |
| 📸 **Camera & mic** | Remote photo (Camera2) and 5-second audio clips |
| 🖼 **Screen** | Screenshot + live MJPEG screen streaming |
| 💬 **Messages** | Receive/forward SMS, send SMS, make calls, read inbox & call log |
| 📇 **Data** | Contacts, installed apps, 24h app usage, clipboard spy |
| 📁 **Files** | List / download / delete any file (All-files access) |
| 🎛 **Control** | Vibrate, ring, brightness, open/uninstall apps, lock screen, kiosk mode, hide icon |
| 🛡️ **Persistence** | Boot start, 5-minute watchdog restart, Device Admin, Device Owner via ADB |
| 📲 **Push** | MQTT instant commands (built-in broker) + HTTP polling fallback |
| ✈️ **Telegram** | Exfiltrate photos, audio and events to a Telegram bot |

## 🚀 Quick start

### 1. Start the control server
```sh
python3 server/server.py        # dashboard: http://localhost:8765/   MQTT: :1883
```

### 2. Install on a device
```sh
./setup.sh                      # USB: installs, grants everything, tries Device Owner
# …or manually:
~/Android/Sdk/platform-tools/adb install -r dist/andrat-tracker.apk
```

### 3. In the app
Set the server URL (your laptop's LAN IP, e.g. `http://192.168.1.10:8765`),
grant permissions, enable Accessibility + Device Admin, tap **Start tracking**.

Then open **http://localhost:8765/** and control the device from the web panel.

📖 **Full step-by-step guide (emulator + real phone): [TESTING.md](TESTING.md)**

## 🎮 Remote commands

`ping` · `location` · `photo` · `record_audio` · `screenshot` · `start_stream` / `stop_stream`
· `vibrate` · `ring` · `send_sms` · `call` · `get_sms` · `get_contacts` · `get_calllog`
· `get_installed_apps` · `get_usage_stats` · `get_clipboard` · `list_files`
· `download_file` · `delete_file` · `open_app` · `uninstall_app` · `disable_camera`
· `set_brightness` · `hide_icon` / `show_icon` · `kiosk` · `lock` · `set_poll_ms`

## 🏗 Build from source

No Gradle, no dependencies — plain `javac` + `aapt2` + `d8` + `apksigner`
against the Android SDK:

```sh
./build.sh                      # → dist/andrat-tracker.apk (debug-signed)
```

Requires: Android SDK platform 37 + build-tools 36, JDK (Android Studio's bundled JBR works).

## 🧪 Tested

Verified end-to-end on the Android emulator (API 37 / Android 17): telemetry, GPS,
Accessibility, keylogging, SMS/contacts/call-log/apps/usage/files dumps, photo +
audio upload, MQTT push, live-stream frames, hide/show icon, watchdog restart.
See [TESTING.md](TESTING.md) for the full checklist and known caveats
(Telegram needs a bot token; screenshot capture needs one consent tap).

## 📂 Project layout

```
app/src/main/java/com/andrat/tracker/   Android agent (services, capture, MQTT, Telegram)
app/src/main/AndroidManifest.xml        30+ permissions, services, receivers
server/server.py                        Dashboard + HTTP API + MQTT broker + MJPEG live view
build.sh                                Gradle-free APK build
setup.sh                                One-time ADB setup (permissions, Device Owner)
TESTING.md                              Step-by-step test guide
```

## 🗺 Roadmap

- [ ] Telegram exfiltration verified with a real bot token
- [ ] Live screen streaming verified on a physical phone
- [ ] Device Owner provisioning via QR code
- [ ] Encrypted telemetry (AES-GCM)

## 📄 License

MIT — see [LICENSE](LICENSE).
