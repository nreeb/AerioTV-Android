# Bursty streams on a Chromecast HD (parent issue 240), 2026-12-24

Parent main 75b8ca52 against the same plus aa0607b2 (`ready/bursty-feed-rate`), builds from run 51657498917, Android 14, made-up feeds over adb reverse. One play per channel and build, so these are single runs. Output of `feeds.py` as is: `feeds.txt`.

| Feed | Build | Freezes | Standing still | Holds | Holds skipped as too slow | First frame |
|---|---|---|---|---|---|---|
| Channel 2, silences, 600 s | parent | 1 | 9 s | 1 | 0 | 1197 ms |
| Channel 2, silences, 600 s | fix | 3 | 16 s | 3 | 0 | 3683 ms |
| Channel 3, silences, 600 s | parent | 4 | 11 s | 0 | 4 | 1097 ms |
| Channel 3, silences, 600 s | fix | 1 | 9 s | 1 | 0 | 1865 ms |
| Channel 4, truly too slow, 180 s | parent | 22 | 50 s | 1 | 21 | 1133 ms |
| Channel 4, truly too slow, 180 s | fix | 21 | 53 s | 1 | 20 | 1924 ms |

## What it shows
- The fault is real on this TV: on Channel 3 the parent build measured the feed at 0.87, 0.81, 0.73 and 0.62 and skipped its hold all four times. The fix skipped none.
- A feed that truly is too slow is still skipped with the fix.
- Less time standing still is NOT shown. Channels 2 and 3 together: 20 s on the parent build, 25 s with the fix. Channel 3 froze less often (4 to 1) for about the same total; Channel 2 was worse.
- On Channel 2 the parent build did not show the fault: it measured 0.90, right at the limit, and held.

## Limits
- Order effect: `install -r` kept the start buffers the parent build had learned. The fix build started Channel 2 at 4845 ms and Channel 4 at 2144 ms, the parent build at 1200 ms. Only Channel 3 started equal (nothing learned). A fair repeat needs cleared test app data before each play and several runs, with the order swapped.
- The slower first frame on Channels 2 and 4 with the fix comes with that larger start buffer; do not read it as a cost of the fix.
- Every screenshot has a large black block whose shape changes from shot to shot. Cause unknown (screen capture or decoder); nobody watched the TV to tell. Do not use them as evidence of picture quality. The timings come from the app log.
- The screenshots at 185 s were taken during a 10 s silence, but no freeze was logged in either build at that time.

## Differences from the request
- The log was streamed to a file for the test app's process only; the TV's log buffer was not resized or cleared.
- Lines about the network state, and the TV's local address, were removed from the logs.
- Nothing was retried. The test app was uninstalled afterwards.
