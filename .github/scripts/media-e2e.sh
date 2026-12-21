#!/usr/bin/env bash
# Media server end-to-end run on one emulator: starts the fake Plex, Emby, Jellyfin,
# Seerr and Xtream playlist servers, boots the AVD, points the emulator's localhost ports at the fakes
# with adb reverse (not 10.0.2.2, which damages large transfers here), installs the
# debug APK and its androidTest APK, runs the instrumented tests and collects the
# results, per-step screenshots and UI dumps, logcat and the fakes' request log.
# Usage: media-e2e.sh <avd> <app-apk> <test-apk> <out-dir>
# The workflow shuts the emulator down afterwards (emulator-cleanup.sh), pass or fail.
set -euo pipefail

avd="$1"; app_apk="$2"; test_apk="$3"; out="$4"
pkg="com.aeriotv.android"
here="$(cd "$(dirname "$0")" && pwd)"
fakes="$here/../media-e2e"
ports="18091 18092 18093 18094 18095 18096"
mkdir -p "$out"

# Fakes first: they need no emulator, and a port in use fails fast.
python3 "$fakes/fake_media.py" --plextv 18091 --pms 18092 --seerr 18093 --xtream 18094 --emby 18095 --jellyfin 18096 \
  > "$out/fake-servers.log" 2>&1 &
echo $! > "$RUNNER_TEMP/fake-media.pid"
for _ in $(seq 1 20); do curl -fs http://127.0.0.1:18093/_log >/dev/null 2>&1 && break; sleep 1; done
curl -fs http://127.0.0.1:18093/_log >/dev/null || { echo "::error::Fake servers did not start"; cat "$out/fake-servers.log"; exit 1; }

# A clean data partition every time, so nothing an earlier run left behind gets in the way.
bash "$here/emulator-boot.sh" "$avd" "$out" -wipe-data

for p in $ports; do adb reverse "tcp:$p" "tcp:$p"; done
adb reverse --list

adb uninstall "$pkg" >/dev/null 2>&1 || true
adb uninstall "$pkg.test" >/dev/null 2>&1 || true
# On a freshly wiped Play image, Play Protect checks every adb install and can time out.
adb shell settings put global verifier_verify_adb_installs 0 || true
adb shell settings put global package_verifier_enable 0 || true
install() {
  for attempt in 1 2 3; do
    adb install -g "$1" && return 0
    echo "Install of $(basename "$1") failed (attempt $attempt); retrying"
    sleep 10
  done
  return 1
}
echo "Installing $(basename "$app_apk") and $(basename "$test_apk")"
install "$app_apk"
install "$test_apk"
# A debug build runs interpreted, and on this runner the phone image is busy for minutes after
# a wipe (Play services set up); the app's main thread then stalls long enough for an ANR kill.
# Compile the app ahead of time and wait for the system to quieten down first.
echo "Runner: $(nproc) CPUs, $(free -m | awk '/Mem:/ {print $2 " MB RAM, " $7 " MB free"}')"
adb shell cmd package compile -m speed -f "$pkg" || true
# "Process system isn't responding" dialogs from the busy image would cover the app.
adb shell settings put global hide_error_dialogs 1 || true
for i in $(seq 1 18); do
  busy=$(adb shell dumpsys cpuinfo 2>/dev/null | grep -m1 'TOTAL' | awk '{print int($1)}')
  echo "System CPU ${busy:-?}% (check $i)"
  [ -n "$busy" ] && [ "$busy" -lt 50 ] && break
  sleep 10
done
adb logcat -c

echo "Running instrumented tests on $avd"
set +e
timeout 1800 adb shell am instrument -w -r \
  -e debug false \
  "$pkg.test/androidx.test.runner.AndroidJUnitRunner" | tee "$out/instrument.txt"
set -e

# Screens and UI dumps the tests wrote, then the logs.
adb pull "/sdcard/Android/data/$pkg/files/e2e" "$out/steps" >/dev/null 2>&1 || echo "No step captures to pull"
adb logcat -d > "$out/logcat.txt" || true
curl -fs http://127.0.0.1:18093/_log > "$out/fake-requests.json" || true

python3 "$here/instrument-summary.py" "$out/instrument.txt" "$avd" "$out/junit.xml"
