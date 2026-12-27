#!/usr/bin/env bash
# One ledger item on one emulator: starts its made-up server, boots the emulator, runs the same steps on
# the parent's build and on the build with the fix. The workflow shuts the emulator down afterwards.
# Usage: run.sh <refresh|library|startup|scan> <avd> <apk-dir> <out-dir>
set -euo pipefail
item="$1"; avd="$2"; apks="$3"; out="$4"
here="$(cd "$(dirname "$0")" && pwd)"; mkdir -p "$out"
if [ "$item" = scan ] || [ "$item" = startup ]; then python3 "$here/disp.py" 8094 12 0 300 > "$out/server.log" 2>&1 &
elif [ "$item" = nameless ]; then python3 "$here/disp.py" 8094 2 0 20 filler channels=20 guided=4 > "$out/server.log" 2>&1 &
elif [ "$item" = cold ]; then python3 "$here/disp.py" 8094 2 0 20 channels=7800 > "$out/server.log" 2>&1 &
elif [ "$item" = filler ]; then python3 "$here/disp.py" 8094 2 0 20 filler > "$out/server.log" 2>&1 &
elif [ "$item" = history ]; then python3 "$here/disp.py" 8094 2 0 20 filler channels=200 guided=200 history=14 > "$out/server.log" 2>&1 &
elif [ "$item" = startover ]; then
  python3 "$here/live.py" 8092 "$apks/clip.h264" > "$out/live.log" 2>&1 & live=$!
  python3 "$here/disp.py" 8094 2 0 20 filler channels=20 guided=20 history=3 > "$out/server.log" 2>&1 &
elif [ "$item" = buttons ]; then python3 "$here/disp.py" 8094 2 0 20 "versions=$apks/movie.mp4" > "$out/server.log" 2>&1 &
elif [ "$item" = hints ] || [ "$item" = infobar ] || [ "$item" = stale ]; then
  python3 "$here/live.py" 8092 "$apks/clip.h264" > "$out/live.log" 2>&1 & live=$!
  python3 "$here/disp.py" 8094 2 0 20 > "$out/server.log" 2>&1 &
elif [ "$item" = blackout ]; then
  python3 "$here/live.py" 8092 "$apks/clip.h264" > "$out/live.log" 2>&1 & live=$!
  python3 "$here/disp.py" 8094 2 0 20 viewer feeds > "$out/server.log" 2>&1 &
elif [ "$item" = status ]; then
  python3 "$here/live.py" 8092 "$apks/clip.h264" > "$out/live.log" 2>&1 & live=$!
  python3 "$here/disp.py" 8094 2 0 20 viewer > "$out/server.log" 2>&1 &
elif [ "$item" = search ] || [ "$item" = recommend ] || [ "$item" = choices ]; then python3 "$here/disp.py" 8094 2 0 20 > "$out/server.log" 2>&1 &
elif [ "$item" = season ] || [ "$item" = place ] || [ "$item" = rows ] || [ "$item" = reopen ]; then python3 "$here/disp.py" 8094 2 0 20 shows > "$out/server.log" 2>&1 &
elif [ "$item" = watchnext ]; then python3 "$here/disp.py" 8094 2 0 20 shows "versions=$apks/episode.mp4" > "$out/server.log" 2>&1 &
elif [ "$item" = groups ] || [ "$item" = order ]; then python3 "$here/live.py" 8092 "$apks/clip.h264" groups > "$out/server.log" 2>&1 &
elif [ "$item" = banner ] || [ "$item" = listrow ]; then python3 "$here/live.py" 8092 "$apks/clip.h264" gaps > "$out/server.log" 2>&1 &
elif [ "$item" = nopicture ] || [ "$item" = stuck ]; then python3 "$here/live.py" 8092 "$apks/clip.h264" "sound=$apks/sound.ts" > "$out/server.log" 2>&1 &
elif [ "$item" = digits ]; then python3 "$here/live.py" 8092 "$apks/clip.h264" numbers > "$out/server.log" 2>&1 &
elif [ "$item" != library ]; then python3 "$here/live.py" 8092 "$apks/clip.h264" > "$out/server.log" 2>&1 &
else python3 "$here/disp.py" 8094 12 2 300 > "$out/server.log" 2>&1 & fi
# The reader for what is on screen only for a moment, in the checks that need it.
case "$item" in blackout|stale|nopicture|stuck|infobar) export LEDGER_READER="$apks/now.jar" ;; esac
# Keys held as a hand holds them.
case "$item" in groups|order) export LEDGER_KEYS="$apks/now.jar" ;; esac
server=$!; trap 'kill $server ${live:-} 2>/dev/null || true' EXIT
bash "$here/../scripts/emulator-boot.sh" "$avd" "$out" -wipe-data
adb shell settings put global verifier_verify_adb_installs 0 || true
adb shell settings put global package_verifier_enable 0 || true
if [ "$item" = scan ]; then python3 "$here/drive.py" scan all "$apks" "$out"; exit; fi
if [ "$item" = bursty ]; then python3 "$here/drive.py" bursty both "$apks" "$out"; exit; fi
if [ "$item" = learn ]; then python3 "$here/drive.py" learn both "$apks" "$out"; exit; fi
if [ "$item" = filler ]; then python3 "$here/drive.py" filler both "$apks" "$out"; exit; fi
if [ "$item" = cold ]; then python3 "$here/drive.py" cold both "$apks" "$out"; exit; fi
if [ "$item" = startup ]; then python3 "$here/drive.py" startup both "$apks" "$out"; exit; fi
# LABELS=after repeats one build only, when the other has its result.
# A failed "before" has nothing to compare with, so the "after" is not run.
for label in ${LABELS:-before after}; do python3 "$here/drive.py" "$item" "$label" "$apks/$label-$item.apk" "$out"; done
