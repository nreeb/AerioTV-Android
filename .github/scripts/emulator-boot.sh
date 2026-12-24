#!/usr/bin/env bash
# Boots one emulator and waits until the system has settled: boot finished, package
# manager up, animations off, screen unlocked, home screen focused, system dialogs
# closed. Shared by emulator-smoke.sh and media-e2e.sh.
# Usage: emulator-boot.sh <avd> <out-dir> [extra emulator flags...]
#   The emulator log goes to <out-dir>/emulator.log. Every caller passes -wipe-data: the
#   AVDs keep their data between runs, and a phone install left half-done by an earlier
#   run (two uids for the app, its APK unreadable) made the app crash before it started.
# The calling workflow shuts the emulator down afterwards (emulator-cleanup.sh), pass or fail.
set -euo pipefail

avd="$1"; out="$2"; shift 2
mkdir -p "$out"

# An emulator left over from a run that was cancelled would take this one's port.
adb emu kill >/dev/null 2>&1 || true
sleep 3

echo "Booting $avd"
DISPLAY=:99 nohup emulator -avd "$avd" -gpu swiftshader -no-audio -no-boot-anim -no-snapshot-save "$@" \
  > "$out/emulator.log" 2>&1 &
# The shutdown step kills this process if adb emu kill does not stop it.
echo $! > "$RUNNER_TEMP/emulator.pid"

# adb can be left holding the emulator as "offline" even after the system booted; asking it to
# reconnect brings it back.
for _ in 1 2 3; do
  timeout 120 adb wait-for-device && break
  echo "adb sees $avd as $(adb get-state 2>&1 || true); reconnecting"
  adb reconnect offline >/dev/null 2>&1 || true
done
booted=""
for i in $(seq 1 120); do
  # "|| true": adb can go offline for a moment here, and that must not end the wait.
  booted=$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)
  [ "$booted" = "1" ] && break
  [ $((i % 12)) -eq 0 ] && { adb reconnect offline >/dev/null 2>&1 || true; }
  sleep 5
done
if [ "$booted" != "1" ]; then echo "::error::$avd did not finish booting in 10 minutes"; exit 1; fi
# The package manager can lag boot_completed by a few seconds.
for _ in $(seq 1 30); do adb shell pm path android >/dev/null 2>&1 && break; sleep 2; done

# Before anything can stall: a wiped phone image is so busy at first that the system itself stops
# responding, and that dialog then covers whatever runs next (turning it off later does not close it).
adb shell settings put global hide_error_dialogs 1 || true

# Steadier screenshots and timing.
for s in window_animation_scale transition_animation_scale animator_duration_scale; do
  adb shell settings put global "$s" 0 || true
done
# The waits below can outlast the screen timeout; an app launched with the screen off is put to sleep.
adb shell svc power stayon true || true
adb shell settings put system screen_off_timeout 2147483647 || true
adb shell input keyevent KEYCODE_WAKEUP || true
adb shell input keyevent 82 || true  # wakes and unlocks the screen

# With software drawing the system is still busy for a while after boot_completed and can
# show "System UI isn't responding". Wait for the home screen to take focus, then clear
# any system dialog, so what runs next sees the app under test, not the system catching up.
focus() { adb shell dumpsys window 2>/dev/null | grep -m1 mCurrentFocus | tr -d '\r' || true; }
for _ in $(seq 1 60); do
  f=$(focus)
  case "$f" in *null*|"") sleep 3 ;; *"Not Responding"*|*"isn't responding"*) adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS >/dev/null 2>&1; sleep 3 ;; *) break ;; esac
done
sleep 15
adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS >/dev/null 2>&1 || true
