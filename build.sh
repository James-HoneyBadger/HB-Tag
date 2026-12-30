#!/bin/sh
set -eu
cd "$(dirname "$0")"
: "${SDK_ROOT:=${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Library/Android/sdk}}}"
if [ -d "$SDK_ROOT/android-11" ]; then
    BT="$SDK_ROOT/android-11"
    PLATFORM="$SDK_ROOT/android-6.0/android.jar"
else
    BT="$SDK_ROOT/build-tools/30.0.3"
    PLATFORM="$SDK_ROOT/platforms/android-23/android.jar"
fi
WORK=build/v0.2.0
mkdir -p "$WORK/classes" "$WORK/dex"
"$BT/aapt" package -f -M AndroidManifest.xml -I "$PLATFORM" -F "$WORK/unsigned.apk"
javac -source 8 -target 8 -bootclasspath "$PLATFORM" -d "$WORK/classes" $(find src -name '*.java')
"$BT/d8" --min-api 23 --lib "$PLATFORM" --output "$WORK/dex" $(find "$WORK/classes" -name '*.class')
(cd "$WORK/dex" && zip -q -j ../unsigned.apk classes.dex)
"$BT/zipalign" -f 4 "$WORK/unsigned.apk" "$WORK/aligned.apk"
: "${SIGN_KEY:=$HOME/.android/hb-label-local.jks}"
mkdir -p "$(dirname "$SIGN_KEY")"
if [ ! -f "$SIGN_KEY" ]; then
    keytool -genkeypair -keystore "$SIGN_KEY" -alias hb-label -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=HB Label"
    chmod 600 "$SIGN_KEY"
fi
set --
if [ -n "${HB_LABEL_SIGN_PASSWORD:-}" ]; then
    set -- --ks-pass env:HB_LABEL_SIGN_PASSWORD
    if [ -n "${HB_LABEL_KEY_PASSWORD:-}" ]; then
        set -- "$@" --key-pass env:HB_LABEL_KEY_PASSWORD
    fi
fi
"$BT/apksigner" sign "$@" --ks "$SIGN_KEY" --ks-key-alias hb-label --out build/HB-Label-0.2.0.apk "$WORK/aligned.apk"
"$BT/apksigner" verify --verbose --min-sdk-version 23 build/HB-Label-0.2.0.apk
