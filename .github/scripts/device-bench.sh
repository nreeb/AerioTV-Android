#!/usr/bin/env bash
# Device benchmarks on one emulator (docs/Performance.md, "Device benchmarks"): boots the AVD with
# clean data, installs the app's benchmark build and the benchmark APK (which runs its own fake
# servers on the emulator, so no adb reverse and no host servers), runs AerioBenchmarks and pulls
# the Macrobenchmark JSON into <out>/results.
# Usage: device-bench.sh <avd> <app-apk> <bench-apk> <out-dir> [iterations]
# The workflow shuts the emulator down afterwards (emulator-cleanup.sh), pass or fail.
set -euo pipefail

avd="$1"; app_apk="$2"; bench_apk="$3"; out="$4"; iterations="${5:-5}"
pkg="com.aeriotv.android"; bench="com.aeriotv.android.benchmark"
here="$(cd "$(dirname "$0")" && pwd)"
mkdir -p "$out/results"

bash "$here/emulator-boot.sh" "$avd" "$out" -wipe-data

adb shell settings put global verifier_verify_adb_installs 0 || true
adb shell settings put global package_verifier_enable 0 || true
install() {
  for attempt in 1 2 3; do
    adb install -r -g "$1" && return 0
    echo "Install of $(basename "$1") failed (attempt $attempt); retrying"
    sleep 10
  done
  return 1
}
install "$app_apk"
install "$bench_apk"
adb shell settings put global hide_error_dialogs 1 || true
# A wiped image is busy for minutes (Play services setup); timing then would measure that.
for i in $(seq 1 30); do
  busy=$(adb shell dumpsys cpuinfo 2>/dev/null | grep -m1 'TOTAL' | awk '{print int($1)}')
  echo "System CPU ${busy:-?}% (check $i)"
  [ -n "$busy" ] && [ "$busy" -lt 30 ] && break
  sleep 10
done
# A dialog left from the busy first minutes would cover the app: say Wait to it.
for _ in 1 2 3; do
  adb shell dumpsys window 2>/dev/null | grep -m1 mCurrentFocus | grep -q "Not Responding" || break
  echo "A system dialog is up; dismissing it"
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
  read -r x1 y1 x2 y2 <<<"$(adb shell cat /sdcard/ui.xml 2>/dev/null | grep -o 'text="Wait"[^>]*' | grep -o 'bounds="[^"]*"' | tr -c '0-9\n' ' ' || true)" || true
  [ -n "${y2:-}" ] && adb shell input tap $(((x1 + x2) / 2)) $(((y1 + y2) / 2)) || true
  sleep 5
done
adb logcat -c

echo "Running device benchmarks on $avd ($iterations iterations each)"
set +e
timeout 5400 adb shell am instrument -w -r \
  -e class "$bench.AerioBenchmarks" -e aerio.iterations "$iterations" \
  -e androidx.benchmark.suppressErrors EMULATOR,LOW-BATTERY \
  "$bench/androidx.test.runner.AndroidJUnitRunner" | tee "$out/instrument.txt"
set -e
adb pull "/sdcard/Android/media/$bench" "$out/results" >/dev/null 2>&1 || echo "No benchmark output to pull"
adb pull "/sdcard/Android/data/$bench/files/failures" "$out/failures" >/dev/null 2>&1 || true
adb logcat -d > "$out/logcat.txt" || true
grep -q "INSTRUMENTATION_CODE: -1" "$out/instrument.txt" && ! grep -q "FAILURES!!!" "$out/instrument.txt"
