#!/usr/bin/env bash
set -euo pipefail
if ! command -v java >/dev/null 2>&1; then echo 'ERROR: JDK 17+ is required.' >&2; exit 2; fi
if ! command -v gradle >/dev/null 2>&1; then echo 'ERROR: Gradle 8.9 is required (or open this project in Android Studio). ' >&2; exit 2; fi
java -version 2>&1 | head -n 1
gradle --version | head -n 8
gradle --no-daemon :app:assembleDebug
APK='app/build/outputs/apk/debug/app-debug.apk'
test -s "$APK"
printf 'APK created: %s/%s\n' "$PWD" "$APK"
