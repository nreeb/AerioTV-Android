#!/usr/bin/env bash
# Boots one emulator, installs the AerioTV APK, launches it and checks it stays up.
# Usage: emulator-smoke.sh <avd> <launcher-category> <apk> <out-dir>
# The workflow shuts the emulator down afterwards (adb emu kill), pass or fail.
set -euo pipefail

avd="$1"; category="$2"; apk="$3"; out="$4"
pkg="com.aeriotv.android"
mkdir -p "$out"

# Clean data every time: an install left by an earlier run gave AerioTV two uids, and it crashed
# before any of its own code ran.
bash "$(dirname "$0")/emulator-boot.sh" "$avd" "$out" -wipe-data

# What Android has in front. Not mCurrentFocus: on this runner it can stay on the home screen, or
# null, for minutes while AerioTV is on screen. awk reads to the end, so adb gets no broken pipe.
resumed() { adb shell dumpsys activity activities 2>/dev/null | awk '/topResumedActivity=/ && !n++' | tr -d '\r'; }
drawn() { adb logcat -d -s ActivityTaskManager:I 2>/dev/null | awk -v p="Displayed $pkg/" 'index($0, p) {f=1} END {exit !f}'; }

# On a freshly wiped Play image, Play Protect checks every adb install and can time out.
adb shell settings put global verifier_verify_adb_installs 0 || true
adb shell settings put global package_verifier_enable 0 || true
echo "Installing $(basename "$apk")"
for attempt in 1 2 3; do
  adb install -g "$apk" && break
  [ "$attempt" = 3 ] && { echo "::error::Could not install the APK on $avd"; exit 1; }
  sleep 10
done
# A debug build runs interpreted and a wiped image is busy for minutes: compile the app and let the
# system quieten down, so a slow start is not taken for an app that stopped responding.
adb shell cmd package compile -m speed -f "$pkg" || true
for i in $(seq 1 18); do
  busy=$(adb shell dumpsys cpuinfo 2>/dev/null | awk '/TOTAL/ && !n++ {print int($1)}' || true)
  echo "System CPU ${busy:-?}% (check $i)"
  [ -n "$busy" ] && [ "$busy" -lt 50 ] && break
  sleep 10
done
adb logcat -c

echo "Launching with $category"
adb shell monkey -p "$pkg" -c "android.intent.category.$category" 1 >/dev/null

# Up to 2 minutes for AerioTV to be the app in front with its first screen drawn.
front=""
for _ in $(seq 1 40); do
  case "$(resumed)" in *"$pkg/"*) if drawn; then front=1; break; fi ;; esac
  sleep 3
done
sleep 10  # let the first screen finish drawing

adb exec-out screencap -p > "$out/launch.png"
adb logcat -d > "$out/logcat.txt"

status=0
now=$(resumed || true)
if [ -z "$front" ] || [[ "$now" != *"$pkg/"* ]]; then
  echo "::error::AerioTV is not in front with its first screen drawn on $avd ($now)"
  drawn && echo "Its first screen was drawn" || echo "Its first screen was never drawn"
  adb shell dumpsys power 2>/dev/null | awk '/mWakefulness=/ && !n++' || true
  adb shell dumpsys window displays > "$out/window-displays.txt" 2>/dev/null || true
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
