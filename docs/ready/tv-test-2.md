# TV test 2: start-up time, remote focus, very large library

**Results, 2026-12-24:** `tv-test-2/` on the `ledger-evidence` branch. Part 1 showed no gain. Part 2 did. Part 3 is still to
be run. Part 2 as written below is wrong: Back opens the mini player, so press OK and let the controls hide by themselves.

For the session that has the TV. Bugs 7, 8 and 3 in `docs/upstream-ledger.md`. These three depend on how slow a real
TV is. Bugs 5, 10 and 11 were shown on the CI emulator and do not need it.

## Safety
- Only the test app `com.aeriotv.android.ledger` ("AerioTV Test"). Never install, clear or stop `com.aeriotv.android`.
- No reboot, no clock change, no system setting change. The two servers below are made up; no real address is used.
- Stop when someone wants the TV. A test cut short is reported as cut short.

## Get ready
Builds: https://github.com/nreeb/AerioTV-Android/actions/runs/51716624893, artifacts `tv-parent-main`,
`tv-launch-main-thread`, `tv-focus-before`, `tv-focus-after`, `tv-library-scan`, and `tv-key-and-video` for `clip.h264`.
All are signed with the same throwaway key, so they install over each other and keep the playlist. Kept 7 days.
They are minified and signed like a release, from parent commit 75b8ca52.

On the laptop, in a checkout of `claude/practical-carson-lkcpeg`:
```
python3 .github/ledger/live.py 8092 clip.h264 &
python3 .github/ledger/disp.py 8094 2 0 20 channels=7800 &
adb reverse tcp:8092 tcp:8092; adb reverse tcp:8094 tcp:8094
```
Install `tv-parent-main`, add a Dispatcharr playlist by hand: address `http://127.0.0.1:8094`, API key `testkey`.
Wait until the guide shows and has been still for two minutes. Note the TV's model and Android version.
After every install run `adb shell cmd package compile -m speed -f com.aeriotv.android.ledger`, open the app once and
wait a minute; that start does not count.

## 1. Start-up time (bug 7), about 25 minutes
Order: parent-main, launch-main-thread, parent-main, launch-main-thread. Five starts each time, so 10 per build:
```
adb shell am force-stop com.aeriotv.android.ledger; sleep 5; adb logcat -c
adb shell am start -W -n com.aeriotv.android.ledger/com.aeriotv.android.MainActivity   # keep TotalTime
sleep 45; adb logcat -d | grep -E "\[LAUNCH\]|\[STARTUP\]|Skipped .* frames"
```
Report for every start: TotalTime, the `[LAUNCH]` line and the skipped frames. No start is left out; a crash is counted.

## 2. Remote focus (bug 8), about 10 minutes
Order: focus-before, focus-after, focus-before, focus-after. Play Channel 5, wait 20 s, then ten times: OK, 2 s, Back, 2 s.
```
adb logcat -c   # before the ten rounds
adb logcat -d -s LedgerFocus
```
Report every "controls after N ms" and "picture after N ms". These two builds only add that log line.

## 3. Very large library (bug 3), about 40 minutes, last because it is the longest
Stop `disp.py` and start it as `disp.py 8094 12 0 11100` (133,200 made-up movies). Clear the data of the test app only,
install `tv-parent-main`, add the playlist again and wait until Movies shows about 133,200 titles.
On Movies: choose All, wait 1 second, choose Group 03, and time until Group 03's movies show. Ten times, going back to
Group 05 and waiting for it in between. Then Group 03 without All first, ten times. Then the same with
`tv-library-scan` installed over it. Film the screen or take a screenshot every half second; say which.

## Afterwards
Uninstall only `com.aeriotv.android.ledger` and run `adb reverse --remove tcp:8092; adb reverse --remove tcp:8094`.
Push the results to the `ledger-evidence` branch and tell the fork owner. Send the raw numbers, not only averages, and anything that went differently from these steps.
