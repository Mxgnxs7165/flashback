#!/bin/sh
set -eu

api_aar=$(realpath "${1:?Usage: sh build.sh /path/to/api-102.0.0.aar}")
sdk=${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}
if [ -z "$sdk" ]; then
    echo 'Set ANDROID_SDK_ROOT to your Android SDK directory.' >&2
    exit 1
fi
sdk=$(realpath "$sdk")
tools="$sdk/build-tools/36.0.0"
android="$sdk/platforms/android-34-2/android.jar"
if [ ! -f "$android" ]; then
    android="$sdk/platforms/android-34/android.jar"
fi
if [ ! -f "$android" ] || [ ! -x "$tools/aapt2" ]; then
    echo 'Install Android SDK Platform 34 and Build Tools 36.0.0.' >&2
    exit 1
fi

cd "$(dirname "$0")"
stage=$(mktemp -d)
trap 'rm -rf "$stage"' EXIT
mkdir -p "$stage/classes" "$stage/dex" "$stage/tests" "$stage/lib"

printf '%s  %s\n' '423484a6e1807e7a423c4b88fcd8176d104318259d91791877fed88fe91479d0' "$api_aar" | sha256sum -c -
unzip -p "$api_aar" classes.jar > "$stage/lib/api.jar"

javac --release 8 -encoding UTF-8 \
    -cp "$android:$stage/lib/api.jar" -d "$stage/classes" \
    src/local/mint/flashback60/*.java
javac --release 8 -cp "$stage/classes" -d "$stage/tests" tests/TrialPolicyTest.java
java -cp "$stage/classes:$stage/tests" local.mint.flashback60.TrialPolicyTest

"$tools/aapt2" compile --dir res -o "$stage/resources.zip"
"$tools/aapt2" link --manifest AndroidManifest.xml \
    --rename-manifest-package io.github.mxgnxs7165.flashback \
    --rename-resources-package io.github.mxgnxs7165.flashback \
    -I "$android" -o "$stage/unsigned.apk" "$stage/resources.zip"
jar cf "$stage/classes.jar" -C "$stage/classes" .
"$tools/d8" --min-api 33 --lib "$android" --classpath "$stage/lib/api.jar" \
    --output "$stage/dex" "$stage/classes.jar"
(cd "$stage/dex" && zip -q "$stage/unsigned.apk" classes.dex)
(cd module-resources && zip -q "$stage/unsigned.apk" META-INF/xposed/*)
"$tools/zipalign" -f 4 "$stage/unsigned.apk" "$stage/aligned.apk"

mkdir -p build
install -m 644 "$stage/aligned.apk" build/flashback-0.9.5-unsigned.apk
printf '%s\n' 'Built build/flashback-0.9.5-unsigned.apk'
