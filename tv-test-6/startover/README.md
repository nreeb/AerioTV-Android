# startover (issues 274 and 275): Play from Beginning, Watch from Start

Real Chromecast HD, Android 14, 2026-12-30, on the TV's own network. Builds from run 52180945414, scripts of `73b20eb6` with
`../script-change-2026-12-30.patch`. Both changes are in one build. A made-up Dispatcharr server; programs of one hour.
First run 11:03 to 11:42, both builds; second run 12:12 to 12:42, the build with the changes (US Mountain).

| Program that is on (275) | Parent | With the change |
|---|---|---|
| "Watch from Start" in the menu, channel with catch-up / without | no / no | yes / no |
| It asks for the program from | | its start, 11 of 11 openings in the two runs |
| The server sends 20 s at a time, 100 s watched | | goes on by itself each time, in both runs |
| The server has nothing more | | asks 3 times, a minute apart, then "No more of this program is available yet", in both runs |

| Program that is over, watched for 100 s (274) | Parent | With the change |
|---|---|---|
| Menu before it was watched | Watch | Watch |
| Menu afterwards | Watch | Watch, Play from Beginning |
| Watch goes to | the saved place, 106 s | the saved place, 106 s |
| Play from Beginning goes to | not there | 0 s, once |

- **Both changes work with the remote on a real TV.** The same as on the emulator.
- Play from Beginning was tried once and not three times: closed again after 25 s, there is no saved place, so the choice is gone. That is how the change is made.
- **Not shown: that skipping stops short of live.** 30 presses of Right got to 15:21 of a program on for 36 minutes. Each quick press asked the server anew.
- The first run stopped at step 5: the TV's home screen came in front 0.4 s after the app was opened, and again at the same step in the second. No other app was
  opened and nothing points to the app. The script now opens the app once more, and that is what the line in the second run's log says.
- Not tried: a real provider.
- No crash while starting. The owner's app was the same before and after each run, and the test app was removed.
