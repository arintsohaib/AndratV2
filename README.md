# Andrat Tracker

A "dangerous" Android tracker / remote-control agent (`com.andrat.tracker`, min SDK 33,
target SDK 36). Built with plain `javac` + `aapt2` + `d8` + `apksigner` — no Gradle, no dependencies.

## What it does
- **Foreground service** polls a server every 15s (configurable) and reports GPS location,
  battery, device info, Accessibility events, keystrokes and notifications.
- **Commands from the server:** `ping`, `location`, `photo`, `record_audio` (5s),
  `screenshot`, `start_stream`/`stop_stream` (live screen), `vibrate`, `ring`, `send_sms`,
  `call`, `get_sms`, `get_contacts`, `get_calllog`, `get_installed_apps`,
  `get_usage_stats`, `get_clipboard`, `list_files`, `download_file`, `delete_file`,
  `open_app`, `uninstall_app`, `disable_camera`, `set_brightness`, `hide_icon`,
  `show_icon`, `kiosk`, `lock`, `set_poll_ms`.
- **AccessibilityService** (`typeAllMask`) logs window/screen text, events and
  **keystrokes** (`TYPE_VIEW_TEXT_CHANGED`).
- **Notification listener** — app notification previews (WhatsApp/Telegram/SMS).
- **Device Admin** — lock screen / wipe data policies.
- **Receives SMS** and forwards them; starts on boot; 5-minute watchdog restart.

## Build
```sh
./build.sh          # -> dist/andrat-tracker.apk (debug-signed)
```

## Run the control server
```sh
python3 server/server.py --port 8765
# dashboard: http://localhost:8765/
```
The phone must reach this machine. In the app, set the server URL to your laptop's
LAN IP, e.g. `http://192.168.1.10:8765` (default `http://10.0.2.2:8765` is the emulator).

## v2 additions
- **Notification listener** (WhatsApp/Telegram previews), **Usage stats** (24h foreground apps),
  **clipboard spy**, **file browser** (list/download/delete), open/uninstall apps,
  brightness, disable-camera, kiosk lock-task, hide/show icon, 5-minute watchdog restart.
- **Unified control panel**: one live page (`/`) — device picker, grouped command grid,
  uploads and event log, auto-refreshing every 3s.

## v3 additions
- **Keylogging** via Accessibility text-change events, exfiltrated in telemetry.
- **Telegram exfiltration** — photos/screenshots as photos, other uploads as documents;
  configure bot token + chat ID in the app (from @BotFather). Needs a real token to test.
- **MQTT push** — minimal MQTT 3.1.1 client on the phone + stdlib broker in `server.py`
  (port 1883). Commands arrive instantly on topic `andrat/<deviceId>/commands`;
  HTTP polling remains as fallback. Configure broker host in the app.
- **Live screen streaming** — MediaProjection frame loop pushes JPEGs to `/api/frame`;
  view at `http://<host>:8765/live/<deviceId>` (MJPEG).

## Install on a phone
Manual:
```sh
~/Android/Sdk/platform-tools/adb install -r dist/andrat-tracker.apk
```
Then in the app: request all permissions, enable Accessibility + Device Admin,
allow overlay / ignore battery optimizations, and tap **Start tracking**.

One-time ADB setup (grants everything, enables Accessibility + notifications, tries Device Owner):
```sh
./setup.sh            # add --hide-icon to hide the launcher icon after install
```

Uploads land in `server/uploads/<deviceId>/`.

## Emulator test results (API 37, Android 17)
Bugs found & fixed during testing: foreground-service type crash (`mediaProjection`),
batch commands only executing the first one (array parser), photo via Camera2
(legacy headless camera never calls back), photo/audio uploads blocked on main thread,
screenshot `onNewIntent` when activity already foreground.
Verified working: telemetry + GPS, Accessibility screen capture, SMS/contacts/call-log/
apps/usage-stats/files dumps, photo (JPEG) + audio upload, vibrate, hide/show icon,
service persistence after reboot. Screenshot consent flow works; NotificationListener
needs a one-time Settings-UI toggle (ADB `settings put` alone doesn't rebind on API 37).
v3 verified: keylogging (typed text captured), MQTT push (broker + phone client,
instant command execution), live-stream frame endpoint (MJPEG frames flowing).
Not yet verified with real credentials/hardware: Telegram exfiltration (needs bot token),
screenshot/stream capture on Android 17's per-app picker, Device Owner via `setup.sh`.
Dashboard audit fixes: Camera2 now closes the camera after each photo (was leaking HAL),
`open_app`/`call`/`uninstall_app` launch via one-shot alarm to bypass the API 37
background-activity block, and file download/delete need All-files access
(`MANAGE_EXTERNAL_STORAGE`, granted by `setup.sh`).

> ⚠️ This app asks for almost everything on purpose. Install it only on devices you own
> or have permission to monitor.
