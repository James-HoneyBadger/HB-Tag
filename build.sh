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
mkdir -p build/classes build/dex
"$BT/aapt" package -f -M AndroidManifest.xml -I "$PLATFORM" -F build/unsigned.apk
javac -source 8 -target 8 -bootclasspath "$PLATFORM" -d build/classes $(find src -name '*.java')
"$BT/d8" --min-api 23 --lib "$PLATFORM" --output build/dex $(find build/classes -name '*.class')
(cd build/dex && zip -q -j ../unsigned.apk classes.dex)
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
: "${SIGN_KEY:=$HOME/.android/hb-label-local.jks}"
mkdir -p "$(dirname "$SIGN_KEY")"
if [ ! -f "$SIGN_KEY" ]; then
    keytool -genkeypair -keystore "$SIGN_KEY" -alias hb-label -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=HB Label"
    chmod 600 "$SIGN_KEY"
fi
"$BT/apksigner" sign --ks "$SIGN_KEY" --ks-key-alias hb-label --out build/HB-Label-0.1.0.apk build/aligned.apk
"$BT/apksigner" verify --verbose --min-sdk-version 23 build/HB-Label-0.1.0.apk
