#!/usr/bin/env bash
# Boots one emulator, installs the AerioTV APK, launches it and checks it stays up.
# Usage: emulator-smoke.sh <avd> <launcher-category> <apk> <out-dir>
# The workflow shuts the emulator down afterwards (adb emu kill), pass or fail.
set -euo pipefail

avd="$1"; category="$2"; apk="$3"; out="$4"
pkg="com.aeriotv.android"
mkdir -p "$out"

# An emulator left over from a run that was cancelled would take this one's port.
adb emu kill >/dev/null 2>&1 || true
sleep 3

echo "Booting $avd"
DISPLAY=:99 nohup emulator -avd "$avd" -gpu swiftshader -no-audio -no-boot-anim -no-snapshot-save \
  > "$out/emulator.log" 2>&1 &

timeout 120 adb wait-for-device
booted=""
for _ in $(seq 1 120); do
  booted=$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')
  [ "$booted" = "1" ] && break
  sleep 5
done
if [ "$booted" != "1" ]; then echo "::error::$avd did not finish booting in 10 minutes"; exit 1; fi
# The package manager can lag boot_completed by a few seconds.
for _ in $(seq 1 30); do adb shell pm path android >/dev/null 2>&1 && break; sleep 2; done

# Steadier screenshots and timing.
for s in window_animation_scale transition_animation_scale animator_duration_scale; do
  adb shell settings put global "$s" 0 || true
done
adb shell input keyevent 82 || true  # wakes and unlocks the screen

echo "Installing $(basename "$apk")"
adb install -r -g "$apk"
adb logcat -c

echo "Launching with $category"
adb shell monkey -p "$pkg" -c "android.intent.category.$category" 1 >/dev/null
sleep 30

adb exec-out screencap -p > "$out/launch.png"
adb logcat -d > "$out/logcat.txt"

status=0
if ! adb shell pidof "$pkg" >/dev/null 2>&1; then
  echo "::error::AerioTV is not running 30 s after launch on $avd"
  status=1
fi
if grep -E "FATAL EXCEPTION|ANR in $pkg" -A 25 "$out/logcat.txt" | grep -q "$pkg"; then
  echo "::error::AerioTV crashed or stopped responding on $avd"
  grep -E "FATAL EXCEPTION|ANR in $pkg" -A 25 "$out/logcat.txt" | head -60
  status=1
fi
[ "$status" = "0" ] && echo "AerioTV launched and stayed up on $avd"
exit "$status"
