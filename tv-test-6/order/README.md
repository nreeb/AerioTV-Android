# order (issue 273): which channel All Channels starts with

Real Chromecast HD, Android 14, 2026-12-29, 08:59 to 09:26 US Mountain. Builds from run 52180945414, scripts of `aa783c30` with
the change below. **It ran over Tailscale**: ping about 200 ms, no drop. No video in this item.

Sports (channels 9 to 16) is moved above News (1 to 8) in Manual order, then the app is started three times.

| All Channels, scrolled to its top | Parent | With the fix |
|---|---|---|
| Before the move | Channel 1 | Channel 1 |
| After the move, 3 starts | Channel 9, 3 of 3 | Channel 1, 3 of 3 |
| The guide as it opens after the move | at Channel 2, with Sports out of sight above it, 3 of 3 | at Channel 1, 3 of 3 |
| Crashes while starting | 0 | 0 |

One run per build. The picture `*-order-1-guide.png` is of the last of the three starts. The owner's app was the same before and
after, and the test app was removed.

## A first try that does not count
The first try stopped on the parent build (`first-try-console.txt`): the app had one group, "Test". That was not the app and not the
link. Another run of these scripts, for an emulator, was going on the same laptop with its made-up servers on ports 8092 and 8094,
and Windows let both listen on one port, so the app got the other run's channels.
Changed in the scripts, for this round (`script-change.patch`): `LEDGER_PORT_SHIFT=10000` puts the servers on 18092 and 18094 of the
laptop while the TV keeps 8092 and 8094, and a port that is taken is now an error. It is not in EnhancedMain.
