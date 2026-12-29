#!/usr/bin/env bash
# update-check.sh <sdk> <apks> <out>: an in-app update seen from outside, on GitHub's own machine.
# The app is left as the updater leaves it (its "update pending" note is written), then replaced with adb. The same steps with
# the parent's build and with the change. With files in <apks>/profile also: does Android compile the app from its .dm file?
set -u
sdk=$1; apks=$2; out=$3; PKG=com.aeriotv.android; mkdir -p "$out"; sdkdir=${ANDROID_HOME:-$ANDROID_SDK_ROOT}
export PATH="$sdkdir/platform-tools:$sdkdir/emulator:$sdkdir/cmdline-tools/latest/bin:$PATH"
img="system-images;android-$sdk;google_apis;x86_64"
export ANDROID_AVD_HOME="$HOME/.android/avd"; mkdir -p "$ANDROID_AVD_HOME"   # both tools must look in the same folder
yes | sdkmanager --install "$img" emulator platform-tools > /dev/null 2>&1
echo no | avdmanager create avd -f -n t -k "$img" > "$out/avd.log" 2>&1; avdmanager list avd -c
emulator -avd t -no-window -no-audio -no-boot-anim -no-snapshot -gpu swiftshader_indirect -memory 3072 > "$out/emulator.log" 2>&1 &
timeout 180 adb wait-for-device || { echo "the emulator did not start"; cat "$out/emulator.log"; exit 1; }
for _ in $(seq 1 150); do [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = 1 ] && break; sleep 2; done
[ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = 1 ] || { echo "the emulator did not boot"; tail -20 "$out/emulator.log"; exit 1; }
sleep 20; adb shell settings put global verifier_verify_adb_installs 0; adb shell settings put global package_verifier_enable 0
say() { echo "$*" | tee -a "$out/result.txt"; }
say "Android $(adb shell getprop ro.build.version.release | tr -d '\r') (API $(adb shell getprop ro.build.version.sdk | tr -d '\r')), emulator on GitHub's machine"
front() { adb shell dumpsys activity activities | grep -E "mResumedActivity|topResumedActivity|ResumedActivity" | grep -c "$PKG/"; }
# One entry of the settings file: "update_pending" with a text in it. Added to the end, which is valid for this format.
python3 - > pending.bin <<'P'
import sys
k=b'update_pending'; v=b'{"versionName":"1","versionCode":1,"apkPath":"/none"}'
val=b'\x2a'+bytes([len(v)])+v; e=b'\x0a'+bytes([len(k)])+k+b'\x12'+bytes([len(val)])+val
sys.stdout.buffer.write(b'\x0a'+bytes([len(e)])+e)
P
for label in before after; do for own in updater adb; do
  adb uninstall $PKG > /dev/null 2>&1; adb install "$apks/$label.apk" > /dev/null || { say "$label: did not install"; continue; }
  [ "$own" = updater ] && [ "${GRANT:-0}" = 1 ] && adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS
  # Without the permission: as if "Don't allow" was chosen. Otherwise Android's question stays in front and the app is never started again.
  [ "$sdk" -ge 33 ] && [ "${GRANT:-0}" = 0 ] && adb shell pm set-permission-flags $PKG android.permission.POST_NOTIFICATIONS user-set user-fixed
  adb shell am start -W -n $PKG/.MainActivity > /dev/null; sleep 25; adb shell am force-stop $PKG; sleep 2
  if [ "$own" = updater ]; then
    adb push pending.bin /data/local/tmp/p > /dev/null; adb shell chmod 644 /data/local/tmp/p
    adb shell "run-as $PKG sh -c 'cat /data/local/tmp/p >> files/datastore/aerio_prefs.preferences_pb'"
  fi
  adb shell am start -W -n $PKG/.MainActivity > /dev/null; sleep 8   # it is on screen when Android replaces it, as in a real update
  if [ "$own" = updater ]; then adb push pending.bin /data/local/tmp/p > /dev/null; fi
  adb logcat -c; adb install -r "$apks/$label.apk" > /dev/null
  for i in 1 2 3 4 5 6; do adb exec-out screencap -p > "$out/$sdk-$label-$own-$i.png"; sleep 1; done; sleep 10
  adb logcat -d > "$out/$sdk-$label-$own.log"
  say "$label, replaced by the $own: app on screen again: $(front); said or opened: $(grep -c 'PackageReplaced: update finished' "$out/$sdk-$label-$own.log"); toast refused by Android: $(grep -ciE "Suppressing toast.*$PKG" "$out/$sdk-$label-$own.log")"
  grep -hE "PackageReplaced|Suppressing toast" "$out/$sdk-$label-$own.log" | head -3 | tee -a "$out/result.txt"
done; done
if [ -d "$apks/profile" ]; then for dm in none 0 1; do
  adb uninstall $PKG > /dev/null 2>&1; rm -rf i; mkdir i; cp "$apks/profile/app.apk" i/app.apk; [ $dm = none ] || cp "$apks/profile/$dm.dm" i/app.dm
  adb logcat -c; t=$(date +%s%N); r=$(adb install-multiple i/app.* 2>&1 | tail -1); ms=$((($(date +%s%N) - t) / 1000000))
  say "install profile $dm: $r, $ms ms, $(adb shell dumpsys package dexopt | tr -d '\r' | grep -A3 "\[$PKG\]" | grep -oE '\[status=.*' | head -1)"; adb logcat -d > "$out/$sdk-dm-$dm.log"
done; fi
adb emu kill
