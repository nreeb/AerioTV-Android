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
# The shutdown step kills this process if adb emu kill does not stop it.
echo $! > "$RUNNER_TEMP/emulator.pid"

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
# Keep the screen on for the whole test. The waits below can outlast the screen timeout on a
# slow software-drawn emulator; with the screen asleep the launch is put to sleep too and
# dumpsys reports mCurrentFocus=null, so the check fails although AerioTV drew its first screen.
adb shell svc power stayon true || true
adb shell settings put system screen_off_timeout 2147483647 || true

# With software drawing the system is still busy for a while after boot_completed and can
# show "System UI isn't responding". Wait for the home screen to take focus, then clear
# any system dialog, so the check below sees AerioTV and not the system catching up.
focus() { adb shell dumpsys window 2>/dev/null | grep -m1 mCurrentFocus | tr -d '\r'; }
for _ in $(seq 1 60); do
  f=$(focus)
  case "$f" in *null*|"") sleep 3 ;; *"Not Responding"*|*"isn't responding"*) adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS >/dev/null 2>&1; sleep 3 ;; *) break ;; esac
done
sleep 15
adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS >/dev/null 2>&1 || true

# Start from a fresh install every time, as on first run.
adb uninstall "$pkg" >/dev/null 2>&1 || true
echo "Installing $(basename "$apk")"
adb install -g "$apk"
adb logcat -c

# Wake and unlock again right before the launch, in case the screen went off anyway.
adb shell input keyevent KEYCODE_WAKEUP || true
adb shell wm dismiss-keyguard || true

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
  # Says whether the screen was asleep, the cause this check has failed on before.
  adb shell dumpsys power 2>/dev/null | grep -m1 mWakefulness= | tr -d '\r' || true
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
