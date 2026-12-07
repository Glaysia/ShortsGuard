#!/usr/bin/env bash
# SPDX-License-Identifier: AGPL-3.0-or-later
set -euo pipefail
cd "$(dirname "$0")"
mode="${1:---signed}"
if [[ $# -gt 1 || ( "$mode" != --signed && "$mode" != --unsigned ) ]]; then
    printf 'Usage: bash build.sh [--signed|--unsigned]\n' >&2
    exit 2
fi
sdk="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
if [[ -n "$sdk" ]]; then
    ANDROID_JAR="${ANDROID_JAR:-$sdk/platforms/android-35/android.jar}"
    BUILD_TOOLS="${BUILD_TOOLS:-$sdk/build-tools/35.0.1}"
fi
: "${ANDROID_JAR:?Set ANDROID_JAR to Android API 35 android.jar}"
: "${BUILD_TOOLS:?Set BUILD_TOOLS to the Android SDK build-tools directory}"
if [[ -n "${JAVA_HOME:-}" ]]; then
    export PATH="$JAVA_HOME/bin:$PATH"
fi
build=$(mktemp -d /tmp/shortsguard-build-XXXXXX)
trap 'rm -r -- "$build"' EXIT
mkdir -p "$build/classes" "$build/dex" "$build/assets" dist
cp LICENSE "$build/assets/LICENSE"
"$BUILD_TOOLS/aapt2" compile --dir res -o "$build/res.zip"
"$BUILD_TOOLS/aapt2" link -I "$ANDROID_JAR" --manifest AndroidManifest.xml -A "$build/assets" -o "$build/unsigned.apk" "$build/res.zip"
mapfile -t sources < <(find src -name '*.java' | LC_ALL=C sort)
javac -encoding UTF-8 --release 8 -cp "$ANDROID_JAR" -d "$build/classes" "${sources[@]}"
jar cf "$build/classes.jar" -C "$build/classes" .
"$BUILD_TOOLS/d8" --min-api 26 --lib "$ANDROID_JAR" --output "$build/dex" "$build/classes.jar"
(cd "$build/dex" && zip -q "$build/unsigned.apk" classes.dex)
"$BUILD_TOOLS/zipalign" -f 4 "$build/unsigned.apk" "$build/aligned.apk"
if [[ "$mode" == --unsigned ]]; then
    cp "$build/aligned.apk" dist/ShortsGuard-unsigned.apk
    exit 0
fi
key="${SHORTSGUARD_KEYSTORE:-$HOME/.local/share/shortsguard/debug.p12}"
mkdir -p "$(dirname "$key")"
if [[ ! -f "$key" ]]; then
    keytool -genkeypair -keystore "$key" -storepass android -keypass android -alias shortsguard -keyalg RSA -keysize 2048 -validity 3650 -dname 'CN=Shorts Guard Local Debug'
fi
"$BUILD_TOOLS/apksigner" sign --ks "$key" --ks-pass pass:android --out dist/ShortsGuard.apk "$build/aligned.apk"
"$BUILD_TOOLS/apksigner" verify dist/ShortsGuard.apk
