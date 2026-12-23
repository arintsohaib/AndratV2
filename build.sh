#!/usr/bin/env bash
# Build Andrat Tracker APK without Gradle: javac -> aapt2 -> d8 -> zipalign -> apksigner
set -euo pipefail
cd "$(dirname "$0")"

SDK="${ANDROID_HOME:-$HOME/Android/Sdk}"
JAVA_BIN="${JAVA_HOME:-/opt/android-studio/jbr}/bin"
PLAT="$SDK/platforms/android-37.0/android.jar"
BT="$SDK/build-tools/36.0.0"
OUT="build"; APK_DIR="dist"; mkdir -p "$OUT" "$APK_DIR"

echo ">> javac"
find app/src/main/java -name '*.java' > "$OUT/sources.txt"
"$JAVA_BIN/javac" -source 21 -target 21 -nowarn \
    -classpath "$PLAT" -d "$OUT/classes" @"$OUT/sources.txt"

echo ">> aapt2 compile + link"
rm -rf "$OUT/res" "$OUT/gen"; mkdir -p "$OUT/res" "$OUT/gen"
"$BT/aapt2" compile --dir app/src/main/res -o "$OUT/res.zip"
"$BT/aapt2" link \
    -o "$OUT/unsigned.apk" \
    --manifest app/src/main/AndroidManifest.xml \
    --java "$OUT/gen" \
    -I "$PLAT" \
    --min-sdk-version 33 --target-sdk-version 36 --version-code 1 --version-name 1.0 \
    "$OUT/res.zip"

export PATH="$JAVA_BIN:$PATH"
echo ">> d8"
mkdir -p "$OUT/dex"
"$JAVA_BIN/java" -cp "$BT/lib/d8.jar" com.android.tools.r8.D8 \
    --lib "$PLAT" --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')
python3 - "$OUT/unsigned.apk" "$OUT/dex" <<'PY'
import sys, zipfile, os
apk, dexdir = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(apk, "a", zipfile.ZIP_STORED) as z:
    for name in sorted(os.listdir(dexdir)):
        if name.endswith(".dex"):
            z.write(os.path.join(dexdir, name), name)
PY

echo ">> keystore"
if [ ! -f "$OUT/debug.keystore" ]; then
    "$JAVA_BIN/keytool" -genkeypair -keystore "$OUT/debug.keystore" -storepass android \
        -keypass android -alias andrat -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=Andrat, O=Andrat, C=US" >/dev/null 2>&1
fi

echo ">> zipalign + sign"
"$BT/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
"$BT/apksigner" sign --ks "$OUT/debug.keystore" --ks-pass pass:android \
    --key-pass pass:android --out "$APK_DIR/andrat-tracker.apk" "$OUT/aligned.apk"
"$BT/apksigner" verify --print-certs "$APK_DIR/andrat-tracker.apk" | head -3
echo ">> Done: $APK_DIR/andrat-tracker.apk"
