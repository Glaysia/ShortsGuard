#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_JAR:?Set ANDROID_JAR to Android API 35 android.jar}"
: "${BUILD_TOOLS:?Set BUILD_TOOLS to the Android SDK build-tools directory}"
: "${JAVA_HOME:?Set JAVA_HOME to a JDK directory}"
export PATH="$JAVA_HOME/bin:$PATH"
build=$(mktemp -d /tmp/shortsguard-build-XXXXXX)
mkdir -p "$build/classes" "$build/dex" "$build/assets" dist
cp LICENSE "$build/assets/LICENSE"
"$BUILD_TOOLS/aapt2" compile --dir res -o "$build/res.zip"
"$BUILD_TOOLS/aapt2" link -I "$ANDROID_JAR" --manifest AndroidManifest.xml -A "$build/assets" -o "$build/unsigned.apk" "$build/res.zip"
javac --release 8 -cp "$ANDROID_JAR" -d "$build/classes" $(find src -name '*.java')
jar cf "$build/classes.jar" -C "$build/classes" .
"$BUILD_TOOLS/d8" --min-api 26 --lib "$ANDROID_JAR" --output "$build/dex" "$build/classes.jar"
(cd "$build/dex" && zip -q "$build/unsigned.apk" classes.dex)
"$BUILD_TOOLS/zipalign" -f 4 "$build/unsigned.apk" "$build/aligned.apk"
key="${SHORTSGUARD_KEYSTORE:-$HOME/.local/share/shortsguard/debug.p12}"
mkdir -p "$(dirname "$key")"
if [[ ! -f "$key" ]]; then
    keytool -genkeypair -keystore "$key" -storepass android -keypass android -alias shortsguard -keyalg RSA -keysize 2048 -validity 3650 -dname 'CN=Shorts Guard Local Debug'
fi
"$BUILD_TOOLS/apksigner" sign --ks "$key" --ks-pass pass:android --out dist/ShortsGuard.apk "$build/aligned.apk"
"$BUILD_TOOLS/apksigner" verify dist/ShortsGuard.apk
