#!/usr/bin/env bash
# The same checks as on the emulator, on a real TV, with a test app beside the one people use.
# Usage: ANDROID_SERIAL=<the TV> TV_MODEL=<part of its model name> real-tv.sh <builds-dir> <out-dir> <item>...
#   builds-dir: every artifact of one run of "Ledger TV builds", each in its own folder or not
#   item: a name out of `items` below, with LABELS=before or LABELS=after to run one build only
# On Windows run it from Git Bash, with PYTHON=python if there is no python3, and adb in the path.
# It never touches com.aeriotv.android, the clock, Wi-Fi or a system setting, and takes the test app off at the end.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"; builds="$1"; out="$2"; shift 2
export LEDGER_PACKAGE=com.aeriotv.android.ledger PYTHONUTF8=1 PYTHON="${PYTHON:-python3}"
own=com.aeriotv.android
: "${ANDROID_SERIAL:?say which TV}" "${TV_MODEL:?say what model the TV must be, so that no other one is used}"; export ANDROID_SERIAL
model="$(adb shell getprop ro.product.model | tr -d '\r')"
case "$model" in *"$TV_MODEL"*) ;; *) echo "This is a $model, not a $TV_MODEL. Nothing was done."; exit 1 ;; esac
own_app() { adb shell dumpsys package "$own" | tr -d '\r' | grep -m2 -E 'versionName|lastUpdateTime' || true; }
was="$(own_app)"
tidy() {
  adb uninstall "$LEDGER_PACKAGE" >/dev/null 2>&1 || true
  MSYS_NO_PATHCONV=1 adb shell rm -f /data/local/tmp/now.jar /data/local/tmp/keys.jar /sdcard/u.xml || true
  adb reverse --remove tcp:8092 2>/dev/null || true; adb reverse --remove tcp:8094 2>/dev/null || true
  if [ "$(own_app)" = "$was" ]; then echo "The owner's app is as it was: $was"; else echo "THE OWNER'S APP CHANGED. Before: $was Now: $(own_app)"; fi
}
trap tidy EXIT
file() { find "$builds" -name "$1" -type f | head -1; }
failed=""
for item in "$@"; do
  case "$item" in blackout|season|search|similar|history) labels=after ;; *) labels="before after" ;; esac   # features the parent has nothing to show for
  dir="$out/$item"; apks="$out/.apks"; rm -rf "$apks"; mkdir -p "$dir" "$apks"
  for f in clip.h264 joined.h264 sound.ts movie.mp4 episode.mp4 now.jar; do cp "$(file "$f")" "$apks/"; done
  # These read the app's own files, which only the "db" builds allow.
  case "$item" in logos|save|history|watchnext|remap|art) main=parent-main-db ;; *) main=parent-main ;; esac
  cp "$(file "$main.apk")" "$apks/before-$item.apk"; cp "$(file "tv-$item.apk")" "$apks/after-$item.apk"
  echo "== $item on $model, $(date '+%Y-%m-%d %H:%M')"
  LABELS="${LABELS:-$labels}" bash "$here/run.sh" "$item" real "$apks" "$dir" || { failed="$failed $item"; echo "== $item did not finish"; }
done
rm -rf "$out/.apks"; echo "Not finished:${failed:- none}"
