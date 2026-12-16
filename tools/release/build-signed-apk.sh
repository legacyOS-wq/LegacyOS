#!/usr/bin/env bash
set -euo pipefail

KEYSTORE="${HOME}/legacy-os-signing/legacy-os-upload.jks"
if [[ ! -f "$KEYSTORE" ]]; then
  echo "FAIL: Existing keystore not found at $KEYSTORE" >&2
  exit 1
fi
if ! command -v gradle >/dev/null 2>&1; then
  echo "FAIL: Gradle is not installed in this environment." >&2
  exit 1
fi

read -r -s -p "Keystore password: " STORE_PASSWORD
printf '\n'
read -r -s -p "Key password (press Enter if it is the same): " KEY_PASSWORD
printf '\n'
KEY_PASSWORD="${KEY_PASSWORD:-$STORE_PASSWORD}"

export LEGACY_OS_KEYSTORE="$KEYSTORE"
export LEGACY_OS_STORE_PASSWORD="$STORE_PASSWORD"
export LEGACY_OS_KEY_PASSWORD="$KEY_PASSWORD"
export LEGACY_OS_KEY_ALIAS="legacyos-upload"

echo "Building signed LEGACY OS release APK..."
gradle --no-daemon :app:assembleRelease

APK="app/build/outputs/apk/release/app-release.apk"
if [[ ! -s "$APK" ]]; then
  echo "FAIL: Release APK was not produced." >&2
  exit 1
fi

SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
if [[ -z "$SDK_ROOT" || ! -d "$SDK_ROOT/build-tools" ]]; then
  echo "FAIL: Android SDK build-tools not found; cannot verify the APK signature." >&2
  exit 1
fi

APKSIGNER="$(find "$SDK_ROOT/build-tools" -mindepth 2 -maxdepth 2 -type f -name apksigner -print | sort -V | tail -n 1)"
if [[ -z "$APKSIGNER" ]]; then
  echo "FAIL: apksigner was not found in Android SDK build-tools." >&2
  exit 1
fi

echo "Verifying APK signature..."
"$APKSIGNER" verify --verbose --print-certs "$APK"
echo "Calculating APK checksum..."
sha256sum "$APK"
echo "SUCCESS: Signed APK built and signature verification passed."
echo "APK: $APK"

unset STORE_PASSWORD KEY_PASSWORD LEGACY_OS_STORE_PASSWORD LEGACY_OS_KEY_PASSWORD
