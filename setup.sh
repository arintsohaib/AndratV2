#!/usr/bin/env bash
# One-time ADB setup for Andrat Tracker (Device Owner / stealth).
# Usage: ./setup.sh [--hide-icon] [apk-path]
# Requires: phone connected via USB with "USB debugging" enabled.
set -euo pipefail
cd "$(dirname "$0")"

ADB="${ADB:-$HOME/Android/Sdk/platform-tools/adb}"
APK="dist/andrat-tracker.apk"
HIDE=0
for arg in "$@"; do
    case "$arg" in
        --hide-icon) HIDE=1 ;;
        *) APK="$arg" ;;
    esac
done

PKG="com.andrat.tracker"
COMP="$PKG/com.andrat.tracker.MainActivity"
A11Y_COMP="$PKG/.AndratAccessibilityService"
NOTIF_COMP="$PKG/com.andrat.tracker.AndratNotificationListener"

echo ">> Checking device"
"$ADB" wait-for-device
"$ADB" shell getprop ro.product.model

echo ">> Installing $APK"
"$ADB" install -r "$APK"

echo ">> Granting runtime permissions"
for perm in \
    android.permission.ACCESS_FINE_LOCATION \
    android.permission.ACCESS_COARSE_LOCATION \
    android.permission.CAMERA \
    android.permission.RECORD_AUDIO \
    android.permission.READ_SMS android.permission.RECEIVE_SMS android.permission.SEND_SMS \
    android.permission.READ_CALL_LOG android.permission.CALL_PHONE \
    android.permission.ANSWER_PHONE_CALLS \
    android.permission.READ_CONTACTS \
    android.permission.READ_PHONE_STATE android.permission.READ_PHONE_NUMBERS \
    android.permission.BODY_SENSORS android.permission.POST_NOTIFICATIONS; do
    "$ADB" shell pm grant "$PKG" "$perm" 2>/dev/null || true
done

echo ">> AppOps (usage stats, background location, write settings, battery)"
"$ADB" shell appops set "$PKG" PACKAGE_USAGE_STATS allow 2>/dev/null || true
"$ADB" shell appops set "$PKG" android:write_settings allow 2>/dev/null || true
"$ADB" shell appops set "$PKG" RUN_IN_BACKGROUND allow 2>/dev/null || true
"$ADB" shell appops set "$PKG" RUN_ANY_IN_BACKGROUND allow 2>/dev/null || true
"$ADB" shell appops set --uid "$PKG" MANAGE_EXTERNAL_STORAGE allow 2>/dev/null || true

echo ">> Enabling Accessibility + Notification listener"
"$ADB" shell settings put secure enabled_accessibility_services "$A11Y_COMP"
"$ADB" shell settings put global enabled_accessibility_services "$A11Y_COMP" 2>/dev/null || true
"$ADB" shell settings put secure accessibility_enabled 1
"$ADB" shell settings put secure enabled_notification_listeners "$NOTIF_COMP"

echo ">> Trying Device Owner (needs: no other device/profile owner set)"
"$ADB" shell dpm set-device-owner "$COMP" || echo "   (device-owner skipped — already owned or needs manual setup)"

echo ">> Starting tracker"
"$ADB" shell am startservice -n "$PKG/.TrackerService" || true

if [ "$HIDE" = 1 ]; then
    echo ">> Hiding icon"
    "$ADB" shell pm disable-user --user 0 "$COMP" || true
fi

echo ">> Done. Set the server URL in the app (or it defaults to 10.0.2.2:8765)."
