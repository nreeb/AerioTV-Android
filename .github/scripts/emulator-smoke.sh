#!/usr/bin/env bash
# Boots one emulator, installs the AerioTV APK, launches it and checks it stays up.
# Usage: emulator-smoke.sh <avd> <launcher-category> <apk> <out-dir>
# The workflow shuts the emulator down afterwards (adb emu kill), pass or fail.
set -euo pipefail

avd="$1"; category="$2"; apk="$3"; out="$4"
pkg="com.aeriotv.android"
mkdir -p "$out"

bash "$(dirname "$0")/emulator-boot.sh" "$avd" "$out"
focus() { adb shell dumpsys window 2>/dev/null | grep -m1 mCurrentFocus | tr -d '\r'; }

# Start from a fresh install every time, as on first run.
adb uninstall "$pkg" >/dev/null 2>&1 || true
echo "Installing $(basename "$apk")"
adb install -g "$apk"
adb logcat -c

echo "Launching with $category"
adb shell monkey -p "$pkg" -c "android.intent.category.$category" 1 >/dev/null

# Up to 90 s for AerioTV to be the app in front; a system dialog in the way is closed.
front=""
for _ in $(seq 1 30); do
  f=$(focus)
  case "$f" in
    *"$pkg"*) front=1; break ;;
    *"Not Responding"*|*"isn't responding"*) adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS >/dev/null 2>&1 ;;
  esac
  sleep 3
done
sleep 10  # let the first screen finish drawing

adb exec-out screencap -p > "$out/launch.png"
adb logcat -d > "$out/logcat.txt"

status=0
if [ -z "$front" ] || ! focus | grep -q "$pkg"; then
  echo "::error::AerioTV is not the app in front on $avd ($(focus))"
  status=1
fi
if ! adb shell pidof "$pkg" >/dev/null 2>&1; then
  echo "::error::AerioTV is not running after launch on $avd"
  status=1
fi
if grep -E "FATAL EXCEPTION|ANR in $pkg" -A 25 "$out/logcat.txt" | grep -q "$pkg"; then
  echo "::error::AerioTV crashed or stopped responding on $avd"
  grep -E "FATAL EXCEPTION|ANR in $pkg" -A 25 "$out/logcat.txt" | head -60
  status=1
fi
[ "$status" = "0" ] && echo "AerioTV launched and stayed up on $avd"
exit "$status"
