#!/usr/bin/env bash
# Shuts the emulator down after a check, pass or fail, so the next one starts on a
# free runner: adb emu kill first, then the process itself if it is still there.
# Also drops this job's APK and output folders (already uploaded as artifacts).
set -u

adb emu kill >/dev/null 2>&1 || true
for _ in $(seq 1 30); do
  adb devices | grep -q '^emulator-' || break
  sleep 2
done

pidfile="${RUNNER_TEMP:-/tmp}/emulator.pid"
if [ -f "$pidfile" ]; then
  pid=$(cat "$pidfile")
  if kill -0 "$pid" 2>/dev/null; then
    echo "Emulator $pid still running after adb emu kill; stopping it"
    kill "$pid" 2>/dev/null || true
    sleep 5
    kill -9 "$pid" 2>/dev/null || true
  fi
  rm -f "$pidfile"
fi

if adb devices | grep -q '^emulator-'; then
  echo "::warning::An emulator is still attached after cleanup"
else
  echo "Emulator stopped"
fi
rm -rf apk
